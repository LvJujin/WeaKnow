package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import me.ljj.weaknow.domain.model.Now

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val isDefault: Boolean = false,
    val latitude: Double,
    val longitude: Double,
    val province: String,
    val city: String,
    val district: String = "",
    val latestWeather: Now
)

class LocationConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromNow(now: Now): String {
        return gson.toJson(now)
    }

    @TypeConverter
    fun toNow(json: String): Now {
        return gson.fromJson(json, Now::class.java)
    }
}