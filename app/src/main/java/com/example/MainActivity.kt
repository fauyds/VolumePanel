package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LiveInAppOverlayHost
import com.example.ui.screens.AboutTab
import com.example.ui.screens.StyleChooserTab
import com.example.ui.screens.StyleFineTuningTab
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.VolCraftTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VolCraftTheme {
                VolCraftRoot(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        viewModel.stopHardwareVolumeHold()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            viewModel.stopHardwareVolumeHold()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (viewModel.handleHardwareVolumeKeyDown(keyCode, event?.repeatCount ?: 0)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val isCanceled = ((event?.flags ?: 0) and KeyEvent.FLAG_CANCELED) != 0
        if (viewModel.handleHardwareVolumeKeyUp(keyCode, isCanceled)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}

@Composable
private fun VolCraftRoot(
    viewModel: MainViewModel,
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val snapshot by viewModel.audioSnapshot.collectAsStateWithLifecycle()
    val equalizerState by viewModel.equalizerState.collectAsStateWithLifecycle()
    val mediaPlaybackState by viewModel.mediaPlaybackState.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val inAppOverlayVisible by viewModel.inAppOverlayVisible.collectAsStateWithLifecycle()
    val inAppOverlayExpanded by viewModel.inAppOverlayExpanded.collectAsStateWithLifecycle()
    val inAppOverlayEqualizerExpanded by viewModel.inAppOverlayEqualizerExpanded.collectAsStateWithLifecycle()
    val inAppOverlayMediaPlaybackExpanded by viewModel.inAppOverlayMediaPlaybackExpanded.collectAsStateWithLifecycle()
    val previewExpanded by viewModel.previewExpanded.collectAsStateWithLifecycle()
    val previewEqualizerExpanded by viewModel.previewEqualizerExpanded.collectAsStateWithLifecycle()
    val previewMediaPlaybackExpanded by viewModel.previewMediaPlaybackExpanded.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.STYLES) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAccessibilityStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = selectedTab != AppTab.STYLES) {
        selectedTab = AppTab.STYLES
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ExpressiveTheme.colors.appBackground),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    NavigationRail(
                        containerColor = ExpressiveTheme.colors.cardSurface,
                        contentColor = ExpressiveTheme.colors.textPrimary,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = ExpressiveTheme.colors.textPrimary,
                                    indicatorColor = ExpressiveTheme.colors.buttonPrimary,
                                    unselectedIconColor = ExpressiveTheme.colors.textSecondary,
                                    unselectedTextColor = ExpressiveTheme.colors.textSecondary,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        VolCraftTopBar()
                        TabContentArea(
                            selectedTab = selectedTab,
                            isWideScreen = true,
                            viewModel = viewModel,
                            config = config,
                            snapshot = snapshot,
                            equalizerState = equalizerState,
                            mediaPlaybackState = mediaPlaybackState,
                            isAccessibilityEnabled = isAccessibilityEnabled,
                            previewExpanded = previewExpanded,
                            previewEqualizerExpanded = previewEqualizerExpanded,
                            previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = ExpressiveTheme.colors.appBackground,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        VolCraftTopBar(
                            modifier = Modifier.statusBarsPadding(),
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = ExpressiveTheme.colors.cardSurface,
                            contentColor = ExpressiveTheme.colors.textPrimary,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = ExpressiveTheme.colors.textPrimary,
                                        indicatorColor = ExpressiveTheme.colors.buttonPrimary,
                                        unselectedIconColor = ExpressiveTheme.colors.textSecondary,
                                        unselectedTextColor = ExpressiveTheme.colors.textSecondary,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        TabContentArea(
                            selectedTab = selectedTab,
                            isWideScreen = false,
                            viewModel = viewModel,
                            config = config,
                            snapshot = snapshot,
                            equalizerState = equalizerState,
                            mediaPlaybackState = mediaPlaybackState,
                            isAccessibilityEnabled = isAccessibilityEnabled,
                            previewExpanded = previewExpanded,
                            previewEqualizerExpanded = previewEqualizerExpanded,
                            previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize(),
                        )
                    }
                }
            }
        }

        // Real-time interactive overlay host rendered at exact configured edge/position
        LiveInAppOverlayHost(
            visible = inAppOverlayVisible,
            config = config,
            snapshot = snapshot,
            isExpanded = inAppOverlayExpanded,
            isEqualizerExpanded = inAppOverlayEqualizerExpanded,
            isMediaPlaybackExpanded = inAppOverlayMediaPlaybackExpanded,
            equalizerState = equalizerState,
            mediaPlaybackState = mediaPlaybackState,
            onDismiss = { viewModel.dismissInAppOverlay() },
            onToggleExpanded = { viewModel.toggleInAppOverlayExpanded() },
            onToggleEqualizerExpanded = { viewModel.toggleInAppOverlayEqualizerExpanded() },
            onToggleMediaPlaybackExpanded = { viewModel.toggleInAppOverlayMediaPlaybackExpanded() },
            onToggleEqualizerEnabled = {
                viewModel.onOverlayInteraction()
                viewModel.toggleEqualizerEnabled()
            },
            onSelectEqualizerPreset = { idx ->
                viewModel.onOverlayInteraction()
                viewModel.selectEqualizerPreset(idx)
            },
            onSetEqualizerBandFraction = { bandIdx, fraction ->
                viewModel.onOverlayInteraction()
                viewModel.setEqualizerBandFraction(bandIdx, fraction)
            },
            onSetEqualizerPreampFraction = { fraction ->
                viewModel.onOverlayInteraction()
                viewModel.setEqualizerPreampFraction(fraction)
            },
            onMediaPrevious = {
                viewModel.onOverlayInteraction()
                viewModel.dispatchMediaPrevious()
            },
            onMediaPlayPause = {
                viewModel.onOverlayInteraction()
                viewModel.dispatchMediaPlayPause()
            },
            onMediaNext = {
                viewModel.onOverlayInteraction()
                viewModel.dispatchMediaNext()
            },
            onMediaSeekToFraction = { fraction ->
                viewModel.onOverlayInteraction()
                viewModel.seekMediaToFraction(fraction)
            },
            onOpenMediaSyncSettings = {
                viewModel.openMediaSyncSettings()
            },
            onSetStreamFraction = { kind, f ->
                viewModel.onOverlayInteraction()
                viewModel.setStreamFraction(kind, f)
            },
            onToggleMute = { kind ->
                viewModel.onOverlayInteraction()
                viewModel.toggleMuteStream(kind)
            },
            onCycleRingerMode = {
                viewModel.onOverlayInteraction()
                viewModel.cycleRingerMode()
            },
            onUserInteraction = { viewModel.onOverlayInteraction() },
        )
    }
}

