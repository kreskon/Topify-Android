package com.kreskon.topify.baselineprofile

import android.content.Intent
import android.net.Uri
import android.widget.EditText
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Drives the app through what a listener does most and records which classes and methods ran, so
 * Android compiles them ahead of time instead of interpreting them. Outside the Play Store,
 * profileinstaller only writes the profile; the phone compiles it at its next background dexopt
 * (idle, charging), and until then only the startup profile's dex layout helps. Run with
 * `./gradlew :androidApp:generateBaselineProfile` (an emulator or a rooted device attached, online:
 * the feed, the search and the song come from YouTube Music).
 *
 * The app has no test tags, so the steps find things by their English text, by a `topify://` link
 * or by where they sit on a phone screen. A step whose target is missing is skipped: the profile is
 * then only thinner, never wrong.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    /** A cold start up to Home's feed: the Startup Profile (dex layout) and part of the Baseline Profile. */
    @Test
    fun startup() =
        rule.collect(packageName = PACKAGE, maxIterations = MAX_ITERATIONS, includeInStartupProfile = true) {
            pressHome()
            startActivityAndWait()
            waitForHome()
        }

    /** Browsing, searching, a long playlist, playback and the player in its Classic and Immersive styles. */
    @Test
    fun journeys() =
        rule.collect(packageName = PACKAGE, maxIterations = MAX_ITERATIONS) {
            pressHome()
            startActivityAndWait()
            waitForHome()
            flingList(times = 4)

            search()
            flingList(times = 3)

            open("topify://playlist?list=$PLAYLIST")
            device.wait(Until.hasObject(By.textContains("songs")), TIMEOUT)
            flingList(times = 5)
            device.pressBack()

            tab("Library")
            flingList(times = 2)

            tab("Home")
            open("topify://watch?v=$SONG_ID")
            if (device.wait(Until.hasObject(By.text(SONG_TITLE)), TIMEOUT)) {
                player()
                if (playerStyle("Immersive")) {
                    player()
                    playerStyle("Classic")
                }
            }
        }

    private fun MacrobenchmarkScope.waitForHome() {
        device.wait(Until.hasObject(By.text("Shortcuts")), TIMEOUT)
        device.waitForIdle()
    }

    /** A `topify://` link, delivered to the running activity. */
    private fun MacrobenchmarkScope.open(link: String) {
        startActivityAndWait(Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(PACKAGE))
        device.waitForIdle()
    }

    /** A bottom bar tab: the lowest thing on screen with that label. */
    private fun MacrobenchmarkScope.tab(label: String) {
        device.findObjects(By.text(label)).maxByOrNull { it.visibleBounds.top }?.click()
        device.waitForIdle()
    }

    private fun MacrobenchmarkScope.flingList(times: Int) {
        val x = device.displayWidth / 2
        val top = device.displayHeight / 4
        val bottom = device.displayHeight * 3 / 4
        repeat(times) {
            device.swipe(x, bottom, x, top, FLING_STEPS)
            device.waitForIdle()
        }
        repeat(times) {
            device.swipe(x, top, x, bottom, FLING_STEPS)
            device.waitForIdle()
        }
    }

    private fun MacrobenchmarkScope.search() {
        tab("Search")
        val field = device.wait(Until.findObject(By.clazz(EditText::class.java)), TIMEOUT) ?: return
        field.click()
        field.text = "daft punk"
        device.pressEnter()
        device.wait(Until.hasObject(By.text("Songs")), TIMEOUT)
        // The keyboard stays up over the results.
        if ("mInputShown=true" in device.executeShellCommand("dumpsys input_method")) device.pressBack()
        device.waitForIdle()
    }

    /** The full player: opened from the mini player, covers swiped both ways, the sheet dragged shut. */
    private fun MacrobenchmarkScope.player() {
        val x = device.displayWidth / 2
        val cover = device.displayHeight / 3
        repeat(2) {
            val miniPlayer = device.wait(Until.findObject(By.text(SONG_TITLE)), TIMEOUT) ?: return
            miniPlayer.click()
            device.waitForIdle()
            device.swipe(device.displayWidth * 4 / 5, cover, device.displayWidth / 5, cover, FLING_STEPS)
            Thread.sleep(SETTLE_MS)
            device.swipe(device.displayWidth / 5, cover, device.displayWidth * 4 / 5, cover, FLING_STEPS)
            Thread.sleep(SETTLE_MS)
            device.swipe(x, device.displayHeight / 5, x, device.displayHeight * 4 / 5, FLING_STEPS)
            Thread.sleep(SETTLE_MS)
            // Still open (the drag started on something that takes it): close it the other way.
            if (device.hasObject(By.text("Now Playing"))) device.pressBack()
        }
    }

    /** Settings, Appearance, then the Now Playing style called [name]. False when it wasn't reached. */
    private fun MacrobenchmarkScope.playerStyle(name: String): Boolean {
        tab("Home")
        val x = device.displayWidth / 2
        // Home's bar hides while the list is scrolled down; its Settings button has no label.
        device.swipe(x, device.displayHeight / 3, x, device.displayHeight * 2 / 3, FLING_STEPS)
        device.waitForIdle()
        device.click(device.displayWidth * 93 / 100, device.displayHeight * 96 / 1000)
        val appearance = device.wait(Until.findObject(By.text("Appearance")), TIMEOUT)
        if (appearance == null) {
            device.pressBack()
            return false
        }
        appearance.click()
        device.wait(Until.hasObject(By.text("THEME")), TIMEOUT)
        var found = false
        for (i in 0 until MAX_SETTINGS_SWIPES) {
            val style = device.findObject(By.text(name))
            if (style != null && style.visibleBounds.bottom < device.displayHeight * 4 / 5) {
                // The label is not the button: the sketch above it is.
                device.click(style.visibleCenter.x, style.visibleBounds.top - device.displayWidth / 8)
                found = true
                break
            }
            device.swipe(x, device.displayHeight * 2 / 3, x, device.displayHeight / 3, SCROLL_STEPS)
            device.waitForIdle()
        }
        device.pressBack()
        device.pressBack()
        device.waitForIdle()
        return found
    }

    private companion object {
        // The id is the same in every build type (androidApp/build.gradle.kts).
        const val PACKAGE = "com.kreskon.topify"
        const val MAX_ITERATIONS = 6
        const val TIMEOUT = 15_000L
        const val SETTLE_MS = 1_500L
        const val FLING_STEPS = 12
        const val SCROLL_STEPS = 40
        const val MAX_SETTINGS_SWIPES = 10

        // YouTube Charts' "Top 100 Songs Global": public, and always about a hundred rows long.
        const val PLAYLIST = "PL4fGSI1pDJn6puJdseH2Rt9sMvt9E2M4i"
        const val SONG_ID = "wU26xVT_vBU"
        const val SONG_TITLE = "One More Time (Radio Edit)"
    }
}
