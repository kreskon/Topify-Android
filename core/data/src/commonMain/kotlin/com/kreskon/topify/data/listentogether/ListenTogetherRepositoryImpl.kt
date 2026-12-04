package com.kreskon.topify.data.listentogether

import com.kreskon.topify.domain.data.model.listentogether.LinkRemote
import com.kreskon.topify.domain.data.model.listentogether.ListenTogetherRoom
import com.kreskon.topify.domain.data.model.listentogether.RoomConnection
import com.kreskon.topify.domain.data.model.listentogether.RoomJoinRequest
import com.kreskon.topify.domain.data.model.listentogether.RoomMember
import com.kreskon.topify.domain.data.model.listentogether.RoomSuggestion
import com.kreskon.topify.domain.data.model.listentogether.RoomTrack
import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.domain.repository.ListenTogetherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.kreskon.topify.listentogether.ConnectionState
import com.kreskon.topify.listentogether.ListenTogetherSession
import com.kreskon.topify.listentogether.ListenTogetherState
import com.kreskon.topify.listentogether.PendingJoin
import com.kreskon.topify.listentogether.PendingSuggestion
import com.kreskon.topify.listentogether.RoomMember as ProtocolMember
import com.kreskon.topify.listentogether.TrackInfo

/**
 * The only place in the app that knows the Listen Together protocol exists.
 *
 * Everything above talks to [ListenTogetherRepository] in domain types; the protocol types stay
 * behind this boundary because they are not ours to change — they mirror Metrolist's `.proto`, and
 * a renamed field there is a client that cannot join a room.
 */
class ListenTogetherRepositoryImpl(
    private val session: ListenTogetherSession,
    dataStore: DataStoreManager,
    scope: CoroutineScope,
) : ListenTogetherRepository {
    private val _room = MutableStateFlow(ListenTogetherRoom())
    override val room: StateFlow<ListenTogetherRoom> = _room.asStateFlow()

    init {
        scope.launch { session.state.collect { _room.value = it.toDomain() } }
        // The saved switch is the one source: the screen writes it, the session follows.
        scope.launch {
            dataStore
                .getString(ListenTogetherPrefs.AUTO_ADMIT)
                .map { it == DataStoreManager.TRUE }
                .distinctUntilChanged()
                .collect { session.setAutoAdmit(it) }
        }
        scope.launch {
            dataStore
                .getString(ListenTogetherPrefs.GUEST_CONTROL)
                .map { it == DataStoreManager.TRUE }
                .distinctUntilChanged()
                .collect { session.setAllowGuests(it) }
        }
    }

    override fun connect() = session.connect()

    override fun disconnect() = session.disconnect()

    override fun createRoom(username: String) {
        session.createRoom(username)
    }

    override fun joinRoom(
        roomCode: String,
        username: String,
    ) {
        session.joinRoom(roomCode, username)
    }

    override fun cancelJoin() = session.cancelJoin()

    override fun leaveRoom() {
        session.leaveRoom()
    }

    override fun approveJoin(userId: String) {
        session.approveJoin(userId)
    }

    override fun rejectJoin(userId: String) {
        session.rejectJoin(userId)
    }

    override fun approveSuggestion(suggestionId: String) {
        session.approveSuggestion(suggestionId)
    }

    override fun rejectSuggestion(suggestionId: String) {
        session.rejectSuggestion(suggestionId)
    }

    override fun kickUser(userId: String) {
        session.kickUser(userId)
    }

    override fun transferHost(userId: String) {
        session.transferHost(userId)
    }

    override fun suggestTracks(tracks: List<RoomTrack>) {
        session.suggestTracks(tracks.map { it.toProtocol() })
    }

    override fun guestControl(action: LinkRemote) = session.guestControl(action.toProtocol())

    override fun requestSync() {
        session.requestSync()
    }

    override fun clearError() = session.clearError()
}

private fun ListenTogetherState.toDomain() =
    ListenTogetherRoom(
        connection = connection.toDomain(),
        roomCode = roomCode,
        selfUserId = selfUserId,
        isHost = isHost,
        members = members.map { it.toDomain() },
        joinRequests = joinRequests.map { it.toDomain() },
        suggestions = suggestions.map { it.toDomain() },
        currentTrack = currentTrack?.toDomain(),
        queue = queue.map { it.toDomain() },
        isPlaying = isPlaying,
        position = position,
        positionAt = lastActionServerTime,
        pendingJoinCode = pendingJoinCode,
        error = error,
        guestControl = guestControl,
        shuffle = shuffle,
        repeat = repeat,
    )

private fun ConnectionState.toDomain(): RoomConnection =
    when (this) {
        ConnectionState.Disconnected -> RoomConnection.Disconnected
        ConnectionState.Connecting -> RoomConnection.Connecting
        is ConnectionState.Connected -> RoomConnection.Connected(serverVersion)
        is ConnectionState.Failed -> RoomConnection.Failed(reason)
    }

private fun ProtocolMember.toDomain() =
    RoomMember(
        userId = userId,
        username = username,
        isHost = isHost,
        isConnected = isConnected,
    )

private fun PendingJoin.toDomain() = RoomJoinRequest(userId = userId, username = username)

private fun PendingSuggestion.toDomain() =
    RoomSuggestion(
        suggestionId = suggestionId,
        fromUsername = fromUsername,
        track = track.toDomain(),
    )

private fun TrackInfo.toDomain() =
    RoomTrack(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = duration,
        thumbnail = thumbnail,
    )

private fun RoomTrack.toProtocol() =
    TrackInfo(
        id = id,
        title = title,
        artist = artist,
        album = album,
        duration = durationMs,
        thumbnail = thumbnail,
    )
