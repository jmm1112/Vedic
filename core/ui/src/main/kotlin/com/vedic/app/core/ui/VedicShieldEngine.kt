package com.vedic.app.core.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

enum class VedicShieldMode(val displayName: String, val subtitle: String) {
    STANDARD(
        displayName = "Standard / Balanced",
        subtitle = "Smart ad & tracker blocking that preserves logins, payments & video playback",
    ),
    AGGRESSIVE(
        displayName = "Aggressive",
        subtitle = "Stricter 3rd-party telemetry, ad-slot & cross-site script filtering",
    ),
    DISABLED(
        displayName = "Shields Off",
        subtitle = "Allow all ads, trackers, and scripts",
    ),
}

enum class VedicCookiePolicy(val displayName: String) {
    BLOCK_THIRD_PARTY("Block 3rd-Party"),
    ALLOW_ALL("Allow All"),
    BLOCK_ALL("Block All"),
}

enum class VedicHttpsMode(val displayName: String) {
    UPGRADE("Upgrade HTTPS"),
    STRICT("Strict HTTPS"),
    OFF("Off"),
}

enum class VedicShieldBlockKind {
    AD,
    TRACKER,
    SCRIPT,
    POPUP,
    MALWARE,
    HTTPS,
}

@Immutable
data class VedicSiteShieldOverride(
    val modeOverride: VedicShieldMode? = null,
    val pausedUntilEpochMs: Long = 0L,
    val blockScriptsOverride: Boolean? = null,
    val cookiePolicyOverride: VedicCookiePolicy? = null,
    val fingerprintOverride: Boolean? = null,
    val blockPopupsOverride: Boolean? = null,
    val forceDarkOverride: Boolean? = null,
)

