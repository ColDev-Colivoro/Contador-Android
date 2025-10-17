package com.example.app_cliente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SensorViewModel : ViewModel() {

    // Estado interno del contador
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    private val networkClient = NetworkClient()

    /**
     * Incrementa el contador y envía el nuevo valor al Dashboard.
     */
    fun incrementAndSendCount() {
        // Incrementa el contador
        val newCount = _count.value + 1
        _count.value = newCount

        // Lanza una corrutina para enviar el dato sin bloquear el hilo principal
        viewModelScope.launch {
            networkClient.sendCount(newCount)
        }
    }

    /**
     * Procesa la señal de reinicio (si es necesario).
     * Nota: En esta etapa, el Dashboard no se ha implementado, pero se prepara el método.
     */
    fun resetCount() {
        _count.value = 0
        viewModelScope.launch {
            networkClient.sendCount(0) // Informar al Dashboard del reinicio
        }
    }
}