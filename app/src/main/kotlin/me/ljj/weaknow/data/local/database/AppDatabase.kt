package me.ljj.weaknow.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import me.ljj.weaknow.data.local.dao.LocationDao
import me.ljj.weaknow.data.local.entity.LocationConverters
import me.ljj.weaknow.data.local.entity.LocationEntity

@Database(
    entities = [LocationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(LocationConverters::class)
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
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }

    abstract fun locationDao(): LocationDao
}