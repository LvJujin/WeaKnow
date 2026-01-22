package me.ljj.weaknow.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import me.ljj.weaknow.core.constant.Pref
import me.ljj.weaknow.core.constant.Setting

class PrefRepository(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        Pref.SETTING,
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
            putBoolean(Setting.WeatherIconType.key, isFill)
        }
    }

    fun changeHourlyWeatherHours(hours: Int) {
        sharedPreferences.edit {
            putInt(Setting.HourlyWeatherHours.key, hours)
        }
    }

    fun changeDailyWeatherDays(days: Int) {
        sharedPreferences.edit {
            putInt(Setting.DailyWeatherDays.key, days)
        }
    }

    fun getWeatherIconType(): Boolean {
        return sharedPreferences.getBoolean(Setting.WeatherIconType.key, Setting.WeatherIconType.selection.default.value)
    }

    fun getHourlyWeatherHours(): Int {
        return sharedPreferences.getInt(Setting.HourlyWeatherHours.key, Setting.HourlyWeatherHours.selection.default.value)
    }

    fun getDailyWeatherDays(): Int {
        return sharedPreferences.getInt(Setting.DailyWeatherDays.key, Setting.DailyWeatherDays.selection.default.value)
    }
}