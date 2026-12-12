package app.eddy.browser.privacy

import android.content.Context
import android.os.Looper
import app.eddy.browser.data.models.FilterList
import app.eddy.browser.util.UrlUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.GZIPInputStream

/**
 * Request blocker with domain hash sets and domain-indexed URL rules. Subscriptions retain scoped
 * rules and exceptions on disk; legacy domain caches remain usable until the next update.
 */
class ContentBlocker(private val context: Context, private val scope: CoroutineScope) {

    private class Rules(val ads: Set<String>, val trackers: Set<String>,
        val adUrls: NetworkRules = NetworkRules(emptyList()),
        val trackerUrls: NetworkRules = NetworkRules(emptyList()))

    @Volatile private var rules = Rules(emptySet(), emptySet())
    private val firstLoad = CountDownLatch(1)
    private val mutex = Mutex()
    private val cacheDir = File(context.filesDir, "filters").apply { mkdirs() }

    private val _ruleCount = MutableStateFlow(0)
    val ruleCount: StateFlow<Int> = _ruleCount
    private val _updating = MutableStateFlow(false)
    val updating: StateFlow<Boolean> = _updating

    /** Lifetime totals for the privacy report: counts only, never hosts or URLs. */
    private val stats = context.getSharedPreferences("privacy_stats", Context.MODE_PRIVATE)
    val blockedTotal = AtomicLong(stats.getLong(BLOCKED, 0))
    val strippedTotal = AtomicLong(stats.getLong(STRIPPED, 0))
    val statsSince: Long = stats.getLong(SINCE, 0).takeIf { it > 0 }
        ?: System.currentTimeMillis().also { stats.edit().putLong(SINCE, it).apply() }

    fun saveStats() = stats.edit().putLong(BLOCKED, blockedTotal.get()).putLong(STRIPPED, strippedTotal.get()).apply()

    fun isBlocked(host: String, ads: Boolean, trackers: Boolean): Boolean {
        if (!ads && !trackers) return false
        awaitFirstLoad()
        val r = rules
        var h = host
        while (true) {
            if ((ads && h in r.ads) || (trackers && h in r.trackers)) return true
            val dot = h.indexOf('.')
            if (dot < 0) return false
            val rest = h.substring(dot + 1)
            if (!rest.contains('.')) return (ads && rest in r.ads) || (trackers && rest in r.trackers)
            h = rest
        }
    }

    /** URL rules can block same-site resources; domain-only lists retain their third-party safeguard. */
    fun isRequestBlocked(url: String, host: String, pageHost: String, ads: Boolean, trackers: Boolean, type: Int = 0): Boolean {
        if (!ads && !trackers) return false
        awaitFirstLoad()
        val current = rules
        val thirdParty = isThirdParty(host, pageHost)
        val adDecision = if (ads) current.adUrls.decision(url, host, pageHost, thirdParty, type) else null
        val trackerDecision = if (trackers) current.trackerUrls.decision(url, host, pageHost, thirdParty, type) else null
        if (adDecision == false || trackerDecision == false) return false
        return adDecision == true || trackerDecision == true ||
            (thirdParty && isBlocked(host, ads, trackers))
    }

    /**
     * Called on WebView's IO thread; only blocks until the bundled asset lists load so slow devices
     * never stall page navigation waiting for large downloaded subscriptions. Never blocks the UI thread.
     */
    private fun awaitFirstLoad() {
        if (firstLoad.count > 0L && Looper.myLooper() != Looper.getMainLooper()) {
            firstLoad.await(FIRST_LOAD_TIMEOUT_S, TimeUnit.SECONDS)
        }
    }

    fun reload(lists: List<FilterList>) {
        scope.launch(Dispatchers.IO) { loadFromCache(lists) }
    }

    private suspend fun loadFromCache(lists: List<FilterList>) = mutex.withLock {
        val enabled = lists.filter { it.enabled }
        val (assets, cached) = enabled.partition { it.url.startsWith(ASSET_PREFIX) }
        val ads = HashSet<String>()
        val trackers = HashSet<String>()
        val adUrls = ArrayList<String>()
        val trackerUrls = ArrayList<String>()
        try {
            // Bundled lists are small; publish them first so initial page loads start immediately.
            readLists(assets, ads, trackers, adUrls, trackerUrls)
            if (assets.isNotEmpty() && cached.isNotEmpty()) {
                rules = Rules(HashSet(ads), HashSet(trackers), NetworkRules(ArrayList(adUrls)), NetworkRules(ArrayList(trackerUrls)))
                _ruleCount.value = ads.size + trackers.size
            }
        } finally {
            firstLoad.countDown()
        }
        readLists(cached, ads, trackers, adUrls, trackerUrls)
        rules = Rules(ads, trackers, NetworkRules(adUrls), NetworkRules(trackerUrls))
        _ruleCount.value = ads.size + trackers.size
    }

    private fun readLists(
        lists: List<FilterList>,
        ads: HashSet<String>,
        trackers: HashSet<String>,
        adUrls: ArrayList<String>,
        trackerUrls: ArrayList<String>,
    ) {
        for (list in lists) {
            val target = if (list.tracker) trackers else ads
            val urls = if (list.tracker) trackerUrls else adUrls
            fun read(lines: Sequence<String>) {
                lines.forEach { line ->
                    val domain = parseLine(line)
                    if (domain != null) target.add(domain)
                    else if (NetworkRule.parse(line) != null) urls.add(line)
                }
            }
            runCatching {
                if (list.url.startsWith(ASSET_PREFIX)) {
                    context.assets.open(list.url.removePrefix(ASSET_PREFIX)).bufferedReader().useLines { read(it) }
                } else {
                    val f = cacheFile(list).takeIf { it.exists() } ?: legacyCacheFile(list)
                    if (f.exists()) f.bufferedReader().useLines { read(it) }
                }
            }
        }
    }