@Immutable
data class VedicShieldConfig(
    val globalEnabled: Boolean = true,
    val globalMode: VedicShieldMode = VedicShieldMode.STANDARD,
    val allowEssentialCompat: Boolean = true,
    val blockTrackers: Boolean = true,
    val blockScripts: Boolean = false,
    val cookiePolicy: VedicCookiePolicy = VedicCookiePolicy.BLOCK_THIRD_PARTY,
    val fingerprintProtection: Boolean = true,
    val blockPopups: Boolean = true,
    val malwareProtection: Boolean = true,
    val httpsMode: VedicHttpsMode = VedicHttpsMode.UPGRADE,
    val filterAdRules: Boolean = true,
    val filterPrivacyRules: Boolean = true,
    val filterAnnoyances: Boolean = true,
    val stripTrackingParams: Boolean = true,
    val allowedHosts: Set<String> = emptySet(),
    val siteOverrides: Map<String, VedicSiteShieldOverride> = emptyMap(),
) {
    fun effectiveGlobalMode(): VedicShieldMode =
        if (!globalEnabled) VedicShieldMode.DISABLED else globalMode

    fun resolveOverrideForHost(urlOrHost: String): VedicSiteShieldOverride? {
        val h = VedicShieldEngine.normalizeHost(urlOrHost)
        if (h.isEmpty()) return null
        val b = VedicShieldEngine.baseHost(h)
        return siteOverrides[h] ?: if (b != h) siteOverrides[b] else null
    }

    fun isSiteAllowlisted(urlOrHost: String): Boolean {
        val h = VedicShieldEngine.normalizeHost(urlOrHost)
        if (h.isEmpty()) return false
        val b = VedicShieldEngine.baseHost(h)
        return h in allowedHosts || b in allowedHosts
    }

    fun isTemporarilyPaused(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val ov = resolveOverrideForHost(urlOrHost) ?: return false
        return ov.pausedUntilEpochMs > nowMs
    }

    fun remainingPauseMinutes(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Int {
        val ov = resolveOverrideForHost(urlOrHost) ?: return 0
        val rem = ov.pausedUntilEpochMs - nowMs
        return if (rem > 0L) maxOf(1, ((rem + 59_999L) / 60_000L).toInt()) else 0
    }

    fun effectiveModeForSite(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): VedicShieldMode {
        if (!globalEnabled) return VedicShieldMode.DISABLED
        val h = VedicShieldEngine.normalizeHost(urlOrHost)
        if (h.isNotEmpty()) {
            if (isTemporarilyPaused(h, nowMs) || isSiteAllowlisted(h)) {
                return VedicShieldMode.DISABLED
            }
            resolveOverrideForHost(h)?.modeOverride?.let { return it }
        }
        return globalMode
    }

    fun isBlockScriptsForSite(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (effectiveModeForSite(urlOrHost, nowMs) == VedicShieldMode.DISABLED) return false
        return resolveOverrideForHost(urlOrHost)?.blockScriptsOverride ?: blockScripts
    }

    fun effectiveCookiePolicyForSite(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): VedicCookiePolicy {
        if (effectiveModeForSite(urlOrHost, nowMs) == VedicShieldMode.DISABLED) return VedicCookiePolicy.ALLOW_ALL
        return resolveOverrideForHost(urlOrHost)?.cookiePolicyOverride ?: cookiePolicy
    }

    fun isFingerprintProtectedForSite(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (effectiveModeForSite(urlOrHost, nowMs) == VedicShieldMode.DISABLED) return false
        return resolveOverrideForHost(urlOrHost)?.fingerprintOverride ?: fingerprintProtection
    }

    fun isBlockPopupsForSite(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (effectiveModeForSite(urlOrHost, nowMs) == VedicShieldMode.DISABLED) return false
        return resolveOverrideForHost(urlOrHost)?.blockPopupsOverride ?: blockPopups
    }

    fun isForceDarkForSite(urlOrHost: String, globalForceDark: Boolean): Boolean {
        return resolveOverrideForHost(urlOrHost)?.forceDarkOverride ?: globalForceDark
    }

    fun hasSiteOverride(urlOrHost: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val h = VedicShieldEngine.normalizeHost(urlOrHost)
        if (h.isEmpty()) return false
        if (isSiteAllowlisted(h) || isTemporarilyPaused(h, nowMs)) return true
        val ov = resolveOverrideForHost(h) ?: return false
        return ov.modeOverride != null ||
            ov.blockScriptsOverride != null ||
            ov.cookiePolicyOverride != null ||
            ov.fingerprintOverride != null ||
            ov.blockPopupsOverride != null ||
            ov.forceDarkOverride != null
    }
}

@Immutable
data class VedicShieldStats(
    val adsBlocked: Long = 0L,
    val trackersBlocked: Long = 0L,
    val httpsUpgraded: Long = 0L,
    val scriptsBlocked: Long = 0L,
    val popupsBlocked: Long = 0L,
    val malwareBlocked: Long = 0L,
) {
    val scriptsAndPopupsTotal: Long get() = scriptsBlocked + popupsBlocked + malwareBlocked
    val totalAllBlocked: Long get() = adsBlocked + trackersBlocked + httpsUpgraded + scriptsAndPopupsTotal

    fun increment(kind: VedicShieldBlockKind): VedicShieldStats = when (kind) {
        VedicShieldBlockKind.AD -> copy(adsBlocked = adsBlocked + 1L)
        VedicShieldBlockKind.TRACKER -> copy(trackersBlocked = trackersBlocked + 1L)
        VedicShieldBlockKind.HTTPS -> copy(httpsUpgraded = httpsUpgraded + 1L)
        VedicShieldBlockKind.SCRIPT -> copy(scriptsBlocked = scriptsBlocked + 1L)
        VedicShieldBlockKind.POPUP -> copy(popupsBlocked = popupsBlocked + 1L)
        VedicShieldBlockKind.MALWARE -> copy(malwareBlocked = malwareBlocked + 1L)
    }
}

class VedicShieldPersistenceStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("vedic_shield_privacy_v1", Context.MODE_PRIVATE)

    fun loadConfig(): VedicShieldConfig = decodeShieldConfigJson(prefs.getString(KEY_CONFIG, null))

    fun saveConfig(config: VedicShieldConfig) {
        prefs.edit().putString(KEY_CONFIG, encodeShieldConfigJson(config)).apply()
    }

    fun loadStats(): VedicShieldStats {
        return VedicShieldStats(
            adsBlocked = prefs.getLong(KEY_STAT_ADS, 0L),
            trackersBlocked = prefs.getLong(KEY_STAT_TRACKERS, 0L),
            httpsUpgraded = prefs.getLong(KEY_STAT_HTTPS, 0L),
            scriptsBlocked = prefs.getLong(KEY_STAT_SCRIPTS, 0L),
            popupsBlocked = prefs.getLong(KEY_STAT_POPUPS, 0L),
            malwareBlocked = prefs.getLong(KEY_STAT_MALWARE, 0L),
        )
    }

    fun saveStats(stats: VedicShieldStats) {
        prefs.edit()
            .putLong(KEY_STAT_ADS, stats.adsBlocked)
            .putLong(KEY_STAT_TRACKERS, stats.trackersBlocked)
            .putLong(KEY_STAT_HTTPS, stats.httpsUpgraded)
            .putLong(KEY_STAT_SCRIPTS, stats.scriptsBlocked)
            .putLong(KEY_STAT_POPUPS, stats.popupsBlocked)
            .putLong(KEY_STAT_MALWARE, stats.malwareBlocked)
            .apply()
    }

    private companion object {
        const val KEY_CONFIG = "shield_config_v1"
        const val KEY_STAT_ADS = "stat_ads"
        const val KEY_STAT_TRACKERS = "stat_trackers"
        const val KEY_STAT_HTTPS = "stat_https"
        const val KEY_STAT_SCRIPTS = "stat_scripts"
        const val KEY_STAT_POPUPS = "stat_popups"
        const val KEY_STAT_MALWARE = "stat_malware"
    }
}

fun encodeShieldConfigJson(config: VedicShieldConfig): String {
    val allowedArr = JSONArray().apply { config.allowedHosts.sorted().forEach(::put) }
    val overridesObj = JSONObject()
    config.siteOverrides.forEach { (host, ov) ->
        overridesObj.put(
            host,
            JSONObject().apply {
                ov.modeOverride?.let { put("mode", it.name) }
                if (ov.pausedUntilEpochMs > 0L) put("pausedUntil", ov.pausedUntilEpochMs)
                ov.blockScriptsOverride?.let { put("scripts", it) }
                ov.cookiePolicyOverride?.let { put("cookies", it.name) }
                ov.fingerprintOverride?.let { put("fp", it) }
                ov.blockPopupsOverride?.let { put("popups", it) }
                ov.forceDarkOverride?.let { put("dark", it) }
            },
        )
    }
    return JSONObject().apply {
        put("globalEnabled", config.globalEnabled)
        put("globalMode", config.globalMode.name)
        put("allowEssentialCompat", config.allowEssentialCompat)
        put("blockTrackers", config.blockTrackers)
        put("blockScripts", config.blockScripts)
        put("cookiePolicy", config.cookiePolicy.name)
        put("fingerprintProtection", config.fingerprintProtection)
        put("blockPopups", config.blockPopups)
        put("malwareProtection", config.malwareProtection)
        put("httpsMode", config.httpsMode.name)
        put("filterAdRules", config.filterAdRules)
        put("filterPrivacyRules", config.filterPrivacyRules)
        put("filterAnnoyances", config.filterAnnoyances)
        put("stripTrackingParams", config.stripTrackingParams)
        put("allowedHosts", allowedArr)
        put("siteOverrides", overridesObj)
    }.toString()
}

