package com.kreskon.topify.utils

/**
 * Whose app this is and whose work it is built on, for Settings > About, the credits screen and
 * the footer under long pages.
 *
 * Topify for Android is a fork of Limusic for Android by SimoHypers, itself a fork of SimpMusic by
 * maxrave-dev, all three under GPL-3.0.
 *
 * These names live here, in a file only Topify has, and not in strings.xml or in a file upstream
 * has too: scripts/rebrand.pl rewrites "Limusic" to "Topify" in every file an upstream fix touches,
 * which would turn the credit into "based on Topify" and its link into our own repository.
 */
object TopifyCredits {
    const val DEVELOPER_URL = "https://github.com/kreskon"
    const val WEBSITE_URL = "https://topify.kreskon.com/"
    const val SOURCE_URL = "https://github.com/kreskon/Topify-Android"

    /** Kreskon's status page: whether Topify's own servers (sync, device link) are up. */
    const val STATUS_URL = "https://status.kreskon.com/"

    /** The app Topify for Android is a fork of. */
    const val LIMUSIC = "Limusic for Android"
    const val LIMUSIC_AUTHOR = "SimoHypers"
    const val LIMUSIC_URL = "https://github.com/SimoHypers/limusic-android"

    /** The app Limusic for Android is a fork of. */
    const val SIMPMUSIC = "SimpMusic"
    const val SIMPMUSIC_AUTHOR = "maxrave-dev"
    const val SIMPMUSIC_URL = "https://github.com/maxrave-dev/SimpMusic"
}
