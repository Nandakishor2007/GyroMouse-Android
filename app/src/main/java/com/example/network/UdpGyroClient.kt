package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketException
import java.nio.charset.StandardCharsets

/**
 * Lightweight, thread-safe UDP socket wrapper for streaming GyroMouse telemetry
 * packets off the main thread.
 */
class UdpGyroClient {

    private val lock = Any()

    @Volatile
    private var socket: DatagramSocket? = null

    @Volatile
    private var targetAddress: InetAddress? = null

    @Volatile
    private var targetPort: Int = -1

    suspend fun connect(host: String, port: Int): Result<InetSocketAddress> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmedHost = host.trim()
                val address = InetAddress.getByName(trimmedHost)
                val newSocket = DatagramSocket().apply {
                    soTimeout = 1500
                    reuseAddress = true
                }
                synchronized(lock) {
                    closeSocketLocked()
                    socket = newSocket
                    targetAddress = address
                    targetPort = port
                }
                InetSocketAddress(address, port)
            }
        }

    fun send(payload: String): Result<Unit> {
        val activeSocket: DatagramSocket
        val address: InetAddress
        val port: Int
        synchronized(lock) {
            val s = socket
            val addr = targetAddress
            if (s == null || s.isClosed || addr == null || targetPort !in 1..65535) {
                return Result.failure(IllegalStateException("UDP socket is not connected"))
            }
            activeSocket = s
            address = addr
            port = targetPort
        }

        return try {
            val bytes = payload.toByteArray(StandardCharsets.UTF_8)
            val packet = DatagramPacket(bytes, bytes.size, address, port)
            activeSocket.send(packet)
            Result.success(Unit)
        } catch (e: SocketException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: SecurityException) {
            Result.failure(e)
        }
    }

    fun disconnect() {
        synchronized(lock) {
            closeSocketLocked()
        }
    }

    private fun closeSocketLocked() {
        try {
            socket?.close()
        } catch (_: Exception) {
            // Safe ignore on teardown
        } finally {
            socket = null
            targetAddress = null
            targetPort = -1
        }
    }
}
