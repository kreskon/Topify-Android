package com.kreskon.topify.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ThemeSchemeTest {
    // A gold cover, the kind "Adapt colors to artwork" reads off a playing (or paused) track.
    private val cover = Color(0xFFD4B13C)

    @Test
    fun pickedAccentShowsWhileACoverIsLoaded() {
        for (isDark in listOf(true, false)) {
            val look = Appearance(accent = "2563EB")
            val withCover = themeScheme(look, isDark, wallpaper = null, artwork = cover)
            val withoutCover = themeScheme(look, isDark, wallpaper = null)
            assertEquals(withoutCover.primary, withCover.primary, "the picked accent, dark=$isDark")
            assertNotEquals(withoutCover.background, withCover.background, "the cover still tints the page, dark=$isDark")
        }
    }

    @Test
    fun wallpaperAccentShowsWhileACoverIsLoaded() {
        val wallpaper = darkColorScheme(primary = Color(0xFF00AA88), onPrimary = Color.Black)
        val scheme = themeScheme(Appearance(accent = Appearance.WALLPAPER), true, wallpaper, artwork = cover)
        assertEquals(wallpaper.primary, scheme.primary)
    }

    @Test
    fun themesOwnAccentGivesWayToTheCover() {
        val own = themeScheme(Appearance(), true, wallpaper = null)
        val covered = themeScheme(Appearance(), true, wallpaper = null, artwork = cover)
        assertEquals(TopifyDarkColorScheme.primary, own.primary, "the icon's pink by default")
        assertNotEquals(own.primary, covered.primary, "the cover takes over the theme's own accent")
    }

    @Test
    fun materialYouSeedsFromThePickedAccentOverTheCover() {
        val look = Appearance(theme = ThemePreset.MATERIAL_YOU, accent = "2563EB")
        assertEquals(themeScheme(look, true, wallpaper = null).primary, themeScheme(look, true, wallpaper = null, artwork = cover).primary)
        val own = Appearance(theme = ThemePreset.MATERIAL_YOU)
        assertNotEquals(themeScheme(own, true, wallpaper = null).primary, themeScheme(own, true, wallpaper = null, artwork = cover).primary)
    }
}
