package com.example.ui.components

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DownloadEntity
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PendingFileUploadRequest(
  val title: String,
  val isMultiple: Boolean,
  val mimeTypes: Array<String>,
  val onSelectUris: (List<Uri>) -> Unit,
  val onCancel: () -> Unit,
)

private data class InAppFileEntry(
  val id: String,
  val name: String,
  val uri: Uri,
  val mimeType: String,
  val sizeBytes: Long,
  val isDirectory: Boolean,
  val documentId: String? = null,
  val localFile: File? = null,
)

private data class FolderBreadcrumb(
  val treeUri: Uri,
  val docId: String,
  val label: String,
)

private fun pickerHasAllFilesAccess(context: Context): Boolean =
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    Environment.isExternalStorageManager()
  } else {
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
  }

private fun pickerLaunchAllFilesSettings(context: Context) {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    val launched = runCatching {
      context.startActivity(
        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}")),
      )
      true
    }.getOrDefault(false)
    if (!launched) {
      runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppFilePickerSheet(
  request: PendingFileUploadRequest,
  downloads: List<DownloadEntity>,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var refreshTick by remember { mutableStateOf(0) }
  var hasStorageAccess by remember { mutableStateOf(pickerHasAllFilesAccess(context)) }
  var activeLocalDir by remember { mutableStateOf<File?>(null) }

  val linkedRoots = remember(refreshTick) {
    context.contentResolver.persistedUriPermissions
      .filter { it.isReadPermission && DocumentsContract.isTreeUri(it.uri) }
      .map { perm ->
        val rootDocId = DocumentsContract.getTreeDocumentId(perm.uri)
        val label = rootDocId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Carpeta" }
        FolderBreadcrumb(treeUri = perm.uri, docId = rootDocId, label = label)
      }
  }

  val folderStack = remember { mutableStateListOf<FolderBreadcrumb>() }
  var selectedRootKey by remember { mutableStateOf("downloads") }
  var searchQuery by remember { mutableStateOf("") }
  var onlyMatchingType by remember(request) { mutableStateOf(request.mimeTypes.isNotEmpty()) }
  var selectedUris by remember(request) { mutableStateOf<List<Uri>>(emptyList()) }

  val storagePermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasStorageAccess = granted
    if (granted) {
      val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
      folderStack.clear()
      activeLocalDir = dl
      selectedRootKey = "local_downloads"
      refreshTick++
    }
  }

  DisposableEffect(lifecycleOwner) {
    val obs = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        val now = pickerHasAllFilesAccess(context)
        if (now != hasStorageAccess) {
          hasStorageAccess = now
          if (now) {
            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            folderStack.clear()
            activeLocalDir = dl
            selectedRootKey = "local_downloads"
          }
          refreshTick++
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(obs)
    onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
  }

  LaunchedEffect(hasStorageAccess, linkedRoots.size, downloads.size) {
    if (activeLocalDir == null && folderStack.isEmpty() && selectedRootKey == "downloads") {
      if (hasStorageAccess) {
        activeLocalDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        selectedRootKey = "local_downloads"
      } else if (downloads.isEmpty() && linkedRoots.isNotEmpty()) {
        val first = linkedRoots.first()
        selectedRootKey = first.treeUri.toString()
        folderStack.add(first)
      }
    }
  }

  val normalizedMimes = remember(request.mimeTypes) { normalizeMimeFilter(request.mimeTypes) }

  // Zero-permission SAF folder linker (lets Koma browse inside any chosen folder in-app thereafter)
  val linkFolderLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree(),
  ) { treeUri ->
    if (treeUri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          treeUri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      val docId = DocumentsContract.getTreeDocumentId(treeUri)
      val label = docId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Carpeta" }
      folderStack.clear()
      folderStack.add(FolderBreadcrumb(treeUri = treeUri, docId = docId, label = label))
      selectedRootKey = treeUri.toString()
      refreshTick++
    }
  }

  // Zero-permission Photo Picker & Document shortcuts inside the sheet
  val singleMediaLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) request.onSelectUris(listOf(uri))
  }
  val multiMediaLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(),
  ) { uris ->
    if (uris.isNotEmpty()) request.onSelectUris(uris)
  }
  val singleDocLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) request.onSelectUris(listOf(uri))
  }
  val multiDocLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenMultipleDocuments(),
  ) { uris ->
    if (uris.isNotEmpty()) request.onSelectUris(uris)
  }

  val currentFolder = folderStack.lastOrNull()
  val rootStorage = remember { Environment.getExternalStorageDirectory() }
  val entries by produceState<List<InAppFileEntry>>(
    initialValue = emptyList(),
    currentFolder,
    activeLocalDir,
    downloads,
    refreshTick,
  ) {
    value = withContext(Dispatchers.IO) {
      val local = activeLocalDir
      when {
        local != null -> queryLocalDirectory(context, local)
        currentFolder != null -> queryTreeChildren(context.contentResolver, currentFolder.treeUri, currentFolder.docId)
        else -> buildDownloadsEntries(context.contentResolver, downloads)
      }
    }
  }

  val filteredEntries = remember(entries, searchQuery, onlyMatchingType, request.mimeTypes) {
    val q = searchQuery.trim().lowercase()
    entries.filter { entry ->
      val matchesSearch = q.isEmpty() || entry.name.lowercase().contains(q)
      val matchesMime = !onlyMatchingType || entry.isDirectory || matchesAcceptedMime(entry.mimeType, entry.name, request.mimeTypes)
      matchesSearch && matchesMime
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 400.dp, max = 640.dp)
        .navigationBarsPadding(),
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 12.dp, end = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val canGoUpLocal = activeLocalDir != null && activeLocalDir!!.absolutePath != rootStorage.absolutePath
        if (canGoUpLocal || folderStack.size > 1) {
          IconButton(
            onClick = {
              if (canGoUpLocal) {
                val parent = activeLocalDir?.parentFile
                if (parent != null && parent.absolutePath.startsWith(rootStorage.absolutePath)) {
                  activeLocalDir = parent
                }
              } else {
                folderStack.removeAt(folderStack.lastIndex)
              }
            },
            modifier = Modifier.testTag("file_picker_up_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Subir carpeta")
          }
        } else {
          Icon(
            imageVector = Icons.Filled.FolderOpen,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp).size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = activeLocalDir?.name?.ifBlank { "Almacenamiento" } ?: currentFolder?.label ?: request.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (request.isMultiple) {
              "Explorador interno de DexBrowser · Selección múltiple"
            } else {
              "Explorador interno de DexBrowser"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("file_picker_close_button")) {
          Icon(Icons.Filled.Close, contentDescription = "Cancelar")
        }
      }

      // Source chips (Downloads, Linked Folders, + Link folder, Gallery, Device)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (hasStorageAccess) {
          val quickDirs = remember {
            listOf(
              "local_downloads" to ("Descargas" to Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)),
              "local_images" to ("Imágenes" to Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)),
              "local_docs" to ("Documentos" to Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)),
              "local_root" to ("Todo" to Environment.getExternalStorageDirectory()),
            )
          }
          quickDirs.forEach { (key, pair) ->
            val (label, dir) = pair
            FilterChip(
              selected = activeLocalDir?.absolutePath == dir.absolutePath,
              onClick = {
                folderStack.clear()
                activeLocalDir = dir
                selectedRootKey = key
              },
              label = { Text(label) },
              leadingIcon = { Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
          }
        } else {
          FilterChip(
            selected = false,
            onClick = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pickerLaunchAllFilesSettings(context)
              } else {
                storagePermLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
              }
            },
            label = { Text("Acceso completo") },
            leadingIcon = { Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp)) },
          )
        }
        FilterChip(
          selected = activeLocalDir == null && currentFolder == null,
          onClick = {
            activeLocalDir = null
            folderStack.clear()
            selectedRootKey = "downloads"
          },
          label = { Text("Dex (${downloads.size})") },
          leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp)) },
        )
        linkedRoots.forEach { root ->
          FilterChip(
            selected = activeLocalDir == null && currentFolder?.treeUri == root.treeUri,
            onClick = {
              activeLocalDir = null
              folderStack.clear()
              folderStack.add(root)
              selectedRootKey = root.treeUri.toString()
            },
            label = { Text(root.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
          )
        }
        FilterChip(
          selected = false,
          onClick = {
            activeLocalDir = null
            linkFolderLauncher.launch(null)
          },
          label = { Text("Vincular carpeta") },
          leadingIcon = { Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp)) },
          modifier = Modifier.testTag("file_picker_link_folder"),
        )
        FilterChip(
          selected = false,
          onClick = {
            val mediaReq = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
            if (request.isMultiple) multiMediaLauncher.launch(mediaReq) else singleMediaLauncher.launch(mediaReq)
          },
          label = { Text("Galería") },
          leadingIcon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
          modifier = Modifier.testTag("file_picker_gallery"),
        )
        FilterChip(
          selected = false,
          onClick = {
            if (request.isMultiple) multiDocLauncher.launch(normalizedMimes) else singleDocLauncher.launch(normalizedMimes)
          },
          label = { Text("Otros") },
          leadingIcon = { Icon(Icons.Filled.InsertDriveFile, contentDescription = null, modifier = Modifier.size(16.dp)) },
          modifier = Modifier.testTag("file_picker_other"),
        )
      }

      // Search & MIME filter
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Buscar archivo…") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("file_picker_search"),
        )
        if (request.mimeTypes.isNotEmpty()) {
          FilterChip(
            selected = onlyMatchingType,
            onClick = { onlyMatchingType = !onlyMatchingType },
            label = { Text(if (onlyMatchingType) "Filtro" else "Todo") },
          )
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(top = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      )

      // File list inside Koma
      if (filteredEntries.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Filled.FolderOpen,
              contentDescription = null,
              modifier = Modifier.size(44.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = if (currentFolder == null && linkedRoots.isEmpty()) {
                "No hay descargas recientes en DexBrowser"
              } else {
                "No se encontraron archivos aquí"
              },
              style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Vincula una carpeta para navegar tus archivos dentro de DexBrowser, o abre Galería.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(onClick = { linkFolderLauncher.launch(null) }) {
                Text("Vincular carpeta")
              }
              TextButton(
                onClick = {
                  val mediaReq = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                  if (request.isMultiple) multiMediaLauncher.launch(mediaReq) else singleMediaLauncher.launch(mediaReq)
                },
              ) {
                Text("Galería")
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(filteredEntries, key = { it.id }) { entry ->
            val isSelected = entry.uri in selectedUris
            InAppFileRow(
              entry = entry,
              isMultiple = request.isMultiple,
              isSelected = isSelected,
              onClick = {
                if (entry.isDirectory && entry.localFile != null) {
                  activeLocalDir = entry.localFile
                } else if (entry.isDirectory && currentFolder != null && entry.documentId != null) {
                  folderStack.add(
                    FolderBreadcrumb(
                      treeUri = currentFolder.treeUri,
                      docId = entry.documentId,
                      label = entry.name,
                    ),
                  )
                } else if (request.isMultiple) {
                  selectedUris = if (isSelected) {
                    selectedUris - entry.uri
                  } else {
                    selectedUris + entry.uri
                  }
                } else {
                  request.onSelectUris(listOf(entry.uri))
                }
              },
            )
          }
        }
      }

      if (request.isMultiple) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (selectedUris.isEmpty()) "Ningún archivo seleccionado" else "${selectedUris.size} seleccionado(s)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = { request.onSelectUris(selectedUris) },
            enabled = selectedUris.isNotEmpty(),
            modifier = Modifier.testTag("file_picker_confirm_multiple"),
          ) {
            Text("Subir (${selectedUris.size})")
          }
        }
      }
    }
  }
}

