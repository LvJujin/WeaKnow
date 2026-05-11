package me.ljj.weaknow.data.worker

import android.content.Context
import androidx.work.WorkerParameters
import me.ljj.weaknow.data.repository.QWeatherRepository
import org.koin.java.KoinJavaComponent.inject

class ShortTermWeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : BaseWeatherSyncWorker(context, params) {
    private val qWeatherRepository: QWeatherRepository by inject(QWeatherRepository::class.java)

    override suspend fun syncWeather() {
        qWeatherRepository.syncShortTermWeather()
    }
}