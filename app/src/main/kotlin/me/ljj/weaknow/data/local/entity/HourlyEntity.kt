package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import me.ljj.weaknow.domain.response.Hourly

@Entity(
    tableName = "hourly",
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
data class HourlyEntity(
    @PrimaryKey val locationId: Int,
    val hourlies: List<Hourly>
)

class HourlyConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromHourlyList(hourlies: List<Hourly>): String {
        return gson.toJson(hourlies)
    }

    @TypeConverter
    fun toHourlyList(json: String): List<Hourly> {
        val type = object : TypeToken<List<Hourly>>() {}.type
        return gson.fromJson(json, type)
    }
}