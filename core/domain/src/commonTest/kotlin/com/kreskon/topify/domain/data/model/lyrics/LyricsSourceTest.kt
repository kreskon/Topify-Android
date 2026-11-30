package com.kreskon.topify.domain.data.model.lyrics

import kotlin.test.Test
import kotlin.test.assertEquals

class LyricsSourceTest {
    private fun ids(setting: String?) = LyricsSource.encode(LyricsSource.order(setting))

    @Test
    fun orderDropsUnknownIdsAndAddsTheRest() {
        assertEquals("topify,boidu,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids(null))
        // SimpMusic's id, from an order saved before it went, is dropped like any unknown one.
        // Topify, not named yet, goes first; the rest that aren't named go last.
        assertEquals("topify,lrclib,-boidu,unison,lyricsplus,youtube,netease,qq,kugou", ids("lrclib, -boidu,simpmusic,lrclib"))
        // Named, it stays where the user put it, on or off.
        assertEquals("lrclib,topify,boidu,unison,lyricsplus,youtube,netease,qq,kugou", ids("lrclib,topify,boidu"))
        assertEquals("boidu,-topify,unison,lyricsplus,lrclib,youtube,netease,qq,kugou", ids("boidu,-topify"))
    }

    @Test
    fun everySourceOffStaysOffWhenAReleaseAddsOne() {
        assertEquals(
            "-topify,-boidu,-lyricsplus,-lrclib,-youtube,-netease,-qq,-kugou,-unison",
            ids("-boidu,-lyricsplus,-lrclib,-youtube,-simpmusic,-netease,-qq,-kugou"),
        )
    }
}
