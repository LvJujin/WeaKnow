package me.ljj.weaknow.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.ljj.weaknow.core.util.LogUtil
import me.ljj.weaknow.viewmodel.HomeViewModel
import org.koin.java.KoinJavaComponent.inject

class WeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val homeViewModel: HomeViewModel by inject(HomeViewModel::class.java)

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                LogUtil.writeToFile(LogUtil.LogLevel.INFO, "WeatherSyncWorker执行定时任务")
                LogUtil.d("WeatherSyncWorker正在同步天气数据...")
                homeViewModel.syncWeatherForAll()
                LogUtil.d("WeatherSyncWorker同步天气数据完毕")
                Result.success(workDataOf("status" to "success"))
            } catch (e: Exception) {
                LogUtil.d("WeatherSyncWorker同步天气数据失败")
                Result.failure(workDataOf("error" to e.message))
            }
        }
    }
}