    /** Downloads remote lists, stores supported rules, then reloads. Returns the number of failures. */
    suspend fun update(lists: List<FilterList>): Int = withContext(Dispatchers.IO) {
        _updating.value = true
        var failures = 0
        try {
            for (list in lists) {
                if (!list.enabled || list.url.startsWith(ASSET_PREFIX)) continue
                runCatching { download(list) }.onFailure { failures++ }
            }
            loadFromCache(lists)
        } finally {
            _updating.value = false
        }
        failures
    }

    fun cachedRuleCount(list: FilterList): Int =
        if (list.url.startsWith(ASSET_PREFIX)) -1 else cacheFile(list).takeIf { it.exists() }?.let { f ->
            f.bufferedReader().useLines { it.count() }
        } ?: 0

    fun deleteCache(list: FilterList) {
        cacheFile(list).delete()
        legacyCacheFile(list).delete()
    }

    private fun cacheFile(list: FilterList) = File(cacheDir, "${list.id.filter { it.isLetterOrDigit() || it == '-' }}.rules")
    private fun legacyCacheFile(list: FilterList) = File(cacheDir, "${list.id.filter { it.isLetterOrDigit() || it == '-' }}.dom")

    private fun download(list: FilterList) {
        val conn = URL(list.url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        conn.setRequestProperty("Accept-Encoding", "gzip")
        try {
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            val raw = if (conn.contentEncoding == "gzip") GZIPInputStream(conn.inputStream) else conn.inputStream
            val domains = LinkedHashSet<String>()
            raw.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val trimmed = line.trim()
                    val domain = parseLine(trimmed)
                    if (domain != null) domains.add(domain)
                    else if (NetworkRule.parse(trimmed) != null) domains.add(trimmed)
                }
            }
            check(domains.isNotEmpty()) { "empty list" }
            val tmp = File(cacheDir, cacheFile(list).name + ".tmp")
            tmp.bufferedWriter().use { w -> domains.forEach { w.write(it); w.newLine() } }
            check(tmp.renameTo(cacheFile(list)) || cacheFile(list).delete() && tmp.renameTo(cacheFile(list)))
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        const val ASSET_PREFIX = "asset://"
        private const val FIRST_LOAD_TIMEOUT_S = 20L
        private const val BLOCKED = "blocked"
        private const val STRIPPED = "stripped"
        private const val SINCE = "since"
        private val hostsSinks = setOf("0.0.0.0", "127.0.0.1", "::1", "::")

        /** Understands hosts files, plain domain lists and the simple `||domain^` Adblock form. */
        fun parseLine(raw: String): String? {
            var l = raw.trim()
            if (l.isEmpty() || l[0] == '#' || l[0] == '!' || l[0] == '[' || l.startsWith("@@") || l.contains("##")) return null
            val hash = l.indexOf('#')
            if (hash > 0) l = l.substring(0, hash).trim()
            val candidate = when {
                l.startsWith("||") -> {
                    val end = l.indexOfAny(charArrayOf('^', '/', '$', '*', ':'), 2)
                    val rest = if (end < 0) "" else l.substring(end)
                    // Never flatten paths or scoped options into an unconditional domain block.
                    if (rest != "" && rest != "^" && rest != "^\$third-party" && rest != "\$third-party") return null
                    l.substring(2, if (end < 0) l.length else end)
                }
                else -> {
                    val ws = l.indexOfFirst { it.isWhitespace() }
                    if (ws < 0) l else {
                        val first = l.substring(0, ws)
                        if (first !in hostsSinks) return null
                        val start = l.indexOfFirst { it > ' ' && l.indexOf(it) >= ws }
                        // Find the second whitespace-separated token cleanly without allocating regex splits.
                        var i = ws
                        while (i < l.length && l[i].isWhitespace()) i++
                        if (i >= l.length) return null
                        var j = i
                        while (j < l.length && !l[j].isWhitespace()) j++
                        val second = l.substring(i, j)
                        if (start < 0 && second.isEmpty()) return null
                        second
                    }
                }
            }.lowercase()
            return candidate.takeIf { isDomain(it) && it != "localhost.localdomain" }
        }

        private fun isDomain(s: String): Boolean {
            if (s.length < 3 || s[0] == '.' || s[s.length - 1] == '.') return false
            var labelStart = 0
            var dots = 0
            var hasLetter = false
            for (i in 0..s.length) {
                if (i == s.length || s[i] == '.') {
                    val len = i - labelStart
                    if (len == 0 || s[labelStart] == '-' || s[i - 1] == '-') return false
                    if (i < s.length) dots++
                    labelStart = i + 1
                } else {
                    val c = s[i]
                    if (c in 'a'..'z') hasLetter = true
                    else if (c !in '0'..'9' && c != '-') return false
                }
            }
            return dots > 0 && hasLetter
        }

        /** Same-site requests are never blocked so a blocked vendor's own website keeps working. */
        fun isThirdParty(requestHost: String, pageHost: String) =
            pageHost.isNotEmpty() && !UrlUtils.sameSite(requestHost, pageHost)
    }
}
