package com.kreskon.topify.domain.data.model.mood.genre

import com.kreskon.topify.domain.data.model.searchResult.songs.Thumbnail
import com.kreskon.topify.domain.data.type.HomeContentType

data class Content(
    val playlistBrowseId: String,
    val thumbnail: List<Thumbnail>?,
    val title: Title,
) : HomeContentType