package me.ljj.weaknow.domain.response

import me.ljj.weaknow.domain.model.Refer

data class HourlyWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val hourly: List<Hourly>,
    val refer: Refer
)

/**
 * 逐小时天气
 */
data class Hourly(
    val fxTime: String,
    val temp: String,
    val icon: String,
    val text: String,
    val wind360: String,
    val windDir: String,
    val windScale: String,
    val windSpeed: String,
    val humidity: String,
    val precip: String,
    val pop: String? = null,
    val pressure: String,
    val cloud: String? = null,
    val dew: String? = null
)