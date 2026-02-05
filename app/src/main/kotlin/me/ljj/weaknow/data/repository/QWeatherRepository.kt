package me.ljj.weaknow.data.repository

import me.ljj.weaknow.core.constant.Key.CERT_SHA1
import me.ljj.weaknow.core.constant.Key.PACKAGE_NAME
import me.ljj.weaknow.core.constant.Key.QWEATHER_API_KEY
import me.ljj.weaknow.data.remote.client.QWeatherApiClient
import me.ljj.weaknow.domain.response.AirQualityResponse
import me.ljj.weaknow.domain.response.CityLookupResponse
import me.ljj.weaknow.domain.response.DailyWeatherResponse
import me.ljj.weaknow.domain.response.HourlyWeatherResponse
import me.ljj.weaknow.domain.response.NowWeatherResponse
import me.ljj.weaknow.domain.response.WeatherIndexResponse

class QWeatherRepository() {
    private val apiService = QWeatherApiClient.apiService

    suspend fun getNowWeather(longitude: Double, latitude: Double): Result<NowWeatherResponse> {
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

    suspend fun getDailyWeather(days: Int, longitude: Double, latitude: Double): Result<DailyWeatherResponse> {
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

    suspend fun getHourlyWeather(hours: Int, longitude: Double, latitude: Double): Result<HourlyWeatherResponse> {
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

    suspend fun getAirQuality(longitude: Double, latitude: Double): Result<AirQualityResponse> {
        return try {
            val response = apiService.getAirQuality(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                longitude,
                latitude
            )
            if (response.isSuccessful) {
                response.body()?.let { airQualityResponse ->
                    Result.success(airQualityResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeatherIndices(days: Int, longitude: Double, latitude: Double, type: Set<Int>): Result<WeatherIndexResponse> {
        return try {
            val response = apiService.getWeatherIndices(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                "${days}d",
                "${longitude},${latitude}",
                type.joinToString(",")
            )
            if (response.isSuccessful) {
                response.body()?.let { weatherIndexResponse ->
                    Result.success(weatherIndexResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}