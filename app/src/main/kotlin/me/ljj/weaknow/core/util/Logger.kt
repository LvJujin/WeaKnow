package me.ljj.weaknow.core.util

import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("unused")
object Logger {
    private const val TAG = "WeaKnow"
    private const val HOME_DIR = "weaknow"
    private const val LOG_FILE_NAME = "weather_sync.log"

    fun d(msg: String) {
        Log.d(TAG, msg)
    }

    fun w(msg: String) {
        Log.w(TAG, msg)
    }

    fun e(msg: String) {
        Log.e(TAG, msg)
    }

    fun i(msg: String) {
        Log.i(TAG, msg)
    }

    /**
     * 写入日志到文件
     */
    fun writeToFile(level: LogLevel, msg: String) {
        try {
            // 创建日志目录
            val logDir = File(Environment.getExternalStorageDirectory(), HOME_DIR)
            if (!logDir.exists()) {
                logDir.mkdirs()
            }
            // 创建日志文件
            val logFile = File(logDir, LOG_FILE_NAME)
            // 格式化时间戳
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault()).format(Date())
            // 写入日志
            FileWriter(logFile, true).use { writer ->
                writer.append("[$timestamp] [${level.name}] $msg\n")
            }
        } catch (e: IOException) {
            Log.e(TAG, "写入日志文件失败: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "日志写入异常: ${e.message}")
        }
    }

    enum class LogLevel() {
        DEBUG, INFO, WARN, ERROR
    }
}