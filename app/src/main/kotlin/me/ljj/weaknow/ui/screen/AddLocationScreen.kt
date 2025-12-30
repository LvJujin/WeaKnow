package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.amap.api.location.AMapLocation
import me.ljj.weaknow.core.constant.RecommendedCities
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.ui.component.GridItem
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel
import androidx.compose.runtime.collectAsState
import me.ljj.weaknow.core.constant.City

@Composable
fun AddLocationScreen(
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
                        onClick = { navController.navigate(Screen.UserLocation.route) {
                            launchSingleTop = true
                        } },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                            contentDescription = "返回管理所在地页"
                        )
                    }
                },
                titleContent = {
                    Text(
                        text = "添加所在地",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        AddLocationContent(context, viewModel, navController, innerPadding)
    }
}

@Composable
fun AddLocationContent(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    innerPadding: PaddingValues = PaddingValues()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding),
        contentAlignment = Alignment.Center
    ) {
        val columnSize = 3
        val existingLocations = viewModel.userLocationList.collectAsState().value
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnSize),
            modifier = Modifier.fillMaxSize()
        ) {
            items(1 + RecommendedCities.cities.size) { index ->
                val city = when (index) {
                    0 -> City("当前位置", 0.0, 0.0)
                    else -> RecommendedCities.cities[index - 1]
                }
                GridItem(
                    text = city.name,
                    index = index,
                    columnSize = columnSize,
                    enabled = when (index) {
                        0 -> !existingLocations.any { it.isDefault }
                        else -> !existingLocations.any { it.name == city.name + "市" }
                    }
                ) {
                    when (index) {
                        0 -> {
                            viewModel.getLocation(
                                onSuccess = { aMapLocation ->
                                    saveSelectedLocation(context, viewModel, aMapLocation, true)
                                    navController.navigate(Screen.UserLocation.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onFailure = { _ ->
                                    ToastManager.show(context, "获取位置信息失败")
                                }
                            )
                        }
                        else -> {
                            val lat = city.latitude
                            val lng = city.longitude
                            viewModel.convertCoordinateToLocation(
                                context, lat, lng,
                                onSuccess = { aMapLocation ->
                                    saveSelectedLocation(context, viewModel, aMapLocation, false)
                                    navController.navigate(Screen.UserLocation.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onFailure = { _ ->
                                    ToastManager.show(context, "获取位置信息失败")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun saveSelectedLocation(
    context: Context,
    viewModel: HomeViewModel,
    location: AMapLocation,
    isDefault: Boolean = false
) {
    val id = if (!location.district.isNullOrBlank()) location.adCode.toInt() else location.cityCode.toInt()
    val name = if (!location.district.isNullOrBlank()) location.district else location.city
    val location = LocationEntity(
        id, name, isDefault,
        location.latitude, location.longitude,
        location.province, location.city, location.district
    )
    viewModel.saveLocation(location) { result ->
        if (result) {
            viewModel.updateUserLocationsWithWeather()
            ToastManager.show(context, "位置保存成功")
        } else {
            ToastManager.show(context, "已有相同的所在地")
        }
    }
}