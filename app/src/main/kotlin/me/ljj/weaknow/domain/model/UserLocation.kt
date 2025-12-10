package me.ljj.weaknow.domain.model

/**
 * 用户所在地
 * @param id 所在地ID
 * @param name 所在地展示名称
 * @param isDefault 是否是默认地址（一般为当前位置），默认为false
 * @param latitude 纬度
 * @param longitude 经度
 * @param province 省
 * @param city 市
 * @param district 区
 * @param street 街道
 */
data class UserLocation(
    val id: Int,
    val name: String,
    val isDefault: Boolean = false,
    val latitude: Double,
    val longitude: Double,
    val province: String,
    val city: String,
    val district: String,
    val street: String
)