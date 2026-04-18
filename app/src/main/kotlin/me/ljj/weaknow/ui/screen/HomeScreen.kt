package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Living
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SportsHandball
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.ljj.weaknow.R
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.constant.TimeConstants.ANIMATION_TIME
import me.ljj.weaknow.core.constant.Width
import me.ljj.weaknow.core.util.NetworkUtil
import me.ljj.weaknow.core.util.StringParser.generateFeelsLikeAdvice
import me.ljj.weaknow.core.util.StringParser.generateHumidityAdvice
import me.ljj.weaknow.core.util.StringParser.generatePressureAdvice
import me.ljj.weaknow.core.util.StringParser.generateVisAdvice
import me.ljj.weaknow.core.util.StringParser.generateWeatherAdvice
import me.ljj.weaknow.core.util.StringParser.parseHour
import me.ljj.weaknow.core.util.StringParser.parseIsDay
import me.ljj.weaknow.core.util.StringParser.parseMonthDay
import me.ljj.weaknow.core.util.StringParser.parseWeekDay
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.domain.model.UserLocation
import me.ljj.weaknow.domain.response.Alert
import me.ljj.weaknow.domain.response.Daily
import me.ljj.weaknow.domain.response.Hourly
import me.ljj.weaknow.domain.response.Now
import me.ljj.weaknow.domain.response.WeatherIndexType
import me.ljj.weaknow.ui.component.PressureGauge
import me.ljj.weaknow.ui.component.QWeatherIcon
import me.ljj.weaknow.ui.component.RoundedCornerCard
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.ui.component.WeatherIndexDescription
import me.ljj.weaknow.ui.component.WeatherIndexGridItem
import me.ljj.weaknow.ui.component.WindCompass
import me.ljj.weaknow.ui.layout.SquareCardGrid
import me.ljj.weaknow.ui.layout.VerticalCardGrid
import me.ljj.weaknow.ui.layout.WeatherIndexContent
import me.ljj.weaknow.ui.theme.ColorUtil
import me.ljj.weaknow.viewmodel.HomeViewModel
import java.time.LocalTime

enum class Screen(val route: String) {
    Home("home"),
    UserLocation("userLocation"),
    AddLocation("addLocation"),
    Setting("setting"),
    About("about"),
    Detail("detail/{pageTag}");
    companion object {
        fun toDetailPage(pageTag: PageTag): String {
            return "detail/${pageTag.name}"
        }
    }
}

enum class WeatherBackgroundType(val animationRes: Int) {
    NIGHT(R.raw.bg_night),
    SUNNY(R.raw.bg_sunny),
    RAINY(R.raw.bg_rainy),
    CLOUDY(R.raw.bg_cloudy),
    SNOWY(R.raw.bg_snowy),
    HAZY(R.raw.bg_rainy),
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
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            }
        ) {
            UserLocationScreen(context, viewModel, navController)
        }
        composable(
            Screen.AddLocation.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = {  fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            }
        ) {
            AddLocationScreen(context, viewModel, navController)
        }
        composable(
            Screen.Setting.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            }
        ) {
            SettingScreen(viewModel, navController)
        }
        composable(
            Screen.About.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(ANIMATION_TIME)
                )
            }
        ) {
            AboutScreen(navController)
        }
        composable(
            Screen.Detail.route,
            arguments = listOf(
                navArgument("pageTag") { type = NavType.StringType }
            ),
            enterTransition = {
                fadeIn(
                    animationSpec = tween(ANIMATION_TIME)
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(ANIMATION_TIME)
                )
            }
        ) { backStackEntry ->
            val pageTagName = backStackEntry.arguments?.getString("pageTag") ?: PageTag.Hourly.name
            val pageTag = PageTag.valueOf(pageTagName)
            DetailScreen(viewModel, navController, pageTag)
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
                    val updating by viewModel.updating.collectAsState()
                    val locations by viewModel.userLocationList.collectAsState()
                    val locationIndex by viewModel.index.collectAsState()
                    if (locations.isEmpty() || updating) {
                        Text("")
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = locations[locationIndex.coerceIn(0, locations.size - 1)].name,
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
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(Alpha.WIDGET))
                        ) {
                            DropdownMenuItem(
                                text = { Text("设置") },
                                onClick = {
                                    expanded = false
                                    navController.navigate(Screen.Setting.route) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("关于") },
                                onClick = {
                                    expanded = false
                                    navController.navigate(Screen.About.route) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        BackgroundWallpaper(
            viewModel = viewModel
        ) {
            HomeContent(context, viewModel, navController, innerPadding)
        }
    }
}

/**
 * 背景壁纸
 */
@Composable
fun BackgroundWallpaper(
    viewModel: HomeViewModel,
    content: @Composable () -> Unit
) {
    val updating by viewModel.updating.collectAsState()
    val index by viewModel.index.collectAsState()
    val locations by viewModel.userLocationList.collectAsState()
    val now = viewModel.nowWeathers.collectAsState().value[index]
    val weatherType = now?.let {
        getWeatherBackgroundType(it.icon)
    } ?: WeatherBackgroundType.SUNNY
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        AnimatedContent(
            targetState = weatherType,
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = ANIMATION_TIME)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = ANIMATION_TIME))
            },
            label = "WeatherBackgroundTransition"
        ) { targetWeatherType ->
            val compositionResult = rememberLottieComposition(
                LottieCompositionSpec.RawRes(targetWeatherType.animationRes)
            )
            if (!updating && locations.isNotEmpty() && compositionResult.isSuccess) {
                val composition = compositionResult.value
                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    isPlaying = true,
                    speed = 1.0f,
                    restartOnPlay = false
                )
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    clipToCompositionBounds = false
                )
            }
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
    val updating by viewModel.updating.collectAsState()
    val locations by viewModel.userLocationList.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            // 背景渐变遮罩
            .background(
                Brush.verticalGradient(
                    colors = if (locations.isEmpty()) {
                        listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Transparent
                        )
                    } else if (isSystemInDarkTheme()) {
                        listOf(
                            Color.Black.copy(0.24f),
                            Color.Black.copy(0.48f),
                            Color.Black.copy(0.72f)
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(0.24f),
                            Color.Black.copy(0.48f)
                        )
                    }
                )
            )
    ) {
        if (updating) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.secondary,
                    strokeWidth = 6.dp
                )
            }
        } else if (locations.isEmpty()) {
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
            WeatherArea(context, viewModel, navController, locations)
        }
    }
}

