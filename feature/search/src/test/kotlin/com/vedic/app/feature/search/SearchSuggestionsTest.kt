package com.vedic.app.feature.search

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SearchSuggestionsTest {

    @Test
    fun suggestedQueriesCoverReferenceSanskritIastAndUniversalScriptureTerms() {
        assertThat(SearchViewModel.suggestedQueries).containsAtLeast("2.47", "dharma", "धर्म", "yoga", "shanti")
    }
}
