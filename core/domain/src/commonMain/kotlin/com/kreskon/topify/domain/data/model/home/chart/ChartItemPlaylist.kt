package com.kreskon.topify.domain.data.model.home.chart

import com.kreskon.topify.domain.data.model.browse.artist.ResultPlaylist

data class ChartItemPlaylist(
    val title: String,
    val playlists: List<ResultPlaylist>,
)