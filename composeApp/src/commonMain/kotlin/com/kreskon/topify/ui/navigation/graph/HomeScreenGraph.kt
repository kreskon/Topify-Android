package com.kreskon.topify.ui.navigation.graph

import com.kreskon.topify.ui.screen.home.DevicesSettingsScreen
import com.kreskon.topify.ui.navigation.destination.home.DevicesSettingsDestination
import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.kreskon.topify.ui.navigation.destination.home.AppLogDestination
import com.kreskon.topify.ui.navigation.destination.home.CreditDestination
import com.kreskon.topify.ui.navigation.destination.home.WhatsNewDestination
import com.kreskon.topify.ui.navigation.destination.home.ListenTogetherDestination
import com.kreskon.topify.ui.navigation.destination.home.MoodDestination
import com.kreskon.topify.ui.navigation.destination.home.NotificationDestination
import com.kreskon.topify.ui.navigation.destination.home.RecentlySongsDestination
import com.kreskon.topify.ui.navigation.destination.home.SettingsDestination
import com.kreskon.topify.ui.navigation.destination.home.DiscordSettingsDestination
import com.kreskon.topify.ui.navigation.destination.home.LyricsSourcesDestination
import com.kreskon.topify.ui.navigation.destination.home.LastfmSettingsDestination
import com.kreskon.topify.ui.navigation.destination.home.ListenbrainzSettingsDestination
import com.kreskon.topify.ui.navigation.destination.home.NavigationSettingsDestination
import com.kreskon.topify.ui.navigation.destination.home.SettingsSectionDestination
import com.kreskon.topify.ui.screen.home.ListenTogetherScreen
import com.kreskon.topify.ui.screen.home.MoodScreen
import com.kreskon.topify.ui.screen.home.NotificationScreen
import com.kreskon.topify.ui.screen.home.RecentlySongsScreen
import com.kreskon.topify.ui.screen.home.SettingScreen
import com.kreskon.topify.ui.screen.home.DiscordSettingsScreen
import com.kreskon.topify.ui.screen.home.LyricsSourcesScreen
import com.kreskon.topify.ui.screen.home.LastfmSettingsScreen
import com.kreskon.topify.ui.screen.home.ListenbrainzSettingsScreen
import com.kreskon.topify.ui.screen.home.NavigationSettingsScreen
import com.kreskon.topify.ui.screen.home.SettingsSection
import com.kreskon.topify.ui.screen.other.AppLogScreen
import com.kreskon.topify.ui.screen.other.CreditScreen
import com.kreskon.topify.ui.screen.other.WhatsNewScreen

fun NavGraphBuilder.homeScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    composable<CreditDestination> {
        CreditScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    composable<AppLogDestination> {
        AppLogScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    composable<WhatsNewDestination> {
        WhatsNewScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    composable<MoodDestination> { entry ->
        val route = entry.toRoute<MoodDestination>()
        MoodScreen(
            navController = navController,
            params = route.params,
            color = route.color,
            artwork = route.artwork,
            kicker = route.kicker,
        )
    }
    composable<ListenTogetherDestination> {
        ListenTogetherScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<NotificationDestination> {
        NotificationScreen(
            navController = navController,
        )
    }
    composable<RecentlySongsDestination> {
        RecentlySongsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<SettingsDestination> {
        SettingScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<LastfmSettingsDestination> {
        LastfmSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<ListenbrainzSettingsDestination> {
        ListenbrainzSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<LyricsSourcesDestination> {
        LyricsSourcesScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<DevicesSettingsDestination> {
        DevicesSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<DiscordSettingsDestination> {
        DiscordSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<NavigationSettingsDestination> {
        NavigationSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<SettingsSectionDestination> { entry ->
        SettingScreen(
            navController = navController,
            innerPadding = innerPadding,
            section = SettingsSection.valueOf(entry.toRoute<SettingsSectionDestination>().section),
        )
    }
}