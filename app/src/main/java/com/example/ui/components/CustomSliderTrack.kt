package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Android12SliderConfig
import com.example.model.FullCardSliderConfig
import com.example.model.M3SliderConfig
import com.example.model.SliderStyle
import com.example.model.StraightSliderConfig
import com.example.model.VolumePanelConfig
import com.example.model.WavySliderConfig
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CustomVolumeSliderTrack(
    config: VolumePanelConfig,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    isVertical: Boolean,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
        label = "customSliderFraction",
    )

    val wavePhase = if (config.sliderStyle == SliderStyle.WAVY) {
        val transition = rememberInfiniteTransition(label = "wavySliderPhase")
        val speedMs = config.wavySlider.waveRippleSpeedMs.coerceIn(400, 3000)
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = speedMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wavePhaseAngle",
        )
        phase
    } else {
        0f
    }

    val edgePadDp = remember(config.sliderStyle, config.m3Slider, config.straightSlider, config.wavySlider, scale) {
        when (config.sliderStyle) {
            SliderStyle.M3 -> maxOf(4f, config.m3Slider.dragHandleWidthDp / 2f + 2f) * scale
            SliderStyle.STRAIGHT -> maxOf(4f, config.straightSlider.thumbRadiusDp) * scale
            SliderStyle.WAVY -> maxOf(4f, config.wavySlider.thumbRadiusDp) * scale
            SliderStyle.ANDROID_12, SliderStyle.PANEL_DEFAULT -> 2f * scale
            SliderStyle.FULL_CARD -> config.fullCardSlider.insetPaddingDp * scale
        }
    }

    val gestureModifier = if (isVertical) {
        modifier
            .pointerInput(config.sliderStyle, edgePadDp) {
                detectTapGestures { offset ->
                    val pad = edgePadDp.dp.toPx()
                    val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                    val y = (offset.y - pad).coerceIn(0f, usable)
                    onFractionChange(1f - y / usable)
                }
            }
            .pointerInput(config.sliderStyle, edgePadDp) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val pad = edgePadDp.dp.toPx()
                    val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                    val y = (change.position.y - pad).coerceIn(0f, usable)
                    onFractionChange(1f - y / usable)
                }
            }
    } else {
        modifier
            .pointerInput(config.sliderStyle, edgePadDp) {
                detectTapGestures { offset ->
                    val pad = edgePadDp.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val x = (offset.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
            .pointerInput(config.sliderStyle, edgePadDp) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = edgePadDp.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val x = (change.position.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
    }

    Box(modifier = gestureModifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = edgePadDp.dp.toPx()
            when (config.sliderStyle) {
                SliderStyle.M3 -> drawM3Slider(
                    m3 = config.m3Slider,
                    fraction = animatedFraction,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    isVertical = isVertical,
                    scale = scale,
                    pad = pad,
                )
                SliderStyle.STRAIGHT -> drawStraightSlider(
                    straight = config.straightSlider,
                    fraction = animatedFraction,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    isVertical = isVertical,
                    scale = scale,
                    pad = pad,
                )
                SliderStyle.WAVY -> drawWavySlider(
                    wavy = config.wavySlider,
                    fraction = animatedFraction,
                    phase = wavePhase,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    isVertical = isVertical,
                    scale = scale,
                    pad = pad,
                )
                SliderStyle.ANDROID_12 -> drawAndroid12PillSlider(
                    a12 = config.android12Slider,
                    fraction = animatedFraction,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    isVertical = isVertical,
                    scale = scale,
                    pad = pad,
                )
                SliderStyle.FULL_CARD -> drawFullCardSlider(
                    fullCard = config.fullCardSlider,
                    fraction = animatedFraction,
                    activeColor = activeColor,
                    inactiveBaseColor = inactiveColor,
                    isVertical = isVertical,
                    scale = scale,
                    containerCornerDp = config.cornerRadiusDp * scale,
                )
                SliderStyle.PANEL_DEFAULT -> Unit
            }
        }
    }
}

@Composable
fun FullCardSliderBackground(
    fullCard: FullCardSliderConfig,
    fraction: Float,
    activeColor: Color,
    inactiveBaseColor: Color,
    cardCornerDp: Float,
    isVertical: Boolean,
    scale: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
        label = "fullCardBgFraction",
    )

    val padDp = (fullCard.insetPaddingDp * scale)
    val gestureModifier = if (isVertical) {
        modifier
            .pointerInput(padDp) {
                detectTapGestures { offset ->
                    val pad = padDp.dp.toPx()
                    val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                    val y = (offset.y - pad).coerceIn(0f, usable)
                    onFractionChange(1f - y / usable)
                }
            }
            .pointerInput(padDp) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val pad = padDp.dp.toPx()
                    val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                    val y = (change.position.y - pad).coerceIn(0f, usable)
                    onFractionChange(1f - y / usable)
                }
            }
    } else {
        modifier
            .pointerInput(padDp) {
                detectTapGestures { offset ->
                    val pad = padDp.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val x = (offset.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
            .pointerInput(padDp) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = padDp.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val x = (change.position.x - pad).coerceIn(0f, usable)
                    onFractionChange(x / usable)
                }
            }
    }

    Canvas(modifier = gestureModifier) {
        drawFullCardSlider(
            fullCard = fullCard,
            fraction = animatedFraction,
            activeColor = activeColor,
            inactiveBaseColor = inactiveBaseColor,
            isVertical = isVertical,
            scale = scale,
            containerCornerDp = cardCornerDp,
        )
    }
}

