package com.safal.subtitlegenerator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HormoziYellow = Color(0xFFFFE600)
val DarkBackground = Color(0xFF0F0F12)
val DarkSurface = Color(0xFF1A1A22)
val DarkCard = Color(0xFF242430)
val NeonCyan = Color(0xFF00F0FF)
val FlameOrange = Color(0xFFFF5722)

private val DarkColorScheme = darkColorScheme(
    primary = HormoziYellow,
    onPrimary = Color.Black,
    secondary = NeonCyan,
    onSecondary = Color.Black,
    tertiary = FlameOrange,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkCard,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun SubtitleGeneratorProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
