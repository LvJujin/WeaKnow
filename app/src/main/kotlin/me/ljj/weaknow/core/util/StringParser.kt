package me.ljj.weaknow.core.util

import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Calendar
import java.util.Locale

object StringParser {
    /**
     * 把标准时字符串解析为时间点
     * @param timeStr 标准时字符串，格式为 `yyyy-MM-dd'T'HH:mm:ssXXX`
     */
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

    fun generateFeelsLikeAdvice(feelsLike: String?, temp: String?): String {
        if (feelsLike == null || temp == null) return "无建议"
        return try {
            val feels = feelsLike.toDouble()
            val actual = temp.toDouble()
            val diff = feels - actual
            when {
                feels >= 30 -> if (diff > 3) "体感更热，注意防暑" else "天气炎热，注意防晒"
                feels >= 20 -> if (diff > 3) "体感偏热" else if (diff < -3) "体感偏凉" else "天气舒适"
                feels >= 10 -> if (diff < -3) "体感更凉，注意加衣" else "天气凉爽"
                else -> if (diff < -3) "体感更冷，加强保暖" else "天气寒冷"
            }
        } catch (_: Exception) {
            "无建议"
        }
    }

    fun generateHumidityAdvice(humidity: String?): String {
        return try {
            val value = humidity?.toInt() ?: return "无建议"
            when {
                value >= 80 -> "非常潮湿，晾晒困难"
                value >= 50 -> "较为潮湿，晾晒变慢"
                value >= 35 -> "湿度适中，适合晾晒"
                value >= 20 -> "较为干燥，注意保湿"
                else -> "非常干燥，需注意补水"
            }
        } catch (_: Exception) {
            "无建议"
        }
    }

    fun generateVisAdvice(vis: String?): String {
        return try {
            val value = vis?.toInt() ?: return "无建议"
            when {
                value >= 15 -> "视野非常好"
                value >= 10 -> "视野良好"
                value >= 5 -> "视野差，驾驶车辆时请小心"
                else -> "视野极差，不建议驾驶车辆"
            }
        } catch (_: Exception) {
            "无建议"
        }
    }

    fun generatePressureAdvice(pressure: String?): String {
        return try {
            val value = pressure?.toInt() ?: return "无建议"
            when {
                value in 1000..1020 -> "压力舒适，体感良好"
                value > 1020 -> "压力偏高，可能感觉闷热或压抑"
                value >= 990 -> "压力正常，体感尚可"
                value >= 950 -> "压力偏低，可能感觉轻微不适"
                else -> "压力极低，注意身体反应，警惕高原反应风险"
            }
        } catch (_: Exception) {
            "无建议"
        }
    }
}