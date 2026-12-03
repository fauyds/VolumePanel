package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqualizerBandState
import com.example.model.EqualizerUiState
import com.example.model.MediaPlaybackUiState
import com.example.model.StreamVolumeState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ResolvedOverlayColors
import kotlinx.coroutines.delay

@Composable
fun EqualizerOverlayCard(
    eqState: EqualizerUiState,
    colors: ResolvedOverlayColors,
    cornerDp: Dp,
    compactPreviewScale: Float,
    shadowElevation: Dp = 8.dp,
    borderStroke: BorderStroke? = null,
    widthDp: Dp? = null,
    compactPresetHeader: Boolean = false,
    tallSliders: Boolean = !compactPresetHeader,
    onToggleEnabled: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onSetBandFraction: (Int, Float) -> Unit,
    onSetPreampFraction: (Float) -> Unit = {},
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onAccent = contrastForegroundOn(colors.sliderAccent)
    val pad = (12f * compactPreviewScale).dp
    val sliderHeight = when {
        tallSliders -> (136f * compactPreviewScale).dp
        compactPresetHeader -> (96f * compactPreviewScale).dp
        else -> (96f * compactPreviewScale).dp
    }

    Surface(
        modifier = modifier
            .then(if (widthDp != null) Modifier.width(widthDp) else Modifier.fillMaxWidth())
            .testTag("overlay_equalizer_card"),
        shape = RoundedCornerShape(cornerDp),
        color = colors.cardBackground,
        border = borderStroke,
        shadowElevation = shadowElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            verticalArrangement = Arrangement.spacedBy((8f * compactPreviewScale).dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((6f * compactPreviewScale).dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = null,
                        tint = colors.sliderAccent,
                        modifier = Modifier.size((17f * compactPreviewScale).dp),
                    )
                    Text(
                        text = "Equalizer",
                        fontSize = (12f * compactPreviewScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onCard,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((5f * compactPreviewScale).dp),
                ) {
                    val isBoostActive = eqState.isEnabled && eqState.preampGainMb > 0
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isBoostActive) {
                                    colors.sliderAccent.copy(alpha = 0.16f)
                                } else {
                                    colors.inactiveTrack.copy(alpha = 0.65f)
                                },
                            )
                            .padding(
                                horizontal = (5f * compactPreviewScale).dp,
                                vertical = (1.5f * compactPreviewScale).dp,
                            )
                            .testTag("overlay_eq_preamp_badge"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = eqState.preampDbLabel,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = if (isBoostActive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = (8.8f * compactPreviewScale).sp,
                            color = if (isBoostActive) colors.sliderAccent else colors.secondaryOnCard,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (eqState.isEnabled) colors.sliderAccent else colors.inactiveTrack,
                            )
                            .clickable {
                                onUserInteraction()
                                onToggleEnabled()
                            }
                            .padding(
                                horizontal = (5f * compactPreviewScale).dp,
                                vertical = (1.5f * compactPreviewScale).dp,
                            )
                            .testTag("overlay_eq_power_toggle"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (eqState.isEnabled) "ON" else "OFF",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (9.5f * compactPreviewScale).sp,
                            color = if (eqState.isEnabled) onAccent else colors.secondaryOnCard,
                        )
                    }
                }
            }

            if (eqState.presets.isNotEmpty()) {
                if (compactPresetHeader) {
                    val nextIndex = if (eqState.selectedPresetIndex < 0) {
                        0
                    } else {
                        (eqState.selectedPresetIndex + 1) % eqState.presets.size
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (34f * compactPreviewScale).dp)
                            .clip(CircleShape)
                            .background(colors.inactiveTrack.copy(alpha = 0.55f))
                            .clickable {
                                onUserInteraction()
                                onSelectPreset(nextIndex)
                            }
                            .padding(
                                horizontal = (10f * compactPreviewScale).dp,
                                vertical = (7f * compactPreviewScale).dp,
                            )
                            .semantics {
                                contentDescription = "Cycle equalizer preset: ${eqState.selectedPresetLabel}"
                            }
                            .testTag("overlay_eq_preset_cycle"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = eqState.selectedPresetLabel,
                            fontSize = (10.5f * compactPreviewScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onCard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((5f * compactPreviewScale).dp),
                    ) {
                        eqState.presets.take(5).forEachIndexed { idx, presetName ->
                            val selected = idx == eqState.selectedPresetIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = (32f * compactPreviewScale).dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) colors.sliderAccent else colors.inactiveTrack.copy(alpha = 0.7f),
                                    )
                                    .clickable {
                                        onUserInteraction()
                                        onSelectPreset(idx)
                                    }
                                    .padding(
                                        horizontal = (4f * compactPreviewScale).dp,
                                        vertical = (7f * compactPreviewScale).dp,
                                    )
                                    .testTag("overlay_eq_preset_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = presetName,
                                    fontSize = (9.5f * compactPreviewScale).sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) onAccent else colors.secondaryOnCard,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            val bandCount = eqState.bands.size.coerceAtLeast(1)
            val sliderSpacing = (if (bandCount >= 8) 2f else 4f) * compactPreviewScale

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sliderHeight)
                    .alpha(if (eqState.isEnabled) 1f else 0.45f),
                horizontalArrangement = Arrangement.spacedBy(sliderSpacing.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                EqualizerVerticalPreampSlider(
                    fraction = eqState.preampFraction,
                    dbLabel = eqState.preampDbLabel,
                    isBoostActive = eqState.isEnabled && eqState.preampGainMb > 0,
                    totalBands = bandCount,
                    activeColor = colors.sliderAccent,
                    inactiveColor = colors.inactiveTrack,
                    labelColor = colors.secondaryOnCard,
                    scale = compactPreviewScale,
                    onFractionChange = { f ->
                        onUserInteraction()
                        onSetPreampFraction(f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("overlay_eq_preamp_slider"),
                )

                eqState.bands.forEach { band ->
                    EqualizerBandSlider(
                        band = band,
                        totalBands = bandCount,
                        activeColor = colors.sliderAccent,
                        inactiveColor = colors.inactiveTrack,
                        labelColor = colors.secondaryOnCard,
                        scale = compactPreviewScale,
                        onFractionChange = { f ->
                            onUserInteraction()
                            onSetBandFraction(band.bandIndex, f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("overlay_eq_band_${band.bandIndex}"),
                    )
                }
            }
        }
    }
}

private fun bandLabelFontSizeSp(totalBands: Int, scale: Float): Float = when {
    totalBands >= 9 -> 6.6f * scale
    totalBands >= 7 -> 7.4f * scale
    totalBands == 6 -> 8.0f * scale
    else -> 8.5f * scale
}

@Composable
private fun EqualizerBandSlider(
    band: EqualizerBandState,
    totalBands: Int,
    activeColor: Color,
    inactiveColor: Color,
    labelColor: Color,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clamped = band.fraction.coerceIn(0f, 1f)
    var dragFraction by remember(band.bandIndex) { mutableStateOf<Float?>(null) }
    val targetFraction = dragFraction ?: clamped
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "eqBandFraction_${band.bandIndex}",
    )
    val drawFraction = if (dragFraction != null) targetFraction else animatedFraction
    val displayLabel = remember(band.label, totalBands) {
        if (totalBands >= 7) band.label.removeSuffix("Hz") else band.label
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(band.bandIndex, scale) {
                    detectTapGestures { offset ->
                        val pad = (6f * scale).dp.toPx()
                        val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                        val y = (offset.y - pad).coerceIn(0f, usable)
                        onFractionChange(1f - y / usable)
                    }
                }
                .pointerInput(band.bandIndex, scale) {
                    detectVerticalDragGestures(
                        onDragStart = { startOffset ->
                            val pad = (6f * scale).dp.toPx()
                            val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                            val y = (startOffset.y - pad).coerceIn(0f, usable)
                            val updated = (1f - y / usable).coerceIn(0f, 1f)
                            dragFraction = updated
                            onFractionChange(updated)
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val pad = (6f * scale).dp.toPx()
                            val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                            val y = (change.position.y - pad).coerceIn(0f, usable)
                            val updated = (1f - y / usable).coerceIn(0f, 1f)
                            dragFraction = updated
                            onFractionChange(updated)
                        },
                        onDragEnd = { dragFraction = null },
                        onDragCancel = { dragFraction = null },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val pad = (6f * scale).dp.toPx()
                val topY = pad
                val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
                val midY = (topY + bottomY) / 2f
                val thumbY = bottomY - (bottomY - topY) * drawFraction
                val trackW = (3f * scale).coerceAtLeast(1.8f).dp.toPx()
                val thumbRadius = (if (totalBands >= 8) 4.1f else 4.8f)
                    .let { (it * scale).coerceAtLeast(2.8f).dp.toPx() }

                // 0 dB center reference tick
                drawLine(
                    color = inactiveColor,
                    start = Offset(cx - (4.5f * scale).dp.toPx(), midY),
                    end = Offset(cx + (4.5f * scale).dp.toPx(), midY),
                    strokeWidth = (1.2f * scale).coerceAtLeast(1f).dp.toPx(),
                    cap = StrokeCap.Round,
                )

                drawLine(
                    color = inactiveColor,
                    start = Offset(cx, topY),
                    end = Offset(cx, bottomY),
                    strokeWidth = trackW,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = activeColor,
                    start = Offset(cx, bottomY),
                    end = Offset(cx, thumbY),
                    strokeWidth = trackW,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = activeColor,
                    radius = thumbRadius,
                    center = Offset(cx, thumbY),
                )
            }
        }

        Spacer(modifier = Modifier.height((0.5f * scale).dp))

        Text(
            text = displayLabel,
            fontFamily = JetBrainsMonoFamily,
            fontSize = bandLabelFontSizeSp(totalBands, scale).sp,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun EqualizerVerticalPreampSlider(
    fraction: Float,
    dbLabel: String,
    isBoostActive: Boolean,
    totalBands: Int,
    activeColor: Color,
    inactiveColor: Color,
    labelColor: Color,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clamped = fraction.coerceIn(0f, 1f)
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val targetFraction = dragFraction ?: clamped
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "eqPreampVerticalFraction",
    )
    val drawFraction = if (dragFraction != null) targetFraction else animatedFraction

    Column(
        modifier = modifier
            .semantics {
                contentDescription = "Preamp sound booster $dbLabel"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(scale) {
                    detectTapGestures { offset ->
                        val pad = (6f * scale).dp.toPx()
                        val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                        val y = (offset.y - pad).coerceIn(0f, usable)
                        onFractionChange((1f - y / usable).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(scale) {
                    detectVerticalDragGestures(
                        onDragStart = { startOffset ->
                            val pad = (6f * scale).dp.toPx()
                            val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                            val y = (startOffset.y - pad).coerceIn(0f, usable)
                            val updated = (1f - y / usable).coerceIn(0f, 1f)
                            dragFraction = updated
                            onFractionChange(updated)
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val pad = (6f * scale).dp.toPx()
                            val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                            val y = (change.position.y - pad).coerceIn(0f, usable)
                            val updated = (1f - y / usable).coerceIn(0f, 1f)
                            dragFraction = updated
                            onFractionChange(updated)
                        },
                        onDragEnd = { dragFraction = null },
                        onDragCancel = { dragFraction = null },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val pad = (6f * scale).dp.toPx()
                val topY = pad
                val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
                val thumbY = bottomY - (bottomY - topY) * drawFraction
                val trackW = (3.2f * scale).coerceAtLeast(1.8f).dp.toPx()
                val thumbRadius = (if (totalBands >= 8) 4.3f else 5.0f)
                    .let { (it * scale).coerceAtLeast(2.9f).dp.toPx() }

                drawLine(
                    color = inactiveColor,
                    start = Offset(cx, topY),
                    end = Offset(cx, bottomY),
                    strokeWidth = trackW,
                    cap = StrokeCap.Round,
                )
                if (drawFraction > 0.001f) {
                    drawLine(
                        color = activeColor,
                        start = Offset(cx, bottomY),
                        end = Offset(cx, thumbY),
                        strokeWidth = trackW,
                        cap = StrokeCap.Round,
                    )
                }
                if (isBoostActive) {
                    drawCircle(
                        color = activeColor.copy(alpha = 0.22f),
                        radius = thumbRadius * 1.65f,
                        center = Offset(cx, thumbY),
                    )
                }
                drawCircle(
                    color = activeColor,
                    radius = thumbRadius,
                    center = Offset(cx, thumbY),
                )
            }
        }

        Spacer(modifier = Modifier.height((0.5f * scale).dp))

        Text(
            text = "Pre",
            fontFamily = JetBrainsMonoFamily,
            fontSize = bandLabelFontSizeSp(totalBands, scale).sp,
            fontWeight = if (isBoostActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isBoostActive) activeColor else labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
fun MediaPlaybackOverlayCard(
    mediaState: MediaPlaybackUiState,
    mediaStreamState: StreamVolumeState,
    colors: ResolvedOverlayColors,
    cornerDp: Dp,
    compactPreviewScale: Float,
    shadowElevation: Dp = 8.dp,
    borderStroke: BorderStroke? = null,
    widthDp: Dp? = null,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekToFraction: (Float) -> Unit = {},
    onOpenSyncSettings: () -> Unit = {},
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onAccent = contrastForegroundOn(colors.sliderAccent)
    val pad = (12f * compactPreviewScale).dp

    var nowElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(
        mediaState.isPlaying,
        mediaState.positionMs,
        mediaState.lastPositionUpdateElapsedMs,
        mediaState.durationMs,
        dragFraction,
    ) {
        nowElapsedMs = SystemClock.elapsedRealtime()
        while (mediaState.isPlaying && mediaState.durationMs > 0L && dragFraction == null) {
            delay(500L)
            nowElapsedMs = SystemClock.elapsedRealtime()
        }
    }

    val hasDuration = mediaState.durationMs > 0L
    val liveFraction = if (hasDuration) mediaState.progressFraction(nowElapsedMs) else 0f
    val displayedFraction = dragFraction ?: liveFraction
    val currentPosMs = when {
        !hasDuration -> null
        dragFraction != null -> (mediaState.durationMs * dragFraction!!).toLong().coerceIn(0L, mediaState.durationMs)
        else -> mediaState.effectivePositionMs(nowElapsedMs)
    }

    val titleText = mediaState.trackTitle ?: if (mediaState.isPlaying) "Playing Media" else "Media Playback"
    val subtitleText = mediaState.artistName ?: "${mediaState.activeOutputLabel} • ${mediaStreamState.percent}%"

    Surface(
        modifier = modifier
            .then(if (widthDp != null) Modifier.width(widthDp) else Modifier.fillMaxWidth())
            .testTag("overlay_media_playback_card"),
        shape = RoundedCornerShape(cornerDp),
        color = colors.cardBackground,
        border = borderStroke,
        shadowElevation = shadowElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            verticalArrangement = Arrangement.spacedBy((8f * compactPreviewScale).dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((8f * compactPreviewScale).dp),
            ) {
                Box(
                    modifier = Modifier
                        .size((28f * compactPreviewScale).dp)
                        .clip(CircleShape)
                        .background(colors.sliderAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Album,
                        contentDescription = null,
                        tint = colors.sliderAccent,
                        modifier = Modifier.size((17f * compactPreviewScale).dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        fontSize = (12f * compactPreviewScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onCard,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitleText,
                        fontSize = (10f * compactPreviewScale).sp,
                        color = colors.secondaryOnCard,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (!mediaState.hasNotificationAccess) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.inactiveTrack.copy(alpha = 0.8f))
                            .clickable {
                                onUserInteraction()
                                onOpenSyncSettings()
                            }
                            .padding(
                                horizontal = (5f * compactPreviewScale).dp,
                                vertical = (1.5f * compactPreviewScale).dp,
                            )
                            .semantics { contentDescription = "Enable media session sync" }
                            .testTag("overlay_media_sync_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Sync",
                            fontSize = (9f * compactPreviewScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.sliderAccent,
                            maxLines = 1,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy((2f * compactPreviewScale).dp),
            ) {
                MediaSeekbar(
                    fraction = displayedFraction,
                    isDragging = dragFraction != null,
                    hasDuration = hasDuration,
                    activeColor = colors.sliderAccent,
                    inactiveColor = colors.inactiveTrack,
                    scale = compactPreviewScale,
                    onScrubStart = {
                        onUserInteraction()
                    },
                    onScrubChange = { nextFraction ->
                        dragFraction = nextFraction
                        onUserInteraction()
                    },
                    onScrubFinish = { finalFraction ->
                        dragFraction = null
                        onUserInteraction()
                        onSeekToFraction(finalFraction)
                    },
                    onScrubCancel = {
                        dragFraction = null
                    },
                    onTapFraction = { tappedFraction ->
                        onUserInteraction()
                        onSeekToFraction(tappedFraction)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("overlay_media_seekbar"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentPosMs?.let(::formatDurationMs) ?: "--:--",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = (8.5f * compactPreviewScale).sp,
                        color = colors.secondaryOnCard,
                        maxLines = 1,
                    )
                    Text(
                        text = if (hasDuration) formatDurationMs(mediaState.durationMs) else "--:--",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = (8.5f * compactPreviewScale).sp,
                        color = colors.secondaryOnCard,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((8f * compactPreviewScale).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((36f * compactPreviewScale).dp)
                        .clip(CircleShape)
                        .background(colors.inactiveTrack.copy(alpha = 0.65f))
                        .clickable {
                            onUserInteraction()
                            onPrevious()
                        }
                        .testTag("overlay_media_prev"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = colors.onCard,
                        modifier = Modifier.size((20f * compactPreviewScale).dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .height((38f * compactPreviewScale).dp)
                        .clip(CircleShape)
                        .background(colors.sliderAccent)
                        .clickable {
                            onUserInteraction()
                            onPlayPause()
                        }
                        .testTag("overlay_media_play_pause"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (mediaState.isPlaying) "Pause media" else "Play media",
                        tint = onAccent,
                        modifier = Modifier.size((22f * compactPreviewScale).dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((36f * compactPreviewScale).dp)
                        .clip(CircleShape)
                        .background(colors.inactiveTrack.copy(alpha = 0.65f))
                        .clickable {
                            onUserInteraction()
                            onNext()
                        }
                        .testTag("overlay_media_next"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = colors.onCard,
                        modifier = Modifier.size((20f * compactPreviewScale).dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaSeekbar(
    fraction: Float,
    isDragging: Boolean,
    hasDuration: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    scale: Float,
    onScrubStart: () -> Unit,
    onScrubChange: (Float) -> Unit,
    onScrubFinish: (Float) -> Unit,
    onScrubCancel: () -> Unit,
    onTapFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clamped = fraction.coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "mediaSeekFraction",
    )
    val drawFraction = if (isDragging) clamped else animatedFraction

    var lastDraggedFraction by remember { mutableStateOf(clamped) }

    Box(
        modifier = modifier
            .height((22f * scale).coerceAtLeast(16f).dp)
            .semantics { contentDescription = "Seek media playback position" }
            .pointerInput(scale) {
                detectTapGestures { offset ->
                    val padPx = (6f * scale).dp.toPx()
                    val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                    val tapped = ((offset.x - padPx) / usable).coerceIn(0f, 1f)
                    onTapFraction(tapped)
                }
            }
            .pointerInput(scale) {
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        val padPx = (6f * scale).dp.toPx()
                        val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                        val startFraction = ((startOffset.x - padPx) / usable).coerceIn(0f, 1f)
                        lastDraggedFraction = startFraction
                        onScrubStart()
                        onScrubChange(startFraction)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val padPx = (6f * scale).dp.toPx()
                        val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                        val updated = ((change.position.x - padPx) / usable).coerceIn(0f, 1f)
                        lastDraggedFraction = updated
                        onScrubChange(updated)
                    },
                    onDragEnd = {
                        onScrubFinish(lastDraggedFraction)
                    },
                    onDragCancel = {
                        onScrubCancel()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val padPx = (6f * scale).dp.toPx()
            val startX = padPx
            val endX = (size.width - padPx).coerceAtLeast(startX + 1f)
            val thumbX = startX + (endX - startX) * drawFraction
            val trackW = (3f * scale).coerceAtLeast(1.8f).dp.toPx()
            val thumbRadius = ((if (isDragging) 6.2f else 5.0f) * scale).coerceAtLeast(3.4f).dp.toPx()

            drawLine(
                color = inactiveColor,
                start = Offset(startX, cy),
                end = Offset(endX, cy),
                strokeWidth = trackW,
                cap = StrokeCap.Round,
            )

            if (hasDuration || isDragging || drawFraction > 0f) {
                drawLine(
                    color = activeColor,
                    start = Offset(startX, cy),
                    end = Offset(thumbX, cy),
                    strokeWidth = trackW,
                    cap = StrokeCap.Round,
                )
            }

            if (isDragging) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.22f),
                    radius = (10f * scale).coerceAtLeast(6f).dp.toPx(),
                    center = Offset(thumbX, cy),
                )
            }

            drawCircle(
                color = if (hasDuration || isDragging) activeColor else activeColor.copy(alpha = 0.72f),
                radius = thumbRadius,
                center = Offset(thumbX, cy),
            )
        }
    }
}

fun formatDurationMs(ms: Long): String {
    if (ms < 0L) return "--:--"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
