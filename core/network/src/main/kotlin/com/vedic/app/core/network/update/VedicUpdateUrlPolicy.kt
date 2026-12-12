package com.vedic.app.core.network.update

import java.util.Locale
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Strict URL allowlist policy for in-app update metadata fetches and release download handoffs.
 *
 * Ensures only HTTPS URLs hosted on trusted GitHub release origins are ever queried or launched.
 */
object VedicUpdateUrlPolicy {

    const val REPO_OWNER = "jmm1112"
    const val REPO_NAME = "Vedic"
    const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    const val RELEASES_PAGE_URL = "$REPO_URL/releases"
    const val GITHUB_RELEASES_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=10"

    private val TRUSTED_GITHUB_RELEASE_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com",
    )

    /**
     * Validates that [rawUrl] is an HTTPS URL on a trusted GitHub release/download host.
     * For `github.com`, also ensures the path stays inside `/jmm1112/Vedic`.
     */
    fun isTrustedReleaseOrDownloadUrl(rawUrl: String?): Boolean {
        val candidate = rawUrl?.trim().orEmpty()
        if (candidate.isEmpty()) return false
        val parsed = candidate.toHttpUrlOrNull() ?: return false
        if (!parsed.isHttps || parsed.port != 443 || parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) return false

        val host = parsed.host.lowercase(Locale.ROOT)
        if (host !in TRUSTED_GITHUB_RELEASE_HOSTS) return false

        if (host == "github.com") {
            val path = parsed.encodedPath.lowercase(Locale.ROOT)
            val expectedPrefix = "/${REPO_OWNER.lowercase(Locale.ROOT)}/${REPO_NAME.lowercase(Locale.ROOT)}"
            if (path != expectedPrefix && !path.startsWith("$expectedPrefix/")) {
                return false
            }
        }
        return true
    }

    fun isVedicApkAssetUrl(rawUrl: String?, tag: String, fileName: String): Boolean {
        val url = rawUrl?.toHttpUrlOrNull() ?: return false
        return isTrustedReleaseOrDownloadUrl(rawUrl) && url.host == "github.com" &&
            url.pathSegments == listOf(REPO_OWNER, REPO_NAME, "releases", "download", tag, fileName) &&
            url.query == null && url.fragment == null
    }

    internal fun isReleaseAssetRedirectUrl(rawUrl: String): Boolean {
        val url = rawUrl.toHttpUrlOrNull() ?: return false
        return isTrustedReleaseOrDownloadUrl(rawUrl) && url.host in TRUSTED_GITHUB_RELEASE_HOSTS &&
            url.host != "github.com" && url.host != "api.github.com"
    }

    /**
     * Returns [rawUrl] if it satisfies [isTrustedReleaseOrDownloadUrl], otherwise [fallback].
     */
    fun sanitizeReleaseOrDownloadUrl(
        rawUrl: String?,
        fallback: String = RELEASES_PAGE_URL,
    ): String = if (isTrustedReleaseOrDownloadUrl(rawUrl)) rawUrl!!.trim() else fallback

    /**
     * Validates inline hyperlinks parsed from GitHub release notes Markdown.
     * Only HTTPS web links without embedded credentials are permitted.
     */
    fun isSafeReleaseNoteLink(rawUrl: String?): Boolean {
        val candidate = rawUrl?.trim().orEmpty()
        if (candidate.isEmpty()) return false
        val parsed = candidate.toHttpUrlOrNull() ?: return false
        if (!parsed.isHttps) return false
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) return false
        return parsed.host.isNotBlank()
    }
}
