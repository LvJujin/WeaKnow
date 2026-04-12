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
 * @param fxTime 预报时间
 * @param temp 温度，默认单位：摄氏度
 * @param icon 天气状况的图标代码，另请参考天气图标项目
 * @param text 天气状况的文字描述，包括阴晴雨雪等天气状态的描述
 * @param wind360 风向360角度
 * @param windDir 风向
 * @param windScale 风力等级
 * @param windSpeed 风速，公里/小时
 * @param humidity 相对湿度，百分比数值
 * @param precip 当前小时累计降水量，默认单位：毫米
 * @param pop 逐小时预报降水概率，百分比数值，可能为空
 * @param pressure 大气压强，默认单位：百帕
 * @param cloud 云量，百分比数值。可能为空
 * @param dew 露点温度。可能为空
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