fun decodeShieldConfigJson(raw: String?): VedicShieldConfig {
    if (raw.isNullOrBlank()) return VedicShieldConfig()
    return runCatching {
        val obj = JSONObject(raw)
        val allowed = buildSet {
            val arr = obj.optJSONArray("allowedHosts") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val h = VedicShieldEngine.baseHost(arr.optString(i))
                if (h.isNotEmpty()) add(h)
            }
        }
        val overrides = buildMap {
            val ovObj = obj.optJSONObject("siteOverrides") ?: JSONObject()
            val keys = ovObj.keys()
            while (keys.hasNext()) {
                val host = keys.next()
                val item = ovObj.optJSONObject(host) ?: continue
                put(
                    host,
                    VedicSiteShieldOverride(
                        modeOverride = item.optString("mode").takeIf { it.isNotBlank() }
                            ?.let { runCatching { VedicShieldMode.valueOf(it) }.getOrNull() },
                        pausedUntilEpochMs = item.optLong("pausedUntil", 0L),
                        blockScriptsOverride = if (item.has("scripts")) item.getBoolean("scripts") else null,
                        cookiePolicyOverride = item.optString("cookies").takeIf { it.isNotBlank() }
                            ?.let { runCatching { VedicCookiePolicy.valueOf(it) }.getOrNull() },
                        fingerprintOverride = if (item.has("fp")) item.getBoolean("fp") else null,
                        blockPopupsOverride = if (item.has("popups")) item.getBoolean("popups") else null,
                        forceDarkOverride = if (item.has("dark")) item.getBoolean("dark") else null,
                    ),
                )
            }
        }
        VedicShieldConfig(
            globalEnabled = obj.optBoolean("globalEnabled", true),
            globalMode = runCatching { VedicShieldMode.valueOf(obj.optString("globalMode", VedicShieldMode.STANDARD.name)) }
                .getOrDefault(VedicShieldMode.STANDARD),
            allowEssentialCompat = obj.optBoolean("allowEssentialCompat", true),
            blockTrackers = obj.optBoolean("blockTrackers", true),
            blockScripts = obj.optBoolean("blockScripts", false),
            cookiePolicy = runCatching { VedicCookiePolicy.valueOf(obj.optString("cookiePolicy", VedicCookiePolicy.BLOCK_THIRD_PARTY.name)) }
                .getOrDefault(VedicCookiePolicy.BLOCK_THIRD_PARTY),
            fingerprintProtection = obj.optBoolean("fingerprintProtection", true),
            blockPopups = obj.optBoolean("blockPopups", true),
            malwareProtection = obj.optBoolean("malwareProtection", true),
            httpsMode = runCatching { VedicHttpsMode.valueOf(obj.optString("httpsMode", VedicHttpsMode.UPGRADE.name)) }
                .getOrDefault(VedicHttpsMode.UPGRADE),
            filterAdRules = obj.optBoolean("filterAdRules", true),
            filterPrivacyRules = obj.optBoolean("filterPrivacyRules", true),
            filterAnnoyances = obj.optBoolean("filterAnnoyances", true),
            stripTrackingParams = obj.optBoolean("stripTrackingParams", true),
            allowedHosts = allowed,
            siteOverrides = overrides,
        )
    }.getOrDefault(VedicShieldConfig())
}

/**
 * Pure Kotlin & WebView runtime privacy shield engine for Vedic Research Browser.
 * Ported from Arc Shield & Privacy semantics with non-breaking OAuth/CAPTCHA/YouTube compatibility.
 */
private val SHIELD_TRANSPARENT_GIF = byteArrayOf(
    0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00, 0x01, 0x00, 0x80.toByte(), 0x00, 0x00,
    0xff.toByte(), 0xff.toByte(), 0xff.toByte(), 0x00, 0x00, 0x00, 0x21, 0xf9.toByte(), 0x04,
    0x01, 0x00, 0x00, 0x00, 0x00, 0x2c, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00,
    0x00, 0x02, 0x02, 0x44, 0x01, 0x00, 0x3b,
)

private val STRIP_TRACKING_PARAMS = setOf(
    "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
    "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid",
    "mc_cid", "mc_eid", "_hsenc", "_hsmi", "igshid", "oly_enc_id", "oly_anon_id",
    "vero_id", "wickedid", "twclid",
)

private val CORE_AD_DOMAINS = setOf(
    "doubleclick.net", "2mdn.net", "googlesyndication.com", "googleadservices.com",
    "adservice.google.com", "pagead2.googlesyndication.com", "tpc.googlesyndication.com",
    "adnxs.com", "adsrvr.org", "rubiconproject.com", "pubmatic.com", "openx.net",
    "criteo.com", "criteo.net", "taboola.com", "outbrain.com", "mgid.com",
    "revcontent.com", "amazon-adsystem.com", "media.net", "casalemedia.com",
    "bidswitch.net", "smaato.net", "inmobi.com", "applovin.com", "unityads.unity3d.com",
    "vungle.com", "ironsrc.com", "adcolony.com", "chartboost.com", "mopub.com",
    "adform.net", "smartadserver.com", "zedo.com", "buysellads.com",
    "carbonads.com", "carbonads.net", "popads.net", "popcash.net",
    "propellerads.com", "exoclick.com", "juicyads.com", "trafficjunky.net",
    "adsterra.com", "adroll.com", "teads.tv", "sharethrough.com",
    "triplelift.com", "33across.com", "indexexchange.com", "yieldmo.com",
    "kargo.com", "sovrn.com", "lijit.com", "undertone.com", "conversantmedia.com",
    "gumgum.com", "sonobi.com", "quantserve.com", "admob.com", "serving-sys.com",
    "flashtalking.com", "adsafeprotected.com", "moatads.com", "doubleverify.com",
)

