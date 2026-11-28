package com.example.network

import com.example.model.GyroVector
import com.example.model.OrientationMapping
import java.util.Locale

/**
 * Pure protocol encoder, input validator, and sensitivity processor preserving exact
 * compatibility with the PkmX/gyromouse Linux receiver (`x y z\n` over UDP).
 */
object UdpGyroProtocol {

    private val IPV4_REGEX = Regex(
        "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$"
    )
    private val HOSTNAME_REGEX = Regex(
        "^(?=.{1,253}$)([a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)(\\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$"
    )

    /**
     * Formats three floating-point gyroscope axes into the exact space-separated
     * wire format expected by the PkmX/gyromouse receiver: `x y z\n`.
     */
    fun formatPacket(vector: GyroVector): String = formatPacket(vector.x, vector.y, vector.z)

    fun formatPacket(x: Float, y: Float, z: Float): String {
        val safeX = sanitizeFloat(x)
        val safeY = sanitizeFloat(y)
        val safeZ = sanitizeFloat(z)
        return String.format(Locale.US, "%.6f %.6f %.6f\n", safeX, safeY, safeZ)
    }

    /**
     * Subtracts the recentered zero-bias offset and applies horizontal & vertical
     * sensitivity multipliers according to the selected device orientation mapping.
     */
    fun processSample(
        raw: GyroVector,
        bias: GyroVector,
        horizontalSensitivity: Float,
        verticalSensitivity: Float,
        mapping: OrientationMapping,
    ): GyroVector {
        val dx = sanitizeFloat(raw.x - bias.x)
        val dy = sanitizeFloat(raw.y - bias.y)
        val dz = sanitizeFloat(raw.z - bias.z)

        return when (mapping) {
            // Original PkmX Cardboard / VR landscape mount:
            // X rotates horizontally (yaw), Y rotates vertically (pitch), Z is roll.
            OrientationMapping.VR_LANDSCAPE -> GyroVector(
                x = sanitizeFloat(dx * horizontalSensitivity),
                y = sanitizeFloat(dy * verticalSensitivity),
                z = sanitizeFloat(dz * horizontalSensitivity),
            )
            // Handheld portrait air-mouse orientation:
            // X tilts vertically (pitch), Y & Z sweep horizontally (yaw/pan).
            OrientationMapping.HANDHELD_PORTRAIT -> GyroVector(
                x = sanitizeFloat(dx * verticalSensitivity),
                y = sanitizeFloat(dy * horizontalSensitivity),
                z = sanitizeFloat(dz * horizontalSensitivity),
            )
        }
    }

    fun isValidHost(rawHost: String): Boolean {
        if (rawHost.isEmpty() || rawHost.any { it.isWhitespace() }) return false
        if (rawHost.all { it.isDigit() || it == '.' }) {
            return IPV4_REGEX.matches(rawHost)
        }
        return HOSTNAME_REGEX.matches(rawHost)
    }

    fun parseValidPort(rawPort: String): Int? {
        val port = rawPort.trim().toIntOrNull() ?: return null
        return if (port in 1..65535) port else null
    }

    private fun sanitizeFloat(value: Float): Float {
        if (!value.isFinite() || value == -0.0f) return 0.0f
        return value
    }
}
