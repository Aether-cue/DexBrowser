package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState
import com.example.engine.AmoAddonItem
import com.example.engine.AmoCatalogClient
import com.example.engine.AmoStoreCategory
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun DexStoreExtensionsBrowser(
  query: String,
  installedExtensions: List<InstalledExtensionState>,
  extensionIcons: Map<String, Bitmap>,
  onOpenDetail: (AmoAddonItem) -> Unit,
  onInstallUrl: (String) -> Unit,
  onOpenPopup: (String) -> Unit,
  onOpenAsPage: (String) -> Unit,
  onOpenOptions: (String) -> Unit,
  onToggleEnabled: (InstalledExtensionState, Boolean) -> Unit,
  onTogglePrivate: (InstalledExtensionState, Boolean) -> Unit,
  onUninstall: (InstalledExtensionState) -> Unit,
  onImportLocalXpi: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf(AmoStoreCategory.POPULAR) }
  var results by remember { mutableStateOf<List<AmoAddonItem>>(emptyList()) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var retryNonce by remember { mutableStateOf(0) }
  var pendingUninstall by remember { mutableStateOf<InstalledExtensionState?>(null) }
  val iconCache = remember { mutableStateMapOf<String, Bitmap>() }
  val locales = LocalContext.current.resources.configuration.locales
  val catalogLanguage = if (locales.isEmpty) "en" else locales[0]?.language ?: "en"

  LaunchedEffect(selectedCategory, query, retryNonce, catalogLanguage) {
    if (selectedCategory == AmoStoreCategory.INSTALLED) {
      errorMessage = null
      isLoading = false
      return@LaunchedEffect
    }
    if (query.isNotBlank()) delay(360L)
    isLoading = true
    errorMessage = null
    val res = AmoCatalogClient.searchAddons(
      query = query,
      category = selectedCategory,
      language = catalogLanguage,
    )
    res.onSuccess { list ->
      results = list
      isLoading = false
    }.onFailure { err ->
      errorMessage = err.message ?: "No se pudo conectar con Mozilla Add-ons"
      isLoading = false
    }
  }

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Category chips + local .xpi action
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AmoStoreCategory.entries.forEach { cat ->
        val categoryLabel = if (cat == AmoStoreCategory.INSTALLED) {
          val readyCount = installedExtensions.count { it.installStatus == ExtensionInstallStatus.READY }
          if (readyCount > 0) "Instaladas ($readyCount)" else "Instaladas"
        } else {
          cat.label
        }
        val label = com.example.ui.localizedUiText(categoryLabel)
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { selectedCategory = cat },
          label = { Text(label, maxLines = 1) },
          modifier = Modifier.testTag("store_ext_cat_${cat.name.lowercase()}"),
        )
      }
      OutlinedButton(
        onClick = onImportLocalXpi,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("store_ext_import_xpi"),
      ) {
        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(com.example.ui.localizedUiText("Archivo .xpi"), maxLines = 1)
      }
    }

    if (selectedCategory == AmoStoreCategory.INSTALLED) {
      val q = query.trim().lowercase()
      val filteredInstalled = remember(installedExtensions, q) {
        installedExtensions.filter { ext ->
          q.isEmpty() || ext.name.lowercase().contains(q) || ext.description.lowercase().contains(q)
        }
      }
      if (filteredInstalled.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Extension,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = com.example.ui.localizedUiText("No tienes extensiones instaladas"),
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = com.example.ui.localizedUiText("Explora Populares o importa un archivo .xpi."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          items(filteredInstalled, key = { "inst_ext_${it.id}" }) { ext ->
            StoreInstalledExtensionRow(
              ext = ext,
              iconBitmap = extensionIcons[ext.id],
              onToggleEnabled = { onToggleEnabled(ext, it) },
              onTogglePrivate = { onTogglePrivate(ext, it) },
              onOpenPopup = { onOpenPopup(ext.id) },
              onOpenAsPage = { onOpenAsPage(ext.id) },
              onOpenOptions = { onOpenOptions(ext.id) },
              onRequestUninstall = { pendingUninstall = ext },
            )
          }
        }
      }
    } else {
      when {
        isLoading && results.isEmpty() -> {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CircularProgressIndicator()
              Text(
                text = com.example.ui.localizedUiText("Cargando extensiones de Firefox…"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        errorMessage != null && results.isEmpty() -> {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = com.example.ui.localizedUiText(errorMessage ?: "Error al cargar"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
              FilledTonalButton(onClick = { retryNonce++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Reintentar"))
              }
            }
          }
        }
        results.isEmpty() -> {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = com.example.ui.localizedUiText("No se encontraron extensiones para «$query»."),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        else -> {
          BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val cols = if (maxWidth >= 600.dp) 2 else 1
            val rows = remember(results, cols) { results.chunked(cols) }
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              contentPadding = PaddingValues(bottom = 16.dp),
            ) {
              if (isLoading) {
                item(key = "amo_refreshing") {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = com.example.ui.localizedUiText("Actualizando resultados…"),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
              items(rows, key = { row -> row.joinToString("_") { it.guid } }) { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  rowItems.forEach { item ->
                    val installedMatch = installedExtensions.find {
                      it.id.equals(item.guid, ignoreCase = true) ||
                        it.name.equals(item.name, ignoreCase = true)
                    }
                    LaunchedEffect(item.iconUrl) {
                      val u = item.iconUrl
                      if (!u.isNullOrBlank() && u !in iconCache) {
                        AmoCatalogClient.fetchImage(u, maxDimPx = 192)?.let { bmp ->
                          iconCache[u] = bmp
                        }
                      }
                    }
                    AmoAddonGridCard(
                      item = item,
                      iconBitmap = installedMatch?.let { extensionIcons[it.id] } ?: item.iconUrl?.let { iconCache[it] },
                      installedState = installedMatch,
                      onOpenDetail = { onOpenDetail(item) },
                      onInstall = { item.downloadUrl?.let(onInstallUrl) },
                      onOpen = { installedMatch?.let { onOpenPopup(it.id) } },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (cols == 2 && rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                  }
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
      title = { Text(com.example.ui.localizedUiText("Desinstalar ${target.name}")) },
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
private fun AmoAddonGridCard(
  item: AmoAddonItem,
  iconBitmap: Bitmap?,
  installedState: InstalledExtensionState?,
  onOpenDetail: () -> Unit,
  onInstall: () -> Unit,
  onOpen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = installedState?.installStatus
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onOpenDetail)
      .testTag("store_ext_card_${item.slug}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AmoAddonIcon(bitmap = iconBitmap, size = 48.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = item.name,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (item.isRecommended) {
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = com.example.ui.localizedUiText("Recomendada por Mozilla"),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
          Text(
            text = item.developer,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (item.rating > 0f) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = String.format(Locale.US, "%.1f", item.rating),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (item.averageDailyUsers > 0L) {
              Text(
                text = com.example.ui.localizedUiText("${AmoCatalogClient.formatDailyUsers(item.averageDailyUsers)} usuarios"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }

      Text(
        text = com.example.ui.localizedUiText(item.summary.ifBlank { "Extensión de Firefox compatible con DexBrowser." }),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        when (status) {
          ExtensionInstallStatus.INSTALLING -> {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
          }
          ExtensionInstallStatus.READY -> {
            FilledTonalButton(
              onClick = onOpen,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Abrir"))
            }
          }
          else -> {
            Button(
              onClick = onInstall,
              enabled = item.downloadUrl != null,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
              Text(com.example.ui.localizedUiText("Instalar"))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StoreInstalledExtensionRow(
  ext: InstalledExtensionState,
  iconBitmap: Bitmap?,
  onToggleEnabled: (Boolean) -> Unit,
  onTogglePrivate: (Boolean) -> Unit,
  onOpenPopup: () -> Unit,
  onOpenAsPage: () -> Unit,
  onOpenOptions: () -> Unit,
  onRequestUninstall: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ExtensionIconBadge(ext = ext, bitmap = iconBitmap, modifier = Modifier.size(44.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (ext.version.isNotBlank()) "${ext.name}  v${ext.version}" else ext.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = com.example.ui.localizedUiText(ext.description.ifBlank { "Extensión instalada" }),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (ext.installStatus == ExtensionInstallStatus.INSTALLING) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
          Switch(checked = ext.enabled, onCheckedChange = onToggleEnabled)
        }
      }

      if (ext.installStatus == ExtensionInstallStatus.READY) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = com.example.ui.localizedUiText("Privado"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Switch(checked = ext.allowedInPrivate, onCheckedChange = onTogglePrivate)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (ext.enabled) {
              FilledTonalButton(onClick = onOpenPopup) { Text(com.example.ui.localizedUiText("Abrir")) }
              OutlinedButton(onClick = onOpenAsPage) { Text(com.example.ui.localizedUiText("Página")) }
              if (!ext.optionsPageUrl.isNullOrBlank()) {
                OutlinedButton(onClick = onOpenOptions) { Text(com.example.ui.localizedUiText("Opciones")) }
              }
            }
            IconButton(onClick = onRequestUninstall) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = com.example.ui.localizedUiText("Desinstalar ${ext.name}"),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun DexStoreExtensionDetailPage(
  item: AmoAddonItem,
  installedState: InstalledExtensionState?,
  extensionIcon: Bitmap?,
  onBack: () -> Unit,
  onInstallUrl: (String) -> Unit,
  onOpenPopup: (String) -> Unit,
  onOpenAsPage: (String) -> Unit,
  onOpenOptions: (String) -> Unit,
  onToggleEnabled: (InstalledExtensionState, Boolean) -> Unit,
  onTogglePrivate: (InstalledExtensionState, Boolean) -> Unit,
  onUninstall: (InstalledExtensionState) -> Unit,
  onOpenAmoPage: (String) -> Unit,
) {
  BackHandler { onBack() }

  var loadedIcon by remember(item.iconUrl) { mutableStateOf(extensionIcon) }
  var lightboxUrl by remember { mutableStateOf<String?>(null) }
  var showUninstallDialog by remember { mutableStateOf(false) }
  val previewBitmaps = remember(item.guid) { mutableStateMapOf<String, Bitmap>() }

  LaunchedEffect(item.iconUrl, extensionIcon) {
    if (extensionIcon != null) {
      loadedIcon = extensionIcon
    } else if (!item.iconUrl.isNullOrBlank()) {
      loadedIcon = AmoCatalogClient.fetchImage(item.iconUrl, maxDimPx = 256)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Top bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("store_ext_detail_back")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver a Dex Store"))
      }
      TextButton(onClick = { onOpenAmoPage(item.amoPageUrl) }) {
        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(com.example.ui.localizedUiText("Ver en Mozilla"))
      }
    }

    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      AmoAddonIcon(bitmap = loadedIcon, size = 76.dp)
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (item.isRecommended) {
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = com.example.ui.localizedUiText("Recomendada por Mozilla"),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Text(
          text = item.developer,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = com.example.ui.localizedUiText("Extensión de Firefox · Mozilla Add-ons"),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Metadata strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = if (item.rating > 0f) String.format(Locale.US, "%.1f", item.rating) else "—",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Text(com.example.ui.localizedUiText("${item.reviewCount} reseñas"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      VerticalDivider(modifier = Modifier.height(30.dp))
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = AmoCatalogClient.formatDailyUsers(item.averageDailyUsers),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
        Text(com.example.ui.localizedUiText("Usuarios diarios"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      if (item.version.isNotBlank()) {
        VerticalDivider(modifier = Modifier.height(30.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = com.example.ui.localizedUiText("v${item.version}"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(com.example.ui.localizedUiText("Versión"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    // Actions row
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      when (installedState?.installStatus) {
        ExtensionInstallStatus.INSTALLING -> {
          Button(onClick = {}, enabled = false) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(com.example.ui.localizedUiText("Instalando…"))
          }
        }
        ExtensionInstallStatus.READY -> {
          Button(
            onClick = { onOpenPopup(installedState.id) },
            enabled = installedState.enabled,
          ) {
            Text(com.example.ui.localizedUiText("Abrir popup"))
          }
          FilledTonalButton(
            onClick = { onOpenAsPage(installedState.id) },
            enabled = installedState.enabled,
          ) {
            Text(com.example.ui.localizedUiText("Abrir página"))
          }
          if (!installedState.optionsPageUrl.isNullOrBlank()) {
            OutlinedButton(
              onClick = { onOpenOptions(installedState.id) },
              enabled = installedState.enabled,
            ) {
              Text(com.example.ui.localizedUiText("Opciones"))
            }
          }
          OutlinedButton(onClick = { showUninstallDialog = true }) {
            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText("Desinstalar"))
          }
        }
        else -> {
          Button(
            onClick = { item.downloadUrl?.let(onInstallUrl) },
            enabled = item.downloadUrl != null,
            modifier = Modifier.testTag("store_ext_detail_install"),
          ) {
            Text(com.example.ui.localizedUiText("Instalar en DexBrowser"))
          }
        }
      }
    }

    if (installedState?.installStatus == ExtensionInstallStatus.READY) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(com.example.ui.localizedUiText("Activa"), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = installedState.enabled, onCheckedChange = { onToggleEnabled(installedState, it) })
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(com.example.ui.localizedUiText("Modo privado"), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = installedState.allowedInPrivate, onCheckedChange = { onTogglePrivate(installedState, it) })
          }
        }
      }
    }

    // Screenshots from Mozilla Add-ons
    if (item.previewUrls.isNotEmpty()) {
      Text(
        text = com.example.ui.localizedUiText("Capturas de pantalla"),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(item.previewUrls, key = { it }) { url ->
          LaunchedEffect(url) {
            if (url !in previewBitmaps) {
              AmoCatalogClient.fetchImage(url, maxDimPx = 960)?.let { bmp ->
                previewBitmaps[url] = bmp
              }
            }
          }
          val bmp = previewBitmaps[url]
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier
              .width(300.dp)
              .aspectRatio(16f / 10f)
              .clip(RoundedCornerShape(16.dp))
              .clickable(enabled = bmp != null) { lightboxUrl = url },
          ) {
            if (bmp != null) {
              Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = com.example.ui.localizedUiText("Captura de ${item.name}"),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
              }
            }
          }
        }
      }
    }

    // Description
    HorizontalDivider()
    Text(
      text = com.example.ui.localizedUiText("Acerca de esta extensión"),
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
    Text(
      text = com.example.ui.localizedUiText(item.description.ifBlank { "Extensión oficial alojada en Mozilla Add-ons." }),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Permissions transparency
    if (item.permissions.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(com.example.ui.localizedUiText("Permisos declarados (${item.permissions.size})"), style = MaterialTheme.typography.titleSmall)
          }
          Text(
            text = item.permissions.take(12).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    Spacer(Modifier.height(12.dp))
  }

  lightboxUrl?.let { url ->
    val bmp = previewBitmaps[url]
    if (bmp != null) {
      Dialog(
        onDismissRequest = { lightboxUrl = null },
        properties = DialogProperties(usePlatformDefaultWidth = false),
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .clickable { lightboxUrl = null },
          contentAlignment = Alignment.Center,
        ) {
          Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = com.example.ui.localizedUiText("Captura ampliada de ${item.name}"),
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 960.dp)
              .padding(20.dp),
          )
          IconButton(
            onClick = { lightboxUrl = null },
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(16.dp)
              .background(Color.Black.copy(alpha = 0.55f), CircleShape),
          ) {
            Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar captura"), tint = Color.White)
          }
        }
      }
    }
  }

  if (showUninstallDialog && installedState != null) {
    AlertDialog(
      onDismissRequest = { showUninstallDialog = false },
      title = { Text(com.example.ui.localizedUiText("Desinstalar ${installedState.name}")) },
      text = { Text(com.example.ui.localizedUiText("Se eliminará esta extensión y sus datos locales en DexBrowser.")) },
      confirmButton = {
        Button(
          onClick = {
            onUninstall(installedState)
            showUninstallDialog = false
          },
        ) {
          Text(com.example.ui.localizedUiText("Desinstalar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showUninstallDialog = false }) {
          Text(com.example.ui.localizedUiText("Cancelar"))
        }
      },
    )
  }
}

@Composable
private fun AmoAddonIcon(
  bitmap: Bitmap?,
  size: Dp,
) {
  Surface(
    shape = RoundedCornerShape(size * 0.24f),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    modifier = Modifier.size(size),
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (bitmap != null && !bitmap.isRecycled) {
        Image(
          bitmap = bitmap.asImageBitmap(),
          contentDescription = null,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(size * 0.72f)
            .clip(RoundedCornerShape(size * 0.14f)),
        )
      } else {
        Icon(
          imageVector = Icons.Filled.Extension,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(size * 0.5f),
        )
      }
    }
  }
}
