package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.constant.TimeConstants.ANIMATION_TIME
import me.ljj.weaknow.core.constant.Width
import me.ljj.weaknow.core.extension.formatedDateToDateString
import me.ljj.weaknow.core.extension.rgba
import me.ljj.weaknow.core.extension.toFormattedDateString
import me.ljj.weaknow.core.util.StringParser.generateAlertName
import me.ljj.weaknow.core.util.StringParser.generateTemperatureTrend
import me.ljj.weaknow.core.util.StringParser.generateWeatherAdvice
import me.ljj.weaknow.core.util.StringParser.parseIsDay
import me.ljj.weaknow.core.util.StringParser.parseWeekDay
import me.ljj.weaknow.domain.response.WeatherIndexType
import me.ljj.weaknow.ui.component.DailyWeatherGridItem
import me.ljj.weaknow.ui.component.HourlyWeatherChart
import me.ljj.weaknow.ui.component.QWeatherIcon
import me.ljj.weaknow.ui.component.RoundedCornerCard
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.ui.theme.ColorUtil
import me.ljj.weaknow.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
    if (!alerts.isNullOrEmpty()) {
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
    val dailies = viewModel.dailyWeathers.collectAsState().value[locationIndex]
    val isFill = viewModel.weatherIconType.collectAsState().value
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {
        dailies?.let {
            RoundedCornerCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                var currentIndex by remember { mutableIntStateOf(0) }
                val daily = dailies[currentIndex.coerceIn(0, dailies.size - 1)]
                val isDay = parseIsDay(daily.sunrise, daily.sunset)
                val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
                val availableDates = remember(dailies) {
                    dailies.mapNotNull { daily ->
                        try {
                            LocalDate.parse(daily.fxDate, dateFormatter)
                        } catch (e: Exception) {
                            null
                        }
                    }.toSet()
                }
                var selectedDate by remember { mutableStateOf(availableDates.elementAtOrNull(currentIndex)) }
                var showDatePicker by remember { mutableStateOf(false) }
                val selectableDates = remember(availableDates) {
                    object : SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            val date = LocalDate.ofEpochDay(utcTimeMillis / 86400000)
                            return date in availableDates
                        }
                    }
                }
                if (showDatePicker && selectedDate != null) {
                    val datePickerState = androidx.compose.material3.rememberDatePickerState(
                        initialSelectedDateMillis = selectedDate!!.toEpochDay() * 86400000,
                        selectableDates = selectableDates
                    )
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            Button(
                                onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        val selectedLocalDate = LocalDate.ofEpochDay(millis / 86400000)
                                        val newIndex = dailies.indexOfFirst {
                                            LocalDate.parse(it.fxDate, dateFormatter) == selectedLocalDate
                                        }
                                        if (newIndex >= 0) {
                                            currentIndex = newIndex
                                            selectedDate = selectedLocalDate
                                        }
                                    }
                                    showDatePicker = false
                                }
                            ) {
                                Text("确定")
                            }
                        }
                    ) {
                        DatePicker(
                            state = datePickerState,
                            showModeToggle = false
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                currentIndex--
                            },
                            enabled = currentIndex > 0
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "上一个每日天气",
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                                .clickable { showDatePicker = !showDatePicker },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${daily.fxDate.replace("-", "/")} ${parseWeekDay(daily.fxDate)}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Icon(
                                if (showDatePicker) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "选择日期",
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                        IconButton(
                            onClick = {
                                currentIndex++
                            },
                            enabled = currentIndex < dailies.size - 1
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "下一个每日天气",
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QWeatherIcon(
                            iconNode = if (isDay) daily.iconDay else daily.iconNight,
                            isFill = isFill,
                            size = Size.ICON_BIG
                        )
                        Text(
                            "${daily.tempMin}°~${daily.tempMax}°",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Text(
                        if (isDay) daily.textDay else daily.textNight,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        if (isDay) {
                            "${daily.windDirDay} ${daily.windScaleDay} 级"
                        } else {
                            "${daily.windDirNight} ${daily.windScaleNight} 级"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                        ) {
                            DailyWeatherGridItem(daily.uvIndex, "紫外线", Modifier.weight(1f))
                            DailyWeatherGridItem("${daily.humidity}％", "相对湿度", Modifier.weight(1f))
                            DailyWeatherGridItem("${daily.pressure}百帕", "大气压强", Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                        ) {
                            DailyWeatherGridItem("${daily.vis}公里", "能见度", Modifier.weight(1f))
                            DailyWeatherGridItem("${daily.precip}毫米", "降水量", Modifier.weight(1f))
                            daily.cloud?.let {
                                DailyWeatherGridItem("${it}％", "云量", Modifier.weight(1f))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                        ) {
                            daily.sunrise?.let {
                                DailyWeatherGridItem(it, "日出", Modifier.weight(1f))
                            }
                            daily.sunset?.let {
                                DailyWeatherGridItem(it, "日落", Modifier.weight(1f))
                            }
                            DailyWeatherGridItem(daily.moonPhase, "月相", Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AirQualityDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val airQuality = viewModel.airQuality.collectAsState().value[locationIndex]
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {
        airQuality?.let {
            val indexes = airQuality.first
            val pollutants = airQuality.second
            val mainIndex = indexes.find { it.name == "AQI (CN)" } ?: indexes[0]
            RoundedCornerCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
                        ) {
                            Text(
                                "${mainIndex.aqiDisplay}-${mainIndex.category}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                mainIndex.name,
                                color = MaterialTheme.colorScheme.outline,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(Size.ICON_BIG)
                                .clip(CircleShape)
                                .background(
                                    Color.rgba(
                                        red = mainIndex.color.red,
                                        green = mainIndex.color.green,
                                        blue = mainIndex.color.blue,
                                        alpha = mainIndex.color.alpha
                                    )
                                )
                        )
                    }
                    HorizontalDivider(
                        thickness = Width.BORDER_LINE,
                        color = MaterialTheme.colorScheme.outline
                    )
                    // 污染物
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(
                            pollutants.size
                        ) { i ->
                            val pollutant = pollutants[i]
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    pollutant.name,
                                    color = MaterialTheme.colorScheme.outline,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    "${pollutant.concentration.value}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    pollutant.concentration.unit,
                                    color = MaterialTheme.colorScheme.outline,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
        // TODO：每日空气质量预报
    }
}

@Composable
fun WeatherIndexDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    val weatherIndexes = viewModel.weatherIndices.collectAsState().value[locationIndex]
    weatherIndexes?.let {
        val scope = rememberCoroutineScope()
        val lazyListState = rememberLazyListState()
        val types = WeatherIndexType.getTypeValues().mapNotNull { type ->
            val name = weatherIndexes.firstOrNull { it.type.toInt() == type }?.name
            if (name != null) Pair(type, name) else null
        }
        val pagerState = rememberPagerState(
            initialPage = 0,
            pageCount = { types.size }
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
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(
                state = lazyListState,
                horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(types.size) { index ->
                    Text(
                        text = types[index].second,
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
                val typologicWeatherIndexes = weatherIndexes.filter { it.type.toInt() == types[page].first }
                val nowWeatherIndex = typologicWeatherIndexes.minByOrNull { it.date }
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN),
                    ) {
                        nowWeatherIndex?.let {
                            RoundedCornerCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            it.category,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        VerticalDivider(
                                            thickness = Width.BORDER_LINE,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            it.level,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    }
                                    it.text?.let { text ->
                                        Text(
                                            text,
                                            color = MaterialTheme.colorScheme.outline,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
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
}

@Composable
fun TemperatureDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {

    }
}

@Composable
fun HumidityDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {

    }
}

@Composable
fun PressureDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {

    }
}

@Composable
fun WindDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {

    }
}

@Composable
fun RainDetail(
    viewModel: HomeViewModel,
    locationIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {

    }
}