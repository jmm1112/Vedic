package com.vedic.app.core.security

import java.io.File
import java.io.IOException

/**
 * Guards backup imports and downloadable content-pack archive extraction against
 * Zip-Slip path traversal and zip-bomb resource exhaustion.
 */
object SafeZipValidator {

    const val DEFAULT_MAX_ENTRIES = 5_000
    const val DEFAULT_MAX_UNCOMPRESSED_BYTES = 512L * 1024L * 1024L // 512 MiB

    fun resolveSafeTarget(destinationRoot: File, entryName: String): File {
        if (entryName.isBlank() || entryName.contains('\u0000')) {
            throw SecurityException("Rejected invalid archive entry name.")
        }
        val normalizedName = entryName.replace('\\', '/')
        if (normalizedName.startsWith("/") || normalizedName.contains("..")) {
            throw SecurityException("Rejected unsafe archive entry path: $entryName")
        }
        val rootCanonical = destinationRoot.canonicalFile
        val targetCanonical = File(rootCanonical, normalizedName).canonicalFile
        val rootPathWithSep = rootCanonical.path.let {
            if (it.endsWith(File.separator)) it else "$it${File.separator}"
        }
        if (targetCanonical.path != rootCanonical.path &&
            !targetCanonical.path.startsWith(rootPathWithSep)
        ) {
            throw SecurityException("Archive entry escapes target directory: $entryName")
        }
        return targetCanonical
    }

    fun validateLimits(
        entryCount: Int,
        totalUncompressedBytes: Long,
        maxEntries: Int = DEFAULT_MAX_ENTRIES,
        maxBytes: Long = DEFAULT_MAX_UNCOMPRESSED_BYTES,
    ) {
        if (entryCount > maxEntries) {
            throw IOException("Archive exceeds maximum entry limit ($maxEntries).")
        }
        if (totalUncompressedBytes > maxBytes) {
            throw IOException("Archive exceeds maximum uncompressed byte limit ($maxBytes).")
        }
    }
}
