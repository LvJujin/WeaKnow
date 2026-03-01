package me.ljj.weaknow.application

import android.app.Application
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.amap.api.location.AMapLocationClient
import me.ljj.weaknow.core.util.LogUtil.Companion.TAG
import me.ljj.weaknow.data.worker.WeatherSyncWorker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeaKnowApplication : Application() {
    private val startTime = System.currentTimeMillis()

    override fun onCreate() {
        super.onCreate()
        Log.d(
            TAG, "WeaKnow启动时间：" + "\n" +
                    SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss.SSS",
                        Locale.getDefault()
                    ).format(Date(startTime))
        )
        initAMap()
        initWorkManager()
    }

    private fun initAMap() {
        try {
            AMapLocationClient.updatePrivacyShow(this, true, true)
            AMapLocationClient.updatePrivacyAgree(this, true)
        } catch (e: Exception) {
            Log.e(TAG, "初始化高德地图SDK失败: ${e.message}")
        }
    }

    private fun initWorkManager() {
        Log.d(TAG, "初始化WorkManager")
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // 需要网络连接
            .build()
        val periodicWorkRequest = PeriodicWorkRequestBuilder<WeatherSyncWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(constraints).addTag("weather").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "weather_sync_work",
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicWorkRequest
        )
    }
}