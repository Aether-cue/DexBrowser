package com.example.ui.components

import android.Manifest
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AudioFile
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
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.DownloadEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

private data class FileClipboardItem(
  val source: File,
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
    "pdf", "txt", "md", "doc", "docx", "json", "xml", "csv", "log" -> Icons.Filled.Description
    else -> Icons.AutoMirrored.Filled.InsertDriveFile
  }
}

private fun loadLocalImageThumb(file: File, maxDim: Int = 180): Bitmap? = runCatching {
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

private fun openLocalFile(context: Context, file: File) {
  runCatching {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, mimeForFile(file))
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(intent)
  }
}

private fun shareLocalFile(context: Context, file: File) {
  runCatching {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = mimeForFile(file)
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir ${file.name}"))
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
  var showHidden by remember { mutableStateOf(false) }
  var isGridView by remember { mutableStateOf(false) }
  var refreshTick by remember { mutableStateOf(0) }
  var statusMessage by remember { mutableStateOf<String?>(null) }

  // File operation dialogs & clipboard
  var clipboard by remember { mutableStateOf<FileClipboardItem?>(null) }
  var showNewFolderDialog by remember { mutableStateOf(false) }
  var newFolderName by remember { mutableStateOf("") }
  var renamingEntry by remember { mutableStateOf<LocalFileEntry?>(null) }
  var renameInput by remember { mutableStateOf("") }
  var deletingEntry by remember { mutableStateOf<LocalFileEntry?>(null) }
  var infoEntry by remember { mutableStateOf<LocalFileEntry?>(null) }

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

  // Breadcrumb segments relative to storage root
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Top Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS && currentDir.absolutePath != rootStorageDir.absolutePath) {
        IconButton(
          onClick = {
            val parent = currentDir.parentFile
            if (parent != null && parent.absolutePath.startsWith(rootStorageDir.absolutePath)) {
              currentDirState.value = parent
            }
          },
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Carpeta superior")
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Archivos",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        Text(
          text = if (permissionGranted) {
            if (selectedSection == DexFilesSection.APP_DOWNLOADS) "${downloads.size} descargas de Dex"
            else "${entries.size} elementos"
          } else {
            "Permiso pendiente para almacenamiento completo"
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS) {
        IconButton(
          onClick = {
            newFolderName = ""
            showNewFolderDialog = true
          },
          modifier = Modifier.testTag("files_new_folder_button"),
        ) {
          Icon(Icons.Filled.CreateNewFolder, contentDescription = "Nueva carpeta")
        }
        IconButton(onClick = { isGridView = !isGridView }) {
          Icon(
            imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
            contentDescription = if (isGridView) "Vista de lista" else "Vista de cuadrícula",
          )
        }
        IconButton(onClick = { showHidden = !showHidden }) {
          Icon(
            imageVector = if (showHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            contentDescription = if (showHidden) "Ocultar archivos ocultos" else "Mostrar archivos ocultos",
            tint = if (showHidden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box {
          IconButton(onClick = { showSortMenu = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Ordenar")
          }
          DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false },
          ) {
            FileSortMode.entries.forEach { mode ->
              DropdownMenuItem(
                text = { Text(mode.label, fontWeight = if (sortMode == mode) FontWeight.Bold else FontWeight.Normal) },
                onClick = {
                  sortMode = mode
                  showSortMenu = false
                },
              )
            }
          }
        }
      }
      TextButton(onClick = { openFileLauncher.launch(arrayOf("*/*")) }) {
        Text("Abrir")
      }
      if (!permissionGranted) {
        Button(
          onClick = { requestAllFilesAccess() },
          modifier = Modifier.testTag("files_request_all_access_button"),
        ) {
          Text("Permitir")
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
            Text("Almacenamiento interno", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Text(
              text = "${formatFileSize(free)} libres de ${formatFileSize(total)}",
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
              selectedSection = sec
            } else if (!permissionGranted) {
              requestAllFilesAccess()
            } else {
              selectedSection = sec
              sectionDirFor(sec)?.let { dir ->
                if (!dir.exists()) dir.mkdirs()
                currentDirState.value = dir
              }
            }
          },
          label = { Text(if (sec == DexFilesSection.APP_DOWNLOADS) "Dex (${downloads.size})" else sec.label) },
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
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { currentDirState.value = dir }
              .padding(horizontal = 6.dp, vertical = 4.dp),
          )
          if (!isLast) {
            Text("/", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Filtrar en esta carpeta…") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = if (searchQuery.isNotEmpty()) {
          {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda", modifier = Modifier.size(18.dp))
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
          Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
          IconButton(onClick = { statusMessage = null }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Cerrar aviso", modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // Clipboard bar for Copy / Move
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
          Text(
            text = "${if (clip.mode == FileClipboardMode.COPY) "Copiar" else "Mover"}: ${clip.source.name}",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = { clipboard = null }) { Text("Cancelar") }
          Button(
            enabled = permissionGranted && selectedSection != DexFilesSection.APP_DOWNLOADS,
            onClick = {
              val targetDir = currentDir
              clipboard = null
              scope.launch {
                val ok = withContext(Dispatchers.IO) {
                  runCatching {
                    val dest = uniqueTargetFile(targetDir, clip.source.name)
                    if (clip.mode == FileClipboardMode.COPY) {
                      if (clip.source.isDirectory) clip.source.copyRecursively(dest, overwrite = false)
                      else clip.source.copyTo(dest, overwrite = false)
                    } else {
                      if (!clip.source.renameTo(dest)) {
                        if (clip.source.isDirectory) clip.source.copyRecursively(dest, overwrite = false)
                        else clip.source.copyTo(dest, overwrite = false)
                        clip.source.deleteRecursively()
                      }
                    }
                    true
                  }.getOrDefault(false)
                }
                statusMessage = if (ok) "Operación completada en ${targetDir.name}" else "No se pudo completar la operación"
                refreshTick++
              }
            },
          ) {
            Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Pegar")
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
                  Text("Acceso a todos los archivos", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                  Text(
                    "Activa el permiso para navegar todo el almacenamiento, crear carpetas, mover, renombrar, copiar y compartir archivos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Button(onClick = { requestAllFilesAccess() }) {
                    Icon(Icons.Filled.SdStorage, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Conceder permiso")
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
                  text = "No hay descargas recientes en DexBrowser.",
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
                    Text(dl.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                text = if (searchQuery.isNotBlank()) "Sin resultados para «$searchQuery»." else "Esta carpeta está vacía.",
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
                DexFileGridCard(
                  entry = entry,
                  onOpen = {
                    if (entry.isDirectory) currentDirState.value = entry.file
                    else openLocalFile(context, entry.file)
                  },
                  onShare = { shareLocalFile(context, entry.file) },
                  onCopy = { clipboard = FileClipboardItem(entry.file, FileClipboardMode.COPY) },
                  onMove = { clipboard = FileClipboardItem(entry.file, FileClipboardMode.MOVE) },
                  onRename = { renamingEntry = entry; renameInput = entry.name },
                  onDelete = { deletingEntry = entry },
                  onDetails = { infoEntry = entry },
                  modifier = Modifier.weight(1f),
                )
              }
              repeat(gridCols - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        } else {
          items(entries, key = { it.file.absolutePath }) { entry ->
            DexFileListRow(
              entry = entry,
              onOpen = {
                if (entry.isDirectory) currentDirState.value = entry.file
                else openLocalFile(context, entry.file)
              },
              onShare = { shareLocalFile(context, entry.file) },
              onCopy = { clipboard = FileClipboardItem(entry.file, FileClipboardMode.COPY) },
              onMove = { clipboard = FileClipboardItem(entry.file, FileClipboardMode.MOVE) },
              onRename = { renamingEntry = entry; renameInput = entry.name },
              onDelete = { deletingEntry = entry },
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
      title = { Text("Acceso a todos los archivos") },
      text = { Text("Concede el permiso de acceso a todos los archivos para explorar, crear carpetas, mover, renombrar y abrir documentos desde Archivos.") },
      confirmButton = {
        Button(onClick = { showPermissionDialog = false; requestAllFilesAccess() }) {
          Text("Conceder permiso")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPermissionDialog = false }) { Text("Ahora no") }
      },
    )
  }

  // New folder dialog
  if (showNewFolderDialog) {
    AlertDialog(
      onDismissRequest = { showNewFolderDialog = false },
      title = { Text("Nueva carpeta") },
      text = {
        OutlinedTextField(
          value = newFolderName,
          onValueChange = { newFolderName = it },
          label = { Text("Nombre de la carpeta") },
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
          Text("Crear")
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancelar") }
      },
    )
  }

  // Rename dialog
  renamingEntry?.let { entry ->
    AlertDialog(
      onDismissRequest = { renamingEntry = null },
      title = { Text("Renombrar") },
      text = {
        OutlinedTextField(
          value = renameInput,
          onValueChange = { renameInput = it },
          label = { Text("Nuevo nombre") },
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
          Text("Guardar")
        }
      },
      dismissButton = {
        TextButton(onClick = { renamingEntry = null }) { Text("Cancelar") }
      },
    )
  }

  // Delete confirmation
  deletingEntry?.let { entry ->
    AlertDialog(
      onDismissRequest = { deletingEntry = null },
      title = { Text("Eliminar «${entry.name}»") },
      text = {
        Text(
          if (entry.isDirectory) "Se eliminará esta carpeta y todo su contenido de forma permanente."
          else "Se eliminará este archivo de forma permanente.",
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val ok = runCatching { entry.file.deleteRecursively() }.getOrDefault(false)
            deletingEntry = null
            statusMessage = if (ok) "Eliminado «${entry.name}»" else "No se pudo eliminar"
            refreshTick++
          },
        ) {
          Text("Eliminar")
        }
      },
      dismissButton = {
        TextButton(onClick = { deletingEntry = null }) { Text("Cancelar") }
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
          Text("Tipo: ${if (entry.isDirectory) "Carpeta" else mimeForFile(entry.file)}", style = MaterialTheme.typography.bodySmall)
          Text(
            text = if (entry.isDirectory) "Contenido: ${entry.childCount} elementos" else "Tamaño: ${formatFileSize(entry.sizeBytes)}",
            style = MaterialTheme.typography.bodySmall,
          )
          Text("Modificado: ${formatFileDate(entry.lastModified)}", style = MaterialTheme.typography.bodySmall)
          Text("Ruta: ${entry.file.absolutePath}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      },
      confirmButton = {
        Button(onClick = { infoEntry = null }) { Text("Cerrar") }
      },
    )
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
  isDirectory: Boolean,
  onDismiss: () -> Unit,
  onOpen: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onRename: () -> Unit,
  onDetails: () -> Unit,
  onDelete: () -> Unit,
) {
  DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
    DropdownMenuItem(text = { Text("Abrir") }, leadingIcon = { Icon(Icons.Filled.FolderOpen, contentDescription = null) }, onClick = { onDismiss(); onOpen() })
    if (!isDirectory) {
      DropdownMenuItem(text = { Text("Compartir") }, leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) }, onClick = { onDismiss(); onShare() })
    }
    DropdownMenuItem(text = { Text("Copiar") }, leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) }, onClick = { onDismiss(); onCopy() })
    DropdownMenuItem(text = { Text("Mover") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = null) }, onClick = { onDismiss(); onMove() })
    DropdownMenuItem(text = { Text("Renombrar") }, leadingIcon = { Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = null) }, onClick = { onDismiss(); onRename() })
    DropdownMenuItem(text = { Text("Detalles") }, leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) }, onClick = { onDismiss(); onDetails() })
    DropdownMenuItem(
      text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
      leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
      onClick = { onDismiss(); onDelete() },
    )
  }
}

@Composable
private fun DexFileListRow(
  entry: LocalFileEntry,
  onOpen: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onDetails: () -> Unit,
) {
  var showMenu by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onOpen),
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
            "${entry.childCount} elementos · ${formatFileDate(entry.lastModified)}"
          } else {
            "${formatFileSize(entry.sizeBytes)} · ${formatFileDate(entry.lastModified)}"
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box {
        IconButton(onClick = { showMenu = true }) {
          Icon(Icons.Filled.MoreVert, contentDescription = "Opciones de ${entry.name}")
        }
        FileActionsMenu(
          expanded = showMenu,
          isDirectory = entry.isDirectory,
          onDismiss = { showMenu = false },
          onOpen = onOpen,
          onShare = onShare,
          onCopy = onCopy,
          onMove = onMove,
          onRename = onRename,
          onDetails = onDetails,
          onDelete = onDelete,
        )
      }
    }
  }
}

@Composable
private fun DexFileGridCard(
  entry: LocalFileEntry,
  onOpen: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onDetails: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMenu by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onOpen),
  ) {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      FileThumbBox(
        entry = entry,
        modifier = Modifier.fillMaxWidth().aspectRatio(1.2f),
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text(entry.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(
            text = if (entry.isDirectory) "${entry.childCount} ítems" else formatFileSize(entry.sizeBytes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box {
          IconButton(onClick = { showMenu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Opciones de ${entry.name}", modifier = Modifier.size(18.dp))
          }
          FileActionsMenu(
            expanded = showMenu,
            isDirectory = entry.isDirectory,
            onDismiss = { showMenu = false },
            onOpen = onOpen,
            onShare = onShare,
            onCopy = onCopy,
            onMove = onMove,
            onRename = onRename,
            onDetails = onDetails,
            onDelete = onDelete,
          )
        }
      }
    }
  }
}
