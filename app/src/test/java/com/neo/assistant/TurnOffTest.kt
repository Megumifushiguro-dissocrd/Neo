package com.neo.assistant

import android.Manifest
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.neo.assistant.service.NeoService
import com.neo.assistant.voice.VoiceInput
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** "Turn off" must stop listening and stay off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TurnOffTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val app get() = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())

    @Before
    fun setUp() {
        ctx.getSharedPreferences("neo", Context.MODE_PRIVATE).edit().clear().commit()
        app.grantPermissions(Manifest.permission.RECORD_AUDIO)
        NeoService.resetForTest()
    }

    @Test
    fun turningOffStopsTheServiceWithoutStartingItAgain() {
        assertTrue(NeoService.start(ctx))
        assertTrue(Settings(ctx).switchedOn)
        app.clearStartedServices()

        NeoService.stop(ctx)
        assertFalse(Settings(ctx).switchedOn)
        assertNull("turning off must not start the service", app.nextStartedService)
    }

    @Test
    fun automaticStartsRespectTurnOff() {
        NeoService.stop(ctx)
        app.clearStartedServices()
        NeoService.startIfSwitchedOn(ctx) // e.g. phone control reconnecting, or boot
        assertNull(app.nextStartedService)

        NeoService.start(ctx)
        app.clearStartedServices()
        NeoService.startIfSwitchedOn(ctx)
        assertTrue(app.nextStartedService != null)
    }

    @Test
    fun aModelLoadFinishingAfterTurnOffDoesNotListenAgain() {
        val voice = VoiceInput(ctx) {}
        var readyCalled = false
        voice.load { readyCalled = true; voice.start() }
        voice.release() // turned off while the models were still loading
        Thread.sleep(300)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertFalse("no callback after release", readyCalled)

        voice.load { readyCalled = true }
        Thread.sleep(300)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertFalse(readyCalled)
    }

    @Test
    fun destroyedServiceIsOff() {
        val controller = Robolectric.buildService(NeoService::class.java).create()
        controller.destroy()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2))
        assertFalse(NeoService.running)
    }
}
