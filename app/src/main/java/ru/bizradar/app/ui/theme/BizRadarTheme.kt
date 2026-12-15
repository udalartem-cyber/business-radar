package ru.bizradar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E56C5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EEFF),
    onPrimaryContainer = Color(0xFF102A58),
    secondary = Color(0xFF53657D),
    background = Color(0xFFF4F6F9),
    surface = Color.White,
    onSurface = Color(0xFF141A24),
    surfaceVariant = Color(0xFFE9EDF3),
    outline = Color(0xFFDCE2EA),
    error = Color(0xFFC92A3E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5C93FF),
    onPrimary = Color(0xFF071A39),
    primaryContainer = Color(0xFF19345F),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFFB4C4DD),
    background = Color(0xFF0E1218),
    surface = Color(0xFF171D27),
    onSurface = Color(0xFFE8EEF7),
    surfaceVariant = Color(0xFF1F2735),
    outline = Color(0xFF394455),
    error = Color(0xFFF26474),
)

@Composable
fun BizRadarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
