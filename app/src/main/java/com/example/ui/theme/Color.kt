package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// M3 Expressive surface & background tokens
val LightAppBackground = Color(0xFFD6D6D6)
val DarkAppBackground = Color(0xFF262626)

val LightCardSurface = Color(0xFFFFFFFF)
val DarkCardSurface = Color(0xFF404040)

val LightTextPrimary = Color(0xFF16181D)
val LightTextSecondary = Color(0xFF535862)
val DarkTextPrimary = Color(0xFFF3F4F6)
val DarkTextSecondary = Color(0xFFB5BAC4)

// Fallback Monet-inspired color schemes when dynamic color is unavailable (< Android 12)
val FallbackLightColorScheme = lightColorScheme(
    primary = Color(0xFF2F5DF5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE3FF),
    onPrimaryContainer = Color(0xFF001849),
    secondary = Color(0xFF535E78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E2FF),
    onSecondaryContainer = Color(0xFF101B32),
    tertiary = Color(0xFF6B538C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEBDDFF),
    onTertiaryContainer = Color(0xFF251441),
    background = LightAppBackground,
    onBackground = LightTextPrimary,
    surface = LightCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE2E4EA),
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F5FC),
    surfaceContainer = Color(0xFFECEFF9),
    surfaceContainerHigh = Color(0xFFE4E8F5),
    surfaceContainerHighest = Color(0xFFDCE1F0),
    outline = Color(0xFF8C919C),
    outlineVariant = Color(0xFFC4C8D4),
)

val FallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CA8FF),
    onPrimary = Color(0xFF002A78),
    primaryContainer = Color(0xFF1340B2),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFBBC6E4),
    onSecondary = Color(0xFF253048),
    secondaryContainer = Color(0xFF3B4660),
    onSecondaryContainer = Color(0xFFD8E2FF),
    tertiary = Color(0xFFD7BAF8),
    onTertiary = Color(0xFF3B2658),
    tertiaryContainer = Color(0xFF523C72),
    onTertiaryContainer = Color(0xFFEBDDFF),
    background = DarkAppBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF33363D),
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF161922),
    surfaceContainerLow = Color(0xFF1D202A),
    surfaceContainer = Color(0xFF232733),
    surfaceContainerHigh = Color(0xFF2B303E),
    surfaceContainerHighest = Color(0xFF353B4B),
    outline = Color(0xFF8D929D),
    outlineVariant = Color(0xFF424756),
)
