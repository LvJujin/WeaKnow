package me.ljj.weaknow.core.extension

import androidx.compose.ui.graphics.Color

fun Color.Companion.rgba(red: Int, green: Int, blue: Int, alpha: Int = 1): Color {
    return Color(
        red = red / 255f,
        green = green / 255f,
        blue = blue / 255f,
        alpha = alpha.toFloat()
    )
}