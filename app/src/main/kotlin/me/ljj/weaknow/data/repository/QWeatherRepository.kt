package me.ljj.weaknow.data.repository

import android.content.Context
import me.ljj.weaknow.core.constant.Key.CERT_SHA1
import me.ljj.weaknow.core.constant.Key.PACKAGE_NAME
import me.ljj.weaknow.core.constant.Key.QWEATHER_API_KEY
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.local.database.AppDatabase
import me.ljj.weaknow.data.local.entity.AirQualityEntity
import me.ljj.weaknow.data.local.entity.AlertEntity
import me.ljj.weaknow.data.local.entity.DailyEntity
import me.ljj.weaknow.data.local.entity.HourlyEntity
import me.ljj.weaknow.data.local.entity.NowEntity
import me.ljj.weaknow.data.local.entity.WeatherIndexEntity
import me.ljj.weaknow.data.remote.client.QWeatherApiClient
import me.ljj.weaknow.domain.response.AirQualityResponse
import me.ljj.weaknow.domain.response.CityLookupResponse
import me.ljj.weaknow.domain.response.DailyWeatherResponse
import me.ljj.weaknow.domain.response.HourlyWeatherResponse
import me.ljj.weaknow.domain.response.MessageTypeCode
import me.ljj.weaknow.domain.response.NowWeatherResponse
import me.ljj.weaknow.domain.response.NowWeatherWarningResponse
import me.ljj.weaknow.domain.response.WeatherIndexResponse
import me.ljj.weaknow.domain.response.WeatherIndexType
import kotlin.text.toInt

class QWeatherRepository(context: Context) {
    private val apiService = QWeatherApiClient.apiService
    private val databaseRepository = DatabaseRepository(AppDatabase.getDatabase(context))
    private val prefRepository = PrefRepository(context)

