package me.ljj.weaknow.data.repository

import android.content.Context
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import com.amap.api.services.core.LatLonPoint
import com.amap.api.services.geocoder.GeocodeResult
import com.amap.api.services.geocoder.GeocodeSearch
import com.amap.api.services.geocoder.RegeocodeQuery
import com.amap.api.services.geocoder.RegeocodeResult
import kotlinx.coroutines.suspendCancellableCoroutine
import me.ljj.weaknow.core.constant.Key
import me.ljj.weaknow.data.remote.client.AMapApiClient
import me.ljj.weaknow.domain.response.AMapSearchResponse
import kotlin.coroutines.resume

class AMapRepository(private val context: Context) {
    // 初始化定位客户端
    private var locationClient: AMapLocationClient = AMapLocationClient(context)
    private var locationOption: AMapLocationClientOption = AMapLocationClientOption().apply {
        locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy     // 高精度定位
        isNeedAddress = true                                                        // 需要地址信息
        isOnceLocation = true                                                       // 只定位一次
        httpTimeOut = 10000                                                         // 设置超时时间
    }
    private val apiService = AMapApiClient.apiService

    init {
        locationClient.setLocationOption(locationOption)
    }

    suspend fun getLocation(): Result<AMapLocation> = suspendCancellableCoroutine { continuation ->
        val listener = AMapLocationListener { location ->
            locationClient.stopLocation()
            if (location != null && location.errorCode == 0) {
                continuation.resume(Result.success(location))
            } else {
                val errorMsg = if (location != null) {
                    "定位失败: ${location.errorCode}, ${location.errorInfo}"
                } else {
                    "定位失败: 位置信息为空"
                }
                continuation.resume(Result.failure(Exception(errorMsg)))
            }
        }
        locationClient.setLocationListener(listener)
        locationClient.startLocation()
        // 设置协程取消时的清理逻辑
        continuation.invokeOnCancellation {
            locationClient.stopLocation()
            locationClient.setLocationListener(null)
        }
    }

    suspend fun convertCoordinateToLocation(longitude: Double, latitude: Double): Result<AMapLocation> =
    suspendCancellableCoroutine { continuation ->
        val geocodeSearch = GeocodeSearch(context)
        val listener = object : GeocodeSearch.OnGeocodeSearchListener {
            override fun onRegeocodeSearched(result: RegeocodeResult?, rCode: Int) {
                if (rCode == 1000 && result != null) {
                    val regeocodeAddress = result.regeocodeAddress
                    val location = AMapLocation("amap").apply {
                        this.adCode = regeocodeAddress.adCode
                        this.cityCode = regeocodeAddress.cityCode
                        this.longitude = longitude
                        this.latitude = latitude
                        this.province = regeocodeAddress.province
                        this.city = regeocodeAddress.city
                        this.district = ""
                    }
                    continuation.resume(Result.success(location))
                } else {
                    val errorMsg = "逆地理编码失败: $rCode"
                    continuation.resume(Result.failure(Exception(errorMsg)))
                }
            }
            override fun onGeocodeSearched(geocodeResult: GeocodeResult?, rCode: Int) {}
        }
        geocodeSearch.setOnGeocodeSearchListener(listener)
        val query = RegeocodeQuery(LatLonPoint(latitude, longitude), 200f, GeocodeSearch.AMAP)
        geocodeSearch.getFromLocationAsyn(query)
        // 设置协程取消时的清理逻辑
        continuation.invokeOnCancellation {
            // 高德地图 SDK 没有直接取消请求的方法，通过移除监听器来清理
            geocodeSearch.setOnGeocodeSearchListener(null)
        }
    }

    suspend fun searchKeyword(keyword: String, citylimit: String): Result<AMapSearchResponse> {
        return try {
            val response = apiService.searchKeyword(
                Key.AMAP_WEB_API_KEY,
                keyword,
                "区县级地名",
                citylimit
            )
            if (response.isSuccessful) {
                response.body()?.let { aMapSearchResponse ->
                    Result.success(aMapSearchResponse)
                } ?: Result.failure(Exception("空白的响应"))
            } else {
                Result.failure(Exception("API错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}