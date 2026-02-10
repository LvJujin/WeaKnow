package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size

@Composable
fun WeatherIndexLayout(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit,
    advice: String? = null
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, contentDescription = null,
                modifier = Modifier.size(Size.ICON)
            )
            Text(
                title,
                style = MaterialTheme.typography.titleSmall
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        advice?.let {
            if (it.isNotEmpty()) {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}