@Composable
private fun VolCraftTopBar(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "VolumePanel",
            style = MaterialTheme.typography.headlineSmall,
            color = ExpressiveTheme.colors.textPrimary,
        )
        Text(
            text = "Custom Volume Overlay",
            style = MaterialTheme.typography.bodyMedium,
            color = ExpressiveTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun TabContentArea(
    selectedTab: AppTab,
    isWideScreen: Boolean,
    viewModel: MainViewModel,
    config: com.example.model.VolumePanelConfig,
    snapshot: com.example.model.LiveAudioSnapshot,
    equalizerState: com.example.model.EqualizerUiState,
    mediaPlaybackState: com.example.model.MediaPlaybackUiState,
    isAccessibilityEnabled: Boolean,
    previewExpanded: Boolean,
    previewEqualizerExpanded: Boolean,
    previewMediaPlaybackExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    when (selectedTab) {
        AppTab.STYLES -> {
            StyleChooserTab(
                config = config,
                snapshot = snapshot,
                isAccessibilityEnabled = isAccessibilityEnabled,
                previewExpanded = previewExpanded,
                previewEqualizerExpanded = previewEqualizerExpanded,
                previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                equalizerState = equalizerState,
                mediaPlaybackState = mediaPlaybackState,
                onTogglePreviewExpanded = { viewModel.togglePreviewExpanded() },
                onTogglePreviewEqualizerExpanded = { viewModel.togglePreviewEqualizerExpanded() },
                onTogglePreviewMediaPlaybackExpanded = { viewModel.togglePreviewMediaPlaybackExpanded() },
                onToggleEqualizerEnabled = { viewModel.toggleEqualizerEnabled() },
                onSelectEqualizerPreset = { viewModel.selectEqualizerPreset(it) },
                onSetEqualizerBandFraction = { bandIdx, fraction ->
                    viewModel.setEqualizerBandFraction(bandIdx, fraction)
                },
                onSetEqualizerPreampFraction = { fraction ->
                    viewModel.setEqualizerPreampFraction(fraction)
                },
                onMediaPrevious = { viewModel.dispatchMediaPrevious() },
                onMediaPlayPause = { viewModel.dispatchMediaPlayPause() },
                onMediaNext = { viewModel.dispatchMediaNext() },
                onMediaSeekToFraction = { viewModel.seekMediaToFraction(it) },
                onOpenMediaSyncSettings = { viewModel.openMediaSyncSettings() },
                onSelectStyle = { viewModel.selectStyle(it) },
                onToggleReplacement = { viewModel.setReplacementEnabled(it) },
                onOpenAccessibilitySettings = { viewModel.openAccessibilitySettings() },
                onTriggerOverlay = { viewModel.triggerInAppOverlay() },
                onSetStreamFraction = { kind, fraction -> viewModel.setStreamFraction(kind, fraction) },
                onToggleMute = { viewModel.toggleMuteStream(it) },
                onCycleRingerMode = { viewModel.cycleRingerMode() },
                modifier = modifier,
            )
        }
        AppTab.FINE_TUNE -> {
            StyleFineTuningTab(
                config = config,
                snapshot = snapshot,
                previewExpanded = previewExpanded,
                previewEqualizerExpanded = previewEqualizerExpanded,
                previewMediaPlaybackExpanded = previewMediaPlaybackExpanded,
                equalizerState = equalizerState,
                mediaPlaybackState = mediaPlaybackState,
                isWideLayout = isWideScreen,
                onTogglePreviewExpanded = { viewModel.togglePreviewExpanded() },
                onTogglePreviewEqualizerExpanded = { viewModel.togglePreviewEqualizerExpanded() },
                onTogglePreviewMediaPlaybackExpanded = { viewModel.togglePreviewMediaPlaybackExpanded() },
                onToggleEqualizerEnabled = { viewModel.toggleEqualizerEnabled() },
                onSelectEqualizerPreset = { viewModel.selectEqualizerPreset(it) },
                onSetEqualizerBandFraction = { bandIdx, fraction ->
                    viewModel.setEqualizerBandFraction(bandIdx, fraction)
                },
                onSetEqualizerPreampFraction = { fraction ->
                    viewModel.setEqualizerPreampFraction(fraction)
                },
                onMediaPrevious = { viewModel.dispatchMediaPrevious() },
                onMediaPlayPause = { viewModel.dispatchMediaPlayPause() },
                onMediaNext = { viewModel.dispatchMediaNext() },
                onMediaSeekToFraction = { viewModel.seekMediaToFraction(it) },
                onOpenMediaSyncSettings = { viewModel.openMediaSyncSettings() },
                onSetPanelEdge = { viewModel.setPanelEdge(it) },
                onSetOrientation = { viewModel.setOrientation(it) },
                onSetVerticalOffset = { viewModel.setVerticalOffsetFraction(it) },
                onSetCornerRadius = { viewModel.setCornerRadiusDp(it) },
                onSetThickness = { viewModel.setPanelThicknessDp(it) },
                onSetLength = { viewModel.setPanelLengthDp(it) },
                onSetOpacity = { viewModel.setPanelOpacity(it) },
                onSetBackdropDim = { viewModel.setBackdropDimAlpha(it) },
                onSetShowPercentage = { viewModel.setShowPercentage(it) },
                onSetShowStreamLabel = { viewModel.setShowStreamLabel(it) },
                onSetAutoDismissMs = { viewModel.setAutoDismissMs(it) },
                onSetDefaultKeyStream = { viewModel.setDefaultKeyStream(it) },
                onSetHapticFeedback = { viewModel.setHapticFeedback(it) },
                onSetExpandableStreams = { viewModel.setExpandableStreams(it) },
                onSetShowRingerModeButton = { viewModel.setShowRingerModeButton(it) },
                onSetShowEqualizerButton = { viewModel.setShowEqualizerButton(it) },
                onSetShowMediaPlaybackButton = { viewModel.setShowMediaPlaybackButton(it) },
                onSetHoldToChangeVolume = { viewModel.setHoldToChangeVolume(it) },
                onSetSquareButtons = { viewModel.setSquareButtons(it) },
                onSetHorizontalPieFullCardBottomButtons = { viewModel.setHorizontalPieFullCardBottomButtons(it) },
                onSetPieBottomExtraToolCards = { viewModel.setPieBottomExtraToolCards(it) },
                onSetEqualizerBandCount = { viewModel.setEqualizerBandCount(it) },
                onSetSliderStyle = { viewModel.setSliderStyle(it) },
                onUpdateM3Slider = { viewModel.updateM3SliderConfig(it) },
                onUpdateStraightSlider = { viewModel.updateStraightSliderConfig(it) },
                onUpdateWavySlider = { viewModel.updateWavySliderConfig(it) },
                onUpdateAndroid12Slider = { viewModel.updateAndroid12SliderConfig(it) },
                onUpdateFullCardSlider = { viewModel.updateFullCardSliderConfig(it) },
                onResetSliderDefaults = { viewModel.resetSliderStyleDefaults(it) },
                onSetStreamFraction = { kind, fraction -> viewModel.setStreamFraction(kind, fraction) },
                onToggleMute = { viewModel.toggleMuteStream(it) },
                onCycleRingerMode = { viewModel.cycleRingerMode() },
                onResetDefaults = { viewModel.resetFineTuningToStyleDefaults() },
                onTriggerOverlay = { viewModel.triggerInAppOverlay() },
                modifier = modifier,
            )
        }
        AppTab.ABOUT -> {
            AboutTab(modifier = modifier)
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.STYLES -> if (selected) Icons.Rounded.Palette else Icons.Outlined.Palette
    AppTab.FINE_TUNE -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
    AppTab.ABOUT -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}
