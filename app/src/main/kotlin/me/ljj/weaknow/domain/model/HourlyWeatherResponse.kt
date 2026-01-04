package me.ljj.weaknow.domain.model

data class HourlyWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val hourly: List<Hourly>,
    val refer: Refer
)