fun contrastForegroundOn(fillColor: Color): Color =
    if (fillColor.luminance() > 0.45f) Color(0xFF1A1C1E) else Color.White

@Composable
fun SliderStyleInteractivePreview(
    config: VolumePanelConfig,
    previewFraction: Float,
    onPreviewFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val resolved = com.example.ui.theme.resolveOverlayColors(
        config = config,
        preferDarkSurfaceDefaults = false,
    )
    val accent = resolved.sliderAccent
    val inactive = if (ExpressiveTheme.colors.isDark) {
        Color.White.copy(alpha = 0.22f)
    } else {
        Color.Black.copy(alpha = 0.16f)
    }

    if (config.sliderStyle == SliderStyle.FULL_CARD) {
        val cornerDp = config.cornerRadiusDp.coerceAtLeast(12f)
        val onAccent = contrastForegroundOn(accent)
        val onCard = resolved.onCard
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(cornerDp.dp))
                .background(resolved.cardBackground),
            contentAlignment = Alignment.Center,
        ) {
            FullCardSliderBackground(
                fullCard = config.fullCardSlider,
                fraction = previewFraction,
                activeColor = accent,
                inactiveBaseColor = onCard,
                cardCornerDp = cornerDp,
                isVertical = false,
                scale = 1f,
                onFractionChange = onPreviewFractionChange,
                modifier = Modifier.fillMaxSize(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (previewFraction >= 0.14f) onAccent else onCard,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Media",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (previewFraction >= 0.28f) onAccent else onCard,
                    )
                }
                Text(
                    text = "${(previewFraction * 100f).roundToInt()}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = if (previewFraction >= 0.86f) onAccent else onCard,
                )
            }
        }
        return
    }

    val effectiveConfig = if (config.sliderStyle == SliderStyle.PANEL_DEFAULT) {
        config.copy(sliderStyle = SliderStyle.STRAIGHT)
    } else {
        config
    }
    val previewHeightDp = when (effectiveConfig.sliderStyle) {
        SliderStyle.M3 -> maxOf(44f, effectiveConfig.m3Slider.dragHandleHeightDp + 6f)
        SliderStyle.ANDROID_12 -> maxOf(44f, effectiveConfig.android12Slider.inactiveTrackThicknessDp + 6f)
        else -> 44f
    }

    CustomVolumeSliderTrack(
        config = effectiveConfig,
        fraction = previewFraction,
        activeColor = accent,
        inactiveColor = inactive,
        isVertical = false,
        scale = 1f,
        onFractionChange = onPreviewFractionChange,
        modifier = modifier
            .fillMaxWidth()
            .height(previewHeightDp.dp),
    )
}

