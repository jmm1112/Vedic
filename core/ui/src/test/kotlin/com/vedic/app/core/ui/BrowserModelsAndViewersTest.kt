package com.vedic.app.core.ui

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BrowserModelsAndViewersTest {

    @Test
    fun searchEnginesFormatUrlsAndValidateCustomTemplates() {
        val google = VEDIC_BUILTIN_SEARCH_ENGINES.first { it.id == "google" }
        assertThat(normalizeUserAddressOrSearch("bhagavad gita karma", google))
            .isEqualTo("https://www.google.com/search?q=bhagavad+gita+karma")
        assertThat(normalizeUserAddressOrSearch("wikipedia.org", google))
            .isEqualTo("https://wikipedia.org")
        assertThat(normalizeUserAddressOrSearch("javascript:alert(1)", google))
            .startsWith("https://www.google.com/search?q=")

        assertThat(validateCustomSearchTemplate("", "https://site.org/?q=%s")).isNotNull()
        assertThat(validateCustomSearchTemplate("Bad", "javascript:alert(%s)")).isNotNull()
        assertThat(validateCustomSearchTemplate("NoPlaceholder", "https://site.org/search")).isNotNull()
        assertThat(validateCustomSearchTemplate("WisdomLib", "https://www.wisdomlib.org/search?q=%s")).isNull()
    }

    @Test
    fun downloadViewerDetectionAndFormattingCoverMediaPdfAndOfficeDocs() {
        assertThat(detectBrowserViewerKind("temple.jpg", "image/jpeg")).isEqualTo(BrowserViewerKind.PHOTO)
        assertThat(detectBrowserViewerKind("chant.mp4", "video/mp4")).isEqualTo(BrowserViewerKind.VIDEO)
        assertThat(detectBrowserViewerKind("scripture.pdf", "application/pdf")).isEqualTo(BrowserViewerKind.PDF)
        assertThat(detectBrowserViewerKind("notes.docx", "")).isEqualTo(BrowserViewerKind.WORD_DOCX)
        assertThat(detectBrowserViewerKind("catalog.xlsx", "")).isEqualTo(BrowserViewerKind.EXCEL_XLSX)
        assertThat(detectBrowserViewerKind("verses.csv", "text/csv")).isEqualTo(BrowserViewerKind.CSV_TABLE)
        assertThat(detectBrowserViewerKind("slides.pptx", "")).isEqualTo(BrowserViewerKind.SLIDES_PPTX)
        assertThat(detectBrowserViewerKind("README.md", "text/markdown")).isEqualTo(BrowserViewerKind.TEXT_DOCUMENT)
        assertThat(detectBrowserViewerKind("archive.bin", "application/octet-stream")).isEqualTo(BrowserViewerKind.UNSUPPORTED)

        assertThat(formatTransferSpeed(1_572_864L)).isEqualTo("1.50 MB/s")
        assertThat(formatEtaDuration(75L)).isEqualTo("1m 15s left")
    }

    @Test
    fun historyCutoffComputesMonotonicRangesAndCsvParserPreservesQuotedCommas() {
        val now = 1_800_000_000_000L
        assertThat(computeHistoryCutoffMillis(BrowserHistoryRange.ALL_TIME, now)).isEqualTo(0L)
        assertThat(computeHistoryCutoffMillis(BrowserHistoryRange.THIS_MONTH, now)).isEqualTo(now - 30L * 86_400_000L)
        assertThat(computeHistoryCutoffMillis(BrowserHistoryRange.THIS_WEEK, now)).isEqualTo(now - 7L * 86_400_000L)
        assertThat(computeHistoryCutoffMillis(BrowserHistoryRange.TODAY, now)).isAtMost(now)

        val row = splitCsvRow("""1, "Krishna, Arjuna", Kurukshetra""", ',')
        assertThat(row).containsExactly("1", "Krishna, Arjuna", "Kurukshetra").inOrder()
    }

    @Test
    fun forceDarkScriptUsesMutationObserverMatchMediaAndAmoledBlack() {
        val amoledJs = buildForceDarkInjectionScript(isAmoled = true)
        assertThat(amoledJs).contains("#000000")
        assertThat(amoledJs).contains("MutationObserver")
        assertThat(amoledJs).contains("prefers-color-scheme")
        assertThat(amoledJs).contains("window.__vedicAmoled = true")
    }
}
