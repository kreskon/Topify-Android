package com.kreskon.topify.discord

import com.kreskon.topify.common.isLocalSong
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject

/**
 * How the card is assembled, as the Discord settings page edits it and its preview draws it.
 *
 * Same field names, string values and defaults as desktop Topify's `RpcConfig`
 * (src-tauri/src/discord.rs), stored as one JSON blob in the `discord_rpc_config` setting. Unlike
 * desktop, the preview and the presence loop share [text], [link] and [button], so there is one copy
 * of the slot rules instead of a Rust one and a TypeScript one that have to agree.
 */
@Serializable
data class DiscordConfig(
    /** Which slot Discord repeats after "Listening to": `app` | `line1` | `line2`. */
    @SerialName("status_line") val statusLine: String = "line2",
    /** Replaces the registered application name. Empty keeps "Topify". */
    @SerialName("app_name") val appName: String = "",
    /** `title` | `artist` | `album`. */
    val line1: String = "title",
    /** `title` | `artist` | `album` | `artist_album` | `off`. */
    val line2: String = "artist",
    /** Show the artwork. Also gates [line3], which Discord only renders with the assets block. */
    val cover: Boolean = true,
    /** `assets.large_text`: a third line under line 2, and the artwork's hover text. */
    val line3: String = "album",
    @SerialName("link_line1") val linkLine1: Boolean = false,
    @SerialName("link_line2") val linkLine2: Boolean = false,
    @SerialName("link_cover") val linkCover: Boolean = false,
    /** Ignored while paused: Discord has no paused state, so a bar left up keeps running. */
    val timestamps: Boolean = true,
    /**
     * The artwork's corner: `topify` (the badge) | `artist` (the first artist's picture, the badge
     * until it loads or when there is none) | `off`. Needs [cover]: alone it becomes the image.
     * Was the boolean `badge`, which [parse] still reads; a new key, so an older build reading
     * this one's config ignores it instead of failing on a string where it expects a boolean.
     */
    @SerialName(BADGE_KEY) val badge: String = "topify",
    /** Keep the card while paused, once something has played this session. */
    @SerialName("show_paused") val showPaused: Boolean = false,
    /** Say only that music is playing. Overrides every other field. */
    @SerialName("hide_details") val hideDetails: Boolean = false,
    /** `listen` | `album` | `artist` | `app` | `off`, in card order. */
    val button1: String = "listen",
    val button2: String = "app",
) {
    val name: String get() = appName.trim().ifEmpty { APP_NAME }

    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json =
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }

        /** Anything unparseable is the default card, never an error. */
        fun parse(stored: String?): DiscordConfig =
            stored?.let {
                runCatching { json.decodeFromJsonElement(serializer(), migrate(json.parseToJsonElement(it).jsonObject)) }.getOrNull()
            } ?: DiscordConfig()

        /** The badge used to be a switch: on was Topify's badge, off was off. A stored choice wins. */
        private fun migrate(stored: JsonObject): JsonObject {
            val old = (stored["badge"] as? JsonPrimitive)?.booleanOrNull
            if (old == null || BADGE_KEY in stored) return stored
            return JsonObject(stored + (BADGE_KEY to JsonPrimitive(if (old) "topify" else "off")))
        }
    }
}

private const val BADGE_KEY = "badge_kind"

/** What the card needs to know about a track. */
data class DiscordTrack(
    val videoId: String,
    val title: String,
    val artists: String,
    val artistId: String? = null,
    val album: String? = null,
    val albumId: String? = null,
    val thumbnail: String? = null,
    /** The first artist alone, whose [artistId] this is: the corner's hover text in artist mode. */
    val artistName: String? = null,
)

/** The DataStore key the config blob lives under, same name as desktop's setting. */
const val DISCORD_CONFIG_KEY = "discord_rpc_config"

const val APP_NAME = "Topify"
const val APP_URL = "https://github.com/kreskon/Topify-Android"

