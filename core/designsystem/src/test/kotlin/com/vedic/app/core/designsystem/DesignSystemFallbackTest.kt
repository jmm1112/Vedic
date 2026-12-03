package com.vedic.app.core.designsystem

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.DesignStyle
import org.junit.Test

class DesignSystemFallbackTest {

    @Test
    fun reducedTransparencyAlwaysFallsBackToMaterialExpressive() {
        assertThat(
            resolveEffectiveDesignStyle(
                requested = DesignStyle.LIQUID_GLASS,
                reduceTransparency = true,
                sdkInt = Build.VERSION_CODES.TIRAMISU,
            ),
        ).isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)
    }

    @Test
    fun liquidGlassDegradesGracefullyOnOlderAndroidApis() {
        assertThat(
            resolveEffectiveDesignStyle(
                requested = DesignStyle.LIQUID_GLASS,
                reduceTransparency = false,
                sdkInt = Build.VERSION_CODES.TIRAMISU,
            ),
        ).isEqualTo(DesignStyle.LIQUID_GLASS)

        assertThat(
            resolveEffectiveDesignStyle(
                requested = DesignStyle.LIQUID_GLASS,
                reduceTransparency = false,
                sdkInt = Build.VERSION_CODES.S,
            ),
        ).isEqualTo(DesignStyle.FROSTED_GLASS)

        assertThat(
            resolveEffectiveDesignStyle(
                requested = DesignStyle.LIQUID_GLASS,
                reduceTransparency = false,
                sdkInt = Build.VERSION_CODES.O,
            ),
        ).isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)
    }
}
