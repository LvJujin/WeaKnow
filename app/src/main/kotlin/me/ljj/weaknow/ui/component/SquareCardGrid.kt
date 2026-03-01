package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.ljj.weaknow.core.constant.Padding

@Composable
fun SquareCardGrid(
    size: Int,
    content: SquareCardGridScope.() -> Unit
) {
    val items = mutableListOf<@Composable () -> Unit>()

    // 定义 Scope 接口
    object : SquareCardGridScope {
        override fun item(content: @Composable () -> Unit) {
            items.add(content)
        }
    }.apply(content) // 调用 content lambda，收集所有 item

    // UI部分
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
        ) {
            items.chunked(size).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
                ) {
                    repeat(size) { index ->
                        if (index < rowItems.size) {
                            rowItems[index]()
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

interface SquareCardGridScope {
    fun item(content: @Composable () -> Unit)
}