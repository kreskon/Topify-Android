package com.kreskon.topify.ui.navigation.graph

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kreskon.topify.common.LibraryChipType
import com.kreskon.topify.ui.component.BottomNavScreen
import com.kreskon.topify.ui.component.topifyTabIndex
import com.kreskon.topify.ui.navigation.destination.home.HomeDestination
import com.kreskon.topify.ui.theme.ForceDarkContent
import com.kreskon.topify.ui.navigation.destination.library.AlbumsDestination
import com.kreskon.topify.ui.navigation.destination.library.ArtistsDestination
import com.kreskon.topify.ui.navigation.destination.library.DownloadsDestination
import com.kreskon.topify.ui.navigation.destination.library.LibraryDestination
import com.kreskon.topify.ui.navigation.destination.library.MixForYouDestination
import com.kreskon.topify.ui.navigation.destination.library.PlaylistsDestination
import com.kreskon.topify.ui.navigation.destination.library.PodcastsDestination
import com.kreskon.topify.ui.navigation.destination.library.SongsDestination
import com.kreskon.topify.ui.navigation.destination.player.FullscreenDestination
import com.kreskon.topify.ui.navigation.destination.search.SearchDestination
import com.kreskon.topify.ui.screen.home.HomeScreen
import com.kreskon.topify.ui.screen.library.LibraryScreen
import com.kreskon.topify.ui.screen.library.MixForYouScreen
import com.kreskon.topify.ui.screen.other.SearchScreen
import com.kreskon.topify.ui.screen.player.FullscreenPlayer

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    tabs: List<BottomNavScreen>,
    startDestination: Any = HomeDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    val lockedLibrary: @Composable (LibraryChipType) -> Unit = { chip ->
        LibraryScreen(innerPadding = innerPadding, navController = navController, onScrolling = onScrolling, lockedChip = chip)
    }
    NavHost(
        navController,
        startDestination = startDestination,
        // Opening a page slides it in from the right and back slides it out the same way. Switching
        // tabs slides the way the tab bar reads; leaving a page for another tab only fades, since the
        // page has no place in the bar.
        enterTransition = {
            when (val dir = tabDirection(initialState.destination, targetState.destination, tabs)) {
                0 -> fadeIn()
                else -> fadeIn() + slideInHorizontally { it * dir }
            }
        },
        exitTransition = {
            when (val dir = tabDirection(initialState.destination, targetState.destination, tabs)) {
                0 -> fadeOut()
                else -> fadeOut() + slideOutHorizontally { -it * dir }
            }
        },
        popEnterTransition = {
            fadeIn() + slideInHorizontally { -it }
        },
        popExitTransition = {
            fadeOut() + slideOutHorizontally { it }
        },
    ) {
        // Bottom bar destinations
        composable<HomeDestination> {
            HomeScreen(
                onScrolling = onScrolling,
                navController = navController,
            )
        }
        composable<SearchDestination> {
            SearchScreen(
                navController = navController,
                innerPadding = innerPadding,
            )
        }
        composable<LibraryDestination> {
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // The tabs that are Library on one chip, without the chip row.
        composable<PlaylistsDestination> { lockedLibrary(LibraryChipType.LOCAL_PLAYLIST) }
        composable<AlbumsDestination> { lockedLibrary(LibraryChipType.ALBUMS) }
        composable<ArtistsDestination> { lockedLibrary(LibraryChipType.ARTISTS) }
        composable<SongsDestination> { lockedLibrary(LibraryChipType.SONGS) }
        composable<DownloadsDestination> { lockedLibrary(LibraryChipType.DOWNLOADED_PLAYLIST) }
        composable<PodcastsDestination> { lockedLibrary(LibraryChipType.FAVORITE_PODCAST) }
        // Only reachable as a tab while signed in to YouTube
        composable<MixForYouDestination> {
            MixForYouScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        composable<FullscreenDestination> {
            ForceDarkContent {
                FullscreenPlayer(
                    navController,
                    hideNavBar = hideNavBar,
                    showNavBar = {
                        showNavBar.invoke(true)
                        showNowPlayingSheet.invoke()
                    },
                )
            }
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}

/** 1 slides forward (from the right), -1 backward, 0 fades: a tab switch that starts on a page. */
private fun tabDirection(
    from: NavDestination,
    to: NavDestination,
    tabs: List<BottomNavScreen>,
): Int {
    val fromTab = topifyTabIndex(from, tabs)
    val toTab = topifyTabIndex(to, tabs)
    return when {
        toTab < 0 -> 1
        fromTab < 0 -> 0
        toTab < fromTab -> -1
        else -> 1
    }
}
