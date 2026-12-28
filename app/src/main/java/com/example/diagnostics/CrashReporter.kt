package com.example.diagnostics

import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrashReport(
  val summary: String,
  val details: String,
  val timestampMillis: Long,
)

object CrashReporter {
  private const val CRASH_FILE_NAME = "last_crash.txt"
  private const val MAX_REPORT_CHARS = 16_000

  @Volatile
  private var installed = false

  fun install(context: Context) {
    if (installed) return
    synchronized(this) {
      if (installed) return
      installed = true
      val appContext = context.applicationContext
      val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
      Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        runCatching {
          recordCrash(appContext, thread.name, throwable)
        }
        previousHandler?.uncaughtException(thread, throwable)
      }
    }
  }

  fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
    val file = crashFile(context)
    val reportText = formatReport(
      threadName = threadName,
      throwable = throwable,
      appVersion = resolveAppVersion(context),
    )
    runCatching {
      file.parentFile?.mkdirs()
      file.writeText(reportText, Charsets.UTF_8)
    }
  }

  fun readPendingCrash(context: Context): CrashReport? {
    val file = crashFile(context)
    if (!file.exists()) return null
    val lastUpdateTime = runCatching {
      context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
    }.getOrDefault(0L)
    if (lastUpdateTime > 0L && file.lastModified() < lastUpdateTime) {
      runCatching { file.delete() }
      return null
    }
    return runCatching {
      val text = file.readText(Charsets.UTF_8).trim()
      if (text.isBlank()) return@runCatching null
      val summary = text.lineSequence()
        .firstOrNull { it.startsWith("Cause: ") }
        ?.removePrefix("Cause: ")
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: text.lineSequence().firstOrNull()?.take(180).orEmpty()
      CrashReport(
        summary = summary.ifBlank { "Error inesperado" },
        details = text.take(MAX_REPORT_CHARS),
        timestampMillis = file.lastModified(),
      )
    }.getOrNull()
  }

  fun clearPendingCrash(context: Context) {
    runCatching {
      val file = crashFile(context)
      if (file.exists()) {
        file.delete()
      }
    }
  }

  internal fun formatReport(
    threadName: String,
    throwable: Throwable,
    appVersion: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val stackTrace = StringWriter().use { sw ->
      PrintWriter(sw).use { pw ->
        throwable.printStackTrace(pw)
      }
      sw.toString()
    }
    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date(nowMillis))
    val causeLine = "${throwable::class.java.simpleName}: ${throwable.message ?: "sin mensaje"}"
    val body = buildString {
      appendLine("DexBrowser Crash Report")
      appendLine("Time: $dateStr")
      appendLine("App: $appVersion")
      appendLine("Android: ${Build.VERSION.RELEASE ?: "unknown"} (SDK ${Build.VERSION.SDK_INT})")
      appendLine("Device: ${Build.MANUFACTURER ?: "unknown"} ${Build.MODEL ?: "unknown"}")
      appendLine("Thread: $threadName")
      appendLine("Cause: $causeLine")
      appendLine()
      append(stackTrace)
    }
    return body.take(MAX_REPORT_CHARS)
  }

  private fun crashFile(context: Context): File = File(context.filesDir, CRASH_FILE_NAME)

  private fun resolveAppVersion(context: Context): String {
    return runCatching {
      val info = context.packageManager.getPackageInfo(context.packageName, 0)
      "${info.versionName ?: "?"} (${info.longVersionCode})"
    }.getOrDefault("unknown")
  }
}
