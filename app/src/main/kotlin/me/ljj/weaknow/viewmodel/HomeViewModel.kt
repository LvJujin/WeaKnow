package me.ljj.weaknow.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.Setting
import me.ljj.weaknow.core.util.LocationUtil
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.PrefRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.domain.model.LookupLocation
import me.ljj.weaknow.domain.model.UserLocation
import me.ljj.weaknow.domain.response.AMapSearchResponse
import me.ljj.weaknow.domain.response.AirQualityIndex
import me.ljj.weaknow.domain.response.Alert
import me.ljj.weaknow.domain.response.Daily
import me.ljj.weaknow.domain.response.Hourly
import me.ljj.weaknow.domain.response.Now
import me.ljj.weaknow.domain.response.Pollutant
import me.ljj.weaknow.domain.response.WeatherIndexDaily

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
    private val _alerts = MutableStateFlow<Map<Int, List<Pair<Alert, List<String>>>>>(emptyMap())
    val alerts: StateFlow<Map<Int, List<Pair<Alert, List<String>>>>> = _alerts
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
                refresh()
            } catch (e: Exception) {
                Logger.e("HomeViewModel初始化失败: ${e.message}")
            } finally {
                _updating.value = false
            }
        }
    }

    fun refresh(
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            getPref()
            aMapRepository.updateDefaultLocation()
            qWeatherRepository.syncWeatherForAll()
            updateAll()
            onComplete()
        }
    }

    fun reloadFromLocal() {
        viewModelScope.launch {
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
        Logger.d("执行全量更新")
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
            val newAlertMap = mutableMapOf<Int, List<Pair<Alert, List<String>>>>()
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
                    val alerts = databaseRepository.alertDao().getAlertsByLocationId(location.id)
                    newAlertMap[index] = alerts.map {
                        Pair(it.alert, it.attributions)
                    }
                } catch (e: Exception) {
                    Logger.d("获取位置 ${location.name} 天气失败: ${e.message}")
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
            _alerts.value = newAlertMap
        } catch (e: Exception) {
            Logger.d("更新所在地及其天气失败: ${e.message}")
        }
    }

    fun saveLocation(
        location: LocationEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val result = databaseRepository.locationDao().insertLocation(location)
                if (result >= 0) {
                    refresh()
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                Logger.d("saveLocation失败: ${e.message}")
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
                    val airQualityAffected = databaseRepository.airQualityDao().deleteAirQualityByLocationId(id)
                    val weatherIndicesAffected = databaseRepository.weatherIndexDao().deleteWeatherIndicesByLocationId(id)
                    val alertAffected = databaseRepository.alertDao().deleteAlertByLocationId(id)
                    Logger.d("deleteLocation: 实时天气$nowAffected，逐小时天气$hourlyAffected，每日天气$dailyAffected，" +
                            "空气质量$airQualityAffected，天气指数$weatherIndicesAffected，天气预警$alertAffected")
                    // 重新计算页面索引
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
                Logger.d("deleteLocation失败: ${e.message}")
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
        context: Context,
        onSuccess: (AMapLocation) -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        if (!LocationUtil.checkAndToast(context)) return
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

    /**
     * 关键词搜索城市
     * @param keyword 搜索关键词
     * @param citylimit 搜索城市限制
     * @param onSuccess 成功通知回调，返回搜索结果
     * @param onFailure 错误通知回调，返回错误信息
     */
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

    /**
     * 关键词查询城市
     * @param keyWord 查询关键词
     */
    fun lookupCity(
        keyWord: String
    ) {
        viewModelScope.launch {
            val result = qWeatherRepository.lookupCity(keyWord, 20)
            if (result.isSuccess && result.getOrNull()?.code?.toInt() == 200) {
                result.getOrNull()?.location.let { locations ->
                    if (locations != null) {
                        val sortedLocations = locations.sortedBy { it.rank.toInt() }
                        _lookupResult.value = sortedLocations // 评分正序
                        Logger.d("lookupCity: \n${sortedLocations}")
                    }
                }
            }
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