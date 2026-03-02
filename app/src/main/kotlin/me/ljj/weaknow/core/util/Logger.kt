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
    private const val SYNC_LOG_FILE_NAME = "weather_sync.log"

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
            // 获取外部存储根目录
            val externalStorage = Environment.getExternalStorageDirectory()
            if (externalStorage == null) {
                e("无法获取外部存储目录")
                return
            }
            // 创建日志目录
            val logDir = File(externalStorage, HOME_DIR)
            if (!logDir.exists()) {
                val dirCreated = logDir.mkdirs()
                if (!dirCreated) {
                    e("创建日志目录失败: ${logDir.absolutePath}")
                    return
                }
            }
            // 确保目录存在且可写
            if (!logDir.exists() || !logDir.isDirectory || !logDir.canWrite()) {
                e("日志目录不可用: ${logDir.absolutePath}")
                return
            }
            // 创建日志文件
            val logFile = File(logDir, SYNC_LOG_FILE_NAME)
            // 如果文件不存在，先创建空文件
            if (!logFile.exists()) {
                try {
                    logFile.createNewFile()
                } catch (createException: Exception) {
                    e("创建日志文件失败: ${createException.message}")
                    return
                }
            }
            // 格式化时间戳
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault()).format(Date())
            // 写入日志
            FileWriter(logFile, true).use { writer ->
                writer.append("$timestamp ${level.name} $msg\n")
            }
        } catch (e: IOException) {
            e("写入日志文件失败: ${e.message}")
            e("完整路径: ${File(Environment.getExternalStorageDirectory(), HOME_DIR).absolutePath}/$SYNC_LOG_FILE_NAME")
        } catch (e: SecurityException) {
            e("权限不足，无法写入日志文件: ${e.message}")
        } catch (e: Exception) {
            e("日志写入异常: ${e.message}")
        }
    }

    enum class LogLevel() {
        DEBUG, INFO, WARN, ERROR
    }
}