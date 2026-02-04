package me.ljj.weaknow.core.constant

object RecommendedCities {
    val cities = listOf(
        City("北京", 116.4074, 39.9042),
        City("上海", 121.4737, 31.2304),
        City("广州", 113.2644, 23.1291),
        City("深圳", 114.0579, 22.5431),
        City("杭州", 120.1551, 30.2741),
        City("成都", 104.0668, 30.5728),
        City("武汉", 114.3055, 30.5928),
        City("西安", 108.9398, 34.3416),
        City("南京", 118.7969, 32.0603),
        City("重庆", 106.5516, 29.5630)
    )
}

data class City(
    val name: String,
    val longitude: Double,
    val latitude: Double
)