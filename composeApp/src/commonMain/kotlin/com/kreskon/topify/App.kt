package com.kreskon.topify

import com.kreskon.topify.data.spotify.LinkKind
import com.kreskon.topify.data.spotify.SpotifyReader
import com.kreskon.topify.ui.navigation.destination.library.SpotifyImportDestination
import com.kreskon.topify.ui.theme.rounded
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import coil3.compose.LocalPlatformContext
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.kreskon.topify.common.LibraryChipType
import com.kreskon.topify.domain.data.player.GenericMediaItem
import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.domain.manager.DataStoreManager.Values.TRUE
import com.kreskon.topify.logger.Logger
import com.kreskon.topify.expect.Orientation
import com.kreskon.topify.expect.currentOrientation
import com.kreskon.topify.ui.component.TopifyNavigationRail
import com.kreskon.topify.ui.component.BusyPill
import com.kreskon.topify.ui.component.SharedLinkPrompt
import com.kreskon.topify.ui.component.UpdateBanner
import com.kreskon.topify.ui.icon.ArrowForwardIos
import com.kreskon.topify.ui.icon.TopifyIcons
import com.kreskon.topify.ui.navigation.destination.home.HomeDestination
import com.kreskon.topify.ui.navigation.destination.home.ListenTogetherDestination
import com.kreskon.topify.ui.navigation.destination.home.NotificationDestination
import com.kreskon.topify.ui.navigation.destination.library.LibraryDestination
import com.kreskon.topify.ui.navigation.destination.search.SearchDestination
import com.kreskon.topify.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.kreskon.topify.ui.navigation.destination.library.MixForYouDestination
import com.kreskon.topify.ui.navigation.destination.list.AlbumDestination
import com.kreskon.topify.ui.navigation.destination.list.ArtistDestination
import com.kreskon.topify.ui.navigation.destination.list.PlaylistDestination
import com.kreskon.topify.ui.navigation.destination.player.FullscreenDestination
import com.kreskon.topify.ui.navigation.graph.AppNavigationGraph
import com.kreskon.topify.ui.component.TopifyMiniPlayer
import com.kreskon.topify.ui.component.TopifyNavigationBar
import com.kreskon.topify.ui.component.BottomNavScreen
import com.kreskon.topify.ui.component.navigateToTab
import com.kreskon.topify.ui.screen.player.NowPlayingScreen
import com.kreskon.topify.ui.screen.player.NowPlayingScreenContent
import com.kreskon.topify.ui.screen.player.content.coverColor
import com.kreskon.topify.ui.theme.AppTheme
import com.kreskon.topify.ui.theme.desktopPanelDark
import com.kreskon.topify.ui.theme.desktopWindowDark
import com.kreskon.topify.ui.theme.desktopWindowLight
import com.kreskon.topify.updater.Updater
import com.kreskon.topify.utils.isAppLinkAvailable
import com.kreskon.topify.utils.libraryTabOf
import com.kreskon.topify.viewModel.ListenTogetherViewModel
import com.kreskon.topify.viewModel.SharedViewModel
import com.kreskon.topify.viewModel.base.BaseViewModel
import com.kreskon.topify.ui.screen.home.SharePrompt
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.notification
import topify.composeapp.generated.resources.this_link_is_not_supported
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class, ExperimentalFoundationApi::class)
@Composable
fun App(
    viewModel: SharedViewModel = koinInject(),
) {
    val windowSize = currentWindowAdaptiveInfo().windowSizeClass
    val navController = rememberNavController()
    val isDesktopShell = getPlatform() == Platform.Desktop

    val sleepTimerState by viewModel.sleepTimerState.collectAsStateWithLifecycle()
    val nowPlayingData by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val intent by viewModel.intent.collectAsStateWithLifecycle()

    // Mix for you comes from the signed-in YouTube account, so its tab follows the session — the
    // same condition that used to hide the chip inside Library.
    val isYouTubeLoggedIn by viewModel.getYouTubeLoggedIn().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showMixForYouTab = isYouTubeLoggedIn == TRUE

    val savedTabs by viewModel.bottomBarTabs.collectAsStateWithLifecycle()
    val activeBottomTabs =
        remember(savedTabs, showMixForYouTab) {
            BottomNavScreen.parseTabs(savedTabs).filter { it != BottomNavScreen.MixForYou || showMixForYouTab }
        }

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val artworkColors by viewModel.artworkColors.collectAsStateWithLifecycle()
    val flatProgressBar by viewModel.flatProgressBar.collectAsStateWithLifecycle()
    val compactNavBar by viewModel.compactNavBar.collectAsStateWithLifecycle()
    val artworkColor =
        rememberArtworkColor(
            url = nowPlayingData?.songEntity?.thumbnails ?: nowPlayingData?.mediaItem?.metadata?.artworkUri,
            enabled = artworkColors == TRUE,
            saved = viewModel.artworkColor,
            onColor = viewModel::setArtworkColor,
        )
    // MiniPlayer visibility: derived, never stored.
    //
    // This used to be a rememberSaveable Boolean written by a LaunchedEffect. Two things went
    // wrong with that. The effect only runs AFTER the first composition, so the first frame drew
    // whatever the initial value said — and rememberSaveable RESTORES a previously saved value,
    // so flipping that initial value from true to false changed nothing on a process that had
    // already saved true. The bar therefore showed, hid, and showed again on every start.
    //
    // Reading it straight from nowPlayingData removes both failure modes: there is no first-frame
    // guess to be wrong, and no saved copy to disagree with the source.
    val isShowMiniPlayer by remember {
        derivedStateOf {
            val item = nowPlayingData?.mediaItem
            item != null && item != GenericMediaItem.EMPTY
        }
    }

    // Now playing screen
    var isShowNowPlaylistScreen by rememberSaveable {
        mutableStateOf(false)
    }

    // Fullscreen
    var isInFullscreen by rememberSaveable {
        mutableStateOf(false)
    }

    var isNavBarVisible by rememberSaveable {
        mutableStateOf(true)
    }

    val hazeState =
        rememberHazeState()

    LaunchedEffect(intent) {
        val intent = intent ?: return@LaunchedEffect
        val data = intent.data
        Logger.d("MainActivity", "onCreate: $data")
        // A Spotify link, usually shared from the Spotify app (the share text wraps it in a sentence).
        val spotify = data?.let { SpotifyReader.parseLink(it.toString()) }
        if (data != null && spotify != null) {
            viewModel.setIntent(null)
            if (spotify.first == LinkKind.PLAYLIST) {
                navController.navigate(SpotifyImportDestination(link = data.toString()))
            } else {
                viewModel.openSpotifyLink(data.toString()) { navController.navigate(it) }
            }
        } else if (data != null) {
            if (data.scheme == "topify" && data.host == "notification") {
                viewModel.setIntent(null)
                navController.navigate(
                    NotificationDestination,
                )
            } else if (data.scheme == "topify" && data.host == "update") {
                // The update notification: show the banner, even with the banner switch off.
                viewModel.setIntent(null)
                runCatching { Updater.checkNow() }
            } else if (data.scheme == "topify" && data.host == "discord-auth") {
                // Discord's authorize page sends the user back here with ?code=&state= (or ?error=).
                viewModel.setIntent(null)
                viewModel.completeDiscordLogin(
                    data.getQueryParameter("code"),
                    data.getQueryParameter("state"),
                    data.getQueryParameter("error_description") ?: data.getQueryParameter("error"),
                )
            } else if (data.scheme == "topify") {
                // topify://watch?v=VIDEO_ID  (host="watch", no path)
                // topify://playlist?list=PLAYLIST_ID
                // topify://channel/CHANNEL_ID
                // The host IS the appPath.
                val appPath = data.host
                Logger.d("MainActivity", "App link, appPath: $appPath")
                // A path added to the when below must also go into APP_LINK_PATHS in AppLinks.kt.
                viewModel.setIntent(null)
                when (appPath) {
                    "watch" -> {
                        data.getQueryParameter("v")?.let { videoId ->
                            viewModel.onSharedSongLink(videoId)
                        }
                    }

                    "playlist" -> {
                        data.getQueryParameter("list")?.let { playlistId ->
                            if (playlistId.startsWith("OLAK5uy_")) {
                                navController.navigate(AlbumDestination(browseId = playlistId))
                            } else if (playlistId.startsWith("VL")) {
                                navController.navigate(PlaylistDestination(playlistId = playlistId))
                            } else {
                                navController.navigate(PlaylistDestination(playlistId = "VL$playlistId"))
                            }
                        }
                    }

                    "channel", "c" -> {
                        // topify://channel/UCxxx → segments = ["UCxxx"]
                        data.pathSegments.firstOrNull()?.let {
                            if (it.startsWith("UC")) {
                                navController.navigate(ArtistDestination(channelId = it))
                            } else {
                                viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                            }
                        }
                    }

                    "album" -> {
                        data.getQueryParameter("id")?.let { albumId ->
                            navController.navigate(AlbumDestination(browseId = albumId))
                        }
                    }

                    // topify://search → the search screen (the launcher shortcut)
                    "search" -> {
                        navController.navigateToTab(SearchDestination)
                    }

                    // topify://listen?room=CODE[&server=host] → a Listen Together room's QR code,
                    // read by a camera app. Fills the code in; joining waits for a tap, since any
                    // page can open a topify:// link.
                    "listen" -> {
                        val invite = ListenTogetherViewModel.inviteOfLink(data.toString())
                        if (invite == null) {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        } else {
                            viewModel.requestListenInvite(invite)
                            navController.navigate(ListenTogetherDestination) { launchSingleTop = true }
                        }
                    }

                    // topify://library                     → the Library tab
                    // topify://library?type=favorite       → one of its collections
                    // Added for the Playlists widget, whose shortcuts have to reach these
                    // screens from the home screen without the app already running.
                    "library" -> {
                        val type = data.getQueryParameter("type")
                        if (type.isNullOrBlank()) {
                            // topify://library?tab=chart → the Library tab on one of its chips,
                            // named as LibraryChipType stores them.
                            val tab = libraryTabOf(data)
                            if (!isAppLinkAvailable(appPath)) {
                                viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                            } else {
                                viewModel.requestLibraryTab(tab)
                                navController.navigateToTab(LibraryDestination)
                            }
                        } else {
                            navController.navigate(LibraryDynamicPlaylistDestination(type = type))
                        }
                    }

                    else -> {
                        viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                    }
                }
            } else {
                Logger.d("MainActivity", "onCreate: $data")
                when (val path = data.pathSegments.firstOrNull()) {
                    "playlist" -> {
                        data
                            .getQueryParameter("list")
                            ?.let { playlistId ->
                                viewModel.setIntent(null)
                                if (playlistId.startsWith("OLAK5uy_")) {
                                    navController.navigate(
                                        AlbumDestination(
                                            browseId = playlistId,
                                        ),
                                    )
                                } else if (playlistId.startsWith("VL")) {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = playlistId,
                                        ),
                                    )
                                } else {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = "VL$playlistId",
                                        ),
                                    )
                                }
                            }
                    }

                    "channel", "c" -> {
                        data.lastPathSegment?.let { artistId ->
                            if (artistId.startsWith("UC")) {
                                viewModel.setIntent(null)
                                navController.navigate(
                                    ArtistDestination(
                                        channelId = artistId,
                                    ),
                                )
                            } else {
                                viewModel.makeToast(
                                    getString(
                                        Res.string.this_link_is_not_supported,
                                    ),
                                )
                            }
                        }
                    }

                    else -> {
                        when {
                            path == "watch" -> data.getQueryParameter("v")
                            data.host == "youtu.be" -> path
                            else -> null
                        }?.let { videoId ->
                            viewModel.setIntent(null)
                            viewModel.onSharedSongLink(videoId)
                        }
                    }
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(navBackStackEntry) {
        Logger.d("MainActivity", "Current destination: ${navBackStackEntry?.destination?.route}")
        if (navBackStackEntry?.destination?.route?.contains("FullscreenDestination") == true) {
            isShowNowPlaylistScreen = false
        }
        isInFullscreen = navBackStackEntry?.destination?.hierarchy?.any {
            it.hasRoute(FullscreenDestination::class)
        } == true
    }
    // Off by default on the phone; desktop always opens it.
    LaunchedEffect(Unit) {
        BaseViewModel.userPlays.collect {
            if (viewModel.getOpenPlayerOnPlay().first()) isShowNowPlaylistScreen = true
        }
    }
    LaunchedEffect(showMixForYouTab) {
        // Same for signing out of YouTube: the Mix for you tab goes away, so nobody may be left
        // standing on a screen that has no mixes to show and no tab pointing at it.
        if (!showMixForYouTab &&
            navBackStackEntry?.destination?.hierarchy?.any {
                it.hasRoute(MixForYouDestination::class)
            } == true
        ) {
            navController.navigateToTab(HomeDestination)
        }
    }
    var isScrolledToTop by rememberSaveable {
        mutableStateOf(false)
    }
    val isTablet = windowSize.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)
    val isTabletLandscape = isTablet && currentOrientation() == Orientation.LANDSCAPE

    AppTheme(
        themeMode = themeMode,
        appearance = appearance,
        artworkColor = artworkColor,
        flatProgressBar = flatProgressBar,
    ) {
        // Read inside AppTheme so MaterialTheme reflects the resolved scheme (light background is #FFFFFF).
        val isLightScheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

        // The desktop shell is a window colour with panels floating on it. The two schemes mirror
        // each other: the window takes the extreme (pure black / pure white) and the panel steps
        // one shade back towards the middle, so the panels read as raised either way.
        val desktopWindow = if (isLightScheme) desktopWindowLight else desktopWindowDark
        val desktopPanel =
            if (isLightScheme) MaterialTheme.colorScheme.surfaceContainer else desktopPanelDark
        Scaffold(
            containerColor =
                if (isDesktopShell) desktopWindow else MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isTablet) {
                    AnimatedVisibility(
                        isNavBarVisible,
                        enter = fadeIn() + slideInHorizontally(),
                        exit = fadeOut(),
                    ) {
                        // The mini player sits right above the tabs; both disappear together when a
                        // screen hides the bar (the fullscreen video player, for one).
                        Column {
                            AnimatedVisibility(
                                isShowMiniPlayer,
                                enter = fadeIn() + slideInHorizontally(),
                                exit = fadeOut(),
                            ) {
                                TopifyMiniPlayer(
                                    onOpen = { isShowNowPlaylistScreen = true },
                                    modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 6.dp),
                                )
                            }
                            TopifyNavigationBar(navController = navController, tabs = activeBottomTabs, compact = compactNavBar) { klass ->
                                viewModel.reloadDestination(klass)
                            }
                        }
                    }
                }
            },
            content = { innerPadding ->
                Box(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxSize(),
                    ) {
                        if (isTablet && !isInFullscreen) {
                            TopifyNavigationRail(navController = navController, tabs = activeBottomTabs) { klass ->
                                viewModel.reloadDestination(klass)
                            }
                        }
                        // Desktop only: the content sits in its own rounded panel floating on a
                        // pure black window, Spotify style, while the rail stays flat black
                        // outside it. Phones keep one continuous surface — the inset only reads
                        // as deliberate when there is a window frame around it.
                        Box(
                            Modifier
                                .fillMaxSize()
                                .weight(1f)
                                .then(
                                    if (isDesktopShell) {
                                        Modifier
                                            .padding(8.dp)
                                            .clip(rounded(12.dp))
                                            .background(desktopPanel)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .hazeSource(hazeState),
                            ) {
                                AppNavigationGraph(
                                    innerPadding = innerPadding,
                                    navController = navController,
                                    tabs = activeBottomTabs,
                                    hideNavBar = {
                                        isNavBarVisible = false
                                    },
                                    showNavBar = {
                                        isNavBarVisible = true
                                    },
                                    showNowPlayingSheet = {
                                        isShowNowPlaylistScreen = true
                                    },
                                    onScrolling = {
                                        isScrolledToTop = it
                                    },
                                )
                            }
                            // The phone's mini player, floating over the content. Hidden while the Now
                            // Playing panel beside it is open: the panel has the same controls.
                            this@Row.AnimatedVisibility(
                                modifier =
                                    Modifier
                                        .padding(innerPadding)
                                        .align(Alignment.BottomCenter),
                                visible =
                                    isShowMiniPlayer && isTablet && !isInFullscreen &&
                                        !(isTabletLandscape && isShowNowPlaylistScreen),
                                enter = fadeIn() + slideInHorizontally(),
                                exit = fadeOut(),
                            ) {
                                TopifyMiniPlayer(
                                    onOpen = { isShowNowPlaylistScreen = true },
                                    modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 6.dp),
                                )
                            }
                        }
                        if (isTablet && isTabletLandscape && !isInFullscreen) {
                            AnimatedVisibility(
                                isShowNowPlaylistScreen,
                                enter = expandHorizontally() + fadeIn(),
                                exit = fadeOut() + shrinkHorizontally(),
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxHeight()
                                        // A camera cutout or nav bar on this side comes on top of
                                        // the width below, not out of it.
                                        .padding(end = innerPadding.calculateEndPadding(LocalLayoutDirection.current))
                                        // Never narrower than a phone held upright, which every
                                        // player style is laid out for: 35 % of a phone on its
                                        // side is ~260dp and cut the rows of buttons off (#13).
                                        .widthIn(min = PANEL_MIN_WIDTH + 8.dp)
                                        .fillMaxWidth(0.35f),
                                ) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier
                                            .then(
                                                // Matches the inset of the content panel so the two
                                                // read as a pair of floating cards, not one panel
                                                // with a seam down the middle.
                                                if (isDesktopShell) {
                                                    Modifier.padding(top = 8.dp, end = 8.dp, bottom = 8.dp)
                                                } else {
                                                    Modifier
                                                },
                                            ).clip(
                                                rounded(12.dp),
                                            ).then(
                                                if (isDesktopShell) {
                                                    Modifier.background(desktopPanel)
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                    ) {
                                        NowPlayingScreenContent(
                                            navController = navController,
                                            sharedViewModel = viewModel,
                                            isExpanded = true,
                                            dismissIcon = TopifyIcons.ArrowForwardIos,
                                        ) {
                                            isShowNowPlaylistScreen = false
                                        }
                                    }
                                }
                            }
                        }
                    }
                    BusyPill(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = innerPadding.calculateBottomPadding() + 12.dp),
                    )
                    UpdateBanner(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 8.dp)
                            .padding(bottom = innerPadding.calculateBottomPadding() + 8.dp),
                    )
                }

                if (isShowNowPlaylistScreen && !isTabletLandscape) {
                    NowPlayingScreen(
                        navController = navController,
                    ) {
                        isShowNowPlaylistScreen = false
                    }
                }

                SharedLinkPrompt()

                // Desktop's quiet update check: on open, then every six hours while the app stays up.
                LaunchedEffect(Unit) {
                    while (true) {
                        Updater.checkQuiet()
                        delay(Updater.INTERVAL)
                    }
                }


                SharePrompt()
                // The fade and the pause are the whole ending; this only resets the timer to off.
                LaunchedEffect(sleepTimerState.isDone) {
                    if (sleepTimerState.isDone) viewModel.stopSleepTimer()
                }
            },
        )
    }
}

