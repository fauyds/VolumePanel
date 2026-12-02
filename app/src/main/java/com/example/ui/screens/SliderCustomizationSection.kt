package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Android12SliderConfig
import com.example.model.FullCardSliderConfig
import com.example.model.M3SliderConfig
import com.example.model.SliderStyle
import com.example.model.StraightSliderConfig
import com.example.model.VolumePanelConfig
import com.example.model.WavySliderConfig
import com.example.ui.components.ExpressiveGroupedCardItem
import com.example.ui.components.ExpressiveGroupedSection
import com.example.ui.components.ExpressiveNestedActionPill
import com.example.ui.components.ExpressiveSliderControl
import com.example.ui.components.ExpressiveSwitchRow
import com.example.ui.components.SliderStyleInteractivePreview
import com.example.ui.components.horizontalSegmentShape
import com.example.ui.theme.ExpressiveTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SliderCustomizationSection(
    config: VolumePanelConfig,
    onSetSliderStyle: (SliderStyle) -> Unit,
    onUpdateM3Slider: (M3SliderConfig) -> Unit,
    onUpdateStraightSlider: (StraightSliderConfig) -> Unit,
    onUpdateWavySlider: (WavySliderConfig) -> Unit,
    onUpdateAndroid12Slider: (Android12SliderConfig) -> Unit,
    onUpdateFullCardSlider: (FullCardSliderConfig) -> Unit,
    onResetSliderDefaults: (SliderStyle) -> Unit,
) {
    var interactivePreviewFraction by remember { mutableFloatStateOf(0.68f) }

    val cardCount = when (config.sliderStyle) {
        SliderStyle.PANEL_DEFAULT -> 2
        SliderStyle.M3 -> 10
        SliderStyle.STRAIGHT -> 6
        SliderStyle.WAVY -> 9
        SliderStyle.ANDROID_12 -> 4
        SliderStyle.FULL_CARD -> 5
    }

    ExpressiveGroupedSection(title = "Slider Style & Track") {
        // Card 0: Slider Style Selector + Interactive Preview
        ExpressiveGroupedCardItem(index = 0, count = cardCount) {
            Text(
                text = "Slider Style",
                style = MaterialTheme.typography.titleSmall,
                color = ExpressiveTheme.colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            val firstRow = listOf(SliderStyle.PANEL_DEFAULT, SliderStyle.M3, SliderStyle.STRAIGHT)
            val secondRow = listOf(SliderStyle.WAVY, SliderStyle.ANDROID_12, SliderStyle.FULL_CARD)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SliderChipRow(
                    options = firstRow,
                    selectedStyle = config.sliderStyle,
                    onSelect = onSetSliderStyle,
                )
                SliderChipRow(
                    options = secondRow,
                    selectedStyle = config.sliderStyle,
                    onSelect = onSetSliderStyle,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ExpressiveTheme.colors.nestedElementSurface)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Interactive Preview",
                        style = MaterialTheme.typography.labelLarge,
                        color = ExpressiveTheme.colors.buttonPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Volume • ${config.sliderStyle.previewLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpressiveTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                SliderStyleInteractivePreview(
                    config = config,
                    previewFraction = interactivePreviewFraction,
                    onPreviewFractionChange = { interactivePreviewFraction = it },
                )
            }
        }

        when (config.sliderStyle) {
            SliderStyle.PANEL_DEFAULT -> {
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    Text(
                        text = "${config.selectedStyle.title} Native Slider Active",
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select M3, Straight, Wavy, Android 12, or Full Card above to customize track geometry, fill edge roundness, or full-card surface fill.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpressiveTheme.colors.textSecondary,
                    )
                }
            }

            SliderStyle.M3 -> {
                val m3 = config.m3Slider
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Active Track Thickness",
                        subtitle = "Filled slider bar height",
                        valueText = formatDp(m3.activeTrackThicknessDp),
                        value = m3.activeTrackThicknessDp,
                        valueRange = 4f..32f,
                        onValueChange = { onUpdateM3Slider(m3.copy(activeTrackThicknessDp = it)) },
                        testTag = "m3_active_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 2, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inactive Track Thickness",
                        subtitle = "Unfilled slider bar height",
                        valueText = formatDp(m3.inactiveTrackThicknessDp),
                        value = m3.inactiveTrackThicknessDp,
                        valueRange = 4f..32f,
                        onValueChange = { onUpdateM3Slider(m3.copy(inactiveTrackThicknessDp = it)) },
                        testTag = "m3_inactive_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 3, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Outer Corner Radius",
                        subtitle = "Start & end caps of slider bar",
                        valueText = "${m3.outerCornerRadiusDp.roundToInt()} dp",
                        value = m3.outerCornerRadiusDp,
                        valueRange = 0f..24f,
                        onValueChange = { onUpdateM3Slider(m3.copy(outerCornerRadiusDp = it)) },
                        testTag = "m3_outer_corner",
                    )
                }
                ExpressiveGroupedCardItem(index = 4, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inner Corner Radius",
                        subtitle = "Track edges adjacent to drag handle",
                        valueText = "${m3.innerCornerRadiusDp.roundToInt()} dp",
                        value = m3.innerCornerRadiusDp,
                        valueRange = 0f..16f,
                        onValueChange = { onUpdateM3Slider(m3.copy(innerCornerRadiusDp = it)) },
                        testTag = "m3_inner_corner",
                    )
                }
                ExpressiveGroupedCardItem(index = 5, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Drag Handle Width",
                        subtitle = "Thickness of the center pill handle",
                        valueText = formatDp(m3.dragHandleWidthDp),
                        value = m3.dragHandleWidthDp,
                        valueRange = 2f..10f,
                        onValueChange = { onUpdateM3Slider(m3.copy(dragHandleWidthDp = it)) },
                        testTag = "m3_handle_width",
                    )
                }
                ExpressiveGroupedCardItem(index = 6, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Drag Handle Height",
                        subtitle = "Length of the center pill handle",
                        valueText = formatDp(m3.dragHandleHeightDp),
                        value = m3.dragHandleHeightDp,
                        valueRange = 16f..48f,
                        onValueChange = { onUpdateM3Slider(m3.copy(dragHandleHeightDp = it)) },
                        testTag = "m3_handle_height",
                    )
                }
                ExpressiveGroupedCardItem(index = 7, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Handle-Track Gap",
                        subtitle = "Spacing separating handle and tracks",
                        valueText = formatDp(m3.handleTrackGapDp),
                        value = m3.handleTrackGapDp,
                        valueRange = 0f..12f,
                        onValueChange = { onUpdateM3Slider(m3.copy(handleTrackGapDp = it)) },
                        testTag = "m3_handle_gap",
                    )
                }
                ExpressiveGroupedCardItem(index = 8, count = cardCount) {
                    ExpressiveSwitchRow(
                        title = "Show End Stop Indicator",
                        subtitle = "Display a subtle dot at the far end of the inactive track.",
                        icon = Icons.Rounded.RadioButtonChecked,
                        checked = m3.showEndStopIndicator,
                        onCheckedChange = { onUpdateM3Slider(m3.copy(showEndStopIndicator = it)) },
                        testTag = "m3_end_stop_switch",
                    )
                }
                ExpressiveGroupedCardItem(index = 9, count = cardCount) {
                    ResetSliderDefaultsRow(onClick = { onResetSliderDefaults(SliderStyle.M3) })
                }
            }

            SliderStyle.STRAIGHT -> {
                val straight = config.straightSlider
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Active Track Thickness",
                        subtitle = "Filled progress line width",
                        valueText = formatDp(straight.activeTrackThicknessDp),
                        value = straight.activeTrackThicknessDp,
                        valueRange = 1.5f..12f,
                        onValueChange = { onUpdateStraightSlider(straight.copy(activeTrackThicknessDp = it)) },
                        testTag = "straight_active_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 2, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inactive Track Thickness",
                        subtitle = "Remaining track line width",
                        valueText = formatDp(straight.inactiveTrackThicknessDp),
                        value = straight.inactiveTrackThicknessDp,
                        valueRange = 1f..12f,
                        onValueChange = { onUpdateStraightSlider(straight.copy(inactiveTrackThicknessDp = it)) },
                        testTag = "straight_inactive_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 3, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Slider Corner Radius",
                        subtitle = "Track cap roundness",
                        valueText = "${straight.cornerRadiusDp.roundToInt()} dp",
                        value = straight.cornerRadiusDp,
                        valueRange = 0f..12f,
                        onValueChange = { onUpdateStraightSlider(straight.copy(cornerRadiusDp = it)) },
                        testTag = "straight_corner_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 4, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Thumb Size (Radius)",
                        subtitle = "Circular knob radius",
                        valueText = formatDp(straight.thumbRadiusDp),
                        value = straight.thumbRadiusDp,
                        valueRange = 3f..14f,
                        onValueChange = { onUpdateStraightSlider(straight.copy(thumbRadiusDp = it)) },
                        testTag = "straight_thumb_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 5, count = cardCount) {
                    ResetSliderDefaultsRow(onClick = { onResetSliderDefaults(SliderStyle.STRAIGHT) })
                }
            }

            SliderStyle.WAVY -> {
                val wavy = config.wavySlider
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Active Track Thickness",
                        subtitle = "Squiggly wave stroke width",
                        valueText = formatDp(wavy.activeTrackThicknessDp),
                        value = wavy.activeTrackThicknessDp,
                        valueRange = 1.5f..12f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(activeTrackThicknessDp = it)) },
                        testTag = "wavy_active_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 2, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inactive Track Thickness",
                        subtitle = "Straight remaining track width",
                        valueText = formatDp(wavy.inactiveTrackThicknessDp),
                        value = wavy.inactiveTrackThicknessDp,
                        valueRange = 1f..12f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(inactiveTrackThicknessDp = it)) },
                        testTag = "wavy_inactive_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 3, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Slider Corner Radius",
                        subtitle = "Inactive track cap roundness",
                        valueText = "${wavy.cornerRadiusDp.roundToInt()} dp",
                        value = wavy.cornerRadiusDp,
                        valueRange = 0f..12f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(cornerRadiusDp = it)) },
                        testTag = "wavy_corner_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 4, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Wobbliness (Wave Amplitude)",
                        subtitle = "Vertical swing height of each crest",
                        valueText = formatDp(wavy.waveAmplitudeDp),
                        value = wavy.waveAmplitudeDp,
                        valueRange = 0f..10f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(waveAmplitudeDp = it)) },
                        testTag = "wavy_amplitude",
                    )
                }
                ExpressiveGroupedCardItem(index = 5, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Wavelength (Cycle Length)",
                        subtitle = "Distance between wave crests",
                        valueText = formatDp(wavy.wavelengthDp),
                        value = wavy.wavelengthDp,
                        valueRange = 12f..56f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(wavelengthDp = it)) },
                        testTag = "wavy_wavelength",
                    )
                }
                ExpressiveGroupedCardItem(index = 6, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Thumb Size (Radius)",
                        subtitle = "Circular knob radius",
                        valueText = formatDp(wavy.thumbRadiusDp),
                        value = wavy.thumbRadiusDp,
                        valueRange = 3f..14f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(thumbRadiusDp = it)) },
                        testTag = "wavy_thumb_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 7, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Wave Ripple Speed",
                        subtitle = "Lower ms animates faster",
                        valueText = "${wavy.waveRippleSpeedMs} ms",
                        value = wavy.waveRippleSpeedMs.toFloat(),
                        valueRange = 400f..3000f,
                        onValueChange = { onUpdateWavySlider(wavy.copy(waveRippleSpeedMs = it.roundToInt())) },
                        testTag = "wavy_ripple_speed",
                    )
                }
                ExpressiveGroupedCardItem(index = 8, count = cardCount) {
                    ResetSliderDefaultsRow(onClick = { onResetSliderDefaults(SliderStyle.WAVY) })
                }
            }

            SliderStyle.ANDROID_12 -> {
                val a12 = config.android12Slider
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inactive Track Thickness",
                        subtitle = "Thick pill bar height",
                        valueText = formatDp(a12.inactiveTrackThicknessDp),
                        value = a12.inactiveTrackThicknessDp,
                        valueRange = 18f..52f,
                        onValueChange = { onUpdateAndroid12Slider(a12.copy(inactiveTrackThicknessDp = it)) },
                        testTag = "a12_inactive_thickness",
                    )
                }
                ExpressiveGroupedCardItem(index = 2, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Slider Corner Radius",
                        subtitle = "Pill outer & active edge roundness",
                        valueText = "${a12.cornerRadiusDp.roundToInt()} dp",
                        value = a12.cornerRadiusDp,
                        valueRange = 0f..26f,
                        onValueChange = { onUpdateAndroid12Slider(a12.copy(cornerRadiusDp = it)) },
                        testTag = "a12_corner_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 3, count = cardCount) {
                    ResetSliderDefaultsRow(onClick = { onResetSliderDefaults(SliderStyle.ANDROID_12) })
                }
            }

            SliderStyle.FULL_CARD -> {
                val full = config.fullCardSlider
                ExpressiveGroupedCardItem(index = 1, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Inner Edge Padding",
                        subtitle = "0 dp fills the entire card edge-to-edge",
                        valueText = formatDp(full.insetPaddingDp),
                        value = full.insetPaddingDp,
                        valueRange = 0f..10f,
                        onValueChange = { onUpdateFullCardSlider(full.copy(insetPaddingDp = it)) },
                        testTag = "full_card_inset_padding",
                    )
                }
                ExpressiveGroupedCardItem(index = 2, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Fill Edge Corner Radius",
                        subtitle = "Roundness on the advancing fill edge",
                        valueText = "${full.fillCornerRadiusDp.roundToInt()} dp",
                        value = full.fillCornerRadiusDp,
                        valueRange = 0f..24f,
                        onValueChange = { onUpdateFullCardSlider(full.copy(fillCornerRadiusDp = it)) },
                        testTag = "full_card_corner_radius",
                    )
                }
                ExpressiveGroupedCardItem(index = 3, count = cardCount) {
                    ExpressiveSliderControl(
                        title = "Unfilled Contrast Tint",
                        subtitle = "Subtle track tint behind the empty side",
                        valueText = "${(full.inactiveTrackOpacity * 100f).roundToInt()}%",
                        value = full.inactiveTrackOpacity,
                        valueRange = 0f..0.45f,
                        onValueChange = { onUpdateFullCardSlider(full.copy(inactiveTrackOpacity = it)) },
                        testTag = "full_card_inactive_opacity",
                    )
                }
                ExpressiveGroupedCardItem(index = 4, count = cardCount) {
                    ResetSliderDefaultsRow(onClick = { onResetSliderDefaults(SliderStyle.FULL_CARD) })
                }
            }
        }
    }
}

