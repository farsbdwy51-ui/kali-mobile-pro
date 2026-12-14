package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KaliDarkColorScheme = darkColorScheme(
    primary = KaliBlue,
    onPrimary = KaliTextPrimary,
    primaryContainer = KaliBlueDark,
    onPrimaryContainer = KaliTextPrimary,
    secondary = KaliCyan,
    onSecondary = KaliObsidian,
    secondaryContainer = KaliSurfaceElevated,
    onSecondaryContainer = KaliTextPrimary,
    tertiary = KaliEmerald,
    onTertiary = KaliObsidian,
    background = KaliObsidian,
    onBackground = KaliTextPrimary,
    surface = KaliSurface,
    onSurface = KaliTextPrimary,
    surfaceVariant = KaliSurfaceElevated,
    onSurfaceVariant = KaliTextSecondary,
    outline = KaliBorder,
    error = KaliCrimson,
    onError = KaliTextPrimary
)

private val KaliShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun KaliMobileProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KaliDarkColorScheme,
        typography = KaliTypography,
        shapes = KaliShapes,
        content = content
    )
}
