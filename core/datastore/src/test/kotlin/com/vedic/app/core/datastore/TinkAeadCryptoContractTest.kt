package com.vedic.app.core.datastore

import com.google.common.truth.Truth.assertThat
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import org.junit.Before
import org.junit.Test

class TinkAeadCryptoContractTest {

    private lateinit var aead: Aead

    @Before
    fun setup() {
        AeadConfig.register()
        val handle = KeysetHandle.newBuilder()
            .addEntry(
                KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                    .withRandomId()
                    .makePrimary(),
            )
            .build()
        aead = handle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    @Test
    fun aesGcmRoundTripProtectsApiKeyPayload() {
        val secret = "sk-test-1234567890abcdef".encodeToByteArray()
        val ad = "openai".encodeToByteArray()
        val ciphertext = aead.encrypt(secret, ad)
        assertThat(ciphertext).isNotEqualTo(secret)
        val decrypted = aead.decrypt(ciphertext, ad)
        assertThat(decrypted.decodeToString()).isEqualTo("sk-test-1234567890abcdef")
    }
}
