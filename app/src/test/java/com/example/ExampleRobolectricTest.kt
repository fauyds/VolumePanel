package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.VolumePreferencesRepository
import com.example.model.AccentPreset
import com.example.model.PanelEdge
import com.example.model.PanelOrientation
import com.example.model.VolumeStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("VolumePanel", appName)
    }

    @Test
    fun `pie style selection and fine tuning persist in datastore`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.selectStyle(VolumeStyle.ANDROID_PIE, applyRecommendedGeometry = true)
        repo.setPanelEdge(PanelEdge.LEFT)
        repo.setCornerRadiusDp(14f)

        val config = repo.configFlow.first()
        assertEquals(VolumeStyle.ANDROID_PIE, config.selectedStyle)
        assertEquals(PanelEdge.LEFT, config.panelEdge)
        assertEquals(PanelOrientation.VERTICAL, config.orientation)
        assertEquals(AccentPreset.DYNAMIC_MONET, config.accentPreset)
        assertEquals(14f, config.cornerRadiusDp)
        assertTrue(config.isReplacementEnabled)
    }

    @Test
    fun `android 8 style applies oreo defaults`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.selectStyle(VolumeStyle.ANDROID_8, applyRecommendedGeometry = true)
        repo.setOrientation(PanelOrientation.VERTICAL)

        val config = repo.configFlow.first()
        assertEquals(VolumeStyle.ANDROID_8, config.selectedStyle)
        assertEquals(PanelOrientation.HORIZONTAL, config.orientation)
        assertEquals(AccentPreset.DYNAMIC_MONET, config.accentPreset)
        assertEquals(4f, config.cornerRadiusDp)
        assertEquals(0.10f, config.verticalOffsetFraction)
        assertEquals(0f, config.selectedStyle.horizontalScreenGapDp)
        assertTrue(config.selectedStyle.pinnedToVeryTop)
        assertTrue(config.selectedStyle.edgeToEdgeTop)
    }

    @Test
    fun `android 6 style applies marshmallow defaults and stays horizontal`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.selectStyle(VolumeStyle.ANDROID_6, applyRecommendedGeometry = true)
        repo.setOrientation(PanelOrientation.VERTICAL)

        val config = repo.configFlow.first()
        assertEquals(VolumeStyle.ANDROID_6, config.selectedStyle)
        assertEquals(PanelOrientation.HORIZONTAL, config.orientation)
        assertEquals(AccentPreset.DYNAMIC_MONET, config.accentPreset)
        assertEquals(2f, config.cornerRadiusDp)
        assertEquals(0.10f, config.verticalOffsetFraction)
        assertEquals(8f, config.selectedStyle.horizontalScreenGapDp)
        assertTrue(config.selectedStyle.pinnedToVeryTop)
        assertTrue(config.selectedStyle.edgeToEdgeTop)
    }

    @Test
    fun `android 4_4_4 style applies kitkat holo defaults and stays horizontal`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.selectStyle(VolumeStyle.ANDROID_4_4, applyRecommendedGeometry = true)
        repo.setOrientation(PanelOrientation.VERTICAL)

        val config = repo.configFlow.first()
        assertEquals(VolumeStyle.ANDROID_4_4, config.selectedStyle)
        assertEquals(PanelOrientation.HORIZONTAL, config.orientation)
        assertEquals(AccentPreset.DYNAMIC_MONET, config.accentPreset)
        assertEquals(2f, config.cornerRadiusDp)
        assertEquals(0.10f, config.verticalOffsetFraction)
        assertEquals(16f, config.selectedStyle.horizontalScreenGapDp)
        assertTrue(config.expandableStreams)
    }

    @Test
    fun `slider style selection and parameter updates persist and reset`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.setSliderStyle(com.example.model.SliderStyle.WAVY)
        repo.updateWavySliderConfig(
            com.example.model.WavySliderConfig(
                activeTrackThicknessDp = 5.0f,
                waveAmplitudeDp = 6.0f,
                waveRippleSpeedMs = 900,
            ),
        )
        repo.updateM3SliderConfig(
            com.example.model.M3SliderConfig(
                activeTrackThicknessDp = 20.0f,
                showEndStopIndicator = false,
            ),
        )
        repo.updateAndroid12SliderConfig(
            com.example.model.Android12SliderConfig(
                inactiveTrackThicknessDp = 42.0f,
                cornerRadiusDp = 21.0f,
            ),
        )

        val updated = repo.configFlow.first()
        assertEquals(com.example.model.SliderStyle.WAVY, updated.sliderStyle)
        assertEquals(5.0f, updated.wavySlider.activeTrackThicknessDp)
        assertEquals(6.0f, updated.wavySlider.waveAmplitudeDp)
        assertEquals(900, updated.wavySlider.waveRippleSpeedMs)
        assertEquals(20.0f, updated.m3Slider.activeTrackThicknessDp)
        assertEquals(false, updated.m3Slider.showEndStopIndicator)
        assertEquals(42.0f, updated.android12Slider.inactiveTrackThicknessDp)

        repo.resetSliderStyleDefaults(com.example.model.SliderStyle.WAVY)
        val reset = repo.configFlow.first()
        assertEquals(3.5f, reset.wavySlider.activeTrackThicknessDp)
        assertEquals(1300, reset.wavySlider.waveRippleSpeedMs)
    }

    @Test
    fun `per element slider and card background colors persist independently per theme mode`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.updateElementColor(
            isDark = false,
            element = com.example.model.ColorableElement.SLIDER_COLOR,
            config = com.example.model.ElementColorConfig(
                mode = com.example.model.ElementColorMode.PRIMARY,
                hueShiftDeg = 25f,
                saturationPct = 120f,
                brightnessPct = 95f,
            ),
        )
        repo.updateElementColor(
            isDark = true,
            element = com.example.model.ColorableElement.CARD_BACKGROUND,
            config = com.example.model.ElementColorConfig(
                mode = com.example.model.ElementColorMode.CUSTOM,
                customColorArgb = 0xFF2196F3.toInt(),
            ),
        )

        val updated = repo.configFlow.first()
        assertEquals(com.example.model.ElementColorMode.PRIMARY, updated.lightElementColors.sliderColor.mode)
        assertEquals(25f, updated.lightElementColors.sliderColor.hueShiftDeg)
        assertEquals(com.example.model.ElementColorMode.DEFAULT, updated.darkElementColors.sliderColor.mode)
        assertEquals(com.example.model.ElementColorMode.CUSTOM, updated.darkElementColors.cardBackgroundColor.mode)
        assertEquals(0xFF2196F3.toInt(), updated.darkElementColors.cardBackgroundColor.customColorArgb)

        repo.resetThemeElementColors(isDark = true)
        val afterDarkReset = repo.configFlow.first()
        assertEquals(com.example.model.ElementColorMode.DEFAULT, afterDarkReset.darkElementColors.cardBackgroundColor.mode)
        assertEquals(com.example.model.ElementColorMode.PRIMARY, afterDarkReset.lightElementColors.sliderColor.mode)
    }

    @Test
    fun `adjusting secondary stream preserves activeStream so sliders do not rearrange`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = com.example.data.SystemAudioController(context)

        val updated = controller.setStreamFraction(
            kind = com.example.model.AudioStreamKind.ALARM,
            fraction = 0.6f,
            hapticFeedback = false,
            activeStream = com.example.model.AudioStreamKind.MEDIA,
        )
        assertEquals(com.example.model.AudioStreamKind.MEDIA, updated.activeStream)

        val muted = controller.toggleMuteStream(
            kind = com.example.model.AudioStreamKind.RING,
            hapticFeedback = false,
            activeStream = com.example.model.AudioStreamKind.MEDIA,
        )
        assertEquals(com.example.model.AudioStreamKind.MEDIA, muted.activeStream)
    }

    @Test
    fun `full card slider style and parameters persist and reset`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VolumePreferencesRepository(context)

        repo.setSliderStyle(com.example.model.SliderStyle.FULL_CARD)
        repo.updateFullCardSliderConfig(
            com.example.model.FullCardSliderConfig(
                insetPaddingDp = 4.0f,
                fillCornerRadiusDp = 12.0f,
                inactiveTrackOpacity = 0.25f,
            ),
        )

        val updated = repo.configFlow.first()
        assertEquals(com.example.model.SliderStyle.FULL_CARD, updated.sliderStyle)
        assertEquals(4.0f, updated.fullCardSlider.insetPaddingDp)
        assertEquals(12.0f, updated.fullCardSlider.fillCornerRadiusDp)
        assertEquals(0.25f, updated.fullCardSlider.inactiveTrackOpacity)

        repo.resetSliderStyleDefaults(com.example.model.SliderStyle.FULL_CARD)
        val reset = repo.configFlow.first()
        assertEquals(0.0f, reset.fullCardSlider.insetPaddingDp)
        assertEquals(0.0f, reset.fullCardSlider.fillCornerRadiusDp)
        assertEquals(0.14f, reset.fullCardSlider.inactiveTrackOpacity)
    }

    @Test
    fun `accessibility service intercepts hardware volume keys`() {
        val controller = org.robolectric.Robolectric.buildService(
            com.example.service.VolumePanelAccessibilityService::class.java,
        ).create()
        val service = controller.get()

        val downEvent = android.view.KeyEvent(
            android.view.KeyEvent.ACTION_DOWN,
            android.view.KeyEvent.KEYCODE_VOLUME_UP,
        )
        val method = com.example.service.VolumePanelAccessibilityService::class.java
            .getDeclaredMethod("onKeyEvent", android.view.KeyEvent::class.java)
        method.isAccessible = true
        val handled = method.invoke(service, downEvent) as Boolean
        assertTrue(handled)

        val nonVolumeEvent = android.view.KeyEvent(
            android.view.KeyEvent.ACTION_DOWN,
            android.view.KeyEvent.KEYCODE_HOME,
        )
        val nonVolumeHandled = method.invoke(service, nonVolumeEvent) as Boolean
        assertEquals(false, nonVolumeHandled)

        controller.destroy()
    }
}
