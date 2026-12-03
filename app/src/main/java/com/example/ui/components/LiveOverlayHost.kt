package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.model.AudioStreamKind
import com.example.model.EqualizerUiState
import com.example.model.LiveAudioSnapshot
import com.example.model.MediaPlaybackUiState
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.VolumePanelConfig

/**
 * Renders the real-time interactive volume overlay directly inside the app window when testing
 * or using hardware volume keys inside VolCraft. Mirrors the exact placement, dim, and style
 * used by VolumePanelAccessibilityService.
 */
@Composable
fun LiveInAppOverlayHost(
    visible: Boolean,
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isExpanded: Boolean,
    isEqualizerExpanded: Boolean,
    isMediaPlaybackExpanded: Boolean,
    equalizerState: EqualizerUiState,
    mediaPlaybackState: MediaPlaybackUiState,
    onDismiss: () -> Unit,
    onToggleExpanded: () -> Unit,
    onToggleEqualizerExpanded: () -> Unit,
    onToggleMediaPlaybackExpanded: () -> Unit,
    onToggleEqualizerEnabled: () -> Unit,
    onSelectEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBandFraction: (Int, Float) -> Unit,
    onSetEqualizerPreampFraction: (Float) -> Unit = {},
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimAlpha by animateFloatAsState(
        targetValue = if (visible) config.backdropDimAlpha else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "inAppDim",
    )

    if (visible || dimAlpha > 0.01f) {
        val style = config.selectedStyle
        val horizontalGap = (style.horizontalScreenGapDp ?: 14f).dp

        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha))
                .then(
                    if (visible) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures { onDismiss() }
                        }
                    } else {
                        Modifier
                    },
                )
                .then(if (style.edgeToEdgeTop) Modifier else Modifier.statusBarsPadding()),
        ) {
            val topPadding = if (style.pinnedToVeryTop) {
                0.dp
            } else {
                (maxHeight * config.verticalOffsetFraction * 0.55f)
                    .coerceIn(16.dp, (maxHeight - 240.dp).coerceAtLeast(16.dp))
            }

            val alignment = when {
                style.horizontalScreenGapDp != null -> Alignment.TopCenter
                config.orientation == PanelOrientation.HORIZONTAL -> Alignment.TopCenter
                config.panelEdge == PanelEdge.LEFT -> Alignment.TopStart
                else -> Alignment.TopEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalGap)
                    .padding(top = topPadding),
                contentAlignment = alignment,
            ) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ),
                    exit = fadeOut() + scaleOut(targetScale = 0.92f),
                ) {
                    VolumePanelOverlayView(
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
                    )
                }
            }
        }
    }
}
