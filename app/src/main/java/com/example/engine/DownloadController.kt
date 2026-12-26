package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.ActiveDownloadProgress
import com.example.data.BrowserLocalRepository
import com.example.data.DownloadEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

class DownloadController(
  private val context: Context,
  private val repository: BrowserLocalRepository,
) {
  companion object {
    const val STATUS_QUEUED = "EN_COLA"
    const val STATUS_RUNNING = "EN_CURSO"
    const val STATUS_PAUSED = "PAUSADO"
    const val STATUS_COMPLETED = "COMPLETADO"
    const val STATUS_CANCELLED = "CANCELADO"
    const val STATUS_ERROR = "ERROR"
  }

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val partDir = File(context.filesDir, "pending_downloads").apply { mkdirs() }
  private val activeJobs = ConcurrentHashMap<Long, Job>()
  private val pausedFlags = ConcurrentHashMap<Long, Boolean>()
  private val cancelledFlags = ConcurrentHashMap<Long, Boolean>()

  @Volatile private var concurrencyLimit: Int = 2
  @Volatile private var semaphore: Semaphore = Semaphore(2)

  private val _activeProgress = MutableStateFlow<Map<Long, ActiveDownloadProgress>>(emptyMap())
  val activeProgress: StateFlow<Map<Long, ActiveDownloadProgress>> = _activeProgress.asStateFlow()

  fun updateMaxConcurrentDownloads(limit: Int) {
    val bounded = limit.coerceIn(1, 4)
    if (bounded != concurrencyLimit) {
      concurrencyLimit = bounded
      semaphore = Semaphore(bounded)
    }
  }

  fun isWifiConnected(): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
  }

  fun enqueue(
    url: String,
    fileName: String,
    mimeType: String,
    contentLength: Long,
    userAgent: String? = null,
    onResultMessage: (String) -> Unit = {},
  ) {
    scope.launch {
      val cleanName = sanitizeFileName(fileName)
      val entity = DownloadEntity(
        systemDownloadId = System.currentTimeMillis(),
        fileName = cleanName,
        url = url,
        mimeType = mimeType.ifBlank { "application/octet-stream" },
        contentLength = contentLength,
        downloadedBytes = 0L,
        speedBytesPerSec = 0L,
        status = STATUS_QUEUED,
      )
      val id = repository.recordDownload(entity)
      pausedFlags[id] = false
      cancelledFlags[id] = false
      _activeProgress.update {
        it + (id to ActiveDownloadProgress(id, 0L, contentLength, 0L, STATUS_QUEUED))
      }
      launchDownloadJob(id, userAgent, onResultMessage)
    }
  }

  fun pause(downloadId: Long) {
    pausedFlags[downloadId] = true
    activeJobs[downloadId]?.cancel()
    scope.launch {
      val part = partFileFor(downloadId)
      val bytes = if (part.exists()) part.length() else 0L
      val existing = repository.findDownload(downloadId)
      val total = existing?.contentLength ?: -1L
      repository.updateDownloadProgress(downloadId, bytes, total, 0L, STATUS_PAUSED)
      _activeProgress.update { current ->
        val prev = current[downloadId]
        if (prev != null) {
          current + (downloadId to prev.copy(downloadedBytes = bytes, speedBytesPerSec = 0L, status = STATUS_PAUSED))
        } else {
          current + (downloadId to ActiveDownloadProgress(downloadId, bytes, total, 0L, STATUS_PAUSED))
        }
      }
    }
  }

  fun resume(downloadId: Long, onResultMessage: (String) -> Unit = {}) {
    pausedFlags[downloadId] = false
    cancelledFlags[downloadId] = false
    if (activeJobs[downloadId]?.isActive == true) return
    scope.launch {
      repository.updateDownloadStatusById(downloadId, STATUS_QUEUED)
      launchDownloadJob(downloadId, null, onResultMessage)
    }
  }

  fun retry(downloadId: Long, onResultMessage: (String) -> Unit = {}) {
    pausedFlags[downloadId] = false
    cancelledFlags[downloadId] = false
    activeJobs[downloadId]?.cancel()
    partFileFor(downloadId).delete()
    scope.launch {
      repository.updateDownloadProgress(downloadId, 0L, -1L, 0L, STATUS_QUEUED)
      launchDownloadJob(downloadId, null, onResultMessage)
    }
  }

  fun cancel(downloadId: Long) {
    cancelledFlags[downloadId] = true
    pausedFlags[downloadId] = false
    activeJobs[downloadId]?.cancel()
    activeJobs.remove(downloadId)
    partFileFor(downloadId).delete()
    scope.launch {
      repository.updateDownloadStatusById(downloadId, STATUS_CANCELLED)
      _activeProgress.update { it - downloadId }
    }
  }

  fun removeDownloadArtifacts(downloadId: Long) {
    cancelledFlags[downloadId] = true
    activeJobs[downloadId]?.cancel()
    activeJobs.remove(downloadId)
    partFileFor(downloadId).delete()
    _activeProgress.update { it - downloadId }
  }

  private fun launchDownloadJob(
    downloadId: Long,
    userAgent: String?,
    onResultMessage: (String) -> Unit,
  ) {
    val job = scope.launch {
      semaphore.withPermit {
        executeDownload(downloadId, userAgent, onResultMessage)
      }
    }
    activeJobs[downloadId] = job
  }

  private suspend fun executeDownload(
    downloadId: Long,
    userAgent: String?,
    onResultMessage: (String) -> Unit,
  ) {
    val entity = repository.findDownload(downloadId) ?: return
    val partFile = partFileFor(downloadId)
    var conn: HttpURLConnection? = null
    try {
      var existingBytes = if (partFile.exists()) partFile.length() else 0L
      val urlObj = URL(entity.url)
      conn = (urlObj.openConnection() as HttpURLConnection).apply {
        connectTimeout = 20_000
        readTimeout = 30_000
        instanceFollowRedirects = true
        setRequestProperty(
          "User-Agent",
          userAgent ?: "Mozilla/5.0 (Android 14; Mobile) Koma/1.0",
        )
        if (existingBytes > 0L) {
          setRequestProperty("Range", "bytes=$existingBytes-")
        }
      }
      conn.connect()
      val code = conn.responseCode
      if (code !in 200..299) {
        error("HTTP $code")
      }

      val isResuming = (code == HttpURLConnection.HTTP_PARTIAL && existingBytes > 0L)
      if (!isResuming && existingBytes > 0L) {
        existingBytes = 0L
        partFile.delete()
      }

      val contentLengthHeader = conn.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L
      val totalBytes = when {
        isResuming && contentLengthHeader > 0L -> existingBytes + contentLengthHeader
        contentLengthHeader > 0L -> contentLengthHeader
        entity.contentLength > 0L -> entity.contentLength
        else -> -1L
      }

      var downloaded = existingBytes
      var windowBytes = 0L
      var lastEmitMs = System.currentTimeMillis()
      var lastSpeedEmitMs = lastEmitMs
      var currentSpeed = 0L

      repository.updateDownloadProgress(downloadId, downloaded, totalBytes, 0L, STATUS_RUNNING)
      _activeProgress.update {
        it + (downloadId to ActiveDownloadProgress(downloadId, downloaded, totalBytes, 0L, STATUS_RUNNING))
      }

      conn.inputStream.use { input ->
        FileOutputStream(partFile, isResuming).use { output ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            if (pausedFlags[downloadId] == true || cancelledFlags[downloadId] == true) {
              return
            }
            val read = input.read(buffer)
            if (read == -1) break
            output.write(buffer, 0, read)
            downloaded += read
            windowBytes += read

            val now = System.currentTimeMillis()
            val speedElapsed = now - lastSpeedEmitMs
            if (speedElapsed >= 500L) {
              currentSpeed = (windowBytes * 1000L / speedElapsed).coerceAtLeast(0L)
              windowBytes = 0L
              lastSpeedEmitMs = now
            }
            if (now - lastEmitMs >= 300L) {
              lastEmitMs = now
              _activeProgress.update {
                it + (
                  downloadId to ActiveDownloadProgress(
                    downloadId = downloadId,
                    downloadedBytes = downloaded,
                    totalBytes = totalBytes,
                    speedBytesPerSec = currentSpeed,
                    status = STATUS_RUNNING,
                  )
                )
              }
              repository.updateDownloadProgress(downloadId, downloaded, totalBytes, currentSpeed, STATUS_RUNNING)
            }
          }
          output.flush()
        }
      }

      if (pausedFlags[downloadId] == true || cancelledFlags[downloadId] == true) {
        return
      }

      val finalUri = saveCompletedFile(partFile, entity.fileName, entity.mimeType)
      partFile.delete()
      val finalLength = if (totalBytes > 0L) totalBytes else downloaded
      repository.updateDownloadProgress(downloadId, downloaded, finalLength, 0L, STATUS_COMPLETED)
      repository.updateDownloadStatusById(downloadId, STATUS_COMPLETED, finalUri?.toString())
      _activeProgress.update { it - downloadId }
      withContext(Dispatchers.Main) {
        onResultMessage("Descarga completada: ${entity.fileName}")
      }
    } catch (_: CancellationException) {
      // Handled by pause() or cancel()
    } catch (err: Exception) {
      repository.updateDownloadStatusById(downloadId, STATUS_ERROR)
      _activeProgress.update { it - downloadId }
      withContext(Dispatchers.Main) {
        onResultMessage("Error en descarga (${entity.fileName}): ${err.message ?: "fallo de red"}")
      }
    } finally {
      conn?.disconnect()
      activeJobs.remove(downloadId)
    }
  }

  private fun saveCompletedFile(
    partFile: File,
    fileName: String,
    mimeType: String,
  ): Uri? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val resolver = context.contentResolver
      val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Koma/")
        put(MediaStore.Downloads.IS_PENDING, 1)
      }
      val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
      return runCatching {
        resolver.openOutputStream(uri)?.use { out ->
          FileInputStream(partFile).use { input ->
            input.copyTo(out)
          }
        } ?: error("Output stream null")
        resolver.update(
          uri,
          ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) },
          null,
          null,
        )
        uri
      }.onFailure {
        runCatching { resolver.delete(uri, null, null) }
      }.getOrNull()
    } else {
      val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
      dir.mkdirs()
      val dest = File(dir, fileName)
      partFile.copyTo(dest, overwrite = true)
      return Uri.fromFile(dest)
    }
  }

  private fun partFileFor(downloadId: Long): File = File(partDir, "dl_$downloadId.part")

  private fun sanitizeFileName(raw: String): String {
    val trimmed = raw.trim().ifBlank { "archivo_${System.currentTimeMillis()}" }
    return trimmed.replace(Regex("[\\\\/:*?\"<>|]"), "_")
  }
}
