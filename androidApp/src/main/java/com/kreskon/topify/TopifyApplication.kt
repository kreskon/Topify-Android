package com.kreskon.topify

import android.annotation.SuppressLint
import android.app.Application
import android.database.CursorWindow
import android.os.Build
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import cat.ereza.customactivityoncrash.config.CaocConfig
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import com.kreskon.topify.common.AppIdentity
import com.kreskon.topify.common.Connectivity
import com.kreskon.topify.common.watchConnectivity
import com.kreskon.topify.ktorext.dropIdleConnections
import com.kreskon.topify.data.di.loader.loadAllModules
import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.logger.Logger
import com.kreskon.topify.di.sharedLinkModule
import com.kreskon.topify.di.viewModelModule
import com.kreskon.topify.link.linkModule
import com.kreskon.topify.service.backup.AutoBackupScheduler
import com.kreskon.topify.widget.followMediaWidget
import com.kreskon.topify.utils.NetworkFirstInterceptor
import com.kreskon.topify.common.DownloadFolder
import com.kreskon.topify.service.spotify.SpotifyAutoUpdateWorker
import com.kreskon.topify.service.spotify.SpotifyImportService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import multiplatform.network.cmptoast.AppContext
import okhttp3.OkHttpClient
import okio.FileSystem
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import com.kreskon.topify.crashlytics.configCrashlytics
import com.kreskon.topify.lastfm.configLastfm
import com.kreskon.topify.listenbrainz.configListenbrainz
import java.io.File
import java.lang.reflect.Field

class TopifyApplication :
    Application(),
    KoinComponent,
    SingletonImageLoader.Factory {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val dataStoreManager: DataStoreManager by inject()
    private lateinit var autoBackupScheduler: AutoBackupScheduler

    // Covers' own connections, outside Ktor's pool: the network-change reset below drops both.
    private val imageClient by lazy { OkHttpClient() }

    override fun onCreate() {
        super.onCreate()
        // First, so the rest of startup reaches the App log too (Settings → Developer option).
        Logger.enableFileLogging(File(filesDir, "logs").path)
        // One log spans updates, so each launch says which version wrote what follows.
        Logger.i("App", "started ${BuildConfig.VERSION_NAME}${if (BuildConfig.DEBUG) " (debug build)" else ""}")
        watchConnectivity(this)
        // IO: closing TLS sockets writes to them.
        applicationScope.launch(Dispatchers.IO) {
            Connectivity.reconnects().collect {
                Logger.i("Network", "Connected again or moved to another network; dropping old connections")
                dropIdleConnections()
                imageClient.connectionPool.evictAll()
            }
        }
        configCrashlytics(this, BuildKonfig.sentryDsn)
        configLastfm(BuildKonfig.lastfmApiKey, BuildKonfig.lastfmSecret)
        configListenbrainz(BuildConfig.VERSION_NAME)
        // Before Koin: the player and the launch download check read which songs are kept as files.
        DownloadFolder.load(this)
        startKoin {
            androidLogger(level = Level.DEBUG)
            androidContext(this@TopifyApplication)
            loadAllModules(
                AppIdentity(
                    applicationId = BuildConfig.APPLICATION_ID,
                    versionName = BuildConfig.VERSION_NAME,
                    platform = "Android ${Build.VERSION.RELEASE}",
                    isDevBuild = BuildConfig.DEBUG,
                ),
            )
            loadKoinModules(listOf(linkModule, sharedLinkModule, viewModelModule))
        }
        // What features Topify removed left in the settings (the lyrics service's account).
        applicationScope.launch { dataStoreManager.removeObsoleteSettings() }
        // provide custom configuration
        val workConfig =
            Configuration
                .Builder()
                .setMinimumLoggingLevel(Log.INFO)
                .build()

        // initialize WorkManager
        WorkManager.initialize(this, workConfig)
        // After WorkManager: Glance runs each widget session as a work request.
        applicationScope.launch { followMediaWidget(this@TopifyApplication, get(), get()) }

        // Spotify import: its progress notification, and the playlists that follow Spotify.
        applicationScope.launch { SpotifyImportService.follow(this@TopifyApplication, get()) }
        SpotifyAutoUpdateWorker.schedule(this)

        // Initialize and start AutoBackupScheduler
        autoBackupScheduler = AutoBackupScheduler(this, dataStoreManager)
        applicationScope.launch {
            autoBackupScheduler.observeAndSchedule()
        }

        CaocConfig.Builder
            .create()
            .backgroundMode(CaocConfig.BACKGROUND_MODE_SILENT) // default: CaocConfig.BACKGROUND_MODE_SHOW_CUSTOM
            .enabled(true) // default: true
            .showErrorDetails(true) // default: true
            .showRestartButton(true) // default: true
            .errorDrawable(R.mipmap.ic_launcher_round)
            .logErrorOnRestart(false) // default: true
            .trackActivities(true) // default: false
            .minTimeBetweenCrashesMs(2000) // default: 3000 //default: bug image
            .restartActivity(MainActivity::class.java) // default: null (your app's launch activity)
            .apply()

        @SuppressLint("DiscouragedPrivateApi")
        val field: Field = CursorWindow::class.java.getDeclaredField("sCursorWindowSize")
        field.isAccessible = true
        val expectSize = 100 * 1024 * 1024
        field.set(null, expectSize)

        AppContext.apply {
            set(applicationContext)
        }
    }

    override fun onTerminate() {
        super.onTerminate()

        Logger.d("Terminate", "Checking")
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        lateinit var imageLoader: ImageLoader
        imageLoader =
            ImageLoader
                .Builder(context)
                .components {
                    add(NetworkFirstInterceptor { imageLoader })
                    add(
                        OkHttpNetworkFetcherFactory(
                            callFactory = { imageClient },
                        ),
                    )
                }.diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .diskCache(
                    DiskCache
                        .Builder()
                        .directory(FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "image_cache")
                        .maxSizeBytes(512L * 1024 * 1024)
                        .build(),
                ).crossfade(true)
                .build()
        return imageLoader
    }
}