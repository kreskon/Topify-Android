package com.kreskon.topify.domain.data.model.browse.artist

import com.kreskon.topify.domain.data.model.searchResult.songs.Thumbnail
import com.kreskon.topify.domain.data.type.HomeContentType

data class ResultAlbum(
    val browseId: String,
    val isExplicit: Boolean,
    val thumbnails: List<Thumbnail>,
    val title: String,
    val year: String,
) : HomeContentType