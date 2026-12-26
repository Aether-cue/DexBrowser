package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.util.Log
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.WebAppActivity
import java.io.File
import java.io.FileOutputStream

class WebAppManager(private val context: Context) {

  companion object {
    private const val TAG = "KomaWebAppManager"
    const val ACTION_OPEN_WEB_APP = "com.example.action.OPEN_WEB_APP"
    const val EXTRA_WEB_APP_ID = "extra_web_app_id"
    const val EXTRA_WEB_APP_URL = "extra_web_app_url"
    const val EXTRA_WEB_APP_TITLE = "extra_web_app_title"
    const val EXTRA_WEB_APP_COLOR = "extra_web_app_color"
    const val EXTRA_WEB_APP_FULLSCREEN = "extra_web_app_fullscreen"

    private const val SCHEME_KOMA_APP = "komaapp"
    private const val AUTHORITY_LAUNCH = "launch"
    private const val ICON_SIZE_PX = 192
    private const val ICONS_DIR = "webapp_icons"

    fun normalizeAppUrl(raw: String): String {
      val trimmed = raw.trim()
      if (trimmed.isBlank()) return ""
      return when {
        trimmed.startsWith("https://", ignoreCase = true) ||
          trimmed.startsWith("http://", ignoreCase = true) -> trimmed
        trimmed.contains("://") -> trimmed
        else -> "https://$trimmed"
      }
    }

    fun isSafeWebUrl(url: String): Boolean {
      val uri = runCatching { Uri.parse(url.trim()) }.getOrNull() ?: return false
      val scheme = uri.scheme?.lowercase() ?: return false
      return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    fun buildLaunchUri(app: InstalledWebApp): Uri = Uri.Builder()
      .scheme(SCHEME_KOMA_APP)
      .authority(AUTHORITY_LAUNCH)
      .appendQueryParameter("id", app.id)
      .appendQueryParameter("url", app.url)
      .appendQueryParameter("title", app.title)
      .appendQueryParameter("color", app.colorHex.toString())
      .appendQueryParameter("fullscreen", if (app.isFullscreen) "1" else "0")
      .build()
  }

  private val iconsDir = File(context.filesDir, ICONS_DIR).apply { mkdirs() }

  fun suggestTitleFromPage(pageTitle: String, url: String): String {
    val cleanTitle = pageTitle.trim()
    if (cleanTitle.isNotBlank() &&
      !cleanTitle.equals("Nueva pestaña", ignoreCase = true) &&
      !cleanTitle.startsWith("http://", ignoreCase = true) &&
      !cleanTitle.startsWith("https://", ignoreCase = true)
    ) {
      val short = cleanTitle.substringBefore(" - ").substringBefore(" | ").substringBefore(" · ").trim()
      return short.ifBlank { cleanTitle }.take(28)
    }
    val host = runCatching { Uri.parse(url).host?.removePrefix("www.")?.removePrefix("m.") }
      .getOrNull()
      .orEmpty()
    val base = host.substringBefore('.').ifBlank { "Web App" }
    return base.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }.take(28)
  }

