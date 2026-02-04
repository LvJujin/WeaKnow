package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Setting
import me.ljj.weaknow.ui.component.SelectionDialog
import me.ljj.weaknow.ui.component.SettingCategory
import me.ljj.weaknow.ui.component.SettingItem
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel

@Composable
fun SettingScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentConstraintType = TitleContentConstraintType.START,
                leftContent = {
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                launchSingleTop = true
                                popUpTo(Screen.Setting.route) { inclusive = true }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回首页"
                        )
                    }
                },
                titleContent = {
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        SettingContent(viewModel, innerPadding)
    }
}

@Composable
private fun SettingContent(
    viewModel: HomeViewModel,
    innerPadding: PaddingValues
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
            .padding(horizontal = Padding.AREA_INNER),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
        ) {
            SettingCategory {
                // 逐小时天气预报小时数
                val hourlyWeatherHours = viewModel.hourlyWeatherHours.collectAsState().value
                SelectionDialog(
                    Setting.HourlyWeatherHours.selection,
                    Setting.HourlyWeatherHours.selection.options.indexOfFirst {it.value == hourlyWeatherHours}
                ) { value ->
                    viewModel.changeHourlyWeatherHours(value)
                }.apply {
                    SettingItem(
                        title = Setting.HourlyWeatherHours.selection.title,
                        status = Setting.HourlyWeatherHours.selection.options.first { it.value == hourlyWeatherHours }.text
                    ) { show() }
                    Dialog()
                }
                // 每日天气预报天数
                val dailyWeatherDays = viewModel.dailyWeatherDays.collectAsState().value
                SelectionDialog(
                    Setting.DailyWeatherDays.selection,
                    Setting.DailyWeatherDays.selection.options.indexOfFirst {it.value == dailyWeatherDays}
                ) { value ->
                    viewModel.changeDailyWeatherDays(value)
                }.apply {
                    SettingItem(
                        title = Setting.DailyWeatherDays.selection.title,
                        status = Setting.DailyWeatherDays.selection.options.first { it.value == dailyWeatherDays }.text
                    ) { show() }
                    Dialog()
                }
            }
            SettingCategory {
                // 天气图标类型
                val weatherIconType = viewModel.weatherIconType.collectAsState().value
                SelectionDialog(
                    Setting.WeatherIconType.selection,
                    Setting.WeatherIconType.selection.options.indexOfFirst {it.value == weatherIconType}
                ) { value ->
                    viewModel.changeWeatherIconType(value)
                }.apply {
                    SettingItem(
                        title = Setting.WeatherIconType.selection.title,
                        status = Setting.WeatherIconType.selection.options.first { it.value == weatherIconType }.text
                    ) { show() }
                    Dialog()
                }
            }
        }
    }
}