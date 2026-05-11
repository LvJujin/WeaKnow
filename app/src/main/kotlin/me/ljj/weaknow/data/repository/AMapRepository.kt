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
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.local.database.AppDatabase
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.data.remote.client.AMapApiClient
import me.ljj.weaknow.domain.response.AMapSearchResponse
import kotlin.coroutines.resume

class AMapRepository(private val context: Context) {
    private var locationOption: AMapLocationClientOption = AMapLocationClientOption().apply {
        locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
        isNeedAddress = true
        isOnceLocation = true
        httpTimeOut = 10000
    }
    private val apiService = AMapApiClient.apiService
    private val databaseRepository = DatabaseRepository(AppDatabase.getDatabase(context))

    /* 组合方法 */
    suspend fun updateDefaultLocation() {
        // 先重新定位
        val locationResult = getLocation()
        if (locationResult.isSuccess && locationResult.getOrNull()?.errorCode == 0) {
            locationResult.getOrNull()?.let {
                val name = if (!it.district.isNullOrBlank()) it.district else it.city
                val entity = LocationEntity(
                    0, name, true,
                    it.longitude, it.latitude,
                    it.province, it.city, it.district
                )
                if (databaseRepository.locationDao().getLocationById(entity.id) != null) {
                    databaseRepository.locationDao().insertLocation(entity)
                }
            }
        } else {
            locationResult.exceptionOrNull()?.message?.let {
                Logger.w("定位失败: $it")
                Logger.writeToFile(Logger.LogLevel.WARN, "定位失败: $it")
            }
        }
    }

    /* 原子方法 */
    suspend fun getLocation(): Result<AMapLocation> {
        return try {
            kotlinx.coroutines.withTimeout(15_000L) {
                getLocationInternal()
            }
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Logger.w("定位超时")
            Result.failure(Exception("定位超时"))
        }
    }

    private suspend fun getLocationInternal(): Result<AMapLocation> = suspendCancellableCoroutine { continuation ->
        Logger.d("触发高德地图SDK定位")
        var resumed = false
        val client = AMapLocationClient(context.applicationContext).apply {
            setLocationOption(locationOption)
        }
        val listener = AMapLocationListener { location ->
            if (resumed) return@AMapLocationListener
            resumed = true
            try {
                client.stopLocation()
                client.setLocationListener(null)
                client.onDestroy()
            } catch (_: Exception) {}
            if (location != null && location.errorCode == 0) {
                continuation.resume(Result.success(location))
            } else {
                val errorMsg = location?.let {
                    "定位失败: ${it.errorCode}, ${it.errorInfo}"
                } ?: "定位失败: 位置信息为空"
                continuation.resume(Result.failure(Exception(errorMsg)))
            }
        }
        client.setLocationListener(listener)
        client.startLocation()
        continuation.invokeOnCancellation {
            if (!resumed) {
                resumed = true
                try {
                    client.stopLocation()
                    client.setLocationListener(null)
                    client.onDestroy()
                } catch (_: Exception) {}
            }
        }
    }

    suspend fun convertCoordinateToLocation(longitude: Double, latitude: Double): Result<AMapLocation> =
    suspendCancellableCoroutine { continuation ->
        var resumed = false
        val geocodeSearch = GeocodeSearch(context.applicationContext)
        val listener = object : GeocodeSearch.OnGeocodeSearchListener {
            override fun onRegeocodeSearched(result: RegeocodeResult?, rCode: Int) {
                if (resumed) return
                resumed = true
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
        continuation.invokeOnCancellation {
            if (!resumed) {
                resumed = true
                geocodeSearch.setOnGeocodeSearchListener(null)
            }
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