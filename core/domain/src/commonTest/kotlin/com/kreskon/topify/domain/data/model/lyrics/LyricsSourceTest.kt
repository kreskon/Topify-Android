package com.kreskon.topify.domain.data.model.lyrics

import kotlin.test.Test
import kotlin.test.assertEquals

class LyricsSourceTest {
    private fun ids(setting: String?) = LyricsSource.encode(LyricsSource.order(setting))

    @Test
    fun orderDropsUnknownIdsAndAddsTheRest() {
        assertEquals("unison,lyricsplus,lrcred,lrclib,youtube,netease,qq,kugou", ids(null))
        // SimpMusic's and Boidu's ids, from an order saved before they went, are dropped like any unknown one.
        // The rest that aren't named go last.
        assertEquals("lrclib,-unison,lyricsplus,lrcred,youtube,netease,qq,kugou", ids("lrclib, -unison,boidu,simpmusic,lrclib"))
    }

    @Test
    fun orderDropsTheRemovedLyricsService() {
        // Under the id the rebrand gave it and the original one, on or off, wherever it stood.
        assertEquals("lrclib,unison,lyricsplus,lrcred,youtube,netease,qq,kugou", ids("lrclib,topify,unison"))
        assertEquals("unison,lyricsplus,lrcred,lrclib,youtube,netease,qq,kugou", ids("unison,-topify"))
        assertEquals("unison,lyricsplus,lrcred,lrclib,youtube,netease,qq,kugou", ids("limusic,unison,lyricsplus"))
        // Alone and switched off, it leaves nothing named: every source is on, as on a fresh install.
        assertEquals("unison,lyricsplus,lrcred,lrclib,youtube,netease,qq,kugou", ids("-limusic"))
    }

    @Test
    fun everySourceOffStaysOffWhenAReleaseAddsOne() {
        assertEquals(
            "-unison,-lyricsplus,-lrclib,-youtube,-netease,-qq,-kugou,-lrcred",
            ids("-unison,-boidu,-lyricsplus,-lrclib,-youtube,-simpmusic,-netease,-qq,-kugou"),
        )
    }
}