@Composable
fun WeatherArea(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    locations: List<UserLocation>
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val nowWeathers by viewModel.nowWeathers.collectAsState()
    val hourlyWeathers by viewModel.hourlyWeathers.collectAsState()
    val dailyWeathers by viewModel.dailyWeathers.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    val weatherIconType by viewModel.weatherIconType.collectAsState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!NetworkUtil.checkAndToast(context)) return@PullToRefreshBox
            isRefreshing = true
            scope.launch {
                viewModel.syncWeatherForAll()
                viewModel.updateAll()
                isRefreshing = false
                ToastManager.show(context, "刷新成功")
            }
        },
        contentAlignment = Alignment.TopCenter
    ) {
        val currentPage by viewModel.index.collectAsState()
        val safeInitialPage = if (locations.isNotEmpty()) {
            currentPage.coerceIn(0, locations.size - 1)
        } else { 0 }
        val pagerState = rememberPagerState(
            initialPage = safeInitialPage,
            pageCount = { locations.size }
        )
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.currentPage }.collectLatest { page ->
                if (page != currentPage) {
                    viewModel.changeIndex(page)
                }
            }
        }
        LaunchedEffect(currentPage) {
            if (currentPage != pagerState.currentPage) {
                pagerState.scrollToPage(currentPage)
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Padding.AREA_INNER),
            beyondViewportPageCount = 1,
            pageSpacing = Padding.CARD_BETWEEN,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapPositionalThreshold = 0.3f
            )
        ) { page ->
            val index = page.coerceIn(0, (locations.size - 1))
            val nowWeather = nowWeathers[index]
            val hourly = hourlyWeathers[index]
            val daily = dailyWeathers[index]
            val alert = alerts[index]
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
            ) {
                item {
                    NowWeatherForecast(navController, nowWeather, daily)
                }
                if (!alert.isNullOrEmpty()) {
                    item {
                        Alert(navController, alert)
                    }
                }
                item {
                    HourlyWeatherForecast(navController, nowWeather, hourly, weatherIconType)
                }
                item {
                    DailyWeatherForecast(navController, daily, weatherIconType)
                }
                item {
                    TipsArea(viewModel, navController, locations, index)
                }
                item {
                    LivingIndexCard(viewModel, navController, locations, index)
                }
                item {
                    DataSourceStatement(weatherIconType)
                }
            }
        }
    }
}

