package me.ljj.weaknow.core.extension

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Date.toFormattedDateString(): String {
    val dateFormat = SimpleDateFormat("M月d日 EEE", Locale.CHINA)
    return dateFormat.format(this)
}