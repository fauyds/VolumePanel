package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ElementColorConfig
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.colorToHueChromaTone
import com.example.ui.theme.formatHueShift
import com.example.ui.theme.hueChromaToneToColor
import com.example.ui.theme.toHexRgbString
import kotlin.math.roundToInt

private val MaterialColorPresets: List<Color> = listOf(
    Color(0xFFF44336),
    Color(0xFFE91E63),
    Color(0xFF9C27B0),
    Color(0xFF673AB7),
    Color(0xFF3F51B5),
    Color(0xFF2196F3),
    Color(0xFF03A9F4),
    Color(0xFF00BCD4),
    Color(0xFF009688),
    Color(0xFF4CAF50),
    Color(0xFF8BC34A),
    Color(0xFFCDDC39),
    Color(0xFFFFEB3B),
    Color(0xFFFFC107),
    Color(0xFFFF9800),
    Color(0xFFFF5722),
    Color(0xFF795548),
    Color(0xFF9E9E9E),
    Color(0xFF607D8B),
)

@Composable
fun MonetHsbSlidersSection(
    elementConfig: ElementColorConfig,
    onUpdateConfig: (ElementColorConfig) -> Unit,
    testTagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        M3ThickSliderRow(
            title = "Hue Shift",
            valueLabel = formatHueShift(elementConfig.hueShiftDeg),
            value = elementConfig.hueShiftDeg,
            valueRange = -180f..180f,
            onValueChange = { onUpdateConfig(elementConfig.copy(hueShiftDeg = it)) },
            testTag = "${testTagPrefix}_hue_shift",
        )
        M3ThickSliderRow(
            title = "Saturation",
            valueLabel = "${elementConfig.saturationPct.roundToInt()}%",
            value = elementConfig.saturationPct,
            valueRange = 0f..200f,
            onValueChange = { onUpdateConfig(elementConfig.copy(saturationPct = it)) },
            testTag = "${testTagPrefix}_saturation",
        )
        M3ThickSliderRow(
            title = "Brightness",
            valueLabel = "${elementConfig.brightnessPct.roundToInt()}%",
            value = elementConfig.brightnessPct,
            valueRange = 0f..200f,
            onValueChange = { onUpdateConfig(elementConfig.copy(brightnessPct = it)) },
            testTag = "${testTagPrefix}_brightness",
        )
    }
}

@Composable
fun CustomColorPickerTabs(
    elementConfig: ElementColorConfig,
    onUpdateConfig: (ElementColorConfig) -> Unit,
    testTagPrefix: String,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Presets, 1 = Custom
    val currentColor = Color(elementConfig.customColorArgb)

    Column(modifier = Modifier.fillMaxWidth()) {
        // 2-Tab Header (Presets | Custom)
        Row(modifier = Modifier.fillMaxWidth()) {
            PickerTabButton(
                title = "Presets",
                icon = Icons.Rounded.Palette,
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_tab_presets"),
            )
            PickerTabButton(
                title = "Custom",
                icon = Icons.Rounded.Tune,
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_tab_custom"),
            )
        }
        HorizontalDivider(color = ExpressiveTheme.colors.nestedElementSurface)

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            PresetsColorGrid(
                selectedArgb = elementConfig.customColorArgb,
                onSelectColor = { color ->
                    onUpdateConfig(elementConfig.copy(customColorArgb = color.toArgb()))
                },
                testTagPrefix = testTagPrefix,
            )
        } else {
            CustomGradientColorEditor(
                selectedColor = currentColor,
                onColorChange = { color ->
                    onUpdateConfig(elementConfig.copy(customColorArgb = color.toArgb()))
                },
                testTagPrefix = testTagPrefix,
            )
        }
    }
}

@Composable
private fun PickerTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) {
        ExpressiveTheme.colors.buttonPrimary
    } else {
        ExpressiveTheme.colors.textSecondary
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(
                    if (selected) ExpressiveTheme.colors.buttonPrimary else Color.Transparent,
                ),
        )
    }
}

