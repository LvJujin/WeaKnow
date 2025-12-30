package me.ljj.weaknow.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.util.LogUtil.Companion.TAG
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.domain.model.Now
import me.ljj.weaknow.domain.model.NowWeatherResponse
import me.ljj.weaknow.domain.model.UserLocation

class HomeViewModel(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository,
    private val databaseRepository: DatabaseRepository
) : ViewModel() {
    private val _updating = MutableStateFlow(false)
    val updating: StateFlow<Boolean> = _updating
    private val _index = MutableStateFlow(0)
    val index: StateFlow<Int> = _index
    private val _userLocationList = MutableStateFlow<List<UserLocation>>(emptyList())
    val userLocationList: StateFlow<List<UserLocation>> = _userLocationList
    private val _nowWeathers = MutableStateFlow<Map<Int, Now>>(emptyMap())
    val nowWeathers: StateFlow<Map<Int, Now>> = _nowWeathers

    fun updateIndex(index: Int) {
        _index.value = index
        Log.d(TAG, "当前索引：${_index.value}")
    }

    /**
     * 更新用户位置列表并获取所有位置的天气数据
     */
    fun updateUserLocationsWithWeather() {
        viewModelScope.launch {
            _updating.value = true
            try {
                // 获取数据库中的位置数据
                val locations = databaseRepository.locationDao().getLocations()
                val userLocationList = locations.map {
                    UserLocation(
                        it.id,
                        it.name,
                        it.isDefault,
                        it.latitude,
                        it.longitude,
                        it.province,
                        it.city,
                        it.district
                    )
                }
                val newWeatherMap = mutableMapOf<Int, Now>()
                userLocationList.forEachIndexed { index, location ->
                    try {
                        val result = qWeatherRepository.getNowWeather(location.latitude, location.longitude)
                        if (result.isSuccess && result.getOrNull()?.code?.toInt() == 200) {
                            result.getOrNull()?.let { response ->
                                newWeatherMap[index] = response.now
                            }
                        }
                    } catch (e: Exception) {
                        Log.d(TAG, "获取位置 ${location.name} 天气失败: ${e.message}")
                    }
                }
                // 更新位置列表
                _userLocationList.value = userLocationList
                // 更新天气数据
                _nowWeathers.value = newWeatherMap
            } catch (e: Exception) {
                Log.d(TAG, "updateUserLocationsWithWeather失败: ${e.message}")
            } finally {
                _updating.value = false
            }
        }
    }

    /**
     * 更新暂存的所在地对应的天气
     */
    fun updateWeatherOfLocation(index: Int, response: NowWeatherResponse) {
        viewModelScope.launch {
            _nowWeathers.value.toMutableMap().apply {
                this[index] = response.now
                _nowWeathers.value = this
            }
        }
    }

    /**
     * 获取某所在地的最新天气
     * @param latitude 纬度
     * @param longitude 经度
     * @param onFailure 错误通知回调，返回错误信息
     * @param onSuccess 成功通知回调，返回天气数据
     */
    fun getCurrentWeather(
        latitude: Double, longitude: Double,
        onFailure: (String) -> Unit = {},
        onSuccess: (NowWeatherResponse) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = qWeatherRepository.getNowWeather(latitude, longitude)
            if (result.isSuccess && result.getOrNull()?.code?.toInt() == 200) {
                result.getOrNull()?.let { onSuccess.invoke(it) }
            } else {
                result.exceptionOrNull()?.message?.let { onFailure.invoke(it) }
            }
        }
    }

    /**
     * 获取当前位置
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

    fun convertCoordinateToLocation(
        context: Context,
        latitude: Double,
        longitude: Double,
        onSuccess: (AMapLocation) -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = aMapRepository.convertCoordinateToLocation(latitude, longitude)
            if (result.isSuccess && result.getOrNull()?.errorCode == 0) {
                result.getOrNull()?.let { onSuccess.invoke(it) }
            } else {
                result.exceptionOrNull()?.message?.let { onFailure.invoke(it) }
            }
        }
    }

    fun saveLocation(
        location: LocationEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val id = databaseRepository.locationDao().insertLocation(location)
                if (id > 0) {
                    updateUserLocationsWithWeather()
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
                val rowsAffected = databaseRepository.locationDao().deleteLocationById(id)
                if (rowsAffected > 0) {
                    updateUserLocationsWithWeather()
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

}

class HomeViewModelFactory(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository,
    private val databaseRepository: DatabaseRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(qWeatherRepository, aMapRepository, databaseRepository) as T
        }
        throw IllegalArgumentException("未知的ViewModel类")
    }
}