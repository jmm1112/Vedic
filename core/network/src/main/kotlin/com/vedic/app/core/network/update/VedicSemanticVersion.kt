package com.vedic.app.core.network.update

/**
 * Semantic version parser and comparator tailored for Vedic releases
 * (e.g. `0.2.0-alpha`, `0.2.0-alpha-debug`, `v0.2.0-alpha.2`, `0.2.0`, `1.0.0`).
 */
data class VedicSemanticVersion(
    val core: List<Int>,
    val preRelease: List<String>,
) : Comparable<VedicSemanticVersion> {

    val isPreRelease: Boolean get() = preRelease.isNotEmpty()

    override fun compareTo(other: VedicSemanticVersion): Int {
        val maxCore = maxOf(core.size, other.core.size)
        for (i in 0 until maxCore) {
            val a = core.getOrElse(i) { 0 }
            val b = other.core.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        // Stable release (no pre-release) ranks higher than a pre-release with the same core.
        if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0
        if (preRelease.isEmpty()) return 1
        if (other.preRelease.isEmpty()) return -1

        val maxPre = maxOf(preRelease.size, other.preRelease.size)
        for (i in 0 until maxPre) {
            val a = preRelease.getOrNull(i)
            val b = other.preRelease.getOrNull(i)
            if (a == null && b == null) return 0
            if (a == null) return -1
            if (b == null) return 1

            val aInt = a.toIntOrNull()
            val bInt = b.toIntOrNull()
            val cmp = when {
                aInt != null && bInt != null -> aInt.compareTo(bInt)
                aInt != null -> -1
                bInt != null -> 1
                else -> a.compareTo(b, ignoreCase = true)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    companion object {
        private val DEBUG_SUFFIX_REGEX = Regex("(?i)-debug$")

        fun normalizeDisplayVersion(raw: String): String =
            raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('+')
                .replace(DEBUG_SUFFIX_REGEX, "")
                .trim()

        fun parse(raw: String): VedicSemanticVersion? {
            val cleaned = normalizeDisplayVersion(raw)
            if (cleaned.isEmpty()) return null

            val dashIndex = cleaned.indexOf('-')
            val corePart = if (dashIndex >= 0) cleaned.substring(0, dashIndex) else cleaned
            val prePart = if (dashIndex >= 0) cleaned.substring(dashIndex + 1) else ""

            val coreNumbers = corePart.split('.')
                .filter { it.isNotBlank() }
                .map { it.toIntOrNull() ?: return null }
            if (coreNumbers.isEmpty()) return null

            val preSegments = if (prePart.isBlank()) {
                emptyList()
            } else {
                prePart.split('.', '-')
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() && it != "debug" }
            }

            return VedicSemanticVersion(core = coreNumbers, preRelease = preSegments)
        }

        fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
            val remote = parse(remoteVersion) ?: return false
            val current = parse(currentVersion) ?: return false
            return remote > current
        }
    }
}
