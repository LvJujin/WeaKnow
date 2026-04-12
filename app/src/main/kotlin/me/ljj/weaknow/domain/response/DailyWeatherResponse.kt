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
 * @param fxDate 预报日期
 * @param sunrise 日出时间，在高纬度地区可能为空
 * @param sunset 日落时间，在高纬度地区可能为空
 * @param moonrise 当天月升时间，可能为空
 * @param moonset 当天月落时间，可能为空
 * @param moonPhase 月相名称
 * @param moonPhaseIcon 月相图标代码，另请参考天气图标项目
 * @param tempMax 预报当天最高温度，默认单位：摄氏度
 * @param tempMin 预报当天最低温度，默认单位：摄氏度
 * @param iconDay 预报白天天气状况的图标代码，另请参考天气图标项目
 * @param textDay 预报白天天气状况文字描述，包括阴晴雨雪等天气状态的描述
 * @param iconNight 预报夜间天气状况的图标代码，另请参考天气图标项目
 * @param textNight 预报晚间天气状况文字描述，包括阴晴雨雪等天气状态的描述
 * @param wind360Day 预报白天风向360角度
 * @param windDirDay 预报白天风向
 * @param windScaleDay 预报白天风力等级
 * @param windSpeedDay 预报白天风速，公里/小时
 * @param wind360Night 预报夜间风向360角度
 * @param windDirNight 预报夜间当天风向
 * @param windScaleNight 预报夜间风力等级
 * @param windSpeedNight 预报夜间风速，公里/小时
 * @param precip 预报当天总降水量，默认单位：毫米
 * @param uvIndex 紫外线强度指数
 * @param humidity 相对湿度，百分比数值
 * @param pressure 大气压强，默认单位：百帕
 * @param vis 能见度，默认单位：公里
 * @param cloud 云量，百分比数值。可能为空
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