package me.ljj.weaknow.core.constant

import me.ljj.weaknow.domain.model.Selection
import me.ljj.weaknow.domain.model.SelectionOption

sealed class Settings<T>(val key: String, val selection: Selection<T>) {
    object WeatherIconType : Settings<Boolean>(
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