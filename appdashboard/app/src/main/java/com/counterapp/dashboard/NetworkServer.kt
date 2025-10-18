package com.counterapp.dashboard

import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class NetworkServer(
    private val port: Int = 5000,
    private val onMessageReceived: (String) -> Unit,
    private val onConnectionStatusChanged: (Boolean) -> Unit
) {
    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var writer: PrintWriter? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var job: Job? = null

    fun start() {
        job = scope.launch {
            try {
                serverSocket = ServerSocket(port)
                onConnectionStatusChanged(true)
                while (isActive) {
                    val client = serverSocket!!.accept()
                    handleClient(client)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onConnectionStatusChanged(false)
            }
        }
    }

    private fun handleClient(client: Socket) {
        clientSocket = client
        scope.launch {
            try {
                writer = PrintWriter(client.getOutputStream(), true)
                val reader = BufferedReader(InputStreamReader(client.getInputStream()))
                while (isActive) {
                    val message = reader.readLine()
                    if (message == null) {
                        // Client disconnected
                        break
                    }
                    withContext(Dispatchers.Main) {
                        onMessageReceived(message)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                client.close()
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

    fun stop() {
        job?.cancel()
        try {
            writer?.close()
            clientSocket?.close()
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            onConnectionStatusChanged(false)
        }
    }
}