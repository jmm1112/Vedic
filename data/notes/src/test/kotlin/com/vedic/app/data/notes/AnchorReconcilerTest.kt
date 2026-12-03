package com.vedic.app.data.notes

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.AnchorStatus
import org.junit.Test

class AnchorReconcilerTest {

    @Test
    fun reconcilesExactShiftDisambiguatesWithContextAndPreservesOrphans() {
        val original = "Om Tat Sat. Ma phalesu kadacana. Ma phalesu kadacana. Peace."
        val target = "Ma phalesu kadacana"
        // Select the SECOND occurrence (offset 34..53)
        val start2 = original.lastIndexOf(target)
        val end2 = start2 + target.length
        val prefix = original.substring(start2 - 12, start2)
        val suffix = original.substring(end2, (end2 + 8).coerceAtMost(original.length))

        // 1. Valid unchanged
        val same = AnchorReconciler.reconcile(
            existingStartOffset = start2,
            existingEndOffset = end2,
            exactQuote = target,
            prefixContext = prefix,
            suffixContext = suffix,
            existingChecksum = "hash1",
            updatedFullText = original,
            updatedVersion = "1.0.0",
            updatedChecksum = "hash1",
        )
        assertThat(same.status).isEqualTo(AnchorStatus.VALID)
        assertThat(same.startOffset).isEqualTo(start2)

        // 2. Pack update prepends a header, shifting offsets cleanly
        val prepended = "Sri Bhagavan Uvacha:\n$original"
        val relocated = AnchorReconciler.reconcile(
            existingStartOffset = start2,
            existingEndOffset = end2,
            exactQuote = target,
            prefixContext = prefix,
            suffixContext = suffix,
            existingChecksum = "hash1",
            updatedFullText = prepended,
            updatedVersion = "1.1.0",
            updatedChecksum = "hash2",
        )
        assertThat(relocated.status).isEqualTo(AnchorStatus.RELOCATED)
        assertThat(prepended.substring(relocated.startOffset, relocated.endOffset)).isEqualTo(target)
        // Must pick the second occurrence ("Peace." suffix), not the first one!
        assertThat(relocated.startOffset).isEqualTo(prepended.lastIndexOf(target))

        // 3. Variant text removes quote entirely -> ORPHANED_PRESERVED
        val orphaned = AnchorReconciler.reconcile(
            existingStartOffset = start2,
            existingEndOffset = end2,
            exactQuote = target,
            prefixContext = prefix,
            suffixContext = suffix,
            existingChecksum = "hash1",
            updatedFullText = "Completely rewritten recension",
            updatedVersion = "2.0.0",
            updatedChecksum = "hash3",
        )
        assertThat(orphaned.status).isEqualTo(AnchorStatus.ORPHANED_PRESERVED)
    }
}
