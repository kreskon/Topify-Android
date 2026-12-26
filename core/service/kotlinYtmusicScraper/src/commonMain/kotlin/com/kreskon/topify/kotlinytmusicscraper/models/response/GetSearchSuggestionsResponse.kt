package com.kreskon.topify.kotlinytmusicscraper.models.response

import com.kreskon.topify.kotlinytmusicscraper.models.SearchSuggestions
import com.kreskon.topify.kotlinytmusicscraper.models.SearchSuggestionsSectionRenderer
import com.kreskon.topify.kotlinytmusicscraper.pages.SearchSuggestionPage
import kotlinx.serialization.Serializable

/**
 * Signed out, the completions and the rows come in searchSuggestionsSectionRenderer. Signed in,
 * YouTube sends the same ones as music shelves inside a section list (seen 2026-12).
 */
@Serializable
data class GetSearchSuggestionsResponse(
    val contents: List<Content>?,
) {
    @Serializable
    data class Content(
        val searchSuggestionsSectionRenderer: SearchSuggestionsSectionRenderer?,
        val sectionListRenderer: SectionList?,
    )

    @Serializable
    data class SectionList(
        val contents: List<Shelf>?,
    )

    @Serializable
    data class Shelf(
        val musicShelfRenderer: SearchSuggestionsSectionRenderer?,
    )

    fun toSearchSuggestions(): SearchSuggestions {
        val rows =
            contents
                .orEmpty()
                .flatMap { content ->
                    listOfNotNull(content.searchSuggestionsSectionRenderer) +
                        content.sectionListRenderer?.contents.orEmpty().mapNotNull { it.musicShelfRenderer }
                }.flatMap { it.contents.orEmpty() }
        return SearchSuggestions(
            queries =
                rows.mapNotNull { row ->
                    (row.searchSuggestionRenderer ?: row.historySuggestionRenderer)
                        ?.suggestion
                        ?.runs
                        ?.joinToString(separator = "") { it.text }
                },
            recommendedItems =
                rows.mapNotNull { row ->
                    row.musicResponsiveListItemRenderer?.let { SearchSuggestionPage.fromMusicResponsiveListItemRenderer(it) }
                },
        )
    }
}
