package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.GyroPreferencesRepository
import com.example.model.BannerTone
import com.example.model.ConnectionState
import com.example.model.GyroMouseUiState
import com.example.model.GyroSettings
import com.example.model.GyroVector
import com.example.model.OrientationMapping
import com.example.model.StatusBanner
import com.example.model.TransmissionStats
import com.example.network.UdpGyroClient
import com.example.network.UdpGyroProtocol
import com.example.sensor.GyroSensorController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

class GyroMouseViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = GyroPreferencesRepository(appContext)
    private val udpClient = UdpGyroClient()

    private val _uiState = MutableStateFlow(GyroMouseUiState())
    val uiState: StateFlow<GyroMouseUiState> = _uiState.asStateFlow()

    private val sensorController = GyroSensorController(
        context = appContext,
        onReading = ::handleSensorReading,
    )

    // Conflated channel ensures UDP transmission always delivers the freshest
    // gyroscope vector with minimal latency and zero unbounded queue buildup.
    private var packetChannel: Channel<String>? = null
    private var senderJob: Job? = null
    private var statsJob: Job? = null
    private var connectJob: Job? = null
    private var sensitivitySaveJob: Job? = null

    @Volatile
    private var isInForeground: Boolean = false

    @Volatile
    private var isStreamingActive: Boolean = false

    // High-frequency sensor thread state (lock-free atomics for zero contention)
    private val latestRawGyro = AtomicReference(GyroVector())
    private val latestOutputGyro = AtomicReference(GyroVector())
    private val currentBias = AtomicReference(GyroVector())
    private val lastPayloadRef = AtomicReference("")
    private val packetsSentCount = AtomicLong(0L)
    private val packetsFailedCount = AtomicLong(0L)
    private val packetsThisSecond = AtomicInteger(0)
    private val consecutiveSendErrors = AtomicInteger(0)

    @Volatile
    private var horizontalSensitivity: Float = GyroSettings.DEFAULT_SENSITIVITY

    @Volatile
    private var verticalSensitivity: Float = GyroSettings.DEFAULT_SENSITIVITY

    @Volatile
    private var orientationMapping: OrientationMapping = OrientationMapping.VR_LANDSCAPE

    @Volatile
    private var lastSensorTimestampNs: Long = 0L

    @Volatile
    private var lastUiUpdateMs: Long = 0L

    @Volatile
    private var reticleX: Float = 0f

    @Volatile
    private var reticleY: Float = 0f

    @Volatile
    private var connectedStartMs: Long = 0L

    init {
        _uiState.update {
            it.copy(
                isGyroAvailable = sensorController.isGyroAvailable,
                sensorName = sensorController.sensorName,
            )
        }
        loadSavedSettings()
    }

    private fun loadSavedSettings() {
        viewModelScope.launch {
            val saved = preferences.settingsFlow.first()
            horizontalSensitivity = saved.horizontalSensitivity
            verticalSensitivity = saved.verticalSensitivity
            orientationMapping = saved.orientationMapping
            _uiState.update {
                it.copy(
                    hostIp = saved.hostIp,
                    portText = saved.port.toString(),
                    horizontalSensitivity = saved.horizontalSensitivity,
                    verticalSensitivity = saved.verticalSensitivity,
                    orientationMapping = saved.orientationMapping,
                )
            }
        }
    }

    fun onLifecycleStart() {
        isInForeground = true
        if (sensorController.isGyroAvailable) {
            val mode = if (isStreamingActive) {
                GyroSensorController.SamplingMode.ACTIVE_STREAMING
            } else {
                GyroSensorController.SamplingMode.STANDBY_PREVIEW
            }
            sensorController.start(mode)
        }
    }

    fun onLifecycleStop() {
        isInForeground = false
        val wasActive = isStreamingActive || _uiState.value.isConnecting
        stopStreamingInternal(
            targetState = ConnectionState.Disconnected,
            banner = if (wasActive) {
                StatusBanner(
                    message = appContext.getString(R.string.banner_background_disconnected),
                    tone = BannerTone.INFO,
                )
            } else {
                null
            },
        )
        // Always release the physical sensor immediately when backgrounded
        sensorController.stop()
    }

    fun onHostIpChanged(value: String) {
        if (!_uiState.value.isEditable) return
        val filtered = value.filter { !it.isWhitespace() }
        _uiState.update {
            it.copy(
                hostIp = filtered,
                ipError = filtered.isNotEmpty() && !UdpGyroProtocol.isValidHost(filtered),
            )
        }
    }

    fun onPortChanged(value: String) {
        if (!_uiState.value.isEditable) return
        val digitsOnly = value.filter { it.isDigit() }.take(5)
        _uiState.update {
            it.copy(
                portText = digitsOnly,
                portError = digitsOnly.isNotEmpty() && UdpGyroProtocol.parseValidPort(digitsOnly) == null,
            )
        }
    }

    fun onHorizontalSensitivityChanged(value: Float) {
        val clamped = snapSensitivity(value)
        horizontalSensitivity = clamped
        _uiState.update { it.copy(horizontalSensitivity = clamped) }
        scheduleSensitivitySave()
    }

    fun onVerticalSensitivityChanged(value: Float) {
        val clamped = snapSensitivity(value)
        verticalSensitivity = clamped
        _uiState.update { it.copy(verticalSensitivity = clamped) }
        scheduleSensitivitySave()
    }

    fun resetSensitivity() {
        horizontalSensitivity = GyroSettings.DEFAULT_SENSITIVITY
        verticalSensitivity = GyroSettings.DEFAULT_SENSITIVITY
        _uiState.update {
            it.copy(
                horizontalSensitivity = GyroSettings.DEFAULT_SENSITIVITY,
                verticalSensitivity = GyroSettings.DEFAULT_SENSITIVITY,
            )
        }
        scheduleSensitivitySave()
    }

    fun onOrientationMappingSelected(mapping: OrientationMapping) {
        orientationMapping = mapping
        _uiState.update { it.copy(orientationMapping = mapping) }
        viewModelScope.launch {
            preferences.saveOrientationMapping(mapping)
        }
    }

    fun connect() {
        if (!sensorController.isGyroAvailable) {
            _uiState.update {
                it.copy(
                    banner = StatusBanner(
                        message = appContext.getString(R.string.error_no_gyroscope_title),
                        tone = BannerTone.ERROR,
                    )
                )
            }
            return
        }

        val current = _uiState.value
        val host = current.hostIp.trim()
        val isHostValid = UdpGyroProtocol.isValidHost(host)
        val validPort = UdpGyroProtocol.parseValidPort(current.portText)

        if (!isHostValid || validPort == null) {
            _uiState.update {
                it.copy(
                    ipError = !isHostValid,
                    portError = validPort == null,
                )
            }
            return
        }

        connectJob?.cancel()
        connectJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    ipError = false,
                    portError = false,
                    connectionState = ConnectionState.Connecting,
                    banner = null,
                )
            }

            preferences.saveEndpoint(host, validPort)

            val result = udpClient.connect(host, validPort)
            result.fold(
                onSuccess = {
                    val endpoint = "$host:$validPort"
                    startStreamingSession(endpoint, validPort)
                },
                onFailure = { error ->
                    val msg = error.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: appContext.getString(R.string.error_host_resolution)
                    _uiState.update {
                        it.copy(
                            connectionState = ConnectionState.Error(msg),
                            banner = StatusBanner(
                                message = appContext.getString(R.string.error_host_resolution),
                                tone = BannerTone.ERROR,
                            ),
                        )
                    }
                },
            )
        }
    }

    fun disconnect() {
        stopStreamingInternal(
            targetState = ConnectionState.Disconnected,
            banner = null,
        )
        if (isInForeground && sensorController.isGyroAvailable) {
            sensorController.start(GyroSensorController.SamplingMode.STANDBY_PREVIEW)
        }
    }

    fun recenter() {
        val currentRaw = latestRawGyro.get()
        currentBias.set(currentRaw)
        reticleX = 0f
        reticleY = 0f

        val zeroPacket = UdpGyroProtocol.formatPacket(0f, 0f, 0f)
        if (isStreamingActive) {
            packetChannel?.trySend(zeroPacket)
        }

        _uiState.update {
            it.copy(
                biasOffset = currentRaw,
                outputGyro = GyroVector(),
                reticleX = 0f,
                reticleY = 0f,
                recenterPulse = it.recenterPulse + 1,
                banner = StatusBanner(
                    message = appContext.getString(R.string.banner_recentered),
                    tone = BannerTone.INFO,
                ),
            )
        }
    }

    fun clearBias() {
        currentBias.set(GyroVector())
        reticleX = 0f
        reticleY = 0f
        _uiState.update {
            it.copy(
                biasOffset = GyroVector(),
                reticleX = 0f,
                reticleY = 0f,
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(banner = null) }
    }

    private fun startStreamingSession(endpoint: String, port: Int) {
        if (!isInForeground) {
            udpClient.disconnect()
            _uiState.update { it.copy(connectionState = ConnectionState.Disconnected) }
            return
        }

        packetsSentCount.set(0L)
        packetsFailedCount.set(0L)
        packetsThisSecond.set(0)
        consecutiveSendErrors.set(0)
        lastPayloadRef.set("")
        connectedStartMs = SystemClock.elapsedRealtime()
        isStreamingActive = true

        val channel = Channel<String>(capacity = Channel.CONFLATED)
        packetChannel = channel

        _uiState.update {
            it.copy(
                connectionState = ConnectionState.Connected(endpoint),
                stats = TransmissionStats(),
                banner = null,
            )
        }

        sensorController.start(GyroSensorController.SamplingMode.ACTIVE_STREAMING)

        senderJob?.cancel()
        senderJob = viewModelScope.launch(Dispatchers.IO) {
            for (payload in channel) {
                if (!isActive || !isStreamingActive) break
                val sendResult = udpClient.send(payload)
                if (sendResult.isSuccess) {
                    packetsSentCount.incrementAndGet()
                    packetsThisSecond.incrementAndGet()
                    consecutiveSendErrors.set(0)
                    lastPayloadRef.set(payload.trimEnd('\n'))
                } else {
                    packetsFailedCount.incrementAndGet()
                    val failures = consecutiveSendErrors.incrementAndGet()
                    if (failures >= MAX_CONSECUTIVE_SEND_ERRORS) {
                        val errorMessage = appContext.getString(R.string.error_udp_send_failed, port)
                        viewModelScope.launch(Dispatchers.Main.immediate) {
                            stopStreamingInternal(
                                targetState = ConnectionState.Error(errorMessage),
                                banner = StatusBanner(
                                    message = errorMessage,
                                    tone = BannerTone.ERROR,
                                ),
                            )
                            if (isInForeground && sensorController.isGyroAvailable) {
                                sensorController.start(GyroSensorController.SamplingMode.STANDBY_PREVIEW)
                            }
                        }
                        break
                    }
                }
            }
        }

        statsJob?.cancel()
        statsJob = viewModelScope.launch {
            while (isActive && isStreamingActive) {
                delay(1000L)
                val pps = packetsThisSecond.getAndSet(0)
                val uptimeSec = ((SystemClock.elapsedRealtime() - connectedStartMs) / 1000L)
                    .coerceAtLeast(0L)
                _uiState.update {
                    it.copy(
                        stats = TransmissionStats(
                            packetsSent = packetsSentCount.get(),
                            packetsFailed = packetsFailedCount.get(),
                            packetsPerSecond = pps,
                            lastPayload = lastPayloadRef.get(),
                            connectedDurationSec = uptimeSec,
                        )
                    )
                }
            }
        }
    }

    private fun stopStreamingInternal(
        targetState: ConnectionState,
        banner: StatusBanner?,
    ) {
        isStreamingActive = false
        connectJob?.cancel()
        connectJob = null
        senderJob?.cancel()
        senderJob = null
        statsJob?.cancel()
        statsJob = null
        packetChannel?.close()
        packetChannel = null
        udpClient.disconnect()

        _uiState.update { state ->
            state.copy(
                connectionState = targetState,
                stats = state.stats.copy(packetsPerSecond = 0),
                banner = banner ?: state.banner,
            )
        }
    }

    private fun handleSensorReading(raw: GyroVector, timestampNs: Long) {
        latestRawGyro.set(raw)

        val processed = UdpGyroProtocol.processSample(
            raw = raw,
            bias = currentBias.get(),
            horizontalSensitivity = horizontalSensitivity,
            verticalSensitivity = verticalSensitivity,
            mapping = orientationMapping,
        )
        latestOutputGyro.set(processed)

        // Dispatch exact `x y z\n` UDP datagram immediately when streaming
        if (isStreamingActive) {
            val payload = UdpGyroProtocol.formatPacket(processed)
            packetChannel?.trySend(payload)
        }

        // Integrate physical angular velocity into normalized [-1, 1] scope reticle
        val prevNs = lastSensorTimestampNs
        lastSensorTimestampNs = timestampNs
        if (prevNs != 0L && timestampNs > prevNs) {
            val dt = ((timestampNs - prevNs) / 1_000_000_000f).coerceIn(0f, 0.1f)
            val (horizRate, vertRate) = when (orientationMapping) {
                OrientationMapping.VR_LANDSCAPE -> processed.x to processed.y
                OrientationMapping.HANDHELD_PORTRAIT -> (-processed.z) to processed.x
            }
            // Gentle spring return toward center while tracking real motion
            val decay = (1f - dt * 1.4f).coerceIn(0.85f, 1f)
            reticleX = ((reticleX + horizRate * dt * 0.45f) * decay).coerceIn(-1f, 1f)
            reticleY = ((reticleY - vertRate * dt * 0.45f) * decay).coerceIn(-1f, 1f)
        }

        // Throttle UI state updates to ~30fps to keep Compose smooth and battery-efficient
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastUiUpdateMs >= UI_UPDATE_INTERVAL_MS) {
            lastUiUpdateMs = nowMs
            val sent = packetsSentCount.get()
            val failed = packetsFailedCount.get()
            val lastFrame = lastPayloadRef.get()
            val currentReticleX = reticleX
            val currentReticleY = reticleY

            _uiState.update { state ->
                state.copy(
                    rawGyro = raw,
                    outputGyro = processed,
                    reticleX = currentReticleX,
                    reticleY = currentReticleY,
                    stats = if (isStreamingActive) {
                        state.stats.copy(
                            packetsSent = sent,
                            packetsFailed = failed,
                            lastPayload = lastFrame,
                        )
                    } else {
                        state.stats
                    },
                )
            }
        }
    }

    private fun scheduleSensitivitySave() {
        sensitivitySaveJob?.cancel()
        sensitivitySaveJob = viewModelScope.launch {
            delay(250L)
            preferences.saveSensitivity(horizontalSensitivity, verticalSensitivity)
        }
    }

    private fun snapSensitivity(raw: Float): Float {
        val clamped = raw.coerceIn(GyroSettings.MIN_SENSITIVITY, GyroSettings.MAX_SENSITIVITY)
        return (Math.round(clamped * 10f) / 10f)
    }

    override fun onCleared() {
        super.onCleared()
        stopStreamingInternal(
            targetState = ConnectionState.Disconnected,
            banner = null,
        )
        sensorController.release()
    }

    companion object {
        private const val UI_UPDATE_INTERVAL_MS = 33L
        private const val MAX_CONSECUTIVE_SEND_ERRORS = 15
    }
}
