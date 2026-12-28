package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConsoleFilter
import com.example.data.ConsoleLevel
import com.example.data.InspectorUiState
import com.example.data.NetworkEntry
import com.example.data.NetworkFilter
import com.example.data.StorageEntry

private val QUICK_JS_SNIPPETS = listOf(
  "document.title",
  "location.href",
  "document.querySelectorAll('a').length",
  "document.designMode = 'on'",
)

@Composable
fun ConsoleTabContent(
  state: InspectorUiState,
  onFilterChange: (ConsoleFilter) -> Unit,
  onEvalJs: (String) -> Unit,
  onClear: () -> Unit,
) {
  val context = LocalContext.current
  var jsInput by remember { mutableStateOf("") }
  val filtered = remember(state.consoleEntries, state.consoleFilter) {
    when (state.consoleFilter) {
      ConsoleFilter.ALL -> state.consoleEntries
      ConsoleFilter.ERROR -> state.consoleEntries.filter { it.level == ConsoleLevel.ERROR }
      ConsoleFilter.WARN -> state.consoleEntries.filter { it.level == ConsoleLevel.WARN }
      ConsoleFilter.LOG -> state.consoleEntries.filter {
        it.level == ConsoleLevel.LOG || it.level == ConsoleLevel.INFO || it.level == ConsoleLevel.RESULT
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ConsoleFilter.entries.forEach { f ->
          FilterChip(
            selected = state.consoleFilter == f,
            onClick = { onFilterChange(f) },
            label = { Text(com.example.ui.localizedUiText(f.label), style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
      IconButton(onClick = onClear) {
        Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Limpiar consola"), modifier = Modifier.size(18.dp))
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

    if (filtered.isEmpty()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = com.example.ui.localizedUiText("Sin mensajes en la consola todavía."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            QUICK_JS_SNIPPETS.forEach { snippet ->
              AssistChip(
                onClick = { onEvalJs(snippet) },
                label = { Text(snippet, fontFamily = FontFamily.Monospace, fontSize = 10.5.sp) },
              )
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(filtered, key = { it.id }) { entry ->
          val accent = when (entry.level) {
            ConsoleLevel.ERROR -> MaterialTheme.colorScheme.error
            ConsoleLevel.WARN -> MaterialTheme.colorScheme.tertiary
            ConsoleLevel.RESULT -> MaterialTheme.colorScheme.primary
            ConsoleLevel.INFO -> MaterialTheme.colorScheme.secondary
            ConsoleLevel.LOG -> MaterialTheme.colorScheme.onSurfaceVariant
          }
          val bg = when (entry.level) {
            ConsoleLevel.ERROR -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            ConsoleLevel.WARN -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f)
            ConsoleLevel.RESULT -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
          }
          val badge = when (entry.level) {
            ConsoleLevel.ERROR -> "ERR"
            ConsoleLevel.WARN -> "WRN"
            ConsoleLevel.RESULT -> "RES"
            ConsoleLevel.INFO -> "INF"
            ConsoleLevel.LOG -> "LOG"
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = bg,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { copyToClipboard(context, "console", entry.text) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Surface(
                shape = RoundedCornerShape(5.dp),
                color = accent.copy(alpha = 0.16f),
              ) {
                Text(
                  text = badge,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = accent,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                text = entry.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = if (entry.level == ConsoleLevel.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Icon(
                Icons.Filled.ContentCopy,
                contentDescription = com.example.ui.localizedUiText("Copiar salida"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                  .padding(start = 6.dp, top = 2.dp)
                  .size(13.dp),
              )
            }
          }
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

    // JS REPL input bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = com.example.ui.localizedUiText("›"),
        fontFamily = FontFamily.Monospace,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.width(8.dp))
      BasicTextField(
        value = jsInput,
        onValueChange = { jsInput = it },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(
          fontFamily = FontFamily.Monospace,
          color = MaterialTheme.colorScheme.onSurface,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(
          onSend = {
            if (jsInput.isNotBlank()) {
              onEvalJs(jsInput)
              jsInput = ""
            }
          },
        ),
        modifier = Modifier
          .weight(1f)
          .testTag("inspector_js_input"),
        decorationBox = { inner ->
          if (jsInput.isEmpty()) {
            Text(
              text = com.example.ui.localizedUiText("Ejecutar JS (ej: document.title)"),
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          inner()
        },
      )
      IconButton(
        onClick = {
          if (jsInput.isNotBlank()) {
            onEvalJs(jsInput)
            jsInput = ""
          }
        },
        modifier = Modifier.testTag("inspector_js_run"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = com.example.ui.localizedUiText("Ejecutar JavaScript"), modifier = Modifier.size(18.dp))
      }
    }
  }
}

@Composable
fun NetworkTabContent(
  entries: List<NetworkEntry>,
  filter: NetworkFilter,
  onFilterChange: (NetworkFilter) -> Unit,
  onClear: () -> Unit,
) {
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  val filtered = remember(entries, filter, query) {
    val q = query.trim().lowercase()
    entries.filter { req ->
      val matchType = when (filter) {
        NetworkFilter.ALL -> true
        NetworkFilter.FETCH -> req.initiator.lowercase() in listOf("fetch", "xmlhttprequest")
        NetworkFilter.SCRIPT -> req.initiator.lowercase() == "script"
        NetworkFilter.STYLE -> req.initiator.lowercase() in listOf("link", "css")
        NetworkFilter.IMG -> req.initiator.lowercase() in listOf("img", "image")
      }
      val matchQuery = q.isEmpty() || req.url.lowercase().contains(q) || req.initiator.lowercase().contains(q)
      matchType && matchQuery
    }.reversed()
  }
  val maxDuration = remember(filtered) { (filtered.maxOfOrNull { it.durationMs } ?: 1).coerceAtLeast(1) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      InspectorSearchBar(
        query = query,
        placeholder = "Filtrar URLs (${filtered.size}/${entries.size})",
        onQueryChange = { query = it },
        trailing = {
          IconButton(onClick = onClear) {
            Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Limpiar red"), modifier = Modifier.size(18.dp))
          }
        },
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        NetworkFilter.entries.forEach { nf ->
          FilterChip(
            selected = filter == nf,
            onClick = { onFilterChange(nf) },
            label = { Text(com.example.ui.localizedUiText(nf.label), style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

    if (filtered.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
          text = com.example.ui.localizedUiText("No hay peticiones que coincidan."),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(filtered, key = { it.id }) { req ->
          val statusColor = when {
            req.status in 200..299 -> MaterialTheme.colorScheme.primary
            req.status in 300..399 -> MaterialTheme.colorScheme.secondary
            req.status >= 400 -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          }
          val ratio = (req.durationMs.toFloat() / maxDuration.toFloat()).coerceIn(0.04f, 1f)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { copyToClipboard(context, "url", req.url) },
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                  ) {
                    Text(
                      text = req.initiator.uppercase(),
                      fontSize = 9.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                  }
                  if (req.status > 0) {
                    Surface(
                      shape = RoundedCornerShape(5.dp),
                      color = statusColor.copy(alpha = 0.14f),
                    ) {
                      Text(
                        text = com.example.ui.localizedUiText("${req.status}"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                val sizeLabel = if (req.sizeBytes >= 1024) "${req.sizeBytes / 1024} KB" else "${req.sizeBytes} B"
                Text(
                  text = com.example.ui.localizedUiText("${req.durationMs} ms · $sizeLabel"),
                  fontFamily = FontFamily.Monospace,
                  fontSize = 10.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = req.url,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(3.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(MaterialTheme.colorScheme.surfaceContainerHighest),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .background(statusColor.copy(alpha = 0.7f)),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun StorageTabContent(
  local: List<StorageEntry>,
  session: List<StorageEntry>,
  cookies: List<StorageEntry>,
  onSetKey: (scope: String, key: String, value: String) -> Unit,
  onDeleteKey: (scope: String, key: String) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var editingItem by remember { mutableStateOf<Triple<String, String, String>?>(null) }
  var addingScope by remember { mutableStateOf<String?>(null) }

  val q = query.trim().lowercase()
  val localFiltered = remember(local, q) {
    if (q.isEmpty()) local else local.filter { it.key.lowercase().contains(q) || it.value.lowercase().contains(q) }
  }
  val sessionFiltered = remember(session, q) {
    if (q.isEmpty()) session else session.filter { it.key.lowercase().contains(q) || it.value.lowercase().contains(q) }
  }
  val cookiesFiltered = remember(cookies, q) {
    if (q.isEmpty()) cookies else cookies.filter { it.key.lowercase().contains(q) || it.value.lowercase().contains(q) }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      InspectorSearchBar(
        query = query,
        placeholder = "Buscar claves o valores…",
        onQueryChange = { query = it },
      )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(key = "hdr_local") {
        StorageSectionHeader(
          title = "localStorage (${localFiltered.size})",
          onAdd = { addingScope = "local" },
        )
      }
      items(localFiltered, key = { "ls_${it.key}" }) { entry ->
        StorageRow(
          entry = entry,
          onEdit = { editingItem = Triple("local", entry.key, entry.value) },
          onDelete = { onDeleteKey("local", entry.key) },
        )
      }

      item(key = "hdr_session") {
        Spacer(Modifier.height(4.dp))
        StorageSectionHeader(
          title = "sessionStorage (${sessionFiltered.size})",
          onAdd = { addingScope = "session" },
        )
      }
      items(sessionFiltered, key = { "ss_${it.key}" }) { entry ->
        StorageRow(
          entry = entry,
          onEdit = { editingItem = Triple("session", entry.key, entry.value) },
          onDelete = { onDeleteKey("session", entry.key) },
        )
      }

      item(key = "hdr_cookies") {
        Spacer(Modifier.height(4.dp))
        StorageSectionHeader(
          title = "Cookies (${cookiesFiltered.size})",
          onAdd = { addingScope = "cookie" },
        )
      }
      items(cookiesFiltered, key = { "ck_${it.key}" }) { entry ->
        StorageRow(
          entry = entry,
          onEdit = { editingItem = Triple("cookie", entry.key, entry.value) },
          onDelete = { onDeleteKey("cookie", entry.key) },
        )
      }
    }
  }

  editingItem?.let { (scope, key, initialVal) ->
    var valueDraft by remember(scope, key, initialVal) { mutableStateOf(initialVal) }
    AlertDialog(
      onDismissRequest = { editingItem = null },
      title = {
        Text(
          text = com.example.ui.localizedUiText("Editar $key"),
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      text = {
        OutlinedTextField(
          value = valueDraft,
          onValueChange = { valueDraft = it },
          label = { Text(com.example.ui.localizedUiText("Valor ($scope)")) },
          minLines = 2,
          maxLines = 6,
          textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSetKey(scope, key, valueDraft)
            editingItem = null
          },
        ) {
          Text(com.example.ui.localizedUiText("Guardar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { editingItem = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  addingScope?.let { scope ->
    var keyDraft by remember(scope) { mutableStateOf("") }
    var valDraft by remember(scope) { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { addingScope = null },
      title = { Text(com.example.ui.localizedUiText("Añadir a $scope")) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = keyDraft,
            onValueChange = { keyDraft = it },
            label = { Text(com.example.ui.localizedUiText("Clave")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = valDraft,
            onValueChange = { valDraft = it },
            label = { Text(com.example.ui.localizedUiText("Valor")) },
            minLines = 2,
            maxLines = 5,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          enabled = keyDraft.isNotBlank(),
          onClick = {
            onSetKey(scope, keyDraft.trim(), valDraft)
            addingScope = null
          },
        ) {
          Text(com.example.ui.localizedUiText("Guardar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { addingScope = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }
}

@Composable
private fun StorageSectionHeader(
  title: String,
  onAdd: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.SemiBold,
    )
    TextButton(onClick = onAdd) {
      Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text(com.example.ui.localizedUiText("Añadir"), fontSize = 12.sp)
    }
  }
}

@Composable
private fun StorageRow(
  entry: StorageEntry,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onEdit),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = entry.key,
          fontFamily = FontFamily.Monospace,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.secondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = entry.value.ifEmpty { com.example.ui.localizedUiText("(vacío)") },
          fontFamily = FontFamily.Monospace,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onEdit) {
        Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar ${entry.key}"), modifier = Modifier.size(17.dp))
      }
      IconButton(onClick = onDelete) {
        Icon(Icons.Filled.Delete, contentDescription = com.example.ui.localizedUiText("Borrar ${entry.key}"), modifier = Modifier.size(17.dp))
      }
    }
  }
}

@Composable
fun InspectorSearchBar(
  query: String,
  placeholder: String,
  onQueryChange: (String) -> Unit,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.weight(1f),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          Icons.Filled.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1f),
          decorationBox = { inner ->
            if (query.isEmpty()) {
              Text(
                text = com.example.ui.localizedUiText(placeholder),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            inner()
          },
        )
        if (query.isNotEmpty()) {
          Icon(
            Icons.Filled.Close,
            contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .size(16.dp)
              .clickable { onQueryChange("") },
          )
        }
      }
    }
    if (trailing != null) {
      trailing()
    }
  }
}
