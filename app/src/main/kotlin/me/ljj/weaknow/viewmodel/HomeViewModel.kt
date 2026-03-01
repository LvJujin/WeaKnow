package me.ljj.weaknow.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocation
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.Setting
import me.ljj.weaknow.core.util.LogUtil.Companion.TAG
import me.ljj.weaknow.data.local.entity.AirQualityEntity
import me.ljj.weaknow.data.local.entity.DailyEntity
import me.ljj.weaknow.data.local.entity.HourlyEntity
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.data.local.entity.NowEntity
import me.ljj.weaknow.data.local.entity.WeatherIndexEntity
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.PrefRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.domain.response.AMapSearchResponse
import me.ljj.weaknow.domain.response.AirQualityIndex
import me.ljj.weaknow.domain.response.Daily
import me.ljj.weaknow.domain.response.Hourly
import me.ljj.weaknow.domain.model.LookupLocation
import me.ljj.weaknow.domain.response.Now
import me.ljj.weaknow.domain.response.Pollutant
import me.ljj.weaknow.domain.model.UserLocation
import me.ljj.weaknow.domain.response.WeatherIndexDaily
import me.ljj.weaknow.domain.response.WeatherIndexType

class HomeViewModel(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository,
    private val databaseRepository: DatabaseRepository,
    private val prefRepository: PrefRepository
) : ViewModel() {
    // 页面属性
    private val _updating = MutableStateFlow(false)
    val updating: StateFlow<Boolean> = _updating
    private val _index = MutableStateFlow(0)
    val index: StateFlow<Int> = _index
    private val _userLocationList = MutableStateFlow<List<UserLocation>>(emptyList())
    val userLocationList: StateFlow<List<UserLocation>> = _userLocationList
    private val _nowWeathers = MutableStateFlow<Map<Int, Now>>(emptyMap())
    val nowWeathers: StateFlow<Map<Int, Now>> = _nowWeathers
    private val _dailyWeathers = MutableStateFlow<Map<Int, List<Daily>>>(emptyMap())
    val dailyWeathers: StateFlow<Map<Int, List<Daily>>> = _dailyWeathers
    private val _hourlyWeathers = MutableStateFlow<Map<Int, List<Hourly>>>(emptyMap())
    val hourlyWeathers: StateFlow<Map<Int, List<Hourly>>> = _hourlyWeathers
    private val _airQuality = MutableStateFlow<Map<Int, Pair<List<AirQualityIndex>, List<Pollutant>>>>(emptyMap())
    val airQuality: StateFlow<Map<Int, Pair<List<AirQualityIndex>, List<Pollutant>>>> = _airQuality
    private val _weatherIndices = MutableStateFlow<Map<Int, List<WeatherIndexDaily>>>(emptyMap())
    val weatherIndices: StateFlow<Map<Int, List<WeatherIndexDaily>>> = _weatherIndices
    private val _lookupResult = MutableStateFlow<List<LookupLocation>>(emptyList())
    val lookupResult: StateFlow<List<LookupLocation>> = _lookupResult
    // 设置属性
    private val _weatherIconType = MutableStateFlow(Setting.WeatherIconType.selection.default.value)
    val weatherIconType: StateFlow<Boolean> = _weatherIconType
    private val _hourlyWeatherHours = MutableStateFlow(Setting.HourlyWeatherHours.selection.default.value)
    val hourlyWeatherHours: StateFlow<Int> = _hourlyWeatherHours
    private val _dailyWeatherDays = MutableStateFlow(Setting.DailyWeatherDays.selection.default.value)
    val dailyWeatherDays: StateFlow<Int> = _dailyWeatherDays

    init {
        getPref()
        viewModelScope.launch {
            _updating.value = true
            try {
                updateAll()
                _updating.value = false
                syncWeatherForAll()
                updateAll()
            } catch (e: Exception) {
                Log.e(TAG, "HomeViewModel初始化失败: ${e.message}")
            } finally {
                _updating.value = false
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            getPref()
            syncWeatherForAll()
            updateAll()
        }
    }

    fun clearLookupResult() {
        _lookupResult.value = emptyList()
    }

    /* 页面方法 */
    fun changeIndex(index: Int) {
        _index.value = index
        viewModelScope.launch {
            prefRepository.saveCurrentPageIndex(index)
        }
    }

    /* 本地方法 */
    suspend fun updateAll() {
        Log.d(TAG, "执行全量更新")
        try {
            val locations = databaseRepository.locationDao().getLocations()
            val userLocationList = locations?.map {
                UserLocation(
                    it.id,
                    it.name,
                    it.isDefault,
                    it.longitude,
                    it.latitude,
                    it.province,
                    it.city,
                    it.district
                )
            }
            val newNowMap = mutableMapOf<Int, Now>()
            val newHourlyMap = mutableMapOf<Int, List<Hourly>>()
            val newDailyMap = mutableMapOf<Int, List<Daily>>()
            val newAirQualityMap = mutableMapOf<Int, Pair<List<AirQualityIndex>, List<Pollutant>>>()
            val newWeatherIndicesMap = mutableMapOf<Int, List<WeatherIndexDaily>>()
            userLocationList?.forEachIndexed { index, location ->
                try {
                    val now = databaseRepository.nowDao().getNowByLocationId(location.id)?.now
                    if (now != null) {
                        newNowMap[index] = now
                    }
                    val hourly = databaseRepository.hourlyDao().getHourlyByLocationId(location.id)?.hourlies
                    if (hourly != null) {
                        newHourlyMap[index] = hourly
                    }
                    val daily = databaseRepository.dailyDao().getDailyByLocationId(location.id)?.dailies
                    if (daily != null) {
                        newDailyMap[index] = daily
                    }
                    val airQuality = databaseRepository.airQualityDao().getAirQualityByLocationId(location.id)
                    if (airQuality != null) {
                        newAirQualityMap[index] = Pair(
                            airQuality.indexes,
                            airQuality.pollutants
                        )
                    }
                    val weatherIndices = databaseRepository.weatherIndexDao().getWeatherIndicesByLocationId(location.id)
                    val dailies = weatherIndices.flatMap { it.daily }
                    newWeatherIndicesMap[index] = dailies
                } catch (e: Exception) {
                    Log.d(TAG, "获取位置 ${location.name} 天气失败: ${e.message}")
                }
            }
            // 更新所在地列表
            if (userLocationList != null) {
                _userLocationList.value = userLocationList
            }
            // 更新天气数据
            _nowWeathers.value = newNowMap
            _hourlyWeathers.value = newHourlyMap
            _dailyWeathers.value = newDailyMap
            _airQuality.value = newAirQualityMap
            _weatherIndices.value = newWeatherIndicesMap
        } catch (e: Exception) {
            Log.d(TAG, "更新所在地及其天气失败: ${e.message}")
        }
    }

    fun saveLocation(
        location: LocationEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val result = databaseRepository.locationDao().insertLocation(location)
                if (result > 0) {
                    refresh()
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                Log.d(TAG, "saveLocation失败: ${e.message}")
                onComplete(false)
            }
        }
    }

    fun deleteLocation(
        id: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val result = databaseRepository.locationDao().deleteLocationById(id)
                if (result > 0) {
                    _userLocationList.value = _userLocationList.value.filter { it.id != id }
                    val nowAffected = databaseRepository.nowDao().deleteNowByLocationId(id)
                    val hourlyAffected = databaseRepository.hourlyDao().deleteHourlyByLocationId(id)
                    val dailyAffected = databaseRepository.dailyDao().deleteDailyByLocationId(id)
                    Log.d(TAG, "deleteLocation: 实时天气$nowAffected，逐小时天气$hourlyAffected，每日天气$dailyAffected")
                    val index = prefRepository.getCurrentPageIndex()
                    val userLocationList = databaseRepository.locationDao().getLocations() ?: emptyList()
                    if (index >= userLocationList.size) {
                        prefRepository.saveCurrentPageIndex(0)
                    }
                    refresh()
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                Log.d(TAG, "deleteLocation失败: ${e.message}")
                onComplete(false)
            }
        }
    }

    private fun getPref() {
        _index.value = prefRepository.getCurrentPageIndex()
        _weatherIconType.value = prefRepository.getWeatherIconType()
        _hourlyWeatherHours.value = prefRepository.getHourlyWeatherHours()
        _dailyWeatherDays.value = prefRepository.getDailyWeatherDays()
    }

    /**
     * 更新设置方法，在动作后自动调用`refresh()`，确保数据同步到ViewModel并更新数据
     * @param updateAction 更新动作方法
     */
    private fun autoUpdate(updateAction: suspend () -> Unit) {
        viewModelScope.launch {
            updateAction()
            refresh()
        }
    }
    fun changeWeatherIconType(isFill: Boolean) {
        autoUpdate {
            prefRepository.changeWeatherIconType(isFill)
        }
    }
    fun changeHourlyWeatherHours(hours: Int) {
        autoUpdate {
            prefRepository.changeHourlyWeatherHours(hours)
        }
    }
    fun changeDailyWeatherDays(days: Int) {
        autoUpdate {
            prefRepository.changeDailyWeatherDays(days)
        }
    }

    /* 远程方法 */
    /**
     * 获取当前所在的位置信息
     * @param onSuccess 成功通知回调，返回定位信息
     * @param onFailure 错误通知回调，返回错误信息
     */
    fun getLocation(
        onSuccess: (AMapLocation) -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = aMapRepository.getLocation()
            if (result.isSuccess && result.getOrNull()?.errorCode == 0) {
                result.getOrNull()?.let { onSuccess.invoke(it) }
            } else {
                result.exceptionOrNull()?.message?.let { onFailure.invoke(it) }
            }
        }
    }

    /**
     * 获取某坐标的位置信息
     * @param latitude 纬度
     * @param longitude 经度
     * @param onSuccess 错误通知回调，返回位置信息
     * @param onFailure 错误通知回调，返回错误信息
     */
    fun convertCoordinateToLocation(
        longitude: Double,
        latitude: Double,
        onSuccess: (AMapLocation) -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = aMapRepository.convertCoordinateToLocation(longitude, latitude)
            if (result.isSuccess && result.getOrNull()?.errorCode == 0) {
                result.getOrNull()?.let { onSuccess.invoke(it) }
            } else {
                result.exceptionOrNull()?.message?.let { onFailure.invoke(it) }
            }
        }
    }

    fun searchKeyword(
        keyword: String,
        citylimit: String,
        onSuccess: (AMapSearchResponse) -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = aMapRepository.searchKeyword(keyword, citylimit)
            if (result.isSuccess && result.getOrNull()?.status?.toInt() == 1) {
                result.getOrNull()?.let {
                    onSuccess.invoke(it)
                }
            } else {
                result.exceptionOrNull()?.message?.let { onFailure.invoke(it) }
            }
        }
    }

    suspend fun syncWeatherForAll() {
        Log.d(TAG, "执行全量天气同步")
        val locations = databaseRepository.locationDao().getLocations()
        locations?.forEach { location ->
            // 启动并发任务
            val weatherDeferred = viewModelScope.async { syncWeatherForLocation(location.id) }
            val airQualityDeferred = viewModelScope.async { syncAirQualityForLocation(location.id) }
            val weatherIndexDeferred = viewModelScope.async { syncWeatherIndexForLocation(location.id) }
            // 等待所有任务完成
            try {
                weatherDeferred.await()
                airQualityDeferred.await()
                weatherIndexDeferred.await()
            } catch (e: Exception) {
                Log.e(TAG, "同步位置 ${location.name} 失败: ${e.message}")
            }
        }
    }

    private suspend fun syncWeatherForLocation(
        locationId: Int
    ) {
        syncNowForLocation(locationId)
        syncHourlyForLocation(locationId)
        syncDailyForLocation(locationId)
    }

    private suspend fun syncAirQualityForLocation(
        locationId: Int,
        onComplete: (List<AirQualityIndex>) -> Unit = {}
    ) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val airQualityResponse = qWeatherRepository.getAirQuality(
                    location.longitude,
                    location.latitude
                )
                val airQuality = airQualityResponse.getOrNull()
                if (airQualityResponse.isSuccess && airQuality?.indexes?.isNotEmpty() == true) {
                    val result = databaseRepository.airQualityDao().insertAirQuality(
                        AirQualityEntity(locationId, airQuality.indexes, airQuality.pollutants))
                    if (result <= 0) {
                        Log.d(TAG, "同步${location.name}的空气质量失败：插入数据库失败")
                    }
                    onComplete(airQuality.indexes)
                } else {
                    Log.d(TAG, "同步${location.name}的空气质量失败：：响应状态${airQualityResponse.isSuccess}")
                }
            } catch (e: Exception) {
                Log.d(TAG, "同步${location.name}的空气质量失败：${e.message}")
            }
        } else {
            Log.d(TAG, "syncAirQualityForLocation：位置不存在")
        }
    }

    private suspend fun syncWeatherIndexForLocation(
        locationId: Int,
        onComplete: (List<WeatherIndexDaily>) -> Unit = {}
    ) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val response = qWeatherRepository.getWeatherIndices(
                    1, // TODO 本地持久化
                    location.longitude,
                    location.latitude,
                    setOf(WeatherIndexType.ALL.value)
                )
                if (response.isSuccess && response.getOrNull()?.code?.toInt() == 200) {
                    val dailies = response.getOrNull()?.daily
                    if (!dailies.isNullOrEmpty()) {
                        dailies.groupBy { it.type }.forEach { (type, dailyList) ->
                            val result = databaseRepository.weatherIndexDao().insertWeatherIndex(
                                WeatherIndexEntity(locationId, type.toInt(), dailyList)
                            )
                            if (result <= 0) {
                                Log.d(TAG, "同步${location.name}的生活指数失败：插入数据库失败")
                            }
                        }
                        onComplete(dailies)
                    } else {
                        Log.w(TAG, "同步${location.name}的生活指数失败：响应无生活指数数据")
                    }
                } else {
                    Log.w(TAG, "同步${location.name}的生活指数失败：响应状态${response.isSuccess}，错误码${response.getOrNull()?.code}")
                }
            }  catch (e: Exception) {
                Log.w(TAG, "同步${location.name}的生活指数失败：${e.message}")
            }
        } else {
            Log.d(TAG, "syncWeatherIndexForLocation：位置不存在")
        }
    }

    fun lookupCity(
        keyWord: String
    ) {
        viewModelScope.launch {
            val result = qWeatherRepository.lookupCity(keyWord, 20, "zh") // TODO 设置
            if (result.isSuccess && result.getOrNull()?.code?.toInt() == 200) {
                result.getOrNull()?.location.let { locations ->
                    if (locations != null) {
                        val sortedLocations = locations.sortedBy { it.rank.toInt() }
                        _lookupResult.value = sortedLocations // 评分正序
                        Log.d(TAG, "lookupCity: \n${sortedLocations}")
                    }
                }
            }
        }
    }

    private suspend fun syncNowForLocation(
        locationId: Int,
        onComplete: (now: Now) -> Unit = {}
    ) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val nowResponse = qWeatherRepository.getNowWeather(location.longitude, location.latitude)
                if (nowResponse.isSuccess && nowResponse.getOrNull()?.code?.toInt() == 200) {
                    val now = nowResponse.getOrNull()?.now!!
                    val nowResult = databaseRepository.nowDao().insertNow(NowEntity(
                        locationId, now
                    ))
                    if (nowResult <= 0){
                        Log.w(TAG, "同步${location.name}的实时天气失败：插入数据库失败")
                    }
                    onComplete(now)
                } else {
                    Log.w(TAG, "同步${location.name}的实时天气失败：响应状态${nowResponse.isSuccess}，错误码${nowResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "同步${location.name}的实时天气失败：${e.message}")
            }
        } else {
            Log.e(TAG, "syncNowForLocation: 位置不存在")
        }
    }

    private suspend fun syncHourlyForLocation(
        locationId: Int,
        onComplete: (List<Hourly>) -> Unit = {}
    ) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val hourlyResponse = qWeatherRepository.getHourlyWeather(
                    _hourlyWeatherHours.value,
                    location.longitude,
                    location.latitude
                )
                if (hourlyResponse.isSuccess && hourlyResponse.getOrNull()?.code?.toInt() == 200) {
                    val hourly = hourlyResponse.getOrNull()?.hourly!!
                    val hourlyResult = databaseRepository.hourlyDao().insertHourly(HourlyEntity(
                        locationId,
                        hourly
                    ))
                    if (hourlyResult <= 0) {
                        Log.w(TAG, "同步${location.name}的逐小时天气失败：插入数据库失败")
                    }
                    onComplete(hourly)
                } else {
                    Log.w(TAG, "同步${location.name}的逐小时天气失败：响应状态${hourlyResponse.isSuccess}，错误码${hourlyResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "同步${location.name}的逐小时天气失败：${e.message}")
            }
        } else {
            Log.e(TAG, "syncHourlyForLocation: 位置不存在")
        }
    }

    private suspend fun syncDailyForLocation(
        locationId: Int,
        onComplete: (List<Daily>) -> Unit = {}
    ) {
        val location = databaseRepository.locationDao().getLocationById(locationId)
        if (location != null) {
            try {
                val dailyResponse = qWeatherRepository.getDailyWeather(
                    _dailyWeatherDays.value,
                    location.longitude,
                    location.latitude
                )
                if (dailyResponse.isSuccess && dailyResponse.getOrNull()?.code?.toInt() == 200) {
                    val daily = dailyResponse.getOrNull()?.daily!!
                    val dailyResult = databaseRepository.dailyDao().insertDaily(DailyEntity(
                        locationId,
                        daily
                    ))
                    if (dailyResult <= 0) {
                        Log.w(TAG, "同步${location.name}的每日天气失败：插入数据库失败")
                    }
                    onComplete(daily)
                } else {
                    Log.w(TAG, "同步${location.name}的每日天气失败：响应状态${dailyResponse.isSuccess}，错误码${dailyResponse.getOrNull()?.code}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "同步${location.name}的每日天气失败：${e.message}")
            }
        } else {
            Log.e(TAG, "syncDailyForLocation: 位置不存在")
        }
    }
}

class HomeViewModelFactory(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository,
    private val databaseRepository: DatabaseRepository,
    private val prefRepository: PrefRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(qWeatherRepository, aMapRepository, databaseRepository, prefRepository) as T
        }
        throw IllegalArgumentException("未知的ViewModel类")
    }
}