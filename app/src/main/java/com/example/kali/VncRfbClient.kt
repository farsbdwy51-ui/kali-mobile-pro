package com.example.kali

import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.Socket

sealed interface VncConnectionState {
    data object Disconnected : VncConnectionState
    data class Connecting(val host: String, val port: Int) : VncConnectionState
    data class Connected(
        val host: String,
        val port: Int,
        val serverName: String,
        val width: Int,
        val height: Int,
        val rfbVersion: String
    ) : VncConnectionState
    data class Error(val message: String) : VncConnectionState
}

/**
 * Real RFB 3.8 TCP client for connecting to local PRoot/Termux TightVNC/TigerVNC servers (e.g. 127.0.0.1:5901)
 * or remote Linux VNC servers, alongside the in-app XFCE Desktop compositor.
 */
class VncRfbClient {
    private var socket: Socket? = null
    private var input: DataInputStream? = null
    private var output: DataOutputStream? = null

    suspend fun connect(host: String, port: Int): VncConnectionState = withContext(Dispatchers.IO) {
        disconnect()
        try {
            val s = Socket()
            s.connect(InetSocketAddress(host, port), 4000)
            s.soTimeout = 5000
            val din = DataInputStream(s.getInputStream())
            val dout = DataOutputStream(s.getOutputStream())

            // 1. RFB ProtocolVersion handshake (12 bytes e.g. "RFB 003.008\n")
            val versionBytes = ByteArray(12)
            din.readFully(versionBytes)
            val serverVersion = String(versionBytes).trim()
            if (!serverVersion.startsWith("RFB ")) {
                s.close()
                return@withContext VncConnectionState.Error("Invalid RFB banner: $serverVersion")
            }
            dout.write("RFB 003.008\n".toByteArray())
            dout.flush()

            // 2. Security negotiation (RFB 3.8)
            val numSecTypes = din.readUnsignedByte()
            if (numSecTypes == 0) {
                val reasonLen = din.readInt().coerceIn(0, 512)
                val reasonBytes = ByteArray(reasonLen)
                din.readFully(reasonBytes)
                s.close()
                return@withContext VncConnectionState.Error(String(reasonBytes))
            }
            val secTypes = ByteArray(numSecTypes)
            din.readFully(secTypes)
            val selectedSec = if (secTypes.contains(1.toByte())) 1 else secTypes.first().toInt()
            dout.writeByte(selectedSec)
            dout.flush()

            if (selectedSec == 2) {
                s.close()
                return@withContext VncConnectionState.Error(
                    "VNC server requires VNCAuth password; configure passwordless loopback (-SecurityTypes None) on 127.0.0.1:$port"
                )
            }

            // SecurityResult (4 bytes, 0 = OK)
            val secResult = din.readInt()
            if (secResult != 0) {
                s.close()
                return@withContext VncConnectionState.Error("VNC security handshake failed (code $secResult)")
            }

            // 3. ClientInit (shared = 1)
            dout.writeByte(1)
            dout.flush()

            // 4. ServerInit
            val width = din.readUnsignedShort()
            val height = din.readUnsignedShort()
            val pixelFormat = ByteArray(16)
            din.readFully(pixelFormat)
            val nameLen = din.readInt().coerceIn(0, 256)
            val nameBytes = ByteArray(nameLen)
            din.readFully(nameBytes)
            val desktopName = String(nameBytes)

            socket = s
            input = din
            output = dout

            VncConnectionState.Connected(
                host = host,
                port = port,
                serverName = desktopName.ifBlank { "Kali XFCE :1" },
                width = width,
                height = height,
                rfbVersion = serverVersion
            )
        } catch (e: Exception) {
            disconnect()
            VncConnectionState.Error(e.localizedMessage ?: "Connection refused on $host:$port")
        }
    }

    suspend fun sendPointerEvent(buttonMask: Int, x: Int, y: Int) = withContext(Dispatchers.IO) {
        try {
            output?.let { out ->
                out.writeByte(5) // PointerEvent
                out.writeByte(buttonMask)
                out.writeShort(x)
                out.writeShort(y)
                out.flush()
            }
        } catch (_: Exception) { }
    }

    suspend fun sendKeyEvent(down: Boolean, keySym: Int) = withContext(Dispatchers.IO) {
        try {
            output?.let { out ->
                out.writeByte(4) // KeyEvent
                out.writeByte(if (down) 1 else 0)
                out.writeShort(0)
                out.writeInt(keySym)
                out.flush()
            }
        } catch (_: Exception) { }
    }

    fun disconnect() {
        try {
            input?.close()
            output?.close()
            socket?.close()
        } catch (_: Exception) { }
        input = null
        output = null
        socket = null
    }
}
