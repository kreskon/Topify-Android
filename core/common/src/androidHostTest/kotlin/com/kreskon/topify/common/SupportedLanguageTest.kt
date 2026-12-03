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

    @Test
    fun italianAndPortugueseCanBePicked() {
        assertEquals("Italiano", SUPPORTED_LANGUAGE.getLanguageFromCode("it-IT"))
        assertEquals("Português", SUPPORTED_LANGUAGE.getLanguageFromCode("pt-PT"))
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
        val filters = Regex(""""([a-z]{2,3})"""").findAll(line).map { it.groupValues[1] }.toList()
        assertEquals(SUPPORTED_LANGUAGE.codes.map { it.substringBefore('-') }, filters)
    }

    @Test
    fun everyPickerLanguageHasACatalog() {
        val resources = File(root, "composeApp/src/commonMain/composeResources")
        for (code in SUPPORTED_LANGUAGE.codes.drop(1)) {
            val catalog = File(resources, "values-${code.substringBefore('-')}/strings.xml")
            assertTrue(catalog.isFile, "$code has ${catalog.path}")
        }
    }
}
