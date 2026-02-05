package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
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
    category: String,
    value: String,
    advice: String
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
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                category,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Text(
            advice,
            style = MaterialTheme.typography.bodySmall
        )
    }
}