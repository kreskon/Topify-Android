package com.kreskon.topify.kotlinytmusicscraper.pages

import com.kreskon.topify.kotlinytmusicscraper.models.Album
import com.kreskon.topify.kotlinytmusicscraper.models.Artist
import com.kreskon.topify.kotlinytmusicscraper.models.BrowseEndpoint
import com.kreskon.topify.kotlinytmusicscraper.models.MusicResponsiveListItemRenderer
import com.kreskon.topify.kotlinytmusicscraper.models.PlaylistPanelRenderer
import com.kreskon.topify.kotlinytmusicscraper.models.PlaylistPanelVideoRenderer
import com.kreskon.topify.kotlinytmusicscraper.models.SongItem
import com.kreskon.topify.kotlinytmusicscraper.models.WatchEndpoint
import com.kreskon.topify.kotlinytmusicscraper.models.likeStatus
import com.kreskon.topify.kotlinytmusicscraper.models.oddElements
import com.kreskon.topify.kotlinytmusicscraper.parser.extractContributors
import com.kreskon.topify.kotlinytmusicscraper.models.splitBySeparator
import com.kreskon.topify.kotlinytmusicscraper.utils.parseTime

data class NextResult(
    val title: String? = null,
    val items: List<SongItem>,
    val currentIndex: Int? = null,
    val lyricsEndpoint: BrowseEndpoint? = null,
    val relatedEndpoint: BrowseEndpoint? = null,
    val continuation: String?,
    val endpoint: WatchEndpoint, // current or continuation next endpoint
)

object NextPage {
    fun fromMusicResponsiveListItemRenderer(renderer: MusicResponsiveListItemRenderer): SongItem? {
        val videoId = renderer.videoId ?: return null
        val artistRuns =
            renderer.flexColumns
                .getOrNull(1)
                ?.musicResponsiveListItemFlexColumnRenderer
                ?.text
                ?.runs
                ?.oddElements() ?: return null
        val albumRuns =
            renderer.flexColumns
                .getOrNull(2)
                ?.musicResponsiveListItemFlexColumnRenderer
                ?.text
                ?.runs
                ?.firstOrNull()
        val setVideoId =
            renderer.menu
                ?.menuRenderer
                ?.items
                ?.find { it.menuServiceItemRenderer?.icon?.iconType == "REMOVE_FROM_PLAYLIST" }
                ?.menuServiceItemRenderer
                ?.serviceEndpoint
                ?.playlistEditEndpoint
                ?.actions
                ?.firstOrNull()
                ?.setVideoId
                // Someone else's playlist has no remove item, but its rows still carry their entry.
                ?: renderer.playlistItemData?.playlistSetVideoId
        val (addedBy, addedByAvatars) = extractContributors(renderer.contributorsAvatars)
        return SongItem(
            id = videoId,
            setVideoId = setVideoId,
            title =
                renderer.flexColumns
                    .firstOrNull()
                    ?.musicResponsiveListItemFlexColumnRenderer
                    ?.text
                    ?.runs
                    ?.firstOrNull()
                    ?.text ?: return null,
            artists =
                artistRuns.map {
                    Artist(
                        name = it.text,
                        id = it.navigationEndpoint?.browseEndpoint?.browseId,
                    )
                },
            album =
                albumRuns?.let {
                    Album(
                        name = it.text,
                        id = it.navigationEndpoint?.browseEndpoint?.browseId ?: "",
                    )
                },
            duration =
                renderer.fixedColumns
                    ?.firstOrNull()
                    ?.musicResponsiveListItemFlexColumnRenderer
                    ?.text
                    ?.runs
                    ?.firstOrNull()
                    ?.text
                    ?.parseTime(),
            thumbnail = renderer.thumbnail?.musicThumbnailRenderer?.getThumbnailUrl() ?: "",
            explicit = false,
            likeStatus = renderer.menu.likeStatus(),
            endpoint =
                renderer.flexColumns
                    .firstOrNull()
                    ?.musicResponsiveListItemFlexColumnRenderer
                    ?.text
                    ?.runs
                    ?.firstOrNull()
                    ?.navigationEndpoint
                    ?.watchEndpoint,
            thumbnails = renderer.thumbnail?.musicThumbnailRenderer?.thumbnail,
            musicVideoType = renderer.musicVideoType,
            addedBy = addedBy,
            addedByAvatars = addedByAvatars,
            removableFromPlaylist = renderer.hasRemoveFromPlaylistAction,
        )
    }

    /** A queue row, carrying its other rendition as [SongItem.counterpart] when YouTube sent one. */
    fun fromPlaylistPanelContent(content: PlaylistPanelRenderer.Content): SongItem? =
        content.track?.let(::fromPlaylistPanelVideoRenderer)?.copy(
            counterpart = content.counterpartTrack?.let(::fromPlaylistPanelVideoRenderer),
            counterpartSegments = content.counterpartSegments,
        )

    fun fromPlaylistPanelVideoRenderer(renderer: PlaylistPanelVideoRenderer): SongItem? {
        val longByLineRuns = renderer.longBylineText?.runs?.splitBySeparator() ?: return null
        return SongItem(
            id = renderer.videoId ?: return null,
            title =
                renderer.title
                    ?.runs
                    ?.firstOrNull()
                    ?.text ?: return null,
            artists =
                longByLineRuns.firstOrNull()?.oddElements()?.map {
                    Artist(
                        name = it.text,
                        id = it.navigationEndpoint?.browseEndpoint?.browseId,
                    )
                } ?: return null,
            album =
                longByLineRuns
                    .getOrNull(1)
                    ?.firstOrNull()
                    ?.takeIf {
                        it.navigationEndpoint?.browseEndpoint != null
                    }?.let {
                        Album(
                            name = it.text,
                            id = it.navigationEndpoint?.browseEndpoint?.browseId!!,
                        )
                    },
            duration =
                renderer.lengthText
                    ?.runs
                    ?.firstOrNull()
                    ?.text
                    ?.parseTime() ?: return null,
            thumbnail =
                renderer.thumbnail.thumbnails
                    .lastOrNull()
                    ?.url ?: return null,
            explicit =
                renderer.badges?.find {
                    it.musicInlineBadgeRenderer?.icon?.iconType == "MUSIC_EXPLICIT_BADGE"
                } != null,
            thumbnails = renderer.thumbnail,
            musicVideoType =
                renderer.navigationEndpoint.watchEndpoint
                    ?.watchEndpointMusicSupportedConfigs
                    ?.watchEndpointMusicConfig
                    ?.musicVideoType,
        )
    }
}