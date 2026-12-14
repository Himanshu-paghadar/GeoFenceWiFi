package com.example.geofencewifi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.util.Log

class WiFiStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == WifiManager.WIFI_STATE_CHANGED_ACTION ||
            action == WifiManager.NETWORK_STATE_CHANGED_ACTION) {
            val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val isEnabled = wifiManager.isWifiEnabled
            Log.d("WiFiStateReceiver", "WiFi state changed: $isEnabled")
        }
    }
}