package com.kreskon.topify.domain.data.model.lyrics

import com.kreskon.topify.domain.data.entities.LyricsEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LyricsRecheckTest {
    private val day = RECHECK_TOPIFY_SECS + 1
    private val week = RECHECK_OTHER_SECS + 1

    private fun cached(
        provider: String,
        syncType: String = "RICH_SYNCED",
        pinned: Boolean = false,
    ) = LyricsEntity("aaaaaaaaaaa", error = false, lines = null, syncType = syncType, provider = provider, fetchedAt = 1, pinned = pinned)

    private fun due(
        l: LyricsEntity,
        age: Long,
        setting: String? = null,
    ) = LyricsRecheck.due(l, age, LyricsSource.order(setting))

    @Test
    fun topifysOwnByRevisionAfterADay() {
        assertNull(due(cached("topify"), RECHECK_TOPIFY_SECS))
        assertEquals(LyricsRecheck.REVISION, due(cached("topify"), day))
    }

    @Test
    fun anotherSourceAsksAfterAWeekWhereTopifyWouldWin() {
        assertNull(due(cached("boidu"), day))
        assertEquals(LyricsRecheck.ASK, due(cached("boidu"), week))
        // Synced from a source above Topify: the walk would stop there again.
        assertNull(due(cached("lrclib", "LINE_SYNCED"), week, "lrclib,topify"))
        // Plain text from that same source: Topify's synced answer would win the walk.
        assertEquals(LyricsRecheck.ASK, due(cached("lrclib", "UNSYNCED"), week, "lrclib,topify"))
        // A source switched off since: whatever a walk finds now, it isn't that.
        assertEquals(LyricsRecheck.ASK, due(cached("lrclib", "LINE_SYNCED"), week, "-lrclib,topify"))
    }

    @Test
    fun neverPinnedNeverWithTopifyOff() {
        assertNull(due(cached("topify", pinned = true), week))
        assertNull(due(cached("boidu"), week, "-topify"))
        assertNull(due(cached("topify").copy(error = true), week))
    }
}
