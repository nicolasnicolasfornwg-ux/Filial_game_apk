package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val TurboDarkColorScheme = darkColorScheme(
    primary = TurboCrimson,
    onPrimary = Color.White,
    primaryContainer = TurboCrimsonDim,
    onPrimaryContainer = Color(0xFFFFDADC),
    secondary = TurboAmber,
    onSecondary = Color(0xFF1F1400),
    secondaryContainer = Color(0xFF332305),
    onSecondaryContainer = Color(0xFFFFE0A3),
    tertiary = NightCyan,
    onTertiary = Color(0xFF001F24),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    outlineVariant = Color(0xFF1F2736),
    error = Color(0xFFFF5252),
    onError = Color.White
)

val TurboShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FiltroCacaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TurboDarkColorScheme,
        typography = FiltroCacaTypography,
        shapes = TurboShapes,
        content = content
    )
}
