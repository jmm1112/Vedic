package com.vedic.app.feature.reader

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ReaderSectionType
import org.junit.Test

class ReaderPreferencesTest {

    @Test
    fun allSixteenReaderSectionsAndThirteenModesAreRegistered() {
        assertThat(ReaderSectionType.entries).hasSize(16)
        assertThat(ReaderMode.entries).hasSize(13)
    }

    @Test
    fun originalOnlyAndTranslationOnlyModesFilterSectionsPredictably() {
        val originalOnly = ReaderViewModel.visibleSectionsForMode(
            ReaderPreferences(readerMode = ReaderMode.ORIGINAL_ONLY),
        )
        assertThat(originalOnly).containsExactly(
            ReaderSectionType.VERSE_HEADER,
            ReaderSectionType.ORIGINAL_TEXT,
            ReaderSectionType.TRANSLITERATION,
        ).inOrder()

        val translationOnly = ReaderViewModel.visibleSectionsForMode(
            ReaderPreferences(readerMode = ReaderMode.TRANSLATION_ONLY),
        )
        assertThat(translationOnly).containsExactly(
            ReaderSectionType.VERSE_HEADER,
            ReaderSectionType.SECONDARY_TRANSLATIONS,
            ReaderSectionType.PRIMARY_TRANSLATION,
            ReaderSectionType.SIMPLE_MEANING,
        ).inOrder()
    }

    @Test
    fun defaultReaderOrderPlacesLanguageAndScriptSupportDirectlyAfterTransliteration() {
        val defaultOrder = ReaderPreferences().sectionOrder
        assertThat(defaultOrder.take(7)).containsExactly(
            ReaderSectionType.VERSE_HEADER,
            ReaderSectionType.CONTEXTUAL_ARTWORK,
            ReaderSectionType.ORIGINAL_TEXT,
            ReaderSectionType.TRANSLITERATION,
            ReaderSectionType.SECONDARY_TRANSLATIONS,
            ReaderSectionType.WORD_BY_WORD,
            ReaderSectionType.PRIMARY_TRANSLATION,
        ).inOrder()
    }

    @Test
    fun normalizeVerseLinesForDisplayRemovesExcessiveBlankLines() {
        val raw = "धर्मक्षेत्रे कुरुक्षेत्रे\n\n\nसमवेता युयुत्सवः ।\r\n  \r\nमामकाः पाण्डवाश्चैव"
        val normalized = normalizeVerseLinesForDisplay(raw)
        assertThat(normalized).isEqualTo(
            "धर्मक्षेत्रे कुरुक्षेत्रे\nसमवेता युयुत्सवः ।\nमामकाः पाण्डवाश्चैव",
        )
    }
}
