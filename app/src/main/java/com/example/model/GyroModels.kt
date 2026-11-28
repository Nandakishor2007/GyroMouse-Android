package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class GyroVector(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
) {
    val isNonZero: Boolean
        get() = x != 0f || y != 0f || z != 0f
}

enum class OrientationMapping {
    VR_LANDSCAPE,
    HANDHELD_PORTRAIT,
}

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data object Connecting : ConnectionState
    data class Connected(val endpoint: String) : ConnectionState
    data class Error(val message: String) : ConnectionState
}

enum class BannerTone {
    INFO,
    WARNING,
    ERROR,
}

@Immutable
data class StatusBanner(
    val message: String,
    val tone: BannerTone,
)

@Immutable
data class TransmissionStats(
    val packetsSent: Long = 0L,
    val packetsFailed: Long = 0L,
    val packetsPerSecond: Int = 0,
    val lastPayload: String = "",
    val connectedDurationSec: Long = 0L,
)

@Immutable
data class GyroSettings(
    val hostIp: String = DEFAULT_HOST_IP,
    val port: Int = DEFAULT_UDP_PORT,
    val horizontalSensitivity: Float = DEFAULT_SENSITIVITY,
    val verticalSensitivity: Float = DEFAULT_SENSITIVITY,
    val orientationMapping: OrientationMapping = OrientationMapping.VR_LANDSCAPE,
) {
    companion object {
        const val DEFAULT_HOST_IP = "192.168.10.10"
        const val DEFAULT_UDP_PORT = 5555
        const val DEFAULT_SENSITIVITY = 1.0f
        const val MIN_SENSITIVITY = 0.1f
        const val MAX_SENSITIVITY = 5.0f
    }
}

@Immutable
data class GyroMouseUiState(
    val hostIp: String = GyroSettings.DEFAULT_HOST_IP,
    val portText: String = GyroSettings.DEFAULT_UDP_PORT.toString(),
    val ipError: Boolean = false,
    val portError: Boolean = false,
    val horizontalSensitivity: Float = GyroSettings.DEFAULT_SENSITIVITY,
    val verticalSensitivity: Float = GyroSettings.DEFAULT_SENSITIVITY,
    val orientationMapping: OrientationMapping = OrientationMapping.VR_LANDSCAPE,
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val isGyroAvailable: Boolean = true,
    val sensorName: String = "",
    val rawGyro: GyroVector = GyroVector(),
    val outputGyro: GyroVector = GyroVector(),
    val biasOffset: GyroVector = GyroVector(),
    val reticleX: Float = 0f,
    val reticleY: Float = 0f,
    val stats: TransmissionStats = TransmissionStats(),
    val banner: StatusBanner? = null,
    val recenterPulse: Int = 0,
) {
    val isConnected: Boolean
        get() = connectionState is ConnectionState.Connected

    val isConnecting: Boolean
        get() = connectionState is ConnectionState.Connecting

    val isEditable: Boolean
        get() = connectionState is ConnectionState.Disconnected || connectionState is ConnectionState.Error
}
