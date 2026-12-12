package com.kreskon.topify.di

import com.kreskon.topify.viewModel.DeviceLinkViewModel
import com.kreskon.topify.viewModel.AlbumViewModel
import com.kreskon.topify.viewModel.ListenTogetherViewModel
import com.kreskon.topify.viewModel.ArtistViewModel
import com.kreskon.topify.viewModel.BrowseViewModel
import com.kreskon.topify.viewModel.HomeViewModel
import com.kreskon.topify.viewModel.ImportViewModel
import com.kreskon.topify.viewModel.LibraryDynamicPlaylistViewModel
import com.kreskon.topify.viewModel.LibraryViewModel
import com.kreskon.topify.viewModel.LocalPlaylistViewModel
import com.kreskon.topify.viewModel.MoodViewModel
import com.kreskon.topify.viewModel.MoreAlbumsViewModel
import com.kreskon.topify.viewModel.NotificationViewModel
import com.kreskon.topify.viewModel.NowPlayingBottomSheetViewModel
import com.kreskon.topify.viewModel.PlaylistViewModel
import com.kreskon.topify.viewModel.PodcastViewModel
import com.kreskon.topify.viewModel.RecentlySongsViewModel
import com.kreskon.topify.viewModel.StatsViewModel
import com.kreskon.topify.viewModel.SearchViewModel
import com.kreskon.topify.viewModel.AutoEqViewModel
import com.kreskon.topify.viewModel.SettingsViewModel
import com.kreskon.topify.viewModel.SharedViewModel
import com.kreskon.topify.viewModel.SongSelectionViewModel
import com.kreskon.topify.viewModel.YouTubeAccounts
import com.kreskon.topify.viewModel.CommentsViewModel
import com.kreskon.topify.viewModel.SpotifyImportViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        single { YouTubeAccounts(get(), get(), get()) }
        // One for the app, like the store desktop keeps: reopening the sheet on the same track sends nothing.
        single { CommentsViewModel(get()) }
        single {
            SharedViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        single {
            SearchViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            SongSelectionViewModel(
                get(),
                get(),
            )
        }
        // Only one of these resolves on a given platform: Desktop binds the host repository, Android the
        // sender. Koin resolves dependencies when a ViewModel is created, not when it is declared.
        viewModel {
            NowPlayingBottomSheetViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryDynamicPlaylistViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            ImportViewModel(
                get(),
            )
        }
        viewModel {
            AlbumViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            HomeViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            AutoEqViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ArtistViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PodcastViewModel(
                get(),
            )
        }
        viewModel {
            MoreAlbumsViewModel(
                get(),
            )
        }
        viewModel {
            BrowseViewModel(
                get(),
            )
        }
        viewModel {
            RecentlySongsViewModel(
                get(),
            )
        }
        viewModel {
            StatsViewModel(
                get(),
            )
        }
        viewModel { SpotifyImportViewModel(get()) }
        viewModel {
            LocalPlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NotificationViewModel(
                get(),
            )
        }
        viewModel {
            MoodViewModel(
                get(),
                get(),
            )
        }
        viewModel { DeviceLinkViewModel(repository = get()) }
        viewModel {
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }