package me.ljj.weaknow.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Width

/**
 * 网格单元
 * @param text 显示的文字
 * @param index 索引，用于绘制边框，默认为第0个
 * @param columnSize 列数，默认为1列
 * @param onClick 点击事件
 */
@Composable
fun GridItem(
    text: String,
    index: Int = 0,
    columnSize: Int = 1,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = Alpha.BORDER)
    val showTopBorder = index < columnSize // 第一行
    val showLeftBorder = index % columnSize == 0 // 第一列
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                onClick()
            }
            .drawBehind {
                drawLine(
                    color = borderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = Width.BORDER_LINE.toPx()
                )
                drawLine(
                    color = borderColor,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = Width.BORDER_LINE.toPx()
                )
                if (showTopBorder) {
                    drawLine(
                        color = borderColor,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = Width.BORDER_LINE.toPx()
                    )
                }
                if (showLeftBorder) {
                    drawLine(
                        color = borderColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = Width.BORDER_LINE.toPx()
                    )
                }
            }
            .padding(horizontal = Padding.CARD_INNER, vertical = Padding.LOCATION_CARD_INNER),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onBackground.copy(alpha = Alpha.WIDGET)
            },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}