package com.example.model

import android.media.AudioManager
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class VolumeStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val defaultCornerRadiusDp: Float,
    val defaultThicknessDp: Float,
    val defaultLengthDp: Float,
    val defaultOpacity: Float,
    val defaultOrientation: PanelOrientation,
    val defaultAccent: AccentPreset,
    val supportsOrientationToggle: Boolean,
    val horizontalScreenGapDp: Float? = null,
    val pinnedToVeryTop: Boolean = false,
    val edgeToEdgeTop: Boolean = false,
) {
    ANDROID_PIE(
        id = "android_pie",
        title = "Android 9",
        subtitle = "Stacked ringer toggle, slim dot slider, and bottom tune strip",
        badge = "PIE",
        defaultCornerRadiusDp = 12f,
        defaultThicknessDp = 54f,
        defaultLengthDp = 244f,
        defaultOpacity = 1.0f,
        defaultOrientation = PanelOrientation.VERTICAL,
        defaultAccent = AccentPreset.DYNAMIC_MONET,
        supportsOrientationToggle = true,
    ),
    ANDROID_8(
        id = "android_8",
        title = "Android 8",
        subtitle = "Dark Oreo horizontal sheet edge-to-edge at the very top",
        badge = "OREO",
        defaultCornerRadiusDp = 4f,
        defaultThicknessDp = 56f,
        defaultLengthDp = 320f,
        defaultOpacity = 0.98f,
        defaultOrientation = PanelOrientation.HORIZONTAL,
        defaultAccent = AccentPreset.DYNAMIC_MONET,
        supportsOrientationToggle = false,
        horizontalScreenGapDp = 0f,
        pinnedToVeryTop = true,
        edgeToEdgeTop = true,
    ),
    ANDROID_6(
        id = "android_6",
        title = "Android 6",
        subtitle = "Dark Marshmallow top bar with 8dp side gaps and chevron",
        badge = "Marshmallow",
        defaultCornerRadiusDp = 2f,
        defaultThicknessDp = 56f,
        defaultLengthDp = 328f,
        defaultOpacity = 0.98f,
        defaultOrientation = PanelOrientation.HORIZONTAL,
        defaultAccent = AccentPreset.DYNAMIC_MONET,
        supportsOrientationToggle = false,
        horizontalScreenGapDp = 8f,
        pinnedToVeryTop = true,
        edgeToEdgeTop = true,
    ),
    ANDROID_4_4(
        id = "android_4_4",
        title = "Android 4.4.4",
        subtitle = "KitKat Holo dark bar with 16dp side gaps and expandable rows",
        badge = "KitKat",
        defaultCornerRadiusDp = 2f,
        defaultThicknessDp = 58f,
        defaultLengthDp = 328f,
        defaultOpacity = 0.96f,
        defaultOrientation = PanelOrientation.HORIZONTAL,
        defaultAccent = AccentPreset.DYNAMIC_MONET,
        supportsOrientationToggle = false,
        horizontalScreenGapDp = 16f,
        pinnedToVeryTop = false,
        edgeToEdgeTop = false,
    );

    companion object {
        fun fromId(id: String?): VolumeStyle = entries.firstOrNull { it.id == id } ?: ANDROID_PIE
    }
}

enum class PanelEdge(val id: String, val label: String) {
    LEFT("left", "Left Edge"),
    RIGHT("right", "Right Edge");

    companion object {
        fun fromId(id: String?): PanelEdge = entries.firstOrNull { it.id == id } ?: RIGHT
    }
}

enum class PanelOrientation(val id: String, val label: String) {
    VERTICAL("vertical", "Vertical"),
    HORIZONTAL("horizontal", "Horizontal");

    companion object {
        fun fromId(id: String?): PanelOrientation = entries.firstOrNull { it.id == id } ?: VERTICAL
    }
}

enum class AccentPreset(
    val id: String,
    val label: String,
    val swatchColor: Color?,
    val secondaryColor: Color?,
) {
    DYNAMIC_MONET("monet", "Monet", null, null);

    companion object {
        fun fromId(id: String?): AccentPreset = DYNAMIC_MONET
    }
}

