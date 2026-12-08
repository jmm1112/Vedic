package com.vedic.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.ai.AppBrowserAiBridge
import com.vedic.app.core.common.AppLocaleController
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.navigation.ReaderRoute
import com.vedic.app.core.navigation.SettingsUpdateRoute
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.feature.widgets.WidgetNavigationExtras
import com.vedic.app.ui.VedicAnimatedSplashOverlay
import com.vedic.app.ui.VedicAppShell
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var navigator: VedicNavigator

    @Inject
    lateinit var browserAiBridge: AppBrowserAiBridge

    private val mainViewModel: MainViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleController.wrapContextWithSavedLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleDeepLinkIntent(intent)
        }

        setContent {
            val shellState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkEffective = shellState.themeConfig.isDarkEffective(systemDark)
            val lockRequired = shellState.securityConfig.biometricLockEnabled
            var isUnlocked by rememberSaveable { mutableStateOf(false) }
            var showAnimatedSplash by rememberSaveable { mutableStateOf(true) }
            var incognitoFlagSecureActive by remember { mutableStateOf(false) }

            val canAuthenticateWithDevice = remember {
                BiometricManager.from(this).canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                ) == BiometricManager.BIOMETRIC_SUCCESS
            }

            fun authenticateDevicePrompt(
                title: String,
                subtitle: String,
                onSuccess: () -> Unit,
                onFailure: () -> Unit,
            ) {
                if (!canAuthenticateWithDevice) {
                    onSuccess()
                    return
                }
                val executor = ContextCompat.getMainExecutor(this)
                val prompt = BiometricPrompt(
                    this,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            onSuccess()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            onFailure()
                        }
                    },
                )
                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                    )
                    .build()
                prompt.authenticate(info)
            }

            fun triggerUnlockPrompt() {
                authenticateDevicePrompt(
                    title = "Unlock Vedic",
                    subtitle = "Authenticate to access your sacred library and private notes",
                    onSuccess = { isUnlocked = true },
                    onFailure = {},
                )
            }

            LaunchedEffect(shellState.securityConfig.screenCaptureLockEnabled, incognitoFlagSecureActive) {
                if (shellState.securityConfig.screenCaptureLockEnabled || incognitoFlagSecureActive) {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE,
                    )
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            LaunchedEffect(lockRequired) {
                if (lockRequired && !isUnlocked) {
                    triggerUnlockPrompt()
                }
            }

            val amoledEffective = shellState.themeConfig.isAmoledEffective(systemDark)
            DisposableEffect(darkEffective, amoledEffective) {
                window.setBackgroundDrawable(
                    android.graphics.drawable.ColorDrawable(
                        when {
                            amoledEffective -> android.graphics.Color.BLACK
                            darkEffective -> 0xFF140F0C.toInt()
                            else -> 0xFFFCFAF7.toInt()
                        },
                    ),
                )
                enableEdgeToEdge(
                    statusBarStyle = if (darkEffective) {
                        androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        androidx.activity.SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (darkEffective) {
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
                Box(modifier = Modifier.fillMaxSize()) {
                    if (lockRequired && !isUnlocked) {
                        BiometricLockGate(onUnlock = ::triggerUnlockPrompt)
                    } else {
                        VedicAppShell(
                            navigator = navigator,
                            browserAiBridge = browserAiBridge,
                            onAuthenticateDevice = ::authenticateDevicePrompt,
                            onIncognitoSecurityChanged = { protected -> incognitoFlagSecureActive = protected },
                            onSaveWebPageToNote = mainViewModel::saveWebPageToNote,
                            availableStartupUpdate = shellState.availableStartupUpdate,
                            onDismissStartupUpdate = mainViewModel::dismissStartupUpdatePrompt,
                            onSkipStartupUpdate = mainViewModel::skipStartupUpdate,
                        )
                    }

                    VedicAnimatedSplashOverlay(
                        visible = showAnimatedSplash && !(lockRequired && !isUnlocked),
                        animationIntensity = shellState.themeConfig.animationIntensity,
                        onFinished = { showAnimatedSplash = false },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(WidgetNavigationExtras.EXTRA_OPEN_UPDATE_SCREEN, false) == true) {
            navigator.navigateTo(SettingsUpdateRoute)
            return
        }
        val scriptureId = intent?.getStringExtra(WidgetNavigationExtras.EXTRA_SCRIPTURE_ID)
        val passageUrn = intent?.getStringExtra(WidgetNavigationExtras.EXTRA_PASSAGE_URN)
        if (!scriptureId.isNullOrBlank()) {
            navigator.navigateTo(ReaderRoute(scriptureId = scriptureId, passageUrn = passageUrn))
        }
    }
}

@Composable
private fun BiometricLockGate(
    onUnlock: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lock_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = onUnlock) {
                Text(stringResource(R.string.lock_unlock))
            }
        }
    }
}