@Composable
private fun InAppFileRow(
  entry: InAppFileEntry,
  isMultiple: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val context = LocalContext.current
  val thumbnail by produceState<Bitmap?>(initialValue = null, entry.uri, entry.mimeType) {
    if (!entry.isDirectory && entry.mimeType.startsWith("image/", ignoreCase = true)) {
      value = withContext(Dispatchers.IO) { loadFileThumbnail(context.contentResolver, entry.uri) }
    }
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isSelected) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surface
    },
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .testTag("in_app_file_row"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
      ) {
        val thumb = thumbnail
        if (thumb != null) {
          val img = remember(thumb) { thumb.asImageBitmap() }
          Image(
            bitmap = img,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Icon(
            imageVector = when {
              entry.isDirectory -> Icons.Filled.Folder
              entry.mimeType.startsWith("image/") -> Icons.Filled.Image
              entry.mimeType.startsWith("video/") -> Icons.Filled.VideoFile
              entry.mimeType.startsWith("audio/") -> Icons.Filled.AudioFile
              entry.mimeType.contains("pdf") || entry.mimeType.startsWith("text/") -> Icons.Filled.Description
              else -> Icons.Filled.InsertDriveFile
            },
            contentDescription = null,
            tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = entry.name,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (entry.isDirectory) {
            "Carpeta"
          } else {
            val sizeText = formatFileSize(entry.sizeBytes)
            val shortMime = entry.mimeType.substringAfter('/').uppercase(Locale.ROOT)
            if (sizeText.isNotEmpty()) "$shortMime · $sizeText" else shortMime
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (entry.isDirectory) {
        Icon(
          imageVector = Icons.Filled.ChevronRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else if (isMultiple) {
        Icon(
          imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
          contentDescription = if (isSelected) "Seleccionado" else "Seleccionar",
          tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

private fun queryTreeChildren(
  resolver: ContentResolver,
  treeUri: Uri,
  parentDocId: String,
): List<InAppFileEntry> {
  val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
  val projection = arrayOf(
    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
    DocumentsContract.Document.COLUMN_MIME_TYPE,
    DocumentsContract.Document.COLUMN_SIZE,
  )
  val out = mutableListOf<InAppFileEntry>()
  runCatching {
    resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
      val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
      val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
      val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
      val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
      while (cursor.moveToNext()) {
        val docId = cursor.getString(idCol) ?: continue
        val name = cursor.getString(nameCol) ?: docId
        val mime = cursor.getString(mimeCol) ?: "application/octet-stream"
        val size = if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol) else -1L
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
        out.add(
          InAppFileEntry(
            id = docUri.toString(),
            name = name,
            uri = docUri,
            mimeType = mime,
            sizeBytes = size,
            isDirectory = isDir,
            documentId = docId,
          ),
        )
      }
    }
  }
  return out.sortedWith(compareByDescending<InAppFileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
}

private fun queryLocalDirectory(
  context: Context,
  dir: File,
): List<InAppFileEntry> {
  return runCatching {
    dir.listFiles()
      ?.filter { !it.name.startsWith(".") }
      ?.map { f ->
        val ext = f.extension.lowercase(Locale.ROOT)
        val mime = if (f.isDirectory) DocumentsContract.Document.MIME_TYPE_DIR
        else MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
        val uri = if (f.isDirectory) Uri.fromFile(f) else {
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
        }
        InAppFileEntry(
          id = f.absolutePath,
          name = f.name,
          uri = uri,
          mimeType = mime,
          sizeBytes = if (f.isDirectory) 0L else f.length(),
          isDirectory = f.isDirectory,
          localFile = f,
        )
      }
      ?.sortedWith(compareByDescending<InAppFileEntry> { it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) })
      ?: emptyList()
  }.getOrDefault(emptyList())
}

private fun buildDownloadsEntries(
  resolver: ContentResolver,
  downloads: List<DownloadEntity>,
): List<InAppFileEntry> {
  return downloads.mapNotNull { dl ->
    val uriStr = dl.localUri ?: return@mapNotNull null
    val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return@mapNotNull null
    val exists = when (uri.scheme) {
      "file" -> uri.path?.let { File(it).exists() } == true
      "content" -> runCatching { resolver.openAssetFileDescriptor(uri, "r")?.use { true } == true }.getOrDefault(false)
      else -> false
    }
    if (!exists) return@mapNotNull null
    InAppFileEntry(
      id = "dl_${dl.id}",
      name = dl.fileName,
      uri = uri,
      mimeType = dl.mimeType.ifBlank { "application/octet-stream" },
      sizeBytes = dl.contentLength,
      isDirectory = false,
    )
  }
}

private fun loadFileThumbnail(resolver: ContentResolver, uri: Uri): Bitmap? {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    runCatching {
      DocumentsContract.getDocumentThumbnail(resolver, uri, Point(112, 112), null)
    }.getOrNull()?.let { return it }
  }
  return runCatching {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    val maxDim = maxOf(opts.outWidth, opts.outHeight)
    val sample = if (maxDim > 160) (maxDim / 128).coerceAtLeast(1) else 1
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
  }.getOrNull()
}

private fun normalizeMimeFilter(raw: Array<String>): Array<String> {
  if (raw.isEmpty()) return arrayOf("*/*")
  val mapped = raw.mapNotNull { token ->
    val t = token.trim().lowercase()
    when {
      t.isBlank() -> null
      t.contains('/') -> t
      t == ".jpg" || t == ".jpeg" -> "image/jpeg"
      t == ".png" -> "image/png"
      t == ".webp" -> "image/webp"
      t == ".gif" -> "image/gif"
      t == ".pdf" -> "application/pdf"
      t == ".txt" -> "text/plain"
      t == ".json" -> "application/json"
      t == ".zip" -> "application/zip"
      t == ".xpi" -> "application/x-xpinstall"
      t == ".mp4" -> "video/mp4"
      t == ".mp3" -> "audio/mpeg"
      else -> "*/*"
    }
  }.distinct()
  return if (mapped.isEmpty() || "*/*" in mapped) arrayOf("*/*") else mapped.toTypedArray()
}

private fun matchesAcceptedMime(actualMime: String, fileName: String, accepted: Array<String>): Boolean {
  if (accepted.isEmpty()) return true
  val lowerMime = actualMime.lowercase()
  val lowerName = fileName.lowercase()
  return accepted.any { raw ->
    val token = raw.trim().lowercase()
    when {
      token.isBlank() || token == "*/*" -> true
      token.startsWith(".") -> lowerName.endsWith(token)
      token.endsWith("/*") -> lowerMime.startsWith(token.removeSuffix("*"))
      else -> lowerMime == token
    }
  }
}

private fun formatFileSize(bytes: Long): String {
  if (bytes <= 0L) return ""
  return when {
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
    else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
  }
}
