package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClearDataOptions
import com.example.data.InstalledWebApp
import com.example.data.WebAppColor
import com.example.ui.PendingDownloadConfirm
import java.util.Locale

@Composable
fun InstallWebAppDialog(
  initialDraft: InstalledWebApp,
  isExisting: Boolean,
  pageFavicon: Bitmap?,
  onConfirm: (draft: InstalledWebApp, pinShortcut: Boolean, openNow: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember(initialDraft.id) { mutableStateOf(initialDraft.title) }
  var url by remember(initialDraft.id) { mutableStateOf(initialDraft.url) }
  var selectedColor by remember(initialDraft.id) { mutableLongStateOf(initialDraft.colorHex) }
  var isFullscreen by remember(initialDraft.id) { mutableStateOf(initialDraft.isFullscreen) }
  var pinShortcut by remember(initialDraft.id) { mutableStateOf(!isExisting) }
  var openNow by remember(initialDraft.id) { mutableStateOf(true) }

  val accentColor by animateColorAsState(Color(selectedColor), label = "webapp_preview_color")

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(28.dp),
    icon = {
      // Live icon preview card
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.linearGradient(
              listOf(accentColor, accentColor.copy(alpha = 0.78f)),
            ),
          ),
        contentAlignment = Alignment.Center,
      ) {
        if (pageFavicon != null && !pageFavicon.isRecycled) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.94f),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
              Image(
                bitmap = pageFavicon.asImageBitmap(),
                contentDescription = title,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        } else {
          Text(
            text = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }
    },
    title = {
      Text(
        text = com.example.ui.localizedUiText(if (isExisting) "Editar app web" else "Instalar como app web"),
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = com.example.ui.localizedUiText("Funciona en cualquier sitio web, incluso sin PWA. Se abre en su propia ventana independiente."),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(36) },
          label = { Text(com.example.ui.localizedUiText("Nombre de la app")) },
          leadingIcon = { Icon(Icons.Filled.Title, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("webapp_title_input"),
        )

        OutlinedTextField(
          value = url,
          onValueChange = { url = it },
          label = { Text(com.example.ui.localizedUiText("Dirección web")) },
          placeholder = { Text(com.example.ui.localizedUiText("https://ejemplo.com")) },
          leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("webapp_url_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = com.example.ui.localizedUiText("Color del icono"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            WebAppColor.entries.forEach { preset ->
              val isSelected = selectedColor == preset.hex
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Color(preset.hex))
                  .then(
                    if (isSelected) {
                      Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                      Modifier.border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    },
                  )
                  .clickable { selectedColor = preset.hex },
                contentAlignment = Alignment.Center,
              ) {
                if (isSelected) {
                  Icon(
                    Icons.Filled.Check,
                    contentDescription = com.example.ui.localizedUiText(preset.label),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            WebAppToggleRow(
              icon = Icons.Filled.Fullscreen,
              title = "Pantalla completa",
              subtitle = "Ocultar barras al abrir",
              checked = isFullscreen,
              onCheckedChange = { isFullscreen = it },
            )
            WebAppToggleRow(
              icon = Icons.Filled.AddToHomeScreen,
              title = "Fijar en inicio",
              subtitle = "Crear acceso directo en tu launcher",
              checked = pinShortcut,
              onCheckedChange = { pinShortcut = it },
            )
            WebAppToggleRow(
              icon = Icons.Filled.OpenInNew,
              title = "Abrir al guardar",
              subtitle = "Lanzar ventana independiente ahora",
              checked = openNow,
              onCheckedChange = { openNow = it },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(
            initialDraft.copy(
              title = title.trim(),
              url = url.trim(),
              colorHex = selectedColor,
              isFullscreen = isFullscreen,
            ),
            pinShortcut,
            openNow,
          )
        },
        modifier = Modifier.testTag("webapp_confirm_button"),
      ) {
        Text(com.example.ui.localizedUiText(if (isExisting) "Guardar" else "Instalar"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(com.example.ui.localizedUiText("Cancelar"))
      }
    },
  )
}

@Composable
private fun WebAppToggleRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(20.dp),
    )
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(com.example.ui.localizedUiText(title), style = MaterialTheme.typography.bodyMedium)
      Text(
        com.example.ui.localizedUiText(subtitle),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.width(8.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
fun DownloadConfirmDialog(request: PendingDownloadConfirm) {
  val host = remember(request.url) {
    runCatching { Uri.parse(request.url).host?.removePrefix("www.") }.getOrNull().orEmpty()
  }
  val unknownSizeLabel = com.example.ui.localizedUiText("Tamaño desconocido")
  val sizeLabel = remember(request.contentLength, unknownSizeLabel) {
    when {
      request.contentLength <= 0L -> unknownSizeLabel
      request.contentLength < 1024L -> "${request.contentLength} B"
      request.contentLength < 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f KB", request.contentLength / 1024f)
      request.contentLength < 1024L * 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f MB", request.contentLength / (1024f * 1024f))
      else -> String.format(Locale.getDefault(), "%.2f GB", request.contentLength / (1024f * 1024f * 1024f))
    }
  }

  AlertDialog(
    onDismissRequest = request.onCancel,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Download,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    },
    title = {
      Text(
        text = com.example.ui.localizedUiText("¿Descargar archivo?"),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = request.fileName.ifBlank { com.example.ui.localizedUiText("archivo") },
              style = MaterialTheme.typography.titleSmall,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = buildList {
                add(sizeLabel)
                if (request.mimeType.isNotBlank()) add(request.mimeType)
              }.joinToString(" · "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (host.isNotBlank()) {
              Text(
                text = com.example.ui.localizedUiText("Origen: $host"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = request.onConfirm,
        modifier = Modifier.testTag("download_confirm_button"),
      ) {
        Text(com.example.ui.localizedUiText("Descargar"))
      }
    },
    dismissButton = {
      TextButton(
        onClick = request.onCancel,
        modifier = Modifier.testTag("download_cancel_button"),
      ) {
        Text(com.example.ui.localizedUiText("Cancelar"))
      }
    },
  )
}

@Composable
fun ClearDataDialog(
  onConfirm: (ClearDataOptions) -> Unit,
  onDismiss: () -> Unit,
) {
  var cache by remember { mutableStateOf(true) }
  var cookies by remember { mutableStateOf(false) }
  var history by remember { mutableStateOf(true) }
  var searches by remember { mutableStateOf(true) }
  var downloads by remember { mutableStateOf(false) }
  val anySelected = cache || cookies || history || searches || downloads

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.DeleteForever,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    },
    title = {
      Text(
        text = com.example.ui.localizedUiText("Borrar datos de navegación"),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
          ClearDataCheckRow("Caché temporal", "Imágenes y archivos en memoria", cache) { cache = it }
          ClearDataCheckRow("Cookies y sesiones", "Cerrará sesión en tus sitios web", cookies) { cookies = it }
          ClearDataCheckRow("Historial", "Páginas visitadas recientemente", history) { history = it }
          ClearDataCheckRow("Búsquedas recientes", "Consultas del buscador", searches) { searches = it }
          ClearDataCheckRow("Registro de descargas", "No borra archivos ya guardados", downloads) { downloads = it }
        }
      }
    },
    confirmButton = {
      Button(
        enabled = anySelected,
        onClick = {
          onConfirm(
            ClearDataOptions(
              cache = cache,
              cookiesAndLogins = cookies,
              history = history,
              recentSearches = searches,
              downloads = downloads,
            ),
          )
        },
        modifier = Modifier.testTag("clear_data_confirm_button"),
      ) {
        Text(com.example.ui.localizedUiText("Borrar"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(com.example.ui.localizedUiText("Cancelar"))
      }
    },
  )
}

@Composable
private fun ClearDataCheckRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 8.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(checked = checked, onCheckedChange = null)
    Spacer(Modifier.width(8.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(com.example.ui.localizedUiText(title), style = MaterialTheme.typography.bodyMedium)
      Text(
        com.example.ui.localizedUiText(subtitle),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
