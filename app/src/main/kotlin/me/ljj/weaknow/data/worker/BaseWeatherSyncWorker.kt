package me.ljj.weaknow.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.ljj.weaknow.core.util.Logger

abstract class BaseWeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    protected val workerName: String get() = this::class.simpleName ?: "UnknownWorker"
    protected abstract suspend fun syncWeather()

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Logger.writeToFile(Logger.LogLevel.INFO, "${workerName}执行定时任务")
                Logger.d("${workerName}正在同步天气数据...")
                syncWeather()
                Logger.d("${workerName}同步天气数据完毕")
                Result.success(workDataOf("status" to "success"))
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "${workerName}同步天气数据失败：\n${e.stackTraceToString()}")
                Logger.d("${workerName}同步天气数据失败")
                Result.failure(workDataOf("error" to e.message))
            }
        }
    }
}