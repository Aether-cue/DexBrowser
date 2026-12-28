package com.example.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.DesktopMediaType
import com.example.data.DownloadEntity
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class DexFilesSection(val label: String) {
  STORAGE("Almacenamiento"),
  DOWNLOADS_FOLDER("Descargas"),
  IMAGES("Imágenes"),
  DOCUMENTS("Documentos"),
  MUSIC("Música"),
  MOVIES("Vídeos"),
  APP_DOWNLOADS("Dex"),
}

private enum class FileSortMode(val label: String) {
  NAME("Nombre (A–Z)"),
  DATE("Más recientes"),
  SIZE("Más grandes"),
}

private enum class FileClipboardMode { COPY, MOVE }

private data class FileClipboardBatch(
  val sources: List<File>,
  val mode: FileClipboardMode,
)

private data class LocalFileEntry(
  val file: File,
  val name: String,
  val isDirectory: Boolean,
  val sizeBytes: Long,
  val lastModified: Long,
  val childCount: Int,
)

private fun hasAllFilesPermission(context: Context): Boolean {
  return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    Environment.isExternalStorageManager()
  } else {
    ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_EXTERNAL_STORAGE,
    ) == PackageManager.PERMISSION_GRANTED
  }
}

private fun launchAllFilesSettings(context: Context) {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    val perAppIntent = Intent(
      Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
      Uri.parse("package:${context.packageName}"),
    )
    val launched = runCatching {
      context.startActivity(perAppIntent)
      true
    }.getOrDefault(false)
    if (!launched) {
      runCatching {
        context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
      }
    }
  }
}

private fun formatFileSize(bytes: Long): String = when {
  bytes >= 1_073_741_824L -> String.format(Locale.US, "%.1f GB", bytes / 1_073_741_824.0)
  bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
  bytes >= 1_024L -> String.format(Locale.US, "%.1f KB", bytes / 1_024.0)
  else -> "$bytes B"
}

private fun formatFileDate(millis: Long): String {
  if (millis <= 0L) return "—"
  return SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault()).format(Date(millis))
}

private fun isImageFileName(name: String): Boolean {
  val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
  return ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")
}

private fun isTextPreviewable(name: String): Boolean {
  val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
  return ext in setOf(
    "txt", "md", "json", "xml", "csv", "log", "html", "htm", "css", "js", "ts",
    "kt", "java", "py", "yml", "yaml", "ini", "conf", "sh", "gradle", "properties",
  )
}

private fun isZipFileName(name: String): Boolean =
  name.substringAfterLast('.', "").lowercase(Locale.ROOT) == "zip"

private fun mimeForFile(file: File): String {
  val ext = file.extension.lowercase(Locale.ROOT)
  return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
}

private fun iconForFileName(name: String, isDir: Boolean): ImageVector {
  if (isDir) return Icons.Filled.Folder
  val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
  return when (ext) {
    "jpg", "jpeg", "png", "webp", "gif", "bmp", "svg" -> Icons.Filled.Image
    "mp4", "mkv", "webm", "avi", "mov" -> Icons.Filled.VideoFile
    "mp3", "wav", "ogg", "m4a", "flac" -> Icons.Filled.AudioFile
    "zip", "rar", "7z", "tar", "gz" -> Icons.Filled.FolderZip
    "pdf", "txt", "md", "doc", "docx", "json", "xml", "csv", "log" -> Icons.Filled.Description
    else -> Icons.AutoMirrored.Filled.InsertDriveFile
  }
}

private fun loadLocalImageThumb(file: File, maxDim: Int = 200): Bitmap? = runCatching {
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeFile(file.absolutePath, bounds)
  if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
  var sample = 1
  while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
    sample *= 2
  }
  val opts = BitmapFactory.Options().apply { inSampleSize = sample }
  BitmapFactory.decodeFile(file.absolutePath, opts)
}.getOrNull()

internal fun openLocalFileExternal(context: Context, file: File): Boolean {
  return runCatching {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, mimeForFile(file))
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, com.example.ui.localizeTextForContext(context, "Abrir ${file.name}")))
    true
  }.getOrDefault(false)
}

private fun shareLocalFiles(context: Context, files: List<File>) {
  val targetFiles = files.filter { !it.isDirectory && it.exists() }
  if (targetFiles.isEmpty()) return
  runCatching {
    val uris = ArrayList(
      targetFiles.map { f ->
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
      },
    )
    val intent = if (uris.size == 1) {
      Intent(Intent.ACTION_SEND).apply {
        type = mimeForFile(targetFiles.first())
        putExtra(Intent.EXTRA_STREAM, uris.first())
      }
    } else {
      Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "*/*"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
      }
    }
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(
      Intent.createChooser(
        intent,
        com.example.ui.localizeTextForContext(
          context,
          if (targetFiles.size == 1) "Compartir ${targetFiles.first().name}" else "Compartir ${targetFiles.size} archivos",
        ),
      ),
    )
  }
}

private fun uniqueTargetFile(parentDir: File, desiredName: String): File {
  val candidate = File(parentDir, desiredName)
  if (!candidate.exists()) return candidate
  val dot = desiredName.lastIndexOf('.')
  val base = if (dot > 0) desiredName.substring(0, dot) else desiredName
  val ext = if (dot > 0) desiredName.substring(dot) else ""
  var idx = 1
  while (true) {
    val next = File(parentDir, "$base ($idx)$ext")
    if (!next.exists()) return next
    idx++
  }
}

