package me.ljj.weaknow.domain.response

import me.ljj.weaknow.domain.model.Refer

data class NowWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val now: Now,
    val refer: Refer
)

/**
 * 实时天气
 */
data class Now(
    val obsTime: String,
    val temp: String,
    val feelsLike: String,
    val icon: String,
    val text: String,
    val wind360: String,
    val windDir: String,
    val windScale: String,
    val windSpeed: String,
    val humidity: String,
    val precip: String,
    val pressure: String,
    val vis: String,
    val cloud: String? = null,
    val dew: String? = null
)