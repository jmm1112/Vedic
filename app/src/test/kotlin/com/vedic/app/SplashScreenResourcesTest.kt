package com.vedic.app

import android.app.Application
import android.content.res.Configuration
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.VectorDrawable
import android.view.ContextThemeWrapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SplashScreenResourcesTest {

    @Test
    @Config(sdk = [28, 34])
    fun lightAndDarkLaunchThemesUseTheVedicEmblem() {
        val app = RuntimeEnvironment.getApplication()
        for (mode in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
            val themed = ContextThemeWrapper(
                app.createConfigurationContext(Configuration().apply { uiMode = mode }),
                R.style.Theme_Vedic_Splash,
            )
            val launch = themed.obtainStyledAttributes(
                intArrayOf(
                    androidx.core.splashscreen.R.attr.windowSplashScreenAnimatedIcon,
                    androidx.core.splashscreen.R.attr.postSplashScreenTheme,
                ),
            )
            try {
                assertEquals(R.style.Theme_Vedic, launch.getResourceId(1, 0))
                val icon = launch.getDrawable(0)
                if (RuntimeEnvironment.getApiLevel() >= 31) {
                    assertTrue(icon is AnimatedVectorDrawable)
                } else {
                    assertTrue(icon is VectorDrawable)
                }
            } finally {
                launch.recycle()
            }
        }
    }
}