/**
 * The colour of the cover at [url], for "Adapt colors to artwork"; null when [url] is null. Picked
 * the way the M3 Expressive player seeds its scheme. The previous colour stays until the new cover
 * is decoded; a colourless cover, or one that fails to load, then drops back to the theme, as on
 * desktop (#522: keeping the last track's colour paints this one in a cover it doesn't have).
 * The mini player has already loaded the same cover, so this is a disk-cache read.
 */
@Composable
private fun rememberArtworkColor(
    url: String?,
    enabled: Boolean,
    // The last colour, kept by the view model: a cold start opens in it while the saved queue comes
    // back, and a recreated activity carries on in it instead of flashing the theme's accent.
    saved: Color?,
    onColor: (Color?) -> Unit,
): Color? {
    val context = LocalPlatformContext.current
    var color by remember { mutableStateOf(saved) }
    // Until the first track shows up, no track means the queue isn't restored yet, not nothing playing.
    // ponytail: a saved queue that fails to come back leaves the saved colour up until something plays.
    var sawTrack by remember { mutableStateOf(false) }
    LaunchedEffect(url, enabled) {
        if (!enabled || url == null) {
            if (!enabled || sawTrack) color = null
        } else {
            sawTrack = true
            // Decoded on the track change; the open player reads the covers around it ahead and
            // blends them as they slide (rememberPagerCoverColor).
            color = coverColor(context, url)
        }
        onColor(color)
    }
    return color.takeIf { enabled }
}

// The tester's phone held upright (#13); its Classic player was checked at this width.
private val PANEL_MIN_WIDTH = 384.dp
