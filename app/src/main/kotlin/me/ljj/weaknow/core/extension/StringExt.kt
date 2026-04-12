package me.ljj.weaknow.core.extension

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

fun String.formatedDateToDateString(): String {
    return try {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXXXX")
        val outputFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日 H:mm")
        val zonedDateTime = ZonedDateTime.parse(this, inputFormatter)
        zonedDateTime.format(outputFormatter)
    } catch (e: Exception) {
        this
    }
}

fun String.colorCodeToName(): String {
    return when (this) {
        "white" -> "白色"
        "gray" -> "灰色"
        "green" -> "绿色"
        "blue" -> "蓝色"
        "yellow" -> "黄色"
        "amber" -> "琥珀色"
        "orange" -> "橙色"
        "red" -> "红色"
        "purple" -> "紫色"
        "black" -> "黑色"
        else -> this
    }
}

fun String.uvIndexToCategory(): String {
    val index = this.toInt()
    return when (index) {
        1 -> "最弱"
        2 -> "弱"
        3 -> "中等"
        4 -> "强"
        5 -> "很强"
        else -> this
    }
}