enum class DefaultKeyStream(val id: String, val label: String) {
    SMART("smart", "Smart"),
    MEDIA("media", "Media"),
    RING("ring", "Ring");

    companion object {
        fun fromId(id: String?): DefaultKeyStream = entries.firstOrNull { it.id == id } ?: SMART
    }
}

enum class AudioStreamKind(
    val streamType: Int,
    val label: String,
    val shortLabel: String,
) {
    MEDIA(AudioManager.STREAM_MUSIC, "Media", "Media"),
    RING(AudioManager.STREAM_RING, "Ring", "Ring"),
    NOTIFICATION(AudioManager.STREAM_NOTIFICATION, "Notifications", "Notif"),
    ALARM(AudioManager.STREAM_ALARM, "Alarm", "Alarm"),
    CALL(AudioManager.STREAM_VOICE_CALL, "Call", "Call"),
}

enum class SliderStyle(
    val id: String,
    val label: String,
    val previewLabel: String,
) {
    PANEL_DEFAULT("default", "Default", "Panel Default"),
    M3("m3", "M3", "M3 Slider"),
    STRAIGHT("straight", "Straight", "Straight Progress Bar"),
    WAVY("wavy", "Wavy", "Squiggly Wave Active"),
    ANDROID_12("android_12", "Android 12", "Android 12 Thick Pill"),
    FULL_CARD("full_card", "Full Card", "Full Card Fill");

    companion object {
        fun fromId(id: String?): SliderStyle = entries.firstOrNull { it.id == id } ?: PANEL_DEFAULT
    }
}

@Immutable
data class M3SliderConfig(
    val activeTrackThicknessDp: Float = 16.0f,
    val inactiveTrackThicknessDp: Float = 15.0f,
    val outerCornerRadiusDp: Float = 16.0f,
    val innerCornerRadiusDp: Float = 4.0f,
    val dragHandleWidthDp: Float = 4.0f,
    val dragHandleHeightDp: Float = 40.0f,
    val handleTrackGapDp: Float = 4.0f,
    val showEndStopIndicator: Boolean = true,
)

@Immutable
data class StraightSliderConfig(
    val activeTrackThicknessDp: Float = 3.5f,
    val inactiveTrackThicknessDp: Float = 3.0f,
    val cornerRadiusDp: Float = 0.0f,
    val thumbRadiusDp: Float = 7.5f,
)

@Immutable
data class WavySliderConfig(
    val activeTrackThicknessDp: Float = 3.5f,
    val inactiveTrackThicknessDp: Float = 4.0f,
    val cornerRadiusDp: Float = 4.0f,
    val waveAmplitudeDp: Float = 3.5f,
    val wavelengthDp: Float = 26.0f,
    val thumbRadiusDp: Float = 7.5f,
    val waveRippleSpeedMs: Int = 1300,
)

@Immutable
data class Android12SliderConfig(
    val inactiveTrackThicknessDp: Float = 38.0f,
    val cornerRadiusDp: Float = 19.0f,
)

@Immutable
data class FullCardSliderConfig(
    val insetPaddingDp: Float = 0.0f,
    val fillCornerRadiusDp: Float = 0.0f,
    val inactiveTrackOpacity: Float = 0.14f,
)

enum class ColorableElement(
    val number: Int,
    val title: String,
    val subtitle: String,
) {
    SLIDER_COLOR(
        number = 1,
        title = "Slider Color",
        subtitle = "Active slider fill, thumb, and primary icons",
    ),
    CARD_BACKGROUND(
        number = 2,
        title = "Card Background Color",
        subtitle = "Volume panel card surface and container background",
    ),
}

