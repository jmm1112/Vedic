package com.vedic.app.core.network.update

import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class VedicUpdateDownloaderTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val url = "https://github.com/jmm1112/Vedic/releases/download/v0.0.4/vedic-fdroid-release.apk"
    private val asset = VedicUpdateApk(
        releaseTag = "v0.0.4",
        url = url,
        sizeBytes = 3,
        sha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
    )

    @Test
    fun downloadsFromGitHubStorageAndReportsVerifiedBytes() = runBlocking {
        val storage = "https://release-assets.githubusercontent.com/asset?signature=test"
        val requests = mutableListOf<String>()
        val downloader = downloader { request ->
            requests += request.url.toString()
            if (requests.size == 1) response(request, 302).header("Location", storage).build()
            else response(request, 200, "abc").build()
        }
        val progress = mutableListOf<Pair<Long, Long>>()
        val file = temp.newFile()

        downloader.download(asset, file) { bytes, total -> progress += bytes to total }

        assertThat(requests).containsExactly(url, storage).inOrder()
        assertThat(file.readText()).isEqualTo("abc")
        assertThat(progress).containsExactly(0L to 3L, 3L to 3L).inOrder()
    }

    @Test
    fun rejectsAnUntrustedRedirectBeforeRequestingItsTarget(): Unit = runBlocking {
        val requests = mutableListOf<String>()
        val downloader = downloader { request ->
            requests += request.url.toString()
            response(request, 302).header("Location", "https://example.com/update.apk").build()
        }
        val problem = runCatching { downloader.download(asset, temp.newFile()) { _, _ -> } }.exceptionOrNull()

        assertThat(problem).isInstanceOf(IOException::class.java)
        assertThat(requests).containsExactly(url)
    }

    @Test
    fun rejectsTruncatedAndWrongHashDownloads() = runBlocking {
        listOf("ab", "bad").forEach { content ->
            val downloader = downloader { request -> response(request, 200, content).build() }
            val problem = runCatching { downloader.download(asset, temp.newFile()) { _, _ -> } }.exceptionOrNull()
            assertThat(problem).isInstanceOf(IOException::class.java)
        }
    }

    private fun downloader(respond: (Request) -> Response): VedicUpdateDownloader {
        val client = OkHttpClient.Builder().addInterceptor { respond(it.request()) }.build()
        return VedicUpdateDownloader(client)
    }

    private fun response(request: Request, status: Int, body: String = "") = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(status)
        .message("Test response")
        .body(body.toResponseBody())
}
