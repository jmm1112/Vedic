package com.vedic.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NotoDevanagariSans = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold),
)

val NotoDevanagariSerif = FontFamily(
    Font(R.font.noto_serif_devanagari, FontWeight.Normal),
    Font(R.font.noto_serif_devanagari, FontWeight.Medium),
    Font(R.font.noto_serif_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_serif_devanagari, FontWeight.Bold),
)

val NotoOriyaSans = FontFamily(
    Font(R.font.noto_sans_oriya, FontWeight.Normal),
    Font(R.font.noto_sans_oriya, FontWeight.Medium),
    Font(R.font.noto_sans_oriya, FontWeight.SemiBold),
    Font(R.font.noto_sans_oriya, FontWeight.Bold),
)

val NotoOriyaSerif = FontFamily(
    Font(R.font.noto_serif_oriya, FontWeight.Normal),
    Font(R.font.noto_serif_oriya, FontWeight.Medium),
    Font(R.font.noto_serif_oriya, FontWeight.SemiBold),
    Font(R.font.noto_serif_oriya, FontWeight.Bold),
)

val VedicTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 27.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

object VedicScriptFonts {
    val DevanagariSerif: FontFamily = NotoDevanagariSerif
    val DevanagariSans: FontFamily = NotoDevanagariSans
    val OdiaSerif: FontFamily = NotoOriyaSerif
    val OdiaSans: FontFamily = NotoOriyaSans

    fun sanskritFamily(useSerif: Boolean): FontFamily =
        if (useSerif) NotoDevanagariSerif else NotoDevanagariSans

    fun odiaFamily(useSerif: Boolean): FontFamily =
        if (useSerif) NotoOriyaSerif else NotoOriyaSans

    fun forScript(scriptCode: String, useSerif: Boolean): FontFamily =
        when (scriptCode.lowercase()) {
            "orya", "or", "odia", "oriya" -> odiaFamily(useSerif)
            "deva", "sa", "hi", "awa" -> sanskritFamily(useSerif)
            else -> if (useSerif) FontFamily.Serif else FontFamily.SansSerif
        }
}
