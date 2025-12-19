package me.ljj.weaknow.data.remote.api

import me.ljj.weaknow.domain.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface WeatherApiService {
    @GET("/v7/weather/now")
    suspend fun getCurrentWeather(
        @Header("X-QW-Api-Key") apiKey: String,
        @Header("X-Android-Package-Name") packageName: String,
        @Header("X-Android-Cert") cert: String,
        @Query("location") location: String
    ): Response<WeatherResponse>
}