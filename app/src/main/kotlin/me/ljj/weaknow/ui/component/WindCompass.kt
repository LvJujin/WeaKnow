package me.ljj.weaknow.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Width
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WindCompass(
    wind360: String,
    windScale: String
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxSize()
            .padding(Padding.CARD_INNER)
    ) {
        val textMeasurer = rememberTextMeasurer()
        val arrowColor = MaterialTheme.colorScheme.secondary
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val centerX = canvasWidth / 2
            val centerY = canvasHeight / 2
            val outerRadius = (canvasWidth.coerceAtMost(canvasHeight)) / 2
            val directionTextStyle = TextStyle(fontSize = 16.sp, color = Color(0xFF424242))

            // 预测量文字高度，确保文字外边缘距边框 CARD_INNER
            val directionTextHalfHeight = textMeasurer.measure("北", style = directionTextStyle)
                .size.height.toFloat() / 2
            val textRadius = outerRadius - Padding.CARD_INNER.toPx() - directionTextHalfHeight

            // 绘制罗盘边框
            drawCircle(
                color = Color(0xFFE0E0E0),
                radius = outerRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2.dp.toPx())
            )

            // 绘制方位文字
            val directions = listOf(
                Triple("北", 0f, Color(0xFF424242)),
                Triple("东", 90f, Color(0xFF424242)),
                Triple("南", 180f, Color(0xFF424242)),
                Triple("西", 270f, Color(0xFF424242))
            )

            directions.forEach { (text, angle, color) ->
                val angleRad = Math.toRadians(angle.toDouble() - 90)
                val textX = centerX + cos(angleRad).toFloat() * textRadius
                val textY = centerY + sin(angleRad).toFloat() * textRadius
                val textLayoutResult = textMeasurer.measure(text, style = directionTextStyle)
                val textWidth = textLayoutResult.size.width.toFloat()
                val textHeight = textLayoutResult.size.height.toFloat()
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(textX - textWidth / 2, textY - textHeight / 2),
                    color = color
                )
            }

            // 绘制风向箭头
            val windAngle = wind360.toFloatOrNull() ?: 0f
            val arrowAngleRad = Math.toRadians((windAngle + 90).toDouble())
            // 中心风力等级展示区域半径
            val centerCircleRadius = outerRadius * 0.3f
            // 箭头头部参数
            val arrowHeadLength = 20.dp.toPx()
            val arrowHeadWidth = 12.dp.toPx()
            val headRadius = outerRadius - 5.dp.toPx()
            // 箭头尾部参数
            val tailCircleRadius = 6.dp.toPx()
            val tailRadius = outerRadius - tailCircleRadius - 4.dp.toPx()

            // 头部侧线段：中心圆边缘 → 三角形底边（紧接三角形）
            val headLineEndRadius = headRadius - arrowHeadLength
            val headInnerX = centerX + cos(arrowAngleRad).toFloat() * centerCircleRadius
            val headInnerY = centerY + sin(arrowAngleRad).toFloat() * centerCircleRadius
            val headLineEndX = centerX + cos(arrowAngleRad).toFloat() * headLineEndRadius
            val headLineEndY = centerY + sin(arrowAngleRad).toFloat() * headLineEndRadius
            drawLine(
                color = arrowColor,
                start = Offset(headInnerX, headInnerY),
                end = Offset(headLineEndX, headLineEndY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 尾部侧线段：尾部圆边缘 → 中心圆边缘（紧接尾部圆）
            val tailAngleRad = arrowAngleRad + Math.PI
            val tailLineStartRadius = tailRadius - tailCircleRadius
            val tailLineStartX = centerX + cos(tailAngleRad).toFloat() * tailLineStartRadius
            val tailLineStartY = centerY + sin(tailAngleRad).toFloat() * tailLineStartRadius
            val tailInnerX = centerX + cos(tailAngleRad).toFloat() * centerCircleRadius
            val tailInnerY = centerY + sin(tailAngleRad).toFloat() * centerCircleRadius
            drawLine(
                color = arrowColor,
                start = Offset(tailLineStartX, tailLineStartY),
                end = Offset(tailInnerX, tailInnerY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 绘制箭头头部（锐角三角形）
            val headX = centerX + cos(arrowAngleRad).toFloat() * headRadius
            val headY = centerY + sin(arrowAngleRad).toFloat() * headRadius
            val arrowPath = Path().apply {
                moveTo(headX, headY)
                val perpAngle1 = arrowAngleRad + Math.PI / 2
                val perpAngle2 = arrowAngleRad - Math.PI / 2
                val leftX = headX - cos(arrowAngleRad).toFloat() * arrowHeadLength +
                        cos(perpAngle1).toFloat() * arrowHeadWidth / 2
                val leftY = headY - sin(arrowAngleRad).toFloat() * arrowHeadLength +
                        sin(perpAngle1).toFloat() * arrowHeadWidth / 2

                val rightX = headX - cos(arrowAngleRad).toFloat() * arrowHeadLength +
                        cos(perpAngle2).toFloat() * arrowHeadWidth / 2
                val rightY = headY - sin(arrowAngleRad).toFloat() * arrowHeadLength +
                        sin(perpAngle2).toFloat() * arrowHeadWidth / 2
                lineTo(leftX, leftY)
                lineTo(rightX, rightY)
                close()
            }
            drawPath(
                path = arrowPath,
                color = arrowColor
            )

            // 绘制箭头尾部（圆形）
            val tailX = centerX + cos(tailAngleRad).toFloat() * tailRadius
            val tailY = centerY + sin(tailAngleRad).toFloat() * tailRadius
            drawCircle(
                color = arrowColor,
                radius = tailCircleRadius,
                center = Offset(tailX, tailY)
            )

            // 绘制中心风力等级显示区域
            drawCircle(
                color = Color.White,
                radius = centerCircleRadius,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color(0xFFE0E0E0),
                radius = centerCircleRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = Width.BORDER_LINE.toPx())
            )

            // 绘制风力等级文字
            val windScaleStyle = TextStyle(
                fontSize = 28.sp,
                color = Color(0xFF2196F3)
            )
            val windScaleLayout = textMeasurer.measure(windScale, style = windScaleStyle)
            val windScaleWidth = windScaleLayout.size.width.toFloat()
            val windScaleHeight = windScaleLayout.size.height.toFloat()
            drawText(
                textLayoutResult = windScaleLayout,
                topLeft = Offset(centerX - windScaleWidth / 2, centerY - windScaleHeight / 2),
                color = Color(0xFF2196F3)
            )
        }
    }
}
