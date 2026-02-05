package me.ljj.weaknow.domain.response

import me.ljj.weaknow.domain.model.LookupLocation
import me.ljj.weaknow.domain.model.Refer

data class CityLookupResponse(
    val code: String,
    val location: List<LookupLocation> = emptyList(),
    val refer: Refer
)