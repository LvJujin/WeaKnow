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
import me.ljj.weaknow.core.constant.Settings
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
                        onClick = { navController.navigate(Screen.Home.route) {
                            launchSingleTop = true
                            popUpTo(Screen.Setting.route) { inclusive = true }
                        } },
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
        SettingContent(context, viewModel, innerPadding)
    }
}

@Composable
private fun SettingContent(
    context: Context,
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
                val weatherIconType = viewModel.weatherIconType.collectAsState().value
                val weatherIconTypeBuilder = SelectionDialog(
                    Settings.WeatherIconType.selection,
                    Settings.WeatherIconType.selection.options.indexOfFirst {it.value == weatherIconType}
                ) { value ->
                    viewModel.changeWeatherIconType(value)
                }
                SettingItem(
                    title = Settings.WeatherIconType.selection.title,
                    status = when (weatherIconType) {
                        false -> Settings.WeatherIconType.selection.options.first { !it.value }.text
                        true -> Settings.WeatherIconType.selection.options.first { it.value }.text
                    }
                ) {
                    weatherIconTypeBuilder.show()
                }
                weatherIconTypeBuilder.Dialog()
            }
        }
    }
}