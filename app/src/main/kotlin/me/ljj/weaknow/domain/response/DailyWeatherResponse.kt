package me.ljj.weaknow.domain.response

import me.ljj.weaknow.domain.model.Refer

data class DailyWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val daily: List<Daily>,
    val refer: Refer
)

/**
 * 每日天气
 */
data class Daily(
    val fxDate: String,
    val sunrise: String? = null,
    val sunset: String? = null,
    val moonrise: String? = null,
    val moonset: String? = null,
    val moonPhase: String,
    val moonPhaseIcon: String,
    val tempMax: String,
    val tempMin: String,
    val iconDay: String,
    val textDay: String,
    val iconNight: String,
    val textNight: String,
    val wind360Day: String,
    val windDirDay: String,
    val windScaleDay: String,
    val windSpeedDay: String,
    val wind360Night: String,
    val windDirNight: String,
    val windScaleNight: String,
    val windSpeedNight: String,
    val precip: String,
    val uvIndex: String,
    val humidity: String,
    val pressure: String,
    val vis: String,
    val cloud: String? = null
)