package me.ljj.weaknow.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7ED9FF),        // 天蓝
    onPrimary = Color(0xFF00364F),      // 深蓝黑，适合在浅天蓝上显示
    secondary = Color(0xFFFF7EB9),      // 亮粉
    onSecondary = Color(0xFF5F003F),    // 深紫红，适合在亮粉上显示
    tertiary = Color(0xFFB9F6CA),       // 薄荷绿
    onTertiary = Color(0xFF00381E),     // 深绿黑，适合在薄荷绿上显示
    background = Color(0xFFFFFFFF),     // 纯白
    onBackground = Color(0xFF1C1B1F),   // 深灰黑
    surface = Color(0xFFEDF0F3),        // 浅灰蓝
    onSurface = Color(0xFF1C1B1F),      // 深灰黑
    outline = Color(0xFF919191),        // 浅灰黑
    error = Color(0xFFB3261E)           // 深红
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7ED9FF),        // 天蓝
    onPrimary = Color(0xFF00364F),      // 深蓝黑，适合在天蓝上显示
    secondary = Color(0xFFFF7EB9),      // 亮粉
    onSecondary = Color(0xFF5F003F),    // 深紫红，适合在亮粉上显示
    tertiary = Color(0xFFB9F6CA),       // 薄荷绿
    onTertiary = Color(0xFF00381E),     // 深绿黑，适合在薄荷绿上显示
    background = Color(0xFF121212),     // 深灰
    onBackground = Color(0xFFE3E2E6),   // 浅灰白
    surface = Color(0xFF535E6B),        // 墨色
    onSurface = Color(0xFFE3E2E6),      // 浅灰白
    outline = Color(0xFFE3E2E6),        // 浅灰白
    error = Color(0xFFB3261E)           // 深红
)

@Composable
fun WeaKnowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}