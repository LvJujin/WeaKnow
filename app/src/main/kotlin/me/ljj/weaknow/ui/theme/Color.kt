package me.ljj.weaknow.ui.theme

import androidx.compose.ui.graphics.Color

val White = Color(0xFFFFFFFF)
val Gray = Color(0xFF808080)
val Green = Color(0xFF4CAF50)
val Blue = Color(0xFF2196F3)
val Yellow = Color(0xFFFFFF00)
val Amber = Color(0xFFFFC107)
val Orange = Color(0xFFFF9800)
val Red = Color(0xFFF44336)
val Purple = Color(0xFF9C27B0)
val Black = Color(0xFF000000)

object ColorUtil {
    fun fromString(name: String): Color? {
        return when (name) {
            "white" -> White
            "gray" -> Gray
            "green" -> Green
            "blue" -> Blue
            "yellow" -> Yellow
            "amber" -> Amber
            "orange" -> Orange
            "red" -> Red
            "purple" -> Purple
            "black" -> Black
            else -> null
        }
    }
}