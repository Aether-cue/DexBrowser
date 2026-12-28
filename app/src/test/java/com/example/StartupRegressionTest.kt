package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.ui.EnglishUiTranslations
import com.example.ui.translate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupRegressionTest {

  @Test
  fun `app locale manager builds minimal override configuration for normal and empty locales`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val autoConfig = AppLocaleManager.buildLocaleOverrideConfiguration(ctx, AppLocaleManager.LANGUAGE_AUTO)
    assertTrue(!autoConfig.locales.isEmpty)
    assertEquals(0f, autoConfig.fontScale, 0f)

    val enConfig = AppLocaleManager.buildLocaleOverrideConfiguration(ctx, AppLocaleManager.LANGUAGE_ENGLISH)
    assertEquals("en", enConfig.locales[0].language)
    assertEquals(0f, enConfig.fontScale, 0f)

    val esConfig = AppLocaleManager.buildLocaleOverrideConfiguration(ctx, AppLocaleManager.LANGUAGE_SPANISH)
    assertEquals("es", esConfig.locales[0].language)
    assertEquals(0f, esConfig.fontScale, 0f)

    val emptyConfig = Configuration(ctx.resources.configuration).apply {
      setLocales(android.os.LocaleList.getEmptyLocaleList())
    }
    val emptyCtx = ctx.createConfigurationContext(emptyConfig)
    Locale.setDefault(Locale.JAPANESE)
    val resolvedEmpty = AppLocaleManager.buildLocaleOverrideConfiguration(emptyCtx, AppLocaleManager.LANGUAGE_AUTO)
    assertEquals("en", resolvedEmpty.locales[0].language)
    assertEquals(0f, resolvedEmpty.fontScale, 0f)
    Locale.setDefault(Locale.ENGLISH)
  }

  @Test
  fun `english translations initialize and translate cleanly`() {
    assertEquals("Link copied:", EnglishUiTranslations.translate("Enlace copiado:"))
    assertEquals("Chinese · Coming soon", EnglishUiTranslations.translate("Chino · Próximamente"))
    assertEquals("Open", EnglishUiTranslations.translate("Abrir"))
    assertEquals("Link copied: example.com", EnglishUiTranslations.translate("Enlace copiado: example.com"))
    assertEquals("New tab", EnglishUiTranslations.translate("Nueva pestaña"))
    assertEquals("Bitwarden Vault", EnglishUiTranslations.translate("Bóveda Bitwarden"))
    assertEquals("Google Search", EnglishUiTranslations.translate("Google Búsqueda"))
    assertEquals("Bookmarks", EnglishUiTranslations.translate("Marcadores"))
    assertEquals("History", EnglishUiTranslations.translate("Historial"))
    assertEquals("Downloads", EnglishUiTranslations.translate("Descargas"))
    assertEquals("Settings", EnglishUiTranslations.translate("Ajustes"))
    assertEquals("Could not translate: network error", EnglishUiTranslations.translate("No se pudo traducir: error de red"))
  }

  @Test
  fun `main activity launches without throwing`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java)
    controller.create().start().resume()
    controller.destroy()
  }
}