private val CORE_TRACKER_DOMAINS = setOf(
    "google-analytics.com", "googletagmanager.com", "googletagservices.com",
    "analytics.google.com", "app-measurement.com", "app.adjust.com", "adjust.com",
    "appsflyer.com", "branch.io", "app.link", "kochava.com", "singular.net",
    "scorecardresearch.com", "comscore.com", "omtrdc.net", "2o7.net",
    "hotjar.com", "hotjar.io", "fullstory.com", "logrocket.com", "mouseflow.com",
    "crazyegg.com", "luckyorange.com", "smartlook.com", "clarity.ms",
    "mixpanel.com", "segment.io", "segment.com", "amplitude.com", "heapanalytics.com",
    "kissmetrics.com", "chartbeat.com", "chartbeat.net", "parsely.com",
    "newrelic.com", "nr-data.net", "bam.nr-data.net", "bugsnag.com",
    "demdex.net", "krxd.net", "bluekai.com", "exelator.com", "rlcdn.com",
    "liveramp.com", "tapad.com", "agkn.com", "crwdcntrl.net", "eyeota.net",
    "lotame.com", "addthis.com", "sharethis.com", "skimresources.com",
    "viglink.com", "narrativ.com", "mc.yandex.ru", "pixel.facebook.com",
    "analytics.twitter.com", "ads-twitter.com", "analytics.tiktok.com",
    "bat.bing.com", "px.ads.linkedin.com", "snap.licdn.com",
    "tr.snapchat.com", "ct.pinterest.com", "sb.scorecardresearch.com",
    "concert.io", "permutive.com",
)

private val ANNOYANCE_CMP_DOMAINS = setOf(
    "cookiebot.com", "onetrust.com", "cookielaw.org", "optanon.blob.core.windows.net",
    "didomi.io", "consensu.org", "trustarc.com", "usercentrics.eu",
    "cookieyes.com", "termly.io", "iubenda.com", "quantcast.mgr.consensu.org",
    "osano.com", "ketchcdn.com", "privacymanager.io", "sourcepoint.com", "sp-prod.net",
)

private val MALWARE_PHISHING_DOMAINS = setOf(
    "coinhive.com", "coin-hive.com", "authedmine.com", "cryptoloot.pro",
    "crypto-loot.com", "jsecoin.com", "minero.cc", "webminepool.com",
    "monerominer.rocks", "ppoi.org", "papoto.com", "coinnebula.com",
    "malware-check.disconnect.me", "testsafebrowsing.appspot.com",
    "ianfette.org", "malware.testing.google.test",
)

private val ESSENTIAL_AUTH_CDN_DOMAINS = setOf(
    "accounts.google.com", "accounts.youtube.com", "apis.google.com",
    "appleid.apple.com", "login.microsoftonline.com", "login.live.com",
    "recaptcha.net", "hcaptcha.com", "challenges.cloudflare.com",
    "js.stripe.com", "checkout.stripe.com", "paypal.com", "www.paypalobjects.com",
    "pay.google.com", "fonts.googleapis.com", "fonts.gstatic.com",
    "cdn.jsdelivr.net", "cdnjs.cloudflare.com", "unpkg.com",
    "ajax.googleapis.com", "stackpath.bootstrapcdn.com",
    "translate.google.com", "translate.googleapis.com",
)

private val TRACKER_SUBDOMAIN_LABELS = setOf(
    "metrics", "telemetry", "analytics", "pixel", "pixels",
    "beacon", "tracker", "tracking", "ads", "ad", "adserver", "pagead",
)

private val YOUTUBE_API_HOSTS = setOf("jnn-pa.googleapis.com", "youtubei.googleapis.com")

private val TRUSTED_CDN_SUFFIXES = listOf(
    "ytimg.com", "ggpht.com", "gstatic.com", "googleapis.com",
    "cloudfront.net", "jsdelivr.net", "cloudflare.com", "github.com",
)

/**
 * Pure Kotlin & WebView runtime privacy shield engine for Vedic Research Browser.
 * Ported from Arc Shield & Privacy semantics with non-breaking OAuth/CAPTCHA/YouTube compatibility.
 */
object VedicShieldEngine {

    private val httpsUpgradeRecent = ConcurrentHashMap<String, Long>()
    private val httpsDowngradeBypass = ConcurrentHashMap<String, Long>()

    fun normalizeHost(urlOrHost: String?): String {
        val raw = urlOrHost?.trim().orEmpty()
        if (raw.isEmpty()) return ""
        var s = raw
        if (s.contains("://")) {
            s = extractRawHost(s)
        } else {
            val slash = s.indexOf('/')
            if (slash >= 0) s = s.substring(0, slash)
            val colon = s.indexOf(':')
            if (colon >= 0) s = s.substring(0, colon)
        }
        return s.lowercase(Locale.US).trimEnd('.')
    }

    private fun extractRawHost(url: String): String {
        val schemeIdx = url.indexOf("://")
        if (schemeIdx < 0) return ""
        val afterScheme = url.substring(schemeIdx + 3)
        val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val hostPart = authority.substringAfterLast('@')
        return if (hostPart.startsWith('[')) {
            hostPart.substringBefore(']') + "]"
        } else {
            hostPart.substringBefore(':')
        }
    }

    fun baseHost(hostOrUrl: String?): String {
        val h = normalizeHost(hostOrUrl)
        return when {
            h.startsWith("www.") -> h.removePrefix("www.")
            h.startsWith("m.") && h.indexOf('.', 2) > 0 -> h.removePrefix("m.")
            else -> h
        }
    }

