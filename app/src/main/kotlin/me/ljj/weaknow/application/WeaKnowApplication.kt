package me.ljj.weaknow.application

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.amap.api.location.AMapLocationClient
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.core.config.appModules
import me.ljj.weaknow.data.worker.NowWeatherSyncWorker
import me.ljj.weaknow.data.worker.LongTermWeatherSyncWorker
import me.ljj.weaknow.data.worker.MidTermWeatherSyncWorker
import me.ljj.weaknow.data.worker.ShortTermWeatherSyncWorker
import me.ljj.weaknow.manager.NowWeatherWarningManager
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
        initNowWeatherWarningService()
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
            .setRequiredNetworkType(NetworkType.CONNECTED) // 需要网络连接
            .build()
        // 实时天气同步任务
        val nowWorkRequest = PeriodicWorkRequestBuilder<NowWeatherSyncWorker>(
            15, TimeUnit.MINUTES
        ).setConstraints(constraints).addTag("weather").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "now_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            nowWorkRequest
        )
        // 短时天气同步任务
        val shortTermWorkRequest = PeriodicWorkRequestBuilder<ShortTermWeatherSyncWorker>(
            30, TimeUnit.MINUTES
        ).setConstraints(constraints).addTag("weather").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "short_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            shortTermWorkRequest
        )
        // 中时天气同步任务
        val midTermWorkRequest = PeriodicWorkRequestBuilder<MidTermWeatherSyncWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(constraints).addTag("weather").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "mid_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            midTermWorkRequest
        )
        // 长时天气同步任务
        val longTermWorkRequest = PeriodicWorkRequestBuilder<LongTermWeatherSyncWorker>(
            6, TimeUnit.HOURS
        ).setConstraints(constraints).addTag("weather").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "long_term_weather_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            longTermWorkRequest
        )
    }

    private fun initNowWeatherWarningService() {
        NowWeatherWarningManager.init(this@WeaKnowApplication)
        if (!NowWeatherWarningManager.isServiceRunning()) {
            NowWeatherWarningManager.startService()
        }
    }
}