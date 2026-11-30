package com.kreskon.topify.data.parser.search

import com.kreskon.topify.domain.data.model.searchResult.albums.AlbumsResult
import com.kreskon.topify.domain.data.model.searchResult.songs.Artist
import com.kreskon.topify.domain.data.model.searchResult.songs.Thumbnail
import com.kreskon.topify.kotlinytmusicscraper.models.AlbumItem
import com.kreskon.topify.kotlinytmusicscraper.pages.SearchResult

internal fun parseSearchAlbum(result: SearchResult): ArrayList<AlbumsResult> {
    val albumsResult: ArrayList<AlbumsResult> = arrayListOf()
    result.items.forEach {
        val album = it as AlbumItem
        albumsResult.add(
            AlbumsResult(
                artists =
                    album.artists?.map { artistItem ->
                        Artist(
                            id = artistItem.id,
                            name = artistItem.name,
                        )
                    } ?: listOf(),
                browseId = album.browseId,
                category = "Album",
                duration = "",
                isExplicit = false,
                resultType = "Album",
                thumbnails = listOf(Thumbnail(544, Regex("([wh])120").replace(album.thumbnail, "$1544"), 544)),
                title = album.title,
                type = "Album",
                year = album.year?.toString().orEmpty(),
            ),
        )
    }
    return albumsResult
}