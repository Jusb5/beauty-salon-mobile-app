package com.example.sk.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RoseLight,
    onPrimary = Color(0xFF3E0020),
    secondary = GoldAccent,
    tertiary = RosePrimary,
    background = DarkSurface,
    surface = Color(0xFF2A1F23),
)

private val LightColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    secondary = GoldAccent,
    onSecondary = Color(0xFF3E2723),
    tertiary = RoseDark,
    background = CreamBackground,
    surface = Color.White,
)

@Composable
fun SkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
