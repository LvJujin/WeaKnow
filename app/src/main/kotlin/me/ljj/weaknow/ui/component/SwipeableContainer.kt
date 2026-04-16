package me.ljj.weaknow.ui.component

import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SwipeAnchor {
    Closed,
    Opened
}

@Composable
fun SwipeableContainer(
    isOpened: Boolean = false,
    onOpenedChange: ((Boolean) -> Unit)? = null,
    onResetStateReady: ((() -> Unit) -> Unit)? = null,
    backgroundContent: @Composable BoxScope.() -> Unit,
    foregroundContent: @Composable BoxScope.() -> Unit
) {
    var backgroundWidth by remember { mutableFloatStateOf(0f) }
    var backgroundHeight by remember { mutableIntStateOf(0) }
    // 仅传入初始值，不在构造时传入锚点（此时backgroundWidth为0）
    val anchoredDraggableState = remember {
        AnchoredDraggableState(
            initialValue = if (isOpened) SwipeAnchor.Opened else SwipeAnchor.Closed
        )
    }
    // SideEffect 在每次重组后执行，确保 backgroundWidth 测量完成后锚点同步更新
    SideEffect {
        anchoredDraggableState.updateAnchors(
            DraggableAnchors {
                SwipeAnchor.Closed at 0f                // 关闭：前景归位
                SwipeAnchor.Opened at -backgroundWidth  // 打开：前景左移，露出背景按钮
            }
        )
    }
    val currentOnOpenedChange by rememberUpdatedState(onOpenedChange)
    val currentIsOpened by rememberUpdatedState(isOpened)
    val scope = rememberCoroutineScope()

    // 提供给调用方的重置回调
    val resetSwipe: () -> Unit = {
        scope.launch {
            anchoredDraggableState.animateTo(
                targetValue = SwipeAnchor.Closed,
                animationSpec = TweenSpec(durationMillis = 300)
            )
        }
    }
    LaunchedEffect(onResetStateReady) {
        onResetStateReady?.invoke(resetSwipe)
    }
    // 点击前景空白处关闭滑动状态
    val onForegroundClick: () -> Unit = {
        if (anchoredDraggableState.currentValue == SwipeAnchor.Opened) {
            resetSwipe()
        }
    }
    LaunchedEffect(anchoredDraggableState) {
        snapshotFlow { anchoredDraggableState.currentValue }
            .collectLatest { newValue ->
                val newOpenedState = newValue == SwipeAnchor.Opened
                if (currentIsOpened != newOpenedState) {
                    currentOnOpenedChange?.invoke(newOpenedState)
                }
            }
    }
    LaunchedEffect(isOpened) {
        val targetValue = if (isOpened) SwipeAnchor.Opened else SwipeAnchor.Closed
        if (targetValue != anchoredDraggableState.currentValue) {
            anchoredDraggableState.animateTo(
                targetValue = targetValue,
                animationSpec = TweenSpec(durationMillis = 300)
            )
        }
    }
    Box(
        modifier = Modifier
            .clipToBounds()
    ) {
        // 背景内容 - 固定在右侧
        Box(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.CenterEnd)
                .height(with(LocalDensity.current) {
                    backgroundHeight.toDp()
                })
                .onSizeChanged {
                    backgroundWidth = it.width.toFloat()
                }
        ) {
            backgroundContent()
        }
        // 前景内容 - 可滑动的内容层
        Box(
            modifier = Modifier
                .offset { IntOffset(anchoredDraggableState.offset.roundToInt(), 0) }
                .clickable(onClick = onForegroundClick, interactionSource = null, indication = null)
                .anchoredDraggable(
                    state = anchoredDraggableState,
                    orientation = Orientation.Horizontal,
                    enabled = onOpenedChange != null,
                    flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                        state = anchoredDraggableState,
                        positionalThreshold = { distance -> distance * 0.5f },
                        animationSpec = TweenSpec(durationMillis = 300)
                    )
                )
                .onSizeChanged {
                    backgroundHeight = it.height
                }
        ) {
            foregroundContent()
        }
    }
}