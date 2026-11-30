package com.kreskon.topify.domain.data.model.lyrics

import kotlin.test.Test
import kotlin.test.assertEquals

class LyricsSourceTest {
    private fun ids(setting: String?) = LyricsSource.encode(LyricsSource.order(setting))

    @Test
    fun orderDropsUnknownIdsAndAddsTheRest() {
        assertEquals("boidu,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids(null))
        // SimpMusic's id, from an order saved before it went, is dropped like any unknown one.
        // The rest that aren't named go last.
        assertEquals("lrclib,-boidu,unison,lyricsplus,youtube,netease,qq,kugou", ids("lrclib, -boidu,simpmusic,lrclib"))
    }

    @Test
    fun orderDropsTheRemovedLyricsService() {
        // Under the id the rebrand gave it and the original one, on or off, wherever it stood.
        assertEquals("lrclib,boidu,unison,lyricsplus,youtube,netease,qq,kugou", ids("lrclib,topify,boidu"))
        assertEquals("boidu,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids("boidu,-topify"))
        assertEquals("boidu,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids("limusic,boidu,unison"))
        // Alone and switched off, it leaves nothing named: every source is on, as on a fresh install.
        assertEquals("boidu,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids("-limusic"))
    }

    @Test
    fun everySourceOffStaysOffWhenAReleaseAddsOne() {
        assertEquals(
            "-boidu,-lyricsplus,-lrclib,-youtube,-netease,-qq,-kugou,-unison",
            ids("-boidu,-lyricsplus,-lrclib,-youtube,-simpmusic,-netease,-qq,-kugou"),
        )
    }
}
