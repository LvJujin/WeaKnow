package me.ljj.weaknow.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import me.ljj.weaknow.domain.response.Now

@Entity(tableName = "now")
data class NowEntity(
    @PrimaryKey val locationId: Int,
    @Embedded val now: Now
)