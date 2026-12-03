package com.example.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioStreamKind
import com.example.model.EqualizerUiState
import com.example.model.LiveAudioSnapshot
import com.example.model.MediaPlaybackUiState
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.SliderStyle
import com.example.model.StreamVolumeState
import com.example.model.VolumePanelConfig
import com.example.model.VolumeStyle
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ResolvedOverlayColors
import com.example.ui.theme.resolveOverlayColors

private data class PiePalette(
    val cardBackground: Color,
    val footerBackground: Color,
    val accent: Color,
    val inactiveTrack: Color,
    val footerIconTint: Color,
    val labelColor: Color,
)

fun streamIcon(kind: AudioStreamKind, fraction: Float): ImageVector {
    return when (kind) {
        AudioStreamKind.MEDIA -> if (fraction <= 0.01f) {
            Icons.AutoMirrored.Rounded.VolumeOff
        } else {
            Icons.Rounded.MusicNote
        }
        AudioStreamKind.RING -> if (fraction <= 0.01f) {
            Icons.Rounded.NotificationsOff
        } else {
            Icons.Outlined.Notifications
        }
        AudioStreamKind.NOTIFICATION -> Icons.Rounded.Notifications
        AudioStreamKind.ALARM -> Icons.Outlined.Alarm
        AudioStreamKind.CALL -> Icons.Rounded.Call
    }
}

private fun oreoStreamIcon(kind: AudioStreamKind, fraction: Float): ImageVector {
    return when (kind) {
        AudioStreamKind.MEDIA -> if (fraction <= 0.01f) {
            Icons.AutoMirrored.Rounded.VolumeOff
        } else {
            Icons.Rounded.MusicNote
        }
        AudioStreamKind.RING -> if (fraction <= 0.01f) {
            Icons.Rounded.NotificationsOff
        } else {
            Icons.Rounded.NotificationsActive
        }
        AudioStreamKind.NOTIFICATION -> Icons.Rounded.Notifications
        AudioStreamKind.ALARM -> Icons.Rounded.Alarm
        AudioStreamKind.CALL -> Icons.Rounded.Call
    }
}

fun ringerModeIcon(ringerMode: Int): ImageVector = when (ringerMode) {
    AudioManager.RINGER_MODE_VIBRATE -> Icons.Rounded.Vibration
    AudioManager.RINGER_MODE_SILENT -> Icons.Outlined.NotificationsOff
    else -> Icons.Outlined.Notifications
}

@Composable
fun VolumePanelOverlayView(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    isEqualizerExpanded: Boolean = false,
    isMediaPlaybackExpanded: Boolean = false,
    equalizerState: EqualizerUiState = EqualizerUiState(),
    mediaPlaybackState: MediaPlaybackUiState = MediaPlaybackUiState(),
    onToggleEqualizerExpanded: () -> Unit = {},
    onToggleMediaPlaybackExpanded: () -> Unit = {},
    onToggleEqualizerEnabled: () -> Unit = {},
    onSelectEqualizerPreset: (Int) -> Unit = {},
    onSetEqualizerBandFraction: (Int, Float) -> Unit = { _, _ -> },
    onSetEqualizerPreampFraction: (Float) -> Unit = {},
    onMediaPrevious: () -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaSeekToFraction: (Float) -> Unit = {},
    onOpenMediaSyncSettings: () -> Unit = {},
    onUserInteraction: () -> Unit = {},
    modifier: Modifier = Modifier,
    compactPreviewScale: Float = 1f,
) {
    when (config.selectedStyle) {
        VolumeStyle.ANDROID_PIE -> PieClassicOverlayView(
            config = config,
            snapshot = snapshot,
            isExpanded = isExpanded,
            onToggleExpanded = onToggleExpanded,
            onSetStreamFraction = onSetStreamFraction,
            onToggleMute = onToggleMute,
            onCycleRingerMode = onCycleRingerMode,
            isEqualizerExpanded = isEqualizerExpanded,
            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onToggleEqualizerExpanded = onToggleEqualizerExpanded,
            onToggleMediaPlaybackExpanded = onToggleMediaPlaybackExpanded,
            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
            onSelectEqualizerPreset = onSelectEqualizerPreset,
            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
            onMediaPrevious = onMediaPrevious,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaSeekToFraction = onMediaSeekToFraction,
            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
            onUserInteraction = onUserInteraction,
            modifier = modifier,
            compactPreviewScale = compactPreviewScale,
        )
        VolumeStyle.ANDROID_8 -> Android8OverlayView(
            config = config,
            snapshot = snapshot,
            isExpanded = isExpanded,
            onToggleExpanded = onToggleExpanded,
            onSetStreamFraction = onSetStreamFraction,
            onToggleMute = onToggleMute,
            isEqualizerExpanded = isEqualizerExpanded,
            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onToggleEqualizerExpanded = onToggleEqualizerExpanded,
            onToggleMediaPlaybackExpanded = onToggleMediaPlaybackExpanded,
            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
            onSelectEqualizerPreset = onSelectEqualizerPreset,
            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
            onMediaPrevious = onMediaPrevious,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaSeekToFraction = onMediaSeekToFraction,
            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
            onUserInteraction = onUserInteraction,
            modifier = modifier,
            compactPreviewScale = compactPreviewScale,
        )
        VolumeStyle.ANDROID_6 -> Android6OverlayView(
            config = config,
            snapshot = snapshot,
            isExpanded = isExpanded,
            onToggleExpanded = onToggleExpanded,
            onSetStreamFraction = onSetStreamFraction,
            onToggleMute = onToggleMute,
            isEqualizerExpanded = isEqualizerExpanded,
            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onToggleEqualizerExpanded = onToggleEqualizerExpanded,
            onToggleMediaPlaybackExpanded = onToggleMediaPlaybackExpanded,
            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
            onSelectEqualizerPreset = onSelectEqualizerPreset,
            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
            onMediaPrevious = onMediaPrevious,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaSeekToFraction = onMediaSeekToFraction,
            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
            onUserInteraction = onUserInteraction,
            modifier = modifier,
            compactPreviewScale = compactPreviewScale,
        )
        VolumeStyle.ANDROID_4_4 -> Android44OverlayView(
            config = config,
            snapshot = snapshot,
            isExpanded = isExpanded,
            onToggleExpanded = onToggleExpanded,
            onSetStreamFraction = onSetStreamFraction,
            onToggleMute = onToggleMute,
            isEqualizerExpanded = isEqualizerExpanded,
            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onToggleEqualizerExpanded = onToggleEqualizerExpanded,
            onToggleMediaPlaybackExpanded = onToggleMediaPlaybackExpanded,
            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
            onSelectEqualizerPreset = onSelectEqualizerPreset,
            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
            onMediaPrevious = onMediaPrevious,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaSeekToFraction = onMediaSeekToFraction,
            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
            onUserInteraction = onUserInteraction,
            modifier = modifier,
            compactPreviewScale = compactPreviewScale,
        )
    }
}

@Composable
private fun OverlayInlineActionIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    accentColor: Color,
    defaultTint: Color,
    iconSizeDp: Dp,
    scale: Float,
    testTag: String,
    onClick: () -> Unit,
) {
    val activeBg = accentColor.copy(alpha = 0.22f)
    Box(
        modifier = Modifier
            .size((iconSizeDp.value + 6f * scale).dp)
            .clip(CircleShape)
            .background(if (active) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) accentColor else defaultTint,
            modifier = Modifier.size(iconSizeDp),
        )
    }
}

