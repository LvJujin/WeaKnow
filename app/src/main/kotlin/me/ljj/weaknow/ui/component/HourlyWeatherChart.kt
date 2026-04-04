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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.extension.toPx
import me.ljj.weaknow.core.util.StringParser.parseHour
import me.ljj.weaknow.domain.response.Hourly
import me.ljj.weaknow.viewmodel.HomeViewModel
import kotlin.math.roundToInt

@Composable
fun HourlyWeatherChart(
    viewModel: HomeViewModel,
    hourlies: List<Hourly>
) {
    if (hourlies.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "暂无数据", style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        val textMeasurer = rememberTextMeasurer()
        val primaryColor = MaterialTheme.colorScheme.primary
        val onSurfaceColor = MaterialTheme.colorScheme.onSurface
        val secondaryColor = MaterialTheme.colorScheme.secondary
        val tertiaryColor = MaterialTheme.colorScheme.tertiary
        val itemWidth = 60.dp
        val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }
        val chartHeight = 200.dp
        val chartHeightPx = with(LocalDensity.current) { chartHeight.toPx() }
        val yAxisWidth = 28.dp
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
        var currentSelectedIndex by remember { mutableIntStateOf(0) }
        val displayIndex = currentSelectedIndex.coerceIn(0, hourlies.size - 1)
        LaunchedEffect(scrollState.value, containerWidth) {
            if (containerWidth > 0 && hourlies.isNotEmpty()) {
                val contentWidth = itemWidthPx * hourlies.size
                val maxScroll = (contentWidth - containerWidth).coerceAtLeast(0f)
                val scrollProgress = if (maxScroll > 0) scrollState.value / maxScroll else 0f
                
                val indicatorXInWindow = itemWidthPx / 2 + scrollProgress * (containerWidth - itemWidthPx)
                val indicatorXInContent = scrollState.value + indicatorXInWindow
                
                val nearestIndex = (indicatorXInContent / itemWidthPx).toInt()
                    .coerceIn(0, hourlies.size - 1)
                if (nearestIndex != currentSelectedIndex) {
                    currentSelectedIndex = nearestIndex
                }
            }
            scrollOffset = scrollState.value.toFloat()
        }
        RoundedCornerCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Padding.AREA_INNER)
                ) {
                    HourlyWeatherDetail(
                        viewModel,
                        hourly = hourlies.getOrElse(displayIndex) { hourlies.first() }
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
                            .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                            .background(MaterialTheme.colorScheme.background)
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
                                    val fillPath = Path()
                                    val points = mutableListOf<Offset>()
                                    hourlies.forEachIndexed { index, _ ->
                                        val temp = temperatures.getOrElse(index) { 0 }
                                        val x = index * itemWidthPx + itemWidthPx / 2
                                        val normalizedTemp = (temp - minTemp).toFloat() / tempRange
                                        val y = chartHeightPx * (1 - normalizedTemp)
                                        points.add(Offset(x, y))
                                    }
                                    
                                    if (points.isNotEmpty()) {
                                        path.moveTo(points[0].x, points[0].y)
                                        fillPath.moveTo(points[0].x, chartHeightPx)
                                        fillPath.lineTo(points[0].x, points[0].y)
                                        
                                        for (i in 0 until points.size - 1) {
                                            val p0 = points.getOrElse(i - 1) { points[i] }
                                            val p1 = points[i]
                                            val p2 = points[i + 1]
                                            val p3 = points.getOrElse(i + 2) { p2 }
                                            
                                            val cp1x = p1.x + (p2.x - p0.x) / 6
                                            val cp1y = p1.y + (p2.y - p0.y) / 6
                                            val cp2x = p2.x - (p3.x - p1.x) / 6
                                            val cp2y = p2.y - (p3.y - p1.y) / 6
                                            
                                            path.cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                                            fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                                        }
                                        
                                        fillPath.lineTo(points.last().x, chartHeightPx)
                                        fillPath.close()
                                        
                                        drawPath(
                                            path = fillPath,
                                            color = tertiaryColor.copy(Alpha.BACKGROUND)
                                        )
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
                                        Text(
                                            text = parseHour(hourly.fxTime),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (index == currentSelectedIndex) secondaryColor else onSurfaceColor.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                                if (containerWidth > 0 && hourlies.isNotEmpty()) {
                                    val selectedPointX = currentSelectedIndex * itemWidthPx + itemWidthPx / 2
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    (selectedPointX - pointRadiusPx).roundToInt(),
                                                    ((1 - (temperatures.getOrElse(
                                                        currentSelectedIndex
                                                    ) { 0 } - minTemp).toFloat() / tempRange) * chartHeightPx - pointRadiusPx).roundToInt()
                                                )
                                            }
                                            .size(pointRadius * 2)
                                            .background(secondaryColor, RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                        if (containerWidth > 0 && hourlies.isNotEmpty()) {
                            val contentWidth = itemWidthPx * hourlies.size
                            val maxScroll = (contentWidth - containerWidth).coerceAtLeast(0f)
                            val scrollProgress = if (maxScroll > 0) scrollOffset / maxScroll else 0f
                            val indicatorXInWindow = itemWidthPx / 2 + scrollProgress * (containerWidth - itemWidthPx)
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (indicatorXInWindow - 1.dp.toPx()).roundToInt(),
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
                        }
                    }
                }
            }
        }
    }
}

/**
 * 顶部天气详情区域
 */
@Composable
private fun HourlyWeatherDetail(
    viewModel: HomeViewModel,
    hourly: Hourly
) {
    val isFill = viewModel.weatherIconType.collectAsState().value
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            parseHour(hourly.fxTime),
            style = MaterialTheme.typography.labelSmall
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QWeatherIcon(hourly.icon, isFill, size = Size.ICON_BIG, pop = hourly.pop)
            Text(
                "${hourly.temp}°",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                hourly.text,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
            Text(
                "${hourly.windDir}${hourly.windScale}级",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
        }
    }
}