package com.kreskon.topify.common

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// The language picker (SUPPORTED_LANGUAGE) is declared to Android in two more places, and each
// language needs its strings: a code missing from locale_config.xml is not offered in the system's
// per-app language settings, one missing from localeFilters loses the media3 notification strings
// from the APK, and one without a catalog shows English.
class SupportedLanguageTest {
    // Host tests run from the module's directory, core/common.
    private val root = File("../..")

    // Brazilian Portuguese is the one language with strings for its region.
    private fun qualifier(code: String) = if (code == "pt-BR") "pt-rBR" else code.substringBefore('-')

    @Test
    fun everyOfferedLanguageCanBePicked() {
        assertEquals("Español", SUPPORTED_LANGUAGE.getLanguageFromCode("es-ES"))
        assertEquals("Français", SUPPORTED_LANGUAGE.getLanguageFromCode("fr-FR"))
        assertEquals("Italiano", SUPPORTED_LANGUAGE.getLanguageFromCode("it-IT"))
        assertEquals("Português (Portugal)", SUPPORTED_LANGUAGE.getLanguageFromCode("pt-PT"))
        assertEquals("Português (Brasil)", SUPPORTED_LANGUAGE.getLanguageFromCode("pt-BR"))
        assertEquals("Tiếng Việt", SUPPORTED_LANGUAGE.getLanguageFromCode("vi-VN"))
        assertEquals("한국어", SUPPORTED_LANGUAGE.getLanguageFromCode("ko-KR"))
        assertEquals("it-IT", SUPPORTED_LANGUAGE.getCodeFromLanguage("Italiano"))
        assertEquals("en-US", SUPPORTED_LANGUAGE.codes.first())
    }

    @Test
    fun localeConfigListsEveryPickerLanguage() {
        val config = File(root, "androidApp/src/main/res/xml/locale_config.xml").readText()
        val declared = Regex("""android:name="([^"]+)"""").findAll(config).map { it.groupValues[1] }.toList()
        assertEquals(SUPPORTED_LANGUAGE.codes.toList(), declared)
    }

    @Test
    fun localeFiltersKeepEveryPickerLanguage() {
        val gradle = File(root, "androidApp/build.gradle.kts").readText()
        val line = gradle.lines().single { "localeFilters" in it }
        val filters = Regex(""""([a-z]{2,3}(?:-r[A-Z]{2})?)"""").findAll(line).map { it.groupValues[1] }.toList()
        assertEquals(SUPPORTED_LANGUAGE.codes.map(::qualifier), filters)
    }

    // Home parses YouTube's "Song • Artist" subtitles by dropping the word YouTube uses for a song in
    // the picked language. The app reads that word from composeResources, Android Auto's browse tree
    // from media3's resources: if they differ, Android Auto shows the word as the artist.
    @Test
    fun androidAutoReadsHomeWithTheAppsWords() {
        val compose = File(root, "composeApp/src/commonMain/composeResources")
        val media3 = File(root, "core/media/media3/src/main/res")
        for (code in SUPPORTED_LANGUAGE.codes.drop(1)) {
            val dir = "values-${qualifier(code)}"
            for (name in listOf("song", "view_count")) {
                assertEquals(
                    string(File(compose, "$dir/strings.xml"), name),
                    string(File(media3, "$dir/strings.xml"), name),
                    "$code $name",
                )
            }
        }
    }

    private fun string(
        catalog: File,
        name: String,
    ): String? =
        catalog.takeIf { it.isFile }?.readText()?.let {
            Regex("""<string name="$name">([^<]*)</string>""").find(it)?.groupValues?.get(1)
        }

    @Test
    fun everyPickerLanguageHasACatalog() {
        val resources = File(root, "composeApp/src/commonMain/composeResources")
        for (code in SUPPORTED_LANGUAGE.codes.drop(1)) {
            val catalog = File(resources, "values-${qualifier(code)}/strings.xml")
            assertTrue(catalog.isFile, "$code has ${catalog.path}")
        }
    }
}
