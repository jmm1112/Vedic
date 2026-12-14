package com.vedic.app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.app.KeyguardManager
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.common.AppLocaleController
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.navigation.InAppBrowserRoute
import com.vedic.app.core.navigation.ReaderRoute
import com.vedic.app.core.navigation.SettingsUpdateRoute
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.feature.researchbrowser.integration.EddyRuntimeHost
import com.vedic.app.feature.widgets.WidgetNavigationExtras
import com.vedic.app.ui.VedicAppShell
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var navigator: VedicNavigator

    private val mainViewModel: MainViewModel by viewModels()

    private var browserFullscreenVideoActive = false

    private var pendingCredentialSuccess: (() -> Unit)? = null
    private var pendingCredentialFailure: (() -> Unit)? = null

    private val confirmDeviceCredentialLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val onSuccess = pendingCredentialSuccess
        val onFailure = pendingCredentialFailure
        pendingCredentialSuccess = null
        pendingCredentialFailure = null
        if (result.resultCode == RESULT_OK) {
            onSuccess?.invoke()
        } else {
            onFailure?.invoke()
        }
    }

    private fun hasSystemDeviceLock(): Boolean {
        val km = getSystemService(KeyguardManager::class.java)
        if (km?.isDeviceSecure == true) return true
        val bm = BiometricManager.from(this)
        val authenticators = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
        return bm.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun isBiometricHardwareFallbackError(errorCode: Int): Boolean =
        errorCode == BiometricPrompt.ERROR_HW_NOT_PRESENT ||
            errorCode == BiometricPrompt.ERROR_HW_UNAVAILABLE ||
            errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS ||
            errorCode == BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL

    private fun launchKeyguardConfirm(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailure: () -> Unit,
    ): Boolean {
        val km = getSystemService(KeyguardManager::class.java) ?: return false
        if (!km.isDeviceSecure) return false
        @Suppress("DEPRECATION")
        val confirmIntent = km.createConfirmDeviceCredentialIntent(title, subtitle) ?: return false
        pendingCredentialSuccess = onSuccess
        pendingCredentialFailure = onFailure
        return runCatching {
            confirmDeviceCredentialLauncher.launch(confirmIntent)
            true
        }.getOrElse {
            pendingCredentialSuccess = null
            pendingCredentialFailure = null
            false
        }
    }

    private fun authenticateDevicePrompt(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailure: () -> Unit,
    ) {
        val bm = BiometricManager.from(this)
        val isApi30Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val canUsePrompt = if (isApi30Plus) {
            bm.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            ) == BiometricManager.BIOMETRIC_SUCCESS
        } else {
            val kmSecure = getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true
            kmSecure && bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
        }
        if (!canUsePrompt) {
            if (!launchKeyguardConfirm(title, subtitle, onSuccess, onFailure)) {
                onFailure()
            }
            return
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (isBiometricHardwareFallbackError(errorCode) &&
                        launchKeyguardConfirm(title, subtitle, onSuccess, onFailure)
                    ) {
                        return
                    }
                    onFailure()
                }
            },
        )
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
        if (isApi30Plus) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        }
        runCatching { prompt.authenticate(builder.build()) }
            .onFailure {
                if (!launchKeyguardConfirm(title, subtitle, onSuccess, onFailure)) {
                    onFailure()
                }
            }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleController.wrapContextWithSavedLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        EddyRuntimeHost.hostActivityClassName = MainActivity::class.java.name
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            configureSplashExit(splashScreen)
            handleDeepLinkIntent(intent)
        }

        setContent {
            val shellState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkEffective = shellState.themeConfig.isDarkEffective(systemDark)
            val lockRequired = shellState.securityConfig.biometricLockEnabled
            var isUnlocked by rememberSaveable { mutableStateOf(false) }
            var incognitoFlagSecureActive by remember { mutableStateOf(false) }

            fun triggerUnlockPrompt() {
                if (!hasSystemDeviceLock()) {
                    isUnlocked = true
                    return
                }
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
                if (lockRequired && !isUnlocked) {
                    BiometricLockGate(onUnlock = ::triggerUnlockPrompt)
                } else {
                    VedicAppShell(
                        navigator = navigator,
                        onIncognitoSecurityChanged = { protected -> incognitoFlagSecureActive = protected },
                        onFullscreenVideoActiveChanged = { active -> browserFullscreenVideoActive = active },
                        availableStartupUpdate = shellState.availableStartupUpdate,
                        onDismissStartupUpdate = mainViewModel::dismissStartupUpdatePrompt,
                        onSkipStartupUpdate = mainViewModel::skipStartupUpdate,
                    )
                }
            }
        }
    }

    private fun configureSplashExit(splashScreen: SplashScreen) {
        splashScreen.setOnExitAnimationListener { provider ->
            val state = mainViewModel.uiState.value
            val intensity = state.themeConfig.animationIntensity
            if (!ValueAnimator.areAnimatorsEnabled() ||
                intensity == AnimationIntensity.REDUCED ||
                state.securityConfig.biometricLockEnabled
            ) {
                provider.remove()
                return@setOnExitAnimationListener
            }
            ObjectAnimator.ofPropertyValuesHolder(
                provider.view,
                PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f),
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.04f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.04f),
            ).apply {
                duration = if (intensity == AnimationIntensity.SUBTLE) 160L else 220L
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        provider.remove()
                    }
                })
                start()
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (browserFullscreenVideoActive) {
            runCatching {
                enterPictureInPictureMode(
                    PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(16, 9))
                        .build(),
                )
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        EddyRuntimeHost.onTrimMemory(level)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        if (intent?.action == EddyRuntimeHost.ACTION_OPEN_BROWSER_DOWNLOADS) {
            navigator.navigateTo(InAppBrowserRoute(url = "", openDownloads = true))
            return
        }
        val browserUrl = intent?.getStringExtra(EddyRuntimeHost.EXTRA_OPEN_BROWSER_URL)
        if (!browserUrl.isNullOrBlank()) {
            navigator.navigateTo(InAppBrowserRoute(url = browserUrl))
            return
        }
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
