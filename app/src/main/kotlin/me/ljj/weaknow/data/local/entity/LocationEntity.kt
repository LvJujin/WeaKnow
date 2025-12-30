package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val isDefault: Boolean = false,
    val latitude: Double,
    val longitude: Double,
    val province: String,
    val city: String,
    val district: String = ""
)