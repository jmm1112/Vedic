package com.vedic.app.core.network

import java.net.Inet4Address
import java.net.InetAddress
import java.util.Locale
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object NetworkSecurityPolicy {

    /**
     * Checks whether a host refers purely to device loopback or private RFC-1918 LAN
     * (e.g. a local Ollama / OpenAI-compatible self-hosted instance).
     */
    fun isLocalOrLanHost(rawHost: String): Boolean {
        val host = rawHost.trim().lowercase(Locale.ROOT).trim('[', ']')
        if (host.isEmpty()) return false
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host.endsWith(".local")) {
            return true
        }
        if (isPrivateIpv4Literal(host)) {
            return true
        }
        return runCatching {
            val addr = InetAddress.getByName(host)
            addr.isLoopbackAddress || addr.isSiteLocalAddress || addr.isLinkLocalAddress
        }.getOrDefault(false)
    }

    private fun isPrivateIpv4Literal(host: String): Boolean {
        val parts = host.split('.')
        if (parts.size != 4) return false
        val octets = parts.map { it.toIntOrNull() ?: return false }
        if (octets.any { it !in 0..255 }) return false
        val a = octets[0]
        val b = octets[1]
        return a == 10 ||
            a == 127 ||
            (a == 192 && b == 168) ||
            (a == 172 && b in 16..31) ||
            (a == 169 && b == 254)
    }

    /**
     * Validates outbound AI URLs: external cloud hosts strictly require HTTPS;
     * loopback and private LAN hosts may use HTTP or HTTPS.
     */
    fun validateAiEndpointUrl(rawUrl: String): HttpUrl {
        val parsed = rawUrl.trim().toHttpUrlOrNull()
            ?: throw IllegalArgumentException("Invalid AI endpoint URL.")
        val local = isLocalOrLanHost(parsed.host)
        if (!parsed.isHttps && !local) {
            throw SecurityException(
                "Cleartext HTTP is blocked for external AI host '${parsed.host}'. Use HTTPS or a local LAN/loopback Ollama host.",
            )
        }
        return parsed
    }
}
