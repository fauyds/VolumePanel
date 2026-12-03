package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.PerElementColorsActivity
import com.example.model.Android12SliderConfig
import com.example.model.AudioStreamKind
import com.example.model.ColorableElement
import com.example.model.DefaultKeyStream
import com.example.model.EqualizerUiState
import com.example.model.FullCardSliderConfig
import com.example.model.LiveAudioSnapshot
import com.example.model.M3SliderConfig
import com.example.model.MediaPlaybackUiState
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.SliderStyle
import com.example.model.StraightSliderConfig
import com.example.model.VolumePanelConfig
import com.example.model.WavySliderConfig
import com.example.ui.components.ExpressiveGroupedCardItem
import com.example.ui.components.ExpressiveGroupedSection
import com.example.ui.components.ExpressivePillButton
import com.example.ui.components.ExpressiveSegmentedSelectorHorizontal
import com.example.ui.components.ExpressiveSingleCard
import com.example.ui.components.ExpressiveSliderControl
import com.example.ui.components.ExpressiveSwitchRow
import com.example.ui.components.VolumePanelOverlayView
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.resolveElementColor
import kotlin.math.roundToInt

private enum class DismissOption(val delayMs: Long, val label: String) {
    FAST(1500L, "1.5s"),
    BALANCED(3000L, "3.0s"),
    RELAXED(5000L, "5.0s");

    companion object {
        fun fromMs(ms: Long): DismissOption = entries.minByOrNull { kotlin.math.abs(it.delayMs - ms) } ?: BALANCED
    }
}

