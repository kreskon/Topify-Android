package com.kreskon.topify.kotlinytmusicscraper.pages

import com.kreskon.topify.kotlinytmusicscraper.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)