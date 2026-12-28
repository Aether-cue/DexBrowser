package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionCatalogItem
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionsScreen(
  installed: List<InstalledExtensionState>,
  icons: Map<String, android.graphics.Bitmap> = emptyMap(),
  isUrlInstalled: (String) -> Boolean = { false },
  onInstallCatalogItem: (ExtensionCatalogItem) -> Unit,
  onInstallFromUrl: (String) -> Unit,
  onImportLocalXpi: () -> Unit,
  onRetryDefaults: () -> Unit,
  onToggleEnabled: (InstalledExtensionState, Boolean) -> Unit,
  onTogglePrivate: (InstalledExtensionState, Boolean) -> Unit,
  onOpenPopup: (String) -> Unit,
  onOpenAsPage: (String) -> Unit,
  onOpenOptions: (String) -> Unit,
  onUninstall: (InstalledExtensionState) -> Unit,
  onOpenAmoStore: () -> Unit,
  onBack: () -> Unit,
  embeddedInWindow: Boolean = false,
) {
  if (!embeddedInWindow) {
    BackHandler { onBack() }
  }

  var customUrl by remember { mutableStateOf("") }
  var pendingUninstall by remember { mutableStateOf<InstalledExtensionState?>(null) }

  val readyIds = remember(installed) {
    installed.filter { it.installStatus == ExtensionInstallStatus.READY }.map { it.id.lowercase() }.toSet()
  }
  val readyNames = remember(installed) {
    installed.filter { it.installStatus == ExtensionInstallStatus.READY }.map { it.name.lowercase() }.toSet()
  }
  val hasErrorDefault = remember(installed) {
    installed.any { it.isDefault && it.installStatus == ExtensionInstallStatus.ERROR }
  }
  val enteredUrlInstalled = remember(customUrl, installed) {
    customUrl.isNotBlank() && isUrlInstalled(customUrl.trim())
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(com.example.ui.localizedUiText("Extensiones"), style = MaterialTheme.typography.titleLarge)
            val activeCount = installed.count { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
            Text(
              text = com.example.ui.localizedUiText("${readyIds.size} instaladas · $activeCount activas"),
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          if (!embeddedInWindow) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("extensions_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
            }
          }
        },
        actions = {
          IconButton(onClick = onOpenAmoStore, modifier = Modifier.testTag("extensions_open_amo")) {
            Icon(Icons.Filled.OpenInNew, contentDescription = com.example.ui.localizedUiText("Explorar Mozilla Add-ons"))
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Import .xpi / URL card
      item(key = "install_tools") {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = com.example.ui.localizedUiText("Instalar extensión de Firefox"),
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = com.example.ui.localizedUiText("Pega un enlace de addons.mozilla.org o archivo .xpi, o importa un .xpi local."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = customUrl,
              onValueChange = { customUrl = it },
              placeholder = { Text(com.example.ui.localizedUiText("https://addons.mozilla.org/...")) },
              leadingIcon = { Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(18.dp)) },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("extensions_url_input"),
            )
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  if (customUrl.isNotBlank()) {
                    onInstallFromUrl(customUrl.trim())
                    customUrl = ""
                  }
                },
                enabled = customUrl.isNotBlank() && !enteredUrlInstalled,
                modifier = Modifier
                  .weight(1f)
                  .testTag("extensions_install_url_button"),
              ) {
                Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText(if (enteredUrlInstalled) "Ya instalada" else "Instalar URL"))
              }
              OutlinedButton(
                onClick = onImportLocalXpi,
                modifier = Modifier
                  .weight(1f)
                  .testTag("extensions_import_xpi_button"),
              ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Archivo .xpi"))
              }
            }
          }
        }
      }

      if (hasErrorDefault) {
        item(key = "retry_banner") {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = com.example.ui.localizedUiText("Faltan extensiones por defecto por error de red."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(8.dp))
              FilledTonalButton(onClick = onRetryDefaults) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(com.example.ui.localizedUiText("Reintentar"))
              }
            }
          }
        }
      }

      // Installed section
      if (installed.isNotEmpty()) {
        item(key = "hdr_installed") {
          Text(
            text = com.example.ui.localizedUiText("Instaladas"),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
          )
        }
        items(installed, key = { "inst_${it.id}" }) { ext ->
          InstalledExtensionCard(
            ext = ext,
            iconBitmap = icons[ext.id],
            onToggleEnabled = { onToggleEnabled(ext, it) },
            onTogglePrivate = { onTogglePrivate(ext, it) },
            onOpenPopup = { onOpenPopup(ext.id) },
            onOpenAsPage = { onOpenAsPage(ext.id) },
            onOpenOptions = { onOpenOptions(ext.id) },
            onRequestUninstall = { pendingUninstall = ext },
            onRetry = onRetryDefaults,
            modifier = Modifier.animateItem(),
          )
        }
      }

      // Catalog section
      item(key = "hdr_catalog") {
        Text(
          text = com.example.ui.localizedUiText("Catálogo recomendado (un toque)"),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 8.dp, start = 4.dp),
        )
      }
      items(ExtensionCatalog.items, key = { "cat_${it.id}" }) { item ->
        val isReady = item.id.lowercase() in readyIds || item.name.lowercase() in readyNames
        val isInstalling = !isReady && installed.any {
          it.id.equals(item.id, ignoreCase = true) && it.installStatus == ExtensionInstallStatus.INSTALLING
        }
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
          modifier = Modifier
            .animateItem()
            .fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(44.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = when (item.id) {
                    ExtensionCatalog.UBLOCK_ID -> Icons.Filled.Shield
                    ExtensionCatalog.BITWARDEN_ID -> Icons.Filled.VpnKey
                    else -> Icons.Filled.Extension
                  },
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(text = item.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = com.example.ui.localizedUiText(item.summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(8.dp))
            when {
              isReady -> {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = com.example.ui.localizedUiText("Instalada"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
              isInstalling -> {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
              }
              else -> {
                FilledTonalButton(
                  onClick = { onInstallCatalogItem(item) },
                  modifier = Modifier.testTag("catalog_install_${item.name.lowercase().replace(' ', '_')}"),
                ) {
                  Text(com.example.ui.localizedUiText("Instalar"))
                }
              }
            }
          }
        }
      }
    }
  }

  pendingUninstall?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingUninstall = null },
      shape = RoundedCornerShape(28.dp),
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      title = { Text(com.example.ui.localizedUiText("Desinstalar ${target.name}"), style = MaterialTheme.typography.titleLarge) },
      text = { Text(com.example.ui.localizedUiText("Se eliminará esta extensión y sus datos locales en DexBrowser.")) },
      confirmButton = {
        Button(
          onClick = {
            onUninstall(target)
            pendingUninstall = null
          },
        ) {
          Text(com.example.ui.localizedUiText("Desinstalar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingUninstall = null }) {
          Text(com.example.ui.localizedUiText("Cancelar"))
        }
      },
    )
  }
}

