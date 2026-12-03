package com.vedic.app.core.security

import com.google.common.truth.Truth.assertThat
import java.io.File
import java.io.IOException
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SecurityPrimitivesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun redactingLoggerMasksSecretsAndBearerHeaders() {
        val raw = "Authorization: Bearer secret-jwt-12345 key=AIzaSyDummyKey1234567890 sk-proj-abcdef123456"
        val redacted = RedactingLogger.redact(raw)
        assertThat(redacted).doesNotContain("secret-jwt-12345")
        assertThat(redacted).doesNotContain("AIzaSyDummyKey1234567890")
        assertThat(redacted).doesNotContain("sk-proj-abcdef123456")
        assertThat(redacted).contains("[REDACTED]")
    }

    @Test
    fun safeZipValidatorRejectsPathTraversalAndOversizedArchives() {
        val root: File = tempFolder.newFolder("extract")

        assertThrows(SecurityException::class.java) {
            SafeZipValidator.resolveSafeTarget(root, "../../etc/passwd")
        }
        assertThrows(SecurityException::class.java) {
            SafeZipValidator.resolveSafeTarget(root, "/abs/path/evil.txt")
        }
        assertThrows(IOException::class.java) {
            SafeZipValidator.validateLimits(entryCount = 10_000, totalUncompressedBytes = 1024)
        }

        val ok = SafeZipValidator.resolveSafeTarget(root, "notes/karma-yoga.md")
        assertThat(ok.canonicalPath).startsWith(root.canonicalPath)
    }
}
