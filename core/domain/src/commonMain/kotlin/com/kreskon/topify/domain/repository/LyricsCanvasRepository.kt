package com.kreskon.topify.domain.repository

import com.kreskon.topify.domain.data.entities.LyricsEntity
import com.kreskon.topify.domain.data.model.browse.album.Track
import com.kreskon.topify.domain.data.model.lyrics.LyricsSource
import com.kreskon.topify.domain.data.model.browse.artist.ArtistEditorial
import com.kreskon.topify.domain.data.model.canvas.CanvasResult
import com.kreskon.topify.domain.utils.Resource
import kotlinx.coroutines.flow.Flow

interface LyricsCanvasRepository {
    fun getSavedLyrics(videoId: String): Flow<LyricsEntity?>

    suspend fun insertLyrics(lyricsEntity: LyricsEntity)

    /**
     * The song's lyrics as Topify finds them: cached, else asked down [order] (switched-off sources
     * skipped), the first synced answer winning over any plain one. Null when no source has any.
     * [song]: [videoId] is a music video and this is its song ([Track.songOfVideo]); the video then
     * shows the song's lyrics moved onto its timing.
     */
    suspend fun getLyrics(
        videoId: String,
        title: String,
        artist: String,
        album: String?,
        durationSeconds: Int,
        order: List<Pair<LyricsSource, Boolean>>,
        song: Track? = null,
    ): LyricsEntity?

    /**
     * One source alone, uncached: the source picker's preview, which also works for a source
     * switched off. Null when it has nothing; throws when it couldn't be asked. [searched]: title
     * and artist were typed in the picker, not the song's own. [song] as for [getLyrics].
     */
    suspend fun previewLyrics(
        videoId: String,
        source: LyricsSource,
        title: String,
        artist: String,
        album: String?,
        durationSeconds: Int,
        searched: Boolean,
        song: Track? = null,
    ): LyricsEntity?

    /** Forget one song's lyrics, a hand-picked source included. */
    suspend fun forgetLyrics(videoId: String)

    /** Drop every cached song except those whose source was picked by hand, and downloaded ones. */
    suspend fun clearUnpinnedLyrics()

    /**
     * Animated album artwork from the hidden AM catalog, returned as the same [CanvasResult] a
     * Spotify canvas produces and stored in the same columns. Needs no login.
     */
    fun getAMAnimatedArtwork(videoId: String): Flow<Resource<CanvasResult>>

    suspend fun updateCanvasUrl(
        videoId: String,
        canvasUrl: String,
    )

    suspend fun updateCanvasThumbUrl(
        videoId: String,
        canvasThumbUrl: String,
    )

    /**
     * Fetch everything the hidden catalog holds for an artist: the name-logo image with its
     * dominant color, and the animated artist artwork.
     *
     * One call, because both ride the same response — splitting them would double a pair of
     * requests against an API that is not ours. Either half may be null on a success.
     */
    fun getArtistEditorial(artistName: String): Flow<Resource<ArtistEditorial>>

}