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

  fun savedPreference(context: Context): String =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(PREF_LANGUAGE, LANGUAGE_AUTO)
      ?.takeIf { it in setOf(LANGUAGE_AUTO, LANGUAGE_ENGLISH, LANGUAGE_SPANISH) }
      ?: LANGUAGE_AUTO

  fun savePreference(context: Context, preference: String) {
    val supported = preference.takeIf { it in setOf(LANGUAGE_AUTO, LANGUAGE_ENGLISH, LANGUAGE_SPANISH) }
      ?: LANGUAGE_AUTO
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(PREF_LANGUAGE, supported)
      .commit()
  }

  fun wrap(base: Context, preference: String): Context {
    val requestedLanguage = when (preference) {
      LANGUAGE_ENGLISH -> LANGUAGE_ENGLISH
      LANGUAGE_SPANISH -> LANGUAGE_SPANISH
      else -> base.resources.configuration.locales[0]?.language
        ?.takeIf { it == LANGUAGE_SPANISH || it == LANGUAGE_ENGLISH }
        ?: LANGUAGE_ENGLISH
    }
    val locale = Locale.forLanguageTag(requestedLanguage)
    Locale.setDefault(locale)
    val configuration = Configuration(base.resources.configuration).apply {
      setLocale(locale)
      setLayoutDirection(locale)
    }
    return base.createConfigurationContext(configuration)
  }
}
