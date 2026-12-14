package com.example.geofencewifi

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.NotificationManagerService
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.RemoteServiceConnection
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.geofencewifi.data.AppDatabase
import com.example.geofencewifi.data.GeofenceEntity
import com.example.geofencewifi.utils.GeofenceHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GeofenceMonitoringService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun startForegroundWithNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "geofence_service_channel"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "GeoFence Monitoring",
                    NotificationManager.IMPORTANCE_LOW
                )
                getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
            }
        }

        val notification = Notification.Builder(this, "geofence_service_channel")
            .setContentTitle("GeoFence Monitor")
            .setContentText("Monitoring geofences...")
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationManager.PRIORITY_LOW)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    // Expose geofence data access
    companion object {
        private val serviceScopePrivate = serviceScope

        fun getDatabase(context: Context): AppDatabase = AppDatabase.getDatabase(context)
    }
}