@Composable
fun StyleFineTuningTab(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    previewExpanded: Boolean,
    previewEqualizerExpanded: Boolean,
    previewMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    isWideLayout: Boolean,
    onTogglePreviewExpanded: () -> Unit,
    onTogglePreviewEqualizerExpanded: () -> Unit,
    onTogglePreviewMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit = {},
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onSetPanelEdge: (PanelEdge) -> Unit,
    onSetOrientation: (PanelOrientation) -> Unit,
    onSetVerticalOffset: (Float) -> Unit,
    onSetCornerRadius: (Float) -> Unit,
    onSetThickness: (Float) -> Unit,
    onSetLength: (Float) -> Unit,
    onSetOpacity: (Float) -> Unit,
    onSetBackdropDim: (Float) -> Unit,
    onSetShowPercentage: (Boolean) -> Unit,
    onSetShowStreamLabel: (Boolean) -> Unit,
    onSetAutoDismissMs: (Long) -> Unit,
    onSetDefaultKeyStream: (DefaultKeyStream) -> Unit,
    onSetHapticFeedback: (Boolean) -> Unit,
    onSetExpandableStreams: (Boolean) -> Unit,
    onSetShowRingerModeButton: (Boolean) -> Unit,
    onSetShowEqualizerButton: (Boolean) -> Unit,
    onSetShowMediaPlaybackButton: (Boolean) -> Unit,
    onSetHoldToChangeVolume: (Boolean) -> Unit,
    onSetSquareButtons: (Boolean) -> Unit,
    onSetHorizontalPieFullCardBottomButtons: (Boolean) -> Unit,
    onSetPieBottomExtraToolCards: (Boolean) -> Unit = {},
    onSetEqualizerBandCount: (Int) -> Unit = {},
    onSetSliderStyle: (SliderStyle) -> Unit,
    onUpdateM3Slider: (M3SliderConfig) -> Unit,
    onUpdateStraightSlider: (StraightSliderConfig) -> Unit,
    onUpdateWavySlider: (WavySliderConfig) -> Unit,
    onUpdateAndroid12Slider: (Android12SliderConfig) -> Unit,
    onUpdateFullCardSlider: (FullCardSliderConfig) -> Unit,
    onResetSliderDefaults: (SliderStyle) -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    onResetDefaults: () -> Unit,
    onTriggerOverlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isWideLayout) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Supporting Preview Pane on Tablets / Foldables
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FineTunePreviewCard(
                    config = config,
                    snapshot = snapshot,
                    previewExpanded = previewExpanded,
                    previewEqualizerExpanded = previewEqualizerExpanded,
                    previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                    equalizerState = equalizerState,
                    mediaPlaybackState = mediaPlaybackState,
                    onTogglePreviewExpanded = onTogglePreviewExpanded,
                    onTogglePreviewEqualizerExpanded = onTogglePreviewEqualizerExpanded,
                    onTogglePreviewMediaPlaybackExpanded = onTogglePreviewMediaPlaybackExpanded,
                    onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                    onSelectEqualizerPreset = onSelectEqualizerPreset,
                    onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                    onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                    onMediaPrevious = onMediaPrevious,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaNext = onMediaNext,
                    onMediaSeekToFraction = onMediaSeekToFraction,
                    onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                    onSetStreamFraction = onSetStreamFraction,
                    onToggleMute = onToggleMute,
                    onCycleRingerMode = onCycleRingerMode,
                    stageHeightDp = 250,
                )
                ExpressivePillButton(
                    text = "Launch Live Overlay",
                    onClick = onTriggerOverlay,
                    icon = Icons.Rounded.PlayArrow,
                    isPrimary = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "fine_tune_test_overlay_button",
                )
            }

            // Scrollable Fine-Tuning Controls
            FineTuneControlsList(
                config = config,
                includeCompactPreview = false,
                snapshot = snapshot,
                previewExpanded = previewExpanded,
                previewEqualizerExpanded = previewEqualizerExpanded,
                previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                equalizerState = equalizerState,
                mediaPlaybackState = mediaPlaybackState,
                onTogglePreviewExpanded = onTogglePreviewExpanded,
                onTogglePreviewEqualizerExpanded = onTogglePreviewEqualizerExpanded,
                onTogglePreviewMediaPlaybackExpanded = onTogglePreviewMediaPlaybackExpanded,
                onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                onSelectEqualizerPreset = onSelectEqualizerPreset,
                onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                onMediaPrevious = onMediaPrevious,
                onMediaPlayPause = onMediaPlayPause,
                onMediaNext = onMediaNext,
                onMediaSeekToFraction = onMediaSeekToFraction,
                onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                onSetPanelEdge = onSetPanelEdge,
                onSetOrientation = onSetOrientation,
                onSetVerticalOffset = onSetVerticalOffset,
                onSetCornerRadius = onSetCornerRadius,
                onSetThickness = onSetThickness,
                onSetLength = onSetLength,
                onSetOpacity = onSetOpacity,
                onSetBackdropDim = onSetBackdropDim,
                onSetShowPercentage = onSetShowPercentage,
                onSetShowStreamLabel = onSetShowStreamLabel,
                onSetAutoDismissMs = onSetAutoDismissMs,
                onSetDefaultKeyStream = onSetDefaultKeyStream,
                onSetHapticFeedback = onSetHapticFeedback,
                onSetExpandableStreams = onSetExpandableStreams,
                onSetShowRingerModeButton = onSetShowRingerModeButton,
                onSetShowEqualizerButton = onSetShowEqualizerButton,
                onSetShowMediaPlaybackButton = onSetShowMediaPlaybackButton,
                onSetHoldToChangeVolume = onSetHoldToChangeVolume,
                onSetSquareButtons = onSetSquareButtons,
                onSetHorizontalPieFullCardBottomButtons = onSetHorizontalPieFullCardBottomButtons,
                onSetPieBottomExtraToolCards = onSetPieBottomExtraToolCards,
                onSetEqualizerBandCount = onSetEqualizerBandCount,
                onSetSliderStyle = onSetSliderStyle,
                onUpdateM3Slider = onUpdateM3Slider,
                onUpdateStraightSlider = onUpdateStraightSlider,
                onUpdateWavySlider = onUpdateWavySlider,
                onUpdateAndroid12Slider = onUpdateAndroid12Slider,
                onUpdateFullCardSlider = onUpdateFullCardSlider,
                onResetSliderDefaults = onResetSliderDefaults,
                onSetStreamFraction = onSetStreamFraction,
                onToggleMute = onToggleMute,
                onCycleRingerMode = onCycleRingerMode,
                onResetDefaults = onResetDefaults,
                onTriggerOverlay = onTriggerOverlay,
                modifier = Modifier.weight(0.58f),
            )
        }
    } else {
        FineTuneControlsList(
            config = config,
            includeCompactPreview = true,
            snapshot = snapshot,
            previewExpanded = previewExpanded,
            previewEqualizerExpanded = previewEqualizerExpanded,
            previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onTogglePreviewExpanded = onTogglePreviewExpanded,
            onTogglePreviewEqualizerExpanded = onTogglePreviewEqualizerExpanded,
            onTogglePreviewMediaPlaybackExpanded = onTogglePreviewMediaPlaybackExpanded,
            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
            onSelectEqualizerPreset = onSelectEqualizerPreset,
            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
            onMediaPrevious = onMediaPrevious,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaSeekToFraction = onMediaSeekToFraction,
            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
            onSetPanelEdge = onSetPanelEdge,
            onSetOrientation = onSetOrientation,
            onSetVerticalOffset = onSetVerticalOffset,
            onSetCornerRadius = onSetCornerRadius,
            onSetThickness = onSetThickness,
            onSetLength = onSetLength,
            onSetOpacity = onSetOpacity,
            onSetBackdropDim = onSetBackdropDim,
            onSetShowPercentage = onSetShowPercentage,
            onSetShowStreamLabel = onSetShowStreamLabel,
            onSetAutoDismissMs = onSetAutoDismissMs,
            onSetDefaultKeyStream = onSetDefaultKeyStream,
            onSetHapticFeedback = onSetHapticFeedback,
            onSetExpandableStreams = onSetExpandableStreams,
            onSetShowRingerModeButton = onSetShowRingerModeButton,
            onSetShowEqualizerButton = onSetShowEqualizerButton,
            onSetShowMediaPlaybackButton = onSetShowMediaPlaybackButton,
            onSetHoldToChangeVolume = onSetHoldToChangeVolume,
            onSetSquareButtons = onSetSquareButtons,
            onSetHorizontalPieFullCardBottomButtons = onSetHorizontalPieFullCardBottomButtons,
            onSetPieBottomExtraToolCards = onSetPieBottomExtraToolCards,
            onSetEqualizerBandCount = onSetEqualizerBandCount,
            onSetSliderStyle = onSetSliderStyle,
            onUpdateM3Slider = onUpdateM3Slider,
            onUpdateStraightSlider = onUpdateStraightSlider,
            onUpdateWavySlider = onUpdateWavySlider,
            onUpdateAndroid12Slider = onUpdateAndroid12Slider,
            onUpdateFullCardSlider = onUpdateFullCardSlider,
            onResetSliderDefaults = onResetSliderDefaults,
            onSetStreamFraction = onSetStreamFraction,
            onToggleMute = onToggleMute,
            onCycleRingerMode = onCycleRingerMode,
            onResetDefaults = onResetDefaults,
            onTriggerOverlay = onTriggerOverlay,
            modifier = modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun FineTunePreviewCard(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    previewExpanded: Boolean,
    previewEqualizerExpanded: Boolean,
    previewMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onTogglePreviewExpanded: () -> Unit,
    onTogglePreviewEqualizerExpanded: () -> Unit,
    onTogglePreviewMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    stageHeightDp: Int,
) {
    ExpressiveSingleCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Live Fine-Tune Preview",
                    style = MaterialTheme.typography.titleMedium,
                    color = ExpressiveTheme.colors.textPrimary,
                )
                Text(
                    text = "${config.selectedStyle.title} • ${config.orientation.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpressiveTheme.colors.textSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ExpressiveTheme.colors.nestedElementSurface)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "${config.cornerRadiusDp.roundToInt()}dp",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExpressiveTheme.colors.textPrimary,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = stageHeightDp.dp)
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                .clip(RoundedCornerShape(14.dp))
                .background(ExpressiveTheme.colors.nestedElementSurface)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            VolumePanelOverlayView(
                config = config,
                snapshot = snapshot,
                isExpanded = previewExpanded,
                onToggleExpanded = onTogglePreviewExpanded,
                onSetStreamFraction = onSetStreamFraction,
                onToggleMute = onToggleMute,
                onCycleRingerMode = onCycleRingerMode,
                isEqualizerExpanded = previewEqualizerExpanded,
                isMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                equalizerState = equalizerState,
                mediaPlaybackState = mediaPlaybackState,
                onToggleEqualizerExpanded = onTogglePreviewEqualizerExpanded,
                onToggleMediaPlaybackExpanded = onTogglePreviewMediaPlaybackExpanded,
                onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                onSelectEqualizerPreset = onSelectEqualizerPreset,
                onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                onMediaPrevious = onMediaPrevious,
                onMediaPlayPause = onMediaPlayPause,
                onMediaNext = onMediaNext,
                onMediaSeekToFraction = onMediaSeekToFraction,
                onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                compactPreviewScale = 0.48f,
            )
        }
    }
}

