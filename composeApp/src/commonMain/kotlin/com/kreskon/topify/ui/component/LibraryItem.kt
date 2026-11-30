package com.kreskon.topify.ui.component

import com.kreskon.topify.ui.theme.rounded
import com.kreskon.topify.extension.shimmer
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import com.kreskon.topify.ui.icon.TopifyIcons
import com.kreskon.topify.ui.icon.Update
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.kreskon.topify.common.Config
import com.kreskon.topify.domain.data.entities.ArtistEntity
import com.kreskon.topify.domain.data.entities.SongEntity
import com.kreskon.topify.domain.data.type.PlaylistType
import com.kreskon.topify.domain.data.type.RecentlyType
import com.kreskon.topify.domain.mediaservice.handler.QueueData
import com.kreskon.topify.domain.utils.toTrack
import com.kreskon.topify.ui.component.selection.TrackSelection
import com.kreskon.topify.ui.component.selection.rowKey
import com.kreskon.topify.ui.navigation.destination.list.ArtistDestination
import com.kreskon.topify.viewModel.LibraryViewModel
import com.kreskon.topify.viewModel.SharedViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.recently_added
import com.kreskon.topify.domain.mediaservice.handler.PlaylistType as DomainPlaylistType

/**
 * The Recently added list under the All tab's shelves: songs, albums, playlists and artists
 * newest first, each opening as it would anywhere else.
 */
@Composable
fun RecentlyAddedList(
    data: List<RecentlyType>,
    playingVideoId: String,
    isLoading: Boolean,
    navController: NavController,
    viewModel: LibraryViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    // Null means these rows do not take part in multi-selection; the selection bar lives on the
    // hosting screen, so only a screen that shows one passes a state down.
    selection: TrackSelection? = null,
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    var songEntity by remember { mutableStateOf<SongEntity?>(null) }
    Box {
        if (showBottomSheet) {
            NowPlayingBottomSheet(
                onDismiss = {
                    showBottomSheet = false
                    songEntity = null
                },
                navController = navController,
                song = songEntity ?: return,
                onLibraryDelete = {
                    songEntity?.videoId?.let { viewModel.deleteSong(it) }
                },
            )
        }
        Column {
            LibrarySectionHeader(
                icon = TopifyIcons.Update,
                title = stringResource(Res.string.recently_added),
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
            )
            Crossfade(targetState = isLoading, label = "Loading") { isLoading ->
                if (!isLoading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        data.forEach { item ->
                            when (item.objectType()) {
                                RecentlyType.Type.SONG -> {
                                    SongFullWidthItems(
                                        songEntity = item as SongEntity,
                                        isPlaying = item.videoId == playingVideoId,
                                        modifier = Modifier,
                                        onMoreClickListener = {
                                            songEntity = item
                                            showBottomSheet = true
                                        },
                                        onClickListener = {
                                            viewModel.setQueueData(
                                                QueueData.Data(
                                                    listTracks = arrayListOf(item.toTrack()),
                                                    firstPlayedTrack = item.toTrack(),
                                                    playlistId = "RDAMVM${item.videoId}",
                                                    playlistName = item.title,
                                                    playlistType = DomainPlaylistType.RADIO,
                                                    continuation = null,
                                                ),
                                            )
                                            viewModel.loadMediaItem(
                                                item,
                                                type = Config.SONG_CLICK,
                                                index = 0,
                                            )
                                        },
                                        selectionMode = selection?.active == true,
                                        isSelected = selection?.has(rowKey(item.videoId)) == true,
                                        onLongClick = selection?.let { sel -> { _: String -> sel.start(rowKey(item.videoId), item.toTrack()) } },
                                        onSelectToggle = selection?.let { sel -> { _: String -> sel.toggle(rowKey(item.videoId), item.toTrack()) } },
                                        onAddToQueue = { videoId ->
                                            sharedViewModel.addListToQueue(
                                                arrayListOf(item.toTrack()),
                                            )
                                        },
                                        onPlayNext = {
                                            sharedViewModel.playListNext(
                                                arrayListOf(item.toTrack()),
                                            )
                                        },
                                    )
                                }

                                RecentlyType.Type.ARTIST -> {
                                    ArtistFullWidthItems(
                                        data = item as? ArtistEntity ?: return@forEach,
                                        onClickListener = {
                                            navController.navigate(
                                                ArtistDestination(
                                                    channelId = item.channelId,
                                                ),
                                            )
                                        },
                                    )
                                }

                                else -> {
                                    if (item is PlaylistType) {
                                        PlaylistFullWidthItems(
                                            data = item,
                                            onClickListener = { navController.openLibraryItem(item) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column { repeat(5) { SongRowSkeleton() } }
                }
            }
        }
    }
}

/** A song row still loading: artwork and two lines, sized like [SongFullWidthItems]. */
@Composable
private fun SongRowSkeleton() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(rounded(8.dp)).shimmer())
        Column(Modifier.padding(start = 12.dp).fillMaxWidth()) {
            Box(Modifier.fillMaxWidth(0.6f).height(14.dp).clip(RoundedCornerShape(50)).shimmer())
            Box(Modifier.padding(top = 8.dp).fillMaxWidth(0.35f).height(11.dp).clip(RoundedCornerShape(50)).shimmer())
        }
    }
}
