package com.kreskon.topify.ui.navigation.destination.library

import kotlinx.serialization.Serializable

/** The Spotify import; [link] is a Spotify link shared to Topify, read on arrival. */
@Serializable
data class SpotifyImportDestination(
    val link: String? = null,
)
