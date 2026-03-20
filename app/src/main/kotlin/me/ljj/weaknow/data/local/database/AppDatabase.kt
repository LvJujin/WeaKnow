package me.ljj.weaknow.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import me.ljj.weaknow.data.local.dao.AirQualityDao
import me.ljj.weaknow.data.local.dao.AlertDao
import me.ljj.weaknow.data.local.dao.DailyDao
import me.ljj.weaknow.data.local.dao.HourlyDao
import me.ljj.weaknow.data.local.dao.LocationDao
import me.ljj.weaknow.data.local.dao.NowDao
import me.ljj.weaknow.data.local.dao.WeatherIndexDao
import me.ljj.weaknow.data.local.entity.AirQualityConverters
import me.ljj.weaknow.data.local.entity.AirQualityEntity
import me.ljj.weaknow.data.local.entity.AlertConverters
import me.ljj.weaknow.data.local.entity.AlertEntity
import me.ljj.weaknow.data.local.entity.DailyConverters
import me.ljj.weaknow.data.local.entity.DailyEntity
import me.ljj.weaknow.data.local.entity.HourlyConverters
import me.ljj.weaknow.data.local.entity.HourlyEntity
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.data.local.entity.NowEntity
import me.ljj.weaknow.data.local.entity.WeatherIndexConverters
import me.ljj.weaknow.data.local.entity.WeatherIndexEntity

@Database(
    entities = [LocationEntity::class, NowEntity::class, HourlyEntity::class, DailyEntity::class, AirQualityEntity::class, WeatherIndexEntity::class, AlertEntity::class],
    version = 7,
    exportSchema = false
)
@TypeConverters(HourlyConverters::class, DailyConverters::class, AirQualityConverters::class,
    WeatherIndexConverters::class, AlertConverters::class)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "weaknow"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    abstract fun locationDao(): LocationDao
    abstract fun nowDao(): NowDao
    abstract fun hourlyDao(): HourlyDao
    abstract fun dailyDao(): DailyDao
    abstract fun airQualityDao(): AirQualityDao
    abstract fun weatherIndexDao(): WeatherIndexDao
    abstract fun alertDao(): AlertDao
}