    fun isLocalOrLanHost(host: String): Boolean {
        val h = host.lowercase(Locale.US)
        return h == "localhost" ||
            h == "127.0.0.1" ||
            h == "10.0.2.2" ||
            h == "::1" ||
            h.startsWith("192.168.") ||
            h.startsWith("10.") ||
            h.endsWith(".local")
    }

    fun stripTrackingQueryParams(url: String): String {
        val qIdx = url.indexOf('?')
        if (qIdx < 0 || qIdx >= url.length - 1) return url
        val hashIdx = url.indexOf('#', startIndex = qIdx)
        val base = url.substring(0, qIdx)
        val query = if (hashIdx >= 0) url.substring(qIdx + 1, hashIdx) else url.substring(qIdx + 1)
        val fragment = if (hashIdx >= 0) url.substring(hashIdx) else ""
        if (query.isEmpty()) return url

        val parts = query.split('&')
        var changed = false
        val kept = buildList {
            for (part in parts) {
                if (part.isEmpty()) continue
                val eq = part.indexOf('=')
                val name = (if (eq >= 0) part.substring(0, eq) else part).lowercase(Locale.US)
                if (name in STRIP_TRACKING_PARAMS) {
                    changed = true
                } else {
                    add(part)
                }
            }
        }
        if (!changed) return url
        return if (kept.isEmpty()) "$base$fragment" else "$base?${kept.joinToString("&")}$fragment"
    }

    fun cleanNavigationUrl(
        url: String,
        config: VedicShieldConfig,
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<String, VedicShieldBlockKind?> {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return trimmed to null
        }

        var result = if (config.stripTrackingParams) stripTrackingQueryParams(trimmed) else trimmed
        val host = normalizeHost(result)
        var kind: VedicShieldBlockKind? = null

        val shouldUpgrade = result.startsWith("http://", ignoreCase = true) &&
            config.httpsMode != VedicHttpsMode.OFF &&
            config.effectiveModeForSite(host, nowMs) != VedicShieldMode.DISABLED &&
            !isLocalOrLanHost(host) &&
            !isHttpsBypassed(host, nowMs)

        if (shouldUpgrade) {
            val prev = httpsUpgradeRecent[host]
            if (prev != null && nowMs - prev < 4000L) {
                httpsDowngradeBypass[host] = nowMs + 600_000L
            } else {
                httpsUpgradeRecent[host] = nowMs
                result = "https://" + result.substring(7)
                kind = VedicShieldBlockKind.HTTPS
            }
        }
        return result to kind
    }

    private fun isHttpsBypassed(host: String, nowMs: Long): Boolean {
        val until = httpsDowngradeBypass[host] ?: return false
        if (nowMs > until) {
            httpsDowngradeBypass.remove(host)
            return false
        }
        return true
    }

    fun isMaliciousDomain(host: String): Boolean = hostMatchesSet(host, MALWARE_PHISHING_DOMAINS)

    fun evaluateSubresource(
        url: String,
        docUrl: String?,
        resourceType: String,
        isMainFrame: Boolean,
        config: VedicShieldConfig,
        nowMs: Long = System.currentTimeMillis(),
    ): VedicShieldBlockKind? {
        val low = url.lowercase(Locale.US)
        if (!low.startsWith("http://") && !low.startsWith("https://")) return null
        val urlHost = normalizeHost(low)
        if (urlHost.isEmpty()) return null

        val pageHost = normalizeHost(docUrl)
        val effPage = pageHost.ifEmpty { urlHost }

        if (config.malwareProtection && isMaliciousDomain(urlHost) &&
            !config.isTemporarilyPaused(effPage, nowMs) &&
            !config.isSiteAllowlisted(effPage)
        ) {
            return VedicShieldBlockKind.MALWARE
        }
        if (isMainFrame) return null

        val mode = config.effectiveModeForSite(effPage, nowMs)
        if (mode == VedicShieldMode.DISABLED) return null

        if (resourceType == "script" && config.isBlockScriptsForSite(effPage, nowMs) &&
            !isYouTubeEssential(low, urlHost, pageHost)
        ) {
            return VedicShieldBlockKind.SCRIPT
        }

        if (config.httpsMode == VedicHttpsMode.STRICT &&
            low.startsWith("http://") &&
            !isLocalOrLanHost(urlHost) &&
            docUrl.orEmpty().startsWith("https://", ignoreCase = true)
        ) {
            return VedicShieldBlockKind.HTTPS
        }

        if (isYouTubeEssential(low, urlHost, pageHost)) return null
        if (isSafeYouTubeAdRequest(low, urlHost)) return VedicShieldBlockKind.AD

        if (config.allowEssentialCompat && isEssentialAuthOrPayment(low, urlHost)) {
            return null
        }

        return evaluateFilterListsAndHeuristics(low, urlHost, pageHost, mode, config)
    }

    private fun evaluateFilterListsAndHeuristics(
        lowUrl: String,
        urlHost: String,
        pageHost: String,
        mode: VedicShieldMode,
        config: VedicShieldConfig,
    ): VedicShieldBlockKind? {
        if (config.filterAdRules && hostMatchesSet(urlHost, CORE_AD_DOMAINS)) {
            return VedicShieldBlockKind.AD
        }
        if (config.blockTrackers && config.filterPrivacyRules && hostMatchesSet(urlHost, CORE_TRACKER_DOMAINS)) {
            return VedicShieldBlockKind.TRACKER
        }
        if (config.filterAnnoyances && hostMatchesSet(urlHost, ANNOYANCE_CMP_DOMAINS)) {
            return VedicShieldBlockKind.AD
        }

        val thirdParty = isThirdParty(urlHost, pageHost)
        val path = extractPath(lowUrl)

        return when {
            mode == VedicShieldMode.AGGRESSIVE && thirdParty ->
                evaluateAggressiveThirdParty(urlHost, path)
            thirdParty && (path.contains("/pagead/js/adsbygoogle") || path.contains("/gampad/ads")) ->
                VedicShieldBlockKind.AD
            else -> null
        }
    }

