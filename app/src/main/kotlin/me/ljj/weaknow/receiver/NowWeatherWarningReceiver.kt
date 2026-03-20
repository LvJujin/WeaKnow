package me.ljj.weaknow.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.manager.NowWeatherWarningManager

class NowWeatherWarningSyncReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                handleBootCompleted(context)
            }
        }
    }

    private fun handleBootCompleted(context: Context) {
        NowWeatherWarningManager.init(context.applicationContext)
        NowWeatherWarningManager.startService()
        Logger.writeToFile(Logger.LogLevel.INFO, "设备启动完成，已启动天气预警同步服务")
    }
}