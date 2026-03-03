package me.ljj.weaknow.core.config

import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.PrefRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.viewmodel.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    single { QWeatherRepository(androidContext()) }
    single { AMapRepository(androidContext()) }
    single { DatabaseRepository(get()) }
    single { PrefRepository(androidContext()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get(), get(), get()) }
}

val appModules = listOf(repositoryModule, viewModelModule)