package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.HourlyEntity

@Dao
interface HourlyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHourly(hourly: HourlyEntity): Long

    @Query("SELECT * FROM hourly WHERE locationId = :locationId")
    suspend fun getHourlyByLocationId(locationId: Int): HourlyEntity?

    @Query("DELETE FROM hourly WHERE locationId = :locationId")
    suspend fun deleteHourlyByLocationId(locationId: Int): Int
}