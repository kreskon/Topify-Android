package com.kreskon.topify.domain.mediaservice

import kotlin.test.Test
import kotlin.test.assertEquals

class LoudnessTest {
    @Test
    fun aLoudTrackIsTurnedDownAndAQuietOneUp() {
        assertEquals(-800, normalizeGainMb(8f))
        assertEquals(350, normalizeGainMb(-3.5f))
        assertEquals(0, normalizeGainMb(null), "no loudness known, no change")
        assertEquals(0, normalizeGainMb(25f), "a reading past 20 dB is not trusted")
    }

    // Upstream #79: at the start of a crossfade the outgoing track still plays near full on the
    // session all players share, so the incoming track's gain must not make it louder.
    @Test
    fun duringACrossfadeTheSessionTakesTheQuieterGain() {
        assertEquals(-800, gainDuringFade(currentMb = -800, nextMb = -200))
        assertEquals(-900, gainDuringFade(currentMb = -300, nextMb = -900), "a louder next track is turned down at once")
    }

    @Test
    fun afterTheFadeTheGainRisesInSteps() {
        assertEquals(listOf(-700, -600, -500, -400, -300, -200), gainSteps(fromMb = -800, toMb = -200, stepMb = 100))
        assertEquals(listOf(-650, -500, -350, -200), gainSteps(fromMb = -800, toMb = -200, stepMb = 150))
        assertEquals(listOf(-200), gainSteps(fromMb = -250, toMb = -200, stepMb = 100), "a small change is one step")
        assertEquals(listOf(-900), gainSteps(fromMb = -300, toMb = -900, stepMb = 100), "turning down is never stepped")
        assertEquals(emptyList(), gainSteps(fromMb = -200, toMb = -200, stepMb = 100))
    }
}
