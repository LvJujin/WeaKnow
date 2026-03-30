package me.ljj.weaknow.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.extension.toPx
import me.ljj.weaknow.domain.response.Hourly
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HourlyWeatherChart(
    hourlies: List<Hourly>,
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0
) {
    if (hourlies.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "暂无数据", style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        val textMeasurer = rememberTextMeasurer()
        val primaryColor = MaterialTheme.colorScheme.primary
        val onSurfaceColor = MaterialTheme.colorScheme.onSurface
        val secondaryColor = MaterialTheme.colorScheme.secondary
        val itemWidth = 60.dp
        val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }
        val chartHeight = 200.dp
        val chartHeightPx = with(LocalDensity.current) { chartHeight.toPx() }
        val yAxisWidth = 50.dp
        val bottomAxisHeight = 40.dp
        val pointRadius = 6.dp
        val pointRadiusPx = with(LocalDensity.current) { pointRadius.toPx() }
        val lineStrokeWidth = 3.dp.toPx()
        val temperatures = hourlies.map { it.temp.toIntOrNull() ?: 0 }
        val minTemp = (temperatures.minOrNull() ?: 0) / 5 * 5 - 5
        val maxTemp = ((temperatures.maxOrNull() ?: 0) + 4) / 5 * 5 + 5
        val tempRange = maxTemp - minTemp
        val totalWidth = itemWidth * hourlies.size
        val scrollState = rememberScrollState()
        var scrollOffset by remember { mutableFloatStateOf(0f) }
        var containerWidth by remember { mutableFloatStateOf(0f) }
        var currentSelectedIndex by remember { mutableIntStateOf(selectedIndex) }
        val displayIndex = currentSelectedIndex.coerceIn(0, hourlies.size - 1)
        LaunchedEffect(selectedIndex) {
            currentSelectedIndex = selectedIndex
        }
        LaunchedEffect(scrollState.value, containerWidth) {
            if (containerWidth > 0 && hourlies.isNotEmpty()) {
                val centerScrollPosition = scrollState.value + containerWidth / 2
                val centerIndex = (centerScrollPosition / itemWidthPx).toInt()
                    .coerceIn(0, hourlies.size - 1)
                if (centerIndex != currentSelectedIndex) {
                    currentSelectedIndex = centerIndex
                }
            }
            scrollOffset = scrollState.value.toFloat()
        }
        RoundedCornerCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Padding.AREA_INNER)
                ) {
                    HourlyWeatherDetail(
                        hourly = hourlies.getOrNull(displayIndex) ?: hourlies.first()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(yAxisWidth)
                            .height(chartHeight + bottomAxisHeight)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 5
                            val tempStepCount = (maxTemp - minTemp) / step

                            for (i in 0..tempStepCount) {
                                val temp = maxTemp - i * step
                                val y = (i.toFloat() / tempStepCount) * chartHeightPx

                                drawLine(
                                    color = onSurfaceColor.copy(alpha = 0.2f),
                                    start = Offset(size.width - 8.dp.toPx(), y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )

                                val text = "${temp}°"
                                val textLayoutResult = textMeasurer.measure(
                                    text = text,
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        color = onSurfaceColor.copy(alpha = 0.6f)
                                    )
                                )
                                drawText(
                                    textLayoutResult = textLayoutResult,
                                    topLeft = Offset(
                                        4.dp.toPx(),
                                        y - textLayoutResult.size.height / 2
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(chartHeight + bottomAxisHeight)
                            .onSizeChanged { containerWidth = it.width.toFloat() }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(scrollState)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(totalWidth)
                                    .height(chartHeight + bottomAxisHeight)
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(chartHeight)
                                ) {
                                    val path = Path()
                                    val points = mutableListOf<Offset>()

                                    hourlies.forEachIndexed { index, _ ->
                                        val temp = temperatures.getOrElse(index) { 0 }
                                        val x = index * itemWidthPx + itemWidthPx / 2
                                        val normalizedTemp = (temp - minTemp).toFloat() / tempRange
                                        val y = chartHeightPx * (1 - normalizedTemp)
                                        points.add(Offset(x, y))

                                        if (index == 0) {
                                            path.moveTo(x, y)
                                        } else {
                                            path.lineTo(x, y)
                                        }
                                    }

                                    drawPath(
                                        path = path,
                                        color = primaryColor,
                                        style = Stroke(width = lineStrokeWidth, cap = StrokeCap.Round)
                                    )

                                    points.forEachIndexed { index, point ->
                                        val isSelected = index == currentSelectedIndex
                                        drawCircle(
                                            color = if (isSelected) secondaryColor else primaryColor,
                                            radius = if (isSelected) pointRadiusPx else pointRadiusPx * 0.6f,
                                            center = point
                                        )
                                    }
                                }

                                val timeLabels = listOf("现在", "1小时", "2小时", "3小时", "4小时", "5小时", "6小时", "7小时", "8小时", "9小时", "10小时", "11小时", "12小时", "13小时", "14小时", "15小时", "16小时", "17小时", "18小时", "19小时", "20小时", "21小时", "22小时", "23小时")

                                hourlies.forEachIndexed { index, hourly ->
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    (index * itemWidthPx).roundToInt(),
                                                    chartHeightPx.toInt()
                                                )
                                            }
                                            .width(itemWidth)
                                            .height(bottomAxisHeight)
                                            .padding(top = 4.dp),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        val timeLabel = if (index < timeLabels.size) timeLabels[index] else {
                                            try {
                                                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mmSS", Locale.CHINA)
                                                val outputFormat = SimpleDateFormat("HH:mm", Locale.CHINA)
                                                val date = inputFormat.parse(hourly.fxTime)
                                                date?.let { outputFormat.format(it) } ?: ""
                                            } catch (e: Exception) {
                                                ""
                                            }
                                        }
                                        Text(
                                            text = timeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (index == currentSelectedIndex) secondaryColor else onSurfaceColor.copy(alpha = 0.6f)
                                        )
                                    }
                                }

                                val indicatorX = currentSelectedIndex * itemWidthPx + itemWidthPx / 2

                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (indicatorX - 1.dp.toPx()).roundToInt(),
                                                0
                                            )
                                        }
                                        .width(2.dp)
                                        .height(chartHeight)
                                        .background(
                                            secondaryColor.copy(alpha = 0.5f),
                                            RoundedCornerShape(1.dp)
                                        )
                                )

                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (indicatorX - pointRadiusPx).roundToInt(),
                                                ((1 - (temperatures.getOrElse(currentSelectedIndex) { 0 } - minTemp).toFloat() / tempRange) * chartHeightPx - pointRadiusPx).roundToInt()
                                            )
                                        }
                                        .size(pointRadius * 2)
                                        .background(secondaryColor, RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyWeatherDetail(
    hourly: Hourly,
    modifier: Modifier = Modifier
) {
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Padding.CARD_INNER),
        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${hourly.temp}°",
                    style = MaterialTheme.typography.displayMedium,
                    color = secondaryColor
                )
                Text(
                    text = hourly.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurfaceColor
                )
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "体感",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${hourly.temp}°",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "降水",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${hourly.precip}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceColor
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WeatherDetailItem(label = "湿度", value = "${hourly.humidity}%")
            WeatherDetailItem(label = "气压", value = "${hourly.pressure}hPa")
            WeatherDetailItem(label = "风速", value = "${hourly.windSpeed}km/h")
            WeatherDetailItem(label = "云量", value = "${hourly.cloud ?: "0"}%")
        }
    }
}

@Composable
private fun WeatherDetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = onSurfaceColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = onSurfaceColor.copy(alpha = 0.6f)
        )
    }
}