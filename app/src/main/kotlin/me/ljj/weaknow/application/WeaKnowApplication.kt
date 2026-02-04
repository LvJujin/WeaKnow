package me.ljj.weaknow.application

import android.app.Application
import android.util.Log
import com.amap.api.location.AMapLocationClient
import me.ljj.weaknow.core.util.LogUtil.Companion.TAG
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeaKnowApplication : Application() {
    val startTime = System.currentTimeMillis()

    override fun onCreate() {
        super.onCreate()
        Log.d(
            TAG, "WeaKnowApplication启动时间：" + "\n" +
                    "${SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss.SSS",
                        Locale.getDefault()
                    ).format(Date(startTime))}"
        )
        initAMap()
    }

    private fun initAMap() {
        try {
            AMapLocationClient.updatePrivacyShow(this,true,true)
            AMapLocationClient.updatePrivacyAgree(this,true)
        } catch (e: Exception) {
            Log.e(TAG, "初始化高德地图SDK失败: ${e.message}")
        }
    }
}