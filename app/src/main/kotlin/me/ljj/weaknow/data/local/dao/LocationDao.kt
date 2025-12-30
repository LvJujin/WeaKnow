package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.LocationEntity

@Dao
interface LocationDao {
    @Insert
    suspend fun insertLocation(location: LocationEntity): Long

    @Query("DELETE FROM locations WHERE id = :id")
    suspend fun deleteLocationById(id: Int): Int

    @Query("SELECT * FROM locations")
    suspend fun getLocations(): List<LocationEntity>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Int): LocationEntity
}