    private fun evaluateAggressiveThirdParty(
        urlHost: String,
        path: String,
    ): VedicShieldBlockKind? {
        if (hasTrackerSubdomainLabel(urlHost) && !isTrustedCdn(urlHost)) {
            return VedicShieldBlockKind.TRACKER
        }
        if (path.contains("/pagead/") || path.contains("/adserver/") ||
            path.contains("/doubleclick/") || path.contains("/bannerad")
        ) {
            return VedicShieldBlockKind.AD
        }
        return if (isTrackerPath(path)) VedicShieldBlockKind.TRACKER else null
    }

    fun inferResourceType(request: WebResourceRequest?, url: String): String {
        val headers = runCatching { request?.requestHeaders }.getOrNull()
        if (headers != null) {
            for ((k, v) in headers) {
                if (k.equals("sec-fetch-dest", ignoreCase = true)) {
                    val d = v.lowercase(Locale.US)
                    return when {
                        d.contains("script") -> "script"
                        d.contains("style") -> "stylesheet"
                        d.contains("image") -> "image"
                        d.contains("iframe") || d.contains("frame") -> "subdocument"
                        d.contains("video") || d.contains("audio") -> "media"
                        d.contains("document") -> "document"
                        d.contains("empty") -> "xmlhttprequest"
                        else -> guessTypeByExtension(url)
                    }
                }
            }
            for ((k, v) in headers) {
                if (k.equals("accept", ignoreCase = true)) {
                    val a = v.lowercase(Locale.US)
                    if (a.contains("text/css")) return "stylesheet"
                    if (a.contains("image/")) return "image"
                    if (a.contains("application/json")) return "xmlhttprequest"
                }
            }
        }
        return guessTypeByExtension(url)
    }

    private fun guessTypeByExtension(url: String): String {
        val clean = url.lowercase(Locale.US).substringBefore('?')
        return when {
            clean.endsWith(".js") || clean.endsWith(".mjs") -> "script"
            clean.endsWith(".css") -> "stylesheet"
            clean.endsWith(".png") || clean.endsWith(".jpg") || clean.endsWith(".jpeg") ||
                clean.endsWith(".gif") || clean.endsWith(".webp") || clean.endsWith(".svg") -> "image"
            clean.endsWith(".mp4") || clean.endsWith(".webm") || clean.endsWith(".m3u8") -> "media"
            url.contains("youtubei/", ignoreCase = true) || url.contains("/api/", ignoreCase = true) -> "xmlhttprequest"
            else -> "other"
        }
    }

    fun createSyntheticBlockedResponse(url: String, resourceType: String): WebResourceResponse {
        val low = url.lowercase(Locale.US)
        val cors = mapOf("Access-Control-Allow-Origin" to "*")
        if (low.contains("youtubei/v1/player/ad_break")) {
            val payload = """{"adPlacements":[],"playerAds":[],"adBreakHeartbeatParams":""}"""
                .toByteArray(StandardCharsets.UTF_8)
            return WebResourceResponse("application/json", "UTF-8", 200, "OK", cors, ByteArrayInputStream(payload))
        }
        return when {
            resourceType == "script" -> WebResourceResponse(
                "application/javascript",
                "UTF-8",
                200,
                "OK",
                cors,
                ByteArrayInputStream("/* Vedic Shield */".toByteArray(StandardCharsets.UTF_8)),
            )
            resourceType == "stylesheet" -> WebResourceResponse(
                "text/css",
                "UTF-8",
                200,
                "OK",
                cors,
                ByteArrayInputStream(ByteArray(0)),
            )
            resourceType == "image" -> WebResourceResponse(
                "image/gif",
                null,
                200,
                "OK",
                cors,
                ByteArrayInputStream(SHIELD_TRANSPARENT_GIF),
            )
            resourceType == "subdocument" || low.endsWith(".html") -> WebResourceResponse(
                "text/html",
                "UTF-8",
                200,
                "OK",
                cors,
                ByteArrayInputStream("<!doctype html><html><body></body></html>".toByteArray(StandardCharsets.UTF_8)),
            )
            resourceType == "xmlhttprequest" || low.contains(".json") -> WebResourceResponse(
                "application/json",
                "UTF-8",
                200,
                "OK",
                cors,
                ByteArrayInputStream("{}".toByteArray(StandardCharsets.UTF_8)),
            )
            else -> WebResourceResponse(
                "text/plain",
                "UTF-8",
                200,
                "OK",
                cors,
                ByteArrayInputStream(ByteArray(0)),
            )
        }
    }

