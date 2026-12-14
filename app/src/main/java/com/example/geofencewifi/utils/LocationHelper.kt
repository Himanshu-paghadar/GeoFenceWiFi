package com.example.geofencewifi.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.OnSuccessListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LocationHelper private constructor(
    private val context: Context,
    private val fusedClient: FusedLocationProviderClient
) {

    private val helperScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private constructor(context: Context) : this(
        context,
        LocationServices.getFusedLocationProviderClient(context)
    )

    companion object {
        @Volatile private var instance: LocationHelper? = null

        fun getInstance(context: Context): LocationHelper {
            return instance ?: synchronized(this) {
                instance ?: LocationHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    /** Get last known location (fast, may be stale) */
    suspend fun getLastKnownLocation(): Location? = fusedClient.lastLocation.await()

    /** Request current location with high accuracy */
    suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) {
            Log.w("LocationHelper", "No location permission")
            return null
        }

        val locationRequest = com.google.android.gms.location.LocationRequest.create().apply {
            priority = com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
            numUpdates = 1
        }

        return try {
            fusedClient.getCurrentLocation(
                com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY,
                null
            ).await()
        } catch (e: Exception) {
            Log.e("LocationHelper", "Error getting current location: ${e.message}")
            null
        }
    }

    fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestLocationPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            requestCode
        )
    }
}