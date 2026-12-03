package com.example

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.view.ViewConfiguration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AudioPanelExtrasController
import com.example.data.SystemAudioController
import com.example.data.VolumePreferencesRepository
import com.example.model.Android12SliderConfig
import com.example.model.AudioStreamKind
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
import com.example.model.VolumeStyle
import com.example.model.WavySliderConfig
import com.example.service.HardwareVolumeKeyRepeater
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    STYLES("Styles"),
    FINE_TUNE("Fine-Tune"),
    ABOUT("About"),
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = VolumePreferencesRepository(appContext)
    private val audioController = SystemAudioController(appContext)
    private val extrasController = AudioPanelExtrasController.acquire(appContext)

    val config: StateFlow<VolumePanelConfig> = repository.configFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = VolumePanelConfig(),
    )

    private val _audioSnapshot = MutableStateFlow(audioController.readSnapshot())
    val audioSnapshot: StateFlow<LiveAudioSnapshot> = _audioSnapshot.asStateFlow()

    val equalizerState: StateFlow<EqualizerUiState> = extrasController.equalizerState

    val mediaPlaybackState: StateFlow<MediaPlaybackUiState> = extrasController.mediaPlaybackState

    private val _isAccessibilityEnabled = MutableStateFlow(
        SystemAudioController.isAccessibilityServiceEnabled(appContext),
    )
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    private val _inAppOverlayVisible = MutableStateFlow(false)
    val inAppOverlayVisible: StateFlow<Boolean> = _inAppOverlayVisible.asStateFlow()

    private val _inAppOverlayExpanded = MutableStateFlow(false)
    val inAppOverlayExpanded: StateFlow<Boolean> = _inAppOverlayExpanded.asStateFlow()

    private val _inAppOverlayEqualizerExpanded = MutableStateFlow(false)
    val inAppOverlayEqualizerExpanded: StateFlow<Boolean> = _inAppOverlayEqualizerExpanded.asStateFlow()

    private val _inAppOverlayMediaPlaybackExpanded = MutableStateFlow(false)
    val inAppOverlayMediaPlaybackExpanded: StateFlow<Boolean> = _inAppOverlayMediaPlaybackExpanded.asStateFlow()

    private val _previewExpanded = MutableStateFlow(false)
    val previewExpanded: StateFlow<Boolean> = _previewExpanded.asStateFlow()

    private val _previewEqualizerExpanded = MutableStateFlow(false)
    val previewEqualizerExpanded: StateFlow<Boolean> = _previewEqualizerExpanded.asStateFlow()

    private val _previewMediaPlaybackExpanded = MutableStateFlow(false)
    val previewMediaPlaybackExpanded: StateFlow<Boolean> = _previewMediaPlaybackExpanded.asStateFlow()

    private var overlayDismissJob: Job? = null
    private var mediaRefreshJob: Job? = null
    private var receiverRegistered = false

    private val volumeKeyRepeater = HardwareVolumeKeyRepeater(
        scope = viewModelScope,
        initialDelayMs = ViewConfiguration.getLongPressTimeout().toLong().coerceIn(300L, 450L),
        isReplacementEnabled = { config.value.isReplacementEnabled },
        isHoldToChangeEnabled = { config.value.holdToChangeVolume },
        onStepDirection = { direction -> handleHardwareVolumeKey(direction) },
    )

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshAudioSnapshot()
        }
    }

    init {
        registerVolumeReceiver()
        viewModelScope.launch {
            config.collect { current ->
                extrasController.setEqualizerBandCount(current.equalizerBandCount)
                if (!current.isReplacementEnabled || !current.holdToChangeVolume) {
                    volumeKeyRepeater.stopHold()
                }
            }
        }
    }

    fun refreshAccessibilityStatus() {
        _isAccessibilityEnabled.value = SystemAudioController.isAccessibilityServiceEnabled(appContext)
        refreshAudioSnapshot()
    }

    fun refreshAudioSnapshot() {
        val currentActive = _audioSnapshot.value.activeStream
        _audioSnapshot.value = audioController.readSnapshot(
            preferredStream = currentActive,
            defaultKeyStream = config.value.defaultKeyStream,
        )
        extrasController.refreshMediaPlaybackState()
    }

    fun openAccessibilitySettings() {
        SystemAudioController.openAccessibilitySettings(appContext)
    }

    fun triggerInAppOverlay() {
        refreshAudioSnapshot()
        _inAppOverlayVisible.value = true
        scheduleOverlayDismiss()
    }

    fun dismissInAppOverlay() {
        overlayDismissJob?.cancel()
        _inAppOverlayVisible.value = false
        _inAppOverlayExpanded.value = false
        _inAppOverlayEqualizerExpanded.value = false
        _inAppOverlayMediaPlaybackExpanded.value = false
    }

    fun toggleInAppOverlayExpanded() {
        _inAppOverlayExpanded.value = !_inAppOverlayExpanded.value
        scheduleOverlayDismiss()
    }

    fun toggleInAppOverlayEqualizerExpanded() {
        val next = !_inAppOverlayEqualizerExpanded.value
        _inAppOverlayEqualizerExpanded.value = next
        if (next) {
            _inAppOverlayMediaPlaybackExpanded.value = false
        }
        scheduleOverlayDismiss()
    }

    fun toggleInAppOverlayMediaPlaybackExpanded() {
        val next = !_inAppOverlayMediaPlaybackExpanded.value
        _inAppOverlayMediaPlaybackExpanded.value = next
        if (next) {
            _inAppOverlayEqualizerExpanded.value = false
        }
        extrasController.refreshMediaPlaybackState()
        scheduleOverlayDismiss()
    }

    fun togglePreviewExpanded() {
        _previewExpanded.value = !_previewExpanded.value
    }

    fun togglePreviewEqualizerExpanded() {
        val next = !_previewEqualizerExpanded.value
        _previewEqualizerExpanded.value = next
        if (next) {
            _previewMediaPlaybackExpanded.value = false
        }
    }

    fun togglePreviewMediaPlaybackExpanded() {
        val next = !_previewMediaPlaybackExpanded.value
        _previewMediaPlaybackExpanded.value = next
        if (next) {
            _previewEqualizerExpanded.value = false
        }
        extrasController.refreshMediaPlaybackState()
    }

    fun onOverlayInteraction() {
        if (_inAppOverlayVisible.value) {
            scheduleOverlayDismiss()
        }
    }

    private fun scheduleOverlayDismiss() {
        overlayDismissJob?.cancel()
        overlayDismissJob = viewModelScope.launch {
            delay(config.value.autoDismissMs)
            _inAppOverlayVisible.value = false
            _inAppOverlayExpanded.value = false
            _inAppOverlayEqualizerExpanded.value = false
            _inAppOverlayMediaPlaybackExpanded.value = false
        }
    }

    fun handleHardwareVolumeKeyDown(keyCode: Int, repeatCount: Int): Boolean {
        return volumeKeyRepeater.onKeyDown(keyCode = keyCode, repeatCount = repeatCount)
    }

    fun handleHardwareVolumeKeyUp(keyCode: Int, isCanceled: Boolean = false): Boolean {
        return volumeKeyRepeater.onKeyUp(keyCode = keyCode, isCanceled = isCanceled)
    }

    fun stopHardwareVolumeHold() {
        volumeKeyRepeater.stopHold()
    }

    fun handleHardwareVolumeKey(direction: Int) {
        val currentConfig = config.value
        val targetStream = if (_inAppOverlayVisible.value) {
            _audioSnapshot.value.activeStream
        } else {
            audioController.resolveTargetStream(currentConfig.defaultKeyStream)
        }
        _audioSnapshot.value = audioController.adjustStreamByStep(
            kind = targetStream,
            direction = direction,
            hapticFeedback = currentConfig.hapticFeedback,
        )
        extrasController.refreshMediaPlaybackState()
        _inAppOverlayVisible.value = true
        scheduleOverlayDismiss()
    }

    fun setStreamFraction(kind: AudioStreamKind, fraction: Float) {
        _audioSnapshot.value = audioController.setStreamFraction(
            kind = kind,
            fraction = fraction,
            hapticFeedback = config.value.hapticFeedback,
            activeStream = _audioSnapshot.value.activeStream,
        )
    }

    fun toggleMuteStream(kind: AudioStreamKind) {
        _audioSnapshot.value = audioController.toggleMuteStream(
            kind = kind,
            hapticFeedback = config.value.hapticFeedback,
            activeStream = _audioSnapshot.value.activeStream,
        )
    }

    fun cycleRingerMode() {
        _audioSnapshot.value = audioController.cycleRingerMode(
            hapticFeedback = config.value.hapticFeedback,
            activeStream = _audioSnapshot.value.activeStream,
        )
    }

    fun toggleEqualizerEnabled() {
        extrasController.toggleEqualizerEnabled(
            hapticFeedback = config.value.hapticFeedback,
        )
    }

    fun selectEqualizerPreset(presetIndex: Int) {
        extrasController.selectEqualizerPreset(
            presetIndex = presetIndex,
            hapticFeedback = config.value.hapticFeedback,
        )
    }

    fun setEqualizerBandFraction(bandIndex: Int, fraction: Float) {
        extrasController.setEqualizerBandFraction(
            bandIndex = bandIndex,
            fraction = fraction,
            hapticFeedback = config.value.hapticFeedback,
        )
    }

    fun setEqualizerPreampFraction(fraction: Float) {
        extrasController.setEqualizerPreampFraction(
            fraction = fraction,
            hapticFeedback = config.value.hapticFeedback,
        )
    }

    fun dispatchMediaPrevious() {
        extrasController.dispatchMediaPrevious(config.value.hapticFeedback)
        scheduleDelayedMediaRefresh()
    }

    fun dispatchMediaPlayPause() {
        extrasController.dispatchMediaPlayPause(config.value.hapticFeedback)
        scheduleDelayedMediaRefresh()
    }

    fun dispatchMediaNext() {
        extrasController.dispatchMediaNext(config.value.hapticFeedback)
        scheduleDelayedMediaRefresh()
    }

    fun seekMediaToFraction(fraction: Float) {
        extrasController.seekToFraction(fraction, config.value.hapticFeedback)
        scheduleDelayedMediaRefresh()
    }

    fun openMediaSyncSettings() {
        extrasController.openNotificationListenerSettings()
    }

    private fun scheduleDelayedMediaRefresh() {
        mediaRefreshJob?.cancel()
        mediaRefreshJob = viewModelScope.launch {
            delay(220L)
            extrasController.refreshMediaPlaybackState()
            delay(430L)
            extrasController.refreshMediaPlaybackState()
            delay(850L)
            extrasController.refreshMediaPlaybackState()
        }
    }

    fun setReplacementEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setReplacementEnabled(enabled) }
    }

    fun selectStyle(style: VolumeStyle) {
        viewModelScope.launch { repository.selectStyle(style, applyRecommendedGeometry = true) }
    }

    fun setPanelEdge(edge: PanelEdge) {
        viewModelScope.launch { repository.setPanelEdge(edge) }
    }

    fun setOrientation(orientation: PanelOrientation) {
        viewModelScope.launch { repository.setOrientation(orientation) }
    }

    fun setVerticalOffsetFraction(fraction: Float) {
        viewModelScope.launch { repository.setVerticalOffsetFraction(fraction) }
    }

    fun setCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch { repository.setCornerRadiusDp(radiusDp) }
    }

    fun setPanelThicknessDp(thicknessDp: Float) {
        viewModelScope.launch { repository.setPanelThicknessDp(thicknessDp) }
    }

    fun setPanelLengthDp(lengthDp: Float) {
        viewModelScope.launch { repository.setPanelLengthDp(lengthDp) }
    }

    fun setPanelOpacity(opacity: Float) {
        viewModelScope.launch { repository.setPanelOpacity(opacity) }
    }

    fun setBackdropDimAlpha(alpha: Float) {
        viewModelScope.launch { repository.setBackdropDimAlpha(alpha) }
    }

    fun setShowPercentage(show: Boolean) {
        viewModelScope.launch { repository.setShowPercentage(show) }
    }

    fun setShowStreamLabel(show: Boolean) {
        viewModelScope.launch { repository.setShowStreamLabel(show) }
    }

    fun setAutoDismissMs(delayMs: Long) {
        viewModelScope.launch { repository.setAutoDismissMs(delayMs) }
    }

    fun setDefaultKeyStream(stream: DefaultKeyStream) {
        viewModelScope.launch { repository.setDefaultKeyStream(stream) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun setExpandableStreams(enabled: Boolean) {
        viewModelScope.launch { repository.setExpandableStreams(enabled) }
    }

    fun setShowRingerModeButton(enabled: Boolean) {
        viewModelScope.launch { repository.setShowRingerModeButton(enabled) }
    }

    fun setShowEqualizerButton(enabled: Boolean) {
        viewModelScope.launch { repository.setShowEqualizerButton(enabled) }
    }

    fun setShowMediaPlaybackButton(enabled: Boolean) {
        viewModelScope.launch { repository.setShowMediaPlaybackButton(enabled) }
    }

    fun setHoldToChangeVolume(enabled: Boolean) {
        viewModelScope.launch { repository.setHoldToChangeVolume(enabled) }
    }

    fun setSquareButtons(enabled: Boolean) {
        viewModelScope.launch { repository.setSquareButtons(enabled) }
    }

    fun setHorizontalPieFullCardBottomButtons(enabled: Boolean) {
        viewModelScope.launch { repository.setHorizontalPieFullCardBottomButtons(enabled) }
    }

    fun setPieBottomExtraToolCards(enabled: Boolean) {
        viewModelScope.launch { repository.setPieBottomExtraToolCards(enabled) }
    }

    fun setEqualizerBandCount(count: Int) {
        viewModelScope.launch { repository.setEqualizerBandCount(count) }
    }

    fun setSliderStyle(sliderStyle: SliderStyle) {
        viewModelScope.launch { repository.setSliderStyle(sliderStyle) }
    }

    fun updateM3SliderConfig(config: M3SliderConfig) {
        viewModelScope.launch { repository.updateM3SliderConfig(config) }
    }

    fun updateStraightSliderConfig(config: StraightSliderConfig) {
        viewModelScope.launch { repository.updateStraightSliderConfig(config) }
    }

    fun updateWavySliderConfig(config: WavySliderConfig) {
        viewModelScope.launch { repository.updateWavySliderConfig(config) }
    }

    fun updateAndroid12SliderConfig(config: Android12SliderConfig) {
        viewModelScope.launch { repository.updateAndroid12SliderConfig(config) }
    }

    fun updateFullCardSliderConfig(config: FullCardSliderConfig) {
        viewModelScope.launch { repository.updateFullCardSliderConfig(config) }
    }

    fun resetSliderStyleDefaults(sliderStyle: SliderStyle) {
        viewModelScope.launch { repository.resetSliderStyleDefaults(sliderStyle) }
    }

    fun resetFineTuningToStyleDefaults() {
        viewModelScope.launch {
            repository.resetFineTuningToStyleDefaults(config.value.selectedStyle)
        }
    }

    private fun registerVolumeReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(volumeReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            appContext.registerReceiver(volumeReceiver, filter)
        }
        receiverRegistered = true
    }

    override fun onCleared() {
        volumeKeyRepeater.stopHold()
        AudioPanelExtrasController.releaseClient()
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(volumeReceiver) }
            receiverRegistered = false
        }
        super.onCleared()
    }
}
