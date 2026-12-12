package com.vedic.app.feature.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.vedic.app.core.network.update.VedicSemanticVersion
import java.io.File
import java.io.IOException
import java.util.UUID

internal object VedicUpdateInstaller {
    fun directory(context: Context) = File(context.cacheDir, "app-updates")

    fun apkFile(context: Context, id: UUID) = File(directory(context), "$id.apk")

    fun verify(context: Context, apk: File, releaseTag: String) {
        val manager = context.packageManager
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val candidate = manager.getPackageArchiveInfo(apk.path, flags)
            ?: throw IOException("The downloaded file is not a valid APK.")
        val installed = manager.getPackageInfo(context.packageName, flags)
        validatePackage(candidate, installed, releaseTag)
    }

    internal fun validatePackage(candidate: PackageInfo, installed: PackageInfo, releaseTag: String) {
        if (candidate.packageName != installed.packageName) throw IOException("The APK is for a different app.")
        if (PackageInfoCompat.getLongVersionCode(candidate) <= PackageInfoCompat.getLongVersionCode(installed) ||
            VedicSemanticVersion.normalizeDisplayVersion(candidate.versionName.orEmpty()) !=
            VedicSemanticVersion.normalizeDisplayVersion(releaseTag)
        ) {
            throw IOException("The APK does not match the selected newer Vedic release.")
        }
        val installedSigners = installed.currentSigners()
        if (installedSigners.isEmpty() || installedSigners != candidate.currentSigners()) {
            throw IOException("This APK uses a different signing key. Update Vedic through its original distribution source.")
        }
    }

    fun permissionIntent(context: Context) = Intent(
        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.fromParts("package", context.packageName, null),
    )

    @Suppress("DEPRECATION")
    fun installIntent(context: Context, apk: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        return Intent(Intent.ACTION_INSTALL_PACKAGE)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.currentSigners(): Set<Signature> =
        (if (Build.VERSION.SDK_INT >= 28) signingInfo?.apkContentsSigners else signatures).orEmpty().toSet()
}