enum class ElementColorMode(
    val id: String,
    val label: String,
    val summaryLabel: String,
) {
    DEFAULT("default", "Default", "Default Color"),
    PRIMARY("primary", "Primary", "Primary Monet Accent"),
    SECONDARY("secondary", "Secondary", "Secondary Monet Accent"),
    TERTIARY("tertiary", "Tertiary", "Tertiary Monet Accent"),
    CUSTOM("custom", "Custom", "Custom Color");

    companion object {
        fun fromId(id: String?): ElementColorMode = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

@Immutable
data class ElementColorConfig(
    val mode: ElementColorMode = ElementColorMode.DEFAULT,
    val hueShiftDeg: Float = 0f,
    val saturationPct: Float = 100f,
    val brightnessPct: Float = 100f,
    val customColorArgb: Int = 0xFFECECEC.toInt(),
)

@Immutable
data class PanelThemeColorsConfig(
    val sliderColor: ElementColorConfig = ElementColorConfig(
        customColorArgb = 0xFF1E568A.toInt(),
    ),
    val cardBackgroundColor: ElementColorConfig = ElementColorConfig(
        customColorArgb = 0xFFECECEC.toInt(),
    ),
) {
    fun forElement(element: ColorableElement): ElementColorConfig = when (element) {
        ColorableElement.SLIDER_COLOR -> sliderColor
        ColorableElement.CARD_BACKGROUND -> cardBackgroundColor
    }

    fun withElement(element: ColorableElement, config: ElementColorConfig): PanelThemeColorsConfig = when (element) {
        ColorableElement.SLIDER_COLOR -> copy(sliderColor = config)
        ColorableElement.CARD_BACKGROUND -> copy(cardBackgroundColor = config)
    }
}

@Immutable
data class VolumePanelConfig(
    val isReplacementEnabled: Boolean = true,
    val selectedStyle: VolumeStyle = VolumeStyle.ANDROID_PIE,
    val panelEdge: PanelEdge = PanelEdge.RIGHT,
    val orientation: PanelOrientation = PanelOrientation.VERTICAL,
    val verticalOffsetFraction: Float = 0.30f,
    val cornerRadiusDp: Float = 12f,
    val panelThicknessDp: Float = 54f,
    val panelLengthDp: Float = 244f,
    val accentPreset: AccentPreset = AccentPreset.DYNAMIC_MONET,
    val panelOpacity: Float = 1.0f,
    val backdropDimAlpha: Float = 0.0f,
    val showPercentage: Boolean = false,
    val showStreamLabel: Boolean = false,
    val autoDismissMs: Long = 3000L,
    val defaultKeyStream: DefaultKeyStream = DefaultKeyStream.SMART,
    val hapticFeedback: Boolean = true,
    val expandableStreams: Boolean = true,
    val showRingerModeButton: Boolean = true,
    val showEqualizerButton: Boolean = true,
    val showMediaPlaybackButton: Boolean = true,
    val holdToChangeVolume: Boolean = true,
    val squareButtons: Boolean = false,
    val horizontalPieFullCardBottomButtons: Boolean = false,
    val sliderStyle: SliderStyle = SliderStyle.PANEL_DEFAULT,
    val m3Slider: M3SliderConfig = M3SliderConfig(),
    val straightSlider: StraightSliderConfig = StraightSliderConfig(),
    val wavySlider: WavySliderConfig = WavySliderConfig(),
    val android12Slider: Android12SliderConfig = Android12SliderConfig(),
    val fullCardSlider: FullCardSliderConfig = FullCardSliderConfig(),
    val lightElementColors: PanelThemeColorsConfig = PanelThemeColorsConfig(),
    val darkElementColors: PanelThemeColorsConfig = PanelThemeColorsConfig(
        sliderColor = ElementColorConfig(customColorArgb = 0xFF8EC5FF.toInt()),
        cardBackgroundColor = ElementColorConfig(customColorArgb = 0xFF2B2D33.toInt()),
    ),
) {
    fun requiredHorizontalRowHeightDp(baseHeightDp: Float): Float = when (sliderStyle) {
        SliderStyle.M3 -> maxOf(
            baseHeightDp,
            maxOf(m3Slider.dragHandleHeightDp, m3Slider.activeTrackThicknessDp) + 6f,
        )
        SliderStyle.ANDROID_12 -> maxOf(baseHeightDp, android12Slider.inactiveTrackThicknessDp + 4f)
        SliderStyle.STRAIGHT -> maxOf(baseHeightDp, straightSlider.thumbRadiusDp * 2f + 10f)
        SliderStyle.WAVY -> maxOf(
            baseHeightDp,
            maxOf(wavySlider.thumbRadiusDp * 2f, wavySlider.waveAmplitudeDp * 2f + wavySlider.activeTrackThicknessDp) + 10f,
        )
        SliderStyle.FULL_CARD -> maxOf(baseHeightDp, 48f)
        SliderStyle.PANEL_DEFAULT -> baseHeightDp
    }
}

@Immutable
data class StreamVolumeState(
    val kind: AudioStreamKind,
    val current: Int,
    val max: Int,
) {
    val fraction: Float
        get() = if (max <= 0) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)

    val percent: Int
        get() = (fraction * 100f).toInt().coerceIn(0, 100)
}

@Immutable
data class LiveAudioSnapshot(
    val streams: Map<AudioStreamKind, StreamVolumeState> = emptyMap(),
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val activeStream: AudioStreamKind = AudioStreamKind.MEDIA,
) {
    fun stateFor(kind: AudioStreamKind): StreamVolumeState =
        streams[kind] ?: StreamVolumeState(kind = kind, current = 6, max = 15)
}

@Immutable
data class EqualizerBandState(
    val bandIndex: Int,
    val label: String,
    val centerFreqHz: Int,
    val minLevelMb: Int,
    val maxLevelMb: Int,
    val levelMb: Int,
) {
    val fraction: Float
        get() {
            val range = (maxLevelMb - minLevelMb).coerceAtLeast(1)
            return ((levelMb - minLevelMb).toFloat() / range.toFloat()).coerceIn(0f, 1f)
        }
}

@Immutable
data class EqualizerUiState(
    val isEnabled: Boolean = true,
    val isHardwareAttached: Boolean = false,
    val presets: List<String> = DEFAULT_PRESETS,
    val selectedPresetIndex: Int = 0,
    val bands: List<EqualizerBandState> = defaultBands(),
) {
    val selectedPresetLabel: String
        get() = presets.getOrNull(selectedPresetIndex) ?: "Custom"

    companion object {
        val DEFAULT_PRESETS = listOf("Flat", "Bass", "Vocal", "Treble", "Rock")

        fun defaultBands(): List<EqualizerBandState> = listOf(
            EqualizerBandState(0, "60Hz", 60, -1500, 1500, 0),
            EqualizerBandState(1, "230Hz", 230, -1500, 1500, 0),
            EqualizerBandState(2, "910Hz", 910, -1500, 1500, 0),
            EqualizerBandState(3, "3.6k", 3600, -1500, 1500, 0),
            EqualizerBandState(4, "14k", 14000, -1500, 1500, 0),
        )
    }
}

@Immutable
data class MediaPlaybackUiState(
    val isPlaying: Boolean = false,
    val activeOutputLabel: String = "Speaker",
    val trackTitle: String? = null,
    val artistName: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val lastPositionUpdateElapsedMs: Long = 0L,
    val hasNotificationAccess: Boolean = false,
    val hasActiveSession: Boolean = false,
    val canSeek: Boolean = false,
) {
    fun effectivePositionMs(nowElapsedMs: Long): Long {
        if (durationMs <= 0L) return 0L
        val base = positionMs.coerceIn(0L, durationMs)
        if (!isPlaying || lastPositionUpdateElapsedMs <= 0L) {
            return base
        }
        val delta = ((nowElapsedMs - lastPositionUpdateElapsedMs).coerceAtLeast(0L) * playbackSpeed.coerceAtLeast(0f)).toLong()
        return (base + delta).coerceIn(0L, durationMs)
    }

    fun progressFraction(nowElapsedMs: Long): Float {
        if (durationMs <= 0L) return 0f
        return (effectivePositionMs(nowElapsedMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }
}
