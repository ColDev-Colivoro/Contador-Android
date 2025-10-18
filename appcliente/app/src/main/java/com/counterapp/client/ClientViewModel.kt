package com.counterapp.client

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsManager = SettingsManager(application)
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private lateinit var networkManager: NetworkManager

    init {
        setupNetworkManager()
    }

    private fun setupNetworkManager() {
        networkManager = NetworkManager(
            onMessageReceived = { message ->
                if (message == "RESET") {
                    _count.value = 0
                }
            },
            onConnectionStatusChanged = { connected ->
                _isConnected.value = connected
                if (!connected) {
                    _error.value = "Connection lost"
                }
            }
        )
    }

    fun connect(ip: String, port: Int) {
        viewModelScope.launch {
            networkManager.connect(ip, port)
        }
    }

    fun incrementCount() {
        if (_isConnected.value) {
            val newCount = _count.value + 1
            _count.value = newCount
            networkManager.sendMessage("COUNT:$newCount")
        } else {
            _error.value = "Not connected to server"
        }
    }

    fun resetCount() {
        if (_isConnected.value) {
            _count.value = 0
            networkManager.sendMessage("CMD:RESET")
        } else {
            _error.value = "Not connected to server"
        }
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        networkManager.disconnect()
    }
}