package com.pickleball.analyzer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PickleGreen = Color(0xFF2E7D32)
private val PickleGreenLight = Color(0xFF60AD5E)
private val CourtBlue = Color(0xFF1565C0)
private val DarkBg = Color(0xFF121212)
private val DarkSurface = Color(0xFF1E1E1E)

private val DarkColorScheme = darkColorScheme(
    primary = PickleGreenLight,
    secondary = CourtBlue,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = PickleGreen,
    secondary = CourtBlue,
)

@Composable
fun PickleballAnalyzerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content,
    )
}
