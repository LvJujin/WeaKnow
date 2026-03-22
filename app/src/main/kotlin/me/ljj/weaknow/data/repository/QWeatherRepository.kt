package me.ljj.weaknow.data.repository

import android.content.Context
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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
import me.ljj.weaknow.domain.response.WeatherWarningResponse
import me.ljj.weaknow.domain.response.WeatherIndexResponse
import me.ljj.weaknow.domain.response.WeatherIndexType
import kotlin.text.toInt

class QWeatherRepository(context: Context) {
    private val apiService = QWeatherApiClient.apiService
    private val databaseRepository = DatabaseRepository(AppDatabase.getDatabase(context))
    private val prefRepository = PrefRepository(context)

    /* 组合方法 */
    suspend fun syncRealTimeWeather() {
        val locations = databaseRepository.locationDao().getLocations()
        if (locations.isNullOrEmpty()) return
        coroutineScope {
            val deferredList = locations.map { location ->
                async {
                    try {
                        coroutineScope {
                            val nowDeferred = async { syncNowForLocation(location.id) }
                            val warningDeferred = async { syncWeatherWarningForLocation(location.id) }
                            awaitAll(nowDeferred, warningDeferred)
                        }
                        Logger.d("成功同步${location.name}的实时天气")
                    } catch (e: Exception) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的实时天气失败：${e.message}")
                    }
                }
            }
            awaitAll(*deferredList.toTypedArray())
            Logger.writeToFile(Logger.LogLevel.INFO, "实时天气同步完成")
        }
    }

    suspend fun syncShortTermWeather() {
        val locations = databaseRepository.locationDao().getLocations()
        val hours = prefRepository.getHourlyWeatherHours()
        if (locations.isNullOrEmpty()) return
        coroutineScope {
            val deferredList = locations.map { location ->
                async {
                    try {
                        coroutineScope {
                            val hourlyDeferred = async { syncHourlyForLocation(location.id, hours) }
                            val airQualityDeferred = async { syncAirQualityForLocation(location.id) }
                            awaitAll(hourlyDeferred, airQualityDeferred)
                        }
                        Logger.d("成功同步${location.name}的短时天气")
                    } catch (e: Exception) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的短时天气失败：${e.message}")
                    }
                }
            }
            awaitAll(*deferredList.toTypedArray())
            Logger.writeToFile(Logger.LogLevel.INFO, "短时天气同步完成")
        }
    }

    suspend fun syncMidTermWeather() {
        val locations = databaseRepository.locationDao().getLocations()
        val days = prefRepository.getDailyWeatherDays()
        if (locations.isNullOrEmpty()) return
        coroutineScope {
            val deferredList = locations.map { location ->
                async {
                    try {
                        coroutineScope {
                            val dailyDeferred = async { syncDailyForLocation(location.id, days) }
                            awaitAll(dailyDeferred)
                        }
                        Logger.d("成功同步${location.name}的中时天气")
                    } catch (e: Exception) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的中时天气失败：${e.message}")
                    }
                }
            }
            awaitAll(*deferredList.toTypedArray())
            Logger.writeToFile(Logger.LogLevel.INFO, "中时天气同步完成")
        }
    }

    suspend fun syncLongTermWeather() {
        val locations = databaseRepository.locationDao().getLocations()
        if (locations.isNullOrEmpty()) return
        coroutineScope {
            val deferredList = locations.map { location ->
                async {
                    try {
                        coroutineScope {
                            val weatherIndexDeferred = async { syncWeatherIndexForLocation(location.id) }
                            awaitAll(weatherIndexDeferred)
                        }
                        Logger.d("成功同步${location.name}的长时天气")
                    } catch (e: Exception) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的长时天气失败：${e.message}")
                    }
                }
            }
            awaitAll(*deferredList.toTypedArray())
            Logger.writeToFile(Logger.LogLevel.INFO, "长时天气同步完成")
        }
    }

    /* 本地方法 */
    suspend fun syncWeatherForAll() {
        Logger.d("执行全量天气同步")
        val locations = databaseRepository.locationDao().getLocations()
        if (locations.isNullOrEmpty()) return
        coroutineScope {
            val deferredList = locations.map { location ->
                async {
                    try {
                        syncWeatherForLocation(location.id)
                        Logger.d("成功同步位置 ${location.name}")
                    } catch (e: Exception) {
                        Logger.e("同步位置 ${location.name} 失败: ${e.message}")
                    }
                }
            }
            awaitAll(*deferredList.toTypedArray())
            Logger.d("全量天气同步完成")
        }
    }

    private suspend fun syncWeatherForLocation(locationId: Int) {
        val hourlyHours = prefRepository.getHourlyWeatherHours()
        val dailyDays = prefRepository.getDailyWeatherDays()
        coroutineScope {
            val nowDeferred = async { syncNowForLocation(locationId) }
            val hourlyDeferred = async { syncHourlyForLocation(locationId, hourlyHours) }
            val dailyDeferred = async { syncDailyForLocation(locationId, dailyDays) }
            val airQualityDeferred = async { syncAirQualityForLocation(locationId) }
            val weatherIndexDeferred = async { syncWeatherIndexForLocation(locationId) }
            val weatherWarningDeferred = async { syncWeatherWarningForLocation(locationId) }
            awaitAll(
                nowDeferred, hourlyDeferred, dailyDeferred,
                airQualityDeferred, weatherIndexDeferred, weatherWarningDeferred
            )
        }
    }

    private suspend fun syncNowForLocation(locationId: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val nowResponse = getNowWeather(location.longitude, location.latitude)
                if (nowResponse.isSuccess && nowResponse.getOrNull()?.code?.toInt() == 200) {
                    val now = nowResponse.getOrNull()?.now!!
                    val nowResult = databaseRepository.nowDao().insertNow(NowEntity(
                        location.id, now
                    ))
                    if (nowResult <= 0){
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的实时天气失败：插入数据库失败")
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的实时天气失败：响应状态${nowResponse.isSuccess}，错误码${nowResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的实时天气失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncNowForLocation: 位置不存在")
        }
    }

    private suspend fun syncHourlyForLocation(locationId: Int, hours: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val hourlyResponse = getHourlyWeather(
                    hours,
                    location.longitude,
                    location.latitude
                )
                if (hourlyResponse.isSuccess && hourlyResponse.getOrNull()?.code?.toInt() == 200) {
                    val hourly = hourlyResponse.getOrNull()?.hourly!!
                    val hourlyResult = databaseRepository.hourlyDao().insertHourly(HourlyEntity(
                        location.id,
                        hourly
                    ))
                    if (hourlyResult <= 0) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的逐小时天气失败：插入数据库失败")
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的逐小时天气失败：响应状态${hourlyResponse.isSuccess}，错误码${hourlyResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的逐小时天气失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncHourlyForLocation: 位置不存在")
        }
    }

    private suspend fun syncDailyForLocation(locationId: Int, days: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val dailyResponse = getDailyWeather(
                    days,
                    location.longitude,
                    location.latitude
                )
                if (dailyResponse.isSuccess && dailyResponse.getOrNull()?.code?.toInt() == 200) {
                    val daily = dailyResponse.getOrNull()?.daily!!
                    val dailyResult = databaseRepository.dailyDao().insertDaily(DailyEntity(
                        location.id,
                        daily
                    ))
                    if (dailyResult <= 0) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的每日天气失败：插入数据库失败")
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的每日天气失败：响应状态${dailyResponse.isSuccess}，错误码${dailyResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的每日天气失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncDailyForLocation: 位置不存在")
        }
    }

    private suspend fun syncAirQualityForLocation(locationId: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val airQualityResponse = getAirQuality(
                    location.longitude,
                    location.latitude
                )
                val airQuality = airQualityResponse.getOrNull()
                if (airQualityResponse.isSuccess && airQuality?.indexes?.isNotEmpty() == true) {
                    val result = databaseRepository.airQualityDao().insertAirQuality(
                        AirQualityEntity(location.id, airQuality.indexes, airQuality.pollutants))
                    if (result <= 0) {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的空气质量失败：插入数据库失败")
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的空气质量失败：：响应状态${airQualityResponse.isSuccess}")
                }
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的空气质量失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncAirQualityForLocation：位置不存在")
        }
    }

    private suspend fun syncWeatherIndexForLocation(locationId: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val response = getWeatherIndices(
                    1,
                    location.longitude,
                    location.latitude,
                    setOf(WeatherIndexType.ALL.value)
                )
                if (response.isSuccess && response.getOrNull()?.code?.toInt() == 200) {
                    val dailies = response.getOrNull()?.daily
                    if (!dailies.isNullOrEmpty()) {
                        dailies.groupBy { it.type }.forEach { (type, dailyList) ->
                            val result = databaseRepository.weatherIndexDao().insertWeatherIndex(
                                WeatherIndexEntity(location.id, type.toInt(), dailyList)
                            )
                            if (result <= 0) {
                                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的生活指数失败：插入数据库失败")
                            }
                        }
                    } else {
                        Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的生活指数失败：响应无生活指数数据")
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的生活指数失败：响应状态${response.isSuccess}，错误码${response.getOrNull()?.code}")
                }
            }  catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的生活指数失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncWeatherIndexForLocation：位置不存在")
        }
    }

    private suspend fun syncWeatherWarningForLocation(locationId: Int) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val response = getWeatherWarning(
                    location.longitude,
                    location.latitude
                )
                if (response.isSuccess) {
                    val weatherWarning = response.getOrNull()
                    if (weatherWarning != null) {
                        val alerts = weatherWarning.alerts
                        val attributions = weatherWarning.metadata.attributions
                        if (alerts.isNotEmpty() && !weatherWarning.metadata.zeroResult) {
                            alerts.forEach { alert ->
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
                        } else {
                            Logger.writeToFile(Logger.LogLevel.INFO, "${location.name}暂无天气预警")
                        }
                    }
                } else {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的天气预警失败：响应状态${response.isSuccess}")
                }
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "同步${location.name}的天气预警失败：${e.message}")
            }
        } else {
            Logger.writeToFile(Logger.LogLevel.ERROR, "syncWeatherWarningForLocation：位置不存在")
        }
    }

    /* 远程方法 */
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

    private suspend fun getNowWeather(longitude: Double, latitude: Double): Result<NowWeatherResponse> {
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

    private suspend fun getDailyWeather(days: Int, longitude: Double, latitude: Double): Result<DailyWeatherResponse> {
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

    private suspend fun getHourlyWeather(hours: Int, longitude: Double, latitude: Double): Result<HourlyWeatherResponse> {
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

    private suspend fun getAirQuality(longitude: Double, latitude: Double): Result<AirQualityResponse> {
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

    private suspend fun getWeatherIndices(days: Int, longitude: Double, latitude: Double, type: Set<Int>): Result<WeatherIndexResponse> {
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

    private suspend fun getWeatherWarning(longitude: Double, latitude: Double, lang: String = "zh"): Result<WeatherWarningResponse> {
        return try {
            val response = apiService.getWeatherWarning(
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