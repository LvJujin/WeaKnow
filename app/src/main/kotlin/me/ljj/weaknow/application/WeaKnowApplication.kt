package me.ljj.weaknow.application

import android.app.Application
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.amap.api.location.AMapLocationClient
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.core.config.appModules
import me.ljj.weaknow.data.worker.RealTimeWeatherSyncWorker
import me.ljj.weaknow.data.worker.LongTermWeatherSyncWorker
import me.ljj.weaknow.data.worker.MidTermWeatherSyncWorker
import me.ljj.weaknow.data.worker.ShortTermWeatherSyncWorker
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeaKnowApplication : Application() {
    private val startTime = System.currentTimeMillis()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WeaKnowApplication)
            modules(appModules)
        }
        Logger.d(
            "WeaKnow启动时间：" + "\n" +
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
            Logger.e("初始化高德地图SDK失败: ${e.message}")
        }
    }

    private fun initWorkManager() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)  // 需要网络连接
            .setRequiresBatteryNotLow(false)                // 允许在低电量时执行
            .setRequiresCharging(false)                     // 不需要充电状态
            .setRequiresDeviceIdle(false)                   // 允许在设备空闲时执行
            .setRequiresStorageNotLow(false)                // 允许在存储空间不足时执行
            .build()
        // 实时天气同步任务
        val realTimeWorkRequest = PeriodicWorkRequestBuilder<RealTimeWeatherSyncWorker>(
            15, TimeUnit.MINUTES
        ).setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
            .addTag("weather")
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "real_time_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            realTimeWorkRequest
        )
        // 短时天气同步任务
        val shortTermWorkRequest = PeriodicWorkRequestBuilder<ShortTermWeatherSyncWorker>(
            30, TimeUnit.MINUTES
        ).setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .setInitialDelay(5, TimeUnit.MINUTES)
            .addTag("weather")
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "short_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            shortTermWorkRequest
        )
        // 中时天气同步任务
        val midTermWorkRequest = PeriodicWorkRequestBuilder<MidTermWeatherSyncWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .setInitialDelay(10, TimeUnit.MINUTES)
            .addTag("weather")
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "mid_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            midTermWorkRequest
        )
        // 长时天气同步任务
        val longTermWorkRequest = PeriodicWorkRequestBuilder<LongTermWeatherSyncWorker>(
            6, TimeUnit.HOURS
        ).setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .setInitialDelay(15, TimeUnit.MINUTES)
            .addTag("weather")
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "long_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            longTermWorkRequest
        )
    }
}