@Composable
private fun SliderChipRow(
    options: List<SliderStyle>,
    selectedStyle: SliderStyle,
    onSelect: (SliderStyle) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, style ->
            val selected = style == selectedStyle
            val shape = if (selected) {
                CircleShape
            } else {
                horizontalSegmentShape(index = index, count = options.size, selected = false)
            }
            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    ExpressiveTheme.colors.selectorSelected
                } else {
                    ExpressiveTheme.colors.nestedElementSurface
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "sliderStyleChipBg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    ExpressiveTheme.colors.textPrimary
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "sliderStyleChipFg",
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(bgColor)
                    .clickable { onSelect(style) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("slider_style_${style.id}"),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = sliderStyleIcon(style),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ResetSliderDefaultsRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        ExpressiveNestedActionPill(
            text = "Reset to Defaults",
            icon = Icons.Rounded.RestartAlt,
            onClick = onClick,
            testTag = "reset_slider_defaults_button",
        )
    }
}

private fun sliderStyleIcon(style: SliderStyle): ImageVector = when (style) {
    SliderStyle.PANEL_DEFAULT -> Icons.Rounded.Tune
    SliderStyle.M3 -> Icons.Rounded.LinearScale
    SliderStyle.STRAIGHT -> Icons.Rounded.HorizontalRule
    SliderStyle.WAVY -> Icons.Rounded.Waves
    SliderStyle.ANDROID_12 -> Icons.Rounded.ToggleOn
    SliderStyle.FULL_CARD -> Icons.Rounded.ViewAgenda
}

private fun formatDp(value: Float): String = String.format(Locale.US, "%.1f dp", value)
