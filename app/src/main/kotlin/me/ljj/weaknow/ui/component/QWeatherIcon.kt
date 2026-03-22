package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import me.ljj.weaknow.core.constant.Size

@Composable
fun QWeatherIcon(
    iconNode: String,
    isFill: Boolean = false,
    color: Color? = null
) {
    val context = LocalContext.current
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data("file:///android_asset/ic_qweather/${if (isFill) "$iconNode-fill" else iconNode}.svg")
            .decoderFactory(SvgDecoder.Factory())
            .build()
    )
    Icon(
        painter = painter,
        contentDescription = "天气图标",
        modifier = Modifier.size(Size.ICON),
        tint = color ?: Color.Unspecified
    )
}