package com.vedic.app.feature.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.vedic.app.core.model.VedicAppIcon
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

interface AppIconManager {
    fun applyAppIcon(icon: VedicAppIcon)
    fun currentEnabledIcon(): VedicAppIcon
}

@Singleton
class AndroidAppIconManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AppIconManager {

    override fun applyAppIcon(icon: VedicAppIcon) {
        val pm = context.packageManager
        val targetComponent = ComponentName(context.packageName, icon.aliasClassName)

        // Enable the new launcher alias before disabling previous aliases so launchers
        // never transiently lose a valid entry point.
        pm.setComponentEnabledSetting(
            targetComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )

        VedicAppIcon.entries.forEach { candidate ->
            if (candidate != icon) {
                val component = ComponentName(context.packageName, candidate.aliasClassName)
                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    override fun currentEnabledIcon(): VedicAppIcon {
        val pm = context.packageManager
        return VedicAppIcon.entries.firstOrNull { candidate ->
            val component = ComponentName(context.packageName, candidate.aliasClassName)
            when (pm.getComponentEnabledSetting(component)) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> candidate == VedicAppIcon.MINIMAL_VEDIC
                else -> false
            }
        } ?: VedicAppIcon.MINIMAL_VEDIC
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {

    @Binds
    abstract fun bindAppIconManager(impl: AndroidAppIconManager): AppIconManager
}
