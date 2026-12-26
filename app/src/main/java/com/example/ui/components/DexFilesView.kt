package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DownloadEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class DexDocEntry(
  val uri: Uri,
  val name: String,
  val isDirectory: Boolean,
  val sizeBytes: Long,
  val mimeType: String,
)

@Composable
fun DexFilesView(
  downloads: List<DownloadEntity>,
  onOpenDownloadsTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val linkedTrees = remember {
    mutableStateListOf<Pair<Uri, String>>().apply {
      context.contentResolver.persistedUriPermissions
        .filter { it.isReadPermission }
        .forEach { perm ->
          val label = perm.uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')
            ?.ifBlank { "Carpeta" } ?: "Carpeta"
          add(perm.uri to label)
        }
    }
  }

  var activeTreeUri by remember { mutableStateOf<Uri?>(null) }
  val folderStack = remember { mutableStateListOf<Uri>() }

  val linkFolderLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      val label = uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')
        ?.ifBlank { "Carpeta" } ?: "Carpeta"
      if (linkedTrees.none { it.first == uri }) {
        linkedTrees.add(uri to label)
      }
      activeTreeUri = uri
      folderStack.clear()
      folderStack.add(uri)
    }
  }

  val currentDocUri = folderStack.lastOrNull()
  val entries by produceState<List<DexDocEntry>>(initialValue = emptyList(), activeTreeUri, currentDocUri) {
    val tree = activeTreeUri
    if (tree == null || currentDocUri == null) {
      value = emptyList()
      return@produceState
    }
    value = withContext(Dispatchers.IO) {
      runCatching {
        val docId = if (currentDocUri == tree) {
          DocumentsContract.getTreeDocumentId(tree)
        } else {
          DocumentsContract.getDocumentId(currentDocUri)
        }
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        val projection = arrayOf(
          DocumentsContract.Document.COLUMN_DOCUMENT_ID,
          DocumentsContract.Document.COLUMN_DISPLAY_NAME,
          DocumentsContract.Document.COLUMN_MIME_TYPE,
          DocumentsContract.Document.COLUMN_SIZE,
        )
        buildList {
          context.contentResolver.query(childrenUri, projection, null, null, null)?.use { c ->
            while (c.moveToNext()) {
              val id = c.getString(0) ?: continue
              val name = c.getString(1) ?: "Archivo"
              val mime = c.getString(2) ?: "application/octet-stream"
              val size = c.getLong(3)
              val childUri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
              add(
                DexDocEntry(
                  uri = childUri,
                  name = name,
                  isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                  sizeBytes = size,
                  mimeType = mime,
                ),
              )
            }
          }
        }.sortedWith(compareByDescending<DexDocEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
      }.getOrDefault(emptyList())
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (folderStack.size > 1) {
        IconButton(onClick = { folderStack.removeAt(folderStack.lastIndex) }) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Subir carpeta")
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text("Archivos", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Text(
          text = "Acceso opcional mediante SAF (sin permisos invasivos).",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Button(onClick = { linkFolderLauncher.launch(null) }) {
        Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Carpeta")
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      FilterChip(
        selected = activeTreeUri == null,
        onClick = {
          activeTreeUri = null
          folderStack.clear()
        },
        label = { Text("Descargas (${downloads.size})") },
        leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp)) },
      )
      linkedTrees.forEach { (uri, label) ->
        FilterChip(
          selected = activeTreeUri == uri,
          onClick = {
            activeTreeUri = uri
            folderStack.clear()
            folderStack.add(uri)
          },
          label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          leadingIcon = { Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (activeTreeUri == null) {
        if (downloads.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text("No hay descargas recientes", style = MaterialTheme.typography.titleSmall)
                Text(
                  "Vincula una carpeta del dispositivo con el botón Carpeta o gestiona las descargas activas.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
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
      } else {
        items(entries, key = { it.uri.toString() }) { entry ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                if (entry.isDirectory) {
                  folderStack.add(entry.uri)
                } else {
                  runCatching {
                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                      setDataAndType(entry.uri, entry.mimeType)
                      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(viewIntent)
                  }
                }
              },
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (entry.isDirectory) Icons.Filled.Folder else Icons.Filled.InsertDriveFile,
                contentDescription = null,
                tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = entry.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}
