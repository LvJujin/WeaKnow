package me.ljj.weaknow.domain.model

data class NowWeatherResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val now: Now,
    val refer: Refer
)