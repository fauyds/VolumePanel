package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.example.model.ColorableElement
import com.example.model.ElementColorConfig
import com.example.model.ElementColorMode
import com.example.model.VolumePanelConfig
import kotlin.math.roundToInt

@Immutable
data class ResolvedOverlayColors(
    val sliderAccent: Color,
    val inactiveTrack: Color,
    val cardBackground: Color,
    val footerBackground: Color,
    val onCard: Color,
    val secondaryOnCard: Color,
    val border: Color,
    val thumbHalo: Color,
)

fun applyHsbShift(
    baseColor: Color,
    hueShiftDeg: Float,
    saturationPct: Float,
    brightnessPct: Float,
): Color {
    if (hueShiftDeg == 0f && saturationPct == 100f && brightnessPct == 100f) {
        return baseColor
    }
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(baseColor.toArgb(), hsl)
    hsl[0] = ((hsl[0] + hueShiftDeg) % 360f + 360f) % 360f
    hsl[1] = (hsl[1] * (saturationPct / 100f)).coerceIn(0f, 1f)
    hsl[2] = (hsl[2] * (brightnessPct / 100f)).coerceIn(0f, 1f)
    return Color(ColorUtils.HSLToColor(hsl))
}

/**
 * Converts Hue (0..360), Chroma (0..1 saturation), and Tone (0..1 lightness) to Color.
 */
fun hueChromaToneToColor(
    hue: Float,
    chroma: Float,
    tone: Float,
): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = chroma.coerceIn(0f, 1f)
    val l = tone.coerceIn(0f, 1f)
    return Color(ColorUtils.HSLToColor(floatArrayOf(h, s, l)))
}

fun colorToHueChromaTone(color: Color): Triple<Float, Float, Float> {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    return Triple(hsl[0], hsl[1], hsl[2])
}

fun Color.toHexRgbString(): String {
    val rgb = toArgb() and 0x00FFFFFF
    return "#%06X".format(rgb)
}

fun ElementColorConfig.summaryText(): String = when (mode) {
    ElementColorMode.CUSTOM -> "${mode.summaryLabel} (${Color(customColorArgb).toHexRgbString()})"
    else -> mode.summaryLabel
}

@Composable
fun resolveElementColor(
    element: ColorableElement,
    elementConfig: ElementColorConfig,
    isDarkTheme: Boolean,
    defaultColorOverride: Color? = null,
): Color {
    if (elementConfig.mode == ElementColorMode.CUSTOM) {
        return Color(elementConfig.customColorArgb)
    }

    val base = when (element) {
        ColorableElement.SLIDER_COLOR -> when (elementConfig.mode) {
            ElementColorMode.DEFAULT -> defaultColorOverride ?: if (isDarkTheme) {
                ExpressiveTheme.colors.monetOverlayDarkAccent
            } else {
                MaterialTheme.colorScheme.primary
            }
            ElementColorMode.PRIMARY -> MaterialTheme.colorScheme.primary
            ElementColorMode.SECONDARY -> MaterialTheme.colorScheme.secondary
            ElementColorMode.TERTIARY -> MaterialTheme.colorScheme.tertiary
            ElementColorMode.CUSTOM -> Color(elementConfig.customColorArgb)
        }
        ColorableElement.CARD_BACKGROUND -> when (elementConfig.mode) {
            ElementColorMode.DEFAULT -> defaultColorOverride ?: ExpressiveTheme.colors.monetOverlayCard
            ElementColorMode.PRIMARY -> MaterialTheme.colorScheme.primaryContainer
            ElementColorMode.SECONDARY -> MaterialTheme.colorScheme.secondaryContainer
            ElementColorMode.TERTIARY -> MaterialTheme.colorScheme.tertiaryContainer
            ElementColorMode.CUSTOM -> Color(elementConfig.customColorArgb)
        }
    }

    return applyHsbShift(
        baseColor = base,
        hueShiftDeg = elementConfig.hueShiftDeg,
        saturationPct = elementConfig.saturationPct,
        brightnessPct = elementConfig.brightnessPct,
    )
}

@Composable
fun resolveOverlayColors(
    config: VolumePanelConfig,
    preferDarkSurfaceDefaults: Boolean,
): ResolvedOverlayColors {
    val isAppDark = ExpressiveTheme.colors.isDark
    val themeColors = if (isAppDark) config.darkElementColors else config.lightElementColors

    val defaultCard = if (preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayDarkCard
    } else {
        ExpressiveTheme.colors.monetOverlayCard
    }
    val defaultSlider = if (preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayDarkAccent
    } else {
        MaterialTheme.colorScheme.primary
    }

    val cardBg = resolveElementColor(
        element = ColorableElement.CARD_BACKGROUND,
        elementConfig = themeColors.cardBackgroundColor,
        isDarkTheme = isAppDark,
        defaultColorOverride = defaultCard,
    )
    val sliderAccent = resolveElementColor(
        element = ColorableElement.SLIDER_COLOR,
        elementConfig = themeColors.sliderColor,
        isDarkTheme = isAppDark,
        defaultColorOverride = defaultSlider,
    )

    val isCardCustomOrShifted = themeColors.cardBackgroundColor.mode != ElementColorMode.DEFAULT ||
        themeColors.cardBackgroundColor.hueShiftDeg != 0f ||
        themeColors.cardBackgroundColor.saturationPct != 100f ||
        themeColors.cardBackgroundColor.brightnessPct != 100f

    val isCardLight = cardBg.luminance() > 0.42f

    val footerBg = if (!isCardCustomOrShifted && !preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayFooter
    } else if (isCardLight) {
        applyHsbShift(cardBg, 0f, 100f, 94f)
    } else {
        applyHsbShift(cardBg, 0f, 100f, 84f)
    }

    val onCard = if (!isCardCustomOrShifted && !preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayOnCard
    } else if (isCardLight) {
        Color(0xFF1A1C1E)
    } else {
        Color(0xFFFFFFFF)
    }

    val secondaryOnCard = if (!isCardCustomOrShifted && preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayDarkSecondary
    } else if (isCardLight) {
        Color(0xFF4F545B)
    } else {
        Color(0xFFB8C0C8)
    }

    val inactiveTrack = if (!isCardCustomOrShifted && preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayDarkTrack
    } else if (!preferDarkSurfaceDefaults && !isCardCustomOrShifted) {
        sliderAccent.copy(alpha = 0.28f)
    } else if (isCardLight) {
        Color(0xFF000000).copy(alpha = 0.18f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.24f)
    }

    val border = if (!isCardCustomOrShifted && preferDarkSurfaceDefaults) {
        ExpressiveTheme.colors.monetOverlayDarkBorder
    } else if (isCardLight) {
        Color(0xFF000000).copy(alpha = 0.14f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.16f)
    }

    val thumbHalo = if (isCardLight) {
        sliderAccent.copy(alpha = 0.18f)
    } else {
        Color.White.copy(alpha = 0.14f)
    }

    return ResolvedOverlayColors(
        sliderAccent = sliderAccent,
        inactiveTrack = inactiveTrack,
        cardBackground = cardBg,
        footerBackground = footerBg,
        onCard = onCard,
        secondaryOnCard = secondaryOnCard,
        border = border,
        thumbHalo = thumbHalo,
    )
}

fun formatHueShift(deg: Float): String {
    val rounded = deg.roundToInt()
    return when {
        rounded == 0 -> "0° (Default)"
        rounded > 0 -> "+$rounded°"
        else -> "$rounded°"
    }
}
