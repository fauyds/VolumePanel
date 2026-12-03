package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPreset
import com.example.model.Android12SliderConfig
import com.example.model.ColorableElement
import com.example.model.DefaultKeyStream
import com.example.model.ElementColorConfig
import com.example.model.ElementColorMode
import com.example.model.FullCardSliderConfig
import com.example.model.M3SliderConfig
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.PanelThemeColorsConfig
import com.example.model.SliderStyle
import com.example.model.StraightSliderConfig
import com.example.model.VolumePanelConfig
import com.example.model.VolumeStyle
import com.example.model.WavySliderConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.volumeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "volcraft_preferences"
)

class VolumePreferencesRepository(private val context: Context) {

    private object Keys {
        val REPLACEMENT_ENABLED = booleanPreferencesKey("replacement_enabled")
        val SELECTED_STYLE = stringPreferencesKey("selected_style")
        val PANEL_EDGE = stringPreferencesKey("panel_edge")
        val ORIENTATION = stringPreferencesKey("orientation")
        val VERTICAL_OFFSET = floatPreferencesKey("vertical_offset")
        val CORNER_RADIUS_DP = floatPreferencesKey("corner_radius_dp")
        val PANEL_THICKNESS_DP = floatPreferencesKey("panel_thickness_dp")
        val PANEL_LENGTH_DP = floatPreferencesKey("panel_length_dp")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val PANEL_OPACITY = floatPreferencesKey("panel_opacity")
        val BACKDROP_DIM_ALPHA = floatPreferencesKey("backdrop_dim_alpha")
        val SHOW_PERCENTAGE = booleanPreferencesKey("show_percentage")
        val SHOW_STREAM_LABEL = booleanPreferencesKey("show_stream_label")
        val AUTO_DISMISS_MS = longPreferencesKey("auto_dismiss_ms")
        val DEFAULT_KEY_STREAM = stringPreferencesKey("default_key_stream")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val EXPANDABLE_STREAMS = booleanPreferencesKey("expandable_streams")
        val SHOW_RINGER_MODE_BUTTON = booleanPreferencesKey("show_ringer_mode_button")
        val SHOW_EQUALIZER_BUTTON = booleanPreferencesKey("show_equalizer_button")
        val SHOW_MEDIA_PLAYBACK_BUTTON = booleanPreferencesKey("show_media_playback_button")
        val HOLD_TO_CHANGE_VOLUME = booleanPreferencesKey("hold_to_change_volume")
        val SQUARE_BUTTONS = booleanPreferencesKey("square_buttons")
        val HORIZONTAL_PIE_FULL_CARD_BOTTOM_BUTTONS = booleanPreferencesKey("horizontal_pie_full_card_bottom_buttons")
        val PIE_BOTTOM_EXTRA_TOOL_CARDS = booleanPreferencesKey("pie_bottom_extra_tool_cards")
        val EQUALIZER_BAND_COUNT = intPreferencesKey("equalizer_band_count")

        // Slider Style & Per-Style Parameters
        val SLIDER_STYLE = stringPreferencesKey("slider_style")

        val M3_ACTIVE_THICKNESS = floatPreferencesKey("m3_active_thickness")
        val M3_INACTIVE_THICKNESS = floatPreferencesKey("m3_inactive_thickness")
        val M3_OUTER_CORNER = floatPreferencesKey("m3_outer_corner")
        val M3_INNER_CORNER = floatPreferencesKey("m3_inner_corner")
        val M3_HANDLE_WIDTH = floatPreferencesKey("m3_handle_width")
        val M3_HANDLE_HEIGHT = floatPreferencesKey("m3_handle_height")
        val M3_HANDLE_GAP = floatPreferencesKey("m3_handle_gap")
        val M3_END_STOP = booleanPreferencesKey("m3_end_stop")

