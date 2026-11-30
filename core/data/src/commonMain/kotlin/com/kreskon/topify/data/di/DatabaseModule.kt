package com.kreskon.topify.data.di

import DatabaseDao
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.kreskon.topify.data.dataStore.DataStoreManagerImpl
import com.kreskon.topify.data.dataStore.createDataStoreInstance
import com.kreskon.topify.data.db.Converters
import com.kreskon.topify.data.db.MusicDatabase
import com.kreskon.topify.data.db.datasource.LocalDataSource
import com.kreskon.topify.data.db.getDatabaseBuilder
import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.kotlinytmusicscraper.YouTube
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module
import com.kreskon.topify.common.AppIdentity
import com.kreskon.topify.lyrics.TopifyLyrics
import com.kreskon.topify.lyrics.LyricsProviders
import com.kreskon.topify.lyrics.AppleMusicClient
import kotlin.time.ExperimentalTime
import com.kreskon.topify.autoeq.AutoEq

@OptIn(ExperimentalTime::class)
val databaseModule =
    module {
        single(createdAtStart = true) {
            Converters()
        }
        // Database
        single(createdAtStart = true) {
            getDatabaseBuilder(
                get<Converters>()
            )
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
        }
        // DatabaseDao
        single(createdAtStart = true) {
            get<MusicDatabase>().getDatabaseDao()
        }
        // LocalDataSource
        single(createdAtStart = true) {
            LocalDataSource(get<DatabaseDao>(), get<MusicDatabase>())
        }
        // Datastore
        single(createdAtStart = true) {
            createDataStoreInstance()
        }
        // DatastoreManager
        single<DataStoreManager>(createdAtStart = true) {
            DataStoreManagerImpl(get<DataStore<Preferences>>())
        }

        // Move YouTube from Singleton to Koin DI
        single(createdAtStart = true) {
            YouTube()
        }

        single(createdAtStart = true) {
            AppleMusicClient()
        }

        single {
            LyricsProviders()
        }

        // A debug build can point at a local copy of the server (AppIdentity.lyricsServer).
        single {
            TopifyLyrics(get<AppIdentity>().lyricsServer.ifBlank { TopifyLyrics.URL })
        }

        // Not created at start, unlike the rest: nothing needs it until someone opens the AutoEq
        // picker, and it holds an HTTP client the vast majority of sessions never use.
        single {
            AutoEq()
        }
    }