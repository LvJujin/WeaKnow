package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location")
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val isDefault: Boolean = false,
    val longitude: Double,
    val latitude: Double,
    val province: String,
    val city: String,
    val district: String = ""
)