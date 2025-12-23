package me.ljj.weaknow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.domain.model.WeatherResponse

class HomeViewModel(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository
) : ViewModel() {
    private val _currentWeather = MutableStateFlow<Result<WeatherResponse>?>(null)
    val currentWeather: StateFlow<Result<WeatherResponse>?> = _currentWeather
    private val _location = MutableStateFlow<Result<AMapLocation>?>(null)
    val location: StateFlow<Result<AMapLocation>?> = _location

    /**
     * 更新当前天气
     * @param latitude 纬度
     * @param longitude 经度
     * @param onComplete 结束回调，传出`Result<WeatherResponse>`，用于同步获取天气数据
     */
    fun updateCurrentWeather(
        latitude: Double, longitude: Double,
        onComplete: ((Result<WeatherResponse>) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = qWeatherRepository.getCurrentWeather(latitude, longitude)
            if (result.isSuccess && result.getOrNull()?.code?.toInt() == 200) {
                _currentWeather.value = result
            }
            onComplete?.invoke(result)
        }
    }

    fun getLocation(
        onComplete: ((Result<AMapLocation>) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = aMapRepository.getLocation()
            if (result.isSuccess && result.getOrNull()?.errorCode == 0) {
                _location.value = result
            }
            onComplete?.invoke(result)
        }
    }
}

class HomeViewModelFactory(
    private val qWeatherRepository: QWeatherRepository,
    private val aMapRepository: AMapRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(qWeatherRepository, aMapRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}