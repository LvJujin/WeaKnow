package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.DailyEntity

@Dao
interface DailyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDaily(daily: DailyEntity): Long

    @Query("SELECT * FROM daily WHERE locationId = :locationId")
    suspend fun getDailyByLocationId(locationId: Int): DailyEntity?

    @Query("DELETE FROM daily WHERE locationId = :locationId")
    suspend fun deleteDailyByLocationId(locationId: Int): Int
}