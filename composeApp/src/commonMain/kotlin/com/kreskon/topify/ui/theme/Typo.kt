package com.kreskon.topify.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.unit.sp
import com.kreskon.topify.expect.ui.fileFontFamily
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.exo_2
import topify.composeapp.generated.resources.google_sans
import topify.composeapp.generated.resources.ibm_plex_sans
import topify.composeapp.generated.resources.inter
import topify.composeapp.generated.resources.jetbrains_mono
import topify.composeapp.generated.resources.montserrat
import topify.composeapp.generated.resources.nunito
import topify.composeapp.generated.resources.onest
import topify.composeapp.generated.resources.open_sans
import topify.composeapp.generated.resources.roboto_condensed
import topify.composeapp.generated.resources.syne

/**
 * The bundled faces (all OFL, licences in files/fonts), desktop's font list: every one has
 * Cyrillic, and no two share a style. All are variable in weight; a script a face lacks falls back
 * to the system font. A dropped one is mapped over in [Appearance.migrate].
 */
enum class AppFont(
    val label: String,
    internal val res: FontResource?,
    // Whether the font rows list it.
    val offered: Boolean = true,
) {
    ONEST("Onest", Res.font.onest),
    INTER("Inter", Res.font.inter),
    OPEN_SANS("Open Sans", Res.font.open_sans),
    MONTSERRAT("Montserrat", Res.font.montserrat),
    NUNITO("Nunito", Res.font.nunito),
    IBM_PLEX_SANS("IBM Plex Sans", Res.font.ibm_plex_sans),
    ROBOTO_CONDENSED("Roboto Condensed", Res.font.roboto_condensed),
    EXO_2("Exo 2", Res.font.exo_2),
    JETBRAINS_MONO("JetBrains Mono", Res.font.jetbrains_mono),

    // Material You's own face, not offered on its own, as on desktop.
    GOOGLE_SANS("Google Sans", Res.font.google_sans, offered = false),
    SYSTEM("System", null),
}

private val FontWeights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

/**
 * A font as the Appearance settings store it: an [AppFont] name, or the path of a file the user
 * loaded. Each weight is an instance of the file's `wght` axis; a static file just ignores it. A file
 * that has gone missing gives the system font.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun rememberFontFamily(id: String): FontFamily {
    val bundled = AppFont.entries.firstOrNull { it.name == id } ?: return remember(id) { fileFontFamily(id) ?: FontFamily.Default }
    val res = bundled.res ?: return FontFamily.Default
    return FontFamily(
        FontWeights.map { weight ->
            Font(res, weight, FontStyle.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
        },
    )
}

/**
 * The wordmark's face, desktop's `font-brand`: Syne ExtraBold, for the name "Topify" only. It has no
 * Cyrillic and is not offered as a UI font. Pass [FontWeight.ExtraBold] along with it.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun brandFontFamily(): FontFamily =
    FontFamily(
        Font(
            Res.font.syne,
            FontWeight.ExtraBold,
            FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight)),
        ),
    )

/** The name a loaded font file goes by: its file name without the extension, as on desktop. */
fun fontFileLabel(path: String): String = path.substringAfterLast('/').substringBeforeLast('.')

/** Both faces, built once by [AppTheme] so [typo] doesn't rebuild seven Font entries per call. */
@Immutable
data class AppFonts(
    val body: FontFamily,
    val heading: FontFamily,
)

val LocalAppFonts = staticCompositionLocalOf<AppFonts?> { null }

/**
 * When true, [typo] keeps the original always-light text colors (pure white titles, #A8A8A8 body)
 * regardless of theme. Immersive screens drawn over dark artwork provide `true` so their text stays
 * readable at light theme. Everything else leaves it false and gets theme-aware colors.
 */
val LocalForceDarkText = staticCompositionLocalOf { false }

@Composable
fun typo(
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    forceDark: Boolean = LocalForceDarkText.current,
    // Outside AppTheme (previews) nothing provides the pair, so build one here.
    fonts: AppFonts = LocalAppFonts.current ?: AppFonts(rememberFontFamily(AppFont.ONEST.name), rememberFontFamily(AppFont.ONEST.name)),
): Typography {
    // Titles were pure white, everything else muted gray (#A8A8A8) in the old dark-only palette.
    // forceDark keeps that; otherwise both come from the scheme (theme-aware light/dark).
    val titleColor = if (forceDark) Color.White else colorScheme.onBackground
    val bodyColor = if (forceDark) Color(0xFFA8A8A8) else colorScheme.onSurfaceVariant

    return remember(fonts, titleColor, bodyColor) { buildTypography(fonts, titleColor, bodyColor) }
}

private fun buildTypography(
    fonts: AppFonts,
    titleColor: Color,
    bodyColor: Color,
): Typography {
    val fontFamily = fonts.body
    val headingFamily = fonts.heading
    val typo =
        Typography(
            /***
             * This typo().is use for the title of the Playlist, Artist, Song, Album, etc. in Home, Mood, Genre, Playlist, etc.
             */
            titleSmall =
                TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = titleColor,
                ),
            titleMedium =
                TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = titleColor,
                ),
            titleLarge =
                TextStyle(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = headingFamily,
                    color = titleColor,
                ),
            bodySmall =
                TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            bodyMedium =
                TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            bodyLarge =
                TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            displayLarge =
                TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            headlineMedium =
                TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = headingFamily,
                    color = bodyColor,
                ),
            headlineLarge =
                TextStyle(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = headingFamily,
                    color = bodyColor,
                ),
            labelMedium =
                TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            labelSmall =
                TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                ),
            // ...
        )
    return typo
}
