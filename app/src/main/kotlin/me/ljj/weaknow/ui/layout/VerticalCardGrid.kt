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

@Composable
fun VerticalCardGrid(
    content: VerticalCardGridScope.() -> Unit
) {
    val items = mutableListOf<@Composable () -> Unit>()

    // 定义 Scope 接口
    object : VerticalCardGridScope {
        override fun item(content: @Composable () -> Unit) {
            items.add(content)
        }
    }.apply(content) // 调用 content lambda，收集所有 item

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
                RoundedCornerCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    pair[0]()
                }
                if (pair.size > 1) {
                    RoundedCornerCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        pair[1]()
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

interface VerticalCardGridScope {
    fun item(content: @Composable () -> Unit)
}