        val STRAIGHT_ACTIVE_THICKNESS = floatPreferencesKey("straight_active_thickness")
        val STRAIGHT_INACTIVE_THICKNESS = floatPreferencesKey("straight_inactive_thickness")
        val STRAIGHT_CORNER_RADIUS = floatPreferencesKey("straight_corner_radius")
        val STRAIGHT_THUMB_RADIUS = floatPreferencesKey("straight_thumb_radius")

        val WAVY_ACTIVE_THICKNESS = floatPreferencesKey("wavy_active_thickness")
        val WAVY_INACTIVE_THICKNESS = floatPreferencesKey("wavy_inactive_thickness")
        val WAVY_CORNER_RADIUS = floatPreferencesKey("wavy_corner_radius")
        val WAVY_AMPLITUDE = floatPreferencesKey("wavy_amplitude")
        val WAVY_WAVELENGTH = floatPreferencesKey("wavy_wavelength")
        val WAVY_THUMB_RADIUS = floatPreferencesKey("wavy_thumb_radius")
        val WAVY_RIPPLE_SPEED_MS = intPreferencesKey("wavy_ripple_speed_ms")

        val A12_INACTIVE_THICKNESS = floatPreferencesKey("a12_inactive_thickness")
        val A12_CORNER_RADIUS = floatPreferencesKey("a12_corner_radius")

        val FULL_CARD_INSET_PADDING = floatPreferencesKey("full_card_inset_padding")
        val FULL_CARD_CORNER_RADIUS = floatPreferencesKey("full_card_corner_radius")
        val FULL_CARD_INACTIVE_OPACITY = floatPreferencesKey("full_card_inactive_opacity")

        // Per-Element Accent Colors (Light & Dark)
        fun colorModeKey(isDark: Boolean, el: ColorableElement) =
            stringPreferencesKey("el_${if (isDark) "dark" else "light"}_${el.name.lowercase()}_mode")
        fun colorHueShiftKey(isDark: Boolean, el: ColorableElement) =
            floatPreferencesKey("el_${if (isDark) "dark" else "light"}_${el.name.lowercase()}_hue_shift")
        fun colorSatKey(isDark: Boolean, el: ColorableElement) =
            floatPreferencesKey("el_${if (isDark) "dark" else "light"}_${el.name.lowercase()}_sat")
        fun colorBrightKey(isDark: Boolean, el: ColorableElement) =
            floatPreferencesKey("el_${if (isDark) "dark" else "light"}_${el.name.lowercase()}_bright")
        fun colorCustomArgbKey(isDark: Boolean, el: ColorableElement) =
            intPreferencesKey("el_${if (isDark) "dark" else "light"}_${el.name.lowercase()}_argb")
    }

    private fun readElementColor(
        prefs: Preferences,
        isDark: Boolean,
        element: ColorableElement,
        defaultCustomArgb: Int,
    ): ElementColorConfig = ElementColorConfig(
        mode = ElementColorMode.fromId(prefs[Keys.colorModeKey(isDark, element)]),
        hueShiftDeg = prefs[Keys.colorHueShiftKey(isDark, element)] ?: 0f,
        saturationPct = prefs[Keys.colorSatKey(isDark, element)] ?: 100f,
        brightnessPct = prefs[Keys.colorBrightKey(isDark, element)] ?: 100f,
        customColorArgb = prefs[Keys.colorCustomArgbKey(isDark, element)] ?: defaultCustomArgb,
    )

