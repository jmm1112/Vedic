package com.vedic.app.feature.settings

import android.content.pm.PackageInfo
import android.content.pm.Signature
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
@Suppress("DEPRECATION")
class VedicUpdateInstallerTest {
    @Test
    fun acceptsOnlyANewerVedicApkWithTheSameSignatureAndReleaseTag() {
        val installed = apk(version = 3)

        VedicUpdateInstaller.validatePackage(apk(version = 4), installed, "v0.0.4")

        val invalid = listOf(
            apk(version = 4).apply { packageName = "com.example.other" },
            apk(version = 3),
            apk(version = 5),
            apk(version = 4).apply { signatures = arrayOf(Signature(byteArrayOf(2))) },
            apk(version = 4).apply { signatures = emptyArray() },
        )
        invalid.forEach { candidate ->
            val result = runCatching { VedicUpdateInstaller.validatePackage(candidate, installed, "v0.0.4") }
            assertThat(result.exceptionOrNull()).isInstanceOf(IOException::class.java)
        }
    }

    private fun apk(version: Int) = PackageInfo().apply {
        packageName = "com.vedic.app"
        versionCode = version
        versionName = "0.0.$version"
        signatures = arrayOf(Signature(byteArrayOf(1)))
    }
}