private fun DrawScope.drawM3Slider(
    m3: M3SliderConfig,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    isVertical: Boolean,
    scale: Float,
    pad: Float,
) {
    val activeThick = (m3.activeTrackThicknessDp * scale).dp.toPx()
    val inactiveThick = (m3.inactiveTrackThicknessDp * scale).dp.toPx()
    val outerR = (m3.outerCornerRadiusDp * scale).dp.toPx()
    val innerR = (m3.innerCornerRadiusDp * scale).dp.toPx()
    val handleW = (m3.dragHandleWidthDp * scale).dp.toPx()
    val gap = (m3.handleTrackGapDp * scale).dp.toPx()

    if (!isVertical) {
        val cy = size.height / 2f
        val startX = pad
        val endX = (size.width - pad).coerceAtLeast(startX + 1f)
        val thumbX = startX + (endX - startX) * fraction
        val clampedActiveH = activeThick.coerceAtMost(size.height)
        val clampedInactiveH = inactiveThick.coerceAtMost(size.height)
        val clampedHandleH = (m3.dragHandleHeightDp * scale).dp.toPx().coerceAtMost(size.height)

        val activeRight = (thumbX - handleW / 2f - gap).coerceAtMost(endX)
        if (activeRight > startX + 1f) {
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(startX, cy - clampedActiveH / 2f, activeRight, cy + clampedActiveH / 2f),
                        topLeft = CornerRadius(outerR),
                        bottomLeft = CornerRadius(outerR),
                        topRight = CornerRadius(innerR),
                        bottomRight = CornerRadius(innerR),
                    ),
                )
            }
            drawPath(path, color = activeColor)
        }

        val inactiveLeft = (thumbX + handleW / 2f + gap).coerceAtLeast(startX)
        if (endX > inactiveLeft + 1f) {
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(inactiveLeft, cy - clampedInactiveH / 2f, endX, cy + clampedInactiveH / 2f),
                        topLeft = CornerRadius(innerR),
                        bottomLeft = CornerRadius(innerR),
                        topRight = CornerRadius(outerR),
                        bottomRight = CornerRadius(outerR),
                    ),
                )
            }
            drawPath(path, color = inactiveColor)

            if (m3.showEndStopIndicator && (endX - inactiveLeft) > clampedInactiveH * 0.55f) {
                val inset = (clampedInactiveH / 2f).coerceIn(3f, 8f * scale * density)
                drawCircle(
                    color = activeColor.copy(alpha = 0.72f),
                    radius = (2.2f * scale).coerceAtLeast(1.5f).dp.toPx(),
                    center = Offset(endX - inset, cy),
                )
            }
        }

        drawRoundRect(
            color = activeColor,
            topLeft = Offset(thumbX - handleW / 2f, cy - clampedHandleH / 2f),
            size = Size(handleW, clampedHandleH),
            cornerRadius = CornerRadius(handleW / 2f),
        )
    } else {
        val cx = size.width / 2f
        val topY = pad
        val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
        val thumbY = bottomY - (bottomY - topY) * fraction
        val clampedActiveW = activeThick.coerceAtMost(size.width)
        val clampedInactiveW = inactiveThick.coerceAtMost(size.width)
        val clampedHandleW = (m3.dragHandleHeightDp * scale).dp.toPx().coerceAtMost(size.width)

        val activeTop = (thumbY + handleW / 2f + gap).coerceAtLeast(topY)
        if (bottomY > activeTop + 1f) {
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(cx - clampedActiveW / 2f, activeTop, cx + clampedActiveW / 2f, bottomY),
                        topLeft = CornerRadius(innerR),
                        topRight = CornerRadius(innerR),
                        bottomLeft = CornerRadius(outerR),
                        bottomRight = CornerRadius(outerR),
                    ),
                )
            }
            drawPath(path, color = activeColor)
        }

        val inactiveBottom = (thumbY - handleW / 2f - gap).coerceAtMost(bottomY)
        if (inactiveBottom > topY + 1f) {
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(cx - clampedInactiveW / 2f, topY, cx + clampedInactiveW / 2f, inactiveBottom),
                        topLeft = CornerRadius(outerR),
                        topRight = CornerRadius(outerR),
                        bottomLeft = CornerRadius(innerR),
                        bottomRight = CornerRadius(innerR),
                    ),
                )
            }
            drawPath(path, color = inactiveColor)

            if (m3.showEndStopIndicator && (inactiveBottom - topY) > clampedInactiveW * 0.55f) {
                val inset = (clampedInactiveW / 2f).coerceIn(3f, 8f * scale * density)
                drawCircle(
                    color = activeColor.copy(alpha = 0.72f),
                    radius = (2.2f * scale).coerceAtLeast(1.5f).dp.toPx(),
                    center = Offset(cx, topY + inset),
                )
            }
        }

        drawRoundRect(
            color = activeColor,
            topLeft = Offset(cx - clampedHandleW / 2f, thumbY - handleW / 2f),
            size = Size(clampedHandleW, handleW),
            cornerRadius = CornerRadius(handleW / 2f),
        )
    }
}

