package com.vedic.app

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ApplicationContractTest {
    @Test
    fun appPackageMatchesIdentity() {
        assertThat(BuildConfig.APPLICATION_ID).startsWith("com.vedic.app")
    }
}
