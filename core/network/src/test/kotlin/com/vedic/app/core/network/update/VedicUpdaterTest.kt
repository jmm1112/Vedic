package com.vedic.app.core.network.update

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.datastore.VedicSettingsStore
import io.mockk.mockk
import okhttp3.OkHttpClient
import org.junit.Test

class VedicUpdaterTest {

    @Test
    fun semanticVersionComparisonHandlesAlphaBetaStableAndDebugSuffix() {
        assertThat(VedicSemanticVersion.normalizeDisplayVersion("v0.0.1-debug")).isEqualTo("0.0.1")
        assertThat(VedicSemanticVersion.isNewer("v0.0.1", "0.0.1-debug")).isFalse()
        assertThat(VedicSemanticVersion.isNewer("v0.0.2", "0.0.1")).isTrue()
        assertThat(VedicSemanticVersion.isNewer("v0.2.0", "0.2.0-alpha")).isTrue()
        assertThat(VedicSemanticVersion.isNewer("v0.2.0-beta.1", "0.2.0-alpha")).isTrue()
        assertThat(VedicSemanticVersion.isNewer("v0.2.0-alpha.2", "0.2.0-alpha.1")).isTrue()
        assertThat(VedicSemanticVersion.isNewer("v0.3.0-alpha", "0.2.0")).isTrue()
        assertThat(VedicSemanticVersion.isNewer("v0.0.1", "0.0.2")).isFalse()
    }

