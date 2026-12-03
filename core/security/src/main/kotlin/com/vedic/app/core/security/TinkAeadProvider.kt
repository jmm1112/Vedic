package com.vedic.app.core.security

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides Android Keystore-wrapped Tink AEAD primitives (AES-256-GCM) for protecting
 * API keys, local bearer tokens, and sensitive user security metadata.
 *
 * Replaces deprecated `androidx.security:security-crypto`.
 */
@Singleton
class TinkAeadProvider @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    val secretAead: Aead by lazy {
        AeadConfig.register()
        createAead()
    }

    fun encrypt(plaintext: ByteArray, associatedData: ByteArray = EMPTY_AD): ByteArray =
        secretAead.encrypt(plaintext, associatedData)

    fun decrypt(ciphertext: ByteArray, associatedData: ByteArray = EMPTY_AD): ByteArray =
        secretAead.decrypt(ciphertext, associatedData)

    private fun createAead(): Aead {
        return try {
            val keysetHandle = AndroidKeysetManager.Builder()
                .withSharedPref(context, KEYSET_PREF_NAME, KEYSET_PREF_KEY)
                .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM))
                .withMasterKeyUri(MASTER_KEY_URI)
                .build()
                .keysetHandle
            keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        } catch (ex: GeneralSecurityException) {
            throw SecurityException("Failed to initialize Keystore-backed Tink AEAD keyset.", ex)
        }
    }

    companion object {
        private const val KEYSET_PREF_NAME = "vedic_tink_keyset_prefs"
        private const val KEYSET_PREF_KEY = "vedic_master_keyset"
        private const val MASTER_KEY_URI = "android-keystore://vedic_master_key_v1"
        private val EMPTY_AD = ByteArray(0)
    }
}
