@file:OptIn(ExperimentalMaterial3Api::class)

package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.collectLatest
import me.ljj.weaknow.R
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.component.QWeatherIcon
import me.ljj.weaknow.ui.component.RoundedCornerCard
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Calendar
import java.util.Locale

enum class Screen(val route: String) {
    Home("home"),
    UserLocation("userLocation"),
    AddLocation("addLocation")
}

enum class WallPaperType {
    IMAGE, COLOR, GRADIENT
}

@Composable
fun Navigation(context: Context, viewModel: HomeViewModel) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(context, viewModel, navController)
        }
        composable(
            Screen.UserLocation.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(240)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(240)
                )
            }
        ) {
            UserLocationScreen(context, viewModel, navController)
        }
        composable(
            Screen.AddLocation.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> 2 * fullWidth },
                    animationSpec = tween(240)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -2 * fullWidth },
                    animationSpec = tween(240)
                )
            }
        ) {
            AddLocationScreen(context, viewModel, navController)
        }
    }
}

/**
 * 主页
 */
@Composable
fun HomeScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                leftContent = {
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.UserLocation.route) {
                                launchSingleTop = true
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = Alpha.WIDGET),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "所在地管理")
                    }
                },
                titleContent = {
                    val locations by viewModel.userLocationList.collectAsState()
                    val locationIndex by viewModel.index.collectAsState()
                    if (locations.isEmpty()) {
                        Text("")
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = locations[locationIndex].name,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Row {
                                for (i in locations.indices) {
                                    val location = locations[i]
                                    Icon(
                                        imageVector = if (location.isDefault) {
                                            Icons.Default.LocationOn
                                        } else {
                                            Icons.Default.Circle
                                        },
                                        contentDescription = "",
                                        modifier = Modifier.size(8.dp),
                                        tint = if (i == locationIndex) {
                                            MaterialTheme.colorScheme.onBackground.copy(Alpha.WIDGET)
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(Alpha.WIDGET)
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                rightContent = {
                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { expanded = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = Alpha.WIDGET),
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "菜单")
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("设置") },
                                onClick = {
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("关于") },
                                onClick = {
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        BackgroundWallpaper {
            HomeContent(context, viewModel, navController, innerPadding)
        }
    }
}

/**
 * 背景壁纸，可使用图片、纯色、渐变色等
 */
@Composable
fun BackgroundWallpaper(
    type: WallPaperType = WallPaperType.COLOR,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().then(
            when (type) {
                WallPaperType.IMAGE -> Modifier
                WallPaperType.COLOR -> Modifier.background(MaterialTheme.colorScheme.background)
                WallPaperType.GRADIENT -> Modifier.background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary)
                    )
                )
            }
        )
    ) {
        if (type == WallPaperType.IMAGE) {
            Image(
                painter = painterResource(R.drawable.bg),
                contentDescription = "天气背景",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = Alpha.BACKGROUND),
                contentScale = ContentScale.Crop
            )
        }
        content()
    }
}

/**
 * 内容区
 */
