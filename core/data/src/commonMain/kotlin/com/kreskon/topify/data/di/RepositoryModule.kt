package com.kreskon.topify.data.di

import com.kreskon.topify.common.AppIdentity
import com.kreskon.topify.common.Config.SERVICE_SCOPE
import com.kreskon.topify.data.io.fileDir
import com.kreskon.topify.data.repository.AccountRepositoryImpl
import com.kreskon.topify.data.repository.AlbumRepositoryImpl
import com.kreskon.topify.data.repository.ArtistRepositoryImpl
import com.kreskon.topify.data.repository.AutoEqRepositoryImpl
import com.kreskon.topify.data.lyrics.LyricsRomanizerRepositoryImpl
<<<<<<< 3cf68fa7651ce5a90daa5dc3c9c5de9246d3af8d
=======
import com.kreskon.topify.data.lyrics.LyricsTranslationRepositoryImpl
import com.kreskon.topify.data.repository.CommentsRepositoryImpl
>>>>>>> 33a0ddf88264b59bcdb2e476585d031e4e7ff641
import com.kreskon.topify.data.repository.CommonRepositoryImpl
import com.kreskon.topify.data.repository.HomeRepositoryImpl
import com.kreskon.topify.data.repository.ImportRepositoryImpl
import com.kreskon.topify.data.repository.LibrarySync
import com.kreskon.topify.data.repository.LocalPlaylistRepositoryImpl
import com.kreskon.topify.data.repository.LyricsCanvasRepositoryImpl
import com.kreskon.topify.data.repository.PlaylistRepositoryImpl
import com.kreskon.topify.data.repository.PodcastRepositoryImpl
import com.kreskon.topify.data.repository.SearchRepositoryImpl
import com.kreskon.topify.data.repository.SongRepositoryImpl
import com.kreskon.topify.data.repository.StreamRepositoryImpl
import com.kreskon.topify.domain.repository.AccountRepository
import com.kreskon.topify.domain.repository.AlbumRepository
import com.kreskon.topify.domain.repository.ArtistRepository
import com.kreskon.topify.domain.repository.AutoEqRepository
import com.kreskon.topify.domain.repository.LyricsRomanizerRepository
<<<<<<< 3cf68fa7651ce5a90daa5dc3c9c5de9246d3af8d
=======
import com.kreskon.topify.domain.repository.LyricsTranslationRepository
import com.kreskon.topify.domain.repository.CommentsRepository
>>>>>>> 33a0ddf88264b59bcdb2e476585d031e4e7ff641
import com.kreskon.topify.domain.repository.CommonRepository
import com.kreskon.topify.domain.repository.HomeRepository
import com.kreskon.topify.domain.repository.ImportRepository
import com.kreskon.topify.domain.repository.LocalPlaylistRepository
import com.kreskon.topify.domain.repository.LyricsCanvasRepository
import com.kreskon.topify.domain.repository.PlaylistRepository
import com.kreskon.topify.domain.repository.PodcastRepository
import com.kreskon.topify.domain.repository.SearchRepository
import com.kreskon.topify.domain.repository.SongRepository
import com.kreskon.topify.domain.repository.StreamRepository
import com.kreskon.topify.data.repository.CommentsRepositoryImpl
import com.kreskon.topify.domain.repository.CommentsRepository
import com.kreskon.topify.data.spotify.SpotifyImport
import org.koin.core.qualifier.named
import org.koin.dsl.module

val repositoryModule =
    module {
        single<AccountRepository>(createdAtStart = true) {
            AccountRepositoryImpl(get(), get())
        }

        single { LibrarySync(get(), get()) }

        single<CommentsRepository> { CommentsRepositoryImpl(get()) }

        single<AlbumRepository>(createdAtStart = true) {
            AlbumRepositoryImpl(get(), get(), get())
        }

        single<ArtistRepository>(createdAtStart = true) {
            ArtistRepositoryImpl(get(), get(), get(), get())
        }

        single<CommonRepository>(createdAtStart = true) {
            CommonRepositoryImpl(get(named(SERVICE_SCOPE)), get(), get(), get(), get()).apply {
                this.init("${fileDir()}/ytdlp-cookie.txt", get(), get<AppIdentity>().isDevBuild)
            }
        }

        // Lazy for the same reason its client is: the picker is the only thing that wants it.
        single<AutoEqRepository> {
            AutoEqRepositoryImpl(get(), get())
        }

        // Lazy: constructing it costs a few File.length() calls (plus, while the pack is missing,
        // one background read of the stored selection), but the kuromoji dictionary behind it is
        // loaded on first Japanese line, or right after a download installs it, and never at
        // startup — so this must NOT be createdAtStart, or every launch pays for a feature most
        // listeners leave off. The path is where Android keeps the downloaded ipadic pack (the
        // APK no longer bundles it); Desktop and iOS ignore it.
        single<LyricsRomanizerRepository> {
            LyricsRomanizerRepositoryImpl("${fileDir()}/kuromoji-ipadic", get())
        }

        single<LyricsTranslationRepository> {
            LyricsTranslationRepositoryImpl("${fileDir()}/datastore/translation.preferences_pb", get(), get())
        }

        single<HomeRepository>(createdAtStart = true) {
            HomeRepositoryImpl(get(), get())
        }

        single { SpotifyImport(get(), get(), get()) }

        single<ImportRepository>(createdAtStart = true) {
            ImportRepositoryImpl(get())
        }

        single<LocalPlaylistRepository>(createdAtStart = true) {
            LocalPlaylistRepositoryImpl(get(), get())
        }

        single<LyricsCanvasRepository>(createdAtStart = true) {
            LyricsCanvasRepositoryImpl(get(), get(), get(), get())
        }

        single<PlaylistRepository>(createdAtStart = true) {
            PlaylistRepositoryImpl(get(), get(), get(), get())
        }

        single<PodcastRepository>(createdAtStart = true) {
            PodcastRepositoryImpl(get(), get())
        }

        single<SearchRepository>(createdAtStart = true) {
            SearchRepositoryImpl(get(), get(), get())
        }

        single<SongRepository>(createdAtStart = true) {
            SongRepositoryImpl(get(), get(), get(), get())
        }

        single<StreamRepository>(createdAtStart = true) {
            StreamRepositoryImpl(get(), get())
        }

    }