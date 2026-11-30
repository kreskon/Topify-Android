package com.kreskon.topify.service.test.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kreskon.topify.domain.data.entities.ArtistEntity
import com.kreskon.topify.domain.data.entities.FollowedArtistSingleAndAlbum
import com.kreskon.topify.domain.data.entities.NotificationEntity
import com.kreskon.topify.domain.data.model.searchResult.albums.AlbumsResult
import com.kreskon.topify.domain.extension.now
import com.kreskon.topify.domain.repository.AlbumRepository
import com.kreskon.topify.domain.repository.ArtistRepository
import com.kreskon.topify.domain.repository.CommonRepository
import com.kreskon.topify.logger.Logger
import com.kreskon.topify.extension.isNewRelease
import com.kreskon.topify.viewModel.MoreAlbumsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class NotifyWork(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val albumRepository: AlbumRepository by inject()
    private val artistRepository: ArtistRepository by inject()

    private val commonRepository: CommonRepository by inject()

    private val mapOfNotification = arrayListOf<NotificationModel>()

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            Logger.d("NotifyWork", "doWork: ")
            val artistList: List<ArtistEntity> = artistRepository.getFollowedArtists().lastOrNull() ?: listOf()
            val listFollowedArtistSingleAndAlbum =
                albumRepository.getAllFollowedArtistSingleAndAlbums().lastOrNull() ?: listOf()
            Logger.d("NotifyWork", "doWork: $artistList")
            Logger.d("NotifyWork", "doWork: $listFollowedArtistSingleAndAlbum")
            artistList.forEach { art ->
                combine(
                    albumRepository.getAlbumMore("MPAD${art.channelId}", MoreAlbumsViewModel.ALBUM_PARAM),
                    albumRepository.getAlbumMore("MPAD${art.channelId}", MoreAlbumsViewModel.SINGLE_PARAM),
                ) { album, single ->
                    Pair(album, single)
                }.first().let { pair ->
                    val albumItem =
                        pair.first
                            ?.second
                    val singleItem =
                        pair.second
                            ?.second
                    val saved = listFollowedArtistSingleAndAlbum.find { it.channelId == art.channelId }
                    // Everything ever seen for this artist, in BOTH grids. YouTube moves EPs between
                    // Albums and Singles, re-keys old releases and lists only the first 100, so
                    // comparing against the last fetch alone kept announcing old releases.
                    val known =
                        saved
                            ?.let { it.album + it.single }
                            .orEmpty()
                            .mapNotNull { it["browseId"] }
                            .toSet()
                    // The first check of an artist only records what already exists.
                    if (known.isNotEmpty()) {
                        mapOfNotification.add(
                            NotificationModel(
                                name = art.name,
                                channelId = art.channelId,
                                single = listOf(),
                                album = albumItem.orEmpty().filter { isNewRelease(it.browseId, it.year, known) },
                            ),
                        )
                        mapOfNotification.add(
                            NotificationModel(
                                name = art.name,
                                channelId = art.channelId,
                                single = singleItem.orEmpty().filter { isNewRelease(it.browseId, it.year, known) },
                                album = listOf(),
                            ),
                        )
                    }
                    // A union, never overwritten: a failed or partial fetch must not erase what was
                    // already seen, or those releases come back as "new" on the next run.
                    albumRepository.insertFollowedArtistSingleAndAlbum(
                        FollowedArtistSingleAndAlbum(
                            channelId = art.channelId,
                            name = art.name,
                            single = (saved?.single.orEmpty() + singleItem.toMap()).distinctBy { it["browseId"] },
                            album = (saved?.album.orEmpty() + albumItem.toMap()).distinctBy { it["browseId"] },
                        ),
                    )
                }
            }
            Logger.d("NotifyWork", "doWork: $mapOfNotification")
            NotificationHandler.createNotificationChannel(applicationContext)
            mapOfNotification.forEach { noti ->
                if (noti.album.isNotEmpty() || noti.single.isNotEmpty()) {
                    NotificationHandler.createReminderNotification(
                        applicationContext,
                        noti,
                    )
                    commonRepository.insertNotification(
                        NotificationEntity(
                            channelId = noti.channelId,
                            thumbnail = artistList.find { it.channelId == noti.channelId }?.thumbnails,
                            name = noti.name,
                            single = noti.single.toMap(),
                            album = noti.album.toMap(),
                            time = now(),
                        ),
                    )
                }
            }
            Result.success()
        }
}

private fun List<AlbumsResult>?.toMap(): List<Map<String, String>> =
    this?.map { single ->
        mapOf(
            "browseId" to single.browseId,
            "title" to single.title,
            "thumbnails" to (single.thumbnails.lastOrNull()?.url ?: ""),
        )
    } ?: emptyList()

data class NotificationModel(
    val name: String,
    val channelId: String,
    val single: List<AlbumsResult>,
    val album: List<AlbumsResult>,
)