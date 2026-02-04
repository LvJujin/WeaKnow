package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.AirQualityEntity

@Dao
interface AirQualityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAirQuality(airQuality: AirQualityEntity): Long

    @Query("SELECT * FROM air_quality WHERE locationId = :locationId")
    suspend fun getAirQualityByLocationId(locationId: Int): AirQualityEntity?

    @Query("DELETE FROM air_quality WHERE locationId = :locationId")
    suspend fun deleteAirQualityByLocationId(locationId: Int): Int
}