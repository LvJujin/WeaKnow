package me.ljj.weaknow.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import me.ljj.weaknow.core.constant.Padding

@Composable
fun PressureGauge(
    pressure: String?,
    modifier: Modifier = Modifier,
    minHeight: Dp = 120.dp,
    maxHeight: Dp = 300.dp,
    padding: Dp = Padding.WIDGET_INNER
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val indicatorColor = MaterialTheme.colorScheme.secondary // 指针颜色

    // 空值处理与默认值设置
    val displayPressure = try {
        pressure?.toFloatOrNull() ?: 0f
    } catch (_: Exception) {
        0f
    }

    Box(
        modifier = modifier
            .padding(padding)  // 添加边距预留
            .heightIn(min = minHeight, max = maxHeight)  // 高度约束
            .widthIn(min = minHeight, max = maxHeight)  // 宽度约束，保持正方形
            .aspectRatio(1f)  // 保持正方形比例
            .fillMaxSize(),  // 自适应填充可用空间
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2 * 0.8f

            // 绘制刻度尺（2/3圆）
            val scaleCount = 60 // 刻度总数（提高精细度）
            val startAngle = 150f // 左下起始角度
            val sweepAngle = 240f // 覆盖角度范围
            val angleStep = sweepAngle / scaleCount

            for (i in 0 until scaleCount) {
                val angle = Math.toRadians((startAngle + i * angleStep).toDouble()).toFloat()
                val startRadius = radius * 0.9f
                val endRadius = radius * 0.8f
                val startX = center.x + startRadius * cos(angle)
                val startY = center.y + startRadius * sin(angle)
                val endX = center.x + endRadius * cos(angle)
                val endY = center.y + endRadius * sin(angle)

                drawLine(
                    color = onSurfaceColor.copy(alpha = 0.5f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 绘制指针（抽象形式）
            val pressureRange = 950f..1050f
            val normalizedPressure = (displayPressure - pressureRange.start) / (pressureRange.endInclusive - pressureRange.start)
            val pointerIndex = (normalizedPressure * (scaleCount - 1)).toInt().coerceIn(0, scaleCount - 1)
            val pointerAngle = Math.toRadians((startAngle + pointerIndex * angleStep).toDouble()).toFloat()
            val pointerStartRadius = radius * 0.9f
            val pointerEndRadius = radius * 0.7f
            val pointerStartX = center.x + pointerStartRadius * cos(pointerAngle)
            val pointerStartY = center.y + pointerStartRadius * sin(pointerAngle)
            val pointerEndX = center.x + pointerEndRadius * cos(pointerAngle)
            val pointerEndY = center.y + pointerEndRadius * sin(pointerAngle)

            drawLine(
                color = indicatorColor,
                start = Offset(pointerStartX, pointerStartY),
                end = Offset(pointerEndX, pointerEndY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // 中间压力展示区域
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (pressure.isNullOrBlank()) "未知" else "%.0f".format(displayPressure),
                style = MaterialTheme.typography.headlineMedium,
                color = onSurfaceColor
            )
            Text(
                text = "百帕",
                style = MaterialTheme.typography.bodySmall,
                color = onSurfaceColor.copy(alpha = 0.6f)
            )
        }
    }
}