package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.audiofx.AudioEffect
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.text.TextUtils
import android.view.KeyEvent
import androidx.annotation.RequiresApi
import com.example.model.EqualizerBandState
import com.example.model.EqualizerUiState
import com.example.model.MediaPlaybackUiState
import com.example.service.MediaNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt

class AudioPanelExtrasController private constructor(
    private val appContext: Context,
) {
    private val systemAudioController = SystemAudioController(appContext)
    private val audioManager: AudioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mediaSessionManager: MediaSessionManager? =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val lock = Any()

    private var globalEffect: AttachedSessionEffect? = null
    private var globalBooster: LoudnessEnhancer? = null
    private val sessionPackages = LinkedHashMap<Int, String?>()
    private val sessionEffects = LinkedHashMap<Int, AttachedSessionEffect>()
    private val sessionBoosters = LinkedHashMap<Int, LoudnessEnhancer>()
    private var sessionReceiverRegistered = false

    @Volatile
    private var optimisticPlaying: Boolean? = null

    @Volatile
    private var optimisticPlayingUntilElapsedMs: Long = 0L

    @Volatile
    private var desiredBandCount: Int = EqualizerUiState.MIN_BAND_COUNT

    private val _equalizerState = MutableStateFlow(EqualizerUiState())
    val equalizerState: StateFlow<EqualizerUiState> = _equalizerState.asStateFlow()

    private val _mediaPlaybackState = MutableStateFlow(MediaPlaybackUiState())
    val mediaPlaybackState: StateFlow<MediaPlaybackUiState> = _mediaPlaybackState.asStateFlow()

    private val audioEffectSessionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val sessionId = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, AudioEffect.ERROR)
            val packageName = intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME)
            if (sessionId <= 0 || packageName == appContext.packageName) return

            synchronized(lock) {
                when (action) {
                    AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION -> {
                        sessionPackages[sessionId] = packageName
                        if (!sessionEffects.containsKey(sessionId)) {
                            createEffectForSession(sessionId, _equalizerState.value.bands)?.let { effect ->
                                sessionEffects[sessionId] = effect
                            }
                        }
                        if (!sessionBoosters.containsKey(sessionId)) {
                            createBoosterForSession(sessionId)?.let { booster ->
                                sessionBoosters[sessionId] = booster
                            }
                        }
                        syncEffectsToAudioLocked()
                    }
                    AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION -> {
                        sessionPackages.remove(sessionId)
                        sessionEffects.remove(sessionId)?.release()
                        sessionBoosters.remove(sessionId)?.let { releaseBoosterSafely(it) }
                        syncEffectsToAudioLocked()
                    }
                }
            }
        }
    }

    init {
        synchronized(lock) {
            registerAudioEffectSessionReceiverLocked()
            _equalizerState.value = initEqualizerStateLocked()
            syncEffectsToAudioLocked()
        }
        _mediaPlaybackState.value = readMediaPlaybackState()
    }

    private fun ensureActive() {
        synchronized(lock) {
            registerAudioEffectSessionReceiverLocked()
            if (globalEffect == null || globalEffect?.hasControl() == false) {
                globalEffect?.release()
                globalEffect = createEffectForSession(0, _equalizerState.value.bands)
            }
            if (globalBooster == null || !hasBoosterControl(globalBooster)) {
                globalBooster?.let { releaseBoosterSafely(it) }
                globalBooster = createBoosterForSession(0)
            }
            syncEffectsToAudioLocked()
        }
        _mediaPlaybackState.value = readMediaPlaybackState()
    }

    fun getEqualizerState(): EqualizerUiState = _equalizerState.value

    fun getMediaPlaybackState(
        playingOverride: Boolean? = null,
        positionOverrideMs: Long? = null,
    ): MediaPlaybackUiState {
        val state = readMediaPlaybackState(
            playingOverride = playingOverride,
            positionOverrideMs = positionOverrideMs,
        )
        _mediaPlaybackState.value = state
        return state
    }

    fun refreshMediaPlaybackState(): MediaPlaybackUiState = getMediaPlaybackState()

    private fun readMediaPlaybackState(
        playingOverride: Boolean? = null,
        positionOverrideMs: Long? = null,
    ): MediaPlaybackUiState {
        val hasAccess = hasNotificationListenerAccess(appContext)
        val outputLabel = resolveActiveOutputLabel()
        val controller = if (hasAccess) findActiveMediaController() else null
        val nowElapsed = SystemClock.elapsedRealtime()

        if (controller != null) {
            val pbState = controller.playbackState
            val metadata = controller.metadata
            val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim()?.takeIf { it.isNotEmpty() }
            val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim()?.takeIf { it.isNotEmpty() }
            val durationMs = (metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L).coerceAtLeast(0L)
            val rawPos = positionOverrideMs ?: (pbState?.position ?: 0L).coerceAtLeast(0L)
            val positionMs = if (durationMs > 0L) rawPos.coerceIn(0L, durationMs) else rawPos
            val lastUpdate = if (positionOverrideMs != null) {
                nowElapsed
            } else {
                pbState?.lastPositionUpdateTime ?: nowElapsed
            }
            val speed = pbState?.playbackSpeed ?: 1f

            val isPlaying = if (playingOverride != null) {
                playingOverride
            } else {
                val (resolved, shouldClearOptimistic) = resolveEffectivePlayingState(
                    nowElapsedMs = nowElapsed,
                    hasController = true,
                    playbackStateInt = pbState?.state,
                    isMusicActive = runCatching { audioManager.isMusicActive }.getOrDefault(false),
                    optimisticPlaying = optimisticPlaying,
                    optimisticUntilElapsedMs = optimisticPlayingUntilElapsedMs,
                )
                if (shouldClearOptimistic) {
                    optimisticPlaying = null
                    optimisticPlayingUntilElapsedMs = 0L
                }
                resolved
            }

            val canSeek = durationMs > 0L && (
                pbState == null ||
                    pbState.actions == 0L ||
                    (pbState.actions and PlaybackState.ACTION_SEEK_TO) != 0L
                )

            return MediaPlaybackUiState(
                isPlaying = isPlaying,
                activeOutputLabel = outputLabel,
                trackTitle = title,
                artistName = artist,
                positionMs = positionMs,
                durationMs = durationMs,
                playbackSpeed = speed,
                lastPositionUpdateElapsedMs = lastUpdate,
                hasNotificationAccess = true,
                hasActiveSession = true,
                canSeek = canSeek,
            )
        }

        val isPlaying = if (playingOverride != null) {
            playingOverride
        } else {
            val (resolved, shouldClearOptimistic) = resolveEffectivePlayingState(
                nowElapsedMs = nowElapsed,
                hasController = false,
                playbackStateInt = null,
                isMusicActive = runCatching { audioManager.isMusicActive }.getOrDefault(false),
                optimisticPlaying = optimisticPlaying,
                optimisticUntilElapsedMs = optimisticPlayingUntilElapsedMs,
            )
            if (shouldClearOptimistic) {
                optimisticPlaying = null
                optimisticPlayingUntilElapsedMs = 0L
            }
            resolved
        }

        return MediaPlaybackUiState(
            isPlaying = isPlaying,
            activeOutputLabel = outputLabel,
            hasNotificationAccess = hasAccess,
            hasActiveSession = false,
            canSeek = false,
        )
    }

    fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun toggleEqualizerEnabled(hapticFeedback: Boolean): EqualizerUiState {
        val updated = synchronized(lock) {
            ensureEffectsReadyLocked()
            val current = _equalizerState.value
            val nextEnabled = !current.isEnabled
            val nextState = current.copy(
                isEnabled = nextEnabled,
                isHardwareAttached = hasAnyAttachedEffectLocked(),
            )
            _equalizerState.value = nextState
            syncEffectsToAudioLocked()
            saveEqPreferencesLocked(nextState)
            nextState
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return updated
    }

    fun selectEqualizerPreset(presetIndex: Int, hapticFeedback: Boolean): EqualizerUiState {
        val updated = synchronized(lock) {
            ensureEffectsReadyLocked()
            val current = _equalizerState.value
            val presets = current.presets
            if (presets.isEmpty()) return@synchronized current
            val safeIndex = ((presetIndex % presets.size) + presets.size) % presets.size

            val primaryNativeEq = findPrimaryNativeEqualizerLocked()
            val matchesHardwareBands = primaryNativeEq != null &&
                runCatching { primaryNativeEq.eq.numberOfBands.toInt() == current.bands.size }.getOrDefault(false)
            val appliedFromHardware = if (matchesHardwareBands && primaryNativeEq != null) {
                runCatching {
                    val eq = primaryNativeEq.eq
                    if (!eq.hasControl()) return@runCatching null
                    eq.enabled = true
                    val hwPresetCount = eq.numberOfPresets.toInt()
                    if (safeIndex < hwPresetCount) {
                        eq.usePreset(safeIndex.toShort())
                        readBandsFromHardware(eq)
                    } else {
                        null
                    }
                }.getOrNull()
            } else {
                null
            }

            val updatedBands = appliedFromHardware ?: run {
                val curve = fallbackCurveForPreset(presets[safeIndex], current.bands.size)
                current.bands.mapIndexed { idx, band ->
                    val curveFraction = curve.getOrElse(idx) { 0.5f }
                    val range = (band.maxLevelMb - band.minLevelMb).coerceAtLeast(1)
                    val targetMb = (band.minLevelMb + range * curveFraction).roundToInt()
                        .coerceIn(band.minLevelMb, band.maxLevelMb)
                    band.copy(levelMb = targetMb)
                }
            }

            val nextState = current.copy(
                isEnabled = true,
                isHardwareAttached = hasAnyAttachedEffectLocked(),
                selectedPresetIndex = safeIndex,
                bands = updatedBands,
            )
            _equalizerState.value = nextState
            syncEffectsToAudioLocked(
                preferredPresetIndex = if (appliedFromHardware != null) safeIndex else null,
            )
            saveEqPreferencesLocked(nextState)
            nextState
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return updated
    }

    fun setEqualizerBandCount(bandCount: Int): EqualizerUiState {
        val targetCount = bandCount.coerceIn(
            EqualizerUiState.MIN_BAND_COUNT,
            EqualizerUiState.MAX_BAND_COUNT,
        )
        return synchronized(lock) {
            val current = _equalizerState.value
            if (desiredBandCount == targetCount && current.bands.size == targetCount) {
                return@synchronized current
            }
            desiredBandCount = targetCount

            val minMb = current.bands.firstOrNull()?.minLevelMb ?: -1500
            val maxMb = current.bands.firstOrNull()?.maxLevelMb ?: 1500
            val templateBands = EqualizerUiState.bandsForCount(targetCount, minMb, maxMb)

            // Recreate effects so DynamicsProcessing/NativeEqualizer matches the requested band count
            recreateAllEqEffectsLocked(templateBands)

            val primaryNativeEq = findPrimaryNativeEqualizerLocked()
            val matchesHardwareBands = primaryNativeEq != null &&
                runCatching { primaryNativeEq.eq.numberOfBands.toInt() == targetCount }.getOrDefault(false)
            val nextPresets = if (matchesHardwareBands && primaryNativeEq != null) {
                runCatching {
                    val eq = primaryNativeEq.eq
                    (0 until eq.numberOfPresets.toInt().coerceAtMost(6)).map { idx ->
                        eq.getPresetName(idx.toShort()).ifBlank { "Preset ${idx + 1}" }
                    }.ifEmpty { EqualizerUiState.DEFAULT_PRESETS }
                }.getOrDefault(EqualizerUiState.DEFAULT_PRESETS)
            } else {
                EqualizerUiState.DEFAULT_PRESETS
            }

            val nextPresetIndex = if (current.selectedPresetIndex in nextPresets.indices) {
                current.selectedPresetIndex
            } else {
                -1
            }

            val nextBands = if (nextPresetIndex in nextPresets.indices) {
                val curve = fallbackCurveForPreset(nextPresets[nextPresetIndex], targetCount)
                templateBands.mapIndexed { idx, band ->
                    val curveFraction = curve.getOrElse(idx) { 0.5f }
                    val range = (band.maxLevelMb - band.minLevelMb).coerceAtLeast(1)
                    val targetMb = (band.minLevelMb + range * curveFraction).roundToInt()
                        .coerceIn(band.minLevelMb, band.maxLevelMb)
                    band.copy(levelMb = targetMb)
                }
            } else {
                resampleBandsByLogFreq(current.bands, templateBands)
            }

            val nextState = current.copy(
                isHardwareAttached = hasAnyAttachedEffectLocked(),
                presets = nextPresets,
                selectedPresetIndex = nextPresetIndex,
                bands = nextBands,
            )
            _equalizerState.value = nextState
            syncEffectsToAudioLocked()
            saveEqPreferencesLocked(nextState)
            nextState
        }
    }

    fun setEqualizerBandFraction(
        bandIndex: Int,
        fraction: Float,
        hapticFeedback: Boolean,
    ): EqualizerUiState {
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val updated = synchronized(lock) {
            ensureEffectsReadyLocked()
            val current = _equalizerState.value
            val updatedBands = current.bands.map { band ->
                if (band.bandIndex == bandIndex) {
                    val range = (band.maxLevelMb - band.minLevelMb).coerceAtLeast(1)
                    val targetMb = (band.minLevelMb + range * clampedFraction).roundToInt()
                        .coerceIn(band.minLevelMb, band.maxLevelMb)
                    band.copy(levelMb = targetMb)
                } else {
                    band
                }
            }

            val nextState = current.copy(
                isEnabled = true,
                isHardwareAttached = hasAnyAttachedEffectLocked(),
                selectedPresetIndex = -1,
                bands = updatedBands,
            )
            _equalizerState.value = nextState
            syncEffectsToAudioLocked()
            saveEqPreferencesLocked(nextState)
            nextState
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return updated
    }

    fun setEqualizerPreampFraction(
        fraction: Float,
        hapticFeedback: Boolean,
    ): EqualizerUiState {
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val updated = synchronized(lock) {
            ensureEffectsReadyLocked()
            val current = _equalizerState.value
            val range = (current.maxPreampGainMb - current.minPreampGainMb).coerceAtLeast(1)
            val targetMb = (current.minPreampGainMb + range * clampedFraction).roundToInt()
                .coerceIn(current.minPreampGainMb, current.maxPreampGainMb)

            val nextState = current.copy(
                isEnabled = true,
                isHardwareAttached = hasAnyAttachedEffectLocked(),
                preampGainMb = targetMb,
            )
            _equalizerState.value = nextState
            syncEffectsToAudioLocked()
            saveEqPreferencesLocked(nextState)
            nextState
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return updated
    }

    fun dispatchMediaPrevious(hapticFeedback: Boolean): MediaPlaybackUiState {
        optimisticPlaying = null
        optimisticPlayingUntilElapsedMs = 0L
        val controller = if (hasNotificationListenerAccess(appContext)) findActiveMediaController() else null
        if (controller != null) {
            runCatching { controller.transportControls.skipToPrevious() }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return getMediaPlaybackState()
    }

    fun dispatchMediaPlayPause(hapticFeedback: Boolean): MediaPlaybackUiState {
        val nowElapsed = SystemClock.elapsedRealtime()
        val controller = if (hasNotificationListenerAccess(appContext)) findActiveMediaController() else null
        val activeOptimistic = if (nowElapsed < optimisticPlayingUntilElapsedMs) optimisticPlaying else null
        val wasPlaying = activeOptimistic ?: if (controller != null) {
            val pb = controller.playbackState
            if (pb != null) {
                pb.state == PlaybackState.STATE_PLAYING
            } else {
                runCatching { audioManager.isMusicActive }.getOrDefault(false)
            }
        } else {
            runCatching { audioManager.isMusicActive }.getOrDefault(false)
        }

        val targetPlaying = !wasPlaying
        optimisticPlaying = targetPlaying
        optimisticPlayingUntilElapsedMs = nowElapsed + OPTIMISTIC_PLAY_PAUSE_WINDOW_MS

        if (controller != null) {
            runCatching {
                if (wasPlaying) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
            }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }

        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return getMediaPlaybackState(playingOverride = targetPlaying)
    }

    fun dispatchMediaNext(hapticFeedback: Boolean): MediaPlaybackUiState {
        optimisticPlaying = null
        optimisticPlayingUntilElapsedMs = 0L
        val controller = if (hasNotificationListenerAccess(appContext)) findActiveMediaController() else null
        if (controller != null) {
            runCatching { controller.transportControls.skipToNext() }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return getMediaPlaybackState()
    }

    fun seekToFraction(fraction: Float, hapticFeedback: Boolean): MediaPlaybackUiState {
        val clamped = fraction.coerceIn(0f, 1f)
        val controller = if (hasNotificationListenerAccess(appContext)) findActiveMediaController() else null
        if (controller != null) {
            val durationMs = (controller.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L)
                .coerceAtLeast(0L)
            if (durationMs > 0L) {
                val targetMs = (durationMs * clamped).toLong().coerceIn(0L, durationMs)
                runCatching { controller.transportControls.seekTo(targetMs) }
                if (hapticFeedback) {
                    systemAudioController.triggerSubtleTick()
                }
                return getMediaPlaybackState(positionOverrideMs = targetMs)
            }
        }

        if (clamped < 0.4f) {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_REWIND)
        } else if (clamped > 0.6f) {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD)
        }
        if (hapticFeedback) {
            systemAudioController.triggerSubtleTick()
        }
        return getMediaPlaybackState()
    }

    private fun shutdown() {
        synchronized(lock) {
            if (sessionReceiverRegistered) {
                runCatching { appContext.unregisterReceiver(audioEffectSessionReceiver) }
                sessionReceiverRegistered = false
            }
            runCatching { globalEffect?.release() }
            globalEffect = null
            globalBooster?.let { releaseBoosterSafely(it) }
            globalBooster = null
            sessionEffects.values.forEach { runCatching { it.release() } }
            sessionEffects.clear()
            sessionBoosters.values.forEach { releaseBoosterSafely(it) }
            sessionBoosters.clear()
            sessionPackages.clear()
        }
    }

    private fun registerAudioEffectSessionReceiverLocked() {
        if (sessionReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION)
            addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.registerReceiver(audioEffectSessionReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                appContext.registerReceiver(audioEffectSessionReceiver, filter)
            }
            sessionReceiverRegistered = true
        }
    }

    private fun ensureEffectsReadyLocked() {
        val currentBands = _equalizerState.value.bands
        val existingGlobal = globalEffect
        if (existingGlobal == null || !existingGlobal.hasControl()) {
            existingGlobal?.release()
            globalEffect = createEffectForSession(0, currentBands)
        }
        if (globalBooster == null || !hasBoosterControl(globalBooster)) {
            globalBooster?.let { releaseBoosterSafely(it) }
            globalBooster = createBoosterForSession(0)
        }
        val sessionIds = (sessionEffects.keys + sessionBoosters.keys + sessionPackages.keys).toSet()
        sessionIds.forEach { sessionId ->
            val currentEffect = sessionEffects[sessionId]
            if (currentEffect == null || !currentEffect.hasControl()) {
                currentEffect?.release()
                val recreated = createEffectForSession(sessionId, currentBands)
                if (recreated != null) {
                    sessionEffects[sessionId] = recreated
                } else {
                    sessionEffects.remove(sessionId)
                }
            }
            val currentBooster = sessionBoosters[sessionId]
            if (currentBooster == null || !hasBoosterControl(currentBooster)) {
                currentBooster?.let { releaseBoosterSafely(it) }
                val recreatedBooster = createBoosterForSession(sessionId)
                if (recreatedBooster != null) {
                    sessionBoosters[sessionId] = recreatedBooster
                } else {
                    sessionBoosters.remove(sessionId)
                }
            }
        }
    }

    private fun syncEffectsToAudioLocked(preferredPresetIndex: Int? = null) {
        val state = _equalizerState.value
        val activeSessionsTarget = resolveActivePerAppSessionIdsLocked()

        var anyPerAppBoosterSucceeded = false
        val boostedSessionIds = mutableSetOf<Int>()
        sessionBoosters.keys.toList().forEach { sessionId ->
            val booster = sessionBoosters[sessionId] ?: return@forEach
            val shouldBoost = state.isEnabled && state.preampGainMb > 0 && sessionId in activeSessionsTarget
            val applied = applyBoosterWithRecoveryLocked(
                sessionId = sessionId,
                booster = booster,
                enabled = shouldBoost,
                gainMb = state.preampGainMb,
                onReplaced = { replacement ->
                    if (replacement != null) {
                        sessionBoosters[sessionId] = replacement
                    } else {
                        sessionBoosters.remove(sessionId)
                    }
                },
            )
            if (shouldBoost && applied) {
                anyPerAppBoosterSucceeded = true
                boostedSessionIds.add(sessionId)
            }
        }

        var anyPerAppSucceeded = false
        sessionEffects.keys.toList().forEach { sessionId ->
            val effect = sessionEffects[sessionId] ?: return@forEach
            val shouldEnable = state.isEnabled && sessionId in activeSessionsTarget
            val fallbackPreampMb = if (shouldEnable && sessionId !in boostedSessionIds) state.preampGainMb else 0
            val applied = applyWithRecoveryLocked(
                sessionId = sessionId,
                effect = effect,
                enabled = shouldEnable,
                bands = state.bands,
                presetIndex = if (shouldEnable) preferredPresetIndex else null,
                preampGainMb = fallbackPreampMb,
                onReplaced = { replacement ->
                    if (replacement != null) {
                        sessionEffects[sessionId] = replacement
                    } else {
                        sessionEffects.remove(sessionId)
                    }
                },
            )
            if (shouldEnable && applied) {
                anyPerAppSucceeded = true
            }
        }

        // Only enable session 0 when no per-app audio session is actively handling that effect
        val boostGlobal = state.isEnabled && state.preampGainMb > 0 && !anyPerAppBoosterSucceeded
        val globalBoosterApplied = globalBooster?.let { booster ->
            applyBoosterWithRecoveryLocked(
                sessionId = 0,
                booster = booster,
                enabled = boostGlobal,
                gainMb = state.preampGainMb,
                onReplaced = { replacement -> globalBooster = replacement },
            )
        } ?: false

        val enableGlobal = state.isEnabled && !anyPerAppSucceeded
        val globalFallbackPreampMb = if (enableGlobal && !(boostGlobal && globalBoosterApplied)) state.preampGainMb else 0
        globalEffect?.let { effect ->
            applyWithRecoveryLocked(
                sessionId = 0,
                effect = effect,
                enabled = enableGlobal,
                bands = state.bands,
                presetIndex = if (enableGlobal) preferredPresetIndex else null,
                preampGainMb = globalFallbackPreampMb,
                onReplaced = { replacement -> globalEffect = replacement },
            )
        }
    }

    private fun applyWithRecoveryLocked(
        sessionId: Int,
        effect: AttachedSessionEffect,
        enabled: Boolean,
        bands: List<EqualizerBandState>,
        presetIndex: Int?,
        preampGainMb: Int,
        onReplaced: (AttachedSessionEffect?) -> Unit,
    ): Boolean {
        if (effect.apply(enabled = enabled, bands = bands, presetIndex = presetIndex, preampGainMb = preampGainMb)) {
            return true
        }
        // Control may have been lost to another audio effect client; try recreating with fallback
        effect.release()
        val recreated = createEffectForSession(
            sessionId = sessionId,
            bands = bands,
            preferDynamicsFallback = effect is AttachedSessionEffect.NativeEqualizer,
        )
        onReplaced(recreated)
        return recreated?.apply(
            enabled = enabled,
            bands = bands,
            presetIndex = presetIndex,
            preampGainMb = preampGainMb,
        ) ?: false
    }

    private fun applyBoosterWithRecoveryLocked(
        sessionId: Int,
        booster: LoudnessEnhancer,
        enabled: Boolean,
        gainMb: Int,
        onReplaced: (LoudnessEnhancer?) -> Unit,
    ): Boolean {
        if (applyBoosterDirect(booster, enabled, gainMb)) {
            return true
        }
        releaseBoosterSafely(booster)
        val recreated = createBoosterForSession(sessionId)
        onReplaced(recreated)
        return if (recreated != null) applyBoosterDirect(recreated, enabled, gainMb) else false
    }

    private fun applyBoosterDirect(
        booster: LoudnessEnhancer,
        enabled: Boolean,
        gainMb: Int,
    ): Boolean {
        return runCatching {
            if (!booster.hasControl()) return@runCatching false
            val targetGain = if (enabled) gainMb.coerceAtLeast(0) else 0
            booster.setTargetGain(targetGain)
            val shouldBeEnabled = enabled && targetGain > 0
            if (booster.enabled != shouldBeEnabled) {
                booster.enabled = shouldBeEnabled
            }
            true
        }.getOrDefault(false)
    }

    private fun createBoosterForSession(sessionId: Int): LoudnessEnhancer? {
        return runCatching {
            val le = LoudnessEnhancer(sessionId)
            if (!le.hasControl()) {
                releaseBoosterSafely(le)
                null
            } else {
                le
            }
        }.getOrNull()
    }

    private fun hasBoosterControl(booster: LoudnessEnhancer?): Boolean {
        return booster != null && runCatching { booster.hasControl() }.getOrDefault(false)
    }

    private fun releaseBoosterSafely(booster: LoudnessEnhancer) {
        runCatching { booster.enabled = false }
        runCatching { booster.release() }
    }

    private fun resolveActivePerAppSessionIdsLocked(): Set<Int> {
        val candidateIds = (sessionEffects.keys + sessionBoosters.keys).toSet()
        if (candidateIds.isEmpty()) return emptySet()
        if (hasNotificationListenerAccess(appContext)) {
            val playingPackage = findActiveMediaController()
                ?.takeIf { it.playbackState?.state == PlaybackState.STATE_PLAYING }
                ?.packageName
            if (!playingPackage.isNullOrBlank()) {
                val matching = candidateIds.filter { sessionPackages[it] == playingPackage }.toSet()
                if (matching.isNotEmpty()) {
                    return matching
                }
                // Another app (e.g. YouTube/Chrome) is playing without its own effect session
                return emptySet()
            }
        }
        return candidateIds
    }

    private fun findPrimaryNativeEqualizerLocked(): AttachedSessionEffect.NativeEqualizer? {
        val activeIds = resolveActivePerAppSessionIdsLocked()
        activeIds.firstNotNullOfOrNull { sessionEffects[it] as? AttachedSessionEffect.NativeEqualizer }
            ?.let { return it }
        return globalEffect as? AttachedSessionEffect.NativeEqualizer
    }

    private fun hasAnyAttachedEffectLocked(): Boolean {
        return globalEffect != null || sessionEffects.isNotEmpty() ||
            globalBooster != null || sessionBoosters.isNotEmpty()
    }

    private fun recreateAllEqEffectsLocked(bands: List<EqualizerBandState>) {
        globalEffect?.release()
        globalEffect = createEffectForSession(0, bands)
        val sessionIds = (sessionEffects.keys + sessionPackages.keys).toSet()
        sessionIds.forEach { sessionId ->
            sessionEffects.remove(sessionId)?.release()
            val recreated = createEffectForSession(sessionId, bands)
            if (recreated != null) {
                sessionEffects[sessionId] = recreated
            }
        }
    }

    private fun createEffectForSession(
        sessionId: Int,
        bands: List<EqualizerBandState>,
        preferDynamicsFallback: Boolean = false,
    ): AttachedSessionEffect? {
        val preferDynamics = preferDynamicsFallback ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && bands.size > EqualizerUiState.MIN_BAND_COUNT)

        if (preferDynamics && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            createDynamicsEq(sessionId, bands)?.let { return it }
            if (preferDynamicsFallback) {
                return null
            }
        }

        val normalEq = runCatching { Equalizer(EFFECT_PRIORITY, sessionId) }.getOrNull()
        if (normalEq != null) {
            if (runCatching { normalEq.hasControl() }.getOrDefault(false)) {
                return AttachedSessionEffect.NativeEqualizer(sessionId, normalEq)
            }
            runCatching { normalEq.release() }
        }

        val elevatedEq = runCatching { Equalizer(EFFECT_PRIORITY_ELEVATED, sessionId) }.getOrNull()
        if (elevatedEq != null) {
            if (runCatching { elevatedEq.hasControl() }.getOrDefault(false)) {
                return AttachedSessionEffect.NativeEqualizer(sessionId, elevatedEq)
            }
            runCatching { elevatedEq.release() }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return createDynamicsEq(sessionId, bands)
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun createDynamicsEq(
        sessionId: Int,
        bands: List<EqualizerBandState>,
    ): AttachedSessionEffect.DynamicsEq? {
        return runCatching {
            val bandCount = bands.size.coerceAtLeast(1)
            val cfg = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true,
                bandCount,
                false,
                0,
                false,
                0,
                false,
            ).build()
            val dp = DynamicsProcessing(EFFECT_PRIORITY, sessionId, cfg)
            if (dp.hasControl()) {
                return@runCatching AttachedSessionEffect.DynamicsEq(sessionId, dp)
            }
            dp.release()
            val elevated = DynamicsProcessing(EFFECT_PRIORITY_ELEVATED, sessionId, cfg)
            if (elevated.hasControl()) {
                return@runCatching AttachedSessionEffect.DynamicsEq(sessionId, elevated)
            }
            elevated.release()
            null
        }.getOrNull()
    }

    private fun findActiveMediaController(): MediaController? {
        val manager = mediaSessionManager ?: return null
        val component = ComponentName(appContext, MediaNotificationListenerService::class.java)
        val controllers = runCatching { manager.getActiveSessions(component) }.getOrNull().orEmpty()
        if (controllers.isEmpty()) return null
        return controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: controllers.firstOrNull {
                val state = it.playbackState?.state
                state == PlaybackState.STATE_PAUSED || state == PlaybackState.STATE_BUFFERING
            }
            ?: controllers.firstOrNull()
    }

    private fun sendMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    private fun resolveActiveOutputLabel(): String {
        val devices = runCatching {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        }.getOrNull() ?: return "Speaker"

        val bluetooth = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
        }
        if (bluetooth != null) {
            val product = bluetooth.productName?.toString()?.trim().orEmpty()
            return if (product.isNotEmpty()) product else "Bluetooth"
        }

        val wired = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
        }
        if (wired != null) return "Headphones"

        val usb = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }
        if (usb != null) return "USB Audio"

        return "Speaker"
    }

    private fun initEqualizerStateLocked(): EqualizerUiState {
        val savedBandCount = prefs.getInt(KEY_BAND_COUNT, EqualizerUiState.MIN_BAND_COUNT)
            .coerceIn(EqualizerUiState.MIN_BAND_COUNT, EqualizerUiState.MAX_BAND_COUNT)
        desiredBandCount = savedBandCount
        val defaultBands = EqualizerUiState.bandsForCount(savedBandCount)
        val effect = createEffectForSession(0, defaultBands)
        globalEffect = effect
        globalBooster = createBoosterForSession(0)

        val nativeEq = (effect as? AttachedSessionEffect.NativeEqualizer)?.eq
        val matchesHardwareBands = nativeEq != null &&
            runCatching { nativeEq.numberOfBands.toInt() == savedBandCount }.getOrDefault(false)
        val baseState = if (nativeEq != null && matchesHardwareBands) {
            val bands = readBandsFromHardware(nativeEq) ?: defaultBands
            val hwPresets = (0 until nativeEq.numberOfPresets.toInt().coerceAtMost(6)).map { idx ->
                nativeEq.getPresetName(idx.toShort()).ifBlank { "Preset ${idx + 1}" }
            }
            val presets = hwPresets.ifEmpty { EqualizerUiState.DEFAULT_PRESETS }
            val activePreset = nativeEq.currentPreset.toInt().let { if (it in presets.indices) it else 0 }
            EqualizerUiState(
                isEnabled = nativeEq.enabled,
                isHardwareAttached = true,
                presets = presets,
                selectedPresetIndex = activePreset,
                bands = bands,
            )
        } else {
            val rangeBands = if (nativeEq != null) {
                val range = runCatching { nativeEq.bandLevelRange }.getOrNull()
                val minMb = range?.getOrElse(0) { -1500 }?.toInt() ?: -1500
                val maxMb = range?.getOrElse(1) { 1500 }?.toInt()?.coerceAtLeast(minMb + 100) ?: 1500
                EqualizerUiState.bandsForCount(savedBandCount, minMb, maxMb)
            } else {
                defaultBands
            }
            EqualizerUiState(
                isEnabled = false,
                isHardwareAttached = effect != null || globalBooster != null,
                presets = EqualizerUiState.DEFAULT_PRESETS,
                selectedPresetIndex = 0,
                bands = rangeBands,
            )
        }

        if (!prefs.getBoolean(KEY_USER_CONFIGURED, false)) {
            return baseState
        }

        val savedEnabled = prefs.getBoolean(KEY_ENABLED, baseState.isEnabled)
        val savedPreset = prefs.getInt(KEY_PRESET_INDEX, baseState.selectedPresetIndex)
            .let { if (it in baseState.presets.indices || it == -1) it else 0 }
        val savedLevelsRaw = prefs.getString(KEY_BAND_LEVELS_CSV, null)
            ?.split(',')
            ?.mapNotNull { it.toIntOrNull() }
        val restoredBands = if (savedLevelsRaw != null && savedLevelsRaw.size == baseState.bands.size) {
            baseState.bands.mapIndexed { idx, band ->
                band.copy(levelMb = savedLevelsRaw[idx].coerceIn(band.minLevelMb, band.maxLevelMb))
            }
        } else {
            baseState.bands
        }
        val savedPreampMb = prefs.getInt(KEY_PREAMP_MB, baseState.preampGainMb)
            .coerceIn(baseState.minPreampGainMb, baseState.maxPreampGainMb)

        return baseState.copy(
            isEnabled = savedEnabled,
            selectedPresetIndex = savedPreset,
            bands = restoredBands,
            preampGainMb = savedPreampMb,
        )
    }

    private fun saveEqPreferencesLocked(state: EqualizerUiState) {
        prefs.edit()
            .putBoolean(KEY_USER_CONFIGURED, true)
            .putBoolean(KEY_ENABLED, state.isEnabled)
            .putInt(KEY_BAND_COUNT, state.bands.size.coerceIn(EqualizerUiState.MIN_BAND_COUNT, EqualizerUiState.MAX_BAND_COUNT))
            .putInt(KEY_PRESET_INDEX, state.selectedPresetIndex)
            .putString(KEY_BAND_LEVELS_CSV, state.bands.joinToString(",") { it.levelMb.toString() })
            .putInt(KEY_PREAMP_MB, state.preampGainMb)
            .apply()
    }

    private fun readBandsFromHardware(eq: Equalizer): List<EqualizerBandState>? {
        val count = eq.numberOfBands.toInt().coerceIn(0, 8)
        if (count == 0) return null
        val range = eq.bandLevelRange
        val minMb = range.getOrElse(0) { -1500 }.toInt()
        val maxMb = range.getOrElse(1) { 1500 }.toInt().coerceAtLeast(minMb + 100)
        return (0 until count).map { idx ->
            val centerHz = (eq.getCenterFreq(idx.toShort()) / 1000).coerceAtLeast(20)
            val levelMb = eq.getBandLevel(idx.toShort()).toInt().coerceIn(minMb, maxMb)
            EqualizerBandState(
                bandIndex = idx,
                label = formatBandFreqLabel(centerHz),
                centerFreqHz = centerHz,
                minLevelMb = minMb,
                maxLevelMb = maxMb,
                levelMb = levelMb,
            )
        }
    }

    private sealed class AttachedSessionEffect {
        abstract val sessionId: Int
        abstract fun hasControl(): Boolean
        abstract fun apply(
            enabled: Boolean,
            bands: List<EqualizerBandState>,
            presetIndex: Int?,
            preampGainMb: Int,
        ): Boolean
        abstract fun release()

        class NativeEqualizer(
            override val sessionId: Int,
            val eq: Equalizer,
        ) : AttachedSessionEffect() {
            override fun hasControl(): Boolean = runCatching { eq.hasControl() }.getOrDefault(false)

            override fun apply(
                enabled: Boolean,
                bands: List<EqualizerBandState>,
                presetIndex: Int?,
                preampGainMb: Int,
            ): Boolean {
                return runCatching {
                    if (!eq.hasControl()) return@runCatching false
                    if (eq.enabled != enabled) {
                        eq.enabled = enabled
                    }
                    if (!enabled) return@runCatching true

                    val hwPresetCount = eq.numberOfPresets.toInt()
                    val count = eq.numberOfBands.toInt()
                    if (presetIndex != null && bands.size == count && presetIndex in 0 until hwPresetCount) {
                        eq.usePreset(presetIndex.toShort())
                    } else {
                        val range = eq.bandLevelRange
                        val minMb = range.getOrElse(0) { -1500 }.toInt()
                        val maxMb = range.getOrElse(1) { 1500 }.toInt().coerceAtLeast(minMb + 100)
                        if (bands.size == count) {
                            bands.forEach { band ->
                                if (band.bandIndex in 0 until count) {
                                    val target = band.levelMb.coerceIn(minMb, maxMb).toShort()
                                    eq.setBandLevel(band.bandIndex.toShort(), target)
                                }
                            }
                        } else if (bands.isNotEmpty()) {
                            for (idx in 0 until count) {
                                val hwCenterHz = (eq.getCenterFreq(idx.toShort()) / 1000).coerceAtLeast(20)
                                val interpolated = interpolateLevelMbAtFreq(hwCenterHz, bands)
                                    .coerceIn(minMb, maxMb)
                                    .toShort()
                                eq.setBandLevel(idx.toShort(), interpolated)
                            }
                        }
                    }
                    true
                }.getOrDefault(false)
            }

            override fun release() {
                runCatching { eq.enabled = false }
                runCatching { eq.release() }
            }
        }

        @RequiresApi(Build.VERSION_CODES.P)
        class DynamicsEq(
            override val sessionId: Int,
            private val dp: DynamicsProcessing,
        ) : AttachedSessionEffect() {
            override fun hasControl(): Boolean = runCatching { dp.hasControl() }.getOrDefault(false)

            override fun apply(
                enabled: Boolean,
                bands: List<EqualizerBandState>,
                presetIndex: Int?,
                preampGainMb: Int,
            ): Boolean {
                return runCatching {
                    if (!dp.hasControl()) return@runCatching false
                    val eq = DynamicsProcessing.Eq(true, enabled, bands.size)
                    bands.forEachIndexed { idx, band ->
                        val nextFreq = bands.getOrNull(idx + 1)?.centerFreqHz
                        val cutoffHz = if (nextFreq != null) {
                            sqrt(band.centerFreqHz.toDouble() * nextFreq.toDouble()).toFloat()
                                .coerceIn(20f, 20_000f)
                        } else {
                            20_000f
                        }
                        val gainDb = (band.levelMb / 100f).coerceIn(-24f, 24f)
                        eq.setBand(idx, DynamicsProcessing.EqBand(enabled, cutoffHz, gainDb))
                    }
                    dp.setPreEqAllChannelsTo(eq)
                    dp.setInputGainAllChannelsTo(if (enabled) (preampGainMb / 100f).coerceIn(0f, 24f) else 0f)
                    if (dp.enabled != enabled) {
                        dp.enabled = enabled
                    }
                    true
                }.getOrDefault(false)
            }

            override fun release() {
                runCatching { dp.enabled = false }
                runCatching { dp.release() }
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "volume_panel_eq_prefs"
        private const val KEY_USER_CONFIGURED = "user_configured"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_BAND_COUNT = "band_count"
        private const val KEY_PRESET_INDEX = "preset_index"
        private const val KEY_BAND_LEVELS_CSV = "band_levels_csv"
        private const val KEY_PREAMP_MB = "preamp_mb"

        private const val EFFECT_PRIORITY = 1000
        private const val EFFECT_PRIORITY_ELEVATED = 100_000
        private const val OPTIMISTIC_PLAY_PAUSE_WINDOW_MS = 1500L

        private val instanceLock = Any()

        @Volatile
        private var sharedInstance: AudioPanelExtrasController? = null
        private var clientRefCount: Int = 0

        fun acquire(context: Context): AudioPanelExtrasController {
            synchronized(instanceLock) {
                val controller = sharedInstance ?: AudioPanelExtrasController(context.applicationContext).also {
                    sharedInstance = it
                }
                clientRefCount++
                controller.ensureActive()
                return controller
            }
        }

        fun releaseClient() {
            synchronized(instanceLock) {
                clientRefCount = (clientRefCount - 1).coerceAtLeast(0)
                if (clientRefCount == 0) {
                    sharedInstance?.shutdown()
                    sharedInstance = null
                }
            }
        }

        /**
         * Resolves effective playback state: trusts active MediaController PlaybackState over
         * lingering AudioManager.isMusicActive audio-buffer tail, and respects an in-flight
         * optimistic play/pause toggle until the underlying state settles or times out.
         *
         * Returns Pair(effectiveIsPlaying, shouldClearOptimistic).
         */
        internal fun resolveEffectivePlayingState(
            nowElapsedMs: Long,
            hasController: Boolean,
            playbackStateInt: Int?,
            isMusicActive: Boolean,
            optimisticPlaying: Boolean?,
            optimisticUntilElapsedMs: Long,
        ): Pair<Boolean, Boolean> {
            val rawPlaying = if (hasController && playbackStateInt != null) {
                playbackStateInt == PlaybackState.STATE_PLAYING
            } else {
                isMusicActive
            }
            if (optimisticPlaying != null && nowElapsedMs < optimisticUntilElapsedMs) {
                return if (rawPlaying == optimisticPlaying) {
                    rawPlaying to true
                } else {
                    optimisticPlaying to false
                }
            }
            return rawPlaying to (optimisticPlaying != null)
        }

        fun hasNotificationListenerAccess(context: Context): Boolean {
            if (MediaNotificationListenerService.isConnected.value) {
                return true
            }
            val expectedComponent = ComponentName(context, MediaNotificationListenerService::class.java)
            val enabledListeners = runCatching {
                Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            }.getOrNull() ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledListeners)
            while (splitter.hasNext()) {
                val component = ComponentName.unflattenFromString(splitter.next())
                if (component == expectedComponent) {
                    return true
                }
            }
            return false
        }

        fun formatBandFreqLabel(hz: Int): String = when {
            hz >= 1000 -> {
                val khz = hz / 1000f
                if (khz >= 10f || (khz * 10f).roundToInt() % 10 == 0) {
                    "${khz.roundToInt()}k"
                } else {
                    String.format("%.1fk", khz)
                }
            }
            else -> "${hz}Hz"
        }

        @JvmOverloads
        fun fallbackCurveForPreset(name: String, bandCount: Int = 5): List<Float> {
            val anchorFreqs = listOf(60, 230, 910, 3600, 14000)
            val baseCurve = when {
                name.contains("bass", ignoreCase = true) -> listOf(0.84f, 0.72f, 0.50f, 0.48f, 0.52f)
                name.contains("vocal", ignoreCase = true) -> listOf(0.38f, 0.54f, 0.78f, 0.70f, 0.45f)
                name.contains("treble", ignoreCase = true) -> listOf(0.42f, 0.46f, 0.52f, 0.76f, 0.86f)
                name.contains("rock", ignoreCase = true) -> listOf(0.76f, 0.58f, 0.44f, 0.68f, 0.78f)
                else -> listOf(0.50f, 0.50f, 0.50f, 0.50f, 0.50f)
            }
            val safeCount = bandCount.coerceIn(
                EqualizerUiState.MIN_BAND_COUNT,
                EqualizerUiState.MAX_BAND_COUNT,
            )
            if (safeCount == 5) return baseCurve

            val targetBands = EqualizerUiState.bandsForCount(safeCount)
            return targetBands.map { target ->
                interpolateFractionAtFreq(target.centerFreqHz, anchorFreqs, baseCurve)
            }
        }

        internal fun interpolateLevelMbAtFreq(
            targetFreqHz: Int,
            sourceBands: List<EqualizerBandState>,
        ): Int {
            if (sourceBands.isEmpty()) return 0
            val sorted = sourceBands.sortedBy { it.centerFreqHz }
            if (targetFreqHz <= sorted.first().centerFreqHz) return sorted.first().levelMb
            if (targetFreqHz >= sorted.last().centerFreqHz) return sorted.last().levelMb
            for (i in 0 until sorted.lastIndex) {
                val left = sorted[i]
                val right = sorted[i + 1]
                if (targetFreqHz in left.centerFreqHz..right.centerFreqHz) {
                    val logLeft = ln(left.centerFreqHz.coerceAtLeast(1).toDouble())
                    val logRight = ln(right.centerFreqHz.coerceAtLeast(1).toDouble())
                    val span = (logRight - logLeft).coerceAtLeast(1e-6)
                    val t = ((ln(targetFreqHz.coerceAtLeast(1).toDouble()) - logLeft) / span)
                        .toFloat()
                        .coerceIn(0f, 1f)
                    return (left.levelMb + (right.levelMb - left.levelMb) * t).roundToInt()
                }
            }
            return sorted.last().levelMb
        }

        internal fun resampleBandsByLogFreq(
            sourceBands: List<EqualizerBandState>,
            targetBands: List<EqualizerBandState>,
        ): List<EqualizerBandState> {
            if (sourceBands.isEmpty()) return targetBands
            return targetBands.map { target ->
                val interpolated = interpolateLevelMbAtFreq(target.centerFreqHz, sourceBands)
                    .coerceIn(target.minLevelMb, target.maxLevelMb)
                target.copy(levelMb = interpolated)
            }
        }

        private fun interpolateFractionAtFreq(
            targetFreqHz: Int,
            anchorFreqs: List<Int>,
            anchorFractions: List<Float>,
        ): Float {
            if (targetFreqHz <= anchorFreqs.first()) return anchorFractions.first()
            if (targetFreqHz >= anchorFreqs.last()) return anchorFractions.last()
            for (i in 0 until anchorFreqs.lastIndex) {
                val f0 = anchorFreqs[i]
                val f1 = anchorFreqs[i + 1]
                if (targetFreqHz in f0..f1) {
                    val log0 = ln(f0.toDouble())
                    val log1 = ln(f1.toDouble())
                    val span = (log1 - log0).coerceAtLeast(1e-6)
                    val t = ((ln(targetFreqHz.toDouble()) - log0) / span).toFloat().coerceIn(0f, 1f)
                    return (anchorFractions[i] + (anchorFractions[i + 1] - anchorFractions[i]) * t)
                        .coerceIn(0f, 1f)
                }
            }
            return anchorFractions.last()
        }
    }
}
