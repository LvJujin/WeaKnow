package me.ljj.weaknow.domain.model

@Suppress("unused")
enum class Weather(val code: Int, val description: String, val isDayAvailable: Boolean, val isNightAvailable: Boolean) {
    // 晴天组
    SUNNY_DAY(100, "晴", true, false),
    SUNNY_NIGHT(150, "晴", false, true),
    // 多云组
    CLOUDY_DAY(101, "多云", true, false),
    CLOUDY_NIGHT(151, "多云", false, true),
    // 少云组
    PARTLY_CLOUDY_DAY(102, "少云", true, false),
    PARTLY_CLOUDY_NIGHT(152, "少云", false, true),
    // 晴间多云组
    CLEAR_TO_CLOUDY_DAY(103, "晴间多云", true, false),
    CLEAR_TO_CLOUDY_NIGHT(153, "晴间多云", false, true),
    // 阴天 (白天夜晚相同)
    OVERCAST(104, "阴", true, true),
    // 阵雨组
    SHOWER_DAY(300, "阵雨", true, false),
    SHOWER_NIGHT(350, "阵雨", false, true),
    // 强阵雨组
    HEAVY_SHOWER_DAY(301, "强阵雨", true, false),
    HEAVY_SHOWER_NIGHT(351, "强阵雨", false, true),
    // 雷阵雨 (白天夜晚相同)
    THUNDERSHOWER(302, "雷阵雨", true, true),
    // 阵性降雪
    SHOWER_SLEET_DAY(406, "阵雨夹雪", true, false),
    SHOWER_SLEET_NIGHT(456, "阵雨夹雪", false, true),
    SNOW_SHOWER_DAY(407, "阵雪", true, false),
    SNOW_SHOWER_NIGHT(457, "阵雪", false, true),
    // 其他天气 (白天夜晚都可用)
    HEAVY_THUNDERSHOWER(303, "强雷阵雨", true, true),
    HAIL(304, "雷阵雨伴有冰雹", true, true),
    LIGHT_RAIN(305, "小雨", true, true),
    MODERATE_RAIN(306, "中雨", true, true),
    HEAVY_RAIN(307, "大雨", true, true),
    EXTREME_RAIN(308, "极端降雨", true, true),
    DRIZZLE(309, "毛毛雨/细雨", true, true),
    STORM(310, "暴雨", true, true),
    HEAVY_STORM(311, "大暴雨", true, true),
    SEVERE_STORM(312, "特大暴雨", true, true),
    FREEZING_RAIN(313, "冻雨", true, true),
    LIGHT_TO_MODERATE_RAIN(314, "小到中雨", true, true),
    MODERATE_TO_HEAVY_RAIN(315, "中到大雨", true, true),
    HEAVY_RAIN_TO_STORM(316, "大到暴雨", true, true),
    STORM_TO_HEAVY_STORM(317, "暴雨到大暴雨", true, true),
    HEAVY_STORM_TO_SEVERE_STORM(318, "大暴雨到特大暴雨", true, true),
    RAIN(399, "雨", true, true),
    LIGHT_SNOW(400, "小雪", true, true),
    MODERATE_SNOW(401, "中雪", true, true),
    HEAVY_SNOW(402, "大雪", true, true),
    SNOWSTORM(403, "暴雪", true, true),
    SLEET(404, "雨夹雪", true, true),
    RAIN_AND_SNOW(405, "雨雪天气", true, true),
    LIGHT_TO_MODERATE_SNOW(408, "小到中雪", true, true),
    MODERATE_TO_HEAVY_SNOW(409, "中到大雪", true, true),
    HEAVY_SNOW_TO_SNOWSTORM(410, "大到暴雪", true, true),
    SNOW(499, "雪", true, true),
    MIST(500, "薄雾", true, true),
    FOG(501, "雾", true, true),
    HAZE(502, "霾", true, true),
    BLOWING_SAND(503, "扬沙", true, true),
    DUST(504, "浮尘", true, true),
    SANDSTORM(507, "沙尘暴", true, true),
    HEAVY_SANDSTORM(508, "强沙尘暴", true, true),
    DENSE_FOG(509, "浓雾", true, true),
    HEAVY_FOG(510, "强浓雾", true, true),
    MODERATE_HAZE(511, "中度霾", true, true),
    HEAVY_HAZE(512, "重度霾", true, true),
    SEVERE_HAZE(513, "严重霾", true, true),
    THICK_FOG(514, "大雾", true, true),
    EXTREME_FOG(515, "特强浓雾", true, true),
    HOT(900, "热", true, true),
    COLD(901, "冷", true, true),
    UNKNOWN(999, "未知", true, true);

    companion object {
        fun getIconName(code: Int, isFillType: Boolean = false): String {
            return if (isFillType) "${code}-fill" else "$code"
        }
    }
}