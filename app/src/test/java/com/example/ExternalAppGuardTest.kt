package com.example

import com.example.data.BrowserSettings
import com.example.data.ExternalAppBehavior
import com.example.data.ExternalAppRuleMode
import com.example.data.SiteRule
import com.example.engine.ExternalAppGuard
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExternalAppGuardTest {

  @Test
  fun `blocks play store and external app schemes silently when desktop mode and guard enabled`() {
    val settings = BrowserSettings(
      desktopModeEnabled = true,
      blockExternalAppsInDesktopMode = true,
      externalAppBehavior = ExternalAppBehavior.ALLOW_APPS,
    )
    val allowRule = SiteRule(
      host = "example.com",
      externalAppMode = ExternalAppRuleMode.ALLOW_PERMANENT,
    )

    val targets = listOf(
      "market://details?id=com.whatsapp",
      "https://play.google.com/store/apps/details?id=com.spotify.music",
      "https://play.app.goo.gl/?link=https://play.google.com/store/apps",
      "intent://watch?v=dQw4w9WgXcQ#Intent;scheme=vnd.youtube;package=com.google.android.youtube;end",
      "whatsapp://send?text=hola",
    )

    for (uri in targets) {
      val decision = ExternalAppGuard.evaluateNavigation(
        targetUrl = uri,
        sourceUrl = "https://example.com",
        isUserGesture = true,
        tabDesktopMode = true,
        settings = settings,
        siteRule = allowRule,
      )
      assertTrue(
        "Expected BlockSilently for $uri in Dex mode, got $decision",
        decision is ExternalAppGuard.InterceptDecision.BlockSilently,
      )
    }
  }

  @Test
  fun `allows normal web navigation in desktop mode`() {
    val settings = BrowserSettings(
      desktopModeEnabled = true,
      blockExternalAppsInDesktopMode = true,
    )

    val decision = ExternalAppGuard.evaluateNavigation(
      targetUrl = "https://github.com/torvalds/linux",
      sourceUrl = "https://github.com",
      isUserGesture = true,
      tabDesktopMode = true,
      settings = settings,
      siteRule = null,
    )

    assertTrue(decision is ExternalAppGuard.InterceptDecision.AllowInBrowser)
  }

  @Test
  fun `asks or launches when desktop block is disabled in mobile mode`() {
    val settings = BrowserSettings(
      desktopModeEnabled = false,
      blockExternalAppsInDesktopMode = true,
      externalAppBehavior = ExternalAppBehavior.ASK,
    )

    val decision = ExternalAppGuard.evaluateNavigation(
      targetUrl = "market://details?id=com.whatsapp",
      sourceUrl = "https://example.com",
      isUserGesture = true,
      tabDesktopMode = false,
      settings = settings,
      siteRule = null,
    )

    assertTrue(decision is ExternalAppGuard.InterceptDecision.AskUser)
  }
}