    val configFlow: Flow<VolumePanelConfig> = context.volumeDataStore.data.map { prefs ->
        val style = VolumeStyle.fromId(prefs[Keys.SELECTED_STYLE])
        val storedOrientation = PanelOrientation.fromId(
            prefs[Keys.ORIENTATION] ?: style.defaultOrientation.id
        )
        val effectiveOrientation = if (style.supportsOrientationToggle) {
            storedOrientation
        } else {
            style.defaultOrientation
        }
        VolumePanelConfig(
            isReplacementEnabled = prefs[Keys.REPLACEMENT_ENABLED] ?: true,
            selectedStyle = style,
            panelEdge = PanelEdge.fromId(prefs[Keys.PANEL_EDGE]),
            orientation = effectiveOrientation,
            verticalOffsetFraction = prefs[Keys.VERTICAL_OFFSET] ?: 0.30f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: style.defaultCornerRadiusDp,
            panelThicknessDp = prefs[Keys.PANEL_THICKNESS_DP] ?: style.defaultThicknessDp,
            panelLengthDp = prefs[Keys.PANEL_LENGTH_DP] ?: style.defaultLengthDp,
            accentPreset = AccentPreset.fromId(prefs[Keys.ACCENT_PRESET]),
            panelOpacity = prefs[Keys.PANEL_OPACITY] ?: style.defaultOpacity,
            backdropDimAlpha = prefs[Keys.BACKDROP_DIM_ALPHA] ?: 0.0f,
            showPercentage = prefs[Keys.SHOW_PERCENTAGE] ?: false,
            showStreamLabel = prefs[Keys.SHOW_STREAM_LABEL] ?: false,
            autoDismissMs = prefs[Keys.AUTO_DISMISS_MS] ?: 3000L,
            defaultKeyStream = DefaultKeyStream.fromId(prefs[Keys.DEFAULT_KEY_STREAM]),
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            expandableStreams = prefs[Keys.EXPANDABLE_STREAMS] ?: true,
            showRingerModeButton = prefs[Keys.SHOW_RINGER_MODE_BUTTON] ?: true,
            showEqualizerButton = prefs[Keys.SHOW_EQUALIZER_BUTTON] ?: true,
            showMediaPlaybackButton = prefs[Keys.SHOW_MEDIA_PLAYBACK_BUTTON] ?: true,
            holdToChangeVolume = prefs[Keys.HOLD_TO_CHANGE_VOLUME] ?: true,
            squareButtons = prefs[Keys.SQUARE_BUTTONS] ?: false,
            horizontalPieFullCardBottomButtons = prefs[Keys.HORIZONTAL_PIE_FULL_CARD_BOTTOM_BUTTONS] ?: false,
            pieBottomExtraToolCards = prefs[Keys.PIE_BOTTOM_EXTRA_TOOL_CARDS] ?: false,
            equalizerBandCount = (prefs[Keys.EQUALIZER_BAND_COUNT] ?: 5).coerceIn(5, 10),
            sliderStyle = SliderStyle.fromId(prefs[Keys.SLIDER_STYLE]),
            m3Slider = M3SliderConfig(
                activeTrackThicknessDp = prefs[Keys.M3_ACTIVE_THICKNESS] ?: 16.0f,
                inactiveTrackThicknessDp = prefs[Keys.M3_INACTIVE_THICKNESS] ?: 15.0f,
                outerCornerRadiusDp = prefs[Keys.M3_OUTER_CORNER] ?: 16.0f,
                innerCornerRadiusDp = prefs[Keys.M3_INNER_CORNER] ?: 4.0f,
                dragHandleWidthDp = prefs[Keys.M3_HANDLE_WIDTH] ?: 4.0f,
                dragHandleHeightDp = prefs[Keys.M3_HANDLE_HEIGHT] ?: 40.0f,
                handleTrackGapDp = prefs[Keys.M3_HANDLE_GAP] ?: 4.0f,
                showEndStopIndicator = prefs[Keys.M3_END_STOP] ?: true,
            ),
            straightSlider = StraightSliderConfig(
                activeTrackThicknessDp = prefs[Keys.STRAIGHT_ACTIVE_THICKNESS] ?: 3.5f,
                inactiveTrackThicknessDp = prefs[Keys.STRAIGHT_INACTIVE_THICKNESS] ?: 3.0f,
                cornerRadiusDp = prefs[Keys.STRAIGHT_CORNER_RADIUS] ?: 0.0f,
                thumbRadiusDp = prefs[Keys.STRAIGHT_THUMB_RADIUS] ?: 7.5f,
            ),
            wavySlider = WavySliderConfig(
                activeTrackThicknessDp = prefs[Keys.WAVY_ACTIVE_THICKNESS] ?: 3.5f,
                inactiveTrackThicknessDp = prefs[Keys.WAVY_INACTIVE_THICKNESS] ?: 4.0f,
                cornerRadiusDp = prefs[Keys.WAVY_CORNER_RADIUS] ?: 4.0f,
                waveAmplitudeDp = prefs[Keys.WAVY_AMPLITUDE] ?: 3.5f,
                wavelengthDp = prefs[Keys.WAVY_WAVELENGTH] ?: 26.0f,
                thumbRadiusDp = prefs[Keys.WAVY_THUMB_RADIUS] ?: 7.5f,
                waveRippleSpeedMs = prefs[Keys.WAVY_RIPPLE_SPEED_MS] ?: 1300,
            ),
            android12Slider = Android12SliderConfig(
                inactiveTrackThicknessDp = prefs[Keys.A12_INACTIVE_THICKNESS] ?: 38.0f,
                cornerRadiusDp = prefs[Keys.A12_CORNER_RADIUS] ?: 19.0f,
            ),
            fullCardSlider = FullCardSliderConfig(
                insetPaddingDp = prefs[Keys.FULL_CARD_INSET_PADDING] ?: 0.0f,
                fillCornerRadiusDp = prefs[Keys.FULL_CARD_CORNER_RADIUS] ?: 0.0f,
                inactiveTrackOpacity = prefs[Keys.FULL_CARD_INACTIVE_OPACITY] ?: 0.14f,
            ),
            lightElementColors = PanelThemeColorsConfig(
                sliderColor = readElementColor(prefs, false, ColorableElement.SLIDER_COLOR, 0xFF1E568A.toInt()),
                cardBackgroundColor = readElementColor(prefs, false, ColorableElement.CARD_BACKGROUND, 0xFFECECEC.toInt()),
            ),
            darkElementColors = PanelThemeColorsConfig(
                sliderColor = readElementColor(prefs, true, ColorableElement.SLIDER_COLOR, 0xFF8EC5FF.toInt()),
                cardBackgroundColor = readElementColor(prefs, true, ColorableElement.CARD_BACKGROUND, 0xFF2B2D33.toInt()),
            ),
        )
    }

