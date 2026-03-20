package me.ljj.weaknow.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import me.ljj.weaknow.R
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.ui.activity.HomeActivity
import java.util.Locale

class NowWeatherWarningService : Service() {
    companion object {
        private const val NOTIFICATION_ID = 2003
        private const val CHANNEL_ID = "now_weather_warning_sync_channel"
        private const val WAKE_LOCK_TAG = "WeaKnow::NowWeatherWarningSync"

        private var isRunning = false

        fun isServiceRunning(): Boolean = isRunning
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var wakeLock: PowerManager.WakeLock? = null
    private val syncIntervalMillis = 5 * 60 * 1000L // 5 分钟

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        acquireWakeLock()
        isRunning = true
        Logger.writeToFile(Logger.LogLevel.INFO, "天气预警同步服务已启动")

        startPeriodicSync()
    }

    override fun onBind(p0: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        releaseWakeLock()
        serviceScope.cancel()
        isRunning = false
        Logger.writeToFile(Logger.LogLevel.INFO, "天气预警同步服务已停止")
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "天气预警同步服务",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "用于定时同步实时天气预警信息"
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, HomeActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("天气预警同步中")
            .setContentText("自动同步最新天气预警信息")
            .setSmallIcon(R.drawable.ic_pressure_gauge)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            WAKE_LOCK_TAG
        ).apply {
            setReferenceCounted(false)
            acquire(10 * 60 * 1000L) // 10 分钟超时
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        wakeLock = null
    }

    private fun startPeriodicSync() {
        serviceScope.launch {
            while (isActive) {
                try {
                    Logger.writeToFile(Logger.LogLevel.INFO, "开始同步天气预警数据")
                    QWeatherRepository(applicationContext).syncNowWeatherWarning()
                    updateNotification("上次同步：${getCurrentTime()}")
                } catch (e: Exception) {
                    Logger.writeToFile(Logger.LogLevel.ERROR, "天气预警同步失败：${e.message}")
                    e.printStackTrace()
                } finally {
                    delay(syncIntervalMillis)
                }
            }
        }
    }

    private fun getCurrentTime(): String {
        val calendar = java.util.Calendar.getInstance()
        val hour = String.format(Locale.CHINA, "%02d", calendar.get(java.util.Calendar.HOUR_OF_DAY))
        val minute = String.format(Locale.CHINA, "%02d", calendar.get(java.util.Calendar.MINUTE))
        val second = String.format(Locale.CHINA, "%02d", calendar.get(java.util.Calendar.SECOND))
        return "$hour:$minute:$second"
    }

    private fun updateNotification(contentText: String) {
        val notification = createNotification().apply {
            this.extras.putCharSequence(
                NotificationCompat.EXTRA_TEXT,
                contentText
            )
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}