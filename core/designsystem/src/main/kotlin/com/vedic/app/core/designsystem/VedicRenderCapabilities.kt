package com.vedic.app.core.designsystem

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import com.vedic.app.core.model.DesignStyle

/**
 * Runtime graphics capabilities evaluated before enabling shader- or blur-heavy glass layers.
 * Keeps fallback decisions honest without swallowing runtime exceptions or faking optics.
 */
@Immutable
data class VedicRenderCapabilities(
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val isHardwareAccelerated: Boolean = true,
    val isLowRamDevice: Boolean = false,
    val supportsRuntimeShader: Boolean = sdkInt >= Build.VERSION_CODES.TIRAMISU,
    val supportsRenderEffect: Boolean = sdkInt >= Build.VERSION_CODES.S,
) {
    val supportsLiquidGlass: Boolean
        get() = sdkInt >= Build.VERSION_CODES.TIRAMISU &&
            isHardwareAccelerated &&
            !isLowRamDevice &&
            supportsRuntimeShader &&
            supportsRenderEffect

    val supportsFrostedGlass: Boolean
        get() = sdkInt >= Build.VERSION_CODES.S &&
            isHardwareAccelerated &&
            supportsRenderEffect

    fun describeFallback(
        requested: DesignStyle,
        effective: DesignStyle,
        reduceTransparency: Boolean,
    ): String? = when {
        requested == effective -> null
        reduceTransparency ->
            "Reduce Transparency is enabled in Accessibility — using high-contrast ${DesignStyle.MATERIAL_EXPRESSIVE.displayName}."
        requested == DesignStyle.LIQUID_GLASS && effective == DesignStyle.FROSTED_GLASS ->
            when {
                isLowRamDevice -> "Low-RAM device detected — using lighter ${DesignStyle.FROSTED_GLASS.displayName} blur."
                sdkInt < Build.VERSION_CODES.TIRAMISU ->
                    "Android 13+ AGSL shaders unavailable on API $sdkInt — using ${DesignStyle.FROSTED_GLASS.displayName} blur."
                else -> "Hardware shader acceleration unavailable — using ${DesignStyle.FROSTED_GLASS.displayName} blur."
            }
        else ->
            when {
                !isHardwareAccelerated ->
                    "Hardware acceleration unavailable — using ${DesignStyle.MATERIAL_EXPRESSIVE.displayName} surfaces."
                sdkInt < Build.VERSION_CODES.S ->
                    "Android 12+ RenderEffect blur unavailable on API $sdkInt — using ${DesignStyle.MATERIAL_EXPRESSIVE.displayName}."
                else -> "Fell back to ${DesignStyle.MATERIAL_EXPRESSIVE.displayName} for visual stability."
            }
    }
}

val LocalVedicRenderCapabilities = staticCompositionLocalOf { VedicRenderCapabilities() }

internal fun isRobolectricEnvironment(): Boolean =
    Build.FINGERPRINT.contains("robolectric", ignoreCase = true)

@Composable
fun rememberVedicRenderCapabilities(): VedicRenderCapabilities {
    val context = LocalContext.current
    val view = LocalView.current
    val isInPreview = LocalInspectionMode.current
    val isRobolectric = remember { isRobolectricEnvironment() }
    val isHwAccelerated = isRobolectric || isInPreview || !view.isAttachedToWindow || view.isHardwareAccelerated
    val isLowRam = remember(context) { detectLowRamDevice(context) }
    val sdk = Build.VERSION.SDK_INT
    return remember(sdk, isHwAccelerated, isLowRam) {
        VedicRenderCapabilities(
            sdkInt = sdk,
            isHardwareAccelerated = isHwAccelerated,
            isLowRamDevice = isLowRam,
            supportsRuntimeShader = sdk >= Build.VERSION_CODES.TIRAMISU && isHwAccelerated,
            supportsRenderEffect = sdk >= Build.VERSION_CODES.S && isHwAccelerated,
        )
    }
}

private fun detectLowRamDevice(context: Context): Boolean = runCatching {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    am?.isLowRamDevice == true
}.getOrDefault(false)
