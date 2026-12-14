package com.example.geofencewifi

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.location.Location
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

import com.example.geofencewifi.utils.GeofenceHelper

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
        if (geofencingEvent.hasError()) {
            Log.e("GeoFenceBroadcastReceiver", "Geofencing error: ${geofencingEvent.errorCode}")
            return
        }

        val geofenceTransition = geofencingEvent.geofenceTransition
        val triggeringGeofences = geofencingEvent.triggeringGeofences ?: emptyList()

        when (geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Log.d("GeoFenceBroadcastReceiver", "ENTERED geofence: ${triggeringGeofences.map { it.requestId }}")
                handleEnter(context, triggeringGeofences)
            }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Log.d("GeoFenceBroadcastReceiver", "EXITED geofence: ${triggeringGeofences.map { it.requestId }}")
                // Optionally handle exit - leave WiFi on for convenience
            }
            Geofence.GEOFENCE_TRANSITION_DWELL -> {
                Log.d("GeoFenceBroadcastReceiver", "DWELL in geofence: ${triggeringGeofences.map { it.requestId }}")
            }
            else -> Log.e("GeoFenceBroadcastReceiver", "Unknown transition: $geofenceTransition")
        }
    }

    private fun handleEnter(context: Context, triggeringGeofences: List<Geofence>) {
        receiverScope.launch {
            try {
                val ids = triggeringGeofences.map { it.requestId.toLongOrNull() }.filterNotNull()

                // Enable WiFi
                val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
                if (!wifiManager.isWifiEnabled) {
                    wifiManager.isWifiEnabled = true
                    Log.d("GeoFenceBroadcastReceiver", "WiFi enabled on geofence entry")
                }

                // Show persistent notification
                showHomeNotification(context)
            } catch (e: Exception) {
                Log.e("GeoFenceBroadcastReceiver", "Error handling enter: ${e.message}")
            }
        }
    }

    private fun showHomeNotification(context: Context) {
        val notificationManager = NotificationManagerCompat.from(context)
        val channelId = "geofence_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Home Geofence Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when you arrive home"
                enableLights(true)
                lightColor = android.graphics.Color.GREEN
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .run {
                setContentIntent(
                    android.app.PendingIntent.getActivity(
                        context,
                        0,
                        Intent(context, com.example.geofencewifi.ui.MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                    )
                )
                build()
            }.contentIntent

        val settingsIntent = Intent(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS)
        val settingsPendingIntent = android.app.PendingIntent.getActivity(
            context,
            1,
            settingsIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🏠 Home Detected!")
            .setContentText("WiFi turned on automatically. Tap to open mobile data settings.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(contentIntent)
            .addAction(
                R.drawable.ic_wifi,
                "Mobile Data Settings",
                settingsPendingIntent
            )
            .build()

        notificationManager.notify(GeofenceHelper.NOTIFICATION_ID, notification)
    }

    companion object {
        const val ACTION_GEOFENCE_ENTER = "com.example.geofencewifi.GEOFENCE_ENTER"
        const val ACTION_GEOFENCE_EXIT = "com.example.geofencewifi.GEOFENCE_EXIT"
    }
}