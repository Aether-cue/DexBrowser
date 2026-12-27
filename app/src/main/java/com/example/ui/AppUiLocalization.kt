package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
internal fun localizedUiText(text: String): String {
  val language = LocalConfiguration.current.locales[0]?.language
  if (language != "en") return text
  return EnglishUiTranslations.translate(text)
}
