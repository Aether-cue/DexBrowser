package com.example.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class AmoAddonItem(
  val guid: String,
  val slug: String,
  val name: String,
  val summary: String,
  val description: String,
  val developer: String,
  val iconUrl: String?,
  val downloadUrl: String?,
  val version: String,
  val rating: Float,
  val reviewCount: Int,
  val averageDailyUsers: Long,
  val amoPageUrl: String,
  val isRecommended: Boolean,
  val permissions: List<String>,
  val previewUrls: List<String>,
)

enum class AmoStoreCategory(val label: String, val apiSlug: String?) {
  POPULAR("Populares", null),
  PRIVACY("Privacidad", "privacy-security"),
  TABS("Pestañas", "tabs"),
  APPEARANCE("Aspecto", "appearance"),
  MEDIA("Multimedia", "photos-music-videos"),
  DEV("Desarrollo", "web-development"),
  SOCIAL("Social", "social-communication"),
  INSTALLED("Instaladas", null),
}

object AmoCatalogClient {

  private const val BASE_SEARCH_URL = "https://addons.mozilla.org/api/v5/addons/search/"
  private const val CONNECT_TIMEOUT_MS = 6_000
  private const val READ_TIMEOUT_MS = 8_000
  private const val MAX_JSON_BYTES = 2 * 1024 * 1024
  private const val MAX_IMAGE_BYTES = 1 * 1024 * 1024

