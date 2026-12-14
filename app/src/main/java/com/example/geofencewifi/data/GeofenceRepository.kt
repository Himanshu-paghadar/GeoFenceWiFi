package com.example.geofencewifi.data

import android.app.Application
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeofenceRepository(private val dao: GeofenceDao) {

    // Expose LiveData for UI observation
    val allGeofences: LiveData<List<GeofenceEntity>> = dao.getAllGeofences()
    val activeGeofences: LiveData<List<GeofenceEntity>> = dao.getActiveGeofences()

    suspend fun insert(geofence: GeofenceEntity): Long = dao.insert(geofence)

    suspend fun update(geofence: GeofenceEntity): Int = dao.update(geofence)

    suspend fun delete(id: Long): Int = dao.deleteById(id)

    suspend fun setActive(id: Long, active: Boolean): Int = dao.setActive(id, active)

    companion object {
        @Volatile private var INSTANCE: GeofenceRepository? = null

        fun getRepository(application: Application): GeofenceRepository {
            return INSTANCE ?: synchronized(this) {
                val database = AppDatabase.getDatabase(application)
                val instance = GeofenceRepository(database.geofenceDao())
                INSTANCE = instance
                instance
            }
        }
    }
}