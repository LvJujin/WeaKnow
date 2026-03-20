package me.ljj.weaknow.data.repository

import me.ljj.weaknow.data.local.database.AppDatabase

class DatabaseRepository(
    private val database: AppDatabase
) {
    fun locationDao() = database.locationDao()
    fun nowDao() = database.nowDao()
    fun hourlyDao() = database.hourlyDao()
    fun dailyDao() = database.dailyDao()
    fun airQualityDao() = database.airQualityDao()
    fun weatherIndexDao() = database.weatherIndexDao()
    fun alertDao() = database.alertDao()
}