@Composable
fun NowWeatherForecast(
    navController: NavController,
    nowWeather: Now?,
    dailyWeathers: List<Daily>?
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
            .clickable(onClick = {
                navController.navigate(Screen.toDetailPage(PageTag.Hourly)) {
                    launchSingleTop = true
                }
            })
            .padding(Padding.AREA_INNER),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "${nowWeather?.temp ?: "--"}°",
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "最高${dailyWeathers?.get(0)?.tempMax ?: "--"}° 最低${dailyWeathers?.get(0)?.tempMin ?: "--"}°",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            nowWeather?.text ?: "未知",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun Alert(
    navController: NavController,
    alerts: List<Pair<Alert, List<String>>>
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { alerts.size }
    )
    val hasLeft = pagerState.currentPage > 0
    val hasRight = pagerState.currentPage < pagerState.pageCount - 1
    RoundedCornerCard(
        modifier = Modifier.fillMaxWidth(),
        clickable = true,
        onClick = {
            navController.navigate(Screen.toDetailPage(PageTag.Warning)) { launchSingleTop = true }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ChevronLeft,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 8.dp, height = 16.dp)
                    .scale(scaleX = 1.5f, scaleY = 3f)
                    .then(if (hasLeft) Modifier.alpha(0.5f) else Modifier.alpha(0f))
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = Padding.AREA_INNER),
                beyondViewportPageCount = 1,
                pageSpacing = Padding.CARD_BETWEEN,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.3f
                )
            ) { page ->
                val alert = alerts[page]
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QWeatherIcon(alert.first.icon, color = ColorUtil.fromString(alert.first.color.code))
                        Text(
                            text = alert.first.eventType.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = alert.first.headline,
                        style = MaterialTheme.typography.bodyLarge,
                        minLines = 2
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 8.dp, height = 16.dp)
                    .scale(scaleX = 1.5f, scaleY = 3f)
                    .then(if (hasRight) Modifier.alpha(0.5f) else Modifier.alpha(0f))
            )
        }
    }
}

