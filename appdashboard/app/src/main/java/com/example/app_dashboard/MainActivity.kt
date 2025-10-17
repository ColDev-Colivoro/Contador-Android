package com.example.app_dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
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
            DashboardScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    var count by remember { mutableStateOf(0) }
    var alert by remember { mutableStateOf(false) }

    val networkServer = remember {
        NetworkServer(5000) { message ->
            if (message.startsWith("COUNT:")) {
                val value = message.removePrefix("COUNT:").toIntOrNull() ?: 0
                count = value
                alert = value >= 10
            }
        }
    }

    LaunchedEffect(Unit) {
        networkServer.start()
    }

    val backgroundColor = if (alert) Color.Red else Color(0xFF1E88E5)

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
            color = Color.White
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            networkServer.sendMessage("RESET")
            count = 0
            alert = false
        }) {
            Text("Reiniciar Cliente")
        }
    }
}
