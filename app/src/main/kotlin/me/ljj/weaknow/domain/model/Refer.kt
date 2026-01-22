package me.ljj.weaknow.domain.model

data class Refer(
    val sources: List<String> = listOf(),
    val license: List<String> = listOf()
)
