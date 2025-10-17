package com.example.app_cliente

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.io.PrintWriter
import java.net.Socket

class MainActivity : ComponentActivity() {

    private val serverIP = "192.168.1.10" // ⚠️ Cambia por la IP del Dashboard
    private val serverPort = 5000         // ⚠️ Cambia por el puerto correcto
    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Conexión al Dashboard
        scope.launch {
            try {
                socket = Socket(serverIP, serverPort)
                writer = PrintWriter(socket!!.getOutputStream(), true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        setContent {
            MaterialTheme {
                var count by remember { mutableStateOf(0) }
                var isAlert by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth()
                                .background(
                                    if (isAlert) Color(0xFFFFCDD2) // 🔴 Rojo suave cuando hay alerta
                                    else Color.Transparent
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                text = "Conteo: $count",
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (isAlert) Color.Red else Color.Black
                            )

                            ElevatedButton(
                                onClick = {
                                    count++
                                    scope.launch {
                                        try {
                                            if (count == 10) {
                                                writer?.println("ALERTA") // 🚨 señal de alerta
                                                isAlert = true
                                            } else {
                                                writer?.println(count.toString())
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            ) {
                                Text("Enviar +1")
                            }

                            ElevatedButton(
                                onClick = {
                                    count = 0
                                    isAlert = false
                                    scope.launch {
                                        try {
                                            writer?.println("RESET") // 🔁 señal de reinicio
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            ) {
                                Text("Reiniciar")
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.launch {
            writer?.close()
            socket?.close()
        }
    }
}