private fun DrawScope.drawStraightSlider(
    straight: StraightSliderConfig,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    isVertical: Boolean,
    scale: Float,
    pad: Float,
) {
    val activeThick = (straight.activeTrackThicknessDp * scale).coerceAtLeast(1.2f).dp.toPx()
    val inactiveThick = (straight.inactiveTrackThicknessDp * scale).coerceAtLeast(1.0f).dp.toPx()
    val cornerR = (straight.cornerRadiusDp * scale).dp.toPx()
    val thumbR = (straight.thumbRadiusDp * scale).coerceAtLeast(2.5f).dp.toPx()

    if (!isVertical) {
        val cy = size.height / 2f
        val startX = pad
        val endX = (size.width - pad).coerceAtLeast(startX + 1f)
        val thumbX = startX + (endX - startX) * fraction

        drawRoundRect(
            color = inactiveColor,
            topLeft = Offset(startX, cy - inactiveThick / 2f),
            size = Size(endX - startX, inactiveThick),
            cornerRadius = CornerRadius(min(cornerR, inactiveThick / 2f)),
        )
        if (thumbX > startX + 0.5f) {
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(startX, cy - activeThick / 2f),
                size = Size(thumbX - startX, activeThick),
                cornerRadius = CornerRadius(min(cornerR, activeThick / 2f)),
            )
        }
        drawCircle(
            color = activeColor,
            radius = thumbR,
            center = Offset(thumbX, cy),
        )
    } else {
        val cx = size.width / 2f
        val topY = pad
        val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
        val thumbY = bottomY - (bottomY - topY) * fraction

        drawRoundRect(
            color = inactiveColor,
            topLeft = Offset(cx - inactiveThick / 2f, topY),
            size = Size(inactiveThick, bottomY - topY),
            cornerRadius = CornerRadius(min(cornerR, inactiveThick / 2f)),
        )
        if (bottomY > thumbY + 0.5f) {
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(cx - activeThick / 2f, thumbY),
                size = Size(activeThick, bottomY - thumbY),
                cornerRadius = CornerRadius(min(cornerR, activeThick / 2f)),
            )
        }
        drawCircle(
            color = activeColor,
            radius = thumbR,
            center = Offset(cx, thumbY),
        )
    }
}