    fun buildEarlyShieldScript(
        config: VedicShieldConfig,
        pageUrl: String?,
    ): String {
        val mode = config.effectiveModeForSite(pageUrl.orEmpty())
        val shieldActive = mode != VedicShieldMode.DISABLED
        val aggressive = mode == VedicShieldMode.AGGRESSIVE
        val popups = config.isBlockPopupsForSite(pageUrl.orEmpty())
        val fp = config.isFingerprintProtectedForSite(pageUrl.orEmpty())
        val annoyances = config.filterAnnoyances
        val host = normalizeHost(pageUrl)
        val yt = isYoutubeHost(host)

        val sb = StringBuilder()
        sb.append("(function(){try{if(!window.__vedicShieldEarly){window.__vedicShieldEarly=1;")
        if (popups) {
            sb.append(
                "var oOpen=window.open;window.open=function(u){try{var s=String(u||'').toLowerCase();" +
                    "if(/doubleclick|popads|popcash|propeller|exoclick|adsterra|googlesyndication/.test(s))return null;" +
                    "}catch(e){}return oOpen?oOpen.apply(window,arguments):null;};",
            )
        }
        if (fp) {
            sb.append(
                "var seed=(Math.floor(Math.random()*97)+11);" +
                    "if(window.HTMLCanvasElement){var oUrl=HTMLCanvasElement.prototype.toDataURL;" +
                    "HTMLCanvasElement.prototype.toDataURL=function(){try{var c=this.getContext('2d');" +
                    "if(c&&this.width>0&&this.height>0&&this.width<400){var px=c.getImageData(0,0,1,1);" +
                    "px.data[0]=(px.data[0]^(seed&3))&255;c.putImageData(px,0,0);}}catch(e){}" +
                    "return oUrl.apply(this,arguments);};}" +
                    "try{if(navigator.hardwareConcurrency>8)Object.defineProperty(navigator,'hardwareConcurrency',{get:function(){return 4;},configurable:true});}catch(e){}" +
                    "try{if(navigator.deviceMemory>8)Object.defineProperty(navigator,'deviceMemory',{get:function(){return 4;},configurable:true});}catch(e){}",
            )
        }
        if (shieldActive && !yt) {
            sb.append(
                "try{window.canRunAds=true;window.isAdBlockActive=false;" +
                    "if(!window.googletag)window.googletag={cmd:[],apiReady:true,pubads:function(){return{" +
                    "refresh:function(){},addEventListener:function(){},enableSingleRequest:function(){},collapseEmptyDivs:function(){}};}," +
                    "enableServices:function(){},defineSlot:function(){return{addService:function(){return this;}};}};}catch(e){}",
            )
        }
        if (shieldActive && yt) {
            sb.append(
                "if(!window.__vedicYtSkip){window.__vedicYtSkip=setInterval(function(){try{" +
                    "var sk=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern');" +
                    "if(sk)sk.click();}catch(e){}},1200);}",
            )
        }
        sb.append("}")

        val css = buildCosmeticCss(shieldActive, yt, annoyances, aggressive)
        val quotedCss = "'" + css.replace("\\", "\\\\").replace("'", "\\'") + "'"
        sb.append(
            "var p=document.head||document.documentElement;if(p){" +
                "var st=document.getElementById('vedic-shield-cosmetic');" +
                "if(!st){st=document.createElement('style');st.id='vedic-shield-cosmetic';p.appendChild(st);}" +
                "st.textContent=$quotedCss;}" +
                "}catch(e){}})();",
        )
        return sb.toString()
    }

    private fun buildCosmeticCss(
        shieldActive: Boolean,
        yt: Boolean,
        annoyances: Boolean,
        aggressive: Boolean,
    ): String {
        if (!shieldActive) return ""
        val sb = StringBuilder()
        if (yt) {
            sb.append(
                "ytm-ad-slot-renderer,ytd-ad-slot-renderer,ad-slot-renderer," +
                    "ytm-companion-ad-renderer,.ytp-ad-overlay-container,#player-ads{display:none!important;}",
            )
        } else {
            sb.append(
                "ins.adsbygoogle,[id^='google_ads_iframe'],[id^='div-gpt-ad'],[data-ad-slot]," +
                    ".ob-widget,.OUTBRAIN,.taboola-widget,.trc_rbox_container," +
                    "ytm-ad-slot-renderer,ytd-ad-slot-renderer,ad-slot-renderer," +
                    ".ad-banner-slot,.advertisement-wrapper{display:none!important;}",
            )
            if (annoyances) {
                sb.append(
                    "#onetrust-consent-sdk,#CybotCookiebotDialog,.qc-cmp2-container,.fc-consent-root," +
                        "#didomi-host,#usercentrics-root{display:none!important;}",
                )
            }
            if (aggressive) {
                sb.append("[id*='ad-slot'],[class*='ad-slot'],[aria-label='Advertisement']{display:none!important;}")
            }
        }
        return sb.toString()
    }

    fun buildMalwareWarningHtml(blockedUrl: String, host: String): String {
        val safeHost = host.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        val safeUrl = blockedUrl.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        return """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<style>body{margin:0;padding:32px 24px;font-family:sans-serif;background:#140F0C;color:#F8F2EC;display:flex;flex-direction:column;justify-content:center;min-height:90vh;}
.badge{display:inline-block;padding:6px 12px;border-radius:999px;background:rgba(248,113,113,0.18);color:#FCA5A5;font-weight:700;font-size:12px;margin-bottom:14px;width:fit-content;}
h1{margin:0 0 10px;font-size:24px;}p{color:#D5C5B8;line-height:1.5;font-size:14px;}
.url{background:#221A15;padding:12px 14px;border-radius:14px;font-family:monospace;font-size:12px;word-break:break-all;color:#F5E6D8;margin:16px 0 24px;}
.btn{display:block;text-align:center;padding:14px;border-radius:999px;text-decoration:none;font-weight:700;font-size:15px;background:#D97706;color:#FFF;}</style>
</head><body>
<div class="badge">VEDIC SHIELD WARNING</div>
<h1>Dangerous site blocked</h1>
<p>Vedic Shield &amp; Privacy blocked <b>$safeHost</b> because it matches a known phishing, malware, or cryptojacking domain.</p>
<div class="url">$safeUrl</div>
<a class="btn" href="javascript:history.back()">Go Back Safely</a>
</body></html>"""
    }