@Composable
fun HourlyWeatherForecast(
    navController: NavController,
    nowWeather: Now?,
    hourlyWeathers: List<Hourly>?,
    weatherIconType: Boolean
) {
    RoundedCornerCard(
        modifier = Modifier.fillMaxWidth(),
        clickable = true,
        onClick = {
            navController.navigate(Screen.toDetailPage(PageTag.Hourly)) { launchSingleTop = true }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
        ) {
            generateWeatherAdvice(hourlyWeathers)?.let {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        null
                    )
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(
                    thickness = Width.BORDER_LINE,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            LazyRow(
                modifier = Modifier.clip(RoundedCornerShape(Size.ROUNDED_CORNER))
            ) {
                item {
                    Column(
                        modifier = Modifier.width(64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                    ) {
                        Text(
                            "现在",
                            style = MaterialTheme.typography.titleSmall
                        )
                        QWeatherIcon(nowWeather?.icon, isFill = weatherIconType)
                        Text(
                            "${nowWeather?.temp ?: "--"}°",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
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
                        QWeatherIcon(hourlyWeather?.icon, isFill = weatherIconType, pop = hourlyWeather?.pop)
                        Text(
                            "${hourlyWeather?.temp ?: "--"}°",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyWeatherForecast(
    navController: NavController,
    dailyWeathers: List<Daily>?,
    weatherIconType: Boolean
) {
    RoundedCornerCard(
        modifier = Modifier.fillMaxWidth(),
        clickable = true,
        onClick = {
            navController.navigate(Screen.toDetailPage(PageTag.Daily)) { launchSingleTop = true }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
        ) {
            Text(
                "近日天气",
                style = MaterialTheme.typography.titleMedium
            )
            HorizontalDivider(
                thickness = Width.BORDER_LINE,
                color = MaterialTheme.colorScheme.outline
            )
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Size.ROUNDED_CORNER)),
                horizontalArrangement = Arrangement.Center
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
                        QWeatherIcon(if (isDay) dailyWeather?.iconDay else dailyWeather?.iconNight, weatherIconType)
                        Text("${dailyWeather?.tempMax}°", style = MaterialTheme.typography.bodyMedium)
                        Text("${dailyWeather?.tempMin}°", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun TipsArea(
    viewModel: HomeViewModel,
    navController: NavController,
    locations: List<UserLocation>,
    locationIndex: Int
) {
    val now = viewModel.nowWeathers.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
    val airQuality = viewModel.airQuality.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
    val uvIndex = viewModel.weatherIndices.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]?.filter { it.type.toInt() == WeatherIndexType.UV.value }
    VerticalCardGrid {
        item({
            WeatherIndexContent(
                Icons.Default.Cloud,
                title = "空气质量",
                content = {
                    WeatherIndexDescription(
                        airQuality?.first?.first()?.category ?: "未知",
                        airQuality?.first?.first()?.aqiDisplay ?: "--"
                    )
                },
                advice = airQuality?.first?.first()?.health?.advice?.generalPopulation ?: "无建议"
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.AirQuality)) { launchSingleTop = true }
        }
        item({
            val nowUvIndex = uvIndex?.minByOrNull { it.date }
            WeatherIndexContent(
                Icons.Default.WbSunny,
                title = "紫外线指数",
                content = {
                    WeatherIndexDescription(
                        nowUvIndex?.category ?: "未知",
                        nowUvIndex?.level ?: "-"
                    )
                },
                advice = nowUvIndex?.text ?: "无建议"
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.WeatherIndex)) { launchSingleTop = true }
        }
        item({
            WeatherIndexContent(
                Icons.Default.Thermostat,
                title = "体感温度",
                content = {
                    WeatherIndexDescription(
                        "${now?.feelsLike ?: "--"}°",
                        "实际气温：${now?.temp}°"
                    )
                },
                advice = generateFeelsLikeAdvice(now?.feelsLike, now?.temp)
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.Daily)) { launchSingleTop = true }
        }
        item({
            WeatherIndexContent(
                Icons.Default.Air,
                title = "风",
                content = {
                    now?.let {
                        WindCompass(
                            now.wind360,
                            now.windScale
                        )
                    } ?: WeatherIndexDescription(
                        "未知",
                        "-级 | --km/h"
                    )
                }
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.Daily)) { launchSingleTop = true }
        }
        item({
            WeatherIndexContent(
                Icons.Default.WaterDrop,
                title = "湿度",
                content = {
                    WeatherIndexDescription(
                        "${now?.humidity ?: "--"}%"
                    )
                },
                advice = generateHumidityAdvice(now?.humidity)
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.Daily)) { launchSingleTop = true }
        }
        item({
            WeatherIndexContent(
                Icons.Default.Visibility,
                title = "能见度",
                content = {
                    WeatherIndexDescription(
                        "${now?.vis ?: "--"}km"
                    )
                },
                advice = generateVisAdvice(now?.vis)
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.WeatherIndex)) { launchSingleTop = true }
        }
        item({
            WeatherIndexContent(
                ImageVector.vectorResource(R.drawable.ic_pressure_gauge),
                title = "气压",
                content = {
                    PressureGauge(now?.pressure)
                },
                advice = generatePressureAdvice(now?.pressure)
            )
        }) {
            navController.navigate(Screen.toDetailPage(PageTag.Daily)) { launchSingleTop = true }
        }
    }
}

@Composable
fun LivingIndexCard(
    viewModel: HomeViewModel,
    navController: NavController,
    locations: List<UserLocation>,
    locationIndex: Int
) {
    val weatherIndices = viewModel.weatherIndices.collectAsState().value[locationIndex.coerceIn(0, (locations.size - 1))]
    RoundedCornerCard(
        clickable = true,
        onClick = {
            navController.navigate(Screen.toDetailPage(PageTag.WeatherIndex)) { launchSingleTop = true }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
        ) {
            // 标题行
            Row(
                horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Living, contentDescription = null,
                    modifier = Modifier.size(Size.ICON)
                )
                Text(
                    "天气指数",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            // 九宫格区域
            SquareCardGrid(3) {
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.CLOTHING.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        ImageVector.vectorResource(R.drawable.ic_clothing),
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.CLOTHING.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.SPORT.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.SportsHandball,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.SPORT.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.COLD.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.Medication,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.COLD.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.CAR_WASH.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.DirectionsCar,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.CAR_WASH.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.FISHING.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        ImageVector.vectorResource(R.drawable.ic_fishing),
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.FISHING.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.SUNSCREEN.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.Umbrella,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.SUNSCREEN.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.POLLEN_ALLERGY.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.Masks,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.POLLEN_ALLERGY.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.TRAFFIC.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.Traffic,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.TRAFFIC.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
                item {
                    WeatherIndexGridItem(
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.TRAVEL.value }
                            ?.minByOrNull { it.date }?.name ?: "未知",
                        Icons.Default.TravelExplore,
                        weatherIndices?.filter { it.type.toInt() == WeatherIndexType.TRAVEL.value }
                            ?.minByOrNull { it.date }?.category ?: "无描述",
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun DataSourceStatement(weatherIconType: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Padding.LOCATION_CARD_INNER),
        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("数据由 ")
            QWeatherIcon("qweather", weatherIconType)
            Text("和风天气 提供")
        }
    }
}

fun getWeatherBackgroundType(
    codeStr: String
): WeatherBackgroundType {
    val time = LocalTime.now()
    return if (time.hour >= 19 || time.hour <= 6) {
        WeatherBackgroundType.NIGHT
    } else {
        when (codeStr.toIntOrNull()) {
            in 150..153 -> WeatherBackgroundType.NIGHT
            in 300..399 -> WeatherBackgroundType.RAINY
            in 101..104 -> WeatherBackgroundType.CLOUDY
            in 400..499 -> WeatherBackgroundType.SNOWY
            in 500..515 -> WeatherBackgroundType.HAZY
            else -> WeatherBackgroundType.SUNNY
        }
    }
}