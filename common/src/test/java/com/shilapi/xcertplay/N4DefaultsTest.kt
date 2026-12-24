package com.shilapi.xcertplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** The defaults N4Carplay changes from DiPlay, on a fresh install. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class N4DefaultsTest {
    private val context = RuntimeEnvironment.getApplication()

    @Before fun freshInstall() {
        context.getSharedPreferences("xcertplay_airplay", android.content.Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test fun aFreshInstallUsesTheMeasuredVideoSettings() {
        assertEquals(60, AirPlayPersistence.loadFps(context))
        assertEquals(150, AirPlayPersistence.loadDisplayScalePercent(context))
        assertTrue(AirPlayPersistence.loadSmoothVideo(context))
        assertTrue(AirPlayPersistence.loadDirectVideoOutput(context))
        assertTrue(AirPlayPersistence.loadLowLatencyDecoder(context))
    }

    @Test fun aScaleSavedByTheOlderSettingWinsOverTheDefault() {
        AirPlayPersistence.saveDisplayScaleTenths(context, 8)
        assertEquals(80, AirPlayPersistence.loadDisplayScalePercent(context))
    }

    // A host whose fields disagree with the saved settings before its first view exists rebuilds itself in a loop.
    @Test fun aNewHostStartsWithTheSavedVideoOutput() {
        val host = Robolectric.buildActivity(CarPlayHostActivity::class.java).get()
        assertEquals(AirPlayPersistence.loadSmoothVideo(host), ReflectionHelpers.getField<Boolean>(host, "smoothVideo"))
        assertEquals(AirPlayPersistence.loadDirectVideoOutput(host),
            ReflectionHelpers.getField<Boolean>(host, "directVideoOutput"))
    }
}
