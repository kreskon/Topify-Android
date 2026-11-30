package com.kreskon.topify.ui.theme

import androidx.compose.ui.graphics.Color
import com.kreskon.topify.domain.manager.DataStoreManager
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject

/**
 * The theme presets, desktop Topify's palettes (ui/src/routes/layout.css). Default is the app's own
 * hand-tuned scheme ([TopifyDarkColorScheme]); Material You is generated (wallpaper or a seed); the
 * rest are the desktop's token sets, light and dark. Labels are names, the same in every language.
 * A renamed or removed entry is mapped over in [Appearance.migrate].
 */
enum class ThemePreset(
    val label: String,
    internal val light: Palette? = null,
    internal val dark: Palette? = null,
    // Stays black in light mode too, as on desktop: a black theme that lights the panel back up is
    // pointless.
    val alwaysDark: Boolean = false,
    // The palettes set colours only, as on desktop: the type stays the default's, so the font rows
    // decide it in every theme. Material You alone brings its own.
    val body: AppFont = AppFont.ONEST,
    val heading: AppFont = AppFont.ONEST,
    // Likewise the corner radius, desktop's --radius in dp (1rem = 16).
    val radius: Float = DEFAULT_RADIUS,
) {
    DEFAULT("Default"),
    LOFI("Lo-fi", LofiLight, LofiDark),
    NOCTURNE("Nocturne", NocturneLight, NocturneDark),
    CITY_POP("City Pop", CityPopLight, CityPopDark),
    VINYL("Vinyl", VinylLight, VinylDark),
    AMBIENT("Ambient", AmbientLight, AmbientDark),
    ACOUSTIC("Acoustic", AcousticLight, AcousticDark),
    AMOLED("AMOLED", AmoledDark, AmoledDark, alwaysDark = true),
    MATERIAL_YOU("Material You", body = AppFont.GOOGLE_SANS, heading = AppFont.GOOGLE_SANS, radius = 12f),
}

/** Desktop's default --radius, 0.45rem: the radius the app's own corners were drawn at. */
const val DEFAULT_RADIUS = 7.2f

/**
 * What the user picked on the Appearance page: a preset plus overrides on top of it. Null means
 * untouched, so the preset shows through, the way desktop's custom layer works (theme.svelte.ts).
 * Stored as one JSON string, like Edit Home's layout.
 */
@Serializable
data class Appearance(
    val theme: ThemePreset = ThemePreset.DEFAULT,
    // "RRGGBB", [WALLPAPER], or null for the theme's own accent.
    val accent: String? = null,
    // Hue (HCT, 0-360) the Default theme's greys are tinted with; null leaves them pure.
    val hue: Float? = null,
    // Corner radius in dp, desktop's Roundness; null for the theme's own.
    val radius: Float? = null,
    // An [AppFont] name or a loaded file's path; null for the theme's own.
    val fontBody: String? = null,
    val fontHeading: String? = null,
    // Font files the user loaded. A small library both font rows pick from, not an override, so
    // Reset leaves it alone.
    val fontFiles: List<String> = emptyList(),
) {
    val accentColor: Color? get() = accent?.takeIf { it != WALLPAPER }?.let(::parseThemeColorHex)

    /** Nothing overridden, so Reset has nothing to do. */
    val isPlain: Boolean get() = accent == null && hue == null && radius == null && fontBody == null && fontHeading == null

    fun reset() = Appearance(theme = theme, fontFiles = fontFiles)

    val bodyFont: String get() = fontBody ?: theme.body.name
    val headingFont: String get() = fontHeading ?: theme.heading.name

    /** How much rounder than the app's own corners this is ([Corners.scale]). */
    val cornerScale: Float get() = (radius ?: theme.radius) / DEFAULT_RADIUS

    companion object {
        const val KEY = "appearance"
        const val WALLPAPER = "wallpaper"

        private val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

        /**
         * Presets that are gone, by stored name, as on desktop (theme-migrate.ts): Catppuccin kept
         * its palette under Topify's own name, Caffeine and Neon fall back to the default.
         */
        private val MOVED_THEMES = mapOf("CATPPUCCIN" to "LOFI", "CAFFEINE" to "DEFAULT", "NEON" to "DEFAULT")

        /** Bundled fonts that were dropped for having no Cyrillic: in a Russian UI they never showed. */
        private val DROPPED_FONTS = setOf("OXANIUM", "OUTFIT", "DM_SANS")

        /**
         * What a stored pick becomes now that the presets and the bundled fonts have changed: a font
         * row on a dropped font goes back to following the theme. Anything else stays as it is.
         */
        private fun migrated(stored: JsonObject): JsonObject =
            JsonObject(
                stored.mapValues { (key, value) ->
                    val text = (value as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return@mapValues value
                    when (key) {
                        "theme" -> MOVED_THEMES[text]?.let { JsonPrimitive(it) } ?: value
                        "fontBody", "fontHeading" -> if (text in DROPPED_FONTS) JsonNull else value
                        else -> value
                    }
                },
            )

        /**
         * The stored JSON as it should be stored now, or null when it is already current (or
         * unreadable), so the caller writes the migrated pick back once.
         */
        fun migrate(raw: String?): String? =
            raw?.let {
                runCatching {
                    val stored = json.parseToJsonElement(it).jsonObject
                    migrated(stored).takeIf { now -> now != stored }?.toString()
                }.getOrNull()
            }

        /**
         * The stored JSON, or the pre-presets settings carried over: a custom colour stays the
         * accent, Wallpaper stays the wallpaper accent, on the Default theme.
         */
        fun parse(
            raw: String?,
            legacySource: String,
            legacyHex: String,
        ): Appearance =
            raw?.let { runCatching { json.decodeFromJsonElement<Appearance>(migrated(json.parseToJsonElement(it).jsonObject)) }.getOrNull() }
                ?: Appearance(
                    accent =
                        when (legacySource) {
                            DataStoreManager.THEME_COLOR_CUSTOM -> legacyHex.takeLast(6)
                            DataStoreManager.THEME_COLOR_WALLPAPER -> WALLPAPER
                            else -> null
                        },
                )

        fun encode(appearance: Appearance): String = json.encodeToString(appearance)
    }
}
