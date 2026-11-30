package com.kreskon.topify.domain.data.model.browse.artist

import com.kreskon.topify.domain.data.model.searchResult.songs.Thumbnail
import com.kreskon.topify.domain.data.type.HomeContentType

data class ResultSingle(
    val browseId: String,
    val thumbnails: List<Thumbnail>,
    val title: String,
    val year: String,
) : HomeContentType