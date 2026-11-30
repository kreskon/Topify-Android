package com.kreskon.topify.ui.theme

import androidx.compose.ui.graphics.Color

// ===== Brand =====

/**
 * Seed for the generated schemes (a custom colour the user has not picked yet). Topify's pink, the
 * deeper of the app icon's two: the desktop app's `--primary` in its light palette.
 */
val seed = Color(0xFFEB1287)

// ===== Topify palette =====
// Converted from the desktop app's default theme tokens (ui/src/routes/layout.css, oklch with every
// `--tint-*` at 0). The neutrals are pure greys; the accent is the app icon's pink.

internal object TopifyDark {
    val background = Color(0xFF0A0A0A)
    val foreground = Color(0xFFFAFAFA)
    val card = Color(0xFF171717) // the desktop's --popover: a phone's cards have no border to set them apart
    val primary = Color(0xFFFF54A5) // the icon's bright pink
    val onPrimary = Color(0xFF130B0E) // near-black: white on the bright pink is under 3:1
    val primaryContainer = Color(0xFFEB1287) // the icon's deep pink, used as a fill
    val onPrimaryContainer = Color(0xFFFFFFFF)
    val secondary = Color(0xFF232323)
    val muted = Color(0xFF242424)
    val mutedForeground = Color(0xFFA1A1A1)
    val ring = Color(0xFF6F6F6F)
    val border = Color(0x1AFFFFFF)
    val destructive = Color(0xFFFF6467)

    // Surface ramp, darkest to lightest: a step under the page, then the desktop's --sidebar,
    // --card, --popover and --secondary.
    val surfaceLowest = Color(0xFF060606)
    val surfaceLow = Color(0xFF101010)
    val surface = Color(0xFF141414)
    val surfaceHigh = Color(0xFF171717)
    val surfaceHighest = Color(0xFF232323)
}

internal object TopifyLight {
    val background = Color(0xFFFFFFFF)
    val foreground = Color(0xFF0A0A0A)
    val primary = Color(0xFFEB1287) // the icon's deep pink: white reads on it, and it reads on white
    val onPrimary = Color(0xFFFFFFFF)
    val primaryContainer = Color(0xFFFFDCE9)
    val onPrimaryContainer = Color(0xFF9B0058)
    val secondary = Color(0xFFF3F3F3)
    val onSecondary = Color(0xFF181818)
    val muted = Color(0xFFF0F0F0)
    val mutedForeground = Color(0xFF6C6C6C)
    val border = Color(0xFFE4E4E4)
    val ring = Color(0xFFA2A2A2)
    val destructive = Color(0xFFE7000B)
}

// ===== Preset palettes =====
// Desktop's preset themes (layout.css), oklch converted to sRGB, translucent borders flattened onto
// the background. One mode each, as its shadcn tokens; [Palette.scheme] maps them onto Material roles.

internal class Palette(
    val background: Long,
    val foreground: Long,
    val card: Long,
    val primary: Long,
    val onPrimary: Long,
    val secondary: Long,
    val onSecondary: Long,
    val muted: Long,
    val mutedForeground: Long,
    val border: Long,
    val ring: Long,
    val destructive: Long,
)

// The colours are popular open palettes under Topify's own names, the source above each pair
// (credits in THIRD-PARTY-NOTICES.md). Accent and muted text are darkened in light mode where
// needed to read at 4.5:1 on the background, as on desktop.

// Lo-fi: after Catppuccin (Latte / Mocha), MIT.
internal val LofiLight =
    Palette(0xFFEFF1F5, 0xFF4C4F69, 0xFFF9F9FB, 0xFF8839EF, 0xFFEFF1F5, 0xFFD9DCE4, 0xFF4C4F69, 0xFFD9DCE4, 0xFF696C82, 0xFFCCD0DA, 0xFF8839EF, 0xFFD20F39)
internal val LofiDark =
    Palette(0xFF1E1E2E, 0xFFCDD6F4, 0xFF262738, 0xFFCBA6F7, 0xFF1E1E2E, 0xFF313244, 0xFFCDD6F4, 0xFF313244, 0xFFA6ADC8, 0xFF313244, 0xFFCBA6F7, 0xFFF38BA8)

// Nocturne: after Dracula / Alucard, MIT.
internal val NocturneLight =
    Palette(0xFFFFFBEB, 0xFF1F1F1F, 0xFFFFFDF6, 0xFF644AC9, 0xFFFFFBEB, 0xFFE4E3E4, 0xFF1F1F1F, 0xFFE4E3E4, 0xFF6C664B, 0xFFE6E2D0, 0xFF644AC9, 0xFFCB3A2A)
internal val NocturneDark =
    Palette(0xFF282A36, 0xFFF8F8F2, 0xFF323442, 0xFFBD93F9, 0xFF282A36, 0xFF44475A, 0xFFF8F8F2, 0xFF44475A, 0xFF9BA6C4, 0xFF44475A, 0xFFBD93F9, 0xFFFF5555)

// City Pop: after Tokyo Night (Night, MIT; the light Day variant from tokyonight.nvim, Apache-2.0).
internal val CityPopLight =
    Palette(0xFFE1E2E7, 0xFF3760BF, 0xFFE9E9ED, 0xFF0761CA, 0xFFFFFFFF, 0xFFD0D5E3, 0xFF3760BF, 0xFFD0D5E3, 0xFF50609D, 0xFFC4C8DA, 0xFF0761CA, 0xFFF52A65)
