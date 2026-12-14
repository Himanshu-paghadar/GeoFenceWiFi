package com.example.geofencewifi.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface GeofenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(geofence: GeofenceEntity): Long

    @Update
    suspend fun update(geofence: GeofenceEntity): Int

    @Query("DELETE FROM geofences WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM geofences WHERE id = :id")
    fun getById(id: Long): LiveData<GeofenceEntity?>

    @Query("SELECT * FROM geofences WHERE isActive = 1")
    fun getActiveGeofences(): LiveData<List<GeofenceEntity>>

    @Query("SELECT * FROM geofences")
    fun getAllGeofences(): LiveData<List<GeofenceEntity>>

    @Query("UPDATE geofences SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean): Int

    // For synchronous access in coroutines
    @Query("SELECT * FROM geofences WHERE isActive = 1")
    suspend fun getActiveGeofencesSync(): List<GeofenceEntity>
}