  fun buildLaunchIntent(app: InstalledWebApp): Intent {
    val safeUrl = normalizeAppUrl(app.url)
    val safeApp = app.copy(url = safeUrl)
    return Intent(ACTION_OPEN_WEB_APP).apply {
      component = ComponentName(context, WebAppActivity::class.java)
      data = buildLaunchUri(safeApp)
      putExtra(EXTRA_WEB_APP_ID, safeApp.id)
      putExtra(EXTRA_WEB_APP_URL, safeApp.url)
      putExtra(EXTRA_WEB_APP_TITLE, safeApp.title)
      putExtra(EXTRA_WEB_APP_COLOR, safeApp.colorHex)
      putExtra(EXTRA_WEB_APP_FULLSCREEN, safeApp.isFullscreen)
      addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
          Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
      )
    }
  }

  fun launchWebApp(app: InstalledWebApp): Boolean {
    val normalized = normalizeAppUrl(app.url)
    if (!isSafeWebUrl(normalized)) return false
    val intent = buildLaunchIntent(app.copy(url = normalized))
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrElse { err ->
      Log.e(TAG, "Failed launching WebAppActivity, falling back to MainActivity", err)
      runCatching {
        val fallback = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
          component = ComponentName(context, MainActivity::class.java)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
        true
      }.getOrDefault(false)
    }
  }

  fun pinShortcutToHomeScreen(app: InstalledWebApp, iconBitmap: Bitmap): Boolean {
    val normalized = normalizeAppUrl(app.url)
    if (!isSafeWebUrl(normalized)) return false
    val safeApp = app.copy(url = normalized)
    return runCatching {
      if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
        return false
      }
      val scaledIcon = if (iconBitmap.width != ICON_SIZE_PX || iconBitmap.height != ICON_SIZE_PX) {
        Bitmap.createScaledBitmap(iconBitmap, ICON_SIZE_PX, ICON_SIZE_PX, true)
      } else {
        iconBitmap
      }
      val shortcutIntent = Intent(ACTION_OPEN_WEB_APP).apply {
        component = ComponentName(context, WebAppActivity::class.java)
        data = buildLaunchUri(safeApp)
        putExtra(EXTRA_WEB_APP_ID, safeApp.id)
        putExtra(EXTRA_WEB_APP_URL, safeApp.url)
        putExtra(EXTRA_WEB_APP_TITLE, safeApp.title)
        putExtra(EXTRA_WEB_APP_COLOR, safeApp.colorHex)
        putExtra(EXTRA_WEB_APP_FULLSCREEN, safeApp.isFullscreen)
        addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
      }
      val shortcut = ShortcutInfoCompat.Builder(context, "koma_webapp_${safeApp.id}")
        .setShortLabel(safeApp.title.trim().ifBlank { "Web App" }.take(24))
        .setLongLabel(safeApp.title.trim().ifBlank { safeApp.url }.take(48))
        .setIcon(IconCompat.createWithBitmap(scaledIcon))
        .setIntent(shortcutIntent)
        .build()
      ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }.getOrElse { err ->
      Log.w(TAG, "pinShortcutToHomeScreen failed: ${err.message}", err)
      false
    }
  }

  fun generateAppIcon(title: String, colorHex: Long, favicon: Bitmap?): Bitmap {
    val bitmap = Bitmap.createBitmap(ICON_SIZE_PX, ICON_SIZE_PX, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val size = ICON_SIZE_PX.toFloat()
    val baseColor = (colorHex or 0xFF000000L).toInt()
    val darkerColor = blendColor(baseColor, Color.BLACK, 0.24f)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(0f, 0f, size, size, baseColor, darkerColor, Shader.TileMode.CLAMP)
    }
    canvas.drawRoundRect(RectF(0f, 0f, size, size), size * 0.24f, size * 0.24f, bgPaint)

    if (favicon != null && !favicon.isRecycled && favicon.width > 0 && favicon.height > 0) {
      val badgePad = size * 0.20f
      val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(238, 255, 255, 255)
      }
      canvas.drawRoundRect(
        RectF(badgePad, badgePad, size - badgePad, size - badgePad),
        size * 0.16f,
        size * 0.16f,
        badgePaint,
      )
      val iconInset = size * 0.26f
      val dst = RectF(iconInset, iconInset, size - iconInset, size - iconInset)
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
      canvas.drawBitmap(favicon, null, dst, bmpPaint)
    } else {
      val initial = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W"
      val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = size * 0.50f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      val bounds = Rect()
      textPaint.getTextBounds(initial, 0, initial.length, bounds)
      canvas.drawText(initial, size / 2f, size / 2f - bounds.exactCenterY(), textPaint)
    }
    return bitmap
  }

  fun saveIcon(appId: String, bitmap: Bitmap) {
    runCatching {
      val file = File(iconsDir, "${safeFileKey(appId)}.png")
      val scaled = if (bitmap.width > ICON_SIZE_PX || bitmap.height > ICON_SIZE_PX) {
        Bitmap.createScaledBitmap(bitmap, ICON_SIZE_PX, ICON_SIZE_PX, true)
      } else {
        bitmap
      }
      FileOutputStream(file).use { out ->
        scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
      }
    }.onFailure { err ->
      Log.w(TAG, "Failed saving icon for $appId: ${err.message}")
    }
  }

  fun resolveOrCreateIcon(app: InstalledWebApp): Bitmap {
    val file = File(iconsDir, "${safeFileKey(app.id)}.png")
    if (file.exists()) {
      runCatching {
        BitmapFactory.decodeFile(file.absolutePath)
      }.getOrNull()?.let { return it }
    }
    return generateAppIcon(app.title, app.colorHex, null).also { saveIcon(app.id, it) }
  }

  fun deleteIcon(appId: String) {
    runCatching { File(iconsDir, "${safeFileKey(appId)}.png").delete() }
  }

  private fun safeFileKey(id: String): String =
    id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "app" }

  private fun blendColor(c1: Int, c2: Int, ratio: Float): Int {
    val inv = 1f - ratio
    val r = (Color.red(c1) * inv + Color.red(c2) * ratio).toInt().coerceIn(0, 255)
    val g = (Color.green(c1) * inv + Color.green(c2) * ratio).toInt().coerceIn(0, 255)
    val b = (Color.blue(c1) * inv + Color.blue(c2) * ratio).toInt().coerceIn(0, 255)
    return Color.rgb(r, g, b)
  }
}
