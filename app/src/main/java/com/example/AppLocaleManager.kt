package com.example

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

internal object AppLocaleManager {
  const val LANGUAGE_AUTO = "auto"
  const val LANGUAGE_ENGLISH = "en"
  const val LANGUAGE_SPANISH = "es"

  private const val PREFS_NAME = "dexbrowser_app_language"
  private const val PREF_LANGUAGE = "selection"

  fun savedPreference(context: Context): String = runCatching {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(PREF_LANGUAGE, LANGUAGE_AUTO)
      ?.takeIf { it in setOf(LANGUAGE_AUTO, LANGUAGE_ENGLISH, LANGUAGE_SPANISH) }
      ?: LANGUAGE_AUTO
  }.getOrDefault(LANGUAGE_AUTO)

  fun savePreference(context: Context, preference: String) {
    val supported = preference.takeIf { it in setOf(LANGUAGE_AUTO, LANGUAGE_ENGLISH, LANGUAGE_SPANISH) }
      ?: LANGUAGE_AUTO
    runCatching {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_LANGUAGE, supported)
        .commit()
    }
  }

  fun resolveLanguage(base: Context, preference: String): String = when (preference) {
    LANGUAGE_ENGLISH -> LANGUAGE_ENGLISH
    LANGUAGE_SPANISH -> LANGUAGE_SPANISH
    else -> {
      val locales = base.resources.configuration.locales
      val configLang = if (locales.isEmpty) null else locales[0]?.language
      (configLang ?: Locale.getDefault().language)
        .takeIf { it == LANGUAGE_SPANISH || it == LANGUAGE_ENGLISH }
        ?: LANGUAGE_ENGLISH
    }
  }

  fun buildLocaleOverrideConfiguration(
    base: Context,
    preference: String = savedPreference(base),
  ): Configuration {
    val requestedLanguage = resolveLanguage(base, preference)
    val locale = Locale.forLanguageTag(requestedLanguage)
    Locale.setDefault(locale)
    return Configuration().apply {
      fontScale = 0f
      setLocale(locale)
      setLayoutDirection(locale)
    }
  }
}
