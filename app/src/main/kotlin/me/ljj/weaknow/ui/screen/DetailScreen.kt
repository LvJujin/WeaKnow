package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.Height
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.constant.TimeConstants.ANIMATION_TIME
import me.ljj.weaknow.core.constant.Width
import me.ljj.weaknow.core.extension.formatedDateToDateString
import me.ljj.weaknow.core.extension.toFormattedDateString
import me.ljj.weaknow.core.util.StringParser.generateAlertName
import me.ljj.weaknow.core.util.StringParser.generateTemperatureTrend
import me.ljj.weaknow.core.util.StringParser.generateWeatherAdvice
import me.ljj.weaknow.ui.component.HourlyWeatherChart
import me.ljj.weaknow.ui.component.QWeatherIcon
import me.ljj.weaknow.ui.component.RoundedCornerCard
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.ui.theme.ColorUtil
import me.ljj.weaknow.viewmodel.HomeViewModel
import java.util.Date

enum class PageTag(val description: String) {
    Warning("预警"),
    Hourly("逐小时天气"),
    Daily("每日天气"),
    AirQuality("空气质量"),
    WeatherIndex("天气指数"),
    Temperature("温度"),
    Humidity("湿度"),
    Pressure("气压"),
    Wind("风向"),
    Rain("降雨")
}

@Composable
fun DetailScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    pageTag: PageTag = PageTag.Hourly
) {
    val locationIndex = viewModel.index.collectAsState().value
    Scaffold(
        topBar = {
            TopTitleBar(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentConstraintType = TitleContentConstraintType.START,
                leftContent = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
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
                    val location = viewModel.userLocationList.collectAsState().value[locationIndex]
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                    ) {
                        Text(
                            text = location.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = Date().toFormattedDateString(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        DetailContent(viewModel, innerPadding, locationIndex, pageTag)
    }
}

@Composable
fun DetailContent(
    viewModel: HomeViewModel,
    innerPadding: PaddingValues,
    locationIndex: Int,
    pageTag: PageTag = PageTag.Hourly
) {
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    // 可用页签
    val availablePages = PageTag.entries.toList()
        .filter { !viewModel.alerts.collectAsState().value[locationIndex].isNullOrEmpty() || it != PageTag.Warning }
    val pagerState = rememberPagerState(
        initialPage = availablePages.indexOf(pageTag).coerceAtLeast(0),
        pageCount = { availablePages.size }
    )
    LaunchedEffect(pagerState.currentPage) {
        val targetIndex = pagerState.currentPage
        val viewportWidth = lazyListState.layoutInfo.viewportSize.width
        val visibleItem = lazyListState.layoutInfo.visibleItemsInfo.find { it.index == targetIndex }
        val itemWidth = visibleItem?.size ?: 100
        lazyListState.animateScrollToItem(
            targetIndex,
            -(viewportWidth - itemWidth) / 2
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        Column {
            // 页签
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Padding.AREA_INNER),
                state = lazyListState,
                contentPadding = PaddingValues(horizontal = Padding.AREA_INNER),
                horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
            ) {
                items(availablePages.size) { index ->
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = index,
                                    animationSpec = tween(ANIMATION_TIME)
                                )
                            }
                        },
                        enabled = pagerState.currentPage != index,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Text(text = availablePages[index].description)
                    }
                }
            }
            // 页面内容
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
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (availablePages[page]) {
                        PageTag.Warning -> WarningDetail(viewModel, locationIndex)
                        PageTag.Hourly -> HourlyDetail(viewModel, locationIndex)
                        PageTag.Daily -> DailyDetail(viewModel, locationIndex)
                        PageTag.AirQuality -> AirQualityDetail(viewModel, locationIndex)
                        PageTag.WeatherIndex -> WeatherIndexDetail(viewModel, locationIndex)
                        PageTag.Temperature -> TemperatureDetail(viewModel, locationIndex)
                        PageTag.Humidity -> HumidityDetail(viewModel, locationIndex)
                        PageTag.Pressure -> PressureDetail(viewModel, locationIndex)
                        PageTag.Wind -> WindDetail(viewModel, locationIndex)
                        PageTag.Rain -> RainDetail(viewModel, locationIndex)
                    }
                }
            }
        }
    }
}

