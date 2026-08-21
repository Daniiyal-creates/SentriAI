package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PolishPrimary,
    onPrimary = Color.White,
    primaryContainer = PolishPrimaryContainer,
    onPrimaryContainer = PolishPrimaryDark,
    secondary = PolishSecondary,
    onSecondary = Color.White,
    secondaryContainer = PolishSecondaryContainer,
    onSecondaryContainer = PolishPrimaryDark,
    tertiary = CyberIndigo,
    onTertiary = Color.White,
    background = PolishBackground,
    onBackground = TextPrimary,
    surface = PolishSurface,
    onSurface = TextPrimary,
    surfaceVariant = PolishSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = PolishBorder,
    outlineVariant = PolishBorderSubtle,
    error = ThreatCritical,
    onError = Color.White,
    errorContainer = ThreatCriticalBg,
    onErrorContainer = ThreatCritical
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

