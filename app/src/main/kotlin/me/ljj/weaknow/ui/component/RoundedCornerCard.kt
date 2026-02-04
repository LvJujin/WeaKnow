package me.ljj.weaknow.ui.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size

@Composable
fun RoundedCornerCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary.copy(Alpha.CARD),
    clickable: Boolean = false,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
            .background(color)
            .then(
                if (clickable) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(Padding.CARD_INNER),
        contentAlignment = Alignment.Center
    ) { content() }
}