    /* 组合方法 */
    suspend fun syncNowWeather() {
        try {
            val locations = databaseRepository.locationDao().getLocations()
            if (locations != null) {
                for (location in locations) {
                    val nowResponse = getNowWeather(location.longitude, location.latitude)
                    if (nowResponse.isSuccess && nowResponse.getOrNull()?.code?.toInt() == 200) {
                        val now = nowResponse.getOrNull()?.now!!
                        val result = databaseRepository.nowDao().insertNow(
                            NowEntity(location.id, now)
                        )
                        if (result <= 0){
                            Logger.writeToFile(Logger.LogLevel.ERROR, "同步实时天气出错：插入${location.name}的数据失败")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.writeToFile(Logger.LogLevel.ERROR, "同步实时天气出错：${e.message}")
        }
    }

    suspend fun syncShortTermWeather() {
        try {
            val locations = databaseRepository.locationDao().getLocations()
            if (locations != null) {
                for (location in locations) {
                    // 逐小时天气
                    val hourlyResponse = getHourlyWeather(
                        prefRepository.getHourlyWeatherHours(),
                        location.longitude, location.latitude
                    )
                    if (hourlyResponse.isSuccess && hourlyResponse.getOrNull()?.code?.toInt() == 200) {
                        val hourly = hourlyResponse.getOrNull()?.hourly!!
                        val hourlyResult = databaseRepository.hourlyDao().insertHourly(
                            HourlyEntity(location.id, hourly)
                        )
                        if (hourlyResult <= 0){
                            Logger.writeToFile(Logger.LogLevel.ERROR, "同步逐小时天气出错：插入${location.name}的数据失败")
                        }
                    }
                    // 空气质量
                    val airQualityResponse = getAirQuality(location.longitude, location.latitude)
                    if (airQualityResponse.isSuccess && airQualityResponse.getOrNull()?.indexes?.isNotEmpty() == true) {
                        val airQuality = airQualityResponse.getOrNull()!!
                        val airQualityResult = databaseRepository.airQualityDao().insertAirQuality(
                            AirQualityEntity(location.id, airQuality.indexes, airQuality.pollutants)
                        )
                        if (airQualityResult <= 0){
                            Logger.writeToFile(Logger.LogLevel.ERROR, "同步空气质量出错：插入${location.name}的数据失败")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.writeToFile(Logger.LogLevel.ERROR, "同步短时天气出错：${e.message}")
        }
    }

    suspend fun syncMidTermWeather() {
        try {
            val locations = databaseRepository.locationDao().getLocations()
            if (locations != null) {
                for (location in locations) {
                    // 逐天天气
                    val dailyResponse = getDailyWeather(
                        prefRepository.getDailyWeatherDays(),
                        location.longitude, location.latitude
                    )
                    if (dailyResponse.isSuccess && dailyResponse.getOrNull()?.code?.toInt() == 200) {
                        val daily = dailyResponse.getOrNull()?.daily!!
                        val dailyResult = databaseRepository.dailyDao().insertDaily(
                            DailyEntity(location.id, daily)
                        )
                        if (dailyResult <= 0){
                            Logger.writeToFile(Logger.LogLevel.ERROR, "同步逐天天气出错：插入${location.name}的数据失败")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.writeToFile(Logger.LogLevel.ERROR, "同步中时天气出错：${e.message}")
        }
    }

    suspend fun syncLongTermWeather() {
        try {
            val locations = databaseRepository.locationDao().getLocations()
            if (locations != null) {
                for (location in locations) {
                    // 天气指数
                    val weatherIndexResponse = getWeatherIndices(
                        1,
                        location.longitude, location.latitude,
                        setOf(WeatherIndexType.ALL.value)
                    )
                    if (weatherIndexResponse.isSuccess && weatherIndexResponse.getOrNull()?.code?.toInt() == 200) {
                        val dailies = weatherIndexResponse.getOrNull()?.daily!!
                        if (dailies.isNotEmpty()) {
                            dailies.groupBy { it.type }.forEach { (type, dailyList) ->
                                val result = databaseRepository.weatherIndexDao().insertWeatherIndex(
                                    WeatherIndexEntity(location.id, type.toInt(), dailyList)
                                )
                                if (result <= 0) {
                                    Logger.d("同步${location.name}的生活指数失败：插入数据库失败")
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.writeToFile(Logger.LogLevel.ERROR, "同步长时天气出错：${e.message}")
        }
    }

    suspend fun syncNowWeatherWarning() {
        try {
            val locations = databaseRepository.locationDao().getLocations()
            if (locations != null) {
                for (location in locations) {
                    val nowWeatherWarningResponse = getNowWeatherWarning(location.longitude, location.latitude)
                    if (nowWeatherWarningResponse.isSuccess && nowWeatherWarningResponse.getOrNull()?.alerts?.isNotEmpty() == true) {
                        Logger.d("获取${location.name}的实时天气预警成功")
                        val alerts = nowWeatherWarningResponse.getOrNull()?.alerts!!
                        val attributions = nowWeatherWarningResponse.getOrNull()?.metadata?.attributions!!
                        for (alert in alerts) {
                            when (alert.messageType.code) {
                                MessageTypeCode.ALERT.value -> {
                                    val result = databaseRepository.alertDao().insertAlert(AlertEntity(
                                        location.id, alert, attributions
                                    ))
                                    if (result <=0 ) {
                                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步天气预警出错：插入${location.name}的数据失败\n${alert}")
                                    } else {
                                        Logger.d("插入${location.name}的天气预警成功")
                                    }
                                }
                                MessageTypeCode.UPDATE.value -> {
                                    val result = databaseRepository.alertDao().updateAlertWithSupersedes(AlertEntity(
                                        location.id, alert, attributions
                                    ), alert.messageType.supersedes)
                                    if (result <=0 ) {
                                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步天气预警出错：更新${location.name}的数据失败\n${alert}")
                                    } else {
                                        Logger.d("更新${location.name}的天气预警成功")
                                    }
                                }
                                MessageTypeCode.CANCEL.value -> {
                                    val result = databaseRepository.alertDao().deleteAlertsByAlertIds(alert.messageType.supersedes)
                                    if (result >0) {
                                        Logger.d("取消${location.name}的${alert.messageType.supersedes}的预警成功")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.writeToFile(Logger.LogLevel.ERROR, "同步天气预警出错：${e.message}")
        }
    }

    /* 原子方法 */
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

    suspend fun lookupCity(location: String, number: Int, lang: String = "zh"): Result<CityLookupResponse> {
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

    suspend fun getNowWeatherWarning(longitude: Double, latitude: Double, lang: String = "zh"): Result<NowWeatherWarningResponse> {
        return try {
            val response = apiService.getNowWeatherWarning(
                QWEATHER_API_KEY,
                PACKAGE_NAME,
                CERT_SHA1,
                longitude,
                latitude,
                lang
            )
            if (response.isSuccessful) {
                response.body()?.let { nowWeatherWarningResponse ->
                    Result.success(nowWeatherWarningResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}