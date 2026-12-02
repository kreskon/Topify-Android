package com.kreskon.topify.discord

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

/** The artwork's corner: Topify's badge, the artist's picture, or nothing. */
class BadgeTest {
    private val track =
        DiscordTrack(
            videoId = "vid",
            title = "Tell Ur Girlfriend",
            artists = "Lay Bankz, Guest",
            artistId = "UCartist",
            album = "After 7",
            albumId = "MPREalbum",
            thumbnail = "https://art",
            artistName = "Lay Bankz",
        )

    private fun assets(
        cfg: DiscordConfig,
        t: DiscordTrack = track,
        art: String? = "mp:art",
        avatar: String? = null,
    ): JsonObject? = activity(t, cfg, playing = true, start = 1L, end = 2L, art = art, badge = "mp:badge", avatar = avatar)["assets"]?.jsonObject

    private fun JsonObject.text(key: String): String? = this[key]?.jsonPrimitive?.content

    @Test
    fun anOldBadgeSwitchThatWasOnBecomesTopify() {
        assertEquals("topify", DiscordConfig.parse("""{"badge":true}""").badge)
    }

    @Test
    fun anOldBadgeSwitchThatWasOffBecomesOff() {
        assertEquals("off", DiscordConfig.parse("""{"badge":false}""").badge)
    }

    @Test
    fun migratingTheSwitchKeepsTheRestOfTheCard() {
        val cfg = DiscordConfig.parse("""{"badge":false,"line2":"album","show_paused":true}""")
        assertEquals("album", cfg.line2)
        assertEquals(true, cfg.showPaused)
    }

    @Test
    fun theStoredChoiceWinsOverALeftoverSwitch() {
        assertEquals("artist", DiscordConfig.parse("""{"badge":false,"badge_kind":"artist"}""").badge)
    }

    @Test
    fun nothingStoredIsTopifysBadge() {
        assertEquals("topify", DiscordConfig.parse(null).badge)
        assertEquals("topify", DiscordConfig.parse("{}").badge)
        assertEquals("topify", DiscordConfig.parse("not json").badge)
    }

    @Test
    fun theChoiceSurvivesASaveWithoutTheOldSwitch() {
        val json = DiscordConfig(badge = "artist").toJson()
        assertFalse("\"badge\":" in json, "the old boolean key is not written back")
        assertEquals("artist", DiscordConfig.parse(json).badge)
    }

    @Test
    fun topifyPutsTheBadgeInTheCorner() {
        val a = assets(DiscordConfig(badge = "topify"), avatar = "mp:avatar")!!
        assertEquals("mp:badge", a.text("small_image"), "the artist's picture is for artist mode only")
        assertEquals("Topify", a.text("small_text"))
        assertNull(a["small_url"])
    }

    @Test
    fun artistPutsTheFirstArtistInTheCorner() {
        val a = assets(DiscordConfig(badge = "artist"), avatar = "mp:avatar")!!
        assertEquals("mp:avatar", a.text("small_image"))
        assertEquals("Lay Bankz", a.text("small_text"), "the first artist, not the whole credit")
        assertEquals("https://music.youtube.com/channel/UCartist", a.text("small_url"))
        assertEquals("mp:art", a.text("large_image"))
    }

    @Test
    fun artistWithoutAPictureFallsBackToTheBadge() {
        val a = assets(DiscordConfig(badge = "artist"), avatar = null)!!
        assertEquals("mp:badge", a.text("small_image"))
        assertEquals("Topify", a.text("small_text"))
        assertNull(a["small_url"])
    }

    @Test
    fun artistWithoutAnIdLeavesTheLinkOut() {
        val t = track.copy(artistId = null, artistName = null)
        val a = assets(DiscordConfig(badge = "artist"), t = t, avatar = "mp:avatar")!!
        assertEquals("Lay Bankz, Guest", a.text("small_text"), "no first artist known: the credit line")
        assertNull(a["small_url"])
    }

    @Test
    fun offLeavesTheCornerEmpty() {
        val a = assets(DiscordConfig(badge = "off"), avatar = "mp:avatar")!!
        assertEquals("mp:art", a.text("large_image"))
        assertNull(a["small_image"])
        assertNull(a["small_text"])
        assertNull(a["small_url"])
    }

    @Test
    fun noArtworkMeansNoCorner() {
        assertNull(assets(DiscordConfig(badge = "artist"), art = null, avatar = "mp:avatar"), "small_image alone would become the artwork")
        assertNull(assets(DiscordConfig(badge = "topify"), art = null))
        assertNull(assets(DiscordConfig(badge = "artist", cover = false), avatar = "mp:avatar"))
    }

    @Test
    fun hideDetailsSendsNoCorner() {
        val a = activity(track, DiscordConfig(badge = "artist", hideDetails = true), true, 1L, 2L, "mp:art", "mp:badge", "mp:avatar")
        assertEquals(setOf("name", "type", "status_display_type"), a.keys)
    }

    @Test
    fun theAvatarIsTheSmallestSharpSizeSquared() {
        val banner =
            listOf(
                ArtistPicture("https://lh3.googleusercontent.com/a=w540-h225-p-l90-rj", 540, 225),
                ArtistPicture("https://lh3.googleusercontent.com/a=w1080-h450-p-l90-rj", 1080, 450),
                ArtistPicture("https://lh3.googleusercontent.com/a=w2880-h1200-p-l90-rj", 2880, 1200),
            )
        assertEquals("https://lh3.googleusercontent.com/a=w225-h225-p-l90-rj", pickAvatar(banner))
        val square =
            listOf(
                ArtistPicture("https://yt3.ggpht.com/b=w60-h60-p-l90-rj", 60, 60),
                ArtistPicture("https://yt3.ggpht.com/b=w120-h120-p-l90-rj", 120, 120),
                ArtistPicture("https://yt3.ggpht.com/b=w544-h544-p-l90-rj", 544, 544),
            )
        assertEquals("https://yt3.ggpht.com/b=w120-h120-p-l90-rj", pickAvatar(square))
    }

    @Test
    fun withNothingSharpEnoughTheLargestDoes() {
        val small = listOf(ArtistPicture("https://x/c=w60-h60", 60, 60), ArtistPicture("https://x/c=w90-h90", 90, 90))
        assertEquals("https://x/c=w90-h90", pickAvatar(small))
        assertEquals("https://x/d", pickAvatar(listOf(ArtistPicture("https://x/d", 0, 0))), "no size known: left as it is")
        assertNull(pickAvatar(emptyList()))
    }
}