@Composable
private fun PresetsColorGrid(
    selectedArgb: Int,
    onSelectColor: (Color) -> Unit,
    testTagPrefix: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MaterialColorPresets.chunked(6).forEachIndexed { rowIndex, rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowColors.forEachIndexed { colIndex, color ->
                    val isSelected = color.toArgb() == selectedArgb
                    val checkTint = if (color.luminance() > 0.55f) Color(0xFF1A1C1E) else Color.White
                    Box(
                        modifier = Modifier
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = ExpressiveTheme.colors.textPrimary,
                                            shape = CircleShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onSelectColor(color) }
                                .testTag("${testTagPrefix}_preset_${rowIndex}_$colIndex"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected preset",
                                    tint = checkTint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                repeat(6 - rowColors.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CustomGradientColorEditor(
    selectedColor: Color,
    onColorChange: (Color) -> Unit,
    testTagPrefix: String,
) {
    var hue by remember { mutableFloatStateOf(0f) }
    var chroma by remember { mutableFloatStateOf(0f) }
    var tone by remember { mutableFloatStateOf(0.92f) }

    LaunchedEffect(selectedColor.toArgb()) {
        val currentConverted = hueChromaToneToColor(hue, chroma, tone).toArgb()
        if (currentConverted != selectedColor.toArgb()) {
            val (h, c, t) = colorToHueChromaTone(selectedColor)
            hue = h
            chroma = c
            tone = t
        }
    }

    val pureHueColor = remember(hue) { hueChromaToneToColor(hue, 1f, 0.5f) }
    val chromaPreviewColor = remember(hue, chroma) { hueChromaToneToColor(hue, chroma, 0.5f) }
    val finalColor = remember(hue, chroma, tone) { hueChromaToneToColor(hue, chroma, tone) }

    val hueGradient = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000),
        )
    }
    val chromaGradient = remember(hue) {
        listOf(
            hueChromaToneToColor(hue, 0f, 0.85f),
            hueChromaToneToColor(hue, 1f, 0.5f),
        )
    }
    val toneGradient = remember(hue, chroma) {
        listOf(
            Color.Black,
            hueChromaToneToColor(hue, chroma, 0.5f),
            Color.White,
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Large live color banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(selectedColor)
                .border(
                    width = 1.dp,
                    color = ExpressiveTheme.colors.textSecondary.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Custom color",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ExpressiveTheme.colors.textPrimary,
            )
            Text(
                text = selectedColor.toHexRgbString(),
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ExpressiveTheme.colors.textPrimary,
                modifier = Modifier.testTag("${testTagPrefix}_hex_text"),
            )
        }

        GradientChannelSlider(
            label = "Hue",
            value = hue,
            valueRange = 0f..360f,
            gradientColors = hueGradient,
            previewColor = pureHueColor,
            onValueChange = { newHue ->
                hue = newHue
                onColorChange(hueChromaToneToColor(hue, chroma, tone))
            },
            testTag = "${testTagPrefix}_custom_hue",
        )

        GradientChannelSlider(
            label = "Chroma",
            value = chroma,
            valueRange = 0f..1f,
            gradientColors = chromaGradient,
            previewColor = chromaPreviewColor,
            onValueChange = { newChroma ->
                chroma = newChroma
                onColorChange(hueChromaToneToColor(hue, chroma, tone))
            },
            testTag = "${testTagPrefix}_custom_chroma",
        )

        GradientChannelSlider(
            label = "Tone",
            value = tone,
            valueRange = 0f..1f,
            gradientColors = toneGradient,
            previewColor = finalColor,
            onValueChange = { newTone ->
                tone = newTone
                onColorChange(hueChromaToneToColor(hue, chroma, tone))
            },
            testTag = "${testTagPrefix}_custom_tone",
        )
    }
}

@Composable
private fun M3ThickSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val activeColor = ExpressiveTheme.colors.buttonPrimary
    val inactiveColor = ExpressiveTheme.colors.nestedElementSurface

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = ExpressiveTheme.colors.textPrimary,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ExpressiveTheme.colors.buttonPrimary,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset ->
                        val pad = 4.dp.toPx()
                        val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                        val frac = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * span)
                    }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val pad = 4.dp.toPx()
                        val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                        val frac = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * span)
                    }
                }
                .testTag(testTag),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 4.dp.toPx()
                val startX = pad
                val endX = (size.width - pad).coerceAtLeast(startX + 1f)
                val cy = size.height / 2f
                val trackH = 26.dp.toPx()
                val top = cy - trackH / 2f
                val handleW = 3.5.dp.toPx()
                val handleH = 36.dp.toPx()
                val gap = 4.dp.toPx()
                val outerR = 8.dp.toPx()
                val innerR = 3.dp.toPx()
                val thumbX = startX + (endX - startX) * fraction

                val activeRight = (thumbX - handleW / 2f - gap).coerceAtMost(endX)
                if (activeRight > startX + 2f) {
                    val path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(startX, top, activeRight, top + trackH),
                                topLeft = CornerRadius(outerR),
                                bottomLeft = CornerRadius(outerR),
                                topRight = CornerRadius(innerR),
                                bottomRight = CornerRadius(innerR),
                            ),
                        )
                    }
                    drawPath(path = path, color = activeColor)
                }

                val inactiveLeft = (thumbX + handleW / 2f + gap).coerceAtLeast(startX)
                if (endX > inactiveLeft + 2f) {
                    val path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(inactiveLeft, top, endX, top + trackH),
                                topLeft = CornerRadius(innerR),
                                bottomLeft = CornerRadius(innerR),
                                topRight = CornerRadius(outerR),
                                bottomRight = CornerRadius(outerR),
                            ),
                        )
                    }
                    drawPath(path = path, color = inactiveColor)
                }

                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(thumbX - handleW / 2f, cy - handleH / 2f),
                    size = Size(handleW, handleH),
                    cornerRadius = CornerRadius(handleW / 2f),
                )
            }
        }
    }
}

