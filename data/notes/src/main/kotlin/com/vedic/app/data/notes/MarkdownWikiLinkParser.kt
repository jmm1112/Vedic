package com.vedic.app.data.notes

/**
 * Extracts `[[Note Title]]` wiki-links, `vedic:...` passage URNs, and `#tag` identifiers
 * from Markdown note bodies.
 */
object MarkdownWikiLinkParser {

    private val wikiLinkRegex = Regex("\\[\\[([^\\]]+)]]")
    private val passageUrnRegex = Regex("vedic:[a-z0-9-]+(?:@[a-z0-9-]+)?:[a-z0-9._-]+")
    private val hashtagRegex = Regex("(?:^|\\s)#([a-zA-Z0-9_-]{2,40})")

    fun extractWikiLinkTitles(markdown: String): List<String> =
        wikiLinkRegex.findAll(markdown)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()

    fun extractPassageUrns(markdown: String): List<String> =
        passageUrnRegex.findAll(markdown)
            .map { it.value }
            .distinct()
            .toList()

    fun extractHashtags(markdown: String): List<String> =
        hashtagRegex.findAll(markdown)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .toList()
}
