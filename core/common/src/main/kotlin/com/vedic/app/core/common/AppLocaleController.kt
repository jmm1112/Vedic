package com.vedic.app.core.common

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object AppLocaleController {

    private const val PREF_FILE = "vedic_sync_locale"
    private const val KEY_UI_LOCALE = "ui_locale_code"

    fun applyUiLocale(context: Context, rawCode: String) {
        val code = normalizeCode(rawCode)
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_UI_LOCALE, code)
            .apply()

        val locale = Locale.forLanguageTag(code)
        Locale.setDefault(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(code)
        }
    }

    fun getSavedUiLocale(context: Context): String =
        normalizeCode(
            context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                .getString(KEY_UI_LOCALE, "en") ?: "en",
        )

    fun wrapContextWithSavedLocale(base: Context): Context {
        val code = getSavedUiLocale(base)
        return wrapContextWithLocale(base, code)
    }

    fun wrapContextWithLocale(base: Context, rawCode: String): Context {
        val code = normalizeCode(rawCode)
        val locale = Locale.forLanguageTag(code)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    private fun normalizeCode(raw: String): String = when (raw.lowercase(Locale.ROOT).trim()) {
        "or", "od", "ori", "odia" -> "or"
        "hi", "hin", "hindi" -> "hi"
        else -> "en"
    }
}
