package me.ljj.weaknow.domain.model

data class Refer(
    val sources: List<String> = emptyList(),
    val license: List<String> = emptyList()
)