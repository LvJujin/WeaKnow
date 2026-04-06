package me.ljj.weaknow.core.constant

import me.ljj.weaknow.domain.model.Selection
import me.ljj.weaknow.domain.model.SelectionOption

sealed class Setting<T>(val key: String, val selection: Selection<T>) {
    data object HourlyWeatherHours : Setting<Int>(
        "hourly_weather_hours",
        Selection(
            title = "逐小时天气预报小时数",
            options = listOf(
                SelectionOption("24小时预报", 24),
                SelectionOption("72小时预报", 72),
                SelectionOption("168小时预报", 168),
            ),
            default = SelectionOption("24小时预报", 24)
        )
    )

    data object DailyWeatherDays : Setting<Int>(
        "daily_weather_days",
        Selection(
            title = "每日天气预报天数",
            options = listOf(
                SelectionOption("3天预报", 3),
                SelectionOption("7天预报", 7),
                SelectionOption("10天预报", 10),
                SelectionOption("15天预报", 15),
                SelectionOption("30天预报", 30),
            ),
            default = SelectionOption("7天预报", 7)
        )
    )

    data object WeatherIconType : Setting<Boolean>(
        "weather_icon_type",
        Selection(
            title = "天气图标类型",
            options = listOf(
                SelectionOption("填充", true),
                SelectionOption("线性", false)
            ),
            default = SelectionOption("填充", true)
        )
    )
}