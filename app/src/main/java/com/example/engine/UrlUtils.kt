package com.example.engine

import android.net.Uri
import java.net.URLEncoder

object UrlUtils {

  private val amoAddonRegex = Regex(
    """^https?://addons\.mozilla\.org/(?:[a-zA-Z-]+/)?(?:firefox|android)/addon/([^/?#]+)/?""",
    RegexOption.IGNORE_CASE,
  )

  fun resolveInput(rawInput: String, searchTemplate: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("about:") || trimmed.startsWith("moz-extension://")) return trimmed
    if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      return trimmed
    }

    val hasSpaces = trimmed.contains(' ')
    val looksLikeHost = !hasSpaces && (
      trimmed.equals("localhost", ignoreCase = true) ||
        trimmed.startsWith("localhost:", ignoreCase = true) ||
        Regex("""^\d{1,3}(?:\.\d{1,3}){3}(?::\d+)?(?:/.*)?$""").matches(trimmed) ||
        (trimmed.contains('.') && !trimmed.startsWith('.') && !trimmed.endsWith('.'))
      )

    val ipv4Host = Regex("""^\d{1,3}(?:\.\d{1,3}){3}(?::\d+)?(?:/.*)?$""").matches(trimmed)
    if (looksLikeHost) {
      val isLocalOrPrivateIp = trimmed.equals("localhost", ignoreCase = true) ||
        trimmed.startsWith("localhost:", ignoreCase = true) ||
        trimmed.startsWith("localhost/", ignoreCase = true) ||
        (ipv4Host && (
          trimmed.startsWith("127.") ||
            trimmed.startsWith("192.168.") ||
            trimmed.startsWith("10.")
          ))
      val scheme = if (isLocalOrPrivateIp) "http://" else "https://"
      return "$scheme$trimmed"
    }

    val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
    return if (searchTemplate.contains("%s")) {
      searchTemplate.replace("%s", encoded)
    } else {
      "https://duckduckgo.com/?q=$encoded"
    }
  }

  fun displayHost(url: String): String {
    if (url.isBlank() || url == "about:blank" || url == "koma://newtab") return ""
    return runCatching {
      val parsed = Uri.parse(url)
      (parsed.host ?: url).removePrefix("www.")
    }.getOrDefault(url)
  }

  fun isBitwardenVaultUrl(url: String, configuredServerUrl: String): Boolean {
    if (url.isBlank()) return false
    val targetHost = runCatching { Uri.parse(configuredServerUrl).host?.lowercase() }.getOrNull()
    val urlHost = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull()
    if (!targetHost.isNullOrBlank() && urlHost == targetHost) return true
    return urlHost == "vault.bitwarden.com" || urlHost == "vault.bitwarden.eu"
  }

  fun detectAmoExtension(url: String): Pair<String, String>? {
    if (url.isBlank()) return null
    val cleanUrl = url.substringBefore('?').substringBefore('#')
    if (cleanUrl.endsWith(".xpi", ignoreCase = true)) {
      val fileName = cleanUrl.substringAfterLast('/').removeSuffix(".xpi").ifBlank { "extensión" }
      return url to fileName
    }
    val match = amoAddonRegex.find(url) ?: return null
    val slug = match.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return null
    val xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/$slug/latest.xpi"
    val prettyName = slug.replace('-', ' ').replaceFirstChar { it.uppercase() }
    return xpiUrl to prettyName
  }

  fun sanitizeDisplayUrl(url: String): String {
    if (url.isBlank() || url == "about:blank" || url == "koma://newtab") return ""
    return url
  }

  fun normalizeServerUrl(input: String): String {
    val trimmed = input.trim().trimEnd('/')
    if (trimmed.isEmpty()) return "https://vault.bitwarden.com"
    return if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      trimmed
    } else {
      "https://$trimmed"
    }
  }
}
