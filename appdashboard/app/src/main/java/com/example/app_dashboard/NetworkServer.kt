package com.example.app_dashboard

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class NetworkServer(
    private val port: Int = 5000,
    private val onMessageReceived: (String) -> Unit
) {
    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var writer: PrintWriter? = null
    private var listeningThread: Thread? = null

    fun start() {
        listeningThread = Thread {
            try {
                serverSocket = ServerSocket(port)
                println("✅ Servidor iniciado en el puerto $port")

                clientSocket = serverSocket!!.accept()
                println("📡 Cliente conectado")

                writer = PrintWriter(clientSocket!!.getOutputStream(), true)
                val reader = BufferedReader(InputStreamReader(clientSocket!!.getInputStream()))

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    line?.let { onMessageReceived(it) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                stop()
            }
        }
        listeningThread?.start()
    }

    fun sendMessage(message: String) {
        writer?.println(message)
    }

    fun stop() {
        try {
            writer?.close()
            clientSocket?.close()
            serverSocket?.close()
            listeningThread?.interrupt()
            println("🛑 Servidor detenido")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
