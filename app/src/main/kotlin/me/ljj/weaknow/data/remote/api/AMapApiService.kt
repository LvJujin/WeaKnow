package me.ljj.weaknow.data.remote.api

import me.ljj.weaknow.domain.response.AMapSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AMapApiService {
    @GET("/v3/place/text")
    suspend fun searchKeyword(
        @Query("key") apiKey: String,
        @Query("keywords") keywords: String,
        @Query("types") types: String,
        @Query("citylimit") citylimit: String
    ): Response<AMapSearchResponse>
}