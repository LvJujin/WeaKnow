package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.extension.toSp

@Composable
fun QWeatherIcon(
    iconNode: String? = "qweather",
    isFill: Boolean = false,
    color: Color? = MaterialTheme.colorScheme.onSurface,
    size: Dp = Size.ICON,
    pop: String? = null
) {
    val context = LocalContext.current
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data("file:///android_asset/ic_qweather/${if (isFill) "$iconNode-fill" else iconNode}.svg")
            .decoderFactory(SvgDecoder.Factory())
            .build()
    )
    val textPercentage = 0.5f
    Column(
        modifier = Modifier.size(size * (1 + textPercentage)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(size),
            tint = color ?: MaterialTheme.colorScheme.onPrimary
        )
        // 降雨类天气，降水概率
        if (iconNode?.toIntOrNull() in 300..399 && !pop.isNullOrEmpty() && pop.toIntOrNull() in 0..100) {
            val textHeight = size * textPercentage
            Text(
                text = "$pop%",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(textHeight),
                textAlign = TextAlign.Center,
                maxLines = 1,
                fontSize = textHeight.toSp() * 0.9,
                lineHeight = textHeight.toSp(),
                color = color ?: Color.Unspecified
            )
        }
    }
}