    fun shouldAllowPopupWindow(
        pageUrl: String?,
        isUserGesture: Boolean,
        config: VedicShieldConfig,
    ): Boolean {
        val effUrl = pageUrl.orEmpty()
        if (config.isBlockPopupsForSite(effUrl) && !isUserGesture) {
            return false
        }
        return isUserGesture
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun applyWebViewPrivacySettings(
        webView: WebView,
        pageUrl: String?,
        config: VedicShieldConfig,
        isIncognito: Boolean,
    ) {
        runCatching {
            val effUrl = pageUrl?.takeIf { it.isNotBlank() } ?: webView.url.orEmpty()
            val mode = config.effectiveModeForSite(effUrl)
            val blockScripts = config.isBlockScriptsForSite(effUrl)
            webView.settings.apply {
                javaScriptEnabled = !blockScripts
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = config.malwareProtection
                }
                mixedContentMode = if (isIncognito || (mode != VedicShieldMode.DISABLED && config.httpsMode == VedicHttpsMode.STRICT)) {
                    WebSettings.MIXED_CONTENT_NEVER_ALLOW
                } else {
                    WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                }
            }
            val cm = CookieManager.getInstance()
            val cookiePolicy = if (isIncognito) {
                VedicCookiePolicy.BLOCK_THIRD_PARTY
            } else {
                config.effectiveCookiePolicyForSite(effUrl)
            }
            cm.setAcceptCookie(cookiePolicy != VedicCookiePolicy.BLOCK_ALL)
            cm.setAcceptThirdPartyCookies(webView, cookiePolicy == VedicCookiePolicy.ALLOW_ALL)
        }
    }

    private fun hostMatchesSet(host: String, domains: Set<String>): Boolean {
        var cur = host
        while (cur.isNotEmpty()) {
            if (cur in domains) return true
            val dot = cur.indexOf('.')
            if (dot < 0) break
            cur = cur.substring(dot + 1)
        }
        return false
    }

    private fun isYouTubeEssential(lowUrl: String, urlHost: String, pageHost: String): Boolean {
        val onYt = isYoutubeHost(urlHost) || isYoutubeHost(pageHost)
        if (!onYt && !isYouTubeMediaHost(urlHost)) {
            return false
        }
        if (isSafeYouTubeAdRequest(lowUrl, urlHost)) return false
        if (isYouTubeMediaHost(urlHost) || urlHost in YOUTUBE_API_HOSTS) {
            return true
        }
        if (!isYoutubeHost(urlHost)) return false
        val path = extractPath(lowUrl)
        return path == "/" || path.startsWith("/s/") || path.startsWith("/yts/") ||
            path.startsWith("/watch") || path.startsWith("/results") ||
            path.startsWith("/embed/") || path.startsWith("/channel/") || path.startsWith("/@") ||
            (path.startsWith("/youtubei/v1/") && !path.contains("ad_break"))
    }

    private fun isYouTubeMediaHost(host: String): Boolean =
        host.endsWith("googlevideo.com") || host.endsWith("ytimg.com") || host.endsWith("ggpht.com")

    private fun isSafeYouTubeAdRequest(lowUrl: String, urlHost: String): Boolean {
        if (urlHost.endsWith("doubleclick.net") || urlHost.endsWith("googlesyndication.com") || urlHost.endsWith("googleadservices.com")) {
            return true
        }
        if (!isYoutubeHost(urlHost) && !lowUrl.contains("youtube.com")) return false
        val p = extractPath(lowUrl)
        return p.startsWith("/pagead/") || p.contains("/youtubei/v1/player/ad_break") ||
            p.contains("/api/stats/ads") || p.startsWith("/ptracking")
    }

    private fun isYoutubeHost(host: String): Boolean =
        host == "youtube.com" || host.endsWith(".youtube.com") ||
            host == "youtu.be" || host == "youtube-nocookie.com" || host.endsWith(".youtube-nocookie.com")

    private fun isEssentialAuthOrPayment(lowUrl: String, urlHost: String): Boolean {
        if (hostMatchesSet(urlHost, ESSENTIAL_AUTH_CDN_DOMAINS)) return true
        val path = extractPath(lowUrl)
        return path.contains("/oauth") || path.contains("/sso") ||
            path.contains("/recaptcha") || path.contains("/hcaptcha") ||
            urlHost.startsWith("auth.") || urlHost.startsWith("login.") ||
            urlHost.startsWith("accounts.") || urlHost.startsWith("checkout.")
    }

    private fun hasTrackerSubdomainLabel(host: String): Boolean {
        val parts = host.split('.')
        for (i in 0 until parts.size - 2) {
            if (parts[i] in TRACKER_SUBDOMAIN_LABELS) return true
        }
        return false
    }

    private fun isTrackerPath(path: String): Boolean =
        path.contains("/analytics") || path.contains("/telemetry") ||
            path.contains("/beacon") || path.contains("/pixel") ||
            path.contains("/g/collect") || path.contains("/j/collect") ||
            path.contains("/adservice") || path.contains("/pagead") || path.contains("/fingerprint")

    private fun isThirdParty(urlHost: String, pageHost: String): Boolean {
        if (pageHost.isEmpty() || urlHost.isEmpty()) return false
        return baseDomain(urlHost) != baseDomain(pageHost)
    }

    private fun baseDomain(host: String): String {
        val parts = host.split('.')
        val n = parts.size
        if (n <= 2) return host
        if (parts[n - 1].length == 2 && parts[n - 2].length <= 3 && n >= 3) {
            return "${parts[n - 3]}.${parts[n - 2]}.${parts[n - 1]}"
        }
        return "${parts[n - 2]}.${parts[n - 1]}"
    }

    private fun isTrustedCdn(host: String): Boolean =
        TRUSTED_CDN_SUFFIXES.any { host.endsWith(it) }

    private fun extractPath(url: String): String {
        val schemeEnd = url.indexOf("://")
        val start = if (schemeEnd >= 0) schemeEnd + 3 else 0
        val slash = url.indexOf('/', start)
        return if (slash >= 0) url.substring(slash) else "/"
    }
}
