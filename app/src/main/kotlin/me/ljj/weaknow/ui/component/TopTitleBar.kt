package me.ljj.weaknow.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.constraintlayout.compose.ConstraintLayout
import me.ljj.weaknow.core.constant.Padding

enum class TitleContentConstraintType {
    START, CENTER
}

/**
 * 顶部标题栏
 * @param containerColor 标题栏颜色
 * @param leftContent 左侧内容
 * @param titleContent 居中标题内容
 * @param rightContent 右侧内容
 */
@Composable
fun TopTitleBar(
    containerColor: Color = Color.Transparent,
    titleContentConstraintType: TitleContentConstraintType = TitleContentConstraintType.CENTER,
    leftContent: @Composable () -> Unit = {},
    titleContent: @Composable () -> Unit,
    rightContent: @Composable () -> Unit = {}
) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
            .padding(top = with(LocalDensity.current) {
                WindowInsets.statusBars.getTop(this).toDp()
            })
            .padding(Padding.AREA_INNER)
    ) {
        val (left, mid, right) = createRefs()
        Box(
            modifier = Modifier.constrainAs(left) {
                start.linkTo(parent.start)
                centerVerticallyTo(parent)
            }
        ) { leftContent() }
        Box(
            modifier = Modifier.constrainAs(mid) {
                when (titleContentConstraintType) {
                    TitleContentConstraintType.START -> {
                        start.linkTo(left.end)
                        centerVerticallyTo(parent)
                    }
                    TitleContentConstraintType.CENTER -> {
                        centerTo(parent)
                    }
                }
            }
        ) { titleContent() }
        Box(
            modifier = Modifier.constrainAs(right) {
                end.linkTo(parent.end)
                centerVerticallyTo(parent)
            }
        ) { rightContent() }
    }
}