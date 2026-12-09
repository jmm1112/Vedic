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
        assertThat(amoledJs).contains("[role=\"searchbox\"]")
        assertThat(amoledJs).contains("requestAnimationFrame")
    }

    @Test
    fun googleAiModeSearchEngineFormatsSearchUrlAccurately() {
        val googleAi = VEDIC_BUILTIN_SEARCH_ENGINES.firstOrNull { it.id == "google_ai" }
        assertThat(googleAi).isNotNull()
        assertThat(googleAi?.name).isEqualTo("Google AI Mode")
        assertThat(googleAi?.searchUrlTemplate).isEqualTo("https://www.google.com/search?udm=50&aep=11&q=%s")
        assertThat(normalizeUserAddressOrSearch("karma yoga", googleAi!!))
            .isEqualTo("https://www.google.com/search?udm=50&aep=11&q=karma+yoga")
    }

    @Test
    fun vedicShieldBlocksAdsTrackersMalwareAndUpgradesHttpsPreservingEssentials() {
        val cfg = VedicShieldConfig()

        // Tracking query stripping + HTTPS upgrade on public URLs
        val (cleaned, kind) = VedicShieldEngine.cleanNavigationUrl(
            url = "http://example.com/article?utm_source=x&fbclid=abc&page=2",
            config = cfg,
            nowMs = 1_000_000L,
        )
        assertThat(cleaned).isEqualTo("https://example.com/article?page=2")
        assertThat(kind).isEqualTo(VedicShieldBlockKind.HTTPS)

        // LAN URLs remain HTTP cleanly
        val (lanUrl, lanKind) = VedicShieldEngine.cleanNavigationUrl(
            url = "http://192.168.1.10:8080/status",
            config = cfg,
            nowMs = 1_000_000L,
        )
        assertThat(lanUrl).isEqualTo("http://192.168.1.10:8080/status")
        assertThat(lanKind).isNull()

        // Blocks ad networks & analytics trackers while preserving essential OAuth / CAPTCHA / YouTube streams
        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://googleads.g.doubleclick.net/pagead/id",
                docUrl = "https://en.wikipedia.org/wiki/Vedas",
                resourceType = "script",
                isMainFrame = false,
                config = cfg,
            ),
        ).isEqualTo(VedicShieldBlockKind.AD)

        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://www.google-analytics.com/analytics.js",
                docUrl = "https://en.wikipedia.org/wiki/Vedas",
                resourceType = "script",
                isMainFrame = false,
                config = cfg,
            ),
        ).isEqualTo(VedicShieldBlockKind.TRACKER)

        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://accounts.google.com/gsi/client",
                docUrl = "https://example.com/login",
                resourceType = "script",
                isMainFrame = false,
                config = cfg,
            ),
        ).isNull()

        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://rr3---sn-test.googlevideo.com/videoplayback?id=1",
                docUrl = "https://m.youtube.com/watch?v=123",
                resourceType = "media",
                isMainFrame = false,
                config = cfg,
            ),
        ).isNull()

        // Malware main frame protection honors site allowlists
        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://coinhive.com/lib/coinhive.min.js",
                docUrl = "https://coinhive.com/",
                resourceType = "document",
                isMainFrame = true,
                config = cfg,
            ),
        ).isEqualTo(VedicShieldBlockKind.MALWARE)

        val allowlistedCfg = cfg.copy(allowedHosts = setOf("example.com"))
        assertThat(
            VedicShieldEngine.evaluateSubresource(
                url = "https://googleads.g.doubleclick.net/pagead/id",
                docUrl = "https://www.example.com/news",
                resourceType = "script",
                isMainFrame = false,
                config = allowlistedCfg,
            ),
        ).isNull()

        // Per-site override & temporary pause semantics
        val richCfg = VedicShieldConfig(
            globalMode = VedicShieldMode.AGGRESSIVE,
            cookiePolicy = VedicCookiePolicy.BLOCK_ALL,
            httpsMode = VedicHttpsMode.STRICT,
            allowedHosts = setOf("vedic.app"),
            siteOverrides = mapOf(
                "sa.wikisource.org" to VedicSiteShieldOverride(
                    modeOverride = VedicShieldMode.STANDARD,
                    forceDarkOverride = true,
                ),
                "paused.example.org" to VedicSiteShieldOverride(
                    pausedUntilEpochMs = 2_000_000L,
                ),
            ),
        )
        assertThat(richCfg.effectiveModeForSite("https://sa.wikisource.org/wiki/Main")).isEqualTo(VedicShieldMode.STANDARD)
        assertThat(richCfg.isForceDarkForSite("https://sa.wikisource.org", globalForceDark = false)).isTrue()
        assertThat(richCfg.effectiveModeForSite("https://paused.example.org", nowMs = 1_500_000L))
            .isEqualTo(VedicShieldMode.DISABLED)
        assertThat(richCfg.effectiveModeForSite("https://paused.example.org", nowMs = 2_500_000L))
            .isEqualTo(VedicShieldMode.AGGRESSIVE)

        val stats = VedicShieldStats()
            .increment(VedicShieldBlockKind.AD)
            .increment(VedicShieldBlockKind.TRACKER)
            .increment(VedicShieldBlockKind.HTTPS)
        assertThat(stats.totalAllBlocked).isEqualTo(3L)
    }
}
