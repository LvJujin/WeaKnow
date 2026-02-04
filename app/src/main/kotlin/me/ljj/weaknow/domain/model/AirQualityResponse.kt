package me.ljj.weaknow.domain.model

data class AirQualityResponse(
    val metadata: Metadata? = null,
    val indexes: List<AirQualityIndex>? = null,
    val pollutants: List<Pollutant>? = null,
    val stations: List<Station>? = null
)

data class Metadata(
    val tag: String
)

data class AirQualityIndex(
    val code: String,
    val name: String,
    val aqi: Double,
    val aqiDisplay: String,
    val level: Int?,
    val category: String?,
    val color: Color,
    val primaryPollutant: PrimaryPollutant?,
    val health: HealthInfo?
)

data class Color(
    val red: Int,
    val green: Int,
    val blue: Int,
    val alpha: Int
)

data class PrimaryPollutant(
    val code: String?,
    val name: String?,
    val fullName: String?
)

data class HealthInfo(
    val effect: String?,
    val advice: HealthAdvice
)

data class HealthAdvice(
    val generalPopulation: String?,
    val sensitivePopulation: String?
)

data class Pollutant(
    val code: String,
    val name: String,
    val fullName: String,
    val concentration: Concentration,
    val subIndexes: List<PollutantSubIndex>?
)

data class Concentration(
    val value: Double,
    val unit: String
)

data class PollutantSubIndex(
    val code: String?,
    val aqi: Double?,
    val aqiDisplay: String
)

data class Station(
    val id: String?,
    val name: String
)
