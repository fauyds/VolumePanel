package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import com.example.model.AudioStreamKind
import com.example.model.DefaultKeyStream
import com.example.model.LiveAudioSnapshot
import com.example.model.StreamVolumeState
import com.example.service.VolumePanelAccessibilityService
import kotlin.math.roundToInt

class SystemAudioController(private val context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun readSnapshot(
        preferredStream: AudioStreamKind? = null,
        defaultKeyStream: DefaultKeyStream = DefaultKeyStream.SMART,
    ): LiveAudioSnapshot {
        val streamStates = AudioStreamKind.entries.associateWith { kind ->
            val current = runCatching { audioManager.getStreamVolume(kind.streamType) }.getOrDefault(8)
            val max = runCatching { audioManager.getStreamMaxVolume(kind.streamType) }
                .getOrDefault(15)
                .coerceAtLeast(1)
            StreamVolumeState(kind = kind, current = current.coerceIn(0, max), max = max)
        }
        val ringerMode = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val activeStream = preferredStream ?: resolveTargetStream(defaultKeyStream)
        return LiveAudioSnapshot(
            streams = streamStates,
            ringerMode = ringerMode,
            activeStream = activeStream,
        )
    }

    fun resolveTargetStream(defaultKeyStream: DefaultKeyStream): AudioStreamKind {
        val mode = runCatching { audioManager.mode }.getOrDefault(AudioManager.MODE_NORMAL)
        if (mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION) {
            return AudioStreamKind.CALL
        }
        return when (defaultKeyStream) {
            DefaultKeyStream.MEDIA -> AudioStreamKind.MEDIA
            DefaultKeyStream.RING -> AudioStreamKind.RING
            DefaultKeyStream.SMART -> {
                val musicActive = runCatching { audioManager.isMusicActive }.getOrDefault(false)
                if (musicActive) AudioStreamKind.MEDIA else AudioStreamKind.MEDIA
            }
        }
    }

    fun adjustStreamByStep(
        kind: AudioStreamKind,
        direction: Int,
        hapticFeedback: Boolean,
    ): LiveAudioSnapshot {
        runCatching {
            audioManager.adjustStreamVolume(kind.streamType, direction, 0)
        }
        if (hapticFeedback) {
            triggerSubtleTick()
        }
        return readSnapshot(preferredStream = kind)
    }

    fun setStreamFraction(
        kind: AudioStreamKind,
        fraction: Float,
        hapticFeedback: Boolean,
        activeStream: AudioStreamKind? = null,
    ): LiveAudioSnapshot {
        val max = runCatching { audioManager.getStreamMaxVolume(kind.streamType) }
            .getOrDefault(15)
            .coerceAtLeast(1)
        val min = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { audioManager.getStreamMinVolume(kind.streamType) }.getOrDefault(0)
        } else {
            0
        }
        val previous = runCatching { audioManager.getStreamVolume(kind.streamType) }.getOrDefault(0)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt().coerceIn(min, max)
        if (target != previous) {
            runCatching {
                audioManager.setStreamVolume(kind.streamType, target, 0)
            }
            if (hapticFeedback) {
                triggerSubtleTick()
            }
        }
        return readSnapshot(preferredStream = activeStream ?: kind)
    }

    fun toggleMuteStream(
        kind: AudioStreamKind,
        hapticFeedback: Boolean,
        activeStream: AudioStreamKind? = null,
    ): LiveAudioSnapshot {
        val current = runCatching { audioManager.getStreamVolume(kind.streamType) }.getOrDefault(0)
        val max = runCatching { audioManager.getStreamMaxVolume(kind.streamType) }.getOrDefault(15)
        val target = if (current > 0) 0 else (max * 0.45f).roundToInt().coerceAtLeast(1)
        runCatching {
            audioManager.setStreamVolume(kind.streamType, target, 0)
        }
        if (hapticFeedback) {
            triggerSubtleTick()
        }
        return readSnapshot(preferredStream = activeStream ?: kind)
    }

    fun cycleRingerMode(
        hapticFeedback: Boolean,
        activeStream: AudioStreamKind? = null,
    ): LiveAudioSnapshot {
        val current = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val next = when (current) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        try {
            audioManager.ringerMode = next
        } catch (_: SecurityException) {
            // If DND policy access is restricted for RINGER_MODE_SILENT, toggle between NORMAL and VIBRATE
            runCatching {
                audioManager.ringerMode = if (current == AudioManager.RINGER_MODE_NORMAL) {
                    AudioManager.RINGER_MODE_VIBRATE
                } else {
                    AudioManager.RINGER_MODE_NORMAL
                }
            }
        }
        if (hapticFeedback) {
            triggerSubtleTick()
        }
        return readSnapshot(preferredStream = activeStream)
    }

    fun triggerSubtleTick() {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(14L, 80))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(14L)
            }
        }
    }

    companion object {
        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            if (VolumePanelAccessibilityService.isServiceConnected.value) {
                return true
            }
            val expectedComponent = ComponentName(context, VolumePanelAccessibilityService::class.java)
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            val enabledList = runCatching {
                am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).orEmpty()
            }.getOrDefault(emptyList())
            if (enabledList.any { it.resolveInfo?.serviceInfo?.let { si -> ComponentName(si.packageName, si.name) } == expectedComponent }) {
                return true
            }
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                val componentNameString = splitter.next()
                val enabledComponent = ComponentName.unflattenFromString(componentNameString)
                if (enabledComponent == expectedComponent) {
                    return true
                }
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
