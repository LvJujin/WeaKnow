package me.ljj.weaknow.data.repository

import android.content.Context
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import kotlinx.coroutines.suspendCancellableCoroutine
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
}