    suspend fun setReplacementEnabled(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.REPLACEMENT_ENABLED] = enabled }
    }

    suspend fun selectStyle(style: VolumeStyle, applyRecommendedGeometry: Boolean = true) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.SELECTED_STYLE] = style.id
            if (applyRecommendedGeometry) {
                prefs[Keys.CORNER_RADIUS_DP] = style.defaultCornerRadiusDp
                prefs[Keys.PANEL_THICKNESS_DP] = style.defaultThicknessDp
                prefs[Keys.PANEL_LENGTH_DP] = style.defaultLengthDp
                prefs[Keys.PANEL_OPACITY] = style.defaultOpacity
                prefs[Keys.ORIENTATION] = style.defaultOrientation.id
                prefs[Keys.ACCENT_PRESET] = style.defaultAccent.id
                prefs[Keys.VERTICAL_OFFSET] = if (!style.supportsOrientationToggle) 0.10f else 0.30f
                prefs[Keys.SLIDER_STYLE] = SliderStyle.PANEL_DEFAULT.id
            }
        }
    }

    suspend fun setPanelEdge(edge: PanelEdge) {
        context.volumeDataStore.edit { it[Keys.PANEL_EDGE] = edge.id }
    }

    suspend fun setOrientation(orientation: PanelOrientation) {
        context.volumeDataStore.edit { it[Keys.ORIENTATION] = orientation.id }
    }

    suspend fun setVerticalOffsetFraction(fraction: Float) {
        context.volumeDataStore.edit { it[Keys.VERTICAL_OFFSET] = fraction.coerceIn(0.10f, 0.85f) }
    }

    suspend fun setCornerRadiusDp(radiusDp: Float) {
        context.volumeDataStore.edit { it[Keys.CORNER_RADIUS_DP] = radiusDp.coerceIn(0f, 32f) }
    }

    suspend fun setPanelThicknessDp(thicknessDp: Float) {
        context.volumeDataStore.edit { it[Keys.PANEL_THICKNESS_DP] = thicknessDp.coerceIn(44f, 80f) }
    }

    suspend fun setPanelLengthDp(lengthDp: Float) {
        context.volumeDataStore.edit { it[Keys.PANEL_LENGTH_DP] = lengthDp.coerceIn(180f, 340f) }
    }

    suspend fun setPanelOpacity(opacity: Float) {
        context.volumeDataStore.edit { it[Keys.PANEL_OPACITY] = opacity.coerceIn(0.45f, 1.0f) }
    }

    suspend fun setBackdropDimAlpha(alpha: Float) {
        context.volumeDataStore.edit { it[Keys.BACKDROP_DIM_ALPHA] = alpha.coerceIn(0f, 0.55f) }
    }

    suspend fun setShowPercentage(show: Boolean) {
        context.volumeDataStore.edit { it[Keys.SHOW_PERCENTAGE] = show }
    }

    suspend fun setShowStreamLabel(show: Boolean) {
        context.volumeDataStore.edit { it[Keys.SHOW_STREAM_LABEL] = show }
    }

    suspend fun setAutoDismissMs(delayMs: Long) {
        context.volumeDataStore.edit { it[Keys.AUTO_DISMISS_MS] = delayMs }
    }

    suspend fun setDefaultKeyStream(stream: DefaultKeyStream) {
        context.volumeDataStore.edit { it[Keys.DEFAULT_KEY_STREAM] = stream.id }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setExpandableStreams(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.EXPANDABLE_STREAMS] = enabled }
    }

    suspend fun setShowRingerModeButton(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.SHOW_RINGER_MODE_BUTTON] = enabled }
    }

    suspend fun setShowEqualizerButton(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.SHOW_EQUALIZER_BUTTON] = enabled }
    }

    suspend fun setShowMediaPlaybackButton(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.SHOW_MEDIA_PLAYBACK_BUTTON] = enabled }
    }

    suspend fun setHoldToChangeVolume(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.HOLD_TO_CHANGE_VOLUME] = enabled }
    }

    suspend fun setSquareButtons(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.SQUARE_BUTTONS] = enabled }
    }

    suspend fun setHorizontalPieFullCardBottomButtons(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.HORIZONTAL_PIE_FULL_CARD_BOTTOM_BUTTONS] = enabled }
    }

    suspend fun setPieBottomExtraToolCards(enabled: Boolean) {
        context.volumeDataStore.edit { it[Keys.PIE_BOTTOM_EXTRA_TOOL_CARDS] = enabled }
    }

    suspend fun setEqualizerBandCount(count: Int) {
        context.volumeDataStore.edit { it[Keys.EQUALIZER_BAND_COUNT] = count.coerceIn(5, 10) }
    }

    suspend fun setSliderStyle(sliderStyle: SliderStyle) {
        context.volumeDataStore.edit { it[Keys.SLIDER_STYLE] = sliderStyle.id }
    }

    suspend fun updateM3SliderConfig(config: M3SliderConfig) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.M3_ACTIVE_THICKNESS] = config.activeTrackThicknessDp.coerceIn(4f, 32f)
            prefs[Keys.M3_INACTIVE_THICKNESS] = config.inactiveTrackThicknessDp.coerceIn(4f, 32f)
            prefs[Keys.M3_OUTER_CORNER] = config.outerCornerRadiusDp.coerceIn(0f, 24f)
            prefs[Keys.M3_INNER_CORNER] = config.innerCornerRadiusDp.coerceIn(0f, 16f)
            prefs[Keys.M3_HANDLE_WIDTH] = config.dragHandleWidthDp.coerceIn(2f, 10f)
            prefs[Keys.M3_HANDLE_HEIGHT] = config.dragHandleHeightDp.coerceIn(16f, 48f)
            prefs[Keys.M3_HANDLE_GAP] = config.handleTrackGapDp.coerceIn(0f, 12f)
            prefs[Keys.M3_END_STOP] = config.showEndStopIndicator
        }
    }

    suspend fun updateStraightSliderConfig(config: StraightSliderConfig) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.STRAIGHT_ACTIVE_THICKNESS] = config.activeTrackThicknessDp.coerceIn(1.5f, 12f)
            prefs[Keys.STRAIGHT_INACTIVE_THICKNESS] = config.inactiveTrackThicknessDp.coerceIn(1f, 12f)
            prefs[Keys.STRAIGHT_CORNER_RADIUS] = config.cornerRadiusDp.coerceIn(0f, 12f)
            prefs[Keys.STRAIGHT_THUMB_RADIUS] = config.thumbRadiusDp.coerceIn(3f, 14f)
        }
    }

    suspend fun updateWavySliderConfig(config: WavySliderConfig) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.WAVY_ACTIVE_THICKNESS] = config.activeTrackThicknessDp.coerceIn(1.5f, 12f)
            prefs[Keys.WAVY_INACTIVE_THICKNESS] = config.inactiveTrackThicknessDp.coerceIn(1f, 12f)
            prefs[Keys.WAVY_CORNER_RADIUS] = config.cornerRadiusDp.coerceIn(0f, 12f)
            prefs[Keys.WAVY_AMPLITUDE] = config.waveAmplitudeDp.coerceIn(0f, 10f)
            prefs[Keys.WAVY_WAVELENGTH] = config.wavelengthDp.coerceIn(12f, 56f)
            prefs[Keys.WAVY_THUMB_RADIUS] = config.thumbRadiusDp.coerceIn(3f, 14f)
            prefs[Keys.WAVY_RIPPLE_SPEED_MS] = config.waveRippleSpeedMs.coerceIn(400, 3000)
        }
    }

    suspend fun updateAndroid12SliderConfig(config: Android12SliderConfig) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.A12_INACTIVE_THICKNESS] = config.inactiveTrackThicknessDp.coerceIn(18f, 52f)
            prefs[Keys.A12_CORNER_RADIUS] = config.cornerRadiusDp.coerceIn(0f, 26f)
        }
    }

    suspend fun updateFullCardSliderConfig(config: FullCardSliderConfig) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.FULL_CARD_INSET_PADDING] = config.insetPaddingDp.coerceIn(0f, 10f)
            prefs[Keys.FULL_CARD_CORNER_RADIUS] = config.fillCornerRadiusDp.coerceIn(0f, 24f)
            prefs[Keys.FULL_CARD_INACTIVE_OPACITY] = config.inactiveTrackOpacity.coerceIn(0f, 0.45f)
        }
    }

    suspend fun resetSliderStyleDefaults(sliderStyle: SliderStyle) {
        when (sliderStyle) {
            SliderStyle.M3 -> updateM3SliderConfig(M3SliderConfig())
            SliderStyle.STRAIGHT -> updateStraightSliderConfig(StraightSliderConfig())
            SliderStyle.WAVY -> updateWavySliderConfig(WavySliderConfig())
            SliderStyle.ANDROID_12 -> updateAndroid12SliderConfig(Android12SliderConfig())
            SliderStyle.FULL_CARD -> updateFullCardSliderConfig(FullCardSliderConfig())
            SliderStyle.PANEL_DEFAULT -> Unit
        }
    }

    suspend fun updateElementColor(
        isDark: Boolean,
        element: ColorableElement,
        config: ElementColorConfig,
    ) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.colorModeKey(isDark, element)] = config.mode.id
            prefs[Keys.colorHueShiftKey(isDark, element)] = config.hueShiftDeg.coerceIn(-180f, 180f)
            prefs[Keys.colorSatKey(isDark, element)] = config.saturationPct.coerceIn(0f, 200f)
            prefs[Keys.colorBrightKey(isDark, element)] = config.brightnessPct.coerceIn(0f, 200f)
            prefs[Keys.colorCustomArgbKey(isDark, element)] = config.customColorArgb
        }
    }

    suspend fun resetThemeElementColors(isDark: Boolean) {
        val defaults = if (isDark) {
            PanelThemeColorsConfig(
                sliderColor = ElementColorConfig(customColorArgb = 0xFF8EC5FF.toInt()),
                cardBackgroundColor = ElementColorConfig(customColorArgb = 0xFF2B2D33.toInt()),
            )
        } else {
            PanelThemeColorsConfig()
        }
        context.volumeDataStore.edit { prefs ->
            ColorableElement.entries.forEach { element ->
                val d = defaults.forElement(element)
                prefs[Keys.colorModeKey(isDark, element)] = d.mode.id
                prefs[Keys.colorHueShiftKey(isDark, element)] = d.hueShiftDeg
                prefs[Keys.colorSatKey(isDark, element)] = d.saturationPct
                prefs[Keys.colorBrightKey(isDark, element)] = d.brightnessPct
                prefs[Keys.colorCustomArgbKey(isDark, element)] = d.customColorArgb
            }
        }
    }

    suspend fun resetFineTuningToStyleDefaults(style: VolumeStyle) {
        context.volumeDataStore.edit { prefs ->
            prefs[Keys.PANEL_EDGE] = PanelEdge.RIGHT.id
            prefs[Keys.ORIENTATION] = style.defaultOrientation.id
            prefs[Keys.VERTICAL_OFFSET] = if (!style.supportsOrientationToggle) 0.10f else 0.30f
            prefs[Keys.CORNER_RADIUS_DP] = style.defaultCornerRadiusDp
            prefs[Keys.PANEL_THICKNESS_DP] = style.defaultThicknessDp
            prefs[Keys.PANEL_LENGTH_DP] = style.defaultLengthDp
            prefs[Keys.ACCENT_PRESET] = style.defaultAccent.id
            prefs[Keys.PANEL_OPACITY] = style.defaultOpacity
            prefs[Keys.BACKDROP_DIM_ALPHA] = 0.0f
            prefs[Keys.SHOW_PERCENTAGE] = false
            prefs[Keys.SHOW_STREAM_LABEL] = false
            prefs[Keys.AUTO_DISMISS_MS] = 3000L
            prefs[Keys.DEFAULT_KEY_STREAM] = DefaultKeyStream.SMART.id
            prefs[Keys.HAPTIC_FEEDBACK] = true
            prefs[Keys.EXPANDABLE_STREAMS] = true
            prefs[Keys.SHOW_EQUALIZER_BUTTON] = true
            prefs[Keys.SHOW_MEDIA_PLAYBACK_BUTTON] = true
            prefs[Keys.HOLD_TO_CHANGE_VOLUME] = true
            prefs[Keys.SQUARE_BUTTONS] = false
            prefs[Keys.HORIZONTAL_PIE_FULL_CARD_BOTTOM_BUTTONS] = false
            prefs[Keys.PIE_BOTTOM_EXTRA_TOOL_CARDS] = false
            prefs[Keys.EQUALIZER_BAND_COUNT] = 5
            prefs[Keys.SLIDER_STYLE] = SliderStyle.PANEL_DEFAULT.id
        }
        resetThemeElementColors(isDark = false)
        resetThemeElementColors(isDark = true)
    }
}
