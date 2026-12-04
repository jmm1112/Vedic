package com.vedic.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.common.AppLocaleController
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class LocalisationResourcesTest {

    @Test
    @Config(qualifiers = "or")
    fun odiaStringResourcesResolveAuthenticOdiaUiCopy() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertThat(context.getString(R.string.app_name)).isEqualTo("ବୈଦିକ")
        assertThat(context.getString(R.string.nav_home)).isEqualTo("ମୂଳ ପୃଷ୍ଠା")
        assertThat(context.getString(R.string.nav_library)).isEqualTo("ଗ୍ରନ୍ଥାଗାର")
        assertThat(context.getString(R.string.nav_search)).isEqualTo("ଖୋଜନ୍ତୁ")
        assertThat(context.getString(R.string.nav_notes)).isEqualTo("ଟିପ୍ପଣୀ")
    }

    @Test
    @Config(qualifiers = "hi")
    fun hindiStringResourcesResolveAuthenticHindiUiCopy() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertThat(context.getString(R.string.app_name)).isEqualTo("वैदिक")
        assertThat(context.getString(R.string.nav_home)).isEqualTo("मुखपृष्ठ")
        assertThat(context.getString(R.string.nav_library)).isEqualTo("ग्रंथागार")
    }

    @Test
    fun runtimeLocaleWrapperTranslatesStringsWithoutReboot() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val odiaCtx = AppLocaleController.wrapContextWithLocale(base, "or")
        val hindiCtx = AppLocaleController.wrapContextWithLocale(base, "hi")
        val enCtx = AppLocaleController.wrapContextWithLocale(base, "en")

        assertThat(odiaCtx.getString(R.string.nav_home)).isEqualTo("ମୂଳ ପୃଷ୍ଠା")
        assertThat(hindiCtx.getString(R.string.nav_home)).isEqualTo("मुखपृष्ठ")
        assertThat(enCtx.getString(R.string.nav_home)).isEqualTo("Home")
    }
}
