package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ljj.weaknow.core.constant.Padding

@Composable
fun UserLocationScreen(
    context: Context
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Padding.AREA_INNER)
            .border(1.dp, MaterialTheme.colorScheme.secondary),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "用户定位")
    }
}