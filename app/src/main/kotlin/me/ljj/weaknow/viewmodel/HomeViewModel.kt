package me.ljj.weaknow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.ljj.weaknow.data.repository.WeatherRepository
import me.ljj.weaknow.domain.model.WeatherResponse

class HomeViewModel(
    private val weatherRepository: WeatherRepository = WeatherRepository()
) : ViewModel() {
    private val _currentWeather = MutableStateFlow<Result<WeatherResponse>?>(null)
    val currentWeather: StateFlow<Result<WeatherResponse>?> = _currentWeather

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
            val response = weatherRepository.getCurrentWeather(latitude, longitude)
            _currentWeather.value = response
            onComplete?.invoke(response)
        }
    }
}