package me.ljj.weaknow.domain.response

import me.ljj.weaknow.domain.model.Refer

data class WeatherIndexResponse(
    val code: String,
    val updateTime: String,
    val fxLink: String,
    val daily: List<WeatherIndexDaily>,
    val refer: Refer
)

/**
 * 天气指数
 * @param date 预报日期
 * @param type 天气指数类型ID
 * @param name 天气指数名称
 * @param level 天气指数等级
 * @param category 天气指数级别
 * @param text 天气指数描述
 */
data class WeatherIndexDaily(
    val date: String,
    val type: String,
    val name: String,
    val level: String,
    val category: String,
    val text: String? = null
)

enum class WeatherIndexType(val value: Int) {
    ALL(0),              // 全部天气指数
    SPORT(1),            // 运动指数
    CAR_WASH(2),         // 洗车指数
    CLOTHING(3),         // 穿衣指数
    FISHING(4),          // 钓鱼指数
    UV(5),               // 紫外线指数
    TRAVEL(6),           // 旅游指数
    POLLEN_ALLERGY(7),   // 花粉过敏指数
    COMFORT(8),          // 舒适度指数
    COLD(9),             // 感冒指数
    AIR_POLLUTION(10),   // 空气污染扩散条件指数
    AC_ON(11),           // 空调开启指数
    SUNGLASSES(12),      // 太阳镜指数
    MAKEUP(13),          // 化妆指数
    DRYING(14),          // 晾晒指数
    TRAFFIC(15),         // 交通指数
    SUNSCREEN(16);       // 防晒指数

    companion object {
        fun getTypeValues(): List<Int> {
            return entries.filter { it != ALL }.map { it.value }
        }
    }
}