package com.example.app_cliente

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class NetworkClient {
    // Dirección IP y Puerto del Dashboard (Receptor)
    // **NOTA**: Reemplaza "IP_DEL_DASHBOARD" con la IP real del dispositivo Dashboard.
    private val DASHBOARD_IP = "IP_DEL_DASHBOARD"
    private val DASHBOARD_PORT = 12345 // Puerto de comunicación

    /**
     * Envía el valor del contador como String a través de UDP.
     * @param count El valor del contador a enviar.
     */
    suspend fun sendCount(count: Int) {
        val message = count.toString()
        withContext(Dispatchers.IO) {
            try {
                // Se utiliza una dirección de broadcast o la IP del receptor
                val address = InetAddress.getByName(DASHBOARD_IP)
                val socket = DatagramSocket()

                val buffer = message.toByteArray()
                val packet = DatagramPacket(buffer, buffer.size, address, DASHBOARD_PORT)

                socket.send(packet)
                socket.close()
                Log.d("NetworkClient", "Conteo enviado: $message a $DASHBOARD_IP:$DASHBOARD_PORT")

            } catch (e: Exception) {
                Log.e("NetworkClient", "Error al enviar conteo: ${e.message}")
            }
        }
    }
}