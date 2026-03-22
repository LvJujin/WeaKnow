package me.ljj.weaknow.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.ljj.weaknow.core.util.Logger
import me.ljj.weaknow.data.repository.QWeatherRepository
import org.koin.java.KoinJavaComponent.inject

class ShortTermWeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val qWeatherRepository: QWeatherRepository by inject(QWeatherRepository::class.java)

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Logger.writeToFile(Logger.LogLevel.INFO, "ShortTermWeatherSyncWorker执行定时任务")
                Logger.d("ShortTermWeatherSyncWorker正在同步天气数据...")
                qWeatherRepository.syncShortTermWeather()
                Logger.d("ShortTermWeatherSyncWorker同步天气数据完毕")
                Result.success(workDataOf("status" to "success"))
            } catch (e: Exception) {
                Logger.writeToFile(Logger.LogLevel.ERROR, "ShortTermWeatherSyncWorker同步天气数据失败：\n${e.stackTraceToString()}")
                Logger.d("ShortTermWeatherSyncWorker同步天气数据失败")
                Result.failure(workDataOf("error" to e.message))
            }
        }
    }
}