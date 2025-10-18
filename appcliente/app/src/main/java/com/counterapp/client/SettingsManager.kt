package com.counterapp.client

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("counter_app_prefs", Context.MODE_PRIVATE)

    fun saveConnectionDetails(ip: String, port: Int) {
        prefs.edit().putString("ip_address", ip).apply()
        prefs.edit().putInt("port", port).apply()
    }

    fun getConnectionDetails(): Pair<String, Int> {
        val ip = prefs.getString("ip_address", "192.168.1.10") ?: "192.168.1.10"
        val port = prefs.getInt("port", 5000)
        return Pair(ip, port)
    }
}