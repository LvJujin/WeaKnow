package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun WeatherIndexGridItem(
    name: String,
    icon: ImageVector,
    advice: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
        Icon(
            icon, contentDescription = null,
            modifier = Modifier.size(Size.ICON)
        )
        Text(
            text = advice,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1
        )
    }
}