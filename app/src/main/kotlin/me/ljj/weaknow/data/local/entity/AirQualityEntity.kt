package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import me.ljj.weaknow.domain.response.AirQualityIndex
import me.ljj.weaknow.domain.response.Pollutant

@Entity(
    tableName = "air_quality",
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
data class AirQualityEntity(
    @PrimaryKey val locationId: Int,
    val indexes: List<AirQualityIndex> = emptyList(),
    val pollutants: List<Pollutant> = emptyList()
)

class AirQualityConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromAirQualityIndexList(indexes: List<AirQualityIndex>): String {
        return gson.toJson(indexes)
    }

    @TypeConverter
    fun toAirQualityIndexList(json: String): List<AirQualityIndex> {
        val type = object : TypeToken<List<AirQualityIndex>>() {}.type
        return gson.fromJson(json, type)
    }

    @TypeConverter
    fun fromPollutantList(pollutants: List<Pollutant>): String {
        return gson.toJson(pollutants)
    }

    @TypeConverter
    fun toPollutantList(json: String): List<Pollutant> {
        val type = object : TypeToken<List<Pollutant>>() {}.type
        return gson.fromJson(json, type)
    }
}