private fun compressFilesToZip(sources: List<File>, outputZip: File): Boolean {
  return runCatching {
    val outCanonical = outputZip.canonicalPath
    ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZip))).use { zos ->
      fun addFile(file: File, baseName: String) {
        if (file.canonicalPath == outCanonical) return
        if (file.isDirectory) {
          val entryName = if (baseName.endsWith("/")) baseName else "$baseName/"
          zos.putNextEntry(ZipEntry(entryName))
          zos.closeEntry()
          file.listFiles()?.forEach { child ->
            addFile(child, "$entryName${child.name}")
          }
        } else {
          zos.putNextEntry(ZipEntry(baseName))
          BufferedInputStream(FileInputStream(file)).use { bis ->
            bis.copyTo(zos)
          }
          zos.closeEntry()
        }
      }
      sources.forEach { src -> addFile(src, src.name) }
    }
    true
  }.getOrDefault(false)
}

private fun extractZipSafely(zipFile: File, targetDir: File): Int {
  val destRoot = targetDir.canonicalFile
  if (!destRoot.exists()) destRoot.mkdirs()
  var count = 0
  ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
    while (true) {
      val entry = zis.nextEntry ?: break
      val outFile = File(destRoot, entry.name).canonicalFile
      if (!outFile.path.startsWith(destRoot.path + File.separator) && outFile != destRoot) {
        throw SecurityException("Entrada ZIP fuera del directorio destino")
      }
      if (entry.isDirectory) {
        outFile.mkdirs()
      } else {
        outFile.parentFile?.mkdirs()
        BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
          zis.copyTo(bos)
        }
        count++
      }
      zis.closeEntry()
    }
  }
  return count
}

private fun sectionDirFor(section: DexFilesSection): File? = when (section) {
  DexFilesSection.STORAGE -> Environment.getExternalStorageDirectory()
  DexFilesSection.DOWNLOADS_FOLDER -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
  DexFilesSection.IMAGES -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
  DexFilesSection.DOCUMENTS -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
  DexFilesSection.MUSIC -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
  DexFilesSection.MOVIES -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
  DexFilesSection.APP_DOWNLOADS -> null
}

