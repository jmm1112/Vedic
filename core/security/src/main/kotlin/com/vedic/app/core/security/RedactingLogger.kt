package com.vedic.app.core.security

/**
 * Redacts API keys, bearer tokens, and query secret parameters before any diagnostic logging.
 */
object RedactingLogger {

    private val secretPatterns = listOf(
        Regex("(?i)(bearer\\s+)[A-Za-z0-9._~+/=-]+"),
        Regex("sk-[A-Za-z0-9_-]{8,}"),
        Regex("AIza[0-9A-Za-z_-]{16,}"),
        Regex("gsk_[A-Za-z0-9]{16,}"),
        Regex("(?i)((?:^|[?&\\s])(?:api_key|key|token|secret)=)[^&\\s]+"),
        Regex("(?i)(x-api-key\\s*[:=]\\s*)[^\\s,;]+"),
    )

    fun redact(message: String): String {
        var sanitized = message
        secretPatterns.forEach { regex ->
            sanitized = regex.replace(sanitized) { match ->
                if (match.groupValues.size > 1 && match.groupValues[1].isNotEmpty()) {
                    "${match.groupValues[1]}[REDACTED]"
                } else {
                    "[REDACTED]"
                }
            }
        }
        return sanitized
    }

    fun maskKeyForDisplay(rawKey: String): String {
        val trimmed = rawKey.trim()
        if (trimmed.length <= 8) return "••••••••"
        return "${trimmed.take(4)}••••${trimmed.takeLast(4)}"
    }
}
