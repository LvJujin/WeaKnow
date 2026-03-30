package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import me.ljj.weaknow.domain.response.Daily

@Entity(
    tableName = "daily",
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
data class DailyEntity(
    @PrimaryKey val locationId: Int,
    val dailies: List<Daily>
)

class DailyConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromDailyList(dailies: List<Daily>): String {
        return gson.toJson(dailies)
    }

    @TypeConverter
    fun toDailyList(json: String): List<Daily> {
        val type = object : TypeToken<List<Daily>>() {}.type
        return gson.fromJson(json, type)
    }
}