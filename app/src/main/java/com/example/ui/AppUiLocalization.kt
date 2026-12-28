package com.example.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
internal fun localizedUiText(text: String): String {
  val locales = LocalConfiguration.current.locales
  val language = if (locales.isEmpty) null else locales[0]?.language
  if (language != "en") return text
  return runCatching { EnglishUiTranslations.translate(text) }.getOrDefault(text)
}

internal fun localizeTextForContext(context: Context, text: String): String {
  val locales = context.resources.configuration.locales
  val language = if (locales.isEmpty) null else locales[0]?.language
  if (language != "en") return text
  return runCatching { EnglishUiTranslations.translate(text) }.getOrDefault(text)
}
