package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.LocationEntity

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity): Long

    @Query("DELETE FROM location WHERE id = :id")
    suspend fun deleteLocationById(id: Int): Int

    @Query("SELECT * FROM location")
    suspend fun getLocations(): List<LocationEntity>?

    @Query("SELECT * FROM location WHERE id = :id")
    suspend fun getLocationById(id: Int): LocationEntity?
}