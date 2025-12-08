package me.ljj.weaknow.domain.model

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val province: String,
    val city: String,
    val district: String,
    val street: String
)