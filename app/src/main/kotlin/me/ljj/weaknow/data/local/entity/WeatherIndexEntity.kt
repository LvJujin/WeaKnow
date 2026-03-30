package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import me.ljj.weaknow.domain.response.WeatherIndexDaily

@Entity(
    tableName = "weather_index",
    primaryKeys = ["locationId", "type"],
    foreignKeys = [
        ForeignKey(
            entity = LocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ]
)
data class WeatherIndexEntity(
    val locationId: Int,
    val type: Int,
    val daily: List<WeatherIndexDaily>
)

class WeatherIndexConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromWeatherIndexDailyList(dailies: List<WeatherIndexDaily>): String {
        return gson.toJson(dailies)
    }

    @TypeConverter
    fun toWeatherIndexDailyList(json: String): List<WeatherIndexDaily> {
        val type = object : TypeToken<List<WeatherIndexDaily>>() {}.type
        return gson.fromJson(json, type)
    }
}