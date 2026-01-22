package me.ljj.weaknow.domain.model

data class CityLookupResponse(
    val code: String,
    val location: List<LookupLocation> = listOf(),
    val refer: Refer
)
