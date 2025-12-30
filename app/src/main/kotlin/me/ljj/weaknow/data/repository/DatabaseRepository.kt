package me.ljj.weaknow.data.repository

import me.ljj.weaknow.data.local.database.AppDatabase

class DatabaseRepository(
    private val database: AppDatabase
) {
    fun locationDao() = database.locationDao()
}