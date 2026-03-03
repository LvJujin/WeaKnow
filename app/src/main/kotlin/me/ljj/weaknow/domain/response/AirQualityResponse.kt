package me.ljj.weaknow.domain.response

data class AirQualityResponse(
    val metadata: Metadata,
    val indexes: List<AirQualityIndex> = emptyList(),
    val pollutants: List<Pollutant> = emptyList(),
    val stations: List<Station> = emptyList()
)

data class Metadata(
    val tag: String
)

data class AirQualityIndex(
    val code: String,
    val name: String,
    val aqi: Double,
    val aqiDisplay: String,
    val level: String? = null,
    val category: String? = null,
    val color: Color,
    val primaryPollutant: PrimaryPollutant,
    val health: HealthInfo
)

data class Color(
    val red: Int,
    val green: Int,
    val blue: Int,
    val alpha: Int
)

data class PrimaryPollutant(
    val code: String? = null,
    val name: String? = null,
    val fullName: String? = null
)

data class HealthInfo(
    val effect: String? = null,
    val advice: HealthAdvice
)

data class HealthAdvice(
    val generalPopulation: String? = null,
    val sensitivePopulation: String? = null
)

data class Pollutant(
    val code: String,
    val name: String,
    val fullName: String,
    val concentration: Concentration,
    val subIndexes: List<PollutantSubIndex>
)

data class Concentration(
    val value: Double,
    val unit: String
)

data class PollutantSubIndex(
    val code: String? = null,
    val aqi: Double?,
    val aqiDisplay: String
)

data class Station(
    val id: String? = null,
    val name: String
)