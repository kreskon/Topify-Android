package com.kreskon.topify.kotlinytmusicscraper.pages

import com.kreskon.topify.kotlinytmusicscraper.models.response.GetSearchSuggestionsResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchSuggestionsTest {
    // The client's own settings (Ytmusic.kt).
    private val json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

    private val completions =
        """
        {"searchSuggestionRenderer":{
          "suggestion":{"runs":[{"text":"massive","bold":true},{"text":" attack"}]},
          "navigationEndpoint":{"searchEndpoint":{"query":"massive attack"}}}},
        {"historySuggestionRenderer":{
          "suggestion":{"runs":[{"text":"massive"}]},
          "navigationEndpoint":{"searchEndpoint":{"query":"massive"}}}}
        """

    private val artistRow =
        """
        {"musicResponsiveListItemRenderer":{
          "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[
            {"url":"https://example.com/a=w120-h120","width":120,"height":120}]}}},
          "flexColumns":[{"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Massive Attack"}]}}}],
          "navigationEndpoint":{"browseEndpoint":{"browseId":"UCma","browseEndpointContextSupportedConfigs":{
            "browseEndpointContextMusicConfig":{"pageType":"MUSIC_PAGE_TYPE_ARTIST"}}}}}}
        """

    private fun parse(contents: String) =
        json.decodeFromString<GetSearchSuggestionsResponse>("""{"contents":[$contents]}""").toSearchSuggestions()

    @Test
    fun signedOutSectionsGiveCompletionsAndRows() {
        val parsed =
            parse(
                """
                {"searchSuggestionsSectionRenderer":{"contents":[$completions]}},
                {"searchSuggestionsSectionRenderer":{"contents":[$artistRow]}}
                """,
            )

        assertEquals(listOf("massive attack", "massive"), parsed.queries)
        assertEquals(listOf("UCma"), parsed.recommendedItems.map { it.id })
    }

    @Test
    fun signedInShelvesGiveTheSameCompletionsAndRows() {
        val parsed =
            parse(
                """
                {"sectionListRenderer":{"contents":[
                  {"musicShelfRenderer":{"contents":[$completions]}},
                  {"musicShelfRenderer":{"contents":[$artistRow]}}]}}
                """,
            )

        assertEquals(listOf("massive attack", "massive"), parsed.queries)
        assertEquals(listOf("UCma"), parsed.recommendedItems.map { it.id })
    }

    @Test
    fun anAnswerWithNoSectionsGivesNothing() {
        val parsed = parse("")

        assertEquals(emptyList(), parsed.queries)
        assertEquals(emptyList(), parsed.recommendedItems)
    }
}
