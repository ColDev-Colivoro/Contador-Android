package com.counterapp.client

import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class NetworkManager(
    private val onMessageReceived: (String) -> Unit,
    private val onConnectionStatusChanged: (Boolean) -> Unit
) {
    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private var reader: BufferedReader? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var job: Job? = null

    fun connect(ip: String, port: Int) {
        job = scope.launch {
            try {
                socket = Socket(ip, port)
                writer = PrintWriter(socket!!.getOutputStream(), true)
                reader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
                onConnectionStatusChanged(true)
                listenForMessages()
            } catch (e: Exception) {
                e.printStackTrace()
                onConnectionStatusChanged(false)
            }
        }
    }

    private fun listenForMessages() {
        scope.launch {
            try {
                while (isActive) {
                    val message = reader?.readLine()
                    if (message == null) {
                        // Connection closed by server
                        disconnect()
                        break
                    }
                    withContext(Dispatchers.Main) {
                        onMessageReceived(message)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                disconnect()
            }
        }
    }

    fun sendMessage(message: String) {
        scope.launch {
            try {
                writer?.println(message)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun disconnect() {
        job?.cancel()
        try {
            writer?.close()
            reader?.close()
            socket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            onConnectionStatusChanged(false)
        }
    }
}