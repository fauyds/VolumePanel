package com.example.service

import android.media.AudioManager
import android.view.KeyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HardwareVolumeKeyRepeater(
    private val scope: CoroutineScope,
    private val initialDelayMs: Long = DEFAULT_INITIAL_DELAY_MS,
    private val repeatIntervalMs: Long = DEFAULT_REPEAT_INTERVAL_MS,
    private val isReplacementEnabled: () -> Boolean,
    private val isHoldToChangeEnabled: () -> Boolean,
    private val onStepDirection: (direction: Int) -> Unit,
) {
    private var holdRepeatJob: Job? = null
    private var activeHoldKeyCode: Int? = null

    fun onKeyEvent(event: KeyEvent): Boolean {
        val isCanceled = (event.flags and KeyEvent.FLAG_CANCELED) != 0
        return when {
            event.action == KeyEvent.ACTION_UP || isCanceled -> {
                onKeyUp(keyCode = event.keyCode, isCanceled = isCanceled)
            }
            event.action == KeyEvent.ACTION_DOWN -> {
                onKeyDown(keyCode = event.keyCode, repeatCount = event.repeatCount)
            }
            else -> isVolumeKey(event.keyCode) && isReplacementEnabled()
        }
    }

    fun onKeyDown(keyCode: Int, repeatCount: Int): Boolean {
        val direction = directionForKeyCode(keyCode) ?: return false
        if (!isReplacementEnabled()) {
            stopHold()
            return false
        }

        // Ignore OS key-repeat events; sustained hold repeats are driven by holdRepeatJob
        // because AccessibilityService key interception suppresses OS repeats on many Android builds.
        if (repeatCount > 0) {
            return true
        }

        if (activeHoldKeyCode == keyCode && holdRepeatJob?.isActive == true) {
            return true
        }

        stopHold()
        onStepDirection(direction)

        if (isHoldToChangeEnabled() && keyCode != KeyEvent.KEYCODE_VOLUME_MUTE) {
            startHoldRepeat(keyCode = keyCode, direction = direction)
        }
        return true
    }

    fun onKeyUp(keyCode: Int, isCanceled: Boolean = false): Boolean {
        if (!isVolumeKey(keyCode)) {
            if (isCanceled) {
                stopHold()
            }
            return false
        }
        if (activeHoldKeyCode == keyCode || isCanceled) {
            stopHold()
        }
        return isReplacementEnabled()
    }

    fun stopHold() {
        holdRepeatJob?.cancel()
        holdRepeatJob = null
        activeHoldKeyCode = null
    }

    private fun startHoldRepeat(keyCode: Int, direction: Int) {
        activeHoldKeyCode = keyCode
        holdRepeatJob = scope.launch {
            delay(initialDelayMs)
            while (isActive && activeHoldKeyCode == keyCode) {
                if (!isReplacementEnabled() || !isHoldToChangeEnabled()) {
                    break
                }
                onStepDirection(direction)
                delay(repeatIntervalMs)
            }
            if (activeHoldKeyCode == keyCode) {
                activeHoldKeyCode = null
            }
        }
    }

    companion object {
        const val DEFAULT_INITIAL_DELAY_MS = 360L
        const val DEFAULT_REPEAT_INTERVAL_MS = 70L

        fun isVolumeKey(keyCode: Int): Boolean {
            return keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
                keyCode == KeyEvent.KEYCODE_VOLUME_MUTE
        }

        fun directionForKeyCode(keyCode: Int): Int? = when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> AudioManager.ADJUST_RAISE
            KeyEvent.KEYCODE_VOLUME_DOWN -> AudioManager.ADJUST_LOWER
            KeyEvent.KEYCODE_VOLUME_MUTE -> AudioManager.ADJUST_TOGGLE_MUTE
            else -> null
        }
    }
}
