package me.ljj.weaknow.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.constant.Width

@Composable
fun SettingCategory(
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        content()
    }
}

@Composable
fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Padding.AREA_INNER),
        thickness = Width.BORDER_LINE,
        color = MaterialTheme.colorScheme.outline
    )
}

@Composable
fun SettingItem(
    title: String,
    subTitle: String? = null,
    status: String? = null,
    icon: ImageVector? = Icons.AutoMirrored.Filled.ArrowForwardIos,
    onClick: () -> Unit = {}
) {
    val subColor = MaterialTheme.colorScheme.onSurface.copy(Alpha.SUB)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(Padding.AREA_INNER),
        horizontalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Padding.WIDGET_BETWEEN),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            subTitle?.let {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor,
                )
            }
        }
        Row {
            status?.let {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor
                )
            }
             icon?.let {
                Icon(
                    icon, null,
                    tint = subColor
                )
            }
        }
    }
}