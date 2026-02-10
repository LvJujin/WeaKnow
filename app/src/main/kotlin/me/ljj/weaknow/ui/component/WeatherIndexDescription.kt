package me.ljj.weaknow.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun WeatherIndexDescription(
    category: String,
    value: String? = null
) {
    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            category,
            style = MaterialTheme.typography.headlineMedium
        )
        value?.let {
            if (it.isNotEmpty()) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}