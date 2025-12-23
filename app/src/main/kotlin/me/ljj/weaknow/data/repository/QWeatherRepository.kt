package me.ljj.weaknow.data.repository

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.ljj.weaknow.core.util.LogUtil.Companion.TAG
import me.ljj.weaknow.data.remote.client.WeatherApiClient
import me.ljj.weaknow.domain.model.WeatherResponse

class QWeatherRepository() {
    companion object {
        private const val QWEATHER_API_KEY = "e2fde5091e7b485684da8b6aba7baf85"
        private const val PACKAGE_NAME = "me.ljj.weaknow"
        private const val CERT_SHA1 = "91:E6:23:B0:97:93:14:82:40:24:7A:D3:50:3B:59:A3:7C:E8:61:16"
    }

    private val apiService = WeatherApiClient.apiService

    suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val location = "$longitude,$latitude"
                val response = apiService.getCurrentWeather(QWEATHER_API_KEY, PACKAGE_NAME, CERT_SHA1, location)
                Log.d(TAG, "getCurrentWeather: \n" + "天气：${response.body()?.now?.text}")
                if (response.isSuccessful) {
                    response.body()?.let { weatherResponse ->
                        Result.success(weatherResponse)
                    } ?: Result.failure(Exception("空白的响应"))
                } else {
                    Result.failure(Exception("API错误: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}