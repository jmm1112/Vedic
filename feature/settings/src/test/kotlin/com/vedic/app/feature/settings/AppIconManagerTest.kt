package com.vedic.app.feature.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.VedicAppIcon
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppIconManagerTest {

    @Test
    fun switchingAppIconEnablesTargetAliasAndDisablesAllOthers() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AndroidAppIconManager(context)

        manager.applyAppIcon(VedicAppIcon.AMOLED)

        val pm = context.packageManager
        VedicAppIcon.entries.forEach { icon ->
            val component = ComponentName(context.packageName, icon.aliasClassName)
            val state = pm.getComponentEnabledSetting(component)
            if (icon == VedicAppIcon.AMOLED) {
                assertThat(state).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
            } else {
                assertThat(state).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
            }
        }
        assertThat(manager.currentEnabledIcon()).isEqualTo(VedicAppIcon.AMOLED)
    }
}
