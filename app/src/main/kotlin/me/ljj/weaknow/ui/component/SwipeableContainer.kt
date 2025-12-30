package me.ljj.weaknow.ui.component

import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable

@Composable
fun SwipeableContainer(
    swipeState: SwipeToDismissBoxState = rememberSwipeToDismissBoxState(),
    backgroundContent: @Composable () -> Unit,
    foregroundContent: @Composable () -> Unit
) {
    SwipeToDismissBox(
        state = swipeState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            backgroundContent()
        },
        content = {
            foregroundContent()
        }
    )
}