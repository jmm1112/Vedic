package com.vedic.app.data.notes

import com.vedic.app.core.model.AnchorStatus

data class AnchorReconciliationResult(
    val startOffset: Int,
    val endOffset: Int,
    val contentVersion: String,
    val contentChecksum: String,
    val status: AnchorStatus,
)

/**
 * Resilient W3C-style quote + prefix/suffix context reconciler.
 * Guarantees annotations survive corpus text edits/line-shift upgrades without silent loss.
 */
object AnchorReconciler {

    fun reconcile(
        existingStartOffset: Int,
        existingEndOffset: Int,
        exactQuote: String,
        prefixContext: String,
        suffixContext: String,
        existingChecksum: String,
        updatedFullText: String,
        updatedVersion: String,
        updatedChecksum: String,
    ): AnchorReconciliationResult {
        if (existingChecksum == updatedChecksum) {
            return AnchorReconciliationResult(
                startOffset = existingStartOffset.coerceIn(0, updatedFullText.length),
                endOffset = existingEndOffset.coerceIn(0, updatedFullText.length),
                contentVersion = updatedVersion,
                contentChecksum = updatedChecksum,
                status = AnchorStatus.VALID,
            )
        }

        if (exactQuote.isNotEmpty()) {
            // Context-scored candidate search across full updated text; proximity breaks exact ties.
            val candidates = findAllOccurrences(updatedFullText, exactQuote)
            if (candidates.isNotEmpty()) {
                val bestStart = candidates.maxWith(
                    compareBy<Int> { start ->
                        val prefixSlice = updatedFullText.substring(
                            (start - prefixContext.length).coerceAtLeast(0),
                            start,
                        )
                        val end = start + exactQuote.length
                        val suffixSlice = updatedFullText.substring(
                            end,
                            (end + suffixContext.length).coerceAtMost(updatedFullText.length),
                        )
                        commonSuffixScore(prefixSlice, prefixContext) +
                            commonPrefixScore(suffixSlice, suffixContext)
                    }.thenBy { start -> -kotlin.math.abs(start - existingStartOffset) },
                )
                return AnchorReconciliationResult(
                    startOffset = bestStart,
                    endOffset = bestStart + exactQuote.length,
                    contentVersion = updatedVersion,
                    contentChecksum = updatedChecksum,
                    status = AnchorStatus.RELOCATED,
                )
            }
        }

        // Preserve user highlight/note quote intact as ORPHANED_PRESERVED
        return AnchorReconciliationResult(
            startOffset = existingStartOffset,
            endOffset = existingEndOffset,
            contentVersion = updatedVersion,
            contentChecksum = updatedChecksum,
            status = AnchorStatus.ORPHANED_PRESERVED,
        )
    }

    private fun findAllOccurrences(haystack: String, needle: String): List<Int> {
        val out = mutableListOf<Int>()
        var idx = haystack.indexOf(needle)
        while (idx >= 0) {
            out.add(idx)
            idx = haystack.indexOf(needle, idx + 1)
        }
        return out
    }

    private fun commonSuffixScore(a: String, b: String): Int {
        var count = 0
        var ia = a.lastIndex
        var ib = b.lastIndex
        while (ia >= 0 && ib >= 0 && a[ia] == b[ib]) {
            count++
            ia--
            ib--
        }
        return count
    }

    private fun commonPrefixScore(a: String, b: String): Int {
        val limit = minOf(a.length, b.length)
        var count = 0
        while (count < limit && a[count] == b[count]) {
            count++
        }
        return count
    }
}
