package com.kreskon.topify.domain.data.model.lyrics

import com.kreskon.topify.domain.data.entities.LyricsEntity

/** How old a cached Topify lyric gets before its revision is looked at again: an edit approved since should reach people who already have the song. */
const val RECHECK_TOPIFY_SECS = 24 * 3600L

/** How old any other cached lyric gets before Topify is asked whether it has the song by now. */
const val RECHECK_OTHER_SECS = 7 * 24 * 3600L

/** What a cached lyric is due, desktop's `recheck_due`. */
enum class LyricsRecheck {
    /** Topify's own lyric: has its revision moved? */
    REVISION,

    /** Another source's lyric: does Topify have the song by now? */
    ASK,
    ;

    companion object {
        /**
         * Whether a cached lyric of this age is due a look at Topify. Never a pinned one (picked by
         * hand or nudged: the user's, not a cache), never a "none found" verdict, and never with
         * the Topify source switched off. Another source's lyric asks only where a fresh walk down
         * [order] would pick Topify's word-by-word answer over it: Topify sits above that source,
         * or the lyric is plain text, which the walk doesn't stop at.
         */
        fun due(
            l: LyricsEntity,
            ageSecs: Long,
            order: List<Pair<LyricsSource, Boolean>>,
        ): LyricsRecheck? {
            fun at(s: LyricsSource?) = order.indexOfFirst { it.first == s && it.second }.takeIf { it >= 0 }
            val topify = at(LyricsSource.TOPIFY) ?: return null
            if (l.pinned || l.error || l.fetchedAt <= 0) return null
            if (l.provider == LyricsSource.TOPIFY.id) return REVISION.takeIf { ageSecs > RECHECK_TOPIFY_SECS }
            val settles = l.syncType != null && l.syncType != "UNSYNCED"
            val wins = !settles || at(LyricsSource.fromId(l.provider))?.let { topify < it } ?: true
            return ASK.takeIf { wins && ageSecs > RECHECK_OTHER_SECS }
        }
    }
}
