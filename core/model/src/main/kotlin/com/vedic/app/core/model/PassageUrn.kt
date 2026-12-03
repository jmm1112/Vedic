package com.vedic.app.core.model

import kotlinx.serialization.Serializable

/**
 * Stable, canonical identifier for any Hindu scripture passage or embedded cross-reference.
 *
 * Format: `vedic:<workSlug>[@<editionSlug>]:<hierarchyPath>`
 * Examples:
 * - `vedic:bg:2.47`
 * - `vedic:bg@gita-unlicense:2.47`
 * - `vedic:mbh:06.024.047`
 * - `vedic:rv:1.1.1`
 */
@JvmInline
@Serializable
value class PassageUrn(val value: String) {
    init {
        require(PATTERN.matches(value)) {
            "Invalid PassageUrn '$value'. Expected 'vedic:<work>[@<edition>]:<path>'."
        }
    }

    val workSlug: String
        get() = value.removePrefix("vedic:").substringBefore(':').substringBefore('@')

    val editionSlug: String?
        get() {
            val head = value.removePrefix("vedic:").substringBefore(':')
            return if ('@' in head) head.substringAfter('@') else null
        }

    val hierarchyPath: String
        get() = value.removePrefix("vedic:").substringAfter(':')

    fun canonical(): PassageUrn = PassageUrn("vedic:$workSlug:$hierarchyPath")

    fun withEdition(editionSlug: String): PassageUrn =
        PassageUrn("vedic:$workSlug@$editionSlug:$hierarchyPath")

    companion object {
        private val PATTERN =
            Regex("^vedic:[a-z0-9-]+(?:@[a-z0-9-]+)?:[a-z0-9._-]+$")

        fun parseOrNull(raw: String): PassageUrn? =
            raw.trim().takeIf { PATTERN.matches(it) }?.let(::PassageUrn)

        fun create(
            workSlug: String,
            hierarchyPath: String,
            editionSlug: String? = null,
        ): PassageUrn {
            val head = if (editionSlug != null) "$workSlug@$editionSlug" else workSlug
            return PassageUrn("vedic:$head:$hierarchyPath")
        }
    }
}