@Composable
private fun InstalledExtensionCard(
  ext: InstalledExtensionState,
  iconBitmap: android.graphics.Bitmap?,
  onToggleEnabled: (Boolean) -> Unit,
  onTogglePrivate: (Boolean) -> Unit,
  onOpenPopup: () -> Unit,
  onOpenAsPage: () -> Unit,
  onOpenOptions: () -> Unit,
  onRequestUninstall: () -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ExtensionIconBadge(ext = ext, bitmap = iconBitmap)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (ext.version.isNotBlank()) "${ext.name}  v${ext.version}" else ext.name,
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = com.example.ui.localizedUiText(
              when (ext.installStatus) {
                ExtensionInstallStatus.INSTALLING -> "Descargando e instalando…"
                ExtensionInstallStatus.ERROR -> ext.errorMessage ?: "Error al instalar"
                else -> ext.description.ifBlank { "Extensión activa de Firefox" }
              },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = if (ext.installStatus == ExtensionInstallStatus.ERROR) {
              MaterialTheme.colorScheme.tertiary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
        when (ext.installStatus) {
          ExtensionInstallStatus.INSTALLING -> {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
          }
          ExtensionInstallStatus.ERROR -> {
            TextButton(onClick = onRetry) { Text(com.example.ui.localizedUiText("Reintentar")) }
          }
          else -> {
            Switch(checked = ext.enabled, onCheckedChange = onToggleEnabled)
          }
        }
      }

      if (ext.installStatus == ExtensionInstallStatus.READY) {
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = com.example.ui.localizedUiText("Modo privado"),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
            Switch(checked = ext.allowedInPrivate, onCheckedChange = onTogglePrivate)
          }
          IconButton(onClick = onRequestUninstall) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = com.example.ui.localizedUiText("Desinstalar ${ext.name}"),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        AnimatedVisibility(
          visible = ext.enabled,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          Column {
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilledTonalButton(
                onClick = onOpenPopup,
                modifier = Modifier.weight(1f),
              ) {
                Text(com.example.ui.localizedUiText("Flotante"))
              }
              OutlinedButton(
                onClick = onOpenAsPage,
                modifier = Modifier.weight(1f),
              ) {
                Text(com.example.ui.localizedUiText("Página"))
              }
              if (!ext.optionsPageUrl.isNullOrBlank()) {
                OutlinedButton(
                  onClick = onOpenOptions,
                  modifier = Modifier.weight(1f),
                ) {
                  Text(com.example.ui.localizedUiText("Opciones"))
                }
              }
            }
          }
        }
      }
    }
  }
}
