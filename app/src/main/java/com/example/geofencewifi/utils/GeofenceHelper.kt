package com.example.geofencewifi.utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.example.geofencewifi.GeofenceBroadcastReceiver
import com.example.geofencewifi.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GeofenceHelper private constructor(
    private val context: Context,
    private val geofencingClient: GeofencingClient
) {

    private val LOGE_FENCE_TAG = "GeoFenceWiFi"
    private val helperScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        // Notification channel ID
        const val NOTIFICATION_CHANNEL_ID = "geofence_channel"
        const val NOTIFICATION_ID = 1001

        // Hardcoded home geofence - computed from user's 4 corner coordinates
        // Corners: 21.231206,70.398670  | 21.231116,70.398700  | 21.231075,70.398532  | 21.231154,70.398504
        // Center: 21.23113775, 70.3986015  Radius: ~110.5m (max corner distance ~10.5m + 100m buffer)
        const val HOME_LATITUDE = 21.23113775
        const val HOME_LONGITUDE = 70.3986015
        const val HOME_RADIUS_METERS = 110.5f
        private const val HOME_GEOFENCE_ID = "home_geofence"

        @Volatile private var instance: GeofenceHelper? = null
        @Volatile private var isMonitoringActive = false

        fun getInstance(context: Context): GeofenceHelper {
            return instance ?: synchronized(this) {
                instance ?: GeofenceHelper(context.applicationContext).also { instance = it }
            }
        }

        fun isMonitoring(context: Context): Boolean {
            return isMonitoringActive
        }

        fun restartMonitoring(context: Context) {
            val helper = getInstance(context)
            helper.stopAllGeofences()
            helper.startMonitoring()
        }

        fun startMonitoring(context: Context) {
            getInstance(context).startMonitoring()
        }

        fun stopMonitoring(context: Context) {
            getInstance(context).stopAllGeofences()
        }

        private constructor(context: Context) : this(
            context,
            LocationServices.getGeofencingClient(context.applicationContext)
        )
    }

    // Start monitoring the hardcoded home geofence
    fun startMonitoring() {
        helperScope.launch {
            val geofence = buildHomeGeofence()
            val geofences = listOf(geofence)

            val request = GeofencingRequest.Builder().apply {
                setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                addGeofences(geofences)
            }.build()

            val pendingIntent = getGeofencePendingIntent()

            geofencingClient.addGeofences(request, pendingIntent)
                .addOnSuccessListener {
                    Log.d(LOGE_FENCE_TAG, "Home geofence added successfully")
                    isMonitoringActive = true
                }
                .addOnFailureListener { e ->
                    Log.e(LOGE_FENCE_TAG, "Failed to add home geofence: ${e.message}")
                    isMonitoringActive = false
                }
        }
    }

    fun stopAllGeofences() {
        val pendingIntent = getGeofencePendingIntent()
        geofencingClient.removeGeofences(pendingIntent)
            .addOnSuccessListener {
                Log.d(LOGE_FENCE_TAG, "Geofences removed successfully")
                isMonitoringActive = false
            }
            .addOnFailureListener { e ->
                Log.e(LOGE_FENCE_TAG, "Failed to remove geofences: ${e.message}")
            }
    }

    /** Build the hardcoded home geofence */
    private fun buildHomeGeofence(): Geofence {
        return Geofence.Builder()
            .setRequestId(HOME_GEOFENCE_ID)
            .setCircularRegion(HOME_LATITUDE, HOME_LONGITUDE, HOME_RADIUS_METERS)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()
    }

    private fun getGeofencePendingIntent(): PendingIntent {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Handle geofence transitions received from broadcast receiver */
    fun handleGeofenceTransition(
        geofenceTransition: Int,
        triggeringGeofences: List<Geofence>
    ) {
        Log.d(LOGE_FENCE_TAG, "Geofence transition: $geofenceTransition")

        when (geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Log.d(LOGE_FENCE_TAG, "ENTERED home geofence")
                enableWifiAndNotify()
            }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Log.d(LOGE_FENCE_TAG, "EXITED home geofence")
                // Optionally disable WiFi or leave it - we leave WiFi on for convenience
            }
            else -> Log.e(LOGE_FENCE_TAG, "Unknown geofence transition: $geofenceTransition")
        }
    }

    private fun enableWifiAndNotify() {
        val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
        val wasEnabled = wifiManager.isWifiEnabled

        if (!wasEnabled) {
            wifiManager.isWifiEnabled = true
            Log.d(LOGE_FENCE_TAG, "WiFi enabled on geofence entry")
        }

        showHomeNotification(enabled = true)
    }

    private fun showHomeNotification(enabled: Boolean) {
        val channelId = NOTIFICATION_CHANNEL_ID
        val notificationManager = NotificationManagerCompat.from(context)

        // Create notification channel (Android 8+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                context.getString(R.string.channel_name),
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_description)
                enableLights(true)
                lightColor = android.graphics.Color.GREEN
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, com.example.geofencewifi.ui.MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Open Mobile Data settings - this is the key action for user
        val settingsIntent = Intent(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS)
        val settingsPendingIntent = PendingIntent.getActivity(
            context,
            1,
            settingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_home_title))
            .setContentText(context.getString(R.string.notification_home_body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(contentIntent)
            .addAction(androidx.core.app.NotificationCompat.Action(
                R.drawable.ic_wifi,
                context.getString(R.string.action_wifi_settings),
                settingsPendingIntent
            ))
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun dismissHomeNotification() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    // Manual GPS-based fallback geofence checking (works offline)
    fun startGpsFallbackMonitoring(locationCallback: LocationCallback) {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 60000L // 1 minute
            fastestInterval = 30000L
            smallestDisplacementMeters = 10f
        }

        LocationServices.getFusedLocationProviderClient(context)
            .requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
    }

    fun stopGpsFallbackMonitoring(locationCallback: LocationCallback) {
        LocationServices.getFusedLocationProviderClient(context)
            .removeLocationUpdates(locationCallback)
    }
}