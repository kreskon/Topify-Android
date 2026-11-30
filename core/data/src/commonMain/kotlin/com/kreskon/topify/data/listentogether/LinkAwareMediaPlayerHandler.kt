package com.kreskon.topify.data.listentogether

import com.kreskon.topify.common.Config
import com.kreskon.topify.domain.data.entities.SongEntity
import com.kreskon.topify.domain.data.model.browse.album.Track
import com.kreskon.topify.domain.data.model.listentogether.RoomTrack
import com.kreskon.topify.domain.mediaservice.handler.ControlState
import com.kreskon.topify.domain.mediaservice.handler.MediaPlayerHandler
import com.kreskon.topify.domain.mediaservice.handler.PlayerEvent
import com.kreskon.topify.domain.mediaservice.handler.QueueData
import com.kreskon.topify.domain.mediaservice.handler.ShuffleMode
import com.kreskon.topify.domain.mediaservice.handler.ToastType
import com.kreskon.topify.domain.repository.ListenTogetherRepository
import com.kreskon.topify.domain.utils.toTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * The player the app sees: every call is [local]'s, untouched, except while this phone is a guest
 * in a Listen Together room. Upstream it also made this phone the remote for a linked computer
 * (the device link), which Topify removed; the name is kept for upstream's fixes to apply.
 *
 * The Listen Together bridge and the song repository work on [local] directly: they are about what
 * this phone plays.
 *
 * A Listen Together guest owns no queue and no timeline, as on desktop: Play next, Add to queue and
 * a tapped song go to the room's host as suggestions, which the host adds; pause, volume and the
 * like button stay the guest's own; skipping, seeking, shuffle, repeat, queue edits and starting a
 * list say the host controls playback.
 */
class LinkAwareMediaPlayerHandler(
    private val local: MediaPlayerHandler,
    private val listenTogether: ListenTogetherRepository,
    scope: CoroutineScope,
) : MediaPlayerHandler by local {
    override val controlState: StateFlow<ControlState> =
        combine(local.controlState, listenTogether.room) { state, room ->
            if (room.inRoom && !room.isHost) state.copy(isNextAvailable = false, isPreviousAvailable = false) else state
        }.stateIn(scope, SharingStarted.Eagerly, local.controlState.value)

    /** What [setQueueData] handed over for the next [loadMediaItem] while a guest. */
    private var pendingQueue: QueueData.Data? = null

    override suspend fun onPlayerEvent(playerEvent: PlayerEvent) {
        val own = playerEvent == PlayerEvent.PlayPause || playerEvent == PlayerEvent.Stop || playerEvent == PlayerEvent.ToggleLike || playerEvent is PlayerEvent.UpdateVolume
        if (!own && hostOnly()) return
        local.onPlayerEvent(playerEvent)
    }

    override fun setQueueData(queueData: QueueData.Data) {
        if (isGuest()) pendingQueue = queueData else local.setQueueData(queueData)
    }

    override fun toggleRadio() {
        if (!hostOnly()) local.toggleRadio()
    }

    override fun switchVersion() {
        if (!hostOnly()) local.switchVersion()
    }

    override fun backToPrevious() {
        if (!hostOnly()) local.backToPrevious()
    }

    override fun setShuffle(mode: ShuffleMode) {
        if (!hostOnly()) local.setShuffle(mode)
    }

    /** A guest, as on desktop: one song joins the host's queue; a list or a radio is the host's to start. */
    override suspend fun <T> loadMediaItem(
        anyTrack: T,
        type: String,
        index: Int?,
    ) {
        if (!isGuest()) return local.loadMediaItem(anyTrack, type, index)
        val data = pendingQueue
        pendingQueue = null
        if (type == Config.RECOVER_TRACK_QUEUE) return
        val track =
            when (anyTrack) {
                is Track -> anyTrack
                is SongEntity -> anyTrack.toTrack()
                else -> return
            }
        val single = data == null || type !in LIST_CLICKS || data.listTracks.size < 2
        if (!single) {
            hostOnly()
        } else if (suggestToHost(listOf(track))) {
            showToast(ToastType.SentToHost)
        }
    }

    override fun playMediaItemInMediaSource(index: Int) {
        if (!hostOnly()) local.playMediaItemInMediaSource(index)
    }

    override fun removeMediaItem(position: Int) {
        if (!hostOnly()) local.removeMediaItem(position)
    }

    override fun moveInQueue(
        from: Int,
        to: Int,
    ) {
        if (!hostOnly()) local.moveInQueue(from, to)
    }

    override suspend fun moveItemToPlayNext(position: Int) {
        if (!hostOnly()) local.moveItemToPlayNext(position)
    }

    override suspend fun playNext(
        tracks: List<Track>,
        from: String?,
    ) {
        if (!suggestToHost(tracks)) local.playNext(tracks, from)
    }

    override suspend fun addToQueue(
        tracks: List<Track>,
        from: String?,
    ) {
        if (!suggestToHost(tracks)) local.addToQueue(tracks, from)
    }

    override fun clearQueued() {
        if (!hostOnly()) local.clearQueued()
    }

    /** True when this phone is a guest in a room, after handing [tracks] to the host. */
    private fun suggestToHost(tracks: List<Track>): Boolean {
        if (!isGuest()) return false
        listenTogether.suggestTracks(tracks.map { it.toRoomTrack() })
        return true
    }

    private fun isGuest(): Boolean = listenTogether.room.value.let { it.inRoom && !it.isHost }

    /** True, after saying so, when this phone plays as a guest: the room's host drives playback. */
    private fun hostOnly(): Boolean {
        if (!isGuest()) return false
        showToast(ToastType.HostControlsPlayback)
        return true
    }

    private companion object {
        val LIST_CLICKS = setOf(Config.PLAYLIST_CLICK, Config.ALBUM_CLICK, Config.RADIO_CLICK)
    }
}

private fun Track.toRoomTrack(): RoomTrack =
    RoomTrack(
        id = videoId,
        title = title,
        artist = artists?.joinToString(", ") { it.name }.orEmpty(),
        album = album?.name.orEmpty(),
        durationMs = (durationSeconds?.toLong() ?: 0L) * 1000L,
        thumbnail = thumbnails?.lastOrNull()?.url.orEmpty(),
    )
