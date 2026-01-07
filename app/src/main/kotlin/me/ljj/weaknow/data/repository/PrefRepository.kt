package me.ljj.weaknow.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import me.ljj.weaknow.R
import me.ljj.weaknow.core.constant.Settings

class PrefRepository(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        context.getString(R.string.pref_setting),
        Context.MODE_PRIVATE
    )

    fun saveCurrentPageIndex(index: Int) {
        sharedPreferences.edit {
            putInt("current_page_index", index)
        }
    }

    fun getCurrentPageIndex(): Int {
        return sharedPreferences.getInt("current_page_index", 0)
    }

    fun changeWeatherIconType(isFill: Boolean) {
        sharedPreferences.edit {
            putBoolean(Settings.WeatherIconType.key, isFill)
        }
    }

    fun getWeatherIconType(): Boolean {
        return sharedPreferences.getBoolean(Settings.WeatherIconType.key, true)
    }
}