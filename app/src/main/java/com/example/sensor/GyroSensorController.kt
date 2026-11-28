package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import com.example.model.GyroVector

/**
 * Manages the physical Android TYPE_GYROSCOPE sensor using a dedicated background
 * HandlerThread so sensor callbacks never block the UI thread and are cleanly
 * unregistered whenever the app leaves the foreground.
 */
class GyroSensorController(
    context: Context,
    private val onReading: (GyroVector, Long) -> Unit,
) {
    enum class SamplingMode(val delay: Int) {
        STANDBY_PREVIEW(SensorManager.SENSOR_DELAY_UI),
        ACTIVE_STREAMING(SensorManager.SENSOR_DELAY_GAME),
    }

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val gyroscopeSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    val isGyroAvailable: Boolean
        get() = gyroscopeSensor != null

    val sensorName: String
        get() = gyroscopeSensor?.let { "${it.name} (${it.vendor})" } ?: ""

    private var handlerThread: HandlerThread? = null
    private var sensorHandler: Handler? = null
    private var currentMode: SamplingMode? = null
    private var isRegistered: Boolean = false

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (event.sensor.type != Sensor.TYPE_GYROSCOPE || event.values.size < 3) return
            val vector = GyroVector(
                x = event.values[0],
                y = event.values[1],
                z = event.values[2],
            )
            onReading(vector, event.timestamp)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // No-op; gyroscope bias calibration is handled via user Recenter action.
        }
    }

    @Synchronized
    fun start(mode: SamplingMode) {
        val sensor = gyroscopeSensor ?: return
        if (isRegistered && currentMode == mode) return

        if (isRegistered) {
            sensorManager.unregisterListener(listener)
            isRegistered = false
        }

        ensureHandlerThread()
        val handler = sensorHandler
        isRegistered = if (handler != null) {
            sensorManager.registerListener(listener, sensor, mode.delay, handler)
        } else {
            sensorManager.registerListener(listener, sensor, mode.delay)
        }
        currentMode = if (isRegistered) mode else null
    }

    @Synchronized
    fun stop() {
        if (isRegistered) {
            sensorManager.unregisterListener(listener)
            isRegistered = false
            currentMode = null
        }
    }

    @Synchronized
    fun release() {
        stop()
        handlerThread?.quitSafely()
        handlerThread = null
        sensorHandler = null
    }

    private fun ensureHandlerThread() {
        if (handlerThread?.isAlive == true) return
        val thread = HandlerThread("GyroMouseSensorThread").apply { start() }
        handlerThread = thread
        sensorHandler = Handler(thread.looper)
    }
}
