package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActiveDownloadProgress
import com.example.data.BookmarkEntity
import com.example.data.DownloadEntity
import com.example.data.HistoryEntity
import com.example.engine.DownloadController
import com.example.engine.UrlUtils
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
  bookmarks: List<BookmarkEntity>,
  onOpenUrl: (String) -> Unit,
  onAdd: (String, String, String) -> Unit,
  onEdit: (Long, String, String, String) -> Unit,
  onDelete: (BookmarkEntity) -> Unit,
  onImportHtml: () -> Unit = {},
  onExportHtml: () -> Unit = {},
  onBack: () -> Unit,
  embeddedInWindow: Boolean = false,
) {
  if (!embeddedInWindow) {
    BackHandler { onBack() }
  }

  var showEditor by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<BookmarkEntity?>(null) }
  var selectedFolder by remember { mutableStateOf<String?>(null) }
  var query by remember { mutableStateOf("") }

  val folders = remember(bookmarks) {
    bookmarks.map { it.folder.ifBlank { "General" } }.distinct().sorted()
  }
  val filtered = remember(bookmarks, selectedFolder, query) {
    val q = query.trim().lowercase()
    bookmarks.filter { bm ->
      val folderOk = selectedFolder == null || bm.folder.ifBlank { "General" } == selectedFolder
      val queryOk = q.isEmpty() || bm.title.lowercase().contains(q) || bm.url.lowercase().contains(q)
      folderOk && queryOk
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(com.example.ui.localizedUiText("Marcadores"), style = MaterialTheme.typography.titleLarge)
            if (bookmarks.isNotEmpty()) {
              Text(
                text = com.example.ui.localizedUiText("${bookmarks.size} guardados"),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        navigationIcon = {
          if (!embeddedInWindow) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("bookmarks_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
            }
          }
        },
        actions = {
          IconButton(onClick = onImportHtml, modifier = Modifier.testTag("bookmarks_import_html_button")) {
            Icon(Icons.Filled.FileUpload, contentDescription = com.example.ui.localizedUiText("Importar marcadores HTML"))
          }
          if (bookmarks.isNotEmpty()) {
            IconButton(onClick = onExportHtml, modifier = Modifier.testTag("bookmarks_export_html_button")) {
              Icon(Icons.Filled.FileDownload, contentDescription = com.example.ui.localizedUiText("Exportar marcadores HTML"))
            }
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editing = null
          showEditor = true
        },
        modifier = Modifier.testTag("bookmarks_add_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = com.example.ui.localizedUiText("Nuevo marcador"))
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .animateContentSize(),
      ) {
        if (bookmarks.isNotEmpty()) {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(com.example.ui.localizedUiText("Buscar en marcadores…")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotBlank()) {
              {
                IconButton(onClick = { query = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"))
                }
              }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }

        if (folders.size > 1) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              FilterChip(
                selected = selectedFolder == null,
                onClick = { selectedFolder = null },
                label = { Text(com.example.ui.localizedUiText("Todas (${bookmarks.size})")) },
              )
            }
            items(folders) { folder ->
              FilterChip(
                selected = selectedFolder == folder,
                onClick = { selectedFolder = if (selectedFolder == folder) null else folder },
                label = { Text(folder) },
              )
            }
          }
        }

        if (filtered.isEmpty()) {
          EmptyStateBox(
            icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(44.dp)) },
            message = if (bookmarks.isEmpty()) {
              "Aún no tienes marcadores guardados. Puedes añadir uno o importar un archivo HTML."
            } else {
              "Ningún marcador coincide con tu filtro."
            },
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(filtered, key = { it.id }) { bm ->
              val interaction = rememberKomaInteraction()
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
                modifier = Modifier
                  .animateItem()
                  .fillMaxWidth()
                  .komaBouncyScale(interaction, pressedScale = 0.98f)
                  .clip(RoundedCornerShape(18.dp))
                  .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                  ) { onOpenUrl(bm.url) },
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(bm.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                      "${bm.folder.ifBlank { "General" }} · ${UrlUtils.displayHost(bm.url).ifBlank { bm.url }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(onClick = { editing = bm; showEditor = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar"))
                  }
                  IconButton(onClick = { onDelete(bm) }) {
                    Icon(Icons.Filled.Delete, contentDescription = com.example.ui.localizedUiText("Eliminar"))
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showEditor) {
    BookmarkEditorDialog(
      initialTitle = editing?.title.orEmpty(),
      initialUrl = editing?.url.orEmpty(),
      initialFolder = editing?.folder ?: "General",
      onDismiss = { showEditor = false },
      onSave = { title, url, folder ->
        val current = editing
        if (current != null) onEdit(current.id, title, url, folder)
        else onAdd(title, url, folder)
        showEditor = false
      },
    )
  }
}

@Composable
fun BookmarkEditorDialog(
  initialTitle: String,
  initialUrl: String,
  initialFolder: String = "General",
  onDismiss: () -> Unit,
  onSave: (title: String, url: String, folder: String) -> Unit,
) {
  var title by remember { mutableStateOf(initialTitle) }
  var url by remember { mutableStateOf(initialUrl) }
  var folder by remember { mutableStateOf(initialFolder) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = { Text(com.example.ui.localizedUiText(if (initialUrl.isBlank()) "Nuevo marcador" else "Guardar marcador"), style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(com.example.ui.localizedUiText("Título")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = url,
          onValueChange = { url = it },
          label = { Text(com.example.ui.localizedUiText("Dirección URL")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = folder,
          onValueChange = { folder = it },
          label = { Text(com.example.ui.localizedUiText("Carpeta")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(onClick = { if (url.isNotBlank()) onSave(title.trim(), url.trim(), folder.trim().ifBlank { "General" }) }) {
        Text(com.example.ui.localizedUiText("Guardar"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cancelar")) }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  history: List<HistoryEntity>,
  onOpenUrl: (String) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onClearAll: () -> Unit,
  onBack: () -> Unit,
  embeddedInWindow: Boolean = false,
) {
  if (!embeddedInWindow) {
    BackHandler { onBack() }
  }

  var query by remember { mutableStateOf("") }
  var confirmClear by remember { mutableStateOf(false) }

  val filtered = remember(history, query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) history
    else history.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
  }

  val grouped = remember(filtered) {
    groupHistoryByDate(filtered)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(com.example.ui.localizedUiText("Historial"), style = MaterialTheme.typography.titleLarge)
            if (history.isNotEmpty()) {
              Text(
                text = com.example.ui.localizedUiText("${history.size} visitas"),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        navigationIcon = {
          if (!embeddedInWindow) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("history_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
            }
          }
        },
        actions = {
          if (history.isNotEmpty()) {
            IconButton(onClick = { confirmClear = true }, modifier = Modifier.testTag("history_clear_button")) {
              Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Limpiar historial"))
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .animateContentSize(),
      ) {
        if (history.isNotEmpty()) {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(com.example.ui.localizedUiText("Buscar en el historial…")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotBlank()) {
              {
                IconButton(onClick = { query = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"))
                }
              }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }

        if (grouped.isEmpty()) {
          EmptyStateBox(
            icon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(44.dp)) },
            message = "Tu historial aparecerá aquí mientras navegas.",
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            grouped.forEach { (sectionTitle, itemsList) ->
              item(key = "hdr_$sectionTitle") {
                Text(
                  text = com.example.ui.localizedUiText(sectionTitle),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                )
              }
              items(itemsList, key = { it.id }) { entry ->
                val timeStr = remember(entry.visitedAt) {
                  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(entry.visitedAt))
                }
                val interaction = rememberKomaInteraction()
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
                  modifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .komaBouncyScale(interaction, pressedScale = 0.98f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                      interactionSource = interaction,
                      indication = LocalIndication.current,
                    ) { onOpenUrl(entry.url) },
                ) {
                  Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceContainerHighest,
                      modifier = Modifier.size(36.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          Icons.Filled.History,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(entry.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text(
                        com.example.ui.localizedUiText("$timeStr · ${UrlUtils.displayHost(entry.url).ifBlank { entry.url }}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    IconButton(onClick = { onDeleteItem(entry.id) }) {
                      Icon(Icons.Filled.Delete, contentDescription = com.example.ui.localizedUiText("Eliminar"))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (confirmClear) {
    AlertDialog(
      onDismissRequest = { confirmClear = false },
      shape = RoundedCornerShape(28.dp),
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      title = { Text(com.example.ui.localizedUiText("Limpiar historial")) },
      text = { Text(com.example.ui.localizedUiText("¿Eliminar todas las entradas del historial guardado en este dispositivo?")) },
      confirmButton = {
        Button(onClick = { onClearAll(); confirmClear = false }) { Text(com.example.ui.localizedUiText("Limpiar")) }
      },
      dismissButton = {
        TextButton(onClick = { confirmClear = false }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
  downloads: List<DownloadEntity>,
  activeProgress: Map<Long, ActiveDownloadProgress> = emptyMap(),
  onPause: (Long) -> Unit = {},
  onResume: (Long) -> Unit = {},
  onCancel: (Long) -> Unit = {},
  onRetry: (Long) -> Unit = {},
  onDelete: (Long) -> Unit,
  onClearAll: () -> Unit,
  onBack: () -> Unit,
  embeddedInWindow: Boolean = false,
) {
  if (!embeddedInWindow) {
    BackHandler { onBack() }
  }
  val context = LocalContext.current

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(com.example.ui.localizedUiText("Descargas"), style = MaterialTheme.typography.titleLarge)
            if (downloads.isNotEmpty()) {
              Text(
                text = com.example.ui.localizedUiText("${downloads.size} archivos"),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        navigationIcon = {
          if (!embeddedInWindow) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("downloads_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
            }
          }
        },
        actions = {
          if (downloads.isNotEmpty()) {
            IconButton(onClick = onClearAll, modifier = Modifier.testTag("downloads_clear_button")) {
              Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Limpiar registro"))
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (downloads.isEmpty()) {
        EmptyStateBox(
          icon = { Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(44.dp)) },
          message = "No hay descargas registradas todavía.",
          modifier = Modifier.widthIn(max = 880.dp),
        )
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 880.dp),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(downloads, key = { it.id }) { dl ->
            val live = activeProgress[dl.id]
            val effectiveStatus = live?.status ?: dl.status
            val downloadedBytes = live?.downloadedBytes ?: dl.downloadedBytes
            val totalBytes = live?.totalBytes ?: dl.contentLength
            val speedBytes = live?.speedBytesPerSec ?: dl.speedBytesPerSec

            val isRunning = effectiveStatus == DownloadController.STATUS_RUNNING ||
              effectiveStatus == DownloadController.STATUS_QUEUED
            val isPaused = effectiveStatus == DownloadController.STATUS_PAUSED
            val isError = effectiveStatus == DownloadController.STATUS_ERROR ||
              effectiveStatus == DownloadController.STATUS_CANCELLED

            val statusLabel = when (effectiveStatus) {
              DownloadController.STATUS_COMPLETED -> "Completada"
              DownloadController.STATUS_PAUSED -> "Pausada"
              DownloadController.STATUS_QUEUED -> "En cola"
              DownloadController.STATUS_CANCELLED -> "Cancelada"
              DownloadController.STATUS_ERROR -> "Error"
              else -> if (speedBytes > 0L) "${formatBytes(speedBytes)}/s" else "Descargando…"
            }

            val sizeText = when {
              downloadedBytes > 0L && totalBytes > 0L ->
                "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes)}"
              downloadedBytes > 0L -> formatBytes(downloadedBytes)
              totalBytes > 0L -> formatBytes(totalBytes)
              else -> ""
            }

            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
              modifier = Modifier
                .animateItem()
                .fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                      isError -> MaterialTheme.colorScheme.errorContainer
                      isPaused -> MaterialTheme.colorScheme.secondaryContainer
                      else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Filled.Download,
                        contentDescription = null,
                        tint = when {
                          isError -> MaterialTheme.colorScheme.onErrorContainer
                          isPaused -> MaterialTheme.colorScheme.onSecondaryContainer
                          else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(dl.fileName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val subtitleParts = listOfNotNull(
                      com.example.ui.localizedUiText(statusLabel),
                      sizeText.takeIf { it.isNotBlank() },
                      UrlUtils.displayHost(dl.url).takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    Text(
                      text = subtitleParts,
                      style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }

                  if (isRunning) {
                    IconButton(onClick = { onPause(dl.id) }) {
                      Icon(Icons.Filled.Pause, contentDescription = com.example.ui.localizedUiText("Pausar descarga"))
                    }
                    IconButton(onClick = { onCancel(dl.id) }) {
                      Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cancelar descarga"))
                    }
                  } else if (isPaused) {
                    IconButton(onClick = { onResume(dl.id) }) {
                      Icon(Icons.Filled.PlayArrow, contentDescription = com.example.ui.localizedUiText("Reanudar descarga"))
                    }
                    IconButton(onClick = { onCancel(dl.id) }) {
                      Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cancelar descarga"))
                    }
                  } else if (isError) {
                    IconButton(onClick = { onRetry(dl.id) }) {
                      Icon(Icons.Filled.Refresh, contentDescription = com.example.ui.localizedUiText("Reintentar descarga"))
                    }
                  } else if (!dl.localUri.isNullOrBlank()) {
                    IconButton(onClick = {
                      runCatching {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                          setDataAndType(Uri.parse(dl.localUri), dl.mimeType)
                          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(intent)
                      }
                    }) {
                      Icon(Icons.Filled.OpenInNew, contentDescription = com.example.ui.localizedUiText("Abrir archivo"))
                    }
                  }

                  if (!isRunning && !isPaused) {
                    IconButton(onClick = {
                      val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, dl.url)
                      }
                      context.startActivity(Intent.createChooser(share, com.example.ui.localizeTextForContext(context, "Compartir enlace")))
                    }) {
                      Icon(Icons.Filled.Share, contentDescription = com.example.ui.localizedUiText("Compartir enlace"))
                    }
                    IconButton(onClick = { onDelete(dl.id) }) {
                      Icon(Icons.Filled.Delete, contentDescription = com.example.ui.localizedUiText("Eliminar"))
                    }
                  }
                }

                if (isRunning || isPaused) {
                  Spacer(Modifier.height(8.dp))
                  val fraction = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null
                  if (fraction != null) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                          .weight(1f)
                          .height(6.dp)
                          .clip(RoundedCornerShape(3.dp)),
                      )
                      Text(
                        text = com.example.ui.localizedUiText("${(fraction * 100).toInt()}%"),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  } else {
                    LinearProgressIndicator(
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun formatBytes(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val kb = bytes / 1024.0
  if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
  val mb = kb / 1024.0
  if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
  val gb = mb / 1024.0
  return String.format(Locale.US, "%.2f GB", gb)
}

@Composable
private fun EmptyStateBox(
  icon: @Composable () -> Unit,
  message: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(32.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.size(80.dp),
      ) {
        Box(contentAlignment = Alignment.Center) { icon() }
      }
      Spacer(Modifier.height(16.dp))
      Text(
        text = com.example.ui.localizedUiText(message),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private fun groupHistoryByDate(entries: List<HistoryEntity>): List<Pair<String, List<HistoryEntity>>> {
  val now = Calendar.getInstance()
  val startToday = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
  }.timeInMillis
  val startYesterday = startToday - 86_400_000L
  val startWeek = now.timeInMillis - 7 * 86_400_000L

  val today = mutableListOf<HistoryEntity>()
  val yesterday = mutableListOf<HistoryEntity>()
  val week = mutableListOf<HistoryEntity>()
  val older = mutableListOf<HistoryEntity>()

  entries.forEach { entry ->
    when {
      entry.visitedAt >= startToday -> today.add(entry)
      entry.visitedAt >= startYesterday -> yesterday.add(entry)
      entry.visitedAt >= startWeek -> week.add(entry)
      else -> older.add(entry)
    }
  }

  return buildList {
    if (today.isNotEmpty()) add("Hoy" to today)
    if (yesterday.isNotEmpty()) add("Ayer" to yesterday)
    if (week.isNotEmpty()) add("Esta semana" to week)
    if (older.isNotEmpty()) add("Anteriores" to older)
  }
}
