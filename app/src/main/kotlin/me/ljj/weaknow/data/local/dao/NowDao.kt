package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import me.ljj.weaknow.data.local.entity.NowEntity

@Dao
interface NowDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNow(weather: NowEntity): Long

    @Query("SELECT * FROM now WHERE locationId = :locationId")
    suspend fun getNowByLocationId(locationId: Int): NowEntity?

    @Query("DELETE FROM now WHERE locationId = :locationId")
    suspend fun deleteNowByLocationId(locationId: Int): Int
}