  private val imageCache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
  }

  private val listCache = LinkedHashMap<String, List<AmoAddonItem>>()

  suspend fun searchAddons(
    query: String,
    category: AmoStoreCategory,
    pageSize: Int = 24,
    language: String = Locale.getDefault().language,
  ): Result<List<AmoAddonItem>> = withContext(Dispatchers.IO) {
    val cleanQuery = query.trim()
    val apiLanguage = if (language.startsWith("en", ignoreCase = true)) "en-US" else "es"
    val cacheKey = "$apiLanguage|${category.name}|$cleanQuery|$pageSize"
    synchronized(listCache) {
      listCache[cacheKey]?.let { return@withContext Result.success(it) }
    }

    runCatching {
      val params = mutableListOf(
        "app=firefox",
        "type=extension",
        "page_size=$pageSize",
        "lang=${URLEncoder.encode(apiLanguage, "UTF-8")}",
      )
      if (cleanQuery.isNotBlank()) {
        params += "sort=relevance"
        params += "q=${URLEncoder.encode(cleanQuery, "UTF-8")}"
      } else {
        params += "sort=users"
        category.apiSlug?.let { slug ->
          params += "category=$slug"
        }
      }

      val url = URL("$BASE_SEARCH_URL?${params.joinToString("&")}")
      val conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = CONNECT_TIMEOUT_MS
        readTimeout = READ_TIMEOUT_MS
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "DexBrowser/1.0 (Android; GeckoView)")
      }
      try {
        val code = conn.responseCode
        if (code !in 200..299) {
          throw IllegalStateException("Mozilla Add-ons respondió HTTP $code")
        }
        val body = conn.inputStream.use { input ->
          readBoundedBytes(input, MAX_JSON_BYTES).toString(Charsets.UTF_8)
        }
        val parsed = parseSearchResponse(body)
        synchronized(listCache) {
          if (listCache.size >= 24) {
            val oldest = listCache.keys.firstOrNull()
            if (oldest != null) listCache.remove(oldest)
          }
          listCache[cacheKey] = parsed
        }
        parsed
      } finally {
        conn.disconnect()
      }
    }
  }

  suspend fun fetchImage(imageUrl: String?, maxDimPx: Int = 512): Bitmap? = withContext(Dispatchers.IO) {
    val clean = imageUrl?.trim().orEmpty()
    if (!clean.startsWith("https://")) return@withContext null

    val cacheKey = "$clean@$maxDimPx"
    synchronized(imageCache) {
      imageCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withContext it }
    }

    runCatching {
      val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = CONNECT_TIMEOUT_MS
        readTimeout = READ_TIMEOUT_MS
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "DexBrowser/1.0 (Android; GeckoView)")
      }
      try {
        if (conn.responseCode !in 200..299) return@withContext null
        val bytes = conn.inputStream.use { input -> readBoundedBytes(input, MAX_IMAGE_BYTES) }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
        var sample = 1
        while (bounds.outWidth / sample > maxDimPx * 2 || bounds.outHeight / sample > maxDimPx * 2) {
          sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
          inSampleSize = sample
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return@withContext null
        synchronized(imageCache) {
          imageCache.put(cacheKey, bmp)
        }
        bmp
      } finally {
        conn.disconnect()
      }
    }.getOrNull()
  }

  fun formatDailyUsers(users: Long): String = when {
    users >= 1_000_000L -> String.format(Locale.US, "%.1fM", users / 1_000_000.0)
    users >= 1_000L -> String.format(Locale.US, "%.0fK", users / 1_000.0)
    users > 0L -> users.toString()
    else -> "—"
  }

  private fun readBoundedBytes(input: InputStream, maxBytes: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buf = ByteArray(8192)
    var total = 0
    while (true) {
      val n = input.read(buf)
      if (n <= 0) break
      total += n
      if (total > maxBytes) throw IllegalStateException("Respuesta demasiado grande")
      out.write(buf, 0, n)
    }
    return out.toByteArray()
  }

  internal fun parseSearchResponse(jsonString: String): List<AmoAddonItem> {
    val root = JSONObject(jsonString)
    val results = root.optJSONArray("results") ?: JSONArray()
    return buildList {
      for (i in 0 until results.length()) {
        val obj = results.optJSONObject(i) ?: continue
        val guid = obj.optCleanString("guid")
        val slug = obj.optCleanString("slug")
        if (guid.isBlank() && slug.isBlank()) continue

        val name = localizedString(obj.opt("name")).ifBlank {
          slug.replace('-', ' ').replaceFirstChar { it.uppercase() }
        }
        val summary = stripHtml(localizedString(obj.opt("summary")))
        val description = stripHtml(localizedString(obj.opt("description"))).ifBlank { summary }

        val authors = obj.optJSONArray("authors")
        val developer = if (authors != null && authors.length() > 0) {
          authors.optJSONObject(0)?.optCleanString("name")?.takeIf { it.isNotBlank() } ?: "Mozilla Add-ons"
        } else {
          "Mozilla Add-ons"
        }

        val iconUrl = pickIconUrl(obj)
        val currentVersion = obj.optJSONObject("current_version")
        val version = currentVersion?.optCleanString("version").orEmpty()
        val fileObj = currentVersion?.optJSONObject("file")
        val downloadUrl = fileObj?.optCleanString("url")?.takeIf { it.startsWith("https://") }
          ?: if (slug.isNotBlank()) "https://addons.mozilla.org/firefox/downloads/latest/$slug/latest.xpi" else null

        val permissions = buildList {
          val permsArr = fileObj?.optJSONArray("permissions")
          if (permsArr != null) {
            for (p in 0 until permsArr.length()) {
              if (permsArr.isNull(p)) continue
              val value = permsArr.optString(p, "").trim()
              if (value.isNotBlank() && !value.equals("null", ignoreCase = true)) {
                add(value)
              }
            }
          }
        }

        val ratings = obj.optJSONObject("ratings")
        val rating = ratings?.optDouble("average", 0.0)
          ?.takeIf { !it.isNaN() }
          ?.toFloat()
          ?.coerceIn(0f, 5f) ?: 0f
        val reviewCount = ratings?.optInt("count", 0) ?: 0
        val dailyUsers = obj.optLong("average_daily_users", 0L)
        val amoPageUrl = obj.optCleanString("url")
          .takeIf { it.startsWith("https://") }
          ?: "https://addons.mozilla.org/es/firefox/addon/$slug/"

        val isRecommended = obj.optJSONObject("promoted")
          ?.optCleanString("category")
          ?.let { it == "recommended" || it == "line" } == true

        val previewUrls = buildList {
          val previews = obj.optJSONArray("previews")
          if (previews != null) {
            for (p in 0 until previews.length()) {
              val url = previews.optJSONObject(p)?.optCleanString("image_url")
              if (!url.isNullOrBlank() && url.startsWith("https://")) {
                add(url)
                if (size >= 6) break
              }
            }
          }
        }

        add(
          AmoAddonItem(
            guid = guid.ifBlank { slug },
            slug = slug,
            name = name,
            summary = summary,
            description = description,
            developer = developer,
            iconUrl = iconUrl,
            downloadUrl = downloadUrl,
            version = version,
            rating = rating,
            reviewCount = reviewCount,
            averageDailyUsers = dailyUsers,
            amoPageUrl = amoPageUrl,
            isRecommended = isRecommended,
            permissions = permissions,
            previewUrls = previewUrls,
          ),
        )
      }
    }
  }

  private fun JSONObject.optCleanString(key: String): String {
    if (!has(key) || isNull(key)) return ""
    val value = optString(key, "").trim()
    return if (value.equals("null", ignoreCase = true)) "" else value
  }

  private fun pickIconUrl(obj: JSONObject): String? {
    obj.optJSONObject("icons")?.let { icons ->
      listOf("128", "64", "32").forEach { size ->
        val candidate = icons.optCleanString(size)
        if (candidate.startsWith("https://")) return candidate
      }
    }
    return obj.optCleanString("icon_url").takeIf { it.startsWith("https://") }
  }

  private fun localizedString(raw: Any?): String {
    if (raw == null || raw == JSONObject.NULL) return ""
    if (raw is String) {
      val trimmed = raw.trim()
      return if (trimmed.equals("null", ignoreCase = true)) "" else trimmed
    }
    if (raw is JSONObject) {
      val preferred = listOf("es", "es-ES", "es-MX", "es-AR", "en-US", "en-GB", "en")
      for (key in preferred) {
        val v = raw.optCleanString(key)
        if (v.isNotBlank()) return v
      }
      val iter = raw.keys()
      while (iter.hasNext()) {
        val v = raw.optCleanString(iter.next())
        if (v.isNotBlank()) return v
      }
    }
    return ""
  }

  private fun stripHtml(input: String): String {
    if (input.isBlank() || input.equals("null", ignoreCase = true)) return ""
    val withBreaks = input
      .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
      .replace(Regex("</p\\s*>", RegexOption.IGNORE_CASE), "\n\n")
      .replace(Regex("<li\\s*>", RegexOption.IGNORE_CASE), "• ")
      .replace(Regex("</li\\s*>", RegexOption.IGNORE_CASE), "\n")
      .replace(Regex("<[^>]+>"), "")
    return withBreaks
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&nbsp;", " ")
      .replace("&amp;", "&")
      .replace(Regex("\n{3,}"), "\n\n")
      .trim()
  }
}
