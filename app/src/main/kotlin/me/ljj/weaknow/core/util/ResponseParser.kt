package me.ljj.weaknow.core.util

import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Calendar
import java.util.Locale

object ResponseParser {
    fun parseHour(timeStr: String?): String {
        return if (timeStr != null) {
            try {
                val startIndex = timeStr.indexOf("T") + 1
                if (startIndex > 0 && timeStr.length >= startIndex + 2) {
                    val hourStr = timeStr.substring(startIndex, startIndex + 2)
                    val hour = hourStr.toIntOrNull()
                    if (hour != null) {
                        "${hour}时"
                    } else {
                        ""
                    }
                } else {
                    ""
                }
            } catch (_: Exception) {
                ""
            }
        } else {
            ""
        }
    }

    fun parseIsDay(sunrise: String?, sunset: String?): Boolean {
        val currentTime = LocalTime.now()
        return if (sunrise != null && sunset != null) {
            try {
                val sunriseTime = LocalTime.parse(sunrise)
                val sunsetTime = LocalTime.parse(sunset)
                currentTime.isAfter(sunriseTime) && currentTime.isBefore(sunsetTime)
            } catch (_: Exception) {
                // 如果解析失败，使用默认时间
                currentTime.isAfter(LocalTime.parse("06:00")) && currentTime.isBefore(LocalTime.parse("18:00"))
            }
        } else {
            currentTime.isAfter(LocalTime.parse("06:00")) && currentTime.isBefore(LocalTime.parse("18:00"))
        }
    }

    fun parseMonthDay(dateStr: String?): String {
        val dateParts = dateStr?.split("-")
        return if (dateParts != null && dateParts.size == 3) {
            val month = dateParts[1].toIntOrNull()?.toString() ?: dateParts[1]
            val day = dateParts[2].toIntOrNull()?.toString() ?: dateParts[2]
            "${month}月${day}日"
        } else { "" }
    }

    fun parseWeekDay(dateStr: String?): String {
        return try {
            if (dateStr == null || dateStr.split("-").size != 3) return ""
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = format.parse(dateStr)
            val calendar = Calendar.getInstance()
            if (date != null) {
                calendar.time = date
            } else return ""
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            when (dayOfWeek) {
                Calendar.SUNDAY -> "周日"
                Calendar.MONDAY -> "周一"
                Calendar.TUESDAY -> "周二"
                Calendar.WEDNESDAY -> "周三"
                Calendar.THURSDAY -> "周四"
                Calendar.FRIDAY -> "周五"
                Calendar.SATURDAY -> "周六"
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }
}