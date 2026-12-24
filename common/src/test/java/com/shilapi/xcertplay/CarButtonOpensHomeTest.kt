package com.shilapi.xcertplay

import android.os.Looper
import com.shilapi.xcertplay.airplay.AirPlayConfig
import com.shilapi.xcertplay.airplay.AirPlayDisplayConfig
import com.shilapi.xcertplay.airplay.AirPlayIdentity
import com.shilapi.xcertplay.airplay.AirPlayMediaHandler
import com.shilapi.xcertplay.airplay.AirPlaySession
import com.shilapi.xcertplay.airplay.AirPlaySessionListener
import com.shilapi.xcertplay.airplay.PairingStore
import java.net.Socket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** On a phone the launcher in place of CarPlay looks like a crash, so the car button opens N4Carplay's own home. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CarButtonOpensHomeTest {
    private val host = Robolectric.buildActivity(CarPlayHostActivity::class.java).get()

    @Test fun theCarButtonOpensTheAppsOwnHome() {
        tapCarButton(generation = ReflectionHelpers.getField(host, "restartGeneration"))
        val started = requireNotNull(shadowOf(host).nextStartedActivity)
        assertEquals(DiPlayActivity::class.java.name, started.component?.className)
        assertEquals("home", started.getStringExtra("page"))
        assertNull(shadowOf(host).nextStartedActivity)
    }

    @Test fun aReplacedConnectionOpensNothing() {
        tapCarButton(generation = ReflectionHelpers.getField<Int>(host, "restartGeneration") - 1)
        assertNull(shadowOf(host).nextStartedActivity)
    }

    @Test fun theButtonCarriesTheAppsName() = assertEquals("N4Carplay", AirPlayPersistence.loadOemLabel(host))

    private fun tapCarButton(generation: Int) {
        val listener = ReflectionHelpers.callInstanceMethod<AirPlaySessionListener>(
            host, "createSessionListener", ClassParameter.from(Int::class.javaPrimitiveType, generation))
        val session = AirPlaySession(
            Socket(), AirPlayConfig("test", "test", "", "1", AirPlayDisplayConfig(800, 480)),
            AirPlayIdentity.generate(), PairingStore(), null,
            object : AirPlaySessionListener {}, object : AirPlayMediaHandler {},
        )
        try {
            listener.onHostUiRequested(session)
            shadowOf(Looper.getMainLooper()).idle()
        } finally {
            session.close()
        }
    }
}
