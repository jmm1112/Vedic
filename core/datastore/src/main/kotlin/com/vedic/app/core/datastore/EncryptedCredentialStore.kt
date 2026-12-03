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
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class EncryptedCredentialBundle(
    val apiKeysByProviderId: Map<String, String> = emptyMap(),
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

    suspend fun putApiKey(providerId: String, apiKey: String) {
        val trimmed = apiKey.trim()
        require(providerId.isNotBlank() && trimmed.isNotBlank()) {
            "Provider ID and API key must not be blank."
        }
        dataStore.updateData { current ->
            current.copy(
                apiKeysByProviderId = current.apiKeysByProviderId + (providerId to trimmed),
            )
        }
    }

    suspend fun getApiKey(providerId: String): String? =
        dataStore.data.first().apiKeysByProviderId[providerId]

    suspend fun removeApiKey(providerId: String) {
        dataStore.updateData { current ->
            current.copy(
                apiKeysByProviderId = current.apiKeysByProviderId - providerId,
            )
        }
    }

    suspend fun clearAll() {
        dataStore.updateData { EncryptedCredentialBundle() }
    }
}
