package me.ljj.weaknow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import me.ljj.weaknow.domain.response.Alert

@Entity(
    tableName = "alert",
    primaryKeys = ["locationId", "alertId"],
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
data class AlertEntity(
    val locationId: Int,
    val alertId: String,
    val alert: Alert,
    val attributions: List<String>,
) {
    constructor(locationId: Int, alert: Alert, attributions: List<String>) : this(
        locationId,
        alert.id,
        alert,
        attributions
    )
}

class AlertConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromAlert(alert: Alert): String {
        return gson.toJson(alert)
    }

    @TypeConverter
    fun toAlert(json: String): Alert {
        return gson.fromJson(json, Alert::class.java)
    }

    @TypeConverter
    fun fromAttributionsList(attributions: List<String>): String {
        return gson.toJson(attributions)
    }

    @TypeConverter
    fun toAttributionsList(json: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type)
    }
}