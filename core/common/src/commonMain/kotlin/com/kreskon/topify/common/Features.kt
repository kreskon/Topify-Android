package com.kreskon.topify.common

/** Features switched off for now, their code kept (docs/CHANGES-TOPIFY.md). */
object Features {
    /**
     * Listen Together waits for a Topify sync server: the only one there is belongs to the original
     * author. Off, nothing in the app opens its page, and a `topify://listen` link is not supported.
     */
    const val LISTEN_TOGETHER = false
}
