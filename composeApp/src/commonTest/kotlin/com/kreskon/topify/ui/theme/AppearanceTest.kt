package com.kreskon.topify.ui.theme

import androidx.compose.ui.graphics.Color
import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.ui.screen.home.hex
import com.kreskon.topify.ui.screen.home.toHsv
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppearanceTest {
    @Test
    fun oldColourSettingsCarryOver() {
        val custom = Appearance.parse(null, DataStoreManager.THEME_COLOR_CUSTOM, "FF9B72CF")
        assertEquals("9B72CF", custom.accent)
        assertEquals(ThemePreset.DEFAULT, custom.theme)
        assertEquals(Appearance.WALLPAPER, Appearance.parse(null, DataStoreManager.THEME_COLOR_WALLPAPER, "FFA50036").accent)
        assertNull(Appearance.parse(null, DataStoreManager.THEME_COLOR_DEFAULT, "FFA50036").accent)
    }

    @Test
    fun storedPicksWinAndSurviveUnknownValues() {
        val picked = Appearance(theme = ThemePreset.VINYL, accent = "2563EB", radius = 12f, fontFiles = listOf("/f/a.ttf"))
        assertEquals(picked, Appearance.parse(Appearance.encode(picked), DataStoreManager.THEME_COLOR_CUSTOM, "FF000000"))
        // A preset this build doesn't know falls back to Default instead of dropping everything.
        val future = Appearance.parse("""{"theme":"TOKYO_NIGHT","accent":"16A34A"}""", DataStoreManager.THEME_COLOR_DEFAULT, "")
        assertEquals(ThemePreset.DEFAULT, future.theme)
        assertEquals("16A34A", future.accent)
    }

    @Test
    fun renamedAndRemovedThemesCarryOver() {
        fun stored(theme: String) = Appearance.parse("""{"theme":"$theme","accent":"16A34A"}""", DataStoreManager.THEME_COLOR_DEFAULT, "")
        assertEquals(ThemePreset.LOFI, stored("CATPPUCCIN").theme, "Catppuccin carries over to its renamed theme")
        assertEquals(ThemePreset.DEFAULT, stored("CAFFEINE").theme, "Caffeine is gone")
        assertEquals(ThemePreset.DEFAULT, stored("NEON").theme, "Neon is gone")
        assertEquals(ThemePreset.AMOLED, stored("AMOLED").theme, "a theme that still exists stays")
        assertEquals(ThemePreset.MATERIAL_YOU, stored("MATERIAL_YOU").theme, "a theme that still exists stays")
        assertEquals(ThemePreset.CITY_POP, stored("CITY_POP").theme, "a new theme is kept")
        assertEquals("16A34A", stored("CATPPUCCIN").accent, "the overrides come along")
    }

    @Test
    fun migratedPickIsWrittenBackOnce() {
        val migrated = Appearance.migrate("""{"theme":"CATPPUCCIN","accent":"16A34A"}""")
        assertEquals("""{"theme":"LOFI","accent":"16A34A"}""", migrated)
        assertEquals("""{"theme":"DEFAULT"}""", Appearance.migrate("""{"theme":"NEON"}"""))
        assertNull(Appearance.migrate(migrated), "a migrated pick is current")
        assertNull(Appearance.migrate("""{"theme":"TOKYO_NIGHT"}"""), "a preset this build doesn't know is left alone")
        assertNull(Appearance.migrate(null), "nothing stored, nothing to migrate")
        assertNull(Appearance.migrate("not json"))
    }

    @Test
    fun droppedFontsGoBackToTheTheme() {
        fun stored(json: String) = Appearance.parse(json, DataStoreManager.THEME_COLOR_DEFAULT, "")
        val look = stored("""{"fontBody":"OXANIUM","fontHeading":"MONTSERRAT","fontFiles":["/f/a.ttf"]}""")
        assertNull(look.fontBody, "Oxanium (no Cyrillic) is dropped")
        assertEquals(AppFont.ONEST.name, look.bodyFont, "the row follows the theme again")
        assertEquals("MONTSERRAT", look.fontHeading, "a bundled font that stays is kept")
        assertEquals(listOf("/f/a.ttf"), look.fontFiles)
        assertNull(stored("""{"fontHeading":"OUTFIT"}""").fontHeading, "Outfit (no Cyrillic) is dropped")
        assertNull(stored("""{"fontHeading":"DM_SANS"}""").fontHeading, "DM Sans (no Cyrillic) is dropped")
        assertEquals("/f/a.ttf", stored("""{"fontBody":"/f/a.ttf"}""").fontBody, "a user's own font file is kept")
        assertEquals("""{"fontBody":null,"fontHeading":"INTER"}""", Appearance.migrate("""{"fontBody":"OUTFIT","fontHeading":"INTER"}"""))
        assertNull(Appearance.migrate("""{"fontBody":"INTER"}"""), "no override on a dropped font, nothing to migrate")
    }

    @Test
    fun resetKeepsThemeAndLoadedFonts() {
        val picked = Appearance(ThemePreset.LOFI, "E11D48", 200f, 3f, "MONTSERRAT", null, listOf("/f/a.ttf"))
        assertEquals(Appearance(ThemePreset.LOFI, fontFiles = listOf("/f/a.ttf")), picked.reset())
        assertEquals(true, picked.reset().isPlain)
    }

    @Test
    fun pickerColoursRoundTrip() {
        for (hex in AccentSwatches + listOf("000000", "FFFFFF", "FF0000", "808080")) {
            val (h, s, v) = parseThemeColorHex(hex)!!.toHsv()
            assertEquals(hex, Color.hsv(h, s, v).hex(), "round trip of $hex")
        }
    }
}
