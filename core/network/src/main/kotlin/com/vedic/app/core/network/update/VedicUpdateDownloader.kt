package com.vedic.app.core.network.update

import com.vedic.app.core.network.UpdaterOkHttpClient
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class VedicUpdateDownloader @Inject constructor(@UpdaterOkHttpClient client: OkHttpClient) {
    private val downloadClient = client.newBuilder().followRedirects(false).build()

    suspend fun download(apk: VedicUpdateApk, destination: File, onProgress: suspend (Long, Long) -> Unit) {
        validateAsset(apk)
        withContext(Dispatchers.IO) {
            var url = apk.url
            repeat(MAX_REDIRECTS + 1) {
                val request = Request.Builder().url(url).header("Accept-Encoding", "identity").build()
                val redirect = downloadResponse(request) { response ->
                    if (response.isRedirect) {
                        val next = response.header("Location")?.let { response.request.url.resolve(it) }?.toString()
                        if (next == null || !VedicUpdateUrlPolicy.isReleaseAssetRedirectUrl(next)) {
                            throw IOException("The update redirected away from GitHub release storage.")
                        }
                        next
                    } else {
                        copyApk(response, apk, destination, onProgress)
                        null
                    }
                } ?: return@withContext
                url = redirect
            }
            throw IOException("Too many update download redirects.")
        }
    }

    private fun validateAsset(apk: VedicUpdateApk) {
        if (!VedicUpdateUrlPolicy.isVedicApkAssetUrl(apk.url, apk.releaseTag, VedicUpdateApk.FILE_NAME)) {
            throw IOException("The update APK URL is invalid.")
        }
        if (apk.sizeBytes !in 0..MAX_APK_BYTES) throw IOException("The update APK is too large.")
        val expectedHash = apk.sha256
        if (expectedHash != null && !SHA256.matches(expectedHash)) throw IOException("Invalid update checksum.")
    }

    private suspend fun <T> downloadResponse(request: Request, consume: suspend (Response) -> T): T = coroutineScope {
        val call = downloadClient.newCall(request)
        val cancellation = launch(Dispatchers.Default, start = CoroutineStart.UNDISPATCHED) {
            try {
                awaitCancellation()
            } finally {
                call.cancel()
            }
        }
        try {
            call.execute().use { consume(it) }
        } finally {
            cancellation.cancel()
        }
    }

    private suspend fun copyApk(
        response: Response,
        apk: VedicUpdateApk,
        destination: File,
        onProgress: suspend (Long, Long) -> Unit,
    ) = coroutineScope {
        if (response.code != 200) throw IOException("The update download failed.")
        val body = response.body
        val responseSize = body.contentLength()
        val total = apk.sizeBytes.takeIf { it > 0 } ?: responseSize
        if (responseSize > MAX_APK_BYTES || (responseSize >= 0 && responseSize != total)) {
            throw IOException("The APK size differs from the release metadata.")
        }
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
        var downloaded = 0L
        var lastProgress = System.nanoTime()
        onProgress(0, total)
        body.byteStream().use { input ->
            destination.outputStream().buffered().use { output ->
                while (true) {
                    ensureActive()
                    val count = input.read(buffer)
                    if (count == -1) break
                    downloaded += count
                    if (downloaded > MAX_APK_BYTES || (total > 0 && downloaded > total)) {
                        throw IOException("The update exceeded its expected size.")
                    }
                    digest.update(buffer, 0, count)
                    output.write(buffer, 0, count)
                    val now = System.nanoTime()
                    if (now - lastProgress >= PROGRESS_INTERVAL_NS) {
                        onProgress(downloaded, total)
                        lastProgress = now
                    }
                }
            }
        }
        if (downloaded == 0L || (total > 0 && downloaded != total)) throw IOException("The update download was incomplete.")
        val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
        if (apk.sha256 != null && !apk.sha256.equals(actualHash, ignoreCase = true)) {
            throw IOException("The APK checksum did not match the release.")
        }
        onProgress(downloaded, total)
    }

    private companion object {
        const val MAX_APK_BYTES = 512L * 1024 * 1024
        const val PROGRESS_INTERVAL_NS = 250_000_000L
        const val MAX_REDIRECTS = 5
        val SHA256 = Regex("[0-9a-fA-F]{64}")
    }
}
