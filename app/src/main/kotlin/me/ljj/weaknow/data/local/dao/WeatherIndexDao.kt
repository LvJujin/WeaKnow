package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.WeatherIndexEntity

@Dao
interface WeatherIndexDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherIndex(weatherIndex: WeatherIndexEntity): Long

    @Query("SELECT * FROM weather_index WHERE locationId = :locationId AND type = :type")
    suspend fun getWeatherIndexByLocationIdAndType(locationId: Int, type: Int): WeatherIndexEntity

    @Query("DELETE FROM weather_index WHERE locationId = :locationId")
    suspend fun deleteWeatherIndexByLocationId(locationId: Int): Int
}