package com.counterapp.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val clientViewModel: ClientViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ClientScreen(clientViewModel)
            }
        }
    }
}

@Composable
fun ClientScreen(viewModel: ClientViewModel = viewModel()) {
    val count by viewModel.count.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val error by viewModel.error.collectAsState()

    var showSettings by remember { mutableStateOf(false) }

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
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "Conteo: $count",
                    style = MaterialTheme.typography.headlineLarge,
                )

                Button(
                    onClick = { viewModel.incrementCount() },
                    enabled = isConnected
                ) {
                    Text("Enviar +1")
                }

                Button(
                    onClick = { viewModel.resetCount() },
                    enabled = isConnected
                ) {
                    Text("Reiniciar")
                }

                Button(onClick = { showSettings = true }) {
                    Text("Settings")
                }

                if (isConnected) {
                    Text("Connected", color = Color.Green)
                } else {
                    Text("Disconnected", color = Color.Red)
                }
            }
        }

        if (showSettings) {
            SettingsDialog(
                onDismiss = { showSettings = false },
                onConnect = { ip, port ->
                    viewModel.connect(ip, port)
                    showSettings = false
                }
            )
        }

        error?.let {
            Snackbar(
                action = {
                    Button(onClick = { viewModel.clearError() }) {
                        Text("Dismiss")
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Text(text = it)
            }
        }
    }
}

@Composable
fun SettingsDialog(onDismiss: () -> Unit, onConnect: (String, Int) -> Unit) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val (savedIp, savedPort) = remember { settingsManager.getConnectionDetails() }

    var ip by remember { mutableStateOf(savedIp) }
    var port by remember { mutableStateOf(savedPort.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            Column {
                TextField(
                    value = ip,
                    onValueChange = { ip = it },
                    label = { Text("Server IP") }
                )
                TextField(
                    value = port,
                    onValueChange = { port = it },
                    label = { Text("Server Port") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val portInt = port.toIntOrNull()
                if (portInt != null) {
                    settingsManager.saveConnectionDetails(ip, portInt)
                    onConnect(ip, portInt)
                }
            }) {
                Text("Connect")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}