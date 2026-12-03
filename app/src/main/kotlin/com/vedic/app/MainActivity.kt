package com.vedic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.designsystem.isDarkEffective
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.ui.VedicAppShell
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: VedicNavigator

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val shellState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkEffective = shellState.themeConfig.isDarkEffective(systemDark)

            DisposableEffect(darkEffective) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkEffective) {
                        androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        androidx.activity.SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
                onDispose {}
            }

            BackHandler {
                if (!navigator.goBack()) {
                    finish()
                }
            }

            VedicTheme(themeConfig = shellState.themeConfig) {
                VedicAppShell(
                    navigator = navigator,
                    uiState = shellState,
                    onSelectDesignStyle = mainViewModel::selectDesignStyle,
                    onSelectThemePreset = mainViewModel::selectThemePreset,
                    onSelectAppearanceMode = mainViewModel::selectAppearanceMode,
                    onToggleReduceTransparency = mainViewModel::setReduceTransparency,
                )
            }
        }
    }
}
