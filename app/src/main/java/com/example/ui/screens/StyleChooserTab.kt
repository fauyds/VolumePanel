package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioStreamKind
import com.example.model.EqualizerUiState
import com.example.model.LiveAudioSnapshot
import com.example.model.MediaPlaybackUiState
import com.example.model.VolumePanelConfig
import com.example.model.VolumeStyle
import com.example.ui.components.ExpressiveNestedActionPill
import com.example.ui.components.ExpressivePillButton
import com.example.ui.components.ExpressiveSingleCard
import com.example.ui.components.ExpressiveSwitchRow
import com.example.ui.components.VolumePanelOverlayView
import com.example.ui.components.VolumeStyleMiniGraphic
import com.example.ui.theme.ExpressiveTheme

@Composable
fun StyleChooserTab(
    config: VolumePanelConfig,
    snapshot: LiveAudioSnapshot,
    isAccessibilityEnabled: Boolean,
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
    onSetEqualizerPreampFraction: (Float) -> Unit = {},
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekToFraction: (Float) -> Unit,
    onOpenMediaSyncSettings: () -> Unit,
    onSelectStyle: (VolumeStyle) -> Unit,
    onToggleReplacement: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onTriggerOverlay: () -> Unit,
    onSetStreamFraction: (AudioStreamKind, Float) -> Unit,
    onToggleMute: (AudioStreamKind) -> Unit,
    onCycleRingerMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isLivePreviewExpanded by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. System Replacement Status Card
        item {
            ExpressiveSingleCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAccessibilityEnabled) {
                                        ExpressiveTheme.colors.buttonPrimary.copy(alpha = 0.16f)
                                    } else {
                                        ExpressiveTheme.colors.nestedElementSurface
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isAccessibilityEnabled) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.AccessibilityNew
                                },
                                contentDescription = null,
                                tint = if (isAccessibilityEnabled) {
                                    ExpressiveTheme.colors.buttonPrimary
                                } else {
                                    ExpressiveTheme.colors.textPrimary
                                },
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAccessibilityEnabled) {
                                    "System Overlay Active"
                                } else {
                                    "Enable System Replacement"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = ExpressiveTheme.colors.textPrimary,
                            )
                            Text(
                                text = if (isAccessibilityEnabled) {
                                    "Hardware volume keys now launch your custom panel in all apps."
                                } else {
                                    "Turn on VolumePanel in Accessibility Settings so hardware volume keys work in every app (Android 13+: allow restricted settings in App Info if greyed out)."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ExpressiveTheme.colors.textSecondary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                ExpressiveSwitchRow(
                    title = "Replace Volume Panel",
                    subtitle = "Intercept volume keys globally",
                    checked = config.isReplacementEnabled,
                    onCheckedChange = onToggleReplacement,
                    testTag = "replacement_toggle",
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpressivePillButton(
                        text = if (isAccessibilityEnabled) "Accessibility Settings" else "Grant Permission",
                        onClick = onOpenAccessibilitySettings,
                        icon = Icons.Rounded.AccessibilityNew,
                        isPrimary = !isAccessibilityEnabled,
                        modifier = Modifier.weight(1f),
                        testTag = "grant_accessibility_button",
                    )
                    ExpressivePillButton(
                        text = "Test Overlay",
                        onClick = onTriggerOverlay,
                        icon = Icons.Rounded.PlayArrow,
                        isPrimary = isAccessibilityEnabled,
                        modifier = Modifier.weight(1f),
                        testTag = "test_overlay_button",
                    )
                }
            }
        }

        // 2. Live Interactive Style Stage Card
        item {
            ExpressiveSingleCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = config.selectedStyle.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = ExpressiveTheme.colors.textPrimary,
                        )
                        Text(
                            text = config.selectedStyle.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ExpressiveTheme.colors.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    ExpressiveNestedActionPill(
                        text = if (isLivePreviewExpanded) "Collapse" else "Expand",
                        icon = if (isLivePreviewExpanded) {
                            Icons.Rounded.ExpandLess
                        } else {
                            Icons.Rounded.ExpandMore
                        },
                        onClick = { isLivePreviewExpanded = !isLivePreviewExpanded },
                        testTag = "live_preview_toggle_button",
                    )
                }

                AnimatedVisibility(
                    visible = isLivePreviewExpanded,
                    enter = expandVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ) + fadeIn(),
                    exit = shrinkVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ) + fadeOut(),
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Interactive preview stage inside nestedElementSurface
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp)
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
                                compactPreviewScale = 0.54f,
                            )
                        }
                    }
                }
            }
        }

        // 3. Style Header
        item {
            Text(
                text = "Available Styles",
                style = MaterialTheme.typography.titleMedium,
                color = ExpressiveTheme.colors.textPrimary,
                modifier = Modifier.padding(start = 6.dp, top = 2.dp),
            )
        }

        // 4. Style Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val styles = VolumeStyle.entries
                styles.forEachIndexed { index, style ->
                    StyleOptionCard(
                        style = style,
                        config = config,
                        selected = style == config.selectedStyle,
                        shape = com.example.ui.components.groupedCardShape(index, styles.size),
                        onClick = { onSelectStyle(style) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StyleOptionCard(
    style: VolumeStyle,
    config: VolumePanelConfig,
    selected: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) ExpressiveTheme.colors.buttonPrimary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "styleBorder",
    )

    Surface(
        modifier = modifier
            .clip(shape)
            .border(width = 2.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .testTag("style_card_${style.id}"),
        shape = shape,
        color = ExpressiveTheme.colors.cardSurface,
        contentColor = ExpressiveTheme.colors.textPrimary,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VolumeStyleMiniGraphic(
                style = style,
                config = config,
                modifier = Modifier.size(84.dp),
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ExpressiveTheme.colors.nestedElementSurface)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = style.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ExpressiveTheme.colors.textPrimary,
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.buttonPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected style",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = style.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = ExpressiveTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = style.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpressiveTheme.colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