@Composable
private fun GradientChannelSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    gradientColors: List<Color>,
    previewColor: Color,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val handleColor = ExpressiveTheme.colors.buttonPrimary

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = ExpressiveTheme.colors.textPrimary,
            )
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(previewColor)
                    .border(
                        width = 1.dp,
                        color = ExpressiveTheme.colors.textSecondary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(8.dp),
                    ),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset ->
                        val pad = 4.dp.toPx()
                        val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                        val frac = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * span)
                    }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val pad = 4.dp.toPx()
                        val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                        val frac = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * span)
                    }
                }
                .testTag(testTag),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 4.dp.toPx()
                val startX = pad
                val endX = (size.width - pad).coerceAtLeast(startX + 1f)
                val cy = size.height / 2f
                val trackH = 22.dp.toPx()
                val top = cy - trackH / 2f
                val handleW = 3.dp.toPx()
                val handleH = 32.dp.toPx()
                val gap = 4.dp.toPx()
                val thumbX = startX + (endX - startX) * fraction
                val brush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = startX,
                    endX = endX,
                )

                val leftEnd = (thumbX - handleW / 2f - gap).coerceAtMost(endX)
                if (leftEnd > startX + 2f) {
                    val leftPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(startX, top, leftEnd, top + trackH),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            ),
                        )
                    }
                    clipPath(leftPath) {
                        drawRect(brush = brush, topLeft = Offset(startX, top), size = Size(endX - startX, trackH))
                    }
                }

                val rightStart = (thumbX + handleW / 2f + gap).coerceAtLeast(startX)
                if (endX > rightStart + 2f) {
                    val rightPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(rightStart, top, endX, top + trackH),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            ),
                        )
                    }
                    clipPath(rightPath) {
                        drawRect(brush = brush, topLeft = Offset(startX, top), size = Size(endX - startX, trackH))
                    }
                }

                drawRoundRect(
                    color = handleColor,
                    topLeft = Offset(thumbX - handleW / 2f, cy - handleH / 2f),
                    size = Size(handleW, handleH),
                    cornerRadius = CornerRadius(handleW / 2f),
                )
            }
        }
    }
}
