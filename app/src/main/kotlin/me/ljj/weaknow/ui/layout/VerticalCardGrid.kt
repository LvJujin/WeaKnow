package me.ljj.weaknow.ui.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.ui.component.RoundedCornerCard

data class CardItem(
    val content: @Composable () -> Unit,
    val onClick: (() -> Unit)?
)

@Composable
fun VerticalCardGrid(
    content: VerticalCardGridScope.() -> Unit
) {
    val items = mutableListOf<CardItem>()

    // 定义 Scope 接口
    object : VerticalCardGridScope {
        override fun item(
            content: @Composable (() -> Unit),
            onClick: (() -> Unit)?
        ) {
            items.add(CardItem(content, onClick))
        }
    }.apply(content)

    // 渲染双列布局
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
            ) {
                val leftItem = pair[0]
                RoundedCornerCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    clickable = leftItem.onClick != null,
                    onClick = { leftItem.onClick?.invoke() }
                ) {
                    leftItem.content()
                }
                if (pair.size > 1) {
                    val rightItem = pair[1]
                    RoundedCornerCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        clickable = rightItem.onClick != null,
                        onClick = { rightItem.onClick?.invoke() }
                    ) {
                        rightItem.content()
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

interface VerticalCardGridScope {
    fun item(
        content: @Composable () -> Unit,
        onClick: (() -> Unit)? = null
    )
}