private fun DrawScope.drawWavySlider(
    wavy: WavySliderConfig,
    fraction: Float,
    phase: Float,
    activeColor: Color,
    inactiveColor: Color,
    isVertical: Boolean,
    scale: Float,
    pad: Float,
) {
    val activeThick = (wavy.activeTrackThicknessDp * scale).coerceAtLeast(1.2f).dp.toPx()
    val inactiveThick = (wavy.inactiveTrackThicknessDp * scale).coerceAtLeast(1.0f).dp.toPx()
    val cornerR = (wavy.cornerRadiusDp * scale).dp.toPx()
    val ampMax = (wavy.waveAmplitudeDp * scale).dp.toPx()
    val wavelength = (wavy.wavelengthDp * scale).coerceAtLeast(8f).dp.toPx()
    val thumbR = (wavy.thumbRadiusDp * scale).coerceAtLeast(2.5f).dp.toPx()

    if (!isVertical) {
        val cy = size.height / 2f
        val startX = pad
        val endX = (size.width - pad).coerceAtLeast(startX + 1f)
        val thumbX = startX + (endX - startX) * fraction
        val clampedAmp = ampMax.coerceAtMost((size.height - activeThick) / 2f)

        if (endX > thumbX + 0.5f) {
            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(thumbX, cy - inactiveThick / 2f),
                size = Size(endX - thumbX, inactiveThick),
                cornerRadius = CornerRadius(min(cornerR, inactiveThick / 2f)),
            )
        }

        val activeLen = thumbX - startX
        if (activeLen > 1f) {
            val path = Path()
            val stepPx = 2.5f
            val count = (activeLen / stepPx).toInt().coerceAtLeast(2)
            for (i in 0..count) {
                val t = i.toFloat() / count.toFloat()
                val x = startX + activeLen * t
                val edgeTaper = min(1f, min(t * 6f, (1f - t) * 6f))
                val angle = (x - startX) / wavelength * (2f * PI.toFloat()) - phase
                val y = cy + sin(angle) * clampedAmp * edgeTaper
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(
                    width = activeThick,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        drawCircle(
            color = activeColor,
            radius = thumbR,
            center = Offset(thumbX, cy),
        )
    } else {
        val cx = size.width / 2f
        val topY = pad
        val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
        val thumbY = bottomY - (bottomY - topY) * fraction
        val clampedAmp = ampMax.coerceAtMost((size.width - activeThick) / 2f)

        if (thumbY > topY + 0.5f) {
            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(cx - inactiveThick / 2f, topY),
                size = Size(inactiveThick, thumbY - topY),
                cornerRadius = CornerRadius(min(cornerR, inactiveThick / 2f)),
            )
        }

        val activeLen = bottomY - thumbY
        if (activeLen > 1f) {
            val path = Path()
            val stepPx = 2.5f
            val count = (activeLen / stepPx).toInt().coerceAtLeast(2)
            for (i in 0..count) {
                val t = i.toFloat() / count.toFloat()
                val y = bottomY - activeLen * t
                val edgeTaper = min(1f, min(t * 6f, (1f - t) * 6f))
                val angle = (bottomY - y) / wavelength * (2f * PI.toFloat()) - phase
                val x = cx + sin(angle) * clampedAmp * edgeTaper
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(
                    width = activeThick,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        drawCircle(
            color = activeColor,
            radius = thumbR,
            center = Offset(cx, thumbY),
        )
    }
}

private fun DrawScope.drawAndroid12PillSlider(
    a12: Android12SliderConfig,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    isVertical: Boolean,
    scale: Float,
    pad: Float,
) {
    val pillThick = (a12.inactiveTrackThicknessDp * scale).dp.toPx()
    val cornerR = (a12.cornerRadiusDp * scale).dp.toPx()

    if (!isVertical) {
        val cy = size.height / 2f
        val startX = pad
        val endX = (size.width - pad).coerceAtLeast(startX + 1f)
        val clampedH = pillThick.coerceAtMost(size.height)
        val clampedR = min(cornerR, clampedH / 2f)
        val pillRect = Rect(startX, cy - clampedH / 2f, endX, cy + clampedH / 2f)
        val pillPath = Path().apply {
            addRoundRect(RoundRect(pillRect, CornerRadius(clampedR)))
        }

        drawPath(pillPath, color = inactiveColor)

        val fillW = (endX - startX) * fraction
        if (fillW > 1f) {
            clipPath(pillPath) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(startX, cy - clampedH / 2f),
                    size = Size(fillW, clampedH),
                    cornerRadius = CornerRadius(clampedR),
                )
            }
        }
    } else {
        val cx = size.width / 2f
        val topY = pad
        val bottomY = (size.height - pad).coerceAtLeast(topY + 1f)
        val clampedW = pillThick.coerceAtMost(size.width)
        val clampedR = min(cornerR, clampedW / 2f)
        val pillRect = Rect(cx - clampedW / 2f, topY, cx + clampedW / 2f, bottomY)
        val pillPath = Path().apply {
            addRoundRect(RoundRect(pillRect, CornerRadius(clampedR)))
        }

        drawPath(pillPath, color = inactiveColor)

        val fillH = (bottomY - topY) * fraction
        if (fillH > 1f) {
            clipPath(pillPath) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(cx - clampedW / 2f, bottomY - fillH),
                    size = Size(clampedW, fillH),
                    cornerRadius = CornerRadius(clampedR),
                )
            }
        }
    }
}