internal val CityPopDark =
    Palette(0xFF1A1B26, 0xFFC0CAF5, 0xFF1F2335, 0xFF7AA2F7, 0xFF1A1B26, 0xFF292E42, 0xFFC0CAF5, 0xFF292E42, 0xFF858DB4, 0xFF292E42, 0xFF7AA2F7, 0xFFF7768E)

// Vinyl: after Gruvbox, MIT/X11.
internal val VinylLight =
    Palette(0xFFFBF1C7, 0xFF3C3836, 0xFFF9F5D7, 0xFFAF3A03, 0xFFFBF1C7, 0xFFEBDBB2, 0xFF3C3836, 0xFFEBDBB2, 0xFF76695E, 0xFFE0D1AC, 0xFFAF3A03, 0xFF9D0006)
internal val VinylDark =
    Palette(0xFF282828, 0xFFEBDBB2, 0xFF32302F, 0xFFFE8019, 0xFF282828, 0xFF3C3836, 0xFFEBDBB2, 0xFF3C3836, 0xFFA89984, 0xFF3C3836, 0xFFFE8019, 0xFFFB4934)

// Ambient: after Nord, MIT.
internal val AmbientLight =
    Palette(0xFFECEFF4, 0xFF2E3440, 0xFFF7F9FB, 0xFF4A6C96, 0xFFECEFF4, 0xFFDDE2EC, 0xFF2E3440, 0xFFDDE2EC, 0xFF4C566A, 0xFFD8DEE9, 0xFF4A6C96, 0xFFBF616A)
internal val AmbientDark =
    Palette(0xFF2E3440, 0xFFECEFF4, 0xFF343B49, 0xFF88C0D0, 0xFF2E3440, 0xFF3B4252, 0xFFECEFF4, 0xFF3B4252, 0xFFA0A8B7, 0xFF3B4252, 0xFF88C0D0, 0xFFBF616A)

// Acoustic: after Everforest, MIT.
internal val AcousticLight =
    Palette(0xFFFDF6E3, 0xFF5C6A72, 0xFFFEFBF1, 0xFF677900, 0xFFFDF6E3, 0xFFEFEBD4, 0xFF5C6A72, 0xFFEFEBD4, 0xFF64726C, 0xFFE6E2CC, 0xFF677900, 0xFFF85552)
internal val AcousticDark =
    Palette(0xFF2D353B, 0xFFD3C6AA, 0xFF313B40, 0xFFA7C080, 0xFF2D353B, 0xFF3D484D, 0xFFD3C6AA, 0xFF3D484D, 0xFF9DA9A0, 0xFF3D484D, 0xFFA7C080, 0xFFE67E80)

// ponytail: desktop's AMOLED cards are black and set apart by borders. Phone cards have no border,
// so the card takes AMOLED's secondary grey (#171717) instead; the page stays #000000.
internal val AmoledDark =
    Palette(0xFF000000, 0xFFFAFAFA, 0xFF171717, 0xFFFAFAFA, 0xFF0A0A0A, 0xFF171717, 0xFFFAFAFA, 0xFF0F0F0F, 0xFFA1A1A1, 0xFF242424, 0xFF737373, 0xFFFF6467)

/** Desktop's eight accent swatches, mid-tones that read as a fill under white text in both modes. */
val AccentSwatches = listOf("E11D48", "EA580C", "D97706", "16A34A", "0D9488", "2563EB", "7C3AED", "DB2777")

/** Material You's seed where there is no wallpaper colour (below Android 12): desktop's purple. */
internal val MaterialYouSeed = Color(0xFF6750A4)

// ===== Semantic colors (not derivable from the color scheme) =====

/** Liked/favorite state (heart buttons, favorite tiles). */
val favoriteColor = Color(0xFFFF54A5)

/** Currently playing lyric line: plain white, as on the desktop app. */
val lyricActiveColor = Color(0xFFFFFFFF)

val shimmerBackground = Color(0x7E383737)
val shimmerLine = Color(0xFF4D4848)

// Light-theme counterparts of the shimmer tokens.
val shimmerBackgroundLight = Color(0x7EDCD8D8)
val shimmerLineLight = Color(0xFFCFC8C8)

val overlay = Color(0x32242424)
val blackMoreOverlay = Color(0x8f242424)

// ===== Desktop shell =====
// Spotify-style layering for the desktop window: the window itself takes the extreme, panels
// step one shade back towards the middle so they read as raised. The light panel is not here —
// it comes from colorScheme.surfaceContainer, which already sits at the right distance.

val desktopWindowDark = Color(0xFF000000)
val desktopWindowLight = Color(0xFFFFFFFF)
val desktopPanelDark = Color(0xFF121212)

// ===== Desktop window controls =====
// The macOS traffic lights. Fixed by convention rather than by theme — users read these by
// colour, so they stay the same in light and dark.

val windowCloseButton = Color(0xFFFF605C)
val windowCloseButtonHover = Color(0xFFE54942)
val windowMinimiseButton = Color(0xFFFFBD44)
val windowMinimiseButtonHover = Color(0xFFE5A93D)
val windowMaximiseButton = Color(0xFF00CA4E)
val windowMaximiseButtonHover = Color(0xFF00B344)

// ===== Legacy — do not add new usages =====

/**
 * Old M3 primary (lavender). Kept only for the SettingScreen storage bar,
 * which stays untouched by owner's decision.
 */
@Deprecated("Legacy storage bar color only — use MaterialTheme.colorScheme.primary in new code")
val md_theme_dark_primary = Color(0xFFB2C5FF)
