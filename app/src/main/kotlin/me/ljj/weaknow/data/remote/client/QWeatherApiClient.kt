package me.ljj.weaknow.data.remote.client

import me.ljj.weaknow.core.constant.Key
import me.ljj.weaknow.data.remote.api.QWeatherApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.getValue

object QWeatherApiClient {
    private const val BASE_URL = "https://n22vhetc9b.re.qweatherapi.com"
    // 日志拦截器
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    // 身份认证头拦截器
    private val headerInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val newRequest = originalRequest.newBuilder()
            .header("X-QW-Api-Key", Key.QWEATHER_WEB_API_KEY)
            .header("X-Android-Package-Name", Key.PACKAGE_NAME)
            .header("X-Android-Cert", Key.CERT_SHA1)
            .build()
        chain.proceed(newRequest)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(headerInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: QWeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QWeatherApiService::class.java)
    }
}