    @Test
    fun urlPolicyEnforcesHttpsAndTrustedGitHubHostsOnly() {
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "https://github.com/jmm1112/Vedic/releases/download/v0.3.0/vedic-universal-release.apk",
            ),
        ).isTrue()
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "https://api.github.com/repos/jmm1112/Vedic/releases?per_page=10",
            ),
        ).isTrue()
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset-123/vedic.apk",
            ),
        ).isTrue()

        // Blocked cases
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "http://github.com/jmm1112/Vedic/releases",
            ),
        ).isFalse()
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "https://github.com/otheruser/Vedic/releases",
            ),
        ).isFalse()
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(
                "https://untrusted.example.com/vedic.apk",
            ),
        ).isFalse()
        assertThat(
            VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl("javascript:alert(1)"),
        ).isFalse()

        // Inline release note link guard
        assertThat(VedicUpdateUrlPolicy.isSafeReleaseNoteLink("https://vedicc.netlify.app/")).isTrue()
        assertThat(VedicUpdateUrlPolicy.isSafeReleaseNoteLink("http://vedicc.netlify.app/")).isFalse()
        assertThat(VedicUpdateUrlPolicy.isSafeReleaseNoteLink("https://user:secret@github.com/jmm1112")).isFalse()
    }

    @Test
    fun releaseNotesParserCategorizesSectionsAndSanitizesLinks() {
        val markdown = """
            # Vedic v0.3.0
            ## Added
            - **In-app updater** with GitHub Releases support by @jmm1112
            - View docs at [Vedic Site](https://vedicc.netlify.app/)
            ## Improved
            - Faster scripture search indexing (#12)
            ## Fixed
            - Fixed scroll flicker on reader toolbar
        """.trimIndent()

        val parsed = parseReleaseNotes(markdown)
        assertThat(parsed.sections.map { it.title }).containsExactly("New", "Improved", "Fixed").inOrder()
        assertThat(parsed.sections[0].items).hasSize(2)
        val firstSpans = parsed.sections[0].items[0].spans
        assertThat(firstSpans).contains(NoteSpan.Strong("In-app updater"))
        assertThat(firstSpans).contains(NoteSpan.Link("@jmm1112", "https://github.com/jmm1112"))

        val secondSpans = parsed.sections[0].items[1].spans
        assertThat(secondSpans).contains(NoteSpan.Link("Vedic Site", "https://vedicc.netlify.app/"))

        val improvedSpans = parsed.sections[1].items[0].spans
        assertThat(improvedSpans).contains(NoteSpan.Link("#12", "https://github.com/jmm1112/Vedic/issues/12"))
    }

    @Test
    fun repositoryEvaluatesReleasesRespectingPreReleaseToggleAndSanitizingAssets() {
        val repo = VedicUpdateRepository(
            client = OkHttpClient(),
            settingsStore = mockk<VedicSettingsStore>(relaxed = true),
        )

        // Empty list gracefully returns UpToDate
        val emptyResult = repo.evaluateGitHubReleasesPayload(
            payload = "[]",
            currentVersionName = "0.0.1-debug",
            includePreReleases = true,
            checkedAtEpochMs = 1_000L,
        )
        assertThat(emptyResult).isInstanceOf(VedicUpdateCheckResult.UpToDate::class.java)

        val payload = """
            [
              {
                "tag_name": "v0.3.0-beta.1",
                "name": "Vedic v0.3.0 Beta 1",
                "draft": false,
                "prerelease": true,
                "published_at": "2026-12-10T10:00:00Z",
                "html_url": "https://github.com/jmm1112/Vedic/releases/tag/v0.3.0-beta.1",
                "body": "## Added\n- New updater screen",
                "assets": [
                  {
                    "name": "vedic-universal-release.apk",
                    "size": 45123456,
                    "browser_download_url": "https://github.com/jmm1112/Vedic/releases/download/v0.3.0-beta.1/vedic-universal-release.apk"
                  }
                ]
              },
              {
                "tag_name": "v0.2.0",
                "name": "Vedic v0.2.0",
                "draft": false,
                "prerelease": false,
                "published_at": "2026-12-09T10:00:00Z",
                "html_url": "https://github.com/jmm1112/Vedic/releases/tag/v0.2.0",
                "body": "## Added\n- Stable release",
                "assets": [
                  {
                    "name": "vedic.apk",
                    "size": 41000000,
                    "browser_download_url": "http://untrusted.example.com/malware.apk"
                  }
                ]
              }
            ]
        """.trimIndent()

        // With pre-releases enabled -> picks v0.3.0-beta.1
        val betaResult = repo.evaluateGitHubReleasesPayload(
            payload = payload,
            currentVersionName = "0.0.1-debug",
            includePreReleases = true,
            checkedAtEpochMs = 2_000L,
        )
        assertThat(betaResult).isInstanceOf(VedicUpdateCheckResult.UpdateAvailable::class.java)
        val betaRelease = (betaResult as VedicUpdateCheckResult.UpdateAvailable).release
        assertThat(betaRelease.versionName).isEqualTo("0.3.0-beta.1")
        assertThat(betaRelease.apkSizeBytes).isEqualTo(45_123_456L)
        assertThat(betaRelease.downloadUrl)
            .isEqualTo("https://github.com/jmm1112/Vedic/releases/download/v0.3.0-beta.1/vedic-universal-release.apk")

        // With pre-releases disabled -> picks stable v0.2.0 and sanitizes untrusted APK URL back to GitHub release page
        val stableResult = repo.evaluateGitHubReleasesPayload(
            payload = payload,
            currentVersionName = "0.0.1-debug",
            includePreReleases = false,
            checkedAtEpochMs = 3_000L,
        )
        assertThat(stableResult).isInstanceOf(VedicUpdateCheckResult.UpdateAvailable::class.java)
        val stableRelease = (stableResult as VedicUpdateCheckResult.UpdateAvailable).release
        assertThat(stableRelease.versionName).isEqualTo("0.2.0")
        assertThat(stableRelease.downloadUrl)
            .isEqualTo("https://github.com/jmm1112/Vedic/releases/tag/v0.2.0")
        assertThat(stableRelease.fdroidApk).isNull()
    }

    @Test
    fun usesOnlyTheFdroidReleaseAssetForInAppUpdates() {
        val repo = VedicUpdateRepository(OkHttpClient(), mockk<VedicSettingsStore>(relaxed = true))
        val digest = "a".repeat(64)
        val result = repo.evaluateGitHubReleasesPayload(
            payload = """[{"tag_name":"v0.0.4","assets":[
                {"name":"vedic-playstore-release.apk","size":100,"browser_download_url":"https://github.com/jmm1112/Vedic/releases/download/v0.0.4/vedic-playstore-release.apk"},
                {"name":"vedic-fdroid-release.apk","size":200,"digest":"sha256:$digest","browser_download_url":"https://github.com/jmm1112/Vedic/releases/download/v0.0.4/vedic-fdroid-release.apk"}
            ]}]""".trimIndent(),
            currentVersionName = "0.0.3",
            includePreReleases = false,
            checkedAtEpochMs = 1_000,
        ) as VedicUpdateCheckResult.UpdateAvailable

        assertThat(result.release.fdroidApk).isEqualTo(
            VedicUpdateApk("v0.0.4", "https://github.com/jmm1112/Vedic/releases/download/v0.0.4/vedic-fdroid-release.apk", 200, digest),
        )
        assertThat(result.release.apkFileName).isEqualTo(VedicUpdateApk.FILE_NAME)
    }
}
