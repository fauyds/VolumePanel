package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Build
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.R
import com.example.data.AudioPanelExtrasController
import com.example.data.SystemAudioController
import com.example.data.VolumePreferencesRepository
import com.example.model.AudioStreamKind
import com.example.model.LiveAudioSnapshot
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.VolumePanelConfig
import com.example.ui.components.VolumePanelOverlayView
import com.example.ui.theme.VolCraftTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class VolumePanelAccessibilityService :
    AccessibilityService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    companion object {
        private const val TAG = "VolCraftA11yService"
        val isServiceConnected = MutableStateFlow(false)
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var windowManager: WindowManager
    private lateinit var repository: VolumePreferencesRepository
    private lateinit var audioController: SystemAudioController
    private lateinit var extrasController: AudioPanelExtrasController

    private val configState = MutableStateFlow(VolumePanelConfig())
    private val snapshotState = MutableStateFlow(LiveAudioSnapshot())
    private val isExpandedState = MutableStateFlow(false)
    private val isEqualizerExpandedState = MutableStateFlow(false)
    private val isMediaPlaybackExpandedState = MutableStateFlow(false)
    private val isVisibleState = MutableStateFlow(false)

    private var overlayView: View? = null
    private var overlayComposeView: ComposeView? = null
    private var dismissJob: Job? = null
    private var mediaRefreshJob: Job? = null
    private var isReceiverRegistered = false
    private lateinit var volumeKeyRepeater: HardwareVolumeKeyRepeater

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val currentConfig = configState.value
            val previousActive = snapshotState.value.activeStream
            snapshotState.value = audioController.readSnapshot(
                preferredStream = previousActive,
                defaultKeyStream = currentConfig.defaultKeyStream,
            )
            extrasController.refreshMediaPlaybackState()
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        if (lifecycleRegistry.currentState == Lifecycle.State.INITIALIZED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        repository = VolumePreferencesRepository(applicationContext)
        audioController = SystemAudioController(applicationContext)
        extrasController = AudioPanelExtrasController.acquire(applicationContext)
        snapshotState.value = audioController.readSnapshot()
        extrasController.refreshMediaPlaybackState()
        volumeKeyRepeater = HardwareVolumeKeyRepeater(
            scope = serviceScope,
            initialDelayMs = ViewConfiguration.getLongPressTimeout().toLong().coerceIn(300L, 450L),
            isReplacementEnabled = { configState.value.isReplacementEnabled },
            isHoldToChangeEnabled = { configState.value.holdToChangeVolume },
            onStepDirection = { direction -> stepVolumeForKey(direction) },
        )

        serviceScope.launch {
            repository.configFlow.collect { config ->
                configState.value = config
                extrasController.setEqualizerBandCount(config.equalizerBandCount)
                if (!config.isReplacementEnabled || !config.holdToChangeVolume) {
                    volumeKeyRepeater.stopHold()
                }
                if (overlayView != null) {
                    updateWindowLayoutParams(config)
                }
            }
        }

        registerVolumeReceiver()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        ensureLifecycleResumed()
        isServiceConnected.value = true

        runCatching {
            val info = serviceInfo ?: AccessibilityServiceInfo()
            info.eventTypes = info.eventTypes or AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            info.notificationTimeout = 50L
            serviceInfo = info
        }.onFailure { error ->
            Log.w(TAG, "Failed to update AccessibilityServiceInfo", error)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Key events are handled directly via onKeyEvent
    }

    override fun onInterrupt() {
        volumeKeyRepeater.stopHold()
        hideOverlayImmediate()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceConnected.value = false
        volumeKeyRepeater.stopHold()
        hideOverlayImmediate()
        return super.onUnbind(intent)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (volumeKeyRepeater.onKeyEvent(event)) {
            return true
        }
        return super.onKeyEvent(event)
    }

    private fun stepVolumeForKey(direction: Int) {
        val config = configState.value
        val targetStream = if (isVisibleState.value) {
            snapshotState.value.activeStream
        } else {
            audioController.resolveTargetStream(config.defaultKeyStream)
        }
        snapshotState.value = audioController.adjustStreamByStep(
            kind = targetStream,
            direction = direction,
            hapticFeedback = config.hapticFeedback,
        )
        showOrRefreshOverlay()
    }

    private fun ensureLifecycleResumed() {
        when (lifecycleRegistry.currentState) {
            Lifecycle.State.INITIALIZED -> {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
            }
            Lifecycle.State.CREATED -> {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
            }
            Lifecycle.State.STARTED -> {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
            }
            else -> Unit
        }
    }

    private fun showOrRefreshOverlay() {
        ensureLifecycleResumed()
        extrasController.refreshMediaPlaybackState()
        isVisibleState.value = true
        if (overlayView == null) {
            attachOverlayView()
        }
        scheduleAutoDismiss()
    }

    private fun scheduleAutoDismiss() {
        dismissJob?.cancel()
        dismissJob = serviceScope.launch {
            delay(configState.value.autoDismissMs)
            isVisibleState.value = false
            isExpandedState.value = false
            isEqualizerExpandedState.value = false
            isMediaPlaybackExpandedState.value = false
            delay(200L)
            if (!isVisibleState.value) {
                detachOverlayView()
            }
        }
    }

    private fun scheduleDelayedMediaRefresh() {
        mediaRefreshJob?.cancel()
        mediaRefreshJob = serviceScope.launch {
            delay(220L)
            extrasController.refreshMediaPlaybackState()
            delay(430L)
            extrasController.refreshMediaPlaybackState()
            delay(850L)
            extrasController.refreshMediaPlaybackState()
        }
    }

    private fun hideOverlayImmediate() {
        volumeKeyRepeater.stopHold()
        dismissJob?.cancel()
        isVisibleState.value = false
        isExpandedState.value = false
        isEqualizerExpandedState.value = false
        isMediaPlaybackExpandedState.value = false
        detachOverlayView()
    }

    private fun attachOverlayView() {
        if (overlayView != null) return

        val themedContext = ContextThemeWrapper(this, R.style.Theme_MyApplication)
        val container = OverlayWidthExpandingFrameLayout(
            context = themedContext,
            maxAvailableWidthPx = ::maxOverlayWidthPx,
        ).apply {
            setViewTreeLifecycleOwner(this@VolumePanelAccessibilityService)
            setViewTreeViewModelStoreOwner(this@VolumePanelAccessibilityService)
            setViewTreeSavedStateRegistryOwner(this@VolumePanelAccessibilityService)
            setOnTouchListener { _: View, motionEvent: MotionEvent ->
                if (motionEvent.action == MotionEvent.ACTION_OUTSIDE) {
                    hideOverlayImmediate()
                    true
                } else {
                    false
                }
            }
        }
        val composeView = ComposeView(themedContext).apply {
            clipChildren = false
            clipToPadding = false
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(this@VolumePanelAccessibilityService)
            setViewTreeViewModelStoreOwner(this@VolumePanelAccessibilityService)
            setViewTreeSavedStateRegistryOwner(this@VolumePanelAccessibilityService)

            setContent {
                val config by configState.collectAsState()
                val snapshot by snapshotState.collectAsState()
                val isExpanded by isExpandedState.collectAsState()
                val isEqualizerExpanded by isEqualizerExpandedState.collectAsState()
                val isMediaPlaybackExpanded by isMediaPlaybackExpandedState.collectAsState()
                val eqState by extrasController.equalizerState.collectAsState()
                val mediaState by extrasController.mediaPlaybackState.collectAsState()
                val visible by isVisibleState.collectAsState()

                val animatedAlpha by animateFloatAsState(
                    targetValue = if (visible) 1f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "a11yOverlayAlpha",
                )
                val animatedScale by animateFloatAsState(
                    targetValue = if (visible) 1f else 0.94f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "a11yOverlayScale",
                )

                VolCraftTheme {
                    val style = config.selectedStyle
                    val gapDp = style.horizontalScreenGapDp
                    val containerModifier = when {
                        gapDp != null && style.pinnedToVeryTop -> {
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = gapDp.dp,
                                    end = gapDp.dp,
                                    top = 0.dp,
                                    bottom = 24.dp,
                                )
                        }
                        gapDp != null -> {
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = gapDp.dp,
                                    end = gapDp.dp,
                                    top = 16.dp,
                                    bottom = 24.dp,
                                )
                        }
                        else -> {
                            Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 16.dp,
                                bottom = 24.dp,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = animatedAlpha
                                scaleX = animatedScale
                                scaleY = animatedScale
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            }
                            .then(containerModifier),
                    ) {
                        VolumePanelOverlayView(
                            config = config,
                            snapshot = snapshot,
                            isExpanded = isExpanded,
                            onToggleExpanded = {
                                isExpandedState.value = !isExpandedState.value
                                scheduleAutoDismiss()
                            },
                            onSetStreamFraction = { kind: AudioStreamKind, fraction: Float ->
                                snapshotState.value = audioController.setStreamFraction(
                                    kind = kind,
                                    fraction = fraction,
                                    hapticFeedback = config.hapticFeedback,
                                    activeStream = snapshotState.value.activeStream,
                                )
                                scheduleAutoDismiss()
                            },
                            onToggleMute = { kind: AudioStreamKind ->
                                snapshotState.value = audioController.toggleMuteStream(
                                    kind = kind,
                                    hapticFeedback = config.hapticFeedback,
                                    activeStream = snapshotState.value.activeStream,
                                )
                                scheduleAutoDismiss()
                            },
                            onCycleRingerMode = {
                                snapshotState.value = audioController.cycleRingerMode(
                                    hapticFeedback = config.hapticFeedback,
                                    activeStream = snapshotState.value.activeStream,
                                )
                                scheduleAutoDismiss()
                            },
                            isEqualizerExpanded = isEqualizerExpanded,
                            isMediaPlaybackExpanded = isMediaPlaybackExpanded,
                            equalizerState = eqState,
                            mediaPlaybackState = mediaState,
                            onToggleEqualizerExpanded = {
                                val next = !isEqualizerExpandedState.value
                                isEqualizerExpandedState.value = next
                                if (next) {
                                    isMediaPlaybackExpandedState.value = false
                                }
                                scheduleAutoDismiss()
                            },
                            onToggleMediaPlaybackExpanded = {
                                val next = !isMediaPlaybackExpandedState.value
                                isMediaPlaybackExpandedState.value = next
                                if (next) {
                                    isEqualizerExpandedState.value = false
                                }
                                extrasController.refreshMediaPlaybackState()
                                scheduleAutoDismiss()
                            },
                            onToggleEqualizerEnabled = {
                                extrasController.toggleEqualizerEnabled(config.hapticFeedback)
                                scheduleAutoDismiss()
                            },
                            onSelectEqualizerPreset = { presetIndex ->
                                extrasController.selectEqualizerPreset(
                                    presetIndex = presetIndex,
                                    hapticFeedback = config.hapticFeedback,
                                )
                                scheduleAutoDismiss()
                            },
                            onSetEqualizerBandFraction = { bandIndex, fraction ->
                                extrasController.setEqualizerBandFraction(
                                    bandIndex = bandIndex,
                                    fraction = fraction,
                                    hapticFeedback = config.hapticFeedback,
                                )
                                scheduleAutoDismiss()
                            },
                            onSetEqualizerPreampFraction = { fraction ->
                                extrasController.setEqualizerPreampFraction(
                                    fraction = fraction,
                                    hapticFeedback = config.hapticFeedback,
                                )
                                scheduleAutoDismiss()
                            },
                            onMediaPrevious = {
                                extrasController.dispatchMediaPrevious(config.hapticFeedback)
                                scheduleDelayedMediaRefresh()
                                scheduleAutoDismiss()
                            },
                            onMediaPlayPause = {
                                extrasController.dispatchMediaPlayPause(config.hapticFeedback)
                                scheduleDelayedMediaRefresh()
                                scheduleAutoDismiss()
                            },
                            onMediaNext = {
                                extrasController.dispatchMediaNext(config.hapticFeedback)
                                scheduleDelayedMediaRefresh()
                                scheduleAutoDismiss()
                            },
                            onMediaSeekToFraction = { fraction ->
                                extrasController.seekToFraction(fraction, config.hapticFeedback)
                                scheduleDelayedMediaRefresh()
                                scheduleAutoDismiss()
                            },
                            onOpenMediaSyncSettings = {
                                extrasController.openNotificationListenerSettings()
                                hideOverlayImmediate()
                            },
                            onUserInteraction = { scheduleAutoDismiss() },
                        )
                    }
                }
            }
        }

        container.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        val params = createLayoutParams(configState.value)
        runCatching {
            windowManager.addView(container, params)
            overlayView = container
            overlayComposeView = composeView
        }.onFailure { error ->
            Log.e(TAG, "Unable to attach accessibility volume overlay window", error)
        }
    }

    private fun maxOverlayWidthPx(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = windowManager.currentWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.statusBars(),
            )
            (metrics.bounds.width() - insets.left - insets.right).coerceAtLeast(0)
        } else {
            resources.displayMetrics.widthPixels
        }
    }

    private fun updateWindowLayoutParams(config: VolumePanelConfig) {
        val view = overlayView ?: return
        val params = createLayoutParams(config)
        runCatching {
            windowManager.updateViewLayout(view, params)
        }.onFailure { error ->
            Log.w(TAG, "Unable to update accessibility volume overlay layout", error)
        }
    }

    private fun detachOverlayView() {
        val view = overlayView ?: return
        val composeView = overlayComposeView
        overlayView = null
        overlayComposeView = null
        runCatching {
            composeView?.disposeComposition()
            windowManager.removeViewImmediate(view)
        }.onFailure { error ->
            Log.w(TAG, "Unable to detach accessibility volume overlay window", error)
        }
    }

    private fun getStatusBarHeightPx(): Int {
        val resId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resId > 0) {
            resources.getDimensionPixelSize(resId)
        } else {
            (24f * resources.displayMetrics.density).toInt()
        }
    }

    private fun createLayoutParams(config: VolumePanelConfig): WindowManager.LayoutParams {
        val metrics = resources.displayMetrics
        val style = config.selectedStyle
        val gapDp = style.horizontalScreenGapDp
        val marginPx = (14f * metrics.density).toInt()
        val shadowPadPx = (16f * metrics.density).toInt()

        val yOffsetPx = when {
            style.edgeToEdgeTop -> 0
            style.pinnedToVeryTop -> getStatusBarHeightPx()
            else -> ((metrics.heightPixels * config.verticalOffsetFraction * 0.72f).toInt() - shadowPadPx)
                .coerceAtLeast(0)
        }

        val gravity = when {
            gapDp != null -> Gravity.TOP or Gravity.FILL_HORIZONTAL
            config.orientation == PanelOrientation.VERTICAL -> {
                val horizontal = if (config.panelEdge == PanelEdge.LEFT) Gravity.START else Gravity.END
                horizontal or Gravity.TOP
            }
            else -> Gravity.CENTER_HORIZONTAL or Gravity.TOP
        }

        val widthParam = if (gapDp != null) {
            WindowManager.LayoutParams.MATCH_PARENT
        } else {
            WindowManager.LayoutParams.WRAP_CONTENT
        }

        val dimFlag = if (config.backdropDimAlpha > 0.01f) {
            WindowManager.LayoutParams.FLAG_DIM_BEHIND
        } else {
            0
        }

        return WindowManager.LayoutParams(
            widthParam,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                dimFlag,
            PixelFormat.TRANSLUCENT,
        ).apply {
            this.gravity = gravity
            this.x = if (gapDp == null && config.orientation == PanelOrientation.VERTICAL) {
                (marginPx - shadowPadPx).coerceAtLeast(0)
            } else {
                0
            }
            this.y = yOffsetPx
            this.dimAmount = config.backdropDimAlpha.coerceIn(0f, 0.55f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && style.edgeToEdgeTop) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = if (style.edgeToEdgeTop) {
                    0
                } else {
                    WindowInsets.Type.statusBars()
                }
            }
        }
    }

    private fun registerVolumeReceiver() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(volumeReceiver, filter, RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(volumeReceiver, filter)
        }
        isReceiverRegistered = true
    }

    override fun onDestroy() {
        isServiceConnected.value = false
        hideOverlayImmediate()
        AudioPanelExtrasController.releaseClient()
        if (isReceiverRegistered) {
            runCatching { unregisterReceiver(volumeReceiver) }
            isReceiverRegistered = false
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }
}

private class OverlayWidthExpandingFrameLayout(
    context: Context,
    private val maxAvailableWidthPx: () -> Int,
) : FrameLayout(context) {
    init {
        clipChildren = false
        clipToPadding = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val specMode = MeasureSpec.getMode(widthMeasureSpec)
        val specWidth = MeasureSpec.getSize(widthMeasureSpec)
        val availableWidth = maxAvailableWidthPx().coerceAtLeast(specWidth)
        if (specMode == MeasureSpec.AT_MOST && specWidth < availableWidth) {
            val expandedSpec = MeasureSpec.makeMeasureSpec(availableWidth, MeasureSpec.AT_MOST)
            super.onMeasure(expandedSpec, heightMeasureSpec)
            if (measuredWidth > specWidth) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
                setMeasuredDimension(
                    measuredWidthAndState or MEASURED_STATE_TOO_SMALL,
                    measuredHeightAndState,
                )
                return
            }
            return
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
