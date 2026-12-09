package com.vedic.app.core.datastore

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.tink.AeadSerializer
import com.vedic.app.core.security.TinkAeadProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class VerifiedProviderStamp(
    val normalizedBaseUrl: String,
    val keySha256: String,
)

@Serializable
data class EncryptedCredentialBundle(
    val apiKeysByProviderId: Map<String, String> = emptyMap(),
    val verifiedStampsByProviderId: Map<String, VerifiedProviderStamp> = emptyMap(),
)

private object CredentialBundleSerializer : Serializer<EncryptedCredentialBundle> {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val defaultValue: EncryptedCredentialBundle = EncryptedCredentialBundle()

    override suspend fun readFrom(input: InputStream): EncryptedCredentialBundle {
        return try {
            val bytes = input.readBytes()
            if (bytes.isEmpty()) return defaultValue
            json.decodeFromString(bytes.decodeToString())
        } catch (ex: Exception) {
            throw CorruptionException("Unable to read encrypted AI credential store.", ex)
        }
    }

    override suspend fun writeTo(t: EncryptedCredentialBundle, output: OutputStream) {
        output.write(json.encodeToString(t).encodeToByteArray())
    }
}

/**
 * Hardware-backed Tink AEAD encrypted DataStore holding user-supplied AI provider keys.
 * Keys are never written in plaintext, never exported in backups, and never logged.
 */
@Singleton
class EncryptedCredentialStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val aeadProvider: TinkAeadProvider,
) {
    private val dataStore: DataStore<EncryptedCredentialBundle> by lazy {
        DataStoreFactory.create(
            serializer = AeadSerializer(
                aead = aeadProvider.secretAead,
                wrappedSerializer = CredentialBundleSerializer,
            ),
            produceFile = { File(context.filesDir, "vedic_ai_credentials.pb.enc") },
        )
    }

    fun observeConfiguredProviderIds(): Flow<Set<String>> =
        dataStore.data.map { it.apiKeysByProviderId.keys }

    /**
     * Emits provider IDs mapped to the normalized base URL that was verified against the
     * currently stored API key (whose SHA-256 digest still matches the encrypted vault).
     */
    fun observeVerifiedBaseUrlsByProviderId(): Flow<Map<String, String>> =
        dataStore.data.map { bundle ->
            buildMap {
                bundle.verifiedStampsByProviderId.forEach { (providerId, stamp) ->
                    val storedKey = bundle.apiKeysByProviderId[providerId] ?: return@forEach
                    if (sha256Hex(storedKey) == stamp.keySha256) {
                        put(providerId, stamp.normalizedBaseUrl)
                    }
                }
            }
        }

    suspend fun putApiKey(providerId: String, apiKey: String) {
        val trimmed = apiKey.trim()
        require(providerId.isNotBlank() && trimmed.isNotBlank()) {
            "Provider ID and API key must not be blank."
        }
        val incomingHash = sha256Hex(trimmed)
        dataStore.updateData { current ->
            val existingStamp = current.verifiedStampsByProviderId[providerId]
            val keepStamp = existingStamp != null && existingStamp.keySha256 == incomingHash
            current.copy(
                apiKeysByProviderId = current.apiKeysByProviderId + (providerId to trimmed),
                verifiedStampsByProviderId = if (keepStamp) {
                    current.verifiedStampsByProviderId
                } else {
                    current.verifiedStampsByProviderId - providerId
                },
            )
        }
    }

    suspend fun markProviderVerified(
        providerId: String,
        normalizedBaseUrl: String,
        apiKey: String?,
    ) {
        val normalizedUrl = normalizedBaseUrl.trim().trimEnd('/').lowercase(Locale.ROOT)
        dataStore.updateData { current ->
            val effectiveKey = apiKey?.trim()?.takeIf { it.isNotEmpty() }
                ?: current.apiKeysByProviderId[providerId]
                ?: return@updateData current
            val nextKeys = current.apiKeysByProviderId + (providerId to effectiveKey)
            val stamp = VerifiedProviderStamp(
                normalizedBaseUrl = normalizedUrl,
                keySha256 = sha256Hex(effectiveKey),
            )
            current.copy(
                apiKeysByProviderId = nextKeys,
                verifiedStampsByProviderId = current.verifiedStampsByProviderId + (providerId to stamp),
            )
        }
    }

    suspend fun invalidateVerification(providerId: String) {
        dataStore.updateData { current ->
            current.copy(
                verifiedStampsByProviderId = current.verifiedStampsByProviderId - providerId,
            )
        }
    }

    suspend fun getApiKey(providerId: String): String? =
        dataStore.data.first().apiKeysByProviderId[providerId]

    suspend fun removeApiKey(providerId: String) {
        dataStore.updateData { current ->
            current.copy(
                apiKeysByProviderId = current.apiKeysByProviderId - providerId,
                verifiedStampsByProviderId = current.verifiedStampsByProviderId - providerId,
            )
        }
    }

    suspend fun clearAll() {
        dataStore.updateData { EncryptedCredentialBundle() }
    }

    private fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