@Composable
fun WarningDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val scope = rememberCoroutineScope()
    val alerts = viewModel.alerts.collectAsState().value[locationIndex]
    if (alerts.isNullOrEmpty()) {
        Text(
            text = "暂无预警",
            modifier = Modifier
                .fillMaxWidth()
                .height(Height.PLACEHOLDER),
            textAlign = TextAlign.Center
        )
    } else {
        val pagerState = rememberPagerState(
            initialPage = 0,
            pageCount = { alerts.size }
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(alerts.size) { index ->
                    Text(
                        text = generateAlertName(alerts[index].first),
                        textDecoration = if (pagerState.currentPage == index) TextDecoration.Underline else null,
                        color = if (pagerState.currentPage == index) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.clickable {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = index,
                                    animationSpec = tween(ANIMATION_TIME)
                                )
                            }
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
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
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val alertWithAttributions = alerts[page]
                    val alert = alertWithAttributions.first
                    val attributions = alertWithAttributions.second
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN),
                    ) {
                        RoundedCornerCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                                    ) {
                                        Text(
                                            text = generateAlertName(alert),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = alert.issuedTime.formatedDateToDateString(),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Text(
                                            text = attributions[0],
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.padding(Padding.WIDGET_INNER)
                                    ) {
                                        QWeatherIcon(
                                            alert.icon,
                                            color = ColorUtil.fromString(alert.color.code),
                                            size = Size.ICON_BIG
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    thickness = Width.BORDER_LINE,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = alert.description
                                )
                            }
                        }
                        alert.criteria?.let {
                            RoundedCornerCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                                ) {
                                    Text(
                                        "关于",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    HorizontalDivider(
                                        thickness = Width.BORDER_LINE,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = it
                                    )
                                }
                            }
                        }
                        alert.instruction?.let {
                            RoundedCornerCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                                ) {
                                    Text(
                                        "指南",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    HorizontalDivider(
                                        thickness = Width.BORDER_LINE,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = it
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HourlyDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val hourlies = viewModel.hourlyWeathers.collectAsState().value[locationIndex]
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {
        hourlies?.let {
            HourlyWeatherChart(
                viewModel,
                hourlies
            )
        }
        generateTemperatureTrend(hourlies)?.let {
            RoundedCornerCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                ) {
                    Text(
                        text = "温度趋势",
                        style = MaterialTheme.typography.titleMedium
                    )
                    HorizontalDivider(
                        thickness = Width.BORDER_LINE,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        generateWeatherAdvice(hourlies)?.let {
            RoundedCornerCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                ) {
                    Text(
                        text = "天气建议",
                        style = MaterialTheme.typography.titleMedium
                    )
                    HorizontalDivider(
                        thickness = Width.BORDER_LINE,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun DailyDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val daily = viewModel.dailyWeathers.collectAsState().value[locationIndex]
    Text(text = "DailyDetail")
}

@Composable
fun AirQualityDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val airQuality = viewModel.airQuality.collectAsState().value[locationIndex]
    Text(text = "AirQualityDetail")
}

@Composable
fun WeatherIndexDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val weatherIndex = viewModel.weatherIndices.collectAsState().value[locationIndex]
    Text(text = "WeatherIndexDetail")
}

@Composable
fun TemperatureDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {

    Text(text = "TemperatureDetail")
}

@Composable
fun HumidityDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Text(text = "HumidityDetail")
}

@Composable
fun PressureDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Text(text = "PressureDetail")
}

@Composable
fun WindDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Text(text = "WindDetail")
}

@Composable
fun RainDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Text(text = "RainDetail")
}