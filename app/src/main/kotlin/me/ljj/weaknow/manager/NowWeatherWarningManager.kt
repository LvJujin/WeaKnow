package me.ljj.weaknow.manager

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.service.NowWeatherWarningService

@SuppressLint("StaticFieldLeak")
object NowWeatherWarningManager {
    private var context: Context? = null

    fun init(context: Context) {
        this.context = context.applicationContext
    }

    private fun getContext(): Context {
        return context ?:
        throw IllegalStateException("NowWeatherWarningManager 未初始化，请先调用 initialize() 方法")
    }

    fun startService() {
        try {
            val context = getContext()
            val intent = Intent(context, NowWeatherWarningService::class.java)

            context.startForegroundService(intent)

            Logger.writeToFile(Logger.LogLevel.INFO, "已启动天气预警同步服务")
        } catch (e: Exception) {
            Logger.e("启动天气预警同步服务时出错：${e.message}")
        }
    }

    fun stopService() {
        try {
            val context = getContext()
            val intent = Intent(context, NowWeatherWarningService::class.java)
            context.stopService(intent)
            Logger.writeToFile(Logger.LogLevel.INFO, "已停止天气预警同步服务")
        } catch (e: Exception) {
            Logger.e("停止天气预警同步服务时出错：${e.message}")
        }
    }

    fun isServiceRunning(): Boolean {
        return NowWeatherWarningService.isServiceRunning()
    }
}
