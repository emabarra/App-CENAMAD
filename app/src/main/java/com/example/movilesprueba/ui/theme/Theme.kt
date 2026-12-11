package com.example.movilesprueba.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CenamadLightColorScheme = lightColorScheme(
    primary = CenamadCyan,
    onPrimary = Color.White,
    primaryContainer = CenamadCyanContainer,
    onPrimaryContainer = CenamadCyanDark,
    secondary = ForestGreen,
    onSecondary = Color.White,
    secondaryContainer = ForestGreenContainer,
    onSecondaryContainer = ForestGreen,
    tertiary = TimberWarm,
    onTertiary = Color.White,
    tertiaryContainer = TimberContainer,
    onTertiaryContainer = TimberWarm,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed
)

@Composable
fun MovilesPruebaTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CenamadLightColorScheme,
        typography = Typography,
        content = content
    )
}
