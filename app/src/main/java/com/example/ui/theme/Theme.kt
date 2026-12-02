package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.TextUnit

@Immutable
data class ExpressiveColors(
    val appBackground: Color,
    val cardSurface: Color,
    val nestedElementSurface: Color,
    val buttonPrimary: Color,
    val buttonTertiarySubtle: Color,
    val selectorSelected: Color,
    val selectorUnselected: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val monetOverlayCard: Color,
    val monetOverlayFooter: Color,
    val monetOverlayOnCard: Color,
    val monetOverlayDarkCard: Color,
    val monetOverlayDarkAccent: Color,
    val monetOverlayDarkSecondary: Color,
    val monetOverlayDarkTrack: Color,
    val monetOverlayDarkBorder: Color,
    val isDark: Boolean,
)

val LocalExpressiveColors = staticCompositionLocalOf {
    ExpressiveColors(
        appBackground = LightAppBackground,
        cardSurface = LightCardSurface,
        nestedElementSurface = LightAppBackground,
        buttonPrimary = FallbackLightColorScheme.primary,
        buttonTertiarySubtle = FallbackLightColorScheme.tertiaryContainer.copy(alpha = 0.85f),
        selectorSelected = FallbackLightColorScheme.primary,
        selectorUnselected = LightCardSurface,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        monetOverlayCard = FallbackLightColorScheme.surfaceContainerLow,
        monetOverlayFooter = FallbackLightColorScheme.surfaceContainerHigh,
        monetOverlayOnCard = FallbackLightColorScheme.onSurface,
        monetOverlayDarkCard = FallbackDarkColorScheme.surfaceContainerHigh,
        monetOverlayDarkAccent = FallbackDarkColorScheme.primary,
        monetOverlayDarkSecondary = FallbackDarkColorScheme.onSurfaceVariant,
        monetOverlayDarkTrack = FallbackDarkColorScheme.surfaceContainerHighest,
        monetOverlayDarkBorder = FallbackDarkColorScheme.outlineVariant,
        isDark = false,
    )
}

object ExpressiveTheme {
    val colors: ExpressiveColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExpressiveColors.current
}

@Composable
fun VolCraftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val monetDarkScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        FallbackDarkColorScheme
    }
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) monetDarkScheme else dynamicLightColorScheme(context)
        }
        darkTheme -> monetDarkScheme
        else -> FallbackLightColorScheme
    }

    val appBg = if (darkTheme) DarkAppBackground else LightAppBackground
    val cardBg = if (darkTheme) DarkCardSurface else LightCardSurface
    val textPrimary = if (darkTheme) DarkTextPrimary else LightTextPrimary
    val textSecondary = if (darkTheme) DarkTextSecondary else LightTextSecondary

    val colorScheme = baseScheme.copy(
        background = appBg,
        onBackground = textPrimary,
        surface = cardBg,
        onSurface = textPrimary,
        surfaceContainerLowest = cardBg,
        surfaceContainerLow = cardBg,
        surfaceContainer = cardBg,
        surfaceContainerHigh = cardBg,
        surfaceContainerHighest = appBg,
    )

    val expressiveColors = ExpressiveColors(
        appBackground = appBg,
        cardSurface = cardBg,
        nestedElementSurface = appBg,
        buttonPrimary = colorScheme.primary,
        buttonTertiarySubtle = colorScheme.tertiaryContainer.copy(alpha = 0.85f),
        selectorSelected = colorScheme.primary,
        selectorUnselected = cardBg,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        monetOverlayCard = if (darkTheme) baseScheme.surfaceContainerHigh else baseScheme.surfaceContainerLow,
        monetOverlayFooter = if (darkTheme) baseScheme.surfaceContainer else baseScheme.surfaceContainerHigh,
        monetOverlayOnCard = baseScheme.onSurface,
        monetOverlayDarkCard = monetDarkScheme.surfaceContainerHigh,
        monetOverlayDarkAccent = monetDarkScheme.primary,
        monetOverlayDarkSecondary = monetDarkScheme.onSurfaceVariant,
        monetOverlayDarkTrack = monetDarkScheme.surfaceContainerHighest,
        monetOverlayDarkBorder = monetDarkScheme.outlineVariant,
        isDark = darkTheme,
    )

    CompositionLocalProvider(LocalExpressiveColors provides expressiveColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VolCraftTypography,
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides LocalTextStyle.current.copy(
                    lineHeight = TextUnit.Unspecified,
                    platformStyle = CompactPlatformTextStyle,
                    lineHeightStyle = CompactLineHeightStyle,
                ),
                content = content,
            )
        }
    }
}
