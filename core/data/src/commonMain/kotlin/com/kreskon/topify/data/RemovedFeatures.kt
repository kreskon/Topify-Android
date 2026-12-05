package com.kreskon.topify.data

/**
 * What the features Topify removed (docs/CHANGES-TOPIFY.md) can have left on a phone. A backup
 * restored from the app Topify is a fork of brings it back, so it is cleared at every start, not
 * once; when there is nothing to clear this costs nothing.
 *
 * In a file only Topify has: scripts/rebrand.pl rewrites "limusic" to "topify" in every file an
 * upstream fix touches, and the original ids below have to stay as they are.
 */
internal object RemovedFeatures {
    /** String settings nothing reads any more. Add a removed feature's keys here. */
    val OBSOLETE_SETTINGS =
        listOf(
            // The original author's lyrics service: the anonymous account's session, under the key
            // the rebrand gave it and the original one.
            "topify_lyrics_token",
            "limusic_lyrics_token",
            // Device link: the pairing secret, the last room and this phone's id in it.
            "device_link",
            "device_link_last_room",
            "device_id",
        )

    /**
     * Deletes the lyrics cached from the removed lyrics service, a hand-picked one too: a cached
     * hit never expires, so those songs would never ask the providers that are left. Its id was
     * `limusic`, and `topify` between the rebrand and the removal.
     */
    const val DROP_CACHED_LYRICS = "DELETE FROM lyrics WHERE provider IN ('topify', 'limusic')"

    /**
     * Deletes the lyrics cached from Boidu, which Lrc.Red replaced: no source answers to its id any
     * more, so those songs showed no source chip and could not change source, search or retime. They
     * ask the sources that are left instead. A downloaded song keeps its copy, or it would have no
     * lyrics offline.
     */
    const val DROP_BOIDU_LYRICS =
        "DELETE FROM lyrics WHERE provider = 'boidu' AND videoId NOT IN (SELECT videoId FROM song WHERE downloadState = 3)"
}
