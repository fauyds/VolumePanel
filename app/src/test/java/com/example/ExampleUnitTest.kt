package com.example

import android.media.AudioManager
import android.media.session.PlaybackState
import android.view.KeyEvent
import com.example.data.AudioPanelExtrasController
import com.example.model.EqualizerBandState
import com.example.model.EqualizerUiState
import com.example.model.MediaPlaybackUiState
import com.example.model.VolumePanelConfig
import com.example.service.HardwareVolumeKeyRepeater
import com.example.ui.components.formatDurationMs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun volumePanelConfig_enablesEqualizerAndMediaPlaybackByDefault() {
        val config = VolumePanelConfig()
        assertTrue(config.showRingerModeButton)
        assertTrue(config.showEqualizerButton)
        assertTrue(config.showMediaPlaybackButton)
        assertFalse(config.pieBottomExtraToolCards)
    }

    @Test
    fun equalizerBandState_computesNormalizedFraction() {
        val band = EqualizerBandState(
            bandIndex = 0,
            label = "60Hz",
            centerFreqHz = 60,
            minLevelMb = -1500,
            maxLevelMb = 1500,
            levelMb = 0,
        )
        assertEquals(0.5f, band.fraction, 0.001f)
        assertEquals(0.0f, band.copy(levelMb = -1500).fraction, 0.001f)
        assertEquals(1.0f, band.copy(levelMb = 1500).fraction, 0.001f)
    }

    @Test
    fun formatBandFreqLabel_formatsHzAndKhzCleanly() {
        assertEquals("60Hz", AudioPanelExtrasController.formatBandFreqLabel(60))
        assertEquals("910Hz", AudioPanelExtrasController.formatBandFreqLabel(910))
        assertEquals("3.6k", AudioPanelExtrasController.formatBandFreqLabel(3600))
        assertEquals("14k", AudioPanelExtrasController.formatBandFreqLabel(14000))
    }

    @Test
    fun fallbackCurveForPreset_returnsFiveBandsInRange() {
        EqualizerUiState.DEFAULT_PRESETS.forEach { preset ->
            val curve = AudioPanelExtrasController.fallbackCurveForPreset(preset)
            assertEquals(5, curve.size)
            assertTrue(curve.all { it in 0f..1f })
        }
    }

    @Test
    fun mediaPlaybackUiState_interpolatesProgressWhenPlaying() {
        val state = MediaPlaybackUiState(
            isPlaying = true,
            positionMs = 30_000L,
            durationMs = 120_000L,
            playbackSpeed = 1f,
            lastPositionUpdateElapsedMs = 10_000L,
        )
        assertEquals(60_000L, state.effectivePositionMs(40_000L))
        assertEquals(0.5f, state.progressFraction(40_000L), 0.001f)
        assertEquals(120_000L, state.effectivePositionMs(200_000L))
        assertEquals(1.0f, state.progressFraction(200_000L), 0.001f)
    }

    @Test
    fun mediaPlaybackUiState_holdsPositionWhenPausedOrZeroDuration() {
        val paused = MediaPlaybackUiState(
            isPlaying = false,
            positionMs = 15_000L,
            durationMs = 60_000L,
            lastPositionUpdateElapsedMs = 5_000L,
        )
        assertEquals(15_000L, paused.effectivePositionMs(25_000L))
        assertEquals(0.25f, paused.progressFraction(25_000L), 0.001f)

        val unknownDuration = MediaPlaybackUiState(
            isPlaying = true,
            positionMs = 15_000L,
            durationMs = 0L,
            lastPositionUpdateElapsedMs = 5_000L,
        )
        assertEquals(0L, unknownDuration.effectivePositionMs(25_000L))
        assertEquals(0f, unknownDuration.progressFraction(25_000L), 0.001f)
    }

    @Test
    fun formatDurationMs_formatsMinutesAndHours() {
        assertEquals("--:--", formatDurationMs(-1L))
        assertEquals("0:00", formatDurationMs(0L))
        assertEquals("0:09", formatDurationMs(9_000L))
        assertEquals("3:45", formatDurationMs(225_000L))
        assertEquals("1:02:05", formatDurationMs(3_725_000L))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun hardwareVolumeKeyRepeater_repeatsWhileHeldAndStopsOnRelease() = runTest {
        val steps = mutableListOf<Int>()
        val repeater = HardwareVolumeKeyRepeater(
            scope = this,
            initialDelayMs = 360L,
            repeatIntervalMs = 70L,
            isReplacementEnabled = { true },
            isHoldToChangeEnabled = { true },
            onStepDirection = { steps.add(it) },
        )

        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_UP, repeatCount = 0))
        runCurrent()
        assertEquals(listOf(AudioManager.ADJUST_RAISE), steps)

        // OS repeatCount > 0 events should not double-step
        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_UP, repeatCount = 1))
        runCurrent()
        assertEquals(1, steps.size)

        // Before initial delay completes, only 1 step has fired
        advanceTimeBy(300L)
        runCurrent()
        assertEquals(1, steps.size)

        // Crossing initialDelay (360ms) triggers 2nd step; +140ms triggers 3rd and 4th steps
        advanceTimeBy(200L)
        runCurrent()
        assertEquals(
            listOf(
                AudioManager.ADJUST_RAISE,
                AudioManager.ADJUST_RAISE,
                AudioManager.ADJUST_RAISE,
                AudioManager.ADJUST_RAISE,
            ),
            steps,
        )

        assertTrue(repeater.onKeyUp(KeyEvent.KEYCODE_VOLUME_UP))
        val countAtRelease = steps.size
        advanceTimeBy(500L)
        runCurrent()
        assertEquals(countAtRelease, steps.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun hardwareVolumeKeyRepeater_respectsDisabledHoldAndNeverRepeatsMute() = runTest {
        val steps = mutableListOf<Int>()
        var holdEnabled = false
        val repeater = HardwareVolumeKeyRepeater(
            scope = this,
            initialDelayMs = 360L,
            repeatIntervalMs = 70L,
            isReplacementEnabled = { true },
            isHoldToChangeEnabled = { holdEnabled },
            onStepDirection = { steps.add(it) },
        )

        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_DOWN, repeatCount = 0))
        advanceTimeBy(600L)
        runCurrent()
        assertEquals(listOf(AudioManager.ADJUST_LOWER), steps)
        assertTrue(repeater.onKeyUp(KeyEvent.KEYCODE_VOLUME_DOWN))

        holdEnabled = true
        steps.clear()
        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_MUTE, repeatCount = 0))
        advanceTimeBy(600L)
        runCurrent()
        assertEquals(listOf(AudioManager.ADJUST_TOGGLE_MUTE), steps)
        assertTrue(repeater.onKeyUp(KeyEvent.KEYCODE_VOLUME_MUTE))
        assertFalse(repeater.onKeyDown(KeyEvent.KEYCODE_HOME, repeatCount = 0))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun hardwareVolumeKeyRepeater_switchesDirectionCleanlyMidHold() = runTest {
        val steps = mutableListOf<Int>()
        val repeater = HardwareVolumeKeyRepeater(
            scope = this,
            initialDelayMs = 360L,
            repeatIntervalMs = 70L,
            isReplacementEnabled = { true },
            isHoldToChangeEnabled = { true },
            onStepDirection = { steps.add(it) },
        )

        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_UP, repeatCount = 0))
        advanceTimeBy(370L)
        runCurrent()
        assertEquals(listOf(AudioManager.ADJUST_RAISE, AudioManager.ADJUST_RAISE), steps)

        // Press VOLUME_DOWN before VOLUME_UP is released
        assertTrue(repeater.onKeyDown(KeyEvent.KEYCODE_VOLUME_DOWN, repeatCount = 0))
        // Releasing the old VOLUME_UP key should not stop active VOLUME_DOWN hold
        assertTrue(repeater.onKeyUp(KeyEvent.KEYCODE_VOLUME_UP))
        advanceTimeBy(370L)
        runCurrent()
        assertEquals(
            listOf(
                AudioManager.ADJUST_RAISE,
                AudioManager.ADJUST_RAISE,
                AudioManager.ADJUST_LOWER,
                AudioManager.ADJUST_LOWER,
            ),
            steps,
        )

        assertTrue(repeater.onKeyUp(KeyEvent.KEYCODE_VOLUME_DOWN))
        val countAtRelease = steps.size
        advanceTimeBy(300L)
        runCurrent()
        assertEquals(countAtRelease, steps.size)
    }

    @Test
    fun resolveEffectivePlayingState_ignoresLingeringMusicActiveWhenControllerPaused() {
        val (effective, shouldClear) = AudioPanelExtrasController.resolveEffectivePlayingState(
            nowElapsedMs = 5000L,
            hasController = true,
            playbackStateInt = PlaybackState.STATE_PAUSED,
            isMusicActive = true,
            optimisticPlaying = null,
            optimisticUntilElapsedMs = 0L,
        )
        assertFalse(effective)
        assertFalse(shouldClear)
    }

    @Test
    fun resolveEffectivePlayingState_holdsOptimisticPauseThroughAudioDrainAndClearsOnSettle() {
        // Still draining at +200ms without controller access (isMusicActive still true)
        val (duringDrain, clearDuringDrain) = AudioPanelExtrasController.resolveEffectivePlayingState(
            nowElapsedMs = 1200L,
            hasController = false,
            playbackStateInt = null,
            isMusicActive = true,
            optimisticPlaying = false,
            optimisticUntilElapsedMs = 2500L,
        )
        assertFalse(duringDrain)
        assertFalse(clearDuringDrain)

        // Settled at +650ms once audio drain completes (isMusicActive becomes false)
        val (settled, clearOnSettle) = AudioPanelExtrasController.resolveEffectivePlayingState(
            nowElapsedMs = 1650L,
            hasController = false,
            playbackStateInt = null,
            isMusicActive = false,
            optimisticPlaying = false,
            optimisticUntilElapsedMs = 2500L,
        )
        assertFalse(settled)
        assertTrue(clearOnSettle)

        // After timeout window expires, follows live state
        val (expired, clearOnExpire) = AudioPanelExtrasController.resolveEffectivePlayingState(
            nowElapsedMs = 2600L,
            hasController = false,
            playbackStateInt = null,
            isMusicActive = true,
            optimisticPlaying = false,
            optimisticUntilElapsedMs = 2500L,
        )
        assertTrue(expired)
        assertTrue(clearOnExpire)
    }

    @Test
    fun equalizerUiState_computesPreampFractionAndDbLabel() {
        val flat = EqualizerUiState(preampGainMb = 0, minPreampGainMb = 0, maxPreampGainMb = 1500)
        assertEquals(0f, flat.preampFraction, 0.001f)
        assertEquals("+0dB", flat.preampDbLabel)

        val mid = flat.copy(preampGainMb = 750)
        assertEquals(0.5f, mid.preampFraction, 0.001f)
        assertEquals("+7.5dB", mid.preampDbLabel)

        val max = flat.copy(preampGainMb = 1500)
        assertEquals(1.0f, max.preampFraction, 0.001f)
        assertEquals("+15dB", max.preampDbLabel)
    }

    @Test
    fun equalizerUiState_bandsForCountSupports5Through10OrderedFrequencies() {
        for (count in 5..10) {
            val bands = EqualizerUiState.bandsForCount(count)
            assertEquals(count, bands.size)
            for (i in 0 until bands.lastIndex) {
                assertTrue(bands[i].centerFreqHz < bands[i + 1].centerFreqHz)
                assertEquals(i, bands[i].bandIndex)
            }
        }
        assertEquals(5, EqualizerUiState.bandsForCount(2).size)
        assertEquals(10, EqualizerUiState.bandsForCount(14).size)
    }

    @Test
    fun fallbackCurveForPreset_supports5Through10BandsAndResamplesSmoothly() {
        for (count in 5..10) {
            EqualizerUiState.DEFAULT_PRESETS.forEach { preset ->
                val curve = AudioPanelExtrasController.fallbackCurveForPreset(preset, count)
                assertEquals(count, curve.size)
                assertTrue(curve.all { it in 0f..1f })
            }
        }

        val fiveBands = EqualizerUiState.bandsForCount(5).mapIndexed { idx, band ->
            band.copy(levelMb = if (idx == 0) 1200 else 0)
        }
        val tenBands = EqualizerUiState.bandsForCount(10)
        val resampled = AudioPanelExtrasController.resampleBandsByLogFreq(fiveBands, tenBands)
        assertEquals(10, resampled.size)
        assertEquals(1200, resampled.first().levelMb)
        assertTrue(resampled[1].levelMb > 0)
        assertEquals(0, resampled.last().levelMb)
    }
}