@Composable
fun HomeContent(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    innerPadding: PaddingValues = PaddingValues()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var showTips by remember { mutableStateOf(true) }
    val locations by viewModel.userLocationList.collectAsState()
    val locationIndex by viewModel.index.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        if (locations.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "暂无位置数据",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "请添加位置以查看天气信息",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Button(
                    onClick = {
                        navController.navigate(Screen.UserLocation.route) {
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("添加位置")
                }
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    viewModel.syncWeatherForAll {
                        viewModel.updateAll {
                            isRefreshing = false
                            ToastManager.show(context, "刷新成功")
                        }
                    }
                },
                contentAlignment = Alignment.TopCenter
            ) {
                val currentPage = viewModel.index.collectAsState()
                val pagerState = rememberPagerState(
                    initialPage = 0, // TODO 改为持久化
                    pageCount = { locations.size }
                )
                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.currentPage }.collectLatest { page ->
                        if (page != currentPage.value && pagerState.isScrollInProgress) {
                            viewModel.updateIndex(page)
                        }
                    }
                }
                LaunchedEffect(currentPage.value) {
                    if (currentPage.value != pagerState.currentPage) {
                        pagerState.scrollToPage(currentPage.value)
                    }
                }
                HorizontalPager(
                    state = pagerState
                ) {
                    val nowWeather = viewModel.nowWeathers.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
                    val hourlyWeathers = viewModel.hourlyWeathers.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
                    val dailyWeathers = viewModel.dailyWeathers.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Padding.AREA_INNER),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
                    ) {
                        item {
                            Column(
                                modifier = Modifier.padding(Padding.AREA_INNER),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "${nowWeather?.temp}°",
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "最高${dailyWeathers?.get(0)?.tempMax}° 最低${dailyWeathers?.get(0)?.tempMin}°",
                                    fontSize = 18.sp
                                )
                                Text(
                                    "${nowWeather?.text}",
                                    fontSize = 18.sp
                                )
                            }
                        }
                        if (showTips) {
                            item {
                                RoundedCornerCard {
                                    Text(
                                        text = "提示",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        }
                        item {
                            RoundedCornerCard {
                                LazyRow(
                                    modifier = Modifier.clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                                ) {
                                    items(hourlyWeathers?.size ?: 0) { index ->
                                        val hourlyWeather = hourlyWeathers?.get(index)
                                        Column(
                                            modifier = Modifier.width(64.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                                        ) {
                                            Text(
                                                parseHour(hourlyWeather?.fxTime),
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            QWeatherIcon(hourlyWeather?.icon ?: "qweather")
                                            Text(
                                                "${hourlyWeather?.temp ?: "--"}°",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            RoundedCornerCard {
                                Column {
                                    Text(
                                        "近日天气",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    LazyRow(
                                        modifier = Modifier.clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                                    ) {
                                        items(dailyWeathers?.size ?: 0) { index ->
                                            val dailyWeather = dailyWeathers?.get(index)
                                            Column(
                                                modifier = Modifier.width(72.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                                            ) {
                                                val dateStr = dailyWeather?.fxDate
                                                val isDay = parseIsDay(dailyWeather?.sunrise, dailyWeather?.sunset)
                                                Text(
                                                    parseWeekDay(dateStr),
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    parseMonthDay(dateStr),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                Text(
                                                    if (isDay) {
                                                        dailyWeather?.textDay ?: ""
                                                    } else {
                                                        dailyWeather?.textNight ?: ""
                                                    },
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                QWeatherIcon(if (isDay) dailyWeather?.iconDay ?: "qweather" else dailyWeather?.iconNight ?: "qweather") // TODO 持久化：设置 -> 是否fill
                                                Text("${dailyWeather?.tempMax}°", style = MaterialTheme.typography.bodyMedium)
                                                Text("${dailyWeather?.tempMin}°", style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun parseHour(timeStr: String?): String {
    return if (timeStr != null) {
        try {
            val startIndex = timeStr.indexOf("T") + 1
            if (startIndex > 0 && timeStr.length >= startIndex + 2) {
                val hourStr = timeStr.substring(startIndex, startIndex + 2)
                val hour = hourStr.toIntOrNull()
                if (hour != null) {
                    "${hour}时"
                } else {
                    ""
                }
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    } else {
        ""
    }
}


fun parseIsDay(sunrise: String?, sunset: String?): Boolean {
    val currentTime = LocalTime.now()
    return if (sunrise != null && sunset != null) {
        try {
            val sunriseTime = LocalTime.parse(sunrise)
            val sunsetTime = LocalTime.parse(sunset)
            currentTime.isAfter(sunriseTime) && currentTime.isBefore(sunsetTime)
        } catch (_: Exception) {
            // 如果解析失败，使用默认时间
            currentTime.isAfter(LocalTime.parse("06:00")) && currentTime.isBefore(LocalTime.parse("18:00"))
        }
    } else {
        currentTime.isAfter(LocalTime.parse("06:00")) && currentTime.isBefore(LocalTime.parse("18:00"))
    }
}

fun parseMonthDay(dateStr: String?): String {
    val dateParts = dateStr?.split("-")
    return if (dateParts != null && dateParts.size == 3) {
        val month = dateParts[1].toIntOrNull()?.toString() ?: dateParts[1]
        val day = dateParts[2].toIntOrNull()?.toString() ?: dateParts[2]
        "${month}月${day}日"
    } else { "" }
}

fun parseWeekDay(dateStr: String?): String {
    return try {
        if (dateStr == null || dateStr.split("-").size != 3) return ""
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = format.parse(dateStr)
        val calendar = Calendar.getInstance()
        if (date != null) {
            calendar.time = date
        } else return ""
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        when (dayOfWeek) {
            Calendar.SUNDAY -> "周日"
            Calendar.MONDAY -> "周一"
            Calendar.TUESDAY -> "周二"
            Calendar.WEDNESDAY -> "周三"
            Calendar.THURSDAY -> "周四"
            Calendar.FRIDAY -> "周五"
            Calendar.SATURDAY -> "周六"
            else -> ""
        }
    } catch (_: Exception) {
        ""
    }
}
