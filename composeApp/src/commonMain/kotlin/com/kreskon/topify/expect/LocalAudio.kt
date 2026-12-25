package com.kreskon.topify.expect

import com.kreskon.topify.utils.LocalAudio

/**
 * Every music file Android lists on this phone, except the ones Topify saved itself: those are in
 * Downloads. The one added last comes first. Null when it couldn't be asked.
 */
expect suspend fun readLocalAudio(): List<LocalAudio>?

/** Whether there is a picture at a [LocalAudio.cover] address: every file has the address, tagged with art or not. */
expect suspend fun hasLocalCover(cover: String): Boolean
