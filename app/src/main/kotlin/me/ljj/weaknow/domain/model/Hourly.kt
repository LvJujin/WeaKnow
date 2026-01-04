package me.ljj.weaknow.domain.model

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
    val pop: String,
    val pressure: String,
    val cloud: String,
    val dew: String
)