/**
 * The badge Discord draws over the artwork's corner: desktop's, served from its repo. The mark at
 * about half size on a dark disc, because Discord crops the small image to a circle and the
 * full-bleed app icon crowded the corner.
 */
const val BADGE_URL = "https://raw.githubusercontent.com/kreskon/Topify/master/assets/discord/badge.png"

/** One size of an artist's picture, as YouTube lists them. */
data class ArtistPicture(
    val url: String,
    val width: Int,
    val height: Int,
)

/** The corner is drawn at most about 60px on a dense screen: this short side stays sharp there. */
private const val AVATAR_PX = 120

/**
 * The artist picture to send for the corner: the smallest size at least [AVATAR_PX] on its short
 * side, else the largest there is, asked for square. The artist page's picture is a wide banner and
 * Discord crops the corner to a circle, so the square is cut from the banner's middle.
 */
fun pickAvatar(pictures: List<ArtistPicture>): String? {
    val pick =
        pictures.filter { minOf(it.width, it.height) >= AVATAR_PX }.minByOrNull { it.width * it.height }
            ?: pictures.maxByOrNull { it.width * it.height }
            ?: return null
    val side = minOf(pick.width, pick.height)
    return if (side > 0) pick.url.replace(Regex("=w\\d+-h\\d+"), "=w$side-h$side") else pick.url
}

private const val SONG_URL = "https://music.youtube.com/watch?v="
private const val ARTIST_URL = "https://music.youtube.com/channel/"
private const val ALBUM_URL = "https://music.youtube.com/browse/"
private const val MAX_FIELD = 128
private const val MAX_BUTTON_URL = 512

/**
 * The text a slot resolves to, or null when the track has nothing for it: an album-less single
 * with line 2 set to Album drops the line rather than showing a blank one.
 */
fun DiscordTrack.text(slot: String): String? {
    val artist = artists.takeIf { it.isNotBlank() }
    val album = album?.takeIf { it.isNotBlank() }
    return when (slot) {
        "title" -> title.takeIf { it.isNotBlank() }
        "artist" -> artist
        "album" -> album
        "artist_album" -> if (artist != null && album != null) "$artist · $album" else artist ?: album
        else -> null
    }
}

/** Where a slot points when made clickable: the link follows the content it shows. */
fun DiscordTrack.link(slot: String): String? =
    when (slot) {
        "title" -> videoId.takeIf { it.isNotEmpty() && !it.isLocalSong() }?.let { SONG_URL + it }
        "artist", "artist_album" -> artistId?.takeIf { it.isNotEmpty() }?.let { ARTIST_URL + it }
        "album" -> albumId?.takeIf { it.isNotEmpty() }?.let { ALBUM_URL + it }
        else -> null
    }

/**
 * One button slot as (label, url), or null when off or the track has nothing to open. The labels
 * stay English: they go over the wire, and the preview has to show what friends will read.
 */
fun DiscordTrack.button(kind: String): Pair<String, String>? {
    val (label, url) =
        when (kind) {
            "listen" -> "Listen on YouTube Music" to link("title")
            "album" -> "View album" to link("album")
            "artist" -> "View artist" to link("artist")
            "app" -> "Get Topify" to APP_URL
            else -> return null
        }
    return url?.takeIf { it.length <= MAX_BUTTON_URL }?.let { label to it }
}

/** Line 1 is the one line Discord will not draw a card without, so an empty slot falls back to the title. */
fun DiscordTrack.line1Slot(cfg: DiscordConfig): String = if (text(cfg.line1) != null) cfg.line1 else "title"

/**
 * Clamp to Discord's 2 to 128 character window: either violation rejects the whole payload.
 * Short values are padded with braille blanks, which render empty and survive Discord's trimming.
 */
internal fun field(s: String): String {
    var out = if (s.length > MAX_FIELD) s.take(MAX_FIELD - 1) + "…" else s
    while (out.length < 2) out += "⠀"
    return out
}
