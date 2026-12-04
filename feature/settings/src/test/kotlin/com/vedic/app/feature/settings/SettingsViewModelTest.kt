package com.vedic.app.feature.settings

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.VedicAppIcon
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updatingDesignStylePaletteIconAndSecurityPersistsCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
        val store = VedicSettingsStore(context)
        val iconManager = AndroidAppIconManager(context)
        val widgetCoordinator = WidgetAndReminderCoordinator(context)
        val vm = SettingsViewModel(store, iconManager, widgetCoordinator)

        vm.selectDesignStyle(DesignStyle.LIQUID_GLASS)
        vm.selectAppearanceMode(AppearanceMode.AMOLED_BLACK)
        assertThat(vm.setCustomSeedHex("#3B82F6")).isTrue()
        assertThat(vm.setCustomSeedHex("invalid")).isFalse()
        vm.setAnimationIntensity(AnimationIntensity.REDUCED)
        vm.setLocalOnlyAiMode(true)
        vm.setDailyVerseReminderEnabled(true)
        vm.setScreenCaptureLockEnabled(true)
        vm.selectAppIcon(VedicAppIcon.LOTUS_GEOMETRY)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val theme = withTimeout(5_000) {
            store.themeConfig.first {
                it.designStyle == DesignStyle.LIQUID_GLASS &&
                    it.appearanceMode == AppearanceMode.AMOLED_BLACK &&
                    it.themePreset == ThemePreset.CUSTOM &&
                    it.customSeedArgb == 0xFF3B82F6L &&
                    it.animationIntensity == AnimationIntensity.REDUCED &&
                    it.selectedAppIcon == VedicAppIcon.LOTUS_GEOMETRY
            }
        }
        val security = withTimeout(5_000) {
            store.securityConfig.first { it.screenCaptureLockEnabled }
        }
        val localAi = withTimeout(5_000) {
            store.localOnlyAiMode.first { it }
        }
        val dailyReminder = withTimeout(5_000) {
            store.dailyVerseReminderEnabled.first { it }
        }

        assertThat(theme.selectedAppIcon).isEqualTo(VedicAppIcon.LOTUS_GEOMETRY)
        assertThat(iconManager.currentEnabledIcon()).isEqualTo(VedicAppIcon.LOTUS_GEOMETRY)
        assertThat(security.screenCaptureLockEnabled).isTrue()
        assertThat(localAi).isTrue()
        assertThat(dailyReminder).isTrue()
    }
}
