package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SkynetDarkColorScheme = darkColorScheme(
    primary = SkynetCyanBright,
    onPrimary = SkynetNavy,
    primaryContainer = SkynetNavyLight,
    onPrimaryContainer = SkynetCyanContainer,
    secondary = SkynetEmeraldBright,
    onSecondary = SkynetNavy,
    secondaryContainer = SkynetOnEmeraldContainer,
    onSecondaryContainer = SkynetEmeraldContainer,
    tertiary = SkynetAmber,
    onTertiary = Color.White,
    tertiaryContainer = SkynetOnAmberContainer,
    onTertiaryContainer = SkynetAmberContainer,
    background = SkynetBgDark,
    onBackground = SkynetTextPrimaryDark,
    surface = SkynetSurfaceDark,
    onSurface = SkynetTextPrimaryDark,
    surfaceVariant = SkynetSurfaceVariantDark,
    onSurfaceVariant = SkynetTextSecondaryDark,
    outline = SkynetOutlineDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val SkynetLightColorScheme = lightColorScheme(
    primary = SkynetCyan,
    onPrimary = Color.White,
    primaryContainer = SkynetCyanContainer,
    onPrimaryContainer = SkynetOnCyanContainer,
    secondary = SkynetEmerald,
    onSecondary = Color.White,
    secondaryContainer = SkynetEmeraldContainer,
    onSecondaryContainer = SkynetOnEmeraldContainer,
    tertiary = SkynetAmber,
    onTertiary = Color.White,
    tertiaryContainer = SkynetAmberContainer,
    onTertiaryContainer = SkynetOnAmberContainer,
    background = SkynetBgLight,
    onBackground = SkynetTextPrimaryLight,
    surface = SkynetSurfaceLight,
    onSurface = SkynetTextPrimaryLight,
    surfaceVariant = SkynetSurfaceVariantLight,
    onSurfaceVariant = SkynetTextSecondaryLight,
    outline = SkynetOutlineLight,
    error = SkynetRose,
    onError = Color.White,
    errorContainer = SkynetRoseContainer,
    onErrorContainer = SkynetOnRoseContainer
)

val SkynetShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SkynetBroadbandTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SkynetDarkColorScheme else SkynetLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SkynetTypography,
        shapes = SkynetShapes,
        content = content
    )
}
