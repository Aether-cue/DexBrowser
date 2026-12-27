package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.BrowserSettings
import com.example.data.ExternalAppBehavior
import com.example.data.ExternalAppRuleMode
import com.example.data.SiteRule
import com.example.data.SiteRuleTriState
import java.net.URISyntaxException

object ExternalAppGuard {

  private val internalSchemes = setOf(
    "http",
    "https",
    "about",
    "moz-extension",
    "blob",
    "data",
    "javascript",
    "resource",
    "koma",
    "file",
  )

  sealed interface InterceptDecision {
    data object AllowInBrowser : InterceptDecision
    data class BlockSilently(val reasonMessage: String) : InterceptDecision
    data class LaunchExternal(val url: String) : InterceptDecision
    data class AskUser(val url: String, val sourceHost: String, val isPlayStore: Boolean) : InterceptDecision
  }

  fun isPlayStoreUrl(uriString: String): Boolean {
    if (uriString.isBlank()) return false
    val lower = uriString.trim().lowercase()
    if (lower.startsWith("market://")) return true
    val parsed = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
    val host = parsed.host?.lowercase().orEmpty()
    val path = parsed.path?.lowercase().orEmpty()
    if (host == "play.google.com" && (path.startsWith("/store") || path.startsWith("/apps"))) return true
    if (host == "market.android.com" || host == "play.app.goo.gl") return true
    if (lower.startsWith("intent://") && (lower.contains("com.android.vending") || lower.contains("play.google.com"))) {
      return true
    }
    return false
  }

  fun isExternalAppTarget(uriString: String): Boolean {
    if (uriString.isBlank()) return false
    val trimmed = uriString.trim()
    val lower = trimmed.lowercase()
    if (isPlayStoreUrl(trimmed)) return true
    val scheme = runCatching { Uri.parse(trimmed).scheme?.lowercase() }.getOrNull().orEmpty()
    if (scheme.isBlank()) return false
    return scheme !in internalSchemes && !lower.startsWith("about:")
  }

  fun evaluateNavigation(
    targetUrl: String,
    sourceUrl: String,
    isUserGesture: Boolean,
    tabDesktopMode: Boolean,
    settings: BrowserSettings,
    siteRule: SiteRule?,
  ): InterceptDecision {
    if (!isExternalAppTarget(targetUrl)) {
      return InterceptDecision.AllowInBrowser
    }

    val playStore = isPlayStoreUrl(targetUrl)
    val effectiveDesktop = tabDesktopMode ||
      settings.desktopModeEnabled ||
      (siteRule?.desktopMode == SiteRuleTriState.ALLOW)

    if (effectiveDesktop && settings.blockExternalAppsInDesktopMode) {
      val msg = if (playStore) {
        "Play Store bloqueado en modo escritorio"
      } else {
        "Redirección a app externa bloqueada en modo escritorio"
      }
      return InterceptDecision.BlockSilently(msg)
    }

    val sourceHost = UrlUtils.displayHost(sourceUrl).ifBlank { UrlUtils.displayHost(targetUrl) }
    val ruleMode = siteRule?.effectiveExternalAppMode() ?: ExternalAppRuleMode.GLOBAL

    return when (ruleMode) {
      ExternalAppRuleMode.ALLOW_PERMANENT,
      ExternalAppRuleMode.ALLOW_TEMPORARY,
      -> InterceptDecision.LaunchExternal(targetUrl)

      ExternalAppRuleMode.BLOCK_PERMANENT,
      ExternalAppRuleMode.BLOCK_TEMPORARY,
      -> InterceptDecision.BlockSilently("Apertura externa bloqueada para ${sourceHost.ifBlank { "este sitio" }}")

      ExternalAppRuleMode.ASK_EACH_TIME -> {
        if (!isUserGesture && playStore) {
          InterceptDecision.BlockSilently("Redirección automática a Play Store bloqueada")
        } else {
          InterceptDecision.AskUser(targetUrl, sourceHost, playStore)
        }
      }

      ExternalAppRuleMode.GLOBAL -> when (settings.externalAppBehavior) {
        ExternalAppBehavior.STAY_IN_KOMA -> {
          val msg = if (playStore) "Play Store mantenido dentro de DexBrowser" else "Se evitó abrir una app externa"
          InterceptDecision.BlockSilently(msg)
        }
        ExternalAppBehavior.ALLOW_APPS -> {
          if (!isUserGesture && playStore) {
            InterceptDecision.AskUser(targetUrl, sourceHost, true)
          } else {
            InterceptDecision.LaunchExternal(targetUrl)
          }
        }
        ExternalAppBehavior.ASK -> {
          if (!isUserGesture && playStore && sourceHost.isBlank()) {
            InterceptDecision.BlockSilently("Redirección automática bloqueada")
          } else {
            InterceptDecision.AskUser(targetUrl, sourceHost, playStore)
          }
        }
      }
    }
  }

  fun launchExternalUri(context: Context, uriString: String): Boolean {
    return runCatching {
      val intent = if (uriString.startsWith("intent://", ignoreCase = true)) {
        try {
          Intent.parseUri(uriString, Intent.URI_INTENT_SCHEME).apply {
            action = Intent.ACTION_VIEW
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null
            clipData = null
            flags = flags and (
              Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
              ).inv()
          }
        } catch (_: URISyntaxException) {
          return false
        }
      } else {
        Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
          addCategory(Intent.CATEGORY_BROWSABLE)
        }
      }
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      val resolved = context.packageManager.resolveActivity(intent, 0)
      if (resolved != null && resolved.activityInfo?.packageName != context.packageName) {
        context.startActivity(intent)
        true
      } else {
        false
      }
    }.getOrDefault(false)
  }
}
