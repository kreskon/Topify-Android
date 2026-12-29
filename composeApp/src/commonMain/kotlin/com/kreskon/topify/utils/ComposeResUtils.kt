package com.kreskon.topify.utils

import org.jetbrains.compose.resources.getString
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.spotify_import_notification_channel
import topify.composeapp.generated.resources.spotify_import_notification_creating
import topify.composeapp.generated.resources.spotify_import_notification_matching
import topify.composeapp.generated.resources.spotify_import_stop
import topify.composeapp.generated.resources.added_to_queue
import topify.composeapp.generated.resources.explicit_content_blocked
import topify.composeapp.generated.resources.local_song_stays_here
import topify.composeapp.generated.resources.local_song_unplayable
import topify.composeapp.generated.resources.ltd_guest_added
import topify.composeapp.generated.resources.ltd_user_joined
import topify.composeapp.generated.resources.ltd_host_controls
import topify.composeapp.generated.resources.new_albums
import topify.composeapp.generated.resources.new_singles
import topify.composeapp.generated.resources.playback_bot_check
import topify.composeapp.generated.resources.playback_refused
import topify.composeapp.generated.resources.playback_skipped
import topify.composeapp.generated.resources.time_out_check_internet_connection_or_change_piped_instance_in_settings
import topify.composeapp.generated.resources.youtube_write_failed
import topify.composeapp.generated.resources.update_notification_channel
import topify.composeapp.generated.resources.update_notification_text
import topify.composeapp.generated.resources.update_notification_title
import topify.composeapp.generated.resources.audio_servers_silent
import topify.composeapp.generated.resources.playback_skipped_silent

object ComposeResUtils {
    suspend fun getResString(
        type: StringType,
        vararg format: String,
    ): String =
        when (type) {
            StringType.EXPLICIT_CONTENT_BLOCKED -> {
                getString(Res.string.explicit_content_blocked)
            }

            StringType.TIME_OUT_ERROR -> {
                getString(Res.string.time_out_check_internet_connection_or_change_piped_instance_in_settings, *format)
            }

            StringType.PLAYBACK_REFUSED -> {
                // YouTube's own words ("Sign in to confirm...") read as an account problem to someone
                // who is signed in; the check is on the network, and the next try re-rolls the PoToken.
                if (format.firstOrNull()?.contains("not a bot", ignoreCase = true) == true) {
                    getString(Res.string.playback_bot_check)
                } else {
                    getString(Res.string.playback_refused, *format)
                }
            }

            StringType.PLAYBACK_SKIPPED -> {
                getString(Res.string.playback_skipped, *format)
            }

            StringType.PLAYBACK_SKIPPED_SILENT -> {
                getString(Res.string.playback_skipped_silent, *format)
            }

            StringType.AUDIO_SERVERS_SILENT -> {
                getString(Res.string.audio_servers_silent)
            }

            StringType.LOCAL_SONG_UNPLAYABLE -> {
                getString(Res.string.local_song_unplayable, *format)
            }

            StringType.LOCAL_SONG_STAYS_HERE -> {
                getString(Res.string.local_song_stays_here)
            }

            StringType.NEW_SINGLES -> {
                getString(Res.string.new_singles)
            }

            StringType.NEW_ALBUMS -> {
                getString(Res.string.new_albums)
            }

            StringType.UPDATE_NOTIFICATION_TITLE -> {
                getString(Res.string.update_notification_title, *format)
            }

            StringType.UPDATE_NOTIFICATION_TEXT -> {
                getString(Res.string.update_notification_text)
            }

            StringType.SPOTIFY_IMPORT_CHANNEL -> getString(Res.string.spotify_import_notification_channel)

            StringType.SPOTIFY_IMPORT_MATCHING -> getString(Res.string.spotify_import_notification_matching, *format)

            StringType.SPOTIFY_IMPORT_CREATING -> getString(Res.string.spotify_import_notification_creating)

            StringType.SPOTIFY_IMPORT_STOP -> getString(Res.string.spotify_import_stop)

            StringType.UPDATE_NOTIFICATION_CHANNEL -> {
                getString(Res.string.update_notification_channel)
            }

            StringType.YOUTUBE_WRITE_FAILED -> {
                getString(Res.string.youtube_write_failed)
            }

            StringType.HOST_CONTROLS_PLAYBACK -> {
                getString(Res.string.ltd_host_controls)
            }

            StringType.ADDED_TO_QUEUE -> {
                getString(Res.string.added_to_queue)
            }

            StringType.GUEST_ADDED -> {
                getString(Res.string.ltd_guest_added, *format)
            }

            StringType.USER_JOINED -> {
                getString(Res.string.ltd_user_joined, *format)
            }

        }

    enum class StringType {
        EXPLICIT_CONTENT_BLOCKED,
        TIME_OUT_ERROR,
        PLAYBACK_REFUSED,
        PLAYBACK_SKIPPED,
        PLAYBACK_SKIPPED_SILENT,
        AUDIO_SERVERS_SILENT,
        LOCAL_SONG_UNPLAYABLE,
        LOCAL_SONG_STAYS_HERE,
        NEW_SINGLES,
        NEW_ALBUMS,
        UPDATE_NOTIFICATION_TITLE,
        UPDATE_NOTIFICATION_TEXT,
        SPOTIFY_IMPORT_CHANNEL,
        SPOTIFY_IMPORT_MATCHING,
        SPOTIFY_IMPORT_CREATING,
        SPOTIFY_IMPORT_STOP,
        UPDATE_NOTIFICATION_CHANNEL,
        YOUTUBE_WRITE_FAILED,
        HOST_CONTROLS_PLAYBACK,
        ADDED_TO_QUEUE,
        GUEST_ADDED,
        USER_JOINED,
    }
}