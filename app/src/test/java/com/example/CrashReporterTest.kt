package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.diagnostics.CrashReporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CrashReporterTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    CrashReporter.clearPendingCrash(context)
  }

  @Test
  fun recordReadAndClearCrashReport() {
    assertNull(CrashReporter.readPendingCrash(context))

    val boom = IllegalStateException("Gecko boom test")
    CrashReporter.recordCrash(context, "main", boom)

    val report = CrashReporter.readPendingCrash(context)
    assertNotNull(report)
    assertEquals("IllegalStateException: Gecko boom test", report?.summary)
    assertTrue(report?.details?.contains("DexBrowser Crash Report") == true)
    assertTrue(report?.details?.contains("Thread: main") == true)
    assertTrue(report?.details?.contains("Gecko boom test") == true)

    CrashReporter.clearPendingCrash(context)
    assertNull(CrashReporter.readPendingCrash(context))
  }

  @Test
  fun formatReportCapsHugeStackTrace() {
    val huge = RuntimeException("x".repeat(30_000))
    val formatted = CrashReporter.formatReport(
      threadName = "worker",
      throwable = huge,
      appVersion = "1.0 (1)",
      nowMillis = 1_700_000_000_000L,
    )
    assertTrue(formatted.length <= 16_000)
    assertTrue(formatted.contains("App: 1.0 (1)"))
  }
}
