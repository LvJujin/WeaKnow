package me.ljj.weaknow.domain.model

/**
 * 用户所在地
 * @param id 所在地ID
 * @param name 所在地展示名称
 * @param isDefault 是否为当前位置，默认为false
 * @param longitude 经度
 * @param latitude 纬度
 * @param province 省
 * @param city 地级市
 * @param district 区县，默认为空
 */
data class UserLocation(
    val id: Int,
    val name: String,
    val isDefault: Boolean = false,
    val longitude: Double,
    val latitude: Double,
    val province: String,
    val city: String,
    val district: String = ""
)