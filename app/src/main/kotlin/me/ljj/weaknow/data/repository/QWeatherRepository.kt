package me.ljj.weaknow.data.repository

import me.ljj.weaknow.data.remote.client.QWeatherApiClient
import me.ljj.weaknow.domain.model.CityLookupResponse
import me.ljj.weaknow.domain.model.DailyWeatherResponse
import me.ljj.weaknow.domain.model.HourlyWeatherResponse
import me.ljj.weaknow.domain.model.NowWeatherResponse

class QWeatherRepository() {
    companion object {
        private const val QWEATHER_API_KEY = "e2fde5091e7b485684da8b6aba7baf85"
        private const val PACKAGE_NAME = "me.ljj.weaknow"
        private const val CERT_SHA1 = "91:E6:23:B0:97:93:14:82:40:24:7A:D3:50:3B:59:A3:7C:E8:61:16"
    }

    private val apiService = QWeatherApiClient.apiService

    suspend fun getNowWeather(latitude: Double, longitude: Double): Result<NowWeatherResponse> {
        return try {
            val location = "$longitude,$latitude"
            val response = apiService.getNowWeather(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                location
            )
            if (response.isSuccessful) {
                response.body()?.let { nowWeatherResponse ->
                    Result.success(nowWeatherResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDailyWeather(days: Int, latitude: Double, longitude: Double): Result<DailyWeatherResponse> {
        return try {
            val location = "$longitude,$latitude"
            val response = apiService.getDailyWeather(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                "${days}d",
                location
            )
            if (response.isSuccessful) {
                response.body()?.let { dailyWeatherResponse ->
                    Result.success(dailyWeatherResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHourlyWeather(hours: Int, latitude: Double, longitude: Double): Result<HourlyWeatherResponse> {
        return try {
            val location = "$longitude,$latitude"
            val response = apiService.getHourlyWeather(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                "${hours}h",
                location
            )
            if (response.isSuccessful) {
                response.body()?.let { hourlyWeatherResponse ->
                    Result.success(hourlyWeatherResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun lookupCity(location: String, number: Int, lang: String): Result<CityLookupResponse> {
        return try {
            val response = apiService.lookupCity(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                location,
                number,
                lang
            )
            if (response.isSuccessful) {
                response.body()?.let { cityLookupResponse ->
                    Result.success(cityLookupResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}