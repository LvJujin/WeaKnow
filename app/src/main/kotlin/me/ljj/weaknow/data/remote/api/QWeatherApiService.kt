package me.ljj.weaknow.data.remote.api

import me.ljj.weaknow.domain.response.AirQualityResponse
import me.ljj.weaknow.domain.response.CityLookupResponse
import me.ljj.weaknow.domain.response.DailyWeatherResponse
import me.ljj.weaknow.domain.response.HourlyWeatherResponse
import me.ljj.weaknow.domain.response.NowWeatherResponse
import me.ljj.weaknow.domain.response.WeatherWarningResponse
import me.ljj.weaknow.domain.response.WeatherIndexResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface QWeatherApiService {
    @GET("/geo/v2/city/lookup")
    suspend fun lookupCity(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Query("location") location: String,
        @Query("range") range: String,
        @Query("number") number: Int,
        @Query("lang") lang: String
    ): Response<CityLookupResponse>

    @GET("/v7/weather/now")
    suspend fun getNowWeather(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Query("location") location: String
    ): Response<NowWeatherResponse>

    @GET("/v7/weather/{days}")
    suspend fun getDailyWeather(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Path("days") days: String = "7d",
        @Query("location") location: String
    ): Response<DailyWeatherResponse>

    @GET("/v7/weather/{hours}")
    suspend fun getHourlyWeather(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Path("hours") hours: String = "24h",
        @Query("location") location: String
    ): Response<HourlyWeatherResponse>

    @GET("/airquality/v1/current/{latitude}/{longitude}")
    suspend fun getAirQuality(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Path("longitude") longitude: Double,
        @Path("latitude") latitude: Double
    ): Response<AirQualityResponse>

    @GET("/v7/indices/{days}")
    suspend fun getWeatherIndices(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Path("days") days: String = "1d",
        @Query("location") location: String,
        @Query("type") type: String
    ): Response<WeatherIndexResponse>

    @GET("/weatheralert/v1/current/{latitude}/{longitude}")
    suspend fun getWeatherWarning(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Path("longitude") longitude: Double,
        @Path("latitude") latitude: Double,
        @Query("lang") lang: String,
        @Query("localTime") localTime: Boolean = true
    ): Response<WeatherWarningResponse>
}