package me.ljj.weaknow.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.repository.QWeatherRepository

class NowWeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val qWeatherRepository: QWeatherRepository = QWeatherRepository(applicationContext)

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Logger.writeToFile(Logger.LogLevel.INFO, "NowWeatherSyncWorker执行定时任务")
                Logger.d("NowWeatherSyncWorker正在同步天气数据...")
                qWeatherRepository.syncNowWeather()
                Logger.d("NowWeatherSyncWorker同步天气数据完毕")
                Result.success(workDataOf("status" to "success"))
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "NowWeatherSyncWorker同步天气数据失败：\n${e.stackTraceToString()}")
                Logger.d("NowWeatherSyncWorker同步天气数据失败")
                Result.failure(workDataOf("error" to e.message))
            }
        }
    }
}