@Composable
private fun FineTuneControlsList(
    config: VolumePanelConfig,
    includeCompactPreview: Boolean,
    snapshot: LiveAudioSnapshot,
    previewExpanded: Boolean,
    previewEqualizerExpanded: Boolean,
    previewMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onTogglePreviewExpanded: () -> Unit,
    onTogglePreviewEqualizerExpanded: () -> Unit,
    onTogglePreviewMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onSetPanelEdge: (PanelEdge) -> Unit,
    onSetOrientation: (PanelOrientation) -> Unit,
    onSetVerticalOffset: (Float) -> Unit,
    onSetCornerRadius: (Float) -> Unit,
    onSetThickness: (Float) -> Unit,
    onSetLength: (Float) -> Unit,
    onSetOpacity: (Float) -> Unit,
    onSetBackdropDim: (Float) -> Unit,
    onSetShowPercentage: (Boolean) -> Unit,
    onSetShowStreamLabel: (Boolean) -> Unit,
    onSetAutoDismissMs: (Long) -> Unit,
    onSetDefaultKeyStream: (DefaultKeyStream) -> Unit,
    onSetHapticFeedback: (Boolean) -> Unit,
    onSetExpandableStreams: (Boolean) -> Unit,
    onSetShowRingerModeButton: (Boolean) -> Unit,
    onSetShowEqualizerButton: (Boolean) -> Unit,
    onSetShowMediaPlaybackButton: (Boolean) -> Unit,
    onSetHoldToChangeVolume: (Boolean) -> Unit,
    onSetSquareButtons: (Boolean) -> Unit,
    onSetHorizontalPieFullCardBottomButtons: (Boolean) -> Unit,
    onSetPieBottomExtraToolCards: (Boolean) -> Unit,
    onSetEqualizerBandCount: (Int) -> Unit,
    onSetSliderStyle: (SliderStyle) -> Unit,
    onUpdateM3Slider: (M3SliderConfig) -> Unit,
    onUpdateStraightSlider: (StraightSliderConfig) -> Unit,
    onUpdateWavySlider: (WavySliderConfig) -> Unit,
    onUpdateAndroid12Slider: (Android12SliderConfig) -> Unit,
    onUpdateFullCardSlider: (FullCardSliderConfig) -> Unit,
    onResetSliderDefaults: (SliderStyle) -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    onResetDefaults: () -> Unit,
    onTriggerOverlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            horizontal = if (includeCompactPreview) 16.dp else 0.dp,
            vertical = 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (includeCompactPreview) {
            item {
                FineTunePreviewCard(
                    config = config,
                    snapshot = snapshot,
                    previewExpanded = previewExpanded,
                    previewEqualizerExpanded = previewEqualizerExpanded,
                    previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                    equalizerState = equalizerState,
                    mediaPlaybackState = mediaPlaybackState,
                    onTogglePreviewExpanded = onTogglePreviewExpanded,
                    onTogglePreviewEqualizerExpanded = onTogglePreviewEqualizerExpanded,
                    onTogglePreviewMediaPlaybackExpanded = onTogglePreviewMediaPlaybackExpanded,
                    onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                    onSelectEqualizerPreset = onSelectEqualizerPreset,
                    onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                    onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                    onMediaPrevious = onMediaPrevious,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaNext = onMediaNext,
                    onMediaSeekToFraction = onMediaSeekToFraction,
                    onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                    onSetStreamFraction = onSetStreamFraction,
                    onToggleMute = onToggleMute,
                    onCycleRingerMode = onCycleRingerMode,
                    stageHeightDp = 216,
                )
            }
        }

        // Slider Style & Per-Style Track Parameters (M3, Straight, Wavy, Android 12, Full Card)
        item {
            SliderCustomizationSection(
                config = config,
                onSetSliderStyle = onSetSliderStyle,
                onUpdateM3Slider = onUpdateM3Slider,
                onUpdateStraightSlider = onUpdateStraightSlider,
                onUpdateWavySlider = onUpdateWavySlider,
                onUpdateAndroid12Slider = onUpdateAndroid12Slider,
                onUpdateFullCardSlider = onUpdateFullCardSlider,
                onResetSliderDefaults = onResetSliderDefaults,
            )
        }

        // Section 1: Geometry & Placement
        item {
            val showOrientationControls = config.selectedStyle.supportsOrientationToggle
            val showVerticalPosition = !config.selectedStyle.pinnedToVeryTop
            val showPanelLength = config.selectedStyle.horizontalScreenGapDp == null

            val geometryCount = (if (showOrientationControls) 2 else 0) +
                (if (showVerticalPosition) 1 else 0) +
                2 + // Corner Radius, Panel Thickness
                (if (showPanelLength) 1 else 0)

            var nextIndex = 0

            ExpressiveGroupedSection(title = "Geometry & Placement") {
                if (showOrientationControls) {
                    ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                        Text(
                            text = "Screen Edge",
                            style = MaterialTheme.typography.titleSmall,
                            color = ExpressiveTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ExpressiveSegmentedSelectorHorizontal(
                            options = PanelEdge.entries,
                            selectedOption = config.panelEdge,
                            onOptionSelected = onSetPanelEdge,
                            labelProvider = { it.label },
                            insideCard = true,
                            testTagPrefix = "edge_selector",
                        )
                    }

                    ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                        Text(
                            text = "Panel Orientation",
                            style = MaterialTheme.typography.titleSmall,
                            color = ExpressiveTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ExpressiveSegmentedSelectorHorizontal(
                            options = PanelOrientation.entries,
                            selectedOption = config.orientation,
                            onOptionSelected = onSetOrientation,
                            labelProvider = { it.label },
                            insideCard = true,
                            testTagPrefix = "orientation_selector",
                        )
                    }
                }

                if (showVerticalPosition) {
                    ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                        ExpressiveSliderControl(
                            title = "Vertical Position",
                            subtitle = "Distance from top edge",
                            valueText = "${(config.verticalOffsetFraction * 100).roundToInt()}%",
                            value = config.verticalOffsetFraction,
                            valueRange = 0.10f..0.85f,
                            onValueChange = onSetVerticalOffset,
                            testTag = "slider_vertical_offset",
                        )
                    }
                }

                ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                    ExpressiveSliderControl(
                        title = "Corner Radius",
                        subtitle = "Roundness for panel corners",
                        valueText = "${config.cornerRadiusDp.roundToInt()} dp",
                        value = config.cornerRadiusDp,
                        valueRange = 0f..32f,
                        onValueChange = onSetCornerRadius,
                        testTag = "slider_corner_radius",
                    )
                }

                ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                    ExpressiveSliderControl(
                        title = "Panel Thickness",
                        subtitle = "Slider card width or height",
                        valueText = "${config.panelThicknessDp.roundToInt()} dp",
                        value = config.panelThicknessDp,
                        valueRange = 44f..80f,
                        onValueChange = onSetThickness,
                        testTag = "slider_panel_thickness",
                    )
                }

                if (showPanelLength) {
                    ExpressiveGroupedCardItem(index = nextIndex++, count = geometryCount) {
                        ExpressiveSliderControl(
                            title = "Panel Length",
                            subtitle = "Primary slider span",
                            valueText = "${config.panelLengthDp.roundToInt()} dp",
                            value = config.panelLengthDp,
                            valueRange = 180f..340f,
                            onValueChange = onSetLength,
                            testTag = "slider_panel_length",
                        )
                    }
                }
            }
        }

        // Section 2: Color & Surface (5 grouped cards)
        item {
            val context = LocalContext.current
            val isDark = ExpressiveTheme.colors.isDark
            val activeThemeColors = if (isDark) config.darkElementColors else config.lightElementColors
            val sliderDotColor = resolveElementColor(
                element = ColorableElement.SLIDER_COLOR,
                elementConfig = activeThemeColors.sliderColor,
                isDarkTheme = isDark,
            )
            val cardDotColor = resolveElementColor(
                element = ColorableElement.CARD_BACKGROUND,
                elementConfig = activeThemeColors.cardBackgroundColor,
                isDarkTheme = isDark,
            )

            ExpressiveGroupedSection(title = "Color & Surface") {
                ExpressiveGroupedCardItem(index = 0, count = 5) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val intent = Intent(context, PerElementColorsActivity::class.java).apply {
                                    putExtra(PerElementColorsActivity.EXTRA_INITIAL_DARK_MODE, isDark)
                                }
                                context.startActivity(intent)
                            }
                            .testTag("open_per_element_colors_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.nestedElementSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = ExpressiveTheme.colors.buttonPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Per-Element Accent Colors",
                                style = MaterialTheme.typography.titleSmall,
                                color = ExpressiveTheme.colors.textPrimary,
                            )
                            Text(
                                text = "Slider Color & Card Background Color",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ExpressiveTheme.colors.textSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(sliderDotColor)
                                    .border(
                                        1.dp,
                                        ExpressiveTheme.colors.textSecondary.copy(alpha = 0.3f),
                                        CircleShape,
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(cardDotColor)
                                    .border(
                                        1.dp,
                                        ExpressiveTheme.colors.textSecondary.copy(alpha = 0.3f),
                                        CircleShape,
                                    ),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Per-Element Accent Colors",
                            tint = ExpressiveTheme.colors.textSecondary,
                        )
                    }
                }

                ExpressiveGroupedCardItem(index = 1, count = 5) {
                    ExpressiveSliderControl(
                        title = "Panel Opacity",
                        subtitle = "Surface translucency over apps",
                        valueText = "${(config.panelOpacity * 100).roundToInt()}%",
                        value = config.panelOpacity,
                        valueRange = 0.45f..1.0f,
                        onValueChange = onSetOpacity,
                        testTag = "slider_panel_opacity",
                    )
                }

                ExpressiveGroupedCardItem(index = 2, count = 5) {
                    ExpressiveSliderControl(
                        title = "Backdrop Dimming",
                        subtitle = "Screen scrim while panel is open",
                        valueText = "${(config.backdropDimAlpha * 100).roundToInt()}%",
                        value = config.backdropDimAlpha,
                        valueRange = 0f..0.55f,
                        onValueChange = onSetBackdropDim,
                        testTag = "slider_backdrop_dim",
                    )
                }

                ExpressiveGroupedCardItem(index = 3, count = 5) {
                    ExpressiveSwitchRow(
                        title = "Show Percentage Readout",
                        subtitle = "Display exact numeric level inside slider",
                        icon = Icons.Rounded.Percent,
                        checked = config.showPercentage,
                        onCheckedChange = onSetShowPercentage,
                        testTag = "switch_show_percentage",
                    )
                }

                ExpressiveGroupedCardItem(index = 4, count = 5) {
                    ExpressiveSwitchRow(
                        title = "Show Stream Badge",
                        subtitle = "Label active channel (Media, Ring, Alarm)",
                        icon = Icons.Rounded.Tag,
                        checked = config.showStreamLabel,
                        onCheckedChange = onSetShowStreamLabel,
                        testTag = "switch_show_stream_label",
                    )
                }
            }
        }

        // Section 3: Behavior & Streams (12 grouped cards)
        item {
            ExpressiveGroupedSection(title = "Behavior & Streams") {
                ExpressiveGroupedCardItem(index = 0, count = 12) {
                    Text(
                        text = "Auto-Dismiss Timeout",
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ExpressiveSegmentedSelectorHorizontal(
                        options = DismissOption.entries,
                        selectedOption = DismissOption.fromMs(config.autoDismissMs),
                        onOptionSelected = { onSetAutoDismissMs(it.delayMs) },
                        labelProvider = { it.label },
                        insideCard = true,
                        testTagPrefix = "timeout_selector",
                    )
                }

                ExpressiveGroupedCardItem(index = 1, count = 12) {
                    Text(
                        text = "Volume Key Target",
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ExpressiveSegmentedSelectorHorizontal(
                        options = DefaultKeyStream.entries,
                        selectedOption = config.defaultKeyStream,
                        onOptionSelected = onSetDefaultKeyStream,
                        labelProvider = { it.label },
                        insideCard = true,
                        testTagPrefix = "stream_target_selector",
                    )
                }

                ExpressiveGroupedCardItem(index = 2, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Haptic Tick Feedback",
                        subtitle = "Subtle vibration per volume step",
                        icon = Icons.Rounded.Vibration,
                        checked = config.hapticFeedback,
                        onCheckedChange = onSetHapticFeedback,
                        testTag = "switch_haptic_feedback",
                    )
                }

                ExpressiveGroupedCardItem(index = 3, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Expandable Stream Drawer",
                        subtitle = "Show button to expand Media, Ring, Alarm & Call",
                        icon = Icons.Rounded.Layers,
                        checked = config.expandableStreams,
                        onCheckedChange = onSetExpandableStreams,
                        testTag = "switch_expandable_streams",
                    )
                }

                ExpressiveGroupedCardItem(index = 4, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Ringer Mode Button",
                        subtitle = "Show button to cycle Ring, Vibrate & Silent",
                        icon = Icons.Rounded.Notifications,
                        checked = config.showRingerModeButton,
                        onCheckedChange = onSetShowRingerModeButton,
                        testTag = "switch_show_ringer_mode_button",
                    )
                }

                ExpressiveGroupedCardItem(index = 5, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Equalizer Button",
                        subtitle = "Expand the panel with an audio equalizer card",
                        icon = Icons.Rounded.Equalizer,
                        checked = config.showEqualizerButton,
                        onCheckedChange = onSetShowEqualizerButton,
                        testTag = "switch_show_equalizer_button",
                    )
                }

                ExpressiveGroupedCardItem(index = 6, count = 12) {
                    Text(
                        text = "Equalizer Band Quantity",
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Number of adjustable frequency bands (5–10)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpressiveTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ExpressiveSegmentedSelectorHorizontal(
                        options = (EqualizerUiState.MIN_BAND_COUNT..EqualizerUiState.MAX_BAND_COUNT).toList(),
                        selectedOption = config.equalizerBandCount.coerceIn(
                            EqualizerUiState.MIN_BAND_COUNT,
                            EqualizerUiState.MAX_BAND_COUNT,
                        ),
                        onOptionSelected = onSetEqualizerBandCount,
                        labelProvider = { it.toString() },
                        insideCard = true,
                        testTagPrefix = "eq_band_count_selector",
                    )
                }

                ExpressiveGroupedCardItem(index = 7, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Media Playback Button",
                        subtitle = "Expand the panel with track playback controls",
                        icon = Icons.Rounded.PlayCircle,
                        checked = config.showMediaPlaybackButton,
                        onCheckedChange = onSetShowMediaPlaybackButton,
                        testTag = "switch_show_media_playback_button",
                    )
                }

                ExpressiveGroupedCardItem(index = 8, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Hold Button to Change Volume",
                        subtitle = "Continuously adjust volume while holding volume keys",
                        icon = Icons.Rounded.Layers,
                        checked = config.holdToChangeVolume,
                        onCheckedChange = onSetHoldToChangeVolume,
                        testTag = "switch_hold_to_change_volume",
                    )
                }

                ExpressiveGroupedCardItem(index = 9, count = 12) {
                    ExpressiveSwitchRow(
                        title = "1:1 Square Buttons",
                        subtitle = "Keep Ringer, Expand, Equalizer & Media buttons 1:1",
                        icon = Icons.Rounded.CropSquare,
                        checked = config.squareButtons,
                        onCheckedChange = onSetSquareButtons,
                        testTag = "switch_square_buttons",
                    )
                }

                ExpressiveGroupedCardItem(index = 10, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Bottom Action Buttons",
                        subtitle = "Move buttons below Full Card slider in horizontal Android 9",
                        icon = Icons.Rounded.VerticalAlignBottom,
                        checked = config.horizontalPieFullCardBottomButtons,
                        onCheckedChange = onSetHorizontalPieFullCardBottomButtons,
                        testTag = "switch_horizontal_pie_full_card_bottom_buttons",
                    )
                }

                ExpressiveGroupedCardItem(index = 11, count = 12) {
                    ExpressiveSwitchRow(
                        title = "Bottom Equalizer & Media Card",
                        subtitle = "Move equalizer or playback card below Android 9 panel",
                        icon = Icons.Rounded.VerticalAlignBottom,
                        checked = config.pieBottomExtraToolCards,
                        onCheckedChange = onSetPieBottomExtraToolCards,
                        testTag = "switch_pie_bottom_extra_tool_cards",
                    )
                }
            }
        }

        // Bottom standalone pill actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExpressivePillButton(
                    text = "Reset Defaults",
                    onClick = onResetDefaults,
                    icon = Icons.Rounded.RestartAlt,
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    testTag = "reset_defaults_button",
                )
                if (includeCompactPreview) {
                    ExpressivePillButton(
                        text = "Test Overlay",
                        onClick = onTriggerOverlay,
                        icon = Icons.Rounded.PlayArrow,
                        isPrimary = true,
                        modifier = Modifier.weight(1f),
                        testTag = "fine_tune_test_overlay_button",
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
