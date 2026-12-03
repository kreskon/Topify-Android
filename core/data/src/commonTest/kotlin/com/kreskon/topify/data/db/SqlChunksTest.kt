package com.kreskon.topify.data.db

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Upstream #76: a kept playlist past 999 songs looked up its songs in one `IN (:list)`, which
// SQLite on Android 8 to 11 refuses, so offline it did not show them.
class SqlChunksTest {
    @Test
    fun aLongListIsAskedForInPiecesSQLiteTakes() {
        val ids = (0 until 2_000).map { "v$it" }
        val asked = mutableListOf<List<String>>()
        val found =
            inChunks(ids) { part ->
                asked += part
                part.map { it.uppercase() }
            }
        assertTrue(asked.all { it.size <= 999 }, "every query stays under the 999-variable limit")
        assertEquals(ids, asked.flatten(), "every id asked for once, in order")
        assertEquals(ids.map { it.uppercase() }, found)
    }

    @Test
    fun anEmptyListAsksNothing() {
        var calls = 0
        val found =
            inChunks(emptyList()) {
                calls++
                emptyList<String>()
            }
        assertEquals(emptyList(), found)
        assertEquals(0, calls)
    }
}
