package me.ljj.weaknow.data.local.dao

import androidx.room.Insert
import me.ljj.weaknow.data.local.entity.LocationEntity

interface LocationDao {
    @Insert
    suspend fun insertLocation(location: LocationEntity): Long
}