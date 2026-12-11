package com.vedic.app.core.network

import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.update.VedicUpdateUrlPolicy
import com.vedic.app.core.security.RedactingLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UpdaterOkHttpClient

class LocalOnlyModeBlockedException(val host: String) :
    IOException("Blocked external AI request to '$host' because Local-Only AI Mode is enabled.")

class InsecureAiTransportException(val url: String) :
    IOException("Blocked insecure cleartext HTTP request to external host '$url'.")

/**
 * Enforces Local-Only AI Mode at the OkHttp transport boundary before any external socket opens.
 * Only loopback / RFC-1918 LAN endpoints (for self-hosted Ollama) pass when Local-Only Mode is active.
 */
class LocalOnlyAiInterceptor(
    private val isLocalOnlyModeEnabled: () -> Boolean,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        val isLocal = NetworkSecurityPolicy.isLocalOrLanHost(url.host)

        if (!url.isHttps && !isLocal) {
            throw InsecureAiTransportException(RedactingLogger.redact(url.toString()))
        }
        if (isLocalOnlyModeEnabled() && !isLocal) {
            throw LocalOnlyModeBlockedException(url.host)
        }
        return chain.proceed(request)
    }
}

/**
 * Sanitizes URL query strings and suppresses sensitive auth headers during HTTP tracing.
 */
class RedactingHttpDiagnosticInterceptor(
    private val sink: (String) -> Unit = {},
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startNs = System.nanoTime()
        val safeUrl = RedactingLogger.redact(request.url.toString())
        val response = chain.proceed(request)
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
        sink("HTTP ${request.method} $safeUrl -> ${response.code} (${elapsedMs}ms)")
        return response
    }
}

sealed class AiClientException(
    val userMessage: String,
    val isRetryable: Boolean = false,
    cause: Throwable? = null,
) : Exception(userMessage, cause) {
    class LocalOnlyPrivacyBlocked(host: String) : AiClientException(
        "External AI call to $host blocked because Local-Only AI Mode is enabled.",
        isRetryable = false,
    )

    class AuthenticationFailed(val statusCode: Int, provider: String) : AiClientException(
        "Authentication failed ($statusCode) for $provider. Check your API key in Provider Settings.",
        isRetryable = false,
    )

    class RateLimited(
        val retryAfterSeconds: Int?,
        detail: String? = null,
    ) : AiClientException(
        detail ?: if (retryAfterSeconds != null) {
            "Provider rate limit reached. Try again in ${retryAfterSeconds}s or switch providers in AI Settings."
        } else {
            "Provider rate limit reached. Wait a moment before retrying or switch providers."
        },
        isRetryable = true,
    )

    class EndpointNotFound(url: String) : AiClientException(
        "Endpoint not found ($url). Verify the base URL and selected model.",
        isRetryable = false,
    )

    class ServerError(val statusCode: Int, detail: String) : AiClientException(
        "Provider returned server error $statusCode: $detail",
        isRetryable = true,
    )

    class ConnectivityError(detail: String, cause: Throwable? = null) : AiClientException(
        "Network connection failed: $detail",
        isRetryable = true,
        cause = cause,
    )
}

object AiNetworkErrors {
    private val retrySecondsRegex = Regex("""(?:retry\s+(?:after|in)\s+(\d+)\s*s|"retry_after"\s*:\s*(\d+))""", RegexOption.IGNORE_CASE)

    fun mapHttpFailure(
        statusCode: Int,
        providerName: String,
        safeUrl: String,
        retryAfterHeader: String? = null,
        responseExcerpt: String? = null,
    ): AiClientException = when (statusCode) {
        401, 403 -> AiClientException.AuthenticationFailed(statusCode, providerName)
        404 -> AiClientException.EndpointNotFound(RedactingLogger.redact(safeUrl))
        402, 429 -> {
            val match = responseExcerpt?.let { retrySecondsRegex.find(it) }
            val parsedSeconds = retryAfterHeader?.toIntOrNull()
                ?: match?.groupValues?.drop(1)?.firstOrNull { it.isNotEmpty() }?.toIntOrNull()
            val detail = if (statusCode == 402) {
                if (parsedSeconds != null) {
                    "$providerName free cooldown active — retry in ${parsedSeconds}s, switch to another free provider (LLM7 / AI Horde), or add an optional key."
                } else {
                    "$providerName free quota cooldown reached — retry shortly, switch to another free provider, or add an optional key."
                }
            } else {
                null
            }
            AiClientException.RateLimited(retryAfterSeconds = parsedSeconds, detail = detail)
        }
        in 500..599 -> AiClientException.ServerError(
            statusCode = statusCode,
            detail = RedactingLogger.redact(responseExcerpt?.take(200).orEmpty()),
        )
        else -> AiClientException.ServerError(
            statusCode = statusCode,
            detail = RedactingLogger.redact(responseExcerpt?.take(200).orEmpty().ifBlank { "HTTP $statusCode" }),
        )
    }

    fun mapThrowable(throwable: Throwable): AiClientException = when (throwable) {
        is AiClientException -> throwable
        is LocalOnlyModeBlockedException -> AiClientException.LocalOnlyPrivacyBlocked(throwable.host)
        is InsecureAiTransportException -> AiClientException.ConnectivityError(throwable.message ?: "Insecure URL blocked", throwable)
        else -> AiClientException.ConnectivityError(
            detail = RedactingLogger.redact(throwable.message ?: throwable.javaClass.simpleName),
            cause = throwable,
        )
    }
}

@Singleton
class LocalOnlyModeFlagHolder(
    settingsStore: VedicSettingsStore,
) {
    private val enabledFlag = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            settingsStore.localOnlyAiMode.collect { enabled ->
                enabledFlag.set(enabled)
            }
        }
    }

    fun isEnabled(): Boolean = enabledFlag.get()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideLocalOnlyFlagHolder(settingsStore: VedicSettingsStore): LocalOnlyModeFlagHolder =
        LocalOnlyModeFlagHolder(settingsStore)

    @Provides
    @Singleton
    fun provideAiOkHttpClient(localOnlyHolder: LocalOnlyModeFlagHolder): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(LocalOnlyAiInterceptor { localOnlyHolder.isEnabled() })
            .addInterceptor(RedactingHttpDiagnosticInterceptor())
            .build()

    @Provides
    @Singleton
    @UpdaterOkHttpClient
    fun provideUpdaterOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (!VedicUpdateUrlPolicy.isTrustedReleaseOrDownloadUrl(url)) {
                    throw IOException("Blocked untrusted updater request host.")
                }
                chain.proceed(chain.request())
            }
            .addInterceptor(RedactingHttpDiagnosticInterceptor())
            .build()
}