private fun DrawScope.drawFullCardSlider(
    fullCard: FullCardSliderConfig,
    fraction: Float,
    activeColor: Color,
    inactiveBaseColor: Color,
    isVertical: Boolean,
    scale: Float,
    containerCornerDp: Float,
) {
    val inset = (fullCard.insetPaddingDp * scale).dp.toPx()
    val left = inset
    val top = inset
    val right = (size.width - inset).coerceAtLeast(left + 1f)
    val bottom = (size.height - inset).coerceAtLeast(top + 1f)
    val width = right - left
    val height = bottom - top

    val outerR = if (fullCard.insetPaddingDp > 0.5f) {
        maxOf((fullCard.fillCornerRadiusDp * scale).dp.toPx(), (containerCornerDp * 0.65f).dp.toPx())
    } else {
        0f
    }
    val innerR = (fullCard.fillCornerRadiusDp * scale).dp.toPx()
    val containerPath = Path().apply {
        addRoundRect(RoundRect(Rect(left, top, right, bottom), CornerRadius(outerR)))
    }

    if (fullCard.inactiveTrackOpacity > 0.005f) {
        drawPath(
            path = containerPath,
            color = inactiveBaseColor.copy(alpha = fullCard.inactiveTrackOpacity.coerceIn(0f, 0.45f)),
        )
    }

    val clampedFraction = fraction.coerceIn(0f, 1f)
    if (clampedFraction <= 0.004f) return

    clipPath(containerPath) {
        if (!isVertical) {
            val fillW = (width * clampedFraction).coerceAtMost(width)
            if (fillW > 0.5f) {
                val fillPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(left, top, left + fillW, bottom),
                            topLeft = CornerRadius(outerR),
                            bottomLeft = CornerRadius(outerR),
                            topRight = CornerRadius(innerR),
                            bottomRight = CornerRadius(innerR),
                        ),
                    )
                }
                drawPath(path = fillPath, color = activeColor)
            }
        } else {
            val fillH = (height * clampedFraction).coerceAtMost(height)
            if (fillH > 0.5f) {
                val fillPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(left, bottom - fillH, right, bottom),
                            topLeft = CornerRadius(innerR),
                            topRight = CornerRadius(innerR),
                            bottomLeft = CornerRadius(outerR),
                            bottomRight = CornerRadius(outerR),
                        ),
                    )
                }
                drawPath(path = fillPath, color = activeColor)
            }
        }
    }
}
