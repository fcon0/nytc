package com.nytc.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFB42318),
    secondary = Color(0xFF006D77),
    tertiary = Color(0xFFF2C14E),
    background = Color(0xFFFAFAF8),
    surface = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A9),
    secondary = Color(0xFF83D3DB),
    tertiary = Color(0xFFFFDF8A),
    background = Color(0xFF141413),
    surface = Color(0xFF1E1E1C),
)

@Composable
fun NytcTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
