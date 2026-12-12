package com.vedic.app.core.network.update

import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.UpdaterOkHttpClient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Checks GitHub Releases (`jmm1112/Vedic`) for newer versions of Vedic.
 *
 * - Strictly enforces HTTPS + trusted GitHub hosts via [VedicUpdateUrlPolicy].
 * - Gracefully treats HTTP 404 or an empty releases list as UpToDate rather than an error.
 * - Supports both stable and pre-release (alpha/beta) channels via [VedicSettingsStore].
 * - Shares live [latestResult] and [isChecking] state across Settings, About, and App Update screens.
 */
@Singleton
class VedicUpdateRepository @Inject constructor(
    @param:UpdaterOkHttpClient private val client: OkHttpClient,
    private val settingsStore: VedicSettingsStore,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val _latestResult = MutableStateFlow<VedicUpdateCheckResult?>(null)
    val latestResult: StateFlow<VedicUpdateCheckResult?> = _latestResult.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    suspend fun checkForUpdates(
        currentVersionName: String,
        includePreReleasesOverride: Boolean? = null,
        apiUrl: String = VedicUpdateUrlPolicy.GITHUB_RELEASES_API_URL,
    ): VedicUpdateCheckResult = withContext(Dispatchers.IO) {
        _isChecking.value = true
        val now = System.currentTimeMillis()
        try {
            if (!VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(apiUrl)) {
                val err = VedicUpdateCheckResult.Error(
                    message = "Blocked untrusted update endpoint.",
                    checkedAtEpochMs = now,
                )
                _latestResult.value = err
                return@withContext err
            }

            val prefs = settingsStore.appUpdatePreferences.first()
            val includePreReleases = includePreReleasesOverride ?: prefs.includePreReleases
            val normalizedCurrent = VedicSemanticVersion.normalizeDisplayVersion(currentVersionName)

            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "Vedic-Android/$normalizedCurrent")
                .build()

            val result = client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val rawBody = response.body.string()
                        evaluateGitHubReleasesPayload(
                            payload = rawBody,
                            currentVersionName = normalizedCurrent,
                            includePreReleases = includePreReleases,
                            checkedAtEpochMs = now,
                        )
                    }
                    404 -> {
                        // Repository has no published GitHub releases yet.
                        VedicUpdateCheckResult.UpToDate(
                            currentVersion = normalizedCurrent,
                            latestKnownVersion = null,
                            checkedAtEpochMs = now,
                        )
                    }
                    403, 429 -> {
                        VedicUpdateCheckResult.Error(
                            message = "GitHub rate limit reached. Try again later or open Releases on GitHub.",
                            checkedAtEpochMs = now,
                        )
                    }
                    else -> {
                        VedicUpdateCheckResult.Error(
                            message = "Could not reach GitHub Releases (HTTP ${response.code}).",
                            checkedAtEpochMs = now,
                        )
                    }
                }
            }

            if (result !is VedicUpdateCheckResult.Error) {
                settingsStore.updateAppUpdatePreferences { it.copy(lastCheckedEpochMs = now) }
            }
            _latestResult.value = result
            result
        } catch (e: Exception) {
            val err = VedicUpdateCheckResult.Error(
                message = "Unable to check for updates. Verify your internet connection and try again.",
                checkedAtEpochMs = now,
            )
            _latestResult.value = err
            err
        } finally {
            _isChecking.value = false
        }
    }

    suspend fun skipVersion(tagName: String) {
        val cleaned = tagName.trim()
        if (cleaned.isEmpty()) return
        settingsStore.updateAppUpdatePreferences { it.copy(skippedVersionTag = cleaned) }
    }

    suspend fun clearSkippedVersion() {
        settingsStore.updateAppUpdatePreferences { it.copy(skippedVersionTag = null) }
    }

    /**
     * Pure helper that parses a GitHub `/releases` JSON array (or single `/releases/latest` JSON object)
     * and compares eligible releases against [currentVersionName].
     */
    internal fun evaluateGitHubReleasesPayload(
        payload: String,
        currentVersionName: String,
        includePreReleases: Boolean,
        checkedAtEpochMs: Long,
    ): VedicUpdateCheckResult {
        val normalizedCurrent = VedicSemanticVersion.normalizeDisplayVersion(currentVersionName)
        val trimmed = payload.trim()
        if (trimmed.isEmpty() || trimmed == "[]") {
            return VedicUpdateCheckResult.UpToDate(
                currentVersion = normalizedCurrent,
                latestKnownVersion = null,
                checkedAtEpochMs = checkedAtEpochMs,
            )
        }

        val root = runCatching { json.parseToJsonElement(trimmed) }.getOrNull()
            ?: return VedicUpdateCheckResult.Error(
                message = "Received unexpected release metadata from GitHub.",
                checkedAtEpochMs = checkedAtEpochMs,
            )

        val releaseObjects: List<JsonObject> = when (root) {
            is JsonArray -> root.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            is JsonObject -> listOf(root)
            else -> emptyList()
        }

        val candidates = releaseObjects
            .mapNotNull { parseReleaseObject(it) }
            .filter { includePreReleases || !it.isPreRelease }

        if (candidates.isEmpty()) {
            return VedicUpdateCheckResult.UpToDate(
                currentVersion = normalizedCurrent,
                latestKnownVersion = null,
                checkedAtEpochMs = checkedAtEpochMs,
            )
        }

        val highest = candidates.maxWithOrNull { a, b ->
            val va = VedicSemanticVersion.parse(a.versionName)
            val vb = VedicSemanticVersion.parse(b.versionName)
            when {
                va != null && vb != null -> va.compareTo(vb)
                va != null -> 1
                vb != null -> -1
                else -> a.publishedAt.compareTo(b.publishedAt)
            }
        } ?: candidates.first()

        return if (VedicSemanticVersion.isNewer(highest.versionName, normalizedCurrent)) {
            VedicUpdateCheckResult.UpdateAvailable(
                release = highest,
                checkedAtEpochMs = checkedAtEpochMs,
            )
        } else {
            VedicUpdateCheckResult.UpToDate(
                currentVersion = normalizedCurrent,
                latestKnownVersion = highest.versionName,
                checkedAtEpochMs = checkedAtEpochMs,
            )
        }
    }

    private fun parseReleaseObject(obj: JsonObject): VedicAppRelease? {
        val isDraft = obj["draft"]?.jsonPrimitive?.booleanOrNull == true
        if (isDraft) return null

        val rawTag = obj["tag_name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (rawTag.isEmpty()) return null

        val versionName = VedicSemanticVersion.normalizeDisplayVersion(rawTag)
        val parsedSemVer = VedicSemanticVersion.parse(versionName)
        val isPreRelease = (obj["prerelease"]?.jsonPrimitive?.booleanOrNull == true) ||
            (parsedSemVer?.isPreRelease == true)

        val rawTitle = obj["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            .ifBlank { "Vedic v$versionName" }
        val publishedAt = obj["published_at"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val releaseNotes = obj["body"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val releasePageUrl = VedicUpdateUrlPolicy.sanitizeReleaseOrDownloadUrl(
            rawUrl = obj["html_url"]?.jsonPrimitive?.contentOrNull,
            fallback = VedicUpdateUrlPolicy.RELEASES_PAGE_URL,
        )

        val assets = runCatching { obj["assets"]?.jsonArray }.getOrNull().orEmpty()
            .mapNotNull { runCatching { it.jsonObject }.getOrNull() }
        val apkAssets = assets.filter { asset ->
            val name = asset["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
            name.endsWith(".apk", ignoreCase = true)
        }
        val fdroidAsset = apkAssets.firstOrNull { asset ->
            asset["name"]?.jsonPrimitive?.contentOrNull == VedicUpdateApk.FILE_NAME &&
                VedicUpdateUrlPolicy.isVedicApkAssetUrl(
                    asset["browser_download_url"]?.jsonPrimitive?.contentOrNull,
                    rawTag,
                    VedicUpdateApk.FILE_NAME,
                )
        }
        val preferredApk = fdroidAsset ?: apkAssets.firstOrNull { asset ->
            val name = asset["name"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
            name.contains("universal") || name.contains("arm64") || name.contains("release")
        } ?: apkAssets.firstOrNull()

        val apkName = preferredApk?.get("name")?.jsonPrimitive?.contentOrNull?.trim()
        val apkSize = preferredApk?.get("size")?.jsonPrimitive?.longOrNull?.coerceAtLeast(0L) ?: 0L
        val apkUrl = preferredApk?.get("browser_download_url")?.jsonPrimitive?.contentOrNull
        val downloadUrl = VedicUpdateUrlPolicy.sanitizeReleaseOrDownloadUrl(
            rawUrl = apkUrl,
            fallback = releasePageUrl,
        )

        return VedicAppRelease(
            versionName = versionName,
            tagName = rawTag,
            releaseTitle = rawTitle,
            releasePageUrl = releasePageUrl,
            downloadUrl = downloadUrl,
            apkFileName = apkName,
            apkSizeBytes = apkSize,
            publishedAt = publishedAt,
            releaseNotesMarkdown = releaseNotes,
            isPreRelease = isPreRelease,
            fdroidApk = fdroidAsset?.let { asset ->
                VedicUpdateApk(
                    releaseTag = rawTag,
                    url = asset.getValue("browser_download_url").jsonPrimitive.content,
                    sizeBytes = apkSize,
                    sha256 = asset["digest"]?.jsonPrimitive?.contentOrNull?.removePrefix("sha256:"),
                )
            },
        )
    }
}
