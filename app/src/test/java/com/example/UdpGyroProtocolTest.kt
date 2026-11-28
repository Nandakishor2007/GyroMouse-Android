package com.example

import com.example.model.GyroSettings
import com.example.model.GyroVector
import com.example.model.OrientationMapping
import com.example.network.UdpGyroClient
import com.example.network.UdpGyroProtocol
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.charset.StandardCharsets

class UdpGyroProtocolTest {

    @Test
    fun formatPacket_preservesExactPkmXWireFormat() {
        val packet = UdpGyroProtocol.formatPacket(0.125f, -1.5f, 0.0f)
        assertEquals("0.125000 -1.500000 0.000000\n", packet)
        assertTrue(packet.endsWith("\n"))
        assertEquals(3, packet.trimEnd('\n').split(" ").size)
    }

    @Test
    fun formatPacket_sanitizesNonFiniteAndNegativeZero() {
        val packet = UdpGyroProtocol.formatPacket(Float.NaN, Float.POSITIVE_INFINITY, -0.0f)
        assertEquals("0.000000 0.000000 0.000000\n", packet)
    }

    @Test
    fun processSample_subtractsBiasAndAppliesSensitivity() {
        val raw = GyroVector(x = 1.5f, y = 2.0f, z = 0.5f)
        val bias = GyroVector(x = 0.5f, y = 1.0f, z = 0.5f)

        val vrScaled = UdpGyroProtocol.processSample(
            raw = raw,
            bias = bias,
            horizontalSensitivity = 2.0f,
            verticalSensitivity = 3.0f,
            mapping = OrientationMapping.VR_LANDSCAPE,
        )
        assertEquals(2.0f, vrScaled.x, 1e-4f)
        assertEquals(3.0f, vrScaled.y, 1e-4f)
        assertEquals(0.0f, vrScaled.z, 1e-4f)

        val handheldScaled = UdpGyroProtocol.processSample(
            raw = raw,
            bias = bias,
            horizontalSensitivity = 2.0f,
            verticalSensitivity = 3.0f,
            mapping = OrientationMapping.HANDHELD_PORTRAIT,
        )
        assertEquals(3.0f, handheldScaled.x, 1e-4f)
        assertEquals(2.0f, handheldScaled.y, 1e-4f)
        assertEquals(0.0f, handheldScaled.z, 1e-4f)
    }

    @Test
    fun validation_acceptsDefaultsAndRejectsInvalidInputs() {
        assertTrue(UdpGyroProtocol.isValidHost(GyroSettings.DEFAULT_HOST_IP))
        assertTrue(UdpGyroProtocol.isValidHost("127.0.0.1"))
        assertTrue(UdpGyroProtocol.isValidHost("linux-laptop.local"))
        assertFalse(UdpGyroProtocol.isValidHost(""))
        assertFalse(UdpGyroProtocol.isValidHost("999.168.10.10"))
        assertFalse(UdpGyroProtocol.isValidHost("192.168.10.10 "))
        assertFalse(UdpGyroProtocol.isValidHost("bad host"))

        assertEquals(5555, UdpGyroProtocol.parseValidPort(GyroSettings.DEFAULT_UDP_PORT.toString()))
        assertEquals(1, UdpGyroProtocol.parseValidPort("1"))
        assertEquals(65535, UdpGyroProtocol.parseValidPort("65535"))
        assertNull(UdpGyroProtocol.parseValidPort("0"))
        assertNull(UdpGyroProtocol.parseValidPort("65536"))
        assertNull(UdpGyroProtocol.parseValidPort("abc"))
    }

    @Test
    fun udpClient_sendsExactUtf8DatagramOverLoopback() = runTest {
        val receiver = DatagramSocket(0, InetAddress.getByName("127.0.0.1")).apply {
            soTimeout = 2000
        }
        val client = UdpGyroClient()
        try {
            val connectResult = client.connect("127.0.0.1", receiver.localPort)
            assertTrue(connectResult.isSuccess)

            val payload = UdpGyroProtocol.formatPacket(0.25f, -0.5f, 1.0f)
            val sendResult = client.send(payload)
            assertTrue(sendResult.isSuccess)

            val buffer = ByteArray(128)
            val packet = DatagramPacket(buffer, buffer.size)
            receiver.receive(packet)
            val receivedText = String(packet.data, 0, packet.length, StandardCharsets.UTF_8)
            assertEquals("0.250000 -0.500000 1.000000\n", receivedText)
        } finally {
            client.disconnect()
            receiver.close()
        }
    }
}
