package me.ljj.weaknow.domain.model

data class DailyWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val daily: List<Daily>,
    val refer: Refer
)