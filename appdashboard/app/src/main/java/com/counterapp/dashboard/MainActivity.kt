package com.counterapp.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    var count by remember { mutableStateOf(0) }
    var isClientConnected by remember { mutableStateOf(false) }

    val networkServer = remember {
        NetworkServer(
            port = 5000,
            onMessageReceived = { message ->
                if (message.startsWith("COUNT:")) {
                    val value = message.removePrefix("COUNT:").toIntOrNull() ?: 0
                    count = value
                } else if (message == "CMD:RESET") {
                    count = 0
                }
            },
            onConnectionStatusChanged = { connected ->
                isClientConnected = connected
                if (!connected) {
                    count = 0
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        networkServer.start()
    }

    val backgroundColor = if (isClientConnected) Color(0xFF1E88E5) else Color.Gray

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Contador: $count",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                networkServer.sendMessage("RESET")
                count = 0
            },
            enabled = isClientConnected
        ) {
            Text("Reiniciar Cliente")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isClientConnected) "Client Connected" else "Client Disconnected",
            color = Color.White
        )
    }
}