@Composable
private fun Android8OverlayView(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onToggleEqualizerExpanded: () -> Unit,
    onToggleMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
    compactPreviewScale: Float = 1f,
) {
    val resolved = resolveOverlayColors(config = config, preferDarkSurfaceDefaults = ExpressiveTheme.colors.isDark)
    val accent = resolved.sliderAccent
    val sheetBg = resolved.cardBackground
    val labelGray = resolved.secondaryOnCard
    val secondaryActive = resolved.secondaryOnCard
    val unfilledTrack = resolved.inactiveTrack
    val iconWhite = resolved.onCard

    val cornerDp = (config.cornerRadiusDp * compactPreviewScale).dp
    val lengthDp = (config.panelLengthDp * compactPreviewScale).dp
    val rowHeightDp = (config.requiredHorizontalRowHeightDp(config.panelThicknessDp * 0.62f) * compactPreviewScale).dp
    val iconSizeDp = (21f * compactPreviewScale).dp
    val chevronSizeDp = (22f * compactPreviewScale).dp

    val lockedExpandedKind = remember(isExpanded) { snapshot.activeStream }
    val activeKind = if (isExpanded) lockedExpandedKind else snapshot.activeStream
    val orderedStreams = remember(activeKind) {
        val base = listOf(AudioStreamKind.RING, AudioStreamKind.MEDIA, AudioStreamKind.ALARM)
        val others = base.filter { it != activeKind }
        listOf(activeKind) + others.take(2)
    }
    val visibleStreams = if (isExpanded && config.expandableStreams) {
        orderedStreams
    } else {
        listOf(activeKind)
    }

    val isFullOverlay = compactPreviewScale >= 0.99f
    val surfaceShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = cornerDp,
        bottomEnd = cornerDp,
    )

    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD

    Column(
        modifier = modifier
            .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
            .graphicsLayer {
                alpha = config.panelOpacity
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .testTag("volume_panel_overlay"),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = surfaceShape,
            color = sheetBg,
            shadowElevation = 8.dp,
        ) {
            if (isFullCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                ) {
                    visibleStreams.forEachIndexed { index, kind ->
                        val state = snapshot.stateFor(kind)
                        val isPrimary = index == 0
                        val trackColor = if (isPrimary) accent else secondaryActive
                        FullCardHorizontalStreamBand(
                            config = config,
                            kind = kind,
                            state = state,
                            iconVector = oreoStreamIcon(kind, state.fraction),
                            activeColor = trackColor,
                            onCardColor = iconWhite,
                            secondaryOnCardColor = labelGray,
                            cardCornerDp = config.cornerRadiusDp,
                            showLabel = isExpanded || config.showStreamLabel,
                            showExpandButton = isPrimary && config.expandableStreams,
                            showEqualizerButton = isPrimary && config.showEqualizerButton,
                            showMediaPlaybackButton = isPrimary && config.showMediaPlaybackButton,
                            isExpanded = isExpanded,
                            isEqualizerExpanded = isEqualizerExpanded,
                            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
                            compactPreviewScale = compactPreviewScale,
                            rowMinHeightDp = maxOf(rowHeightDp, (54f * compactPreviewScale).dp),
                            onToggleExpanded = {
                                onUserInteraction()
                                onToggleExpanded()
                            },
                            onToggleEqualizer = {
                                onUserInteraction()
                                onToggleEqualizerExpanded()
                            },
                            onToggleMediaPlayback = {
                                onUserInteraction()
                                onToggleMediaPlaybackExpanded()
                            },
                            onFractionChange = { f ->
                                onUserInteraction()
                                onSetStreamFraction(kind, f)
                            },
                            onToggleMute = {
                                onUserInteraction()
                                onToggleMute(kind)
                            },
                        )
                    if (index < visibleStreams.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(resolved.border.copy(alpha = 0.5f)),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                    .padding(
                        horizontal = (16f * compactPreviewScale).dp,
                        vertical = (12f * compactPreviewScale).dp,
                    ),
                verticalArrangement = Arrangement.spacedBy((12f * compactPreviewScale).dp),
            ) {
                visibleStreams.forEachIndexed { index, kind ->
                    val state = snapshot.stateFor(kind)
                    val isPrimary = index == 0
                    val trackColor = if (isPrimary) accent else secondaryActive
                    val showRowLabel = isExpanded || config.showStreamLabel

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (showRowLabel || (isPrimary && config.expandableStreams && isExpanded)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = (1f * compactPreviewScale).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (showRowLabel) kind.shortLabel else "",
                                    fontSize = (12f * compactPreviewScale).sp,
                                    color = labelGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isPrimary && config.expandableStreams && isExpanded) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = "Collapse volume streams",
                                        tint = iconWhite,
                                        modifier = Modifier
                                            .size(chevronSizeDp)
                                            .clickable {
                                                onUserInteraction()
                                                onToggleExpanded()
                                            }
                                            .testTag("overlay_expand_button"),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((12f * compactPreviewScale).dp),
                        ) {
                            Icon(
                                imageVector = oreoStreamIcon(kind, state.fraction),
                                contentDescription = "Mute ${kind.label}",
                                tint = iconWhite,
                                modifier = Modifier
                                    .size(iconSizeDp)
                                    .clickable {
                                        onUserInteraction()
                                        onToggleMute(kind)
                                    },
                            )

                            if (config.sliderStyle == SliderStyle.PANEL_DEFAULT) {
                                OreoHorizontalSliderTrack(
                                    fraction = state.fraction,
                                    activeColor = trackColor,
                                    inactiveColor = unfilledTrack,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            } else {
                                CustomVolumeSliderTrack(
                                    config = config,
                                    fraction = state.fraction,
                                    activeColor = trackColor,
                                    inactiveColor = unfilledTrack,
                                    isVertical = false,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }

                            if (config.showPercentage) {
                                Text(
                                    text = "${state.percent}%",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = (10f * compactPreviewScale).sp,
                                    color = labelGray,
                                )
                            }

                            if (isPrimary && config.showEqualizerButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.Equalizer,
                                    contentDescription = if (isEqualizerExpanded) "Hide equalizer" else "Show equalizer",
                                    active = isEqualizerExpanded,
                                    accentColor = accent,
                                    defaultTint = iconWhite,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_equalizer_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleEqualizerExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.showMediaPlaybackButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.PlayCircle,
                                    contentDescription = if (isMediaPlaybackExpanded) "Hide media controls" else "Show media controls",
                                    active = isMediaPlaybackExpanded,
                                    accentColor = accent,
                                    defaultTint = iconWhite,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_media_playback_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleMediaPlaybackExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.expandableStreams && !isExpanded) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Expand volume streams",
                                    tint = iconWhite,
                                    modifier = Modifier
                                        .size(chevronSizeDp)
                                        .clickable {
                                            onUserInteraction()
                                            onToggleExpanded()
                                        }
                                        .testTag("overlay_expand_button"),
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = isEqualizerExpanded && config.showEqualizerButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                EqualizerOverlayCard(
                    eqState = equalizerState,
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 8.dp,
                    tallSliders = true,
                    onToggleEnabled = onToggleEqualizerEnabled,
                    onSelectPreset = onSelectEqualizerPreset,
                    onSetBandFraction = onSetEqualizerBandFraction,
                    onSetPreampFraction = onSetEqualizerPreampFraction,
                    onUserInteraction = onUserInteraction,
                )
            }
        }

        AnimatedVisibility(
            visible = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                MediaPlaybackOverlayCard(
                    mediaState = mediaPlaybackState,
                    mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 8.dp,
                    onPrevious = onMediaPrevious,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onSeekToFraction = onMediaSeekToFraction,
                    onOpenSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
        }
    }
}

@Composable
private fun OreoHorizontalSliderTrack(
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "oreoHFraction",
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pad = 7.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (offset.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 7.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (change.position.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val pad = (7f * scale).dp.toPx()
            val startX = pad
            val endX = (size.width - pad).coerceAtLeast(startX + 1f)
            val thumbX = startX + ((endX - startX) * animatedFraction)
            val strokeW = (2.2f * scale).coerceAtLeast(1.5f).dp.toPx()

            drawLine(
                color = inactiveColor,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = activeColor,
                start = Offset(startX, cy),
                end = Offset(thumbX, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = activeColor,
                radius = (6.5f * scale).coerceAtLeast(4f).dp.toPx(),
                center = Offset(thumbX, cy),
            )
        }
    }
}

@Composable
private fun Android6OverlayView(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onToggleEqualizerExpanded: () -> Unit,
    onToggleMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
    compactPreviewScale: Float = 1f,
) {
    val resolved = resolveOverlayColors(config = config, preferDarkSurfaceDefaults = ExpressiveTheme.colors.isDark)
    val accent = resolved.sliderAccent
    val sheetBg = resolved.cardBackground
    val unfilledTrack = resolved.inactiveTrack
    val labelGray = resolved.secondaryOnCard
    val iconWhite = resolved.onCard
    val thumbHalo = resolved.thumbHalo

    val cornerDp = (config.cornerRadiusDp * compactPreviewScale).dp
    val lengthDp = (config.panelLengthDp * compactPreviewScale).dp
    val rowHeightDp = (config.requiredHorizontalRowHeightDp(config.panelThicknessDp * 0.64f) * compactPreviewScale).dp
    val iconSizeDp = (22f * compactPreviewScale).dp
    val chevronSizeDp = (24f * compactPreviewScale).dp

    val lockedExpandedKind = remember(isExpanded) { snapshot.activeStream }
    val activeKind = if (isExpanded) lockedExpandedKind else snapshot.activeStream
    val orderedStreams = remember(activeKind) {
        val base = listOf(AudioStreamKind.RING, AudioStreamKind.MEDIA, AudioStreamKind.ALARM)
        val others = base.filter { it != activeKind }
        listOf(activeKind) + others.take(2)
    }
    val visibleStreams = if (isExpanded && config.expandableStreams) {
        orderedStreams
    } else {
        listOf(activeKind)
    }

    val isFullOverlay = compactPreviewScale >= 0.99f
    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD

    Column(
        modifier = modifier
            .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
            .graphicsLayer {
                alpha = config.panelOpacity
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .testTag("volume_panel_overlay"),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 0.dp,
                bottomStart = cornerDp,
                bottomEnd = cornerDp,
            ),
            color = sheetBg,
            shadowElevation = 8.dp,
        ) {
            if (isFullCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                ) {
                    visibleStreams.forEachIndexed { index, kind ->
                        val state = snapshot.stateFor(kind)
                        val isPrimary = index == 0
                        FullCardHorizontalStreamBand(
                            config = config,
                            kind = kind,
                            state = state,
                            iconVector = oreoStreamIcon(kind, state.fraction),
                            activeColor = accent,
                            onCardColor = iconWhite,
                            secondaryOnCardColor = labelGray,
                            cardCornerDp = config.cornerRadiusDp,
                            showLabel = config.showStreamLabel,
                            showExpandButton = isPrimary && config.expandableStreams,
                            showEqualizerButton = isPrimary && config.showEqualizerButton,
                            showMediaPlaybackButton = isPrimary && config.showMediaPlaybackButton,
                            isExpanded = isExpanded,
                            isEqualizerExpanded = isEqualizerExpanded,
                            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
                            compactPreviewScale = compactPreviewScale,
                            rowMinHeightDp = maxOf(rowHeightDp, (56f * compactPreviewScale).dp),
                            onToggleExpanded = {
                                onUserInteraction()
                                onToggleExpanded()
                            },
                            onToggleEqualizer = {
                                onUserInteraction()
                                onToggleEqualizerExpanded()
                            },
                            onToggleMediaPlayback = {
                                onUserInteraction()
                                onToggleMediaPlaybackExpanded()
                            },
                            onFractionChange = { f ->
                                onUserInteraction()
                                onSetStreamFraction(kind, f)
                            },
                            onToggleMute = {
                                onUserInteraction()
                                onToggleMute(kind)
                            },
                        )
                    if (index < visibleStreams.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(resolved.border.copy(alpha = 0.5f)),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                    .padding(
                        horizontal = (16f * compactPreviewScale).dp,
                        vertical = (14f * compactPreviewScale).dp,
                    ),
                verticalArrangement = Arrangement.spacedBy((12f * compactPreviewScale).dp),
            ) {
                visibleStreams.forEachIndexed { index, kind ->
                    val state = snapshot.stateFor(kind)
                    val isPrimary = index == 0

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (config.showStreamLabel) {
                            Text(
                                text = kind.shortLabel,
                                fontSize = (11f * compactPreviewScale).sp,
                                color = labelGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = (0.5f * compactPreviewScale).dp),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((14f * compactPreviewScale).dp),
                        ) {
                            Icon(
                                imageVector = oreoStreamIcon(kind, state.fraction),
                                contentDescription = "Mute ${kind.label}",
                                tint = iconWhite,
                                modifier = Modifier
                                    .size(iconSizeDp)
                                    .clickable {
                                        onUserInteraction()
                                        onToggleMute(kind)
                                    },
                            )

                            if (config.sliderStyle == SliderStyle.PANEL_DEFAULT) {
                                MarshmallowHorizontalSliderTrack(
                                    fraction = state.fraction,
                                    activeColor = accent,
                                    inactiveColor = unfilledTrack,
                                    haloColor = thumbHalo,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            } else {
                                CustomVolumeSliderTrack(
                                    config = config,
                                    fraction = state.fraction,
                                    activeColor = accent,
                                    inactiveColor = unfilledTrack,
                                    isVertical = false,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }

                            if (config.showPercentage) {
                                Text(
                                    text = "${state.percent}%",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = (10f * compactPreviewScale).sp,
                                    color = labelGray,
                                )
                            }

                            if (isPrimary && config.showEqualizerButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.Equalizer,
                                    contentDescription = if (isEqualizerExpanded) "Hide equalizer" else "Show equalizer",
                                    active = isEqualizerExpanded,
                                    accentColor = accent,
                                    defaultTint = iconWhite,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_equalizer_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleEqualizerExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.showMediaPlaybackButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.PlayCircle,
                                    contentDescription = if (isMediaPlaybackExpanded) "Hide media controls" else "Show media controls",
                                    active = isMediaPlaybackExpanded,
                                    accentColor = accent,
                                    defaultTint = iconWhite,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_media_playback_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleMediaPlaybackExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.expandableStreams) {
                                Icon(
                                    imageVector = if (isExpanded) {
                                        Icons.Rounded.KeyboardArrowUp
                                    } else {
                                        Icons.Rounded.KeyboardArrowDown
                                    },
                                    contentDescription = if (isExpanded) {
                                        "Collapse volume streams"
                                    } else {
                                        "Expand volume streams"
                                    },
                                    tint = iconWhite,
                                    modifier = Modifier
                                        .size(chevronSizeDp)
                                        .clickable {
                                            onUserInteraction()
                                            onToggleExpanded()
                                        }
                                        .testTag("overlay_expand_button"),
                                )
                            } else if (config.expandableStreams) {
                                Spacer(modifier = Modifier.size(chevronSizeDp))
                            }
                        }
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = isEqualizerExpanded && config.showEqualizerButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                EqualizerOverlayCard(
                    eqState = equalizerState,
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 8.dp,
                    tallSliders = true,
                    onToggleEnabled = onToggleEqualizerEnabled,
                    onSelectPreset = onSelectEqualizerPreset,
                    onSetBandFraction = onSetEqualizerBandFraction,
                    onSetPreampFraction = onSetEqualizerPreampFraction,
                    onUserInteraction = onUserInteraction,
                )
            }
        }

        AnimatedVisibility(
            visible = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                MediaPlaybackOverlayCard(
                    mediaState = mediaPlaybackState,
                    mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 8.dp,
                    onPrevious = onMediaPrevious,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onSeekToFraction = onMediaSeekToFraction,
                    onOpenSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
        }
    }
}

@Composable
private fun MarshmallowHorizontalSliderTrack(
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    haloColor: Color,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "marshmallowHFraction",
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pad = 12.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (offset.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 12.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (change.position.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val pad = (12f * scale).dp.toPx()
            val startX = pad
            val endX = (size.width - pad).coerceAtLeast(startX + 1f)
            val thumbX = startX + ((endX - startX) * animatedFraction)
            val strokeW = (2.1f * scale).coerceAtLeast(1.4f).dp.toPx()

            drawLine(
                color = inactiveColor,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = activeColor,
                start = Offset(startX, cy),
                end = Offset(thumbX, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = haloColor,
                radius = (14.5f * scale).coerceAtLeast(9f).dp.toPx(),
                center = Offset(thumbX, cy),
            )
            drawCircle(
                color = activeColor,
                radius = (6.2f * scale).coerceAtLeast(4f).dp.toPx(),
                center = Offset(thumbX, cy),
            )
        }
    }
}

@Composable
private fun Android44OverlayView(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onToggleEqualizerExpanded: () -> Unit,
    onToggleMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
    compactPreviewScale: Float = 1f,
) {
    val resolved = resolveOverlayColors(config = config, preferDarkSurfaceDefaults = ExpressiveTheme.colors.isDark)
    val accent = resolved.sliderAccent
    val holoDarkBg = resolved.cardBackground
    val holoBorder = resolved.border
    val holoDivider = resolved.border.copy(alpha = 0.65f)
    val unfilledTrack = resolved.inactiveTrack
    val iconTint = resolved.onCard
    val labelGray = resolved.secondaryOnCard

    val cornerDp = (config.cornerRadiusDp * compactPreviewScale).dp
    val lengthDp = (config.panelLengthDp * compactPreviewScale).dp
    val rowHeightDp = (config.requiredHorizontalRowHeightDp(config.panelThicknessDp * 0.64f) * compactPreviewScale).dp
    val iconSizeDp = (23f * compactPreviewScale).dp
    val chevronSizeDp = (22f * compactPreviewScale).dp

    val lockedExpandedKind = remember(isExpanded) { snapshot.activeStream }
    val activeKind = if (isExpanded) lockedExpandedKind else snapshot.activeStream
    val orderedStreams = remember(activeKind) {
        val base = listOf(AudioStreamKind.RING, AudioStreamKind.MEDIA, AudioStreamKind.ALARM)
        val others = base.filter { it != activeKind }
        listOf(activeKind) + others.take(2)
    }
    val visibleStreams = if (isExpanded && config.expandableStreams) {
        orderedStreams
    } else {
        listOf(activeKind)
    }

    val isFullOverlay = compactPreviewScale >= 0.99f
    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD

    Column(
        modifier = modifier
            .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
            .graphicsLayer {
                alpha = config.panelOpacity
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .testTag("volume_panel_overlay"),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(cornerDp),
            color = holoDarkBg,
            shadowElevation = 10.dp,
        ) {
            if (isFullCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                ) {
                    visibleStreams.forEachIndexed { index, kind ->
                        val state = snapshot.stateFor(kind)
                        val isPrimary = index == 0
                        FullCardHorizontalStreamBand(
                            config = config,
                            kind = kind,
                            state = state,
                            iconVector = oreoStreamIcon(kind, state.fraction),
                            activeColor = accent,
                            onCardColor = iconTint,
                            secondaryOnCardColor = labelGray,
                            cardCornerDp = config.cornerRadiusDp,
                            showLabel = config.showStreamLabel,
                            showExpandButton = isPrimary && config.expandableStreams,
                            showEqualizerButton = isPrimary && config.showEqualizerButton,
                            showMediaPlaybackButton = isPrimary && config.showMediaPlaybackButton,
                            isExpanded = isExpanded,
                            isEqualizerExpanded = isEqualizerExpanded,
                            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
                            compactPreviewScale = compactPreviewScale,
                            rowMinHeightDp = maxOf(rowHeightDp, (58f * compactPreviewScale).dp),
                            onToggleExpanded = {
                                onUserInteraction()
                                onToggleExpanded()
                            },
                            onToggleEqualizer = {
                                onUserInteraction()
                                onToggleEqualizerExpanded()
                            },
                            onToggleMediaPlayback = {
                                onUserInteraction()
                                onToggleMediaPlaybackExpanded()
                            },
                            onFractionChange = { f ->
                                onUserInteraction()
                                onSetStreamFraction(kind, f)
                            },
                            onToggleMute = {
                                onUserInteraction()
                                onToggleMute(kind)
                            },
                        )
                    if (index < visibleStreams.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(holoDivider),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .then(if (isFullOverlay) Modifier.fillMaxWidth() else Modifier.width(lengthDp))
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                    .padding(
                        horizontal = (18f * compactPreviewScale).dp,
                        vertical = (14f * compactPreviewScale).dp,
                    ),
                verticalArrangement = Arrangement.spacedBy((10f * compactPreviewScale).dp),
            ) {
                visibleStreams.forEachIndexed { index, kind ->
                    val state = snapshot.stateFor(kind)
                    val isPrimary = index == 0

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (config.showStreamLabel) {
                            Text(
                                text = kind.shortLabel,
                                fontSize = (11f * compactPreviewScale).sp,
                                color = labelGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = (1f * compactPreviewScale).dp),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((16f * compactPreviewScale).dp),
                        ) {
                            Icon(
                                imageVector = oreoStreamIcon(kind, state.fraction),
                                contentDescription = "Mute ${kind.label}",
                                tint = iconTint,
                                modifier = Modifier
                                    .size(iconSizeDp)
                                    .clickable {
                                        onUserInteraction()
                                        onToggleMute(kind)
                                    },
                            )

                            if (config.sliderStyle == SliderStyle.PANEL_DEFAULT) {
                                HoloHorizontalSliderTrack(
                                    fraction = state.fraction,
                                    activeColor = accent,
                                    inactiveColor = unfilledTrack,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            } else {
                                CustomVolumeSliderTrack(
                                    config = config,
                                    fraction = state.fraction,
                                    activeColor = accent,
                                    inactiveColor = unfilledTrack,
                                    isVertical = false,
                                    scale = compactPreviewScale,
                                    onFractionChange = { f ->
                                        onUserInteraction()
                                        onSetStreamFraction(kind, f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }

                            if (config.showPercentage) {
                                Text(
                                    text = "${state.percent}%",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = (10f * compactPreviewScale).sp,
                                    color = labelGray,
                                )
                            }

                            if (isPrimary && config.showEqualizerButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.Equalizer,
                                    contentDescription = if (isEqualizerExpanded) "Hide equalizer" else "Show equalizer",
                                    active = isEqualizerExpanded,
                                    accentColor = accent,
                                    defaultTint = iconTint,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_equalizer_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleEqualizerExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.showMediaPlaybackButton) {
                                OverlayInlineActionIcon(
                                    icon = Icons.Rounded.PlayCircle,
                                    contentDescription = if (isMediaPlaybackExpanded) "Hide media controls" else "Show media controls",
                                    active = isMediaPlaybackExpanded,
                                    accentColor = accent,
                                    defaultTint = iconTint,
                                    iconSizeDp = (19f * compactPreviewScale).dp,
                                    scale = compactPreviewScale,
                                    testTag = "overlay_media_playback_button",
                                    onClick = {
                                        onUserInteraction()
                                        onToggleMediaPlaybackExpanded()
                                    },
                                )
                            }

                            if (isPrimary && config.expandableStreams) {
                                Icon(
                                    imageVector = if (isExpanded) {
                                        Icons.Rounded.KeyboardArrowUp
                                    } else {
                                        Icons.Rounded.KeyboardArrowDown
                                    },
                                    contentDescription = if (isExpanded) {
                                        "Collapse volume streams"
                                    } else {
                                        "Expand volume streams"
                                    },
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(chevronSizeDp)
                                        .clickable {
                                            onUserInteraction()
                                            onToggleExpanded()
                                        }
                                        .testTag("overlay_expand_button"),
                                )
                            } else if (config.expandableStreams) {
                                Spacer(modifier = Modifier.size(chevronSizeDp))
                            }
                        }
                    }

                    if (index < visibleStreams.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(holoDivider),
                        )
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = isEqualizerExpanded && config.showEqualizerButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                EqualizerOverlayCard(
                    eqState = equalizerState,
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 10.dp,
                    tallSliders = true,
                    onToggleEnabled = onToggleEqualizerEnabled,
                    onSelectPreset = onSelectEqualizerPreset,
                    onSetBandFraction = onSetEqualizerBandFraction,
                    onSetPreampFraction = onSetEqualizerPreampFraction,
                    onUserInteraction = onUserInteraction,
                )
            }
        }

        AnimatedVisibility(
            visible = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
            enter = fadeIn() + expandVertically(clip = false),
            exit = fadeOut() + shrinkVertically(clip = false),
        ) {
            Box(modifier = Modifier.padding(top = (6f * compactPreviewScale).dp)) {
                MediaPlaybackOverlayCard(
                    mediaState = mediaPlaybackState,
                    mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                    colors = resolved,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 10.dp,
                    onPrevious = onMediaPrevious,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onSeekToFraction = onMediaSeekToFraction,
                    onOpenSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
        }
    }
}

@Composable
private fun FullCardHorizontalStreamBand(
    config: VolumePanelConfig,
    kind: AudioStreamKind,
    state: StreamVolumeState,
    iconVector: ImageVector,
    activeColor: Color,
    onCardColor: Color,
    secondaryOnCardColor: Color,
    cardCornerDp: Float,
    showLabel: Boolean,
    showExpandButton: Boolean,
    showEqualizerButton: Boolean,
    showMediaPlaybackButton: Boolean,
    isExpanded: Boolean,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    compactPreviewScale: Float,
    rowMinHeightDp: Dp,
    onToggleExpanded: () -> Unit,
    onToggleEqualizer: () -> Unit,
    onToggleMediaPlayback: () -> Unit,
    onFractionChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
) {
    val iconSizeDp = (22f * compactPreviewScale).dp
    val actionIconSizeDp = (19f * compactPreviewScale).dp
    val chevronSizeDp = (22f * compactPreviewScale).dp
    val onAccent = contrastForegroundOn(activeColor)
    val iconTint = if (state.fraction >= 0.14f) onAccent else onCardColor
    val labelTint = if (state.fraction >= 0.28f) onAccent.copy(alpha = 0.9f) else secondaryOnCardColor
    val percentTint = if (state.fraction >= 0.84f) onAccent else secondaryOnCardColor
    val chevronTint = if (state.fraction >= 0.92f) onAccent else onCardColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowMinHeightDp),
        contentAlignment = Alignment.Center,
    ) {
        FullCardSliderBackground(
            fullCard = config.fullCardSlider,
            fraction = state.fraction,
            activeColor = activeColor,
            inactiveBaseColor = onCardColor,
            cardCornerDp = cardCornerDp,
            isVertical = false,
            scale = compactPreviewScale,
            onFractionChange = onFractionChange,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (16f * compactPreviewScale).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((10f * compactPreviewScale).dp),
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = "Mute ${kind.label}",
                tint = iconTint,
                modifier = Modifier
                    .size(iconSizeDp)
                    .clickable(onClick = onToggleMute),
            )

            if (showLabel) {
                Text(
                    text = kind.shortLabel,
                    fontSize = (12f * compactPreviewScale).sp,
                    fontWeight = FontWeight.Medium,
                    color = labelTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (config.showPercentage) {
                Text(
                    text = "${state.percent}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = (11f * compactPreviewScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = percentTint,
                )
            }

            if (showEqualizerButton) {
                OverlayInlineActionIcon(
                    icon = Icons.Rounded.Equalizer,
                    contentDescription = if (isEqualizerExpanded) "Hide equalizer" else "Show equalizer",
                    active = isEqualizerExpanded,
                    accentColor = if (state.fraction >= 0.86f) onAccent else activeColor,
                    defaultTint = chevronTint,
                    iconSizeDp = actionIconSizeDp,
                    scale = compactPreviewScale,
                    testTag = "overlay_equalizer_button",
                    onClick = onToggleEqualizer,
                )
            }

            if (showMediaPlaybackButton) {
                OverlayInlineActionIcon(
                    icon = Icons.Rounded.PlayCircle,
                    contentDescription = if (isMediaPlaybackExpanded) "Hide media controls" else "Show media controls",
                    active = isMediaPlaybackExpanded,
                    accentColor = if (state.fraction >= 0.90f) onAccent else activeColor,
                    defaultTint = chevronTint,
                    iconSizeDp = actionIconSizeDp,
                    scale = compactPreviewScale,
                    testTag = "overlay_media_playback_button",
                    onClick = onToggleMediaPlayback,
                )
            }

            if (showExpandButton) {
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Rounded.KeyboardArrowUp
                    } else {
                        Icons.Rounded.KeyboardArrowDown
                    },
                    contentDescription = if (isExpanded) {
                        "Collapse volume streams"
                    } else {
                        "Expand volume streams"
                    },
                    tint = chevronTint,
                    modifier = Modifier
                        .size(chevronSizeDp)
                        .clickable(onClick = onToggleExpanded)
                        .testTag("overlay_expand_button"),
                )
            }
        }
    }
}

@Composable
private fun HoloHorizontalSliderTrack(
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "holoHFraction",
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (offset.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                    val x = (change.position.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val pad = (14f * scale).dp.toPx()
            val startX = pad
            val endX = (size.width - pad).coerceAtLeast(startX + 1f)
            val thumbX = startX + ((endX - startX) * animatedFraction)
            val inactiveStrokeW = (1.4f * scale).coerceAtLeast(1f).dp.toPx()
            val activeStrokeW = (3.0f * scale).coerceAtLeast(2f).dp.toPx()

            drawLine(
                color = inactiveColor,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = inactiveStrokeW,
                cap = StrokeCap.Butt,
            )
            drawLine(
                color = activeColor,
                start = Offset(startX, cy),
                end = Offset(thumbX, cy),
                strokeWidth = activeStrokeW,
                cap = StrokeCap.Butt,
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.38f),
                radius = (14f * scale).coerceAtLeast(9f).dp.toPx(),
                center = Offset(thumbX, cy),
            )
            drawCircle(
                color = activeColor,
                radius = (5.0f * scale).coerceAtLeast(3.5f).dp.toPx(),
                center = Offset(thumbX, cy),
            )
        }
    }
}

@Composable
private fun PieClassicOverlayView(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onToggleEqualizerExpanded: () -> Unit,
    onToggleMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit = {},
    modifier: Modifier = Modifier,
    compactPreviewScale: Float = 1f,
) {
    val resolvedColors = resolveOverlayColors(
        config = config,
        preferDarkSurfaceDefaults = false,
    )
    val palette = PiePalette(
        cardBackground = resolvedColors.cardBackground,
        footerBackground = resolvedColors.footerBackground,
        accent = resolvedColors.sliderAccent,
        inactiveTrack = resolvedColors.inactiveTrack,
        footerIconTint = resolvedColors.onCard,
        labelColor = resolvedColors.onCard,
    )
    val onAccent = contrastForegroundOn(palette.accent)
    val lockedExpandedKind = remember(isExpanded) { snapshot.activeStream }
    val activeKind = if (isExpanded) lockedExpandedKind else snapshot.activeStream
    val activeState = snapshot.stateFor(activeKind)
    val expandedStreams = remember(activeKind) {
        listOf(AudioStreamKind.ALARM, AudioStreamKind.RING, AudioStreamKind.MEDIA, AudioStreamKind.NOTIFICATION)
            .filter { it != activeKind }
            .take(2)
    }

    val cornerDp = (config.cornerRadiusDp * compactPreviewScale).dp
    val thicknessDp = (config.panelThicknessDp * compactPreviewScale).dp
    val totalLengthDp = (config.panelLengthDp * compactPreviewScale).dp
    val footerSizeDp = if (config.squareButtons) thicknessDp else (50f * compactPreviewScale).dp
    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD
    val separateExpandCard = isFullCard && config.expandableStreams
    val horizontalFullCardBottomButtons =
        config.orientation == PanelOrientation.HORIZONTAL &&
            isFullCard &&
            config.horizontalPieFullCardBottomButtons
    val tileGapDp = (6f * compactPreviewScale).dp
    val effectiveSliderLengthDp = if (separateExpandCard && !horizontalFullCardBottomButtons) {
        (totalLengthDp - footerSizeDp - tileGapDp).coerceAtLeast((80f * compactPreviewScale).dp)
    } else {
        totalLengthDp
    }
    val expandedLengthDp = if (isFullCard) {
        effectiveSliderLengthDp
    } else {
        (totalLengthDp - footerSizeDp).coerceAtLeast((80f * compactPreviewScale).dp)
    }
    val topTileHeightDp = thicknessDp
    val toolTileHeightDp = if (config.squareButtons) thicknessDp else (46f * compactPreviewScale).dp
    val eqSliderColumnCount = 1 + equalizerState.bands.size.coerceIn(
        EqualizerUiState.MIN_BAND_COUNT,
        EqualizerUiState.MAX_BAND_COUNT,
    )
    val extraToolCardWidthDp = if (isEqualizerExpanded && config.showEqualizerButton) {
        ((120f + eqSliderColumnCount * 14f).coerceAtLeast(180f) * compactPreviewScale).dp
    } else {
        (164f * compactPreviewScale).dp
    }
    val columnGapDp = (6f * compactPreviewScale).dp
    val iconSizeDp = (21f * compactPreviewScale).dp

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = config.panelOpacity
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .testTag("volume_panel_overlay"),
    ) {
        if (config.orientation == PanelOrientation.VERTICAL) {
            BoxWithConstraints {
                val dockLeft = config.panelEdge == PanelEdge.LEFT
                val collapseIcon = if (dockLeft) Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight
                val showExtraToolCards = (isEqualizerExpanded && config.showEqualizerButton) ||
                    (isMediaPlaybackExpanded && config.showMediaPlaybackButton)
                val placeToolCardsAtBottom = config.pieBottomExtraToolCards
                val showSideToolCards = showExtraToolCards && !placeToolCardsAtBottom
                val showBottomToolCards = showExtraToolCards && placeToolCardsAtBottom
                val topLeadSpacerDp = if (config.showRingerModeButton) topTileHeightDp + tileGapDp else 0.dp
                val expandedCount = if (config.expandableStreams && isExpanded) expandedStreams.size else 0

                val mainWidthDp = thicknessDp.coerceAtMost(maxWidth)
                val expandedGapTotalDp = if (expandedCount > 0) columnGapDp * expandedCount else 0.dp
                val toolGapDp = if (showSideToolCards) columnGapDp else 0.dp
                val remainingForExtrasDp =
                    (maxWidth - mainWidthDp - expandedGapTotalDp - toolGapDp).coerceAtLeast(0.dp)

                val desiredExpandedTotalDp = thicknessDp * expandedCount
                val desiredToolWidthDp = if (showSideToolCards) extraToolCardWidthDp else 0.dp
                val desiredExtrasTotalDp = desiredExpandedTotalDp + desiredToolWidthDp

                val (targetExpandedThicknessDp, targetToolCardWidthDp) = when {
                    desiredExtrasTotalDp <= remainingForExtrasDp || desiredExtrasTotalDp <= 0.dp -> {
                        thicknessDp to extraToolCardWidthDp
                    }
                    expandedCount > 0 && showSideToolCards -> {
                        val scaleDown = remainingForExtrasDp / desiredExtrasTotalDp
                        val minExpandedDp = (40f * compactPreviewScale).dp
                        val minToolDp = (120f * compactPreviewScale).dp
                        var scaledExpanded = (thicknessDp * scaleDown).coerceAtLeast(minExpandedDp)
                        var scaledTool = (extraToolCardWidthDp * scaleDown).coerceAtLeast(minToolDp)
                        val sum = scaledExpanded * expandedCount + scaledTool
                        if (sum > remainingForExtrasDp && sum > 0.dp) {
                            val ratio = remainingForExtrasDp / sum
                            scaledExpanded *= ratio
                            scaledTool *= ratio
                        }
                        scaledExpanded to scaledTool
                    }
                    expandedCount > 0 -> {
                        (remainingForExtrasDp / expandedCount).coerceAtLeast((36f * compactPreviewScale).dp) to
                            extraToolCardWidthDp
                    }
                    showSideToolCards -> {
                        thicknessDp to remainingForExtrasDp.coerceAtLeast((100f * compactPreviewScale).dp)
                    }
                    else -> thicknessDp to extraToolCardWidthDp
                }

                val effectiveExpandedThicknessDp by animateDpAsState(
                    targetValue = targetExpandedThicknessDp,
                    animationSpec = spring(
                        stiffness = Spring.StiffnessMediumLow,
                        dampingRatio = Spring.DampingRatioNoBouncy,
                    ),
                    label = "pieVerticalExpandedThickness",
                )
                val effectiveToolCardWidthDp by animateDpAsState(
                    targetValue = targetToolCardWidthDp,
                    animationSpec = spring(
                        stiffness = Spring.StiffnessMediumLow,
                        dampingRatio = Spring.DampingRatioNoBouncy,
                    ),
                    label = "pieVerticalToolWidth",
                )

                val sliderRowTotalWidthDp = mainWidthDp + if (expandedCount > 0) {
                    effectiveExpandedThicknessDp * expandedCount + expandedGapTotalDp
                } else {
                    0.dp
                }
                val desiredBottomToolWidthDp = if (isEqualizerExpanded && config.showEqualizerButton) {
                    ((128f + eqSliderColumnCount * 15f).coerceAtLeast(216f) * compactPreviewScale).dp
                } else {
                    (216f * compactPreviewScale).dp
                }
                val bottomToolCardWidthDp = maxOf(desiredBottomToolWidthDp, sliderRowTotalWidthDp)
                    .coerceAtMost(maxWidth.coerceAtLeast(mainWidthDp))

                Column(
                    horizontalAlignment = if (dockLeft) Alignment.Start else Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(columnGapDp),
                ) {
                Row(verticalAlignment = Alignment.Top) {
                    if (!dockLeft) {
                        if (!placeToolCardsAtBottom) {
                            PieExtraToolCardsColumn(
                                visible = showSideToolCards,
                                showEqualizer = isEqualizerExpanded && config.showEqualizerButton,
                                showMediaPlayback = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
                                equalizerState = equalizerState,
                                mediaPlaybackState = mediaPlaybackState,
                                mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                                resolvedColors = resolvedColors,
                                cornerDp = cornerDp,
                                cardWidthDp = effectiveToolCardWidthDp,
                                topSpacerDp = topLeadSpacerDp,
                                tileGapDp = tileGapDp,
                                sidePaddingStartDp = 0.dp,
                                sidePaddingEndDp = columnGapDp,
                                compactPreviewScale = compactPreviewScale,
                                onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                                onSelectEqualizerPreset = onSelectEqualizerPreset,
                                onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                                onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                                onMediaPrevious = onMediaPrevious,
                                onMediaPlayPause = onMediaPlayPause,
                                onMediaNext = onMediaNext,
                                onMediaSeekToFraction = onMediaSeekToFraction,
                                onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                                onUserInteraction = onUserInteraction,
                            )
                        }
                        if (config.expandableStreams) {
                            ExpandedVerticalColumns(
                                visible = isExpanded,
                                streams = expandedStreams,
                                snapshot = snapshot,
                                config = config,
                                palette = palette,
                                cornerDp = cornerDp,
                                thicknessDp = effectiveExpandedThicknessDp,
                                topSpacerDp = topLeadSpacerDp,
                                expandedLengthDp = expandedLengthDp,
                                columnGapDp = columnGapDp,
                                sidePaddingStartDp = 0.dp,
                                sidePaddingEndDp = columnGapDp,
                                iconSizeDp = iconSizeDp,
                                compactPreviewScale = compactPreviewScale,
                                onToggleMute = { kind ->
                                    onUserInteraction()
                                    onToggleMute(kind)
                                },
                                onFractionChange = { kind, f ->
                                    onUserInteraction()
                                    onSetStreamFraction(kind, f)
                                },
                            )
                        }
                    }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(tileGapDp),
                ) {
                    val verticalButtonHeightDp = if (config.squareButtons) mainWidthDp else null
                    if (config.showRingerModeButton) {
                        TopActionTileCard(
                            icon = ringerModeIcon(snapshot.ringerMode),
                            contentDescription = "Cycle ringer mode",
                            tint = palette.accent,
                            cardBackground = palette.cardBackground,
                            cornerDp = cornerDp,
                            widthDp = mainWidthDp,
                            heightDp = verticalButtonHeightDp ?: topTileHeightDp,
                            iconSizeDp = iconSizeDp,
                            onClick = {
                                onUserInteraction()
                                onCycleRingerMode()
                            },
                            modifier = Modifier.testTag("overlay_ringer_button"),
                        )
                    }

                    PieVerticalSliderCard(
                        config = config,
                        palette = palette,
                        state = activeState,
                        cornerDp = cornerDp,
                        thicknessDp = mainWidthDp,
                        lengthDp = effectiveSliderLengthDp,
                        footerHeightDp = verticalButtonHeightDp ?: footerSizeDp,
                        showFooter = !separateExpandCard && config.expandableStreams,
                        isExpanded = isExpanded,
                        collapseIcon = collapseIcon,
                        iconSizeDp = iconSizeDp,
                        onToggleExpanded = {
                            onUserInteraction()
                            onToggleExpanded()
                        },
                        onFractionChange = { f ->
                            onUserInteraction()
                            onSetStreamFraction(activeKind, f)
                        },
                        onMuteTap = {
                            onUserInteraction()
                            onToggleMute(activeKind)
                        },
                        compactPreviewScale = compactPreviewScale,
                    )

                    if (separateExpandCard) {
                        Surface(
                            onClick = {
                                onUserInteraction()
                                onToggleExpanded()
                            },
                            shape = RoundedCornerShape(cornerDp),
                            color = palette.cardBackground,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(width = mainWidthDp, height = verticalButtonHeightDp ?: footerSizeDp)
                                .testTag("overlay_expand_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isExpanded) collapseIcon else Icons.Rounded.Tune,
                                    contentDescription = if (isExpanded) "Collapse volume streams" else "Expand volume streams",
                                    tint = palette.accent,
                                    modifier = Modifier.size(iconSizeDp),
                                )
                            }
                        }
                    }

                    if (config.showEqualizerButton) {
                        TopActionTileCard(
                            icon = Icons.Rounded.Equalizer,
                            contentDescription = if (isEqualizerExpanded) "Hide equalizer card" else "Expand equalizer card",
                            tint = if (isEqualizerExpanded) onAccent else palette.accent,
                            cardBackground = if (isEqualizerExpanded) palette.accent else palette.cardBackground,
                            cornerDp = cornerDp,
                            widthDp = mainWidthDp,
                            heightDp = verticalButtonHeightDp ?: toolTileHeightDp,
                            iconSizeDp = iconSizeDp,
                            onClick = {
                                onUserInteraction()
                                onToggleEqualizerExpanded()
                            },
                            modifier = Modifier.testTag("overlay_equalizer_button"),
                        )
                    }

                    if (config.showMediaPlaybackButton) {
                        TopActionTileCard(
                            icon = Icons.Rounded.PlayCircle,
                            contentDescription = if (isMediaPlaybackExpanded) "Hide media playback card" else "Expand media playback card",
                            tint = if (isMediaPlaybackExpanded) onAccent else palette.accent,
                            cardBackground = if (isMediaPlaybackExpanded) palette.accent else palette.cardBackground,
                            cornerDp = cornerDp,
                            widthDp = mainWidthDp,
                            heightDp = verticalButtonHeightDp ?: toolTileHeightDp,
                            iconSizeDp = iconSizeDp,
                            onClick = {
                                onUserInteraction()
                                onToggleMediaPlaybackExpanded()
                            },
                            modifier = Modifier.testTag("overlay_media_playback_button"),
                        )
                    }
                }

                if (dockLeft) {
                    if (config.expandableStreams) {
                        ExpandedVerticalColumns(
                            visible = isExpanded,
                            streams = expandedStreams.reversed(),
                            snapshot = snapshot,
                            config = config,
                            palette = palette,
                            cornerDp = cornerDp,
                            thicknessDp = effectiveExpandedThicknessDp,
                            topSpacerDp = topLeadSpacerDp,
                            expandedLengthDp = expandedLengthDp,
                            columnGapDp = columnGapDp,
                            sidePaddingStartDp = columnGapDp,
                            sidePaddingEndDp = 0.dp,
                            iconSizeDp = iconSizeDp,
                            compactPreviewScale = compactPreviewScale,
                            onToggleMute = { kind ->
                                onUserInteraction()
                                onToggleMute(kind)
                            },
                            onFractionChange = { kind, f ->
                                onUserInteraction()
                                onSetStreamFraction(kind, f)
                            },
                        )
                    }
                    if (!placeToolCardsAtBottom) {
                        PieExtraToolCardsColumn(
                            visible = showSideToolCards,
                            showEqualizer = isEqualizerExpanded && config.showEqualizerButton,
                            showMediaPlayback = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
                            equalizerState = equalizerState,
                            mediaPlaybackState = mediaPlaybackState,
                            mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                            resolvedColors = resolvedColors,
                            cornerDp = cornerDp,
                            cardWidthDp = effectiveToolCardWidthDp,
                            topSpacerDp = topLeadSpacerDp,
                            tileGapDp = tileGapDp,
                            sidePaddingStartDp = columnGapDp,
                            sidePaddingEndDp = 0.dp,
                            compactPreviewScale = compactPreviewScale,
                            onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                            onSelectEqualizerPreset = onSelectEqualizerPreset,
                            onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                            onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                            onMediaPrevious = onMediaPrevious,
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaNext = onMediaNext,
                            onMediaSeekToFraction = onMediaSeekToFraction,
                            onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                            onUserInteraction = onUserInteraction,
                        )
                    }
                }
            }

            if (placeToolCardsAtBottom) {
                PieExtraToolCardsBottomSection(
                    visible = showBottomToolCards,
                    showEqualizer = isEqualizerExpanded && config.showEqualizerButton,
                    showMediaPlayback = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
                    equalizerState = equalizerState,
                    mediaPlaybackState = mediaPlaybackState,
                    mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                    resolvedColors = resolvedColors,
                    cornerDp = cornerDp,
                    cardWidthDp = bottomToolCardWidthDp,
                    tileGapDp = tileGapDp,
                    compactPreviewScale = compactPreviewScale,
                    onToggleEqualizerEnabled = onToggleEqualizerEnabled,
                    onSelectEqualizerPreset = onSelectEqualizerPreset,
                    onSetEqualizerBandFraction = onSetEqualizerBandFraction,
                    onSetEqualizerPreampFraction = onSetEqualizerPreampFraction,
                    onMediaPrevious = onMediaPrevious,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaNext = onMediaNext,
                    onMediaSeekToFraction = onMediaSeekToFraction,
                    onOpenMediaSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
            }
            }
        } else {
            BoxWithConstraints {
                if (horizontalFullCardBottomButtons) {
                    val panelWidthDp = effectiveSliderLengthDp
                        .coerceAtMost(maxWidth)
                        .coerceAtLeast((100f * compactPreviewScale).dp)

                    val bottomButtonCount =
                        (if (config.showRingerModeButton) 1 else 0) +
                            (if (config.expandableStreams) 1 else 0) +
                            (if (config.showEqualizerButton) 1 else 0) +
                            (if (config.showMediaPlaybackButton) 1 else 0)

                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(columnGapDp),
                    ) {
                        PieHorizontalSliderCard(
                            config = config,
                            palette = palette,
                            state = activeState,
                            cornerDp = cornerDp,
                            thicknessDp = thicknessDp,
                            lengthDp = panelWidthDp,
                            footerWidthDp = 0.dp,
                            showFooter = false,
                            isExpanded = isExpanded,
                            iconSizeDp = iconSizeDp,
                            onToggleExpanded = {
                                onUserInteraction()
                                onToggleExpanded()
                            },
                            onFractionChange = { f ->
                                onUserInteraction()
                                onSetStreamFraction(activeKind, f)
                            },
                            onMuteTap = {
                                onUserInteraction()
                                onToggleMute(activeKind)
                            },
                            compactPreviewScale = compactPreviewScale,
                        )

                        if (config.expandableStreams) {
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = fadeIn() + expandVertically(clip = false),
                                exit = fadeOut() + shrinkVertically(clip = false),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(columnGapDp),
                                ) {
                                    expandedStreams.forEach { kind ->
                                        val state = snapshot.stateFor(kind)
                                        PieHorizontalSliderCard(
                                            config = config,
                                            palette = palette,
                                            state = state,
                                            cornerDp = cornerDp,
                                            thicknessDp = thicknessDp,
                                            lengthDp = panelWidthDp,
                                            footerWidthDp = 0.dp,
                                            showFooter = false,
                                            isExpanded = false,
                                            iconSizeDp = iconSizeDp,
                                            onToggleExpanded = {},
                                            onFractionChange = { f ->
                                                onUserInteraction()
                                                onSetStreamFraction(kind, f)
                                            },
                                            onMuteTap = {
                                                onUserInteraction()
                                                onToggleMute(kind)
                                            },
                                            compactPreviewScale = compactPreviewScale,
                                        )
                                    }
                                }
                            }
                        }

                        if (bottomButtonCount > 0) {
                            val slotWidthDp = ((panelWidthDp - tileGapDp * (bottomButtonCount - 1)) / bottomButtonCount)
                                .coerceAtLeast((24f * compactPreviewScale).dp)
                            val buttonWidthDp = if (config.squareButtons) {
                                minOf(thicknessDp, slotWidthDp)
                            } else {
                                slotWidthDp
                            }
                            val buttonHeightDp = if (config.squareButtons) {
                                buttonWidthDp
                            } else {
                                toolTileHeightDp
                            }

                            Row(
                                modifier = Modifier.width(panelWidthDp),
                                horizontalArrangement = if (config.squareButtons) {
                                    Arrangement.spacedBy(tileGapDp, Alignment.CenterHorizontally)
                                } else {
                                    Arrangement.spacedBy(tileGapDp)
                                },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (config.showRingerModeButton) {
                                    TopActionTileCard(
                                        icon = ringerModeIcon(snapshot.ringerMode),
                                        contentDescription = "Cycle ringer mode",
                                        tint = palette.accent,
                                        cardBackground = palette.cardBackground,
                                        cornerDp = cornerDp,
                                        widthDp = buttonWidthDp,
                                        heightDp = buttonHeightDp,
                                        iconSizeDp = iconSizeDp,
                                        onClick = {
                                            onUserInteraction()
                                            onCycleRingerMode()
                                        },
                                        modifier = Modifier.testTag("overlay_ringer_button"),
                                    )
                                }

                                if (config.expandableStreams) {
                                    TopActionTileCard(
                                        icon = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.Tune,
                                        contentDescription = if (isExpanded) "Collapse volume streams" else "Expand volume streams",
                                        tint = palette.accent,
                                        cardBackground = palette.cardBackground,
                                        cornerDp = cornerDp,
                                        widthDp = buttonWidthDp,
                                        heightDp = buttonHeightDp,
                                        iconSizeDp = iconSizeDp,
                                        onClick = {
                                            onUserInteraction()
                                            onToggleExpanded()
                                        },
                                        modifier = Modifier.testTag("overlay_expand_button"),
                                    )
                                }

                                if (config.showEqualizerButton) {
                                    TopActionTileCard(
                                        icon = Icons.Rounded.Equalizer,
                                        contentDescription = if (isEqualizerExpanded) "Hide equalizer card" else "Expand equalizer card",
                                        tint = if (isEqualizerExpanded) onAccent else palette.accent,
                                        cardBackground = if (isEqualizerExpanded) palette.accent else palette.cardBackground,
                                        cornerDp = cornerDp,
                                        widthDp = buttonWidthDp,
                                        heightDp = buttonHeightDp,
                                        iconSizeDp = iconSizeDp,
                                        onClick = {
                                            onUserInteraction()
                                            onToggleEqualizerExpanded()
                                        },
                                        modifier = Modifier.testTag("overlay_equalizer_button"),
                                    )
                                }

                                if (config.showMediaPlaybackButton) {
                                    TopActionTileCard(
                                        icon = Icons.Rounded.PlayCircle,
                                        contentDescription = if (isMediaPlaybackExpanded) "Hide media playback card" else "Expand media playback card",
                                        tint = if (isMediaPlaybackExpanded) onAccent else palette.accent,
                                        cardBackground = if (isMediaPlaybackExpanded) palette.accent else palette.cardBackground,
                                        cornerDp = cornerDp,
                                        widthDp = buttonWidthDp,
                                        heightDp = buttonHeightDp,
                                        iconSizeDp = iconSizeDp,
                                        onClick = {
                                            onUserInteraction()
                                            onToggleMediaPlaybackExpanded()
                                        },
                                        modifier = Modifier.testTag("overlay_media_playback_button"),
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = isEqualizerExpanded && config.showEqualizerButton,
                            enter = fadeIn() + expandVertically(clip = false),
                            exit = fadeOut() + shrinkVertically(clip = false),
                        ) {
                            EqualizerOverlayCard(
                                eqState = equalizerState,
                                colors = resolvedColors,
                                cornerDp = cornerDp,
                                compactPreviewScale = compactPreviewScale,
                                shadowElevation = 6.dp,
                                widthDp = panelWidthDp,
                                compactPresetHeader = false,
                                tallSliders = true,
                                onToggleEnabled = onToggleEqualizerEnabled,
                                onSelectPreset = onSelectEqualizerPreset,
                                onSetBandFraction = onSetEqualizerBandFraction,
                                onSetPreampFraction = onSetEqualizerPreampFraction,
                                onUserInteraction = onUserInteraction,
                            )
                        }

                        AnimatedVisibility(
                            visible = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
                            enter = fadeIn() + expandVertically(clip = false),
                            exit = fadeOut() + shrinkVertically(clip = false),
                        ) {
                            MediaPlaybackOverlayCard(
                                mediaState = mediaPlaybackState,
                                mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                                colors = resolvedColors,
                                cornerDp = cornerDp,
                                compactPreviewScale = compactPreviewScale,
                                shadowElevation = 6.dp,
                                widthDp = panelWidthDp,
                                onPrevious = onMediaPrevious,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                onSeekToFraction = onMediaSeekToFraction,
                                onOpenSyncSettings = onOpenMediaSyncSettings,
                                onUserInteraction = onUserInteraction,
                            )
                        }
                    }
                } else {
                    val ringerLeadWidthDp = if (config.showRingerModeButton) topTileHeightDp + tileGapDp else 0.dp
                    val horizontalToolWidthDp =
                        (if (config.showEqualizerButton) tileGapDp + toolTileHeightDp else 0.dp) +
                            (if (config.showMediaPlaybackButton) tileGapDp + toolTileHeightDp else 0.dp)
                    val expandAddonWidthDp = if (separateExpandCard) tileGapDp + footerSizeDp else 0.dp
                    val maxSliderAllowed = (
                        maxWidth - ringerLeadWidthDp - expandAddonWidthDp - horizontalToolWidthDp
                        ).coerceAtLeast((100f * compactPreviewScale).dp)
                    val rowSliderLengthDp = effectiveSliderLengthDp.coerceAtMost(maxSliderAllowed)
                    val rowExpandedLengthDp = if (isFullCard) {
                        rowSliderLengthDp
                    } else {
                        (rowSliderLengthDp - footerSizeDp).coerceAtLeast((80f * compactPreviewScale).dp)
                    }
                    val fullHorizontalWidthDp =
                        ringerLeadWidthDp + rowSliderLengthDp + expandAddonWidthDp + horizontalToolWidthDp
                    val isExtraToolCardExpanded =
                        (isEqualizerExpanded && config.showEqualizerButton) ||
                            (isMediaPlaybackExpanded && config.showMediaPlaybackButton)
                    val expandedStartPaddingDp by animateDpAsState(
                        targetValue = if (isExtraToolCardExpanded) 0.dp else ringerLeadWidthDp,
                        animationSpec = spring(
                            stiffness = Spring.StiffnessMediumLow,
                            dampingRatio = Spring.DampingRatioNoBouncy,
                        ),
                        label = "pieHorizontalExpandedStartPadding",
                    )
                    val expandedStreamLengthDp by animateDpAsState(
                        targetValue = if (isExtraToolCardExpanded) fullHorizontalWidthDp else rowExpandedLengthDp,
                        animationSpec = spring(
                            stiffness = Spring.StiffnessMediumLow,
                            dampingRatio = Spring.DampingRatioNoBouncy,
                        ),
                        label = "pieHorizontalExpandedLength",
                    )

                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(columnGapDp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tileGapDp),
                        ) {
                            if (config.showRingerModeButton) {
                                TopActionTileCard(
                                    icon = ringerModeIcon(snapshot.ringerMode),
                                    contentDescription = "Cycle ringer mode",
                                    tint = palette.accent,
                                    cardBackground = palette.cardBackground,
                                    cornerDp = cornerDp,
                                    widthDp = topTileHeightDp,
                                    heightDp = thicknessDp,
                                    iconSizeDp = iconSizeDp,
                                    onClick = {
                                        onUserInteraction()
                                        onCycleRingerMode()
                                    },
                                    modifier = Modifier.testTag("overlay_ringer_button"),
                                )
                            }

                            PieHorizontalSliderCard(
                                config = config,
                                palette = palette,
                                state = activeState,
                                cornerDp = cornerDp,
                                thicknessDp = thicknessDp,
                                lengthDp = rowSliderLengthDp,
                                footerWidthDp = footerSizeDp,
                                showFooter = !separateExpandCard && config.expandableStreams,
                                isExpanded = isExpanded,
                                iconSizeDp = iconSizeDp,
                                onToggleExpanded = {
                                    onUserInteraction()
                                    onToggleExpanded()
                                },
                                onFractionChange = { f ->
                                    onUserInteraction()
                                    onSetStreamFraction(activeKind, f)
                                },
                                onMuteTap = {
                                    onUserInteraction()
                                    onToggleMute(activeKind)
                                },
                                compactPreviewScale = compactPreviewScale,
                            )

                            if (separateExpandCard) {
                                Surface(
                                    onClick = {
                                        onUserInteraction()
                                        onToggleExpanded()
                                    },
                                    shape = RoundedCornerShape(cornerDp),
                                    color = palette.cardBackground,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .size(width = footerSizeDp, height = thicknessDp)
                                        .testTag("overlay_expand_button"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.Tune,
                                            contentDescription = if (isExpanded) "Collapse volume streams" else "Expand volume streams",
                                            tint = palette.accent,
                                            modifier = Modifier.size(iconSizeDp),
                                        )
                                    }
                                }
                            }

                            if (config.showEqualizerButton) {
                                TopActionTileCard(
                                    icon = Icons.Rounded.Equalizer,
                                    contentDescription = if (isEqualizerExpanded) "Hide equalizer card" else "Expand equalizer card",
                                    tint = if (isEqualizerExpanded) onAccent else palette.accent,
                                    cardBackground = if (isEqualizerExpanded) palette.accent else palette.cardBackground,
                                    cornerDp = cornerDp,
                                    widthDp = toolTileHeightDp,
                                    heightDp = thicknessDp,
                                    iconSizeDp = iconSizeDp,
                                    onClick = {
                                        onUserInteraction()
                                        onToggleEqualizerExpanded()
                                    },
                                    modifier = Modifier.testTag("overlay_equalizer_button"),
                                )
                            }

                            if (config.showMediaPlaybackButton) {
                                TopActionTileCard(
                                    icon = Icons.Rounded.PlayCircle,
                                    contentDescription = if (isMediaPlaybackExpanded) "Hide media playback card" else "Expand media playback card",
                                    tint = if (isMediaPlaybackExpanded) onAccent else palette.accent,
                                    cardBackground = if (isMediaPlaybackExpanded) palette.accent else palette.cardBackground,
                                    cornerDp = cornerDp,
                                    widthDp = toolTileHeightDp,
                                    heightDp = thicknessDp,
                                    iconSizeDp = iconSizeDp,
                                    onClick = {
                                        onUserInteraction()
                                        onToggleMediaPlaybackExpanded()
                                    },
                                    modifier = Modifier.testTag("overlay_media_playback_button"),
                                )
                            }
                        }

                        if (config.expandableStreams) {
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = fadeIn() + expandVertically(clip = false),
                                exit = fadeOut() + shrinkVertically(clip = false),
                            ) {
                                Column(
                                    modifier = Modifier.padding(start = expandedStartPaddingDp),
                                    verticalArrangement = Arrangement.spacedBy(columnGapDp),
                                ) {
                                    expandedStreams.forEach { kind ->
                                        val state = snapshot.stateFor(kind)
                                        PieHorizontalSliderCard(
                                            config = config,
                                            palette = palette,
                                            state = state,
                                            cornerDp = cornerDp,
                                            thicknessDp = thicknessDp,
                                            lengthDp = expandedStreamLengthDp,
                                            footerWidthDp = 0.dp,
                                            showFooter = false,
                                            isExpanded = false,
                                            iconSizeDp = iconSizeDp,
                                            onToggleExpanded = {},
                                            onFractionChange = { f ->
                                                onUserInteraction()
                                                onSetStreamFraction(kind, f)
                                            },
                                            onMuteTap = {
                                                onUserInteraction()
                                                onToggleMute(kind)
                                            },
                                            compactPreviewScale = compactPreviewScale,
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = isEqualizerExpanded && config.showEqualizerButton,
                            enter = fadeIn() + expandVertically(clip = false),
                            exit = fadeOut() + shrinkVertically(clip = false),
                        ) {
                            EqualizerOverlayCard(
                                eqState = equalizerState,
                                colors = resolvedColors,
                                cornerDp = cornerDp,
                                compactPreviewScale = compactPreviewScale,
                                shadowElevation = 6.dp,
                                widthDp = fullHorizontalWidthDp,
                                compactPresetHeader = false,
                                tallSliders = true,
                                onToggleEnabled = onToggleEqualizerEnabled,
                                onSelectPreset = onSelectEqualizerPreset,
                                onSetBandFraction = onSetEqualizerBandFraction,
                                onSetPreampFraction = onSetEqualizerPreampFraction,
                                onUserInteraction = onUserInteraction,
                            )
                        }

                        AnimatedVisibility(
                            visible = isMediaPlaybackExpanded && config.showMediaPlaybackButton,
                            enter = fadeIn() + expandVertically(clip = false),
                            exit = fadeOut() + shrinkVertically(clip = false),
                        ) {
                            MediaPlaybackOverlayCard(
                                mediaState = mediaPlaybackState,
                                mediaStreamState = snapshot.stateFor(AudioStreamKind.MEDIA),
                                colors = resolvedColors,
                                cornerDp = cornerDp,
                                compactPreviewScale = compactPreviewScale,
                                shadowElevation = 6.dp,
                                widthDp = fullHorizontalWidthDp,
                                onPrevious = onMediaPrevious,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                onSeekToFraction = onMediaSeekToFraction,
                                onOpenSyncSettings = onOpenMediaSyncSettings,
                                onUserInteraction = onUserInteraction,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PieExtraToolCardsColumn(
    visible: Boolean,
    showEqualizer: Boolean,
    showMediaPlayback: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    mediaStreamState: StreamVolumeState,
    resolvedColors: ResolvedOverlayColors,
    cornerDp: Dp,
    cardWidthDp: Dp,
    topSpacerDp: Dp,
    tileGapDp: Dp,
    sidePaddingStartDp: Dp,
    sidePaddingEndDp: Dp,
    compactPreviewScale: Float,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandHorizontally(clip = false),
        exit = fadeOut() + shrinkHorizontally(clip = false),
    ) {
        Column(
            modifier = Modifier
                .padding(
                    top = topSpacerDp,
                    start = sidePaddingStartDp,
                    end = sidePaddingEndDp,
                ),
            verticalArrangement = Arrangement.spacedBy(tileGapDp),
        ) {
            AnimatedVisibility(
                visible = showEqualizer,
                enter = fadeIn() + expandVertically(clip = false),
                exit = fadeOut() + shrinkVertically(clip = false),
            ) {
                EqualizerOverlayCard(
                    eqState = equalizerState,
                    colors = resolvedColors,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 6.dp,
                    widthDp = cardWidthDp,
                    compactPresetHeader = true,
                    tallSliders = false,
                    onToggleEnabled = onToggleEqualizerEnabled,
                    onSelectPreset = onSelectEqualizerPreset,
                    onSetBandFraction = onSetEqualizerBandFraction,
                    onSetPreampFraction = onSetEqualizerPreampFraction,
                    onUserInteraction = onUserInteraction,
                )
            }

            AnimatedVisibility(
                visible = showMediaPlayback,
                enter = fadeIn() + expandVertically(clip = false),
                exit = fadeOut() + shrinkVertically(clip = false),
            ) {
                MediaPlaybackOverlayCard(
                    mediaState = mediaPlaybackState,
                    mediaStreamState = mediaStreamState,
                    colors = resolvedColors,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 6.dp,
                    widthDp = cardWidthDp,
                    onPrevious = onMediaPrevious,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onSeekToFraction = onMediaSeekToFraction,
                    onOpenSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
        }
    }
}

@Composable
private fun PieExtraToolCardsBottomSection(
    visible: Boolean,
    showEqualizer: Boolean,
    showMediaPlayback: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    mediaStreamState: StreamVolumeState,
    resolvedColors: ResolvedOverlayColors,
    cornerDp: Dp,
    cardWidthDp: Dp,
    tileGapDp: Dp,
    compactPreviewScale: Float,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onUserInteraction: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(clip = false),
        exit = fadeOut() + shrinkVertically(clip = false),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(tileGapDp),
        ) {
            AnimatedVisibility(
                visible = showEqualizer,
                enter = fadeIn() + expandVertically(clip = false),
                exit = fadeOut() + shrinkVertically(clip = false),
            ) {
                EqualizerOverlayCard(
                    eqState = equalizerState,
                    colors = resolvedColors,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 6.dp,
                    widthDp = cardWidthDp,
                    compactPresetHeader = cardWidthDp < (200f * compactPreviewScale).dp,
                    tallSliders = true,
                    onToggleEnabled = onToggleEqualizerEnabled,
                    onSelectPreset = onSelectEqualizerPreset,
                    onSetBandFraction = onSetEqualizerBandFraction,
                    onSetPreampFraction = onSetEqualizerPreampFraction,
                    onUserInteraction = onUserInteraction,
                )
            }

            AnimatedVisibility(
                visible = showMediaPlayback,
                enter = fadeIn() + expandVertically(clip = false),
                exit = fadeOut() + shrinkVertically(clip = false),
            ) {
                MediaPlaybackOverlayCard(
                    mediaState = mediaPlaybackState,
                    mediaStreamState = mediaStreamState,
                    colors = resolvedColors,
                    cornerDp = cornerDp,
                    compactPreviewScale = compactPreviewScale,
                    shadowElevation = 6.dp,
                    widthDp = cardWidthDp,
                    onPrevious = onMediaPrevious,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onSeekToFraction = onMediaSeekToFraction,
                    onOpenSyncSettings = onOpenMediaSyncSettings,
                    onUserInteraction = onUserInteraction,
                )
            }
        }
    }
}

@Composable
private fun ExpandedVerticalColumns(
    visible: Boolean,
    streams: List<AudioStreamKind>,
    snapshot: LiveAudioSnapshot,
    config: VolumePanelConfig,
    palette: PiePalette,
    cornerDp: Dp,
    thicknessDp: Dp,
    topSpacerDp: Dp,
    expandedLengthDp: Dp,
    columnGapDp: Dp,
    sidePaddingStartDp: Dp,
    sidePaddingEndDp: Dp,
    iconSizeDp: Dp,
    compactPreviewScale: Float = 1f,
    onToggleMute: (AudioStreamKind) -> Unit,
    onFractionChange: (AudioStreamKind, Float) -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandHorizontally(clip = false),
        exit = fadeOut() + shrinkHorizontally(clip = false),
    ) {
        Row(
            modifier = Modifier.padding(
                top = topSpacerDp,
                start = sidePaddingStartDp,
                end = sidePaddingEndDp,
            ),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(columnGapDp),
        ) {
            streams.forEach { kind ->
                val state = snapshot.stateFor(kind)
                PieVerticalSliderCard(
                    config = config,
                    palette = palette,
                    state = state,
                    cornerDp = cornerDp,
                    thicknessDp = thicknessDp,
                    lengthDp = expandedLengthDp,
                    footerHeightDp = 0.dp,
                    showFooter = false,
                    isExpanded = false,
                    collapseIcon = Icons.Rounded.ChevronRight,
                    iconSizeDp = iconSizeDp,
                    onToggleExpanded = {},
                    onFractionChange = { f -> onFractionChange(kind, f) },
                    onMuteTap = { onToggleMute(kind) },
                    compactPreviewScale = compactPreviewScale,
                )
            }
        }
    }
}

@Composable
private fun TopActionTileCard(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    cardBackground: Color,
    cornerDp: Dp,
    widthDp: Dp,
    heightDp: Dp,
    iconSizeDp: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerDp),
        color = cardBackground,
        shadowElevation = 6.dp,
        modifier = modifier.size(width = widthDp, height = heightDp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSizeDp),
            )
        }
    }
}

@Composable
private fun PieVerticalSliderCard(
    config: VolumePanelConfig,
    palette: PiePalette,
    state: StreamVolumeState,
    cornerDp: Dp,
    thicknessDp: Dp,
    lengthDp: Dp,
    footerHeightDp: Dp,
    showFooter: Boolean,
    isExpanded: Boolean,
    collapseIcon: ImageVector,
    iconSizeDp: Dp,
    onToggleExpanded: () -> Unit,
    onFractionChange: (Float) -> Unit,
    onMuteTap: () -> Unit,
    compactPreviewScale: Float = 1f,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = state.fraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "pieVFraction",
    )

    val cardShape = RoundedCornerShape(cornerDp)
    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD
    val onAccent = contrastForegroundOn(palette.accent)

    Column(
        modifier = Modifier
            .width(thicknessDp)
            .height(lengthDp)
            .shadow(elevation = 6.dp, shape = cardShape)
            .clip(cardShape)
            .background(palette.cardBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isFullCard) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                FullCardSliderBackground(
                    fullCard = config.fullCardSlider,
                    fraction = state.fraction,
                    activeColor = palette.accent,
                    inactiveBaseColor = palette.labelColor,
                    cardCornerDp = config.cornerRadiusDp,
                    isVertical = true,
                    scale = compactPreviewScale,
                    onFractionChange = onFractionChange,
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = (12f * compactPreviewScale).dp, bottom = (16f * compactPreviewScale).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (config.showPercentage) {
                        Text(
                            text = "${state.percent}%",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            color = if (animatedFraction >= 0.85f) onAccent else palette.labelColor,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(1.dp))
                    }

                    Spacer(modifier = Modifier.height((14f * compactPreviewScale).dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = streamIcon(state.kind, state.fraction),
                            contentDescription = "Mute ${state.kind.label}",
                            tint = if (animatedFraction >= 0.14f) onAccent else palette.accent,
                            modifier = Modifier
                                .size(iconSizeDp)
                                .clickable(onClick = onMuteTap),
                        )
                        if (config.showStreamLabel) {
                            Spacer(modifier = Modifier.height((0.5f * compactPreviewScale).dp))
                            Text(
                                text = state.kind.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = if (animatedFraction >= 0.10f) {
                                    onAccent.copy(alpha = 0.85f)
                                } else {
                                    palette.labelColor.copy(alpha = 0.72f)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.height((0.5f * compactPreviewScale).dp))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = (12f * compactPreviewScale).dp, bottom = (16f * compactPreviewScale).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                if (config.showPercentage) {
                    Text(
                        text = "${state.percent}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = palette.labelColor,
                    )
                }

                if (config.sliderStyle != SliderStyle.PANEL_DEFAULT) {
                    CustomVolumeSliderTrack(
                        config = config,
                        fraction = state.fraction,
                        activeColor = palette.accent,
                        inactiveColor = palette.inactiveTrack,
                        isVertical = true,
                        scale = compactPreviewScale,
                        onFractionChange = onFractionChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 4.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 4.dp)
                            .pointerInput(state.kind) {
                                detectTapGestures { offset ->
                                    val pad = 7.dp.toPx()
                                    val usable = (size.height - pad * 2).coerceAtLeast(1f)
                                    val y = (offset.y - pad).coerceIn(0f, usable)
                                    onFractionChange(1f - y / usable)
                                }
                            }
                            .pointerInput(state.kind) {
                                detectVerticalDragGestures { change, _ ->
                                    change.consume()
                                    val pad = 7.dp.toPx()
                                    val usable = (size.height - pad * 2).coerceAtLeast(1f)
                                    val y = (change.position.y - pad).coerceIn(0f, usable)
                                    onFractionChange(1f - y / usable)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val pad = 7.dp.toPx()
                            val topY = pad
                            val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
                            val trackHeight = bottomY - topY
                            val thumbY = bottomY - (trackHeight * animatedFraction)
                            val strokeW = 2.4.dp.toPx()

                            drawLine(
                                color = palette.inactiveTrack,
                                start = Offset(cx, topY),
                                end = Offset(cx, bottomY),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )

                            drawLine(
                                color = palette.accent,
                                start = Offset(cx, bottomY),
                                end = Offset(cx, thumbY),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )

                            drawCircle(
                                color = palette.accent,
                                radius = 6.dp.toPx(),
                                center = Offset(cx, thumbY),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height((14f * compactPreviewScale).dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = streamIcon(state.kind, state.fraction),
                        contentDescription = "Mute ${state.kind.label}",
                        tint = palette.accent,
                        modifier = Modifier
                            .size(iconSizeDp)
                            .clickable(onClick = onMuteTap),
                    )
                    if (config.showStreamLabel) {
                        Spacer(modifier = Modifier.height((0.5f * compactPreviewScale).dp))
                        Text(
                            text = state.kind.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = palette.labelColor.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height((0.5f * compactPreviewScale).dp))
                }
            }
        }

        if (showFooter) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(footerHeightDp)
                    .background(palette.footerBackground)
                    .clickable(onClick = onToggleExpanded)
                    .testTag("overlay_expand_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isExpanded) collapseIcon else Icons.Rounded.Tune,
                    contentDescription = if (isExpanded) "Collapse volume streams" else "Expand volume streams",
                    tint = palette.footerIconTint,
                    modifier = Modifier.size(iconSizeDp),
                )
            }
        }
    }
}

@Composable
private fun PieHorizontalSliderCard(
    config: VolumePanelConfig,
    palette: PiePalette,
    state: StreamVolumeState,
    cornerDp: Dp,
    thicknessDp: Dp,
    lengthDp: Dp,
    footerWidthDp: Dp,
    showFooter: Boolean,
    isExpanded: Boolean,
    iconSizeDp: Dp,
    onToggleExpanded: () -> Unit,
    onFractionChange: (Float) -> Unit,
    onMuteTap: () -> Unit,
    compactPreviewScale: Float = 1f,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = state.fraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "pieHFraction",
    )

    val cardShape = RoundedCornerShape(cornerDp)
    val isFullCard = config.sliderStyle == SliderStyle.FULL_CARD
    val onAccent = contrastForegroundOn(palette.accent)

    Row(
        modifier = Modifier
            .width(lengthDp)
            .height(thicknessDp)
            .shadow(elevation = 6.dp, shape = cardShape)
            .clip(cardShape)
            .background(palette.cardBackground),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isFullCard) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                FullCardSliderBackground(
                    fullCard = config.fullCardSlider,
                    fraction = state.fraction,
                    activeColor = palette.accent,
                    inactiveBaseColor = palette.labelColor,
                    cardCornerDp = config.cornerRadiusDp,
                    isVertical = false,
                    scale = compactPreviewScale,
                    onFractionChange = onFractionChange,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(
                        imageVector = streamIcon(state.kind, state.fraction),
                        contentDescription = "Mute ${state.kind.label}",
                        tint = if (animatedFraction >= 0.14f) onAccent else palette.accent,
                        modifier = Modifier
                            .size(iconSizeDp)
                            .clickable(onClick = onMuteTap),
                    )
                    if (config.showPercentage) {
                        Text(
                            text = "${state.percent}%",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = if (animatedFraction >= 0.84f) onAccent else palette.labelColor,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = streamIcon(state.kind, state.fraction),
                    contentDescription = "Mute ${state.kind.label}",
                    tint = palette.accent,
                    modifier = Modifier
                        .size(iconSizeDp)
                        .clickable(onClick = onMuteTap),
                )

                Spacer(modifier = Modifier.width(2.dp))

                if (config.sliderStyle != SliderStyle.PANEL_DEFAULT) {
                    CustomVolumeSliderTrack(
                        config = config,
                        fraction = state.fraction,
                        activeColor = palette.accent,
                        inactiveColor = palette.inactiveTrack,
                        isVertical = false,
                        scale = compactPreviewScale,
                        onFractionChange = onFractionChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .pointerInput(state.kind) {
                                detectTapGestures { offset ->
                                    val pad = 7.dp.toPx()
                                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                                    val x = (offset.x - pad).coerceIn(0f, usable)
                                    onFractionChange(x / usable)
                                }
                            }
                            .pointerInput(state.kind) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val pad = 7.dp.toPx()
                                    val usable = (size.width - pad * 2).coerceAtLeast(1f)
                                    val x = (change.position.x - pad).coerceIn(0f, usable)
                                    onFractionChange(x / usable)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cy = size.height / 2f
                            val pad = 7.dp.toPx()
                            val startX = pad
                            val endX = (size.width - pad).coerceAtLeast(startX + 1f)
                            val trackW = endX - startX
                            val thumbX = startX + (trackW * animatedFraction)
                            val strokeW = 2.4.dp.toPx()

                            drawLine(
                                color = palette.inactiveTrack,
                                start = Offset(startX, cy),
                                end = Offset(endX, cy),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = palette.accent,
                                start = Offset(startX, cy),
                                end = Offset(thumbX, cy),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = palette.accent,
                                radius = 6.dp.toPx(),
                                center = Offset(thumbX, cy),
                            )
                        }
                    }
                }

                if (config.showPercentage) {
                    Text(
                        text = "${state.percent}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = palette.labelColor,
                    )
                }
            }
        }

        if (showFooter) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(footerWidthDp)
                    .background(palette.footerBackground)
                    .clickable(onClick = onToggleExpanded)
                    .testTag("overlay_expand_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.Tune,
                    contentDescription = if (isExpanded) "Collapse volume streams" else "Expand volume streams",
                    tint = palette.footerIconTint,
                    modifier = Modifier.size(iconSizeDp),
                )
            }
        }
    }
}

/**
 * Miniature thumbnail for each volume panel style card.
 */
@Composable
fun VolumeStyleMiniGraphic(
    style: VolumeStyle,
    config: VolumePanelConfig,
    modifier: Modifier = Modifier,
) {
    val resolved = resolveOverlayColors(
        config = config,
        preferDarkSurfaceDefaults = ExpressiveTheme.colors.isDark,
    )
    val accent = resolved.sliderAccent
    val cardColor = resolved.cardBackground
    val footerColor = resolved.footerBackground
    val secondaryColor = resolved.secondaryOnCard
    val trackColor = resolved.inactiveTrack
    val iconColor = resolved.onCard
    val thumbHaloColor = resolved.thumbHalo

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ExpressiveTheme.colors.nestedElementSurface),
        contentAlignment = Alignment.Center,
    ) {
        when (style) {
            VolumeStyle.ANDROID_PIE -> {
                Canvas(modifier = Modifier.size(width = 48.dp, height = 74.dp)) {
                    val cardW = 24.dp.toPx()
                    val x = (size.width - cardW) / 2f
                    val ringerH = 18.dp.toPx()
                    val gap = 2.dp.toPx()
                    val mainY = 2.dp.toPx() + ringerH + gap
                    val mainH = size.height - mainY - 2.dp.toPx()
                    val footerH = 12.dp.toPx()

                    drawRoundRect(
                        color = cardColor,
                        topLeft = Offset(x, 2.dp.toPx()),
                        size = Size(cardW, ringerH),
                        cornerRadius = CornerRadius(5.dp.toPx()),
                    )
                    drawCircle(
                        color = accent,
                        radius = 2.8.dp.toPx(),
                        center = Offset(size.width / 2f, 2.dp.toPx() + ringerH / 2f),
                    )

                    drawRoundRect(
                        color = cardColor,
                        topLeft = Offset(x, mainY),
                        size = Size(cardW, mainH),
                        cornerRadius = CornerRadius(5.dp.toPx()),
                    )
                    drawRoundRect(
                        color = footerColor,
                        topLeft = Offset(x, mainY + mainH - footerH),
                        size = Size(cardW, footerH),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )

                    val cx = size.width / 2f
                    val trackTop = mainY + 6.dp.toPx()
                    val trackBottom = mainY + mainH - footerH - 10.dp.toPx()
                    val thumbY = trackTop + (trackBottom - trackTop) * 0.42f
                    drawLine(
                        color = trackColor,
                        start = Offset(cx, trackTop),
                        end = Offset(cx, trackBottom),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = accent,
                        start = Offset(cx, trackBottom),
                        end = Offset(cx, thumbY),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = accent,
                        radius = 3.dp.toPx(),
                        center = Offset(cx, thumbY),
                    )
                }
            }

            VolumeStyle.ANDROID_8 -> {
                Canvas(modifier = Modifier.size(width = 58.dp, height = 46.dp)) {
                    drawRoundRect(
                        color = cardColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )

                    val rowYs = listOf(11.dp.toPx(), 23.dp.toPx(), 35.dp.toPx())
                    val fractions = listOf(0.85f, 0.85f, 0.85f)
                    rowYs.forEachIndexed { idx, y ->
                        val iconX = 8.dp.toPx()
                        drawCircle(
                            color = iconColor,
                            radius = 2.4.dp.toPx(),
                            center = Offset(iconX, y),
                        )
                        val startX = 14.dp.toPx()
                        val endX = size.width - 8.dp.toPx()
                        val thumbX = startX + (endX - startX) * fractions[idx]
                        val lineColor = if (idx == 0) accent else secondaryColor
                        drawLine(
                            color = trackColor,
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(startX, y),
                            end = Offset(thumbX, y),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 2.6.dp.toPx(),
                            center = Offset(thumbX, y),
                        )
                    }
                }
            }

            VolumeStyle.ANDROID_6 -> {
                Canvas(modifier = Modifier.size(width = 58.dp, height = 24.dp)) {
                    drawRoundRect(
                        color = cardColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )

                    val cy = size.height / 2f
                    drawCircle(
                        color = iconColor,
                        radius = 2.6.dp.toPx(),
                        center = Offset(8.dp.toPx(), cy),
                    )
                    val startX = 14.dp.toPx()
                    val endX = size.width - 10.dp.toPx()
                    val thumbX = startX + (endX - startX) * 0.72f
                    drawLine(
                        color = trackColor,
                        start = Offset(startX, cy),
                        end = Offset(endX, cy),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = accent,
                        start = Offset(startX, cy),
                        end = Offset(thumbX, cy),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = thumbHaloColor,
                        radius = 5.4.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                    drawCircle(
                        color = accent,
                        radius = 2.6.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                    drawCircle(
                        color = iconColor,
                        radius = 1.4.dp.toPx(),
                        center = Offset(size.width - 5.dp.toPx(), cy),
                    )
                }
            }

            VolumeStyle.ANDROID_4_4 -> {
                Canvas(modifier = Modifier.size(width = 58.dp, height = 24.dp)) {
                    drawRoundRect(
                        color = cardColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )

                    val cy = size.height / 2f
                    drawCircle(
                        color = iconColor,
                        radius = 2.6.dp.toPx(),
                        center = Offset(8.dp.toPx(), cy),
                    )
                    val startX = 14.dp.toPx()
                    val endX = size.width - 6.dp.toPx()
                    val thumbX = startX + (endX - startX) * 0.78f
                    drawLine(
                        color = trackColor,
                        start = Offset(startX, cy),
                        end = Offset(endX, cy),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = accent,
                        start = Offset(startX, cy),
                        end = Offset(thumbX, cy),
                        strokeWidth = 2.dp.toPx(),
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.38f),
                        radius = 5.5.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                    drawCircle(
                        color = accent,
                        radius = 2.3.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                }
            }
        }
    }
}