@Composable
fun DexFilesView(
  downloads: List<DownloadEntity>,
  onOpenDownloadsTab: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenMediaInWindow: ((filePath: String, title: String, mediaType: DesktopMediaType) -> Unit)? = null,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()

  var permissionGranted by remember { mutableStateOf(hasAllFilesPermission(context)) }
  var showPermissionDialog by remember { mutableStateOf(!permissionGranted) }
  var selectedSection by remember {
    mutableStateOf(if (permissionGranted) DexFilesSection.STORAGE else DexFilesSection.APP_DOWNLOADS)
  }

  val rootStorageDir = remember { Environment.getExternalStorageDirectory() }
  val currentDirState = remember { mutableStateOf(rootStorageDir) }
  val currentDir = currentDirState.value
  var searchQuery by remember { mutableStateOf("") }
  var sortMode by remember { mutableStateOf(FileSortMode.NAME) }
  var showSortMenu by remember { mutableStateOf(false) }
  var showCreateMenu by remember { mutableStateOf(false) }
  var showHidden by remember { mutableStateOf(false) }
  var isGridView by remember { mutableStateOf(false) }
  var refreshTick by remember { mutableStateOf(0) }
  var statusMessage by remember { mutableStateOf<String?>(null) }

  // Multi-selection state
  var selectionMode by remember { mutableStateOf(false) }
  var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }

  // File operation dialogs, previewers & clipboard
  var clipboard by remember { mutableStateOf<FileClipboardBatch?>(null) }
  var showNewFolderDialog by remember { mutableStateOf(false) }
  var newFolderName by remember { mutableStateOf("") }
  var showNewFileDialog by remember { mutableStateOf(false) }
  var newFileName by remember { mutableStateOf("nota.txt") }
  var newFileContent by remember { mutableStateOf("") }
  var showZipNameDialog by remember { mutableStateOf<List<File>?>(null) }
  var zipOutputName by remember { mutableStateOf("") }
  var renamingEntry by remember { mutableStateOf<LocalFileEntry?>(null) }
  var renameInput by remember { mutableStateOf("") }
  var deletingFiles by remember { mutableStateOf<List<File>>(emptyList()) }
  var infoEntry by remember { mutableStateOf<LocalFileEntry?>(null) }
  var previewTextFile by remember { mutableStateOf<File?>(null) }
  var previewMediaFile by remember { mutableStateOf<Pair<File, DesktopMediaType>?>(null) }

  val storageStats = remember(permissionGranted, refreshTick) {
    runCatching {
      val stat = StatFs(rootStorageDir.path)
      val total = stat.totalBytes
      val free = stat.availableBytes
      val used = (total - free).coerceAtLeast(0L)
      Triple(used, free, total)
    }.getOrNull()
  }

  val legacyPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    permissionGranted = granted
    if (granted) {
      showPermissionDialog = false
      selectedSection = DexFilesSection.STORAGE
      currentDirState.value = rootStorageDir
      refreshTick++
    }
  }

  val openFileLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      val mime = context.contentResolver.getType(uri) ?: "*/*"
      runCatching {
        val intent = Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(uri, mime)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
      }
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        val nowGranted = hasAllFilesPermission(context)
        if (nowGranted != permissionGranted) {
          permissionGranted = nowGranted
          if (nowGranted) {
            showPermissionDialog = false
            selectedSection = DexFilesSection.STORAGE
            currentDirState.value = rootStorageDir
          }
          refreshTick++
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun requestAllFilesAccess() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      launchAllFilesSettings(context)
    } else {
      legacyPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }

  fun clearSelection() {
    selectionMode = false
    selectedPaths = emptySet()
  }

  fun navigateToDir(dir: File) {
    clearSelection()
    currentDirState.value = dir
  }

  val entries by produceState<List<LocalFileEntry>>(
    initialValue = emptyList(),
    permissionGranted,
    selectedSection,
    currentDir,
    showHidden,
    sortMode,
    searchQuery,
    refreshTick,
  ) {
    if (!permissionGranted || selectedSection == DexFilesSection.APP_DOWNLOADS) {
      value = emptyList()
      return@produceState
    }
    val q = searchQuery.trim().lowercase(Locale.ROOT)
    value = withContext(Dispatchers.IO) {
      runCatching {
        val raw = currentDir.listFiles()
          ?.filter { f -> (showHidden || !f.name.startsWith(".")) && (q.isEmpty() || f.name.lowercase(Locale.ROOT).contains(q)) }
          ?.map { f ->
            LocalFileEntry(
              file = f,
              name = f.name,
              isDirectory = f.isDirectory,
              sizeBytes = if (f.isDirectory) 0L else f.length(),
              lastModified = f.lastModified(),
              childCount = if (f.isDirectory) (f.list()?.size ?: 0) else 0,
            )
          }
          ?: emptyList()
        when (sortMode) {
          FileSortMode.NAME -> raw.sortedWith(compareByDescending<LocalFileEntry> { it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) })
          FileSortMode.DATE -> raw.sortedWith(compareByDescending<LocalFileEntry> { it.isDirectory }.thenByDescending { it.lastModified })
          FileSortMode.SIZE -> raw.sortedWith(compareByDescending<LocalFileEntry> { it.isDirectory }.thenByDescending { it.sizeBytes })
        }
      }.getOrDefault(emptyList())
    }
  }

  val selectedFiles = remember(entries, selectedPaths) {
    entries.filter { it.file.absolutePath in selectedPaths }.map { it.file }
  }

  val breadcrumbSegments = remember(currentDir) {
    val rootPath = rootStorageDir.absolutePath
    val rel = currentDir.absolutePath.removePrefix(rootPath).trim('/')
    buildList {
      add("Interno" to rootStorageDir)
      if (rel.isNotBlank()) {
        var acc = rootStorageDir
        rel.split('/').forEach { seg ->
          acc = File(acc, seg)
          add(seg to acc)
        }
      }
    }
  }

  fun openEntry(entry: LocalFileEntry) {
    if (entry.isDirectory) {
      navigateToDir(entry.file)
    } else {
      val mediaType = MediaFileTypes.classify(entry.name)
      when {
        mediaType != null && onOpenMediaInWindow != null -> {
          onOpenMediaInWindow(entry.file.absolutePath, entry.name, mediaType)
        }
        mediaType != null -> {
          previewMediaFile = entry.file to mediaType
        }
        isTextPreviewable(entry.name) && entry.sizeBytes <= 2_000_000L -> {
          previewTextFile = entry.file
        }
        else -> {
          val opened = openLocalFileExternal(context, entry.file)
          if (!opened) statusMessage = "No hay ninguna app instalada para abrir «${entry.name}»"
        }
      }
    }
  }

  fun toggleSelection(entry: LocalFileEntry) {
    val path = entry.file.absolutePath
    selectedPaths = if (path in selectedPaths) selectedPaths - path else selectedPaths + path
    if (selectedPaths.isEmpty()) selectionMode = false
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Top Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS && currentDir.absolutePath != rootStorageDir.absolutePath) {
        IconButton(
          onClick = {
            val parent = currentDir.parentFile
            if (parent != null && parent.absolutePath.startsWith(rootStorageDir.absolutePath)) {
              navigateToDir(parent)
            }
          },
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Carpeta superior"))
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = com.example.ui.localizedUiText(if (selectionMode) "${selectedPaths.size} seleccionados" else "Archivos"),
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        val currentDirLabel = currentDir.name.ifBlank { com.example.ui.localizedUiText("Interno") }
        Text(
          text = com.example.ui.localizedUiText(
            if (permissionGranted) {
              if (selectedSection == DexFilesSection.APP_DOWNLOADS) "${downloads.size} descargas de Dex"
              else "${entries.size} elementos · $currentDirLabel"
            } else {
              "Permiso pendiente para almacenamiento completo"
            },
          ),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS) {
        IconButton(
          onClick = {
            if (selectionMode) clearSelection() else selectionMode = true
          },
        ) {
          Icon(
            imageVector = if (selectionMode) Icons.Filled.Close else Icons.Filled.Checklist,
            contentDescription = com.example.ui.localizedUiText(if (selectionMode) "Salir de selección" else "Selección múltiple"),
            tint = if (selectionMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box {
          IconButton(
            onClick = { showCreateMenu = true },
            modifier = Modifier.testTag("files_new_folder_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = com.example.ui.localizedUiText("Crear nuevo"))
          }
          DropdownMenu(expanded = showCreateMenu, onDismissRequest = { showCreateMenu = false }) {
            DropdownMenuItem(
              text = { Text(com.example.ui.localizedUiText("Nueva carpeta")) },
              leadingIcon = { Icon(Icons.Filled.CreateNewFolder, contentDescription = null) },
              onClick = {
                showCreateMenu = false
                newFolderName = ""
                showNewFolderDialog = true
              },
            )
            DropdownMenuItem(
              text = { Text(com.example.ui.localizedUiText("Nuevo archivo de texto")) },
              leadingIcon = { Icon(Icons.Filled.NoteAdd, contentDescription = null) },
              onClick = {
                showCreateMenu = false
                newFileName = "nota.txt"
                newFileContent = ""
                showNewFileDialog = true
              },
            )
          }
        }
        IconButton(onClick = { isGridView = !isGridView }) {
          Icon(
            imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
            contentDescription = com.example.ui.localizedUiText(if (isGridView) "Vista de lista" else "Vista de cuadrícula"),
          )
        }
        IconButton(onClick = { showHidden = !showHidden }) {
          Icon(
            imageVector = if (showHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            contentDescription = com.example.ui.localizedUiText(if (showHidden) "Ocultar archivos ocultos" else "Mostrar archivos ocultos"),
            tint = if (showHidden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box {
          IconButton(onClick = { showSortMenu = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = com.example.ui.localizedUiText("Ordenar"))
          }
          DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
            FileSortMode.entries.forEach { mode ->
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText(mode.label), fontWeight = if (sortMode == mode) FontWeight.Bold else FontWeight.Normal) },
                onClick = {
                  sortMode = mode
                  showSortMenu = false
                },
              )
            }
          }
        }
        IconButton(onClick = { refreshTick++ }) {
          Icon(Icons.Filled.Refresh, contentDescription = com.example.ui.localizedUiText("Actualizar"))
        }
      }
      if (!permissionGranted) {
        TextButton(onClick = { openFileLauncher.launch(arrayOf("*/*")) }) {
          Text(com.example.ui.localizedUiText("Abrir"))
        }
        Button(
          onClick = { requestAllFilesAccess() },
          modifier = Modifier.testTag("files_request_all_access_button"),
        ) {
          Text(com.example.ui.localizedUiText("Permitir"))
        }
      }
    }

    // Multi-selection action bar
    if (selectionMode && selectedSection != DexFilesSection.APP_DOWNLOADS) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          TextButton(
            onClick = {
              selectedPaths = if (selectedPaths.size == entries.size) emptySet()
              else entries.map { it.file.absolutePath }.toSet()
            },
          ) {
            Icon(Icons.Filled.SelectAll, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText(if (selectedPaths.size == entries.size && entries.isNotEmpty()) "Ninguno" else "Todos"))
          }
          if (selectedFiles.isNotEmpty()) {
            TextButton(
              onClick = {
                clipboard = FileClipboardBatch(selectedFiles, FileClipboardMode.COPY)
                clearSelection()
              },
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("Copiar"))
            }
            TextButton(
              onClick = {
                clipboard = FileClipboardBatch(selectedFiles, FileClipboardMode.MOVE)
                clearSelection()
              },
            ) {
              Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("Mover"))
            }
            TextButton(
              onClick = {
                zipOutputName = if (selectedFiles.size == 1) "${selectedFiles.first().nameWithoutExtension}.zip"
                else "archivo_${System.currentTimeMillis() / 1000}.zip"
                showZipNameDialog = selectedFiles
              },
            ) {
              Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("ZIP"))
            }
            if (selectedFiles.any { !it.isDirectory }) {
              TextButton(
                onClick = {
                  shareLocalFiles(context, selectedFiles)
                  clearSelection()
                },
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(com.example.ui.localizedUiText("Compartir"))
              }
            }
            TextButton(onClick = { deletingFiles = selectedFiles }) {
              Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("Eliminar"), color = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }

    // Storage usage bar
    if (permissionGranted && storageStats != null && selectedSection == DexFilesSection.STORAGE && currentDir.absolutePath == rootStorageDir.absolutePath) {
      val (used, free, total) = storageStats
      val ratio = if (total > 0L) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(com.example.ui.localizedUiText("Almacenamiento interno"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Text(
              text = com.example.ui.localizedUiText("${formatFileSize(free)} libres de ${formatFileSize(total)}"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          )
        }
      }
    }

    // Quick access chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      DexFilesSection.entries.forEach { sec ->
        val icon = when (sec) {
          DexFilesSection.STORAGE -> Icons.Filled.SdStorage
          DexFilesSection.DOWNLOADS_FOLDER -> Icons.Filled.Download
          DexFilesSection.IMAGES -> Icons.Filled.Image
          DexFilesSection.DOCUMENTS -> Icons.Filled.Description
          DexFilesSection.MUSIC -> Icons.Filled.MusicNote
          DexFilesSection.MOVIES -> Icons.Filled.VideoFile
          DexFilesSection.APP_DOWNLOADS -> Icons.Filled.FolderOpen
        }
        FilterChip(
          selected = selectedSection == sec,
          onClick = {
            if (sec == DexFilesSection.APP_DOWNLOADS) {
              clearSelection()
              selectedSection = sec
            } else if (!permissionGranted) {
              requestAllFilesAccess()
            } else {
              selectedSection = sec
              sectionDirFor(sec)?.let { dir ->
                if (!dir.exists()) dir.mkdirs()
                navigateToDir(dir)
              }
            }
          },
          label = { Text(com.example.ui.localizedUiText(if (sec == DexFilesSection.APP_DOWNLOADS) "Dex (${downloads.size})" else sec.label)) },
          leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
        )
      }
    }

    // Breadcrumbs + Search in local browser mode
    if (permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        breadcrumbSegments.forEachIndexed { idx, (label, dir) ->
          val isLast = idx == breadcrumbSegments.lastIndex
          Text(
            text = com.example.ui.localizedUiText(label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { navigateToDir(dir) }
              .padding(horizontal = 6.dp, vertical = 4.dp),
          )
          if (!isLast) {
            Text(com.example.ui.localizedUiText("/"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text(com.example.ui.localizedUiText("Filtrar en esta carpeta…")) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = if (searchQuery.isNotEmpty()) {
          {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"), modifier = Modifier.size(18.dp))
            }
          }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    // Status message feedback
    statusMessage?.let { msg ->
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(com.example.ui.localizedUiText(msg), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
          IconButton(onClick = { statusMessage = null }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar aviso"), modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // Clipboard bar for Copy / Move (single or batch)
    clipboard?.let { clip ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (clip.mode == FileClipboardMode.COPY) Icons.Filled.ContentCopy else Icons.AutoMirrored.Filled.DriveFileMove,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp),
          )
          val label = if (clip.sources.size == 1) clip.sources.first().name else com.example.ui.localizedUiText("${clip.sources.size} elementos")
          Text(
            text = com.example.ui.localizedUiText("${if (clip.mode == FileClipboardMode.COPY) "Copiar" else "Mover"}: $label"),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = { clipboard = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
          Button(
            enabled = permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS,
            onClick = {
              val targetDir = currentDir
              clipboard = null
              scope.launch {
                val okCount = withContext(Dispatchers.IO) {
                  var ok = 0
                  clip.sources.forEach { src ->
                    val success = runCatching {
                      val dest = uniqueTargetFile(targetDir, src.name)
                      if (clip.mode == FileClipboardMode.COPY) {
                        if (src.isDirectory) src.copyRecursively(dest, overwrite = false)
                        else src.copyTo(dest, overwrite = false)
                      } else {
                        if (!src.renameTo(dest)) {
                          if (src.isDirectory) src.copyRecursively(dest, overwrite = false)
                          else src.copyTo(dest, overwrite = false)
                          src.deleteRecursively()
                        }
                      }
                      true
                    }.getOrDefault(false)
                    if (success) ok++
                  }
                  ok
                }
                statusMessage = if (okCount > 0) "$okCount elemento(s) pegado(s) en ${targetDir.name}" else "No se pudo completar la operación"
                refreshTick++
              }
            },
          ) {
            Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Pegar"))
          }
        }
      }
    }

    // Content area
    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val gridCols = when {
        maxWidth >= 760.dp -> 4
        maxWidth >= 520.dp -> 3
        else -> 2
      }
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
      ) {
        if (selectedSection == DexFilesSection.APP_DOWNLOADS) {
          if (!permissionGranted) {
            item {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(com.example.ui.localizedUiText("Acceso a todos los archivos"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                  Text(
                    com.example.ui.localizedUiText("Activa el permiso para navegar todo el almacenamiento, crear carpetas o notas, mover, copiar, comprimir/extraer ZIP y compartir."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Button(onClick = { requestAllFilesAccess() }) {
                    Icon(Icons.Filled.SdStorage, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(com.example.ui.localizedUiText("Conceder permiso"))
                  }
                }
              }
            }
          }
          if (downloads.isEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = com.example.ui.localizedUiText("No hay descargas recientes en DexBrowser."),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(18.dp),
                )
              }
            }
          } else {
            items(downloads, key = { it.id }) { dl ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onOpenDownloadsTab() },
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(Icons.Filled.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(dl.fileName, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(com.example.ui.localizedUiText(dl.status), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }
        } else if (entries.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = com.example.ui.localizedUiText(if (searchQuery.isNotBlank()) "Sin resultados para «$searchQuery»." else "Esta carpeta está vacía."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        } else if (isGridView) {
          val rows = entries.chunked(gridCols)
          items(rows, key = { r -> r.joinToString("|") { it.file.absolutePath } }) { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              rowItems.forEach { entry ->
                val isSelected = entry.file.absolutePath in selectedPaths
                DexFileGridCard(
                  entry = entry,
                  selectionMode = selectionMode,
                  isSelected = isSelected,
                  onClick = {
                    if (selectionMode) toggleSelection(entry) else openEntry(entry)
                  },
                  onLongClick = {
                    selectionMode = true
                    selectedPaths = selectedPaths + entry.file.absolutePath
                  },
                  onOpenExternal = {
                    if (!entry.isDirectory && !openLocalFileExternal(context, entry.file)) {
                      statusMessage = "No hay app externa para abrir «${entry.name}»"
                    }
                  },
                  onShare = { shareLocalFiles(context, listOf(entry.file)) },
                  onCopy = { clipboard = FileClipboardBatch(listOf(entry.file), FileClipboardMode.COPY) },
                  onMove = { clipboard = FileClipboardBatch(listOf(entry.file), FileClipboardMode.MOVE) },
                  onCompress = {
                    zipOutputName = "${entry.file.nameWithoutExtension}.zip"
                    showZipNameDialog = listOf(entry.file)
                  },
                  onExtract = {
                    scope.launch {
                      val outFolder = uniqueTargetFile(currentDir, entry.file.nameWithoutExtension)
                      val extracted = withContext(Dispatchers.IO) {
                        runCatching { extractZipSafely(entry.file, outFolder) }.getOrDefault(-1)
                      }
                      statusMessage = if (extracted >= 0) "Extraídos $extracted archivos en «${outFolder.name}»"
                      else "No se pudo extraer el ZIP"
                      refreshTick++
                    }
                  },
                  onRename = { renamingEntry = entry; renameInput = entry.name },
                  onDelete = { deletingFiles = listOf(entry.file) },
                  onDetails = { infoEntry = entry },
                  modifier = Modifier.weight(1f),
                )
              }
              repeat(gridCols - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        } else {
          items(entries, key = { it.file.absolutePath }) { entry ->
            val isSelected = entry.file.absolutePath in selectedPaths
            DexFileListRow(
              entry = entry,
              selectionMode = selectionMode,
              isSelected = isSelected,
              onClick = {
                if (selectionMode) toggleSelection(entry) else openEntry(entry)
              },
              onLongClick = {
                selectionMode = true
                selectedPaths = selectedPaths + entry.file.absolutePath
              },
              onOpenExternal = {
                if (!entry.isDirectory && !openLocalFileExternal(context, entry.file)) {
                  statusMessage = "No hay app externa para abrir «${entry.name}»"
                }
              },
              onShare = { shareLocalFiles(context, listOf(entry.file)) },
              onCopy = { clipboard = FileClipboardBatch(listOf(entry.file), FileClipboardMode.COPY) },
              onMove = { clipboard = FileClipboardBatch(listOf(entry.file), FileClipboardMode.MOVE) },
              onCompress = {
                zipOutputName = "${entry.file.nameWithoutExtension}.zip"
                showZipNameDialog = listOf(entry.file)
              },
              onExtract = {
                scope.launch {
                  val outFolder = uniqueTargetFile(currentDir, entry.file.nameWithoutExtension)
                  val extracted = withContext(Dispatchers.IO) {
                    runCatching { extractZipSafely(entry.file, outFolder) }.getOrDefault(-1)
                  }
                  statusMessage = if (extracted >= 0) "Extraídos $extracted archivos en «${outFolder.name}»"
                  else "No se pudo extraer el ZIP"
                  refreshTick++
                }
              },
              onRename = { renamingEntry = entry; renameInput = entry.name },
              onDelete = { deletingFiles = listOf(entry.file) },
              onDetails = { infoEntry = entry },
            )
          }
        }
      }
    }
  }

  // Permission dialog on entry
  if (showPermissionDialog && !permissionGranted) {
    AlertDialog(
      onDismissRequest = { showPermissionDialog = false },
      icon = { Icon(Icons.Filled.SdStorage, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text(com.example.ui.localizedUiText("Acceso a todos los archivos")) },
      text = { Text(com.example.ui.localizedUiText("Concede el permiso de acceso a todos los archivos para explorar, crear carpetas o notas, mover, renombrar, comprimir/extraer ZIP y abrir documentos.")) },
      confirmButton = {
        Button(onClick = { showPermissionDialog = false; requestAllFilesAccess() }) {
          Text(com.example.ui.localizedUiText("Conceder permiso"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showPermissionDialog = false }) { Text(com.example.ui.localizedUiText("Ahora no")) }
      },
    )
  }

  // New folder dialog
  if (showNewFolderDialog) {
    AlertDialog(
      onDismissRequest = { showNewFolderDialog = false },
      title = { Text(com.example.ui.localizedUiText("Nueva carpeta")) },
      text = {
        OutlinedTextField(
          value = newFolderName,
          onValueChange = { newFolderName = it },
          label = { Text(com.example.ui.localizedUiText("Nombre de la carpeta")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          enabled = newFolderName.trim().isNotBlank(),
          onClick = {
            val clean = newFolderName.trim().replace('/', '_')
            val created = runCatching { File(currentDir, clean).mkdirs() }.getOrDefault(false)
            showNewFolderDialog = false
            statusMessage = if (created) "Carpeta «$clean» creada" else "No se pudo crear la carpeta"
            refreshTick++
          },
        ) {
          Text(com.example.ui.localizedUiText("Crear"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewFolderDialog = false }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // New text file dialog
  if (showNewFileDialog) {
    AlertDialog(
      onDismissRequest = { showNewFileDialog = false },
      title = { Text(com.example.ui.localizedUiText("Nuevo archivo de texto")) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = newFileName,
            onValueChange = { newFileName = it },
            label = { Text(com.example.ui.localizedUiText("Nombre (ej. notas.txt)")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = newFileContent,
            onValueChange = { newFileContent = it },
            label = { Text(com.example.ui.localizedUiText("Contenido")) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          enabled = newFileName.trim().isNotBlank(),
          onClick = {
            val clean = newFileName.trim().replace('/', '_')
            val target = uniqueTargetFile(currentDir, clean)
            val ok = runCatching {
              target.writeText(newFileContent, Charsets.UTF_8)
              true
            }.getOrDefault(false)
            showNewFileDialog = false
            statusMessage = if (ok) "Archivo «${target.name}» guardado" else "No se pudo guardar el archivo"
            refreshTick++
          },
        ) {
          Text(com.example.ui.localizedUiText("Guardar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewFileDialog = false }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // ZIP compress dialog
  showZipNameDialog?.let { targets ->
    AlertDialog(
      onDismissRequest = { showZipNameDialog = null },
      title = { Text(com.example.ui.localizedUiText("Comprimir en ZIP")) },
      text = {
        OutlinedTextField(
          value = zipOutputName,
          onValueChange = { zipOutputName = it },
          label = { Text(com.example.ui.localizedUiText("Nombre del archivo .zip")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          enabled = zipOutputName.trim().isNotBlank(),
          onClick = {
            val rawName = zipOutputName.trim().replace('/', '_')
            val finalName = if (rawName.endsWith(".zip", ignoreCase = true)) rawName else "$rawName.zip"
            val destZip = uniqueTargetFile(currentDir, finalName)
            showZipNameDialog = null
            clearSelection()
            scope.launch {
              val ok = withContext(Dispatchers.IO) { compressFilesToZip(targets, destZip) }
              statusMessage = if (ok) "Comprimido en «${destZip.name}»" else "No se pudo comprimir"
              refreshTick++
            }
          },
        ) {
          Text(com.example.ui.localizedUiText("Comprimir"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showZipNameDialog = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Rename dialog
  renamingEntry?.let { entry ->
    AlertDialog(
      onDismissRequest = { renamingEntry = null },
      title = { Text(com.example.ui.localizedUiText("Renombrar")) },
      text = {
        OutlinedTextField(
          value = renameInput,
          onValueChange = { renameInput = it },
          label = { Text(com.example.ui.localizedUiText("Nuevo nombre")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          enabled = renameInput.trim().isNotBlank() && renameInput.trim() != entry.name,
          onClick = {
            val clean = renameInput.trim().replace('/', '_')
            val target = File(entry.file.parentFile, clean)
            val ok = runCatching { !target.exists() && entry.file.renameTo(target) }.getOrDefault(false)
            renamingEntry = null
            statusMessage = if (ok) "Renombrado a «$clean»" else "No se pudo renombrar"
            refreshTick++
          },
        ) {
          Text(com.example.ui.localizedUiText("Guardar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { renamingEntry = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Delete confirmation (single or multiple)
  if (deletingFiles.isNotEmpty()) {
    val label = if (deletingFiles.size == 1) "«${deletingFiles.first().name}»" else com.example.ui.localizedUiText("${deletingFiles.size} elementos")
    AlertDialog(
      onDismissRequest = { deletingFiles = emptyList() },
      title = { Text(com.example.ui.localizedUiText("Eliminar $label")) },
      text = {
        Text(com.example.ui.localizedUiText("Se eliminarán de forma permanente los elementos seleccionados y su contenido."))
      },
      confirmButton = {
        Button(
          onClick = {
            val toDelete = deletingFiles
            deletingFiles = emptyList()
            clearSelection()
            scope.launch {
              val deletedCount = withContext(Dispatchers.IO) {
                toDelete.count { runCatching { it.deleteRecursively() }.getOrDefault(false) }
              }
              statusMessage = "Eliminados $deletedCount elemento(s)"
              refreshTick++
            }
          },
        ) {
          Text(com.example.ui.localizedUiText("Eliminar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { deletingFiles = emptyList() }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Details dialog
  infoEntry?.let { entry ->
    AlertDialog(
      onDismissRequest = { infoEntry = null },
      icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text(entry.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          val typeLabel = if (entry.isDirectory) com.example.ui.localizedUiText("Carpeta") else mimeForFile(entry.file)
          Text(com.example.ui.localizedUiText("Tipo: $typeLabel"), style = MaterialTheme.typography.bodySmall)
          Text(
            text = com.example.ui.localizedUiText(
              if (entry.isDirectory) "Contenido: ${entry.childCount} elementos" else "Tamaño: ${formatFileSize(entry.sizeBytes)}",
            ),
            style = MaterialTheme.typography.bodySmall,
          )
          Text(com.example.ui.localizedUiText("Modificado: ${formatFileDate(entry.lastModified)}"), style = MaterialTheme.typography.bodySmall)
          Text(com.example.ui.localizedUiText("Ruta: ${entry.file.absolutePath}"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      },
      confirmButton = {
        Button(onClick = { infoEntry = null }) { Text(com.example.ui.localizedUiText("Cerrar")) }
      },
    )
  }

  // In-app Text / Code preview dialog
  previewTextFile?.let { file ->
    val textContent by produceState<String?>(initialValue = null, file.absolutePath) {
      value = withContext(Dispatchers.IO) {
        runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
      }
    }
    Dialog(
      onDismissRequest = { previewTextFile = null },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
          .fillMaxWidth(0.94f)
          .heightIn(min = 320.dp, max = 620.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(file.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(
                text = formatFileSize(file.length()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = {
                textContent?.let { content ->
                  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  cm?.setPrimaryClip(ClipData.newPlainText(file.name, content))
                  statusMessage = "Texto copiado al portapapeles"
                }
              },
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = com.example.ui.localizedUiText("Copiar contenido"))
            }
            IconButton(onClick = { openLocalFileExternal(context, file) }) {
              Icon(Icons.Filled.OpenInNew, contentDescription = com.example.ui.localizedUiText("Abrir con otra app"))
            }
            IconButton(onClick = { previewTextFile = null }) {
              Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar visor"))
            }
          }
          HorizontalDivider()
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
          ) {
            Text(
              text = textContent ?: com.example.ui.localizedUiText("Cargando…"),
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            )
          }
        }
      }
    }
  }

  // In-app Media Player dialog (mobile mode fallback when Dex windowing is inactive)
  previewMediaFile?.let { (file, mediaType) ->
    Dialog(
      onDismissRequest = { previewMediaFile = null },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth(0.96f)
          .heightIn(min = 380.dp, max = 720.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceContainerHigh)
              .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${com.example.ui.localizedUiText(mediaType.label)} · ${file.name}",
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { shareLocalFiles(context, listOf(file)) }) {
              Icon(Icons.Filled.Share, contentDescription = com.example.ui.localizedUiText("Compartir"))
            }
            IconButton(onClick = { previewMediaFile = null }) {
              Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar"))
            }
          }
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            DesktopMediaWindowBody(
              filePath = file.absolutePath,
              mediaType = mediaType,
              onOpenExternal = { openLocalFileExternal(context, it) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FileThumbBox(
  entry: LocalFileEntry,
  modifier: Modifier = Modifier,
) {
  val thumb by produceState<Bitmap?>(initialValue = null, entry.file.absolutePath) {
    if (!entry.isDirectory && isImageFileName(entry.name)) {
      value = withContext(Dispatchers.IO) { loadLocalImageThumb(entry.file) }
    }
  }
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    contentAlignment = Alignment.Center,
  ) {
    val bmp = thumb
    if (bmp != null) {
      Image(
        bitmap = bmp.asImageBitmap(),
        contentDescription = entry.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Icon(
        imageVector = iconForFileName(entry.name, entry.isDirectory),
        contentDescription = null,
        tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FileActionsMenu(
  expanded: Boolean,
  entry: LocalFileEntry,
  onDismiss: () -> Unit,
  onOpen: () -> Unit,
  onOpenExternal: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onCompress: () -> Unit,
  onExtract: () -> Unit,
  onRename: () -> Unit,
  onDetails: () -> Unit,
  onDelete: () -> Unit,
) {
  DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Abrir")) }, leadingIcon = { Icon(Icons.Filled.FolderOpen, contentDescription = null) }, onClick = { onDismiss(); onOpen() })
    if (!entry.isDirectory) {
      DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Abrir con…")) }, leadingIcon = { Icon(Icons.Filled.OpenInNew, contentDescription = null) }, onClick = { onDismiss(); onOpenExternal() })
      DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Compartir")) }, leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) }, onClick = { onDismiss(); onShare() })
    }
    if (!entry.isDirectory && isZipFileName(entry.name)) {
      DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Extraer aquí")) }, leadingIcon = { Icon(Icons.Filled.Unarchive, contentDescription = null) }, onClick = { onDismiss(); onExtract() })
    }
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Comprimir (.zip)")) }, leadingIcon = { Icon(Icons.Filled.Archive, contentDescription = null) }, onClick = { onDismiss(); onCompress() })
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Copiar")) }, leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) }, onClick = { onDismiss(); onCopy() })
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Mover")) }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = null) }, onClick = { onDismiss(); onMove() })
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Renombrar")) }, leadingIcon = { Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = null) }, onClick = { onDismiss(); onRename() })
    DropdownMenuItem(text = { Text(com.example.ui.localizedUiText("Detalles")) }, leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) }, onClick = { onDismiss(); onDetails() })
    DropdownMenuItem(
      text = { Text(com.example.ui.localizedUiText("Eliminar"), color = MaterialTheme.colorScheme.error) },
      leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
      onClick = { onDismiss(); onDelete() },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DexFileListRow(
  entry: LocalFileEntry,
  selectionMode: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onOpenExternal: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onCompress: () -> Unit,
  onExtract: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onDetails: () -> Unit,
) {
  var showMenu by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .combinedClickable(onClick = onClick, onLongClick = onLongClick),
  ) {
    Row(
      modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      FileThumbBox(entry = entry, modifier = Modifier.size(44.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(entry.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          text = if (entry.isDirectory) {
            com.example.ui.localizedUiText("${entry.childCount} elementos · ${formatFileDate(entry.lastModified)}")
          } else {
            "${formatFileSize(entry.sizeBytes)} · ${formatFileDate(entry.lastModified)}"
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (selectionMode) {
        IconButton(onClick = onClick) {
          Icon(
            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = com.example.ui.localizedUiText(if (isSelected) "Seleccionado" else "Seleccionar"),
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Box {
          IconButton(onClick = { showMenu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = com.example.ui.localizedUiText("Opciones de ${entry.name}"))
          }
          FileActionsMenu(
            expanded = showMenu,
            entry = entry,
            onDismiss = { showMenu = false },
            onOpen = onClick,
            onOpenExternal = onOpenExternal,
            onShare = onShare,
            onCopy = onCopy,
            onMove = onMove,
            onCompress = onCompress,
            onExtract = onExtract,
            onRename = onRename,
            onDetails = onDetails,
            onDelete = onDelete,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DexFileGridCard(
  entry: LocalFileEntry,
  selectionMode: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onOpenExternal: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onCompress: () -> Unit,
  onExtract: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onDetails: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMenu by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .combinedClickable(onClick = onClick, onLongClick = onLongClick),
  ) {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Box {
        FileThumbBox(
          entry = entry,
          modifier = Modifier.fillMaxWidth().aspectRatio(1.2f),
        )
        if (selectionMode) {
          Icon(
            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp),
          )
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text(entry.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(
            text = if (entry.isDirectory) com.example.ui.localizedUiText("${entry.childCount} ítems") else formatFileSize(entry.sizeBytes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (!selectionMode) {
          Box {
            IconButton(onClick = { showMenu = true }) {
              Icon(Icons.Filled.MoreVert, contentDescription = com.example.ui.localizedUiText("Opciones de ${entry.name}"), modifier = Modifier.size(18.dp))
            }
            FileActionsMenu(
              expanded = showMenu,
              entry = entry,
              onDismiss = { showMenu = false },
              onOpen = onClick,
              onOpenExternal = onOpenExternal,
              onShare = onShare,
              onCopy = onCopy,
              onMove = onMove,
              onCompress = onCompress,
              onExtract = onExtract,
              onRename = onRename,
              onDetails = onDetails,
              onDelete = onDelete,
            )
          }
        }
      }
    }
  }
}
