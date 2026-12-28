package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DexStoreCatalog
import com.example.data.DexStoreItem
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState
import com.example.data.InstalledWebApp
import com.example.engine.AmoAddonItem
import com.example.engine.UrlUtils

private enum class DexStoreTab { APPS, EXTENSIONS }

private sealed interface DexStoreRoute {
  data object Home : DexStoreRoute
  data class AppDetail(val item: DexStoreItem) : DexStoreRoute
  data class ExtensionDetail(val addon: AmoAddonItem) : DexStoreRoute
}

@Composable
fun DexStoreView(
  installedWebApps: List<InstalledWebApp>,
  pinnedTaskbarAppIds: Set<String>,
  onInstallItem: (DexStoreItem, openNow: Boolean, pinTaskbar: Boolean) -> Unit,
  onTogglePinTaskbar: (String) -> Unit,
  modifier: Modifier = Modifier,
  webAppIcons: Map<String, Bitmap> = emptyMap(),
  pinnedDesktopAppIds: Set<String> = emptySet(),
  onTogglePinDesktop: (String) -> Unit = {},
  onUninstallWebApp: (InstalledWebApp) -> Unit = {},
  onFetchLogo: suspend (String) -> Bitmap? = { null },
  onNotify: (String) -> Unit = {},
  installedExtensions: List<InstalledExtensionState> = emptyList(),
  extensionIcons: Map<String, Bitmap> = emptyMap(),
  onInstallExtensionFromUrl: (String) -> Unit = {},
  onImportLocalXpi: () -> Unit = {},
  onToggleExtensionEnabled: (InstalledExtensionState, Boolean) -> Unit = { _, _ -> },
  onToggleExtensionPrivate: (InstalledExtensionState, Boolean) -> Unit = { _, _ -> },
  onOpenExtensionPopup: (String) -> Unit = {},
  onOpenExtensionAsPage: (String) -> Unit = {},
  onOpenExtensionOptions: (String) -> Unit = {},
  onUninstallExtension: (InstalledExtensionState) -> Unit = {},
  onOpenAmoPage: (String) -> Unit = {},
  extensionOpenRequest: Int = 0,
) {
  var selectedTab by remember { mutableStateOf(DexStoreTab.APPS) }
  var selectedCategory by remember { mutableStateOf("Todas") }
  var query by remember { mutableStateOf("") }
  var extQuery by remember { mutableStateOf("") }
  var selectedItemId by remember { mutableStateOf<String?>(null) }
  var selectedAddon by remember { mutableStateOf<AmoAddonItem?>(null) }
  val storeLogos = remember { mutableStateMapOf<String, Bitmap>() }

  LaunchedEffect(extensionOpenRequest) {
    if (extensionOpenRequest > 0) {
      selectedTab = DexStoreTab.EXTENSIONS
      selectedItemId = null
      selectedAddon = null
      extQuery = ""
    }
  }

  LaunchedEffect(Unit) {
    val semaphore = Semaphore(6)
    coroutineScope {
      DexStoreCatalog.items
        .filterNot { hasCustomBrandIcon(it.iconKey) }
        .map { item ->
          async {
            if (item.id !in storeLogos) {
              semaphore.withPermit {
                val bmp = runCatching { onFetchLogo(item.url) }.getOrNull()
                if (bmp != null) {
                  storeLogos[item.id] = bmp
                }
              }
            }
          }
        }.awaitAll()
    }
  }

  val installedByUrl = remember(installedWebApps) {
    installedWebApps.associateBy { it.url.trimEnd('/').lowercase() }
  }
  val route: DexStoreRoute = remember(selectedItemId, selectedAddon) {
    val item = selectedItemId?.let { id -> DexStoreCatalog.items.find { it.id == id } }
    when {
      item != null -> DexStoreRoute.AppDetail(item)
      selectedAddon != null -> DexStoreRoute.ExtensionDetail(selectedAddon!!)
      else -> DexStoreRoute.Home
    }
  }

  AnimatedContent(
    targetState = route,
    transitionSpec = {
      if (targetState !is DexStoreRoute.Home) {
        (slideInHorizontally { it / 5 } + fadeIn()) togetherWith fadeOut()
      } else {
        fadeIn() togetherWith (slideOutHorizontally { it / 5 } + fadeOut())
      }
    },
    label = "dex_store_nav",
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
  ) { currentRoute ->
    when (currentRoute) {
      is DexStoreRoute.AppDetail -> {
        val detailItem = currentRoute.item
        val installedApp = installedByUrl[detailItem.url.trimEnd('/').lowercase()]
        DexStoreAppDetailPage(
          item = detailItem,
          installedApp = installedApp,
          iconBitmap = storeLogos[detailItem.id] ?: installedApp?.let { webAppIcons[it.id] },
          isPinnedTaskbar = installedApp != null && installedApp.id in pinnedTaskbarAppIds,
          isPinnedDesktop = installedApp != null && installedApp.id in pinnedDesktopAppIds,
          relatedItems = remember(detailItem.id, detailItem.category) {
            DexStoreCatalog.items
              .filter { it.id != detailItem.id && it.category == detailItem.category }
              .ifEmpty { DexStoreCatalog.items.filter { it.id != detailItem.id }.take(3) }
          },
          installedByUrl = installedByUrl,
          webAppIcons = webAppIcons,
          storeLogos = storeLogos,
          onBack = { selectedItemId = null },
          onSelectRelated = { selectedItemId = it.id },
          onInstallItem = onInstallItem,
          onTogglePinTaskbar = onTogglePinTaskbar,
          onTogglePinDesktop = onTogglePinDesktop,
          onUninstallWebApp = onUninstallWebApp,
          onNotify = onNotify,
        )
      }
      is DexStoreRoute.ExtensionDetail -> {
        val addon = currentRoute.addon
        val installedMatch = installedExtensions.find {
          it.id.equals(addon.guid, ignoreCase = true) ||
            it.name.equals(addon.name, ignoreCase = true)
        }
        DexStoreExtensionDetailPage(
          item = addon,
          installedState = installedMatch,
          extensionIcon = installedMatch?.let { extensionIcons[it.id] },
          onBack = { selectedAddon = null },
          onInstallUrl = onInstallExtensionFromUrl,
          onOpenPopup = onOpenExtensionPopup,
          onOpenAsPage = onOpenExtensionAsPage,
          onOpenOptions = onOpenExtensionOptions,
          onToggleEnabled = onToggleExtensionEnabled,
          onTogglePrivate = onToggleExtensionPrivate,
          onUninstall = onUninstallExtension,
          onOpenAmoPage = onOpenAmoPage,
        )
      }
      DexStoreRoute.Home -> {
        DexStoreCatalogHome(
          selectedTab = selectedTab,
          onTabChange = { selectedTab = it },
          selectedCategory = selectedCategory,
          query = if (selectedTab == DexStoreTab.APPS) query else extQuery,
          installedByUrl = installedByUrl,
          webAppIcons = webAppIcons,
          storeLogos = storeLogos,
          pinnedTaskbarAppIds = pinnedTaskbarAppIds,
          onCategoryChange = { selectedCategory = it },
          onQueryChange = { if (selectedTab == DexStoreTab.APPS) query = it else extQuery = it },
          onOpenDetail = { selectedItemId = it.id },
          onInstallItem = onInstallItem,
          onTogglePinTaskbar = onTogglePinTaskbar,
          installedExtensions = installedExtensions,
          extensionIcons = extensionIcons,
          onOpenExtensionDetail = { selectedAddon = it },
          onInstallExtensionFromUrl = onInstallExtensionFromUrl,
          onImportLocalXpi = onImportLocalXpi,
          onToggleExtensionEnabled = onToggleExtensionEnabled,
          onToggleExtensionPrivate = onToggleExtensionPrivate,
          onOpenExtensionPopup = onOpenExtensionPopup,
          onOpenExtensionAsPage = onOpenExtensionAsPage,
          onOpenExtensionOptions = onOpenExtensionOptions,
          onUninstallExtension = onUninstallExtension,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DexStoreCatalogHome(
  selectedTab: DexStoreTab,
  onTabChange: (DexStoreTab) -> Unit,
  selectedCategory: String,
  query: String,
  installedByUrl: Map<String, InstalledWebApp>,
  webAppIcons: Map<String, Bitmap>,
  storeLogos: Map<String, Bitmap>,
  pinnedTaskbarAppIds: Set<String>,
  onCategoryChange: (String) -> Unit,
  onQueryChange: (String) -> Unit,
  onOpenDetail: (DexStoreItem) -> Unit,
  onInstallItem: (DexStoreItem, openNow: Boolean, pinTaskbar: Boolean) -> Unit,
  onTogglePinTaskbar: (String) -> Unit,
  installedExtensions: List<InstalledExtensionState>,
  extensionIcons: Map<String, Bitmap>,
  onOpenExtensionDetail: (AmoAddonItem) -> Unit,
  onInstallExtensionFromUrl: (String) -> Unit,
  onImportLocalXpi: () -> Unit,
  onToggleExtensionEnabled: (InstalledExtensionState, Boolean) -> Unit,
  onToggleExtensionPrivate: (InstalledExtensionState, Boolean) -> Unit,
  onOpenExtensionPopup: (String) -> Unit,
  onOpenExtensionAsPage: (String) -> Unit,
  onOpenExtensionOptions: (String) -> Unit,
  onUninstallExtension: (InstalledExtensionState) -> Unit,
) {
  val filteredItems = remember(selectedCategory, query) {
    val q = query.trim().lowercase()
    DexStoreCatalog.items.filter { item ->
      val catOk = selectedCategory == "Todas" || item.category == selectedCategory
      val qOk = q.isEmpty() ||
        item.title.lowercase().contains(q) ||
        item.developer.lowercase().contains(q) ||
        item.description.lowercase().contains(q) ||
        item.category.lowercase().contains(q)
      catOk && qOk
    }
  }
  val featuredItems = remember { DexStoreCatalog.items.filter { it.featured } }
  val showFeatured = query.isBlank() && selectedCategory == "Todas"
  val readyExtCount = remember(installedExtensions) {
    installedExtensions.count { it.installStatus == ExtensionInstallStatus.READY }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWide = maxWidth >= 600.dp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Storefront,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column {
              Text(
                text = com.example.ui.localizedUiText("Dex Store"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              )
              Text(
                text = com.example.ui.localizedUiText(if (selectedTab == DexStoreTab.APPS) {
                  "Apps web listas para tu escritorio horizontal"
                } else {
                  "Extensiones oficiales de Mozilla Add-ons"
                }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
              Text(com.example.ui.localizedUiText(if (selectedTab == DexStoreTab.APPS) "Buscar apps…" else "Buscar extensiones…"))
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .width(280.dp)
              .testTag("store_search_input"),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = com.example.ui.localizedUiText("Dex Store"),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
          OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
              Text(com.example.ui.localizedUiText(if (selectedTab == DexStoreTab.APPS) "Buscar apps…" else "Buscar extensiones de Firefox…"))
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("store_search_input"),
          )
        }
      }

      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .widthIn(max = 380.dp)
          .fillMaxWidth()
          .testTag("store_section_switcher"),
      ) {
        SegmentedButton(
          selected = selectedTab == DexStoreTab.APPS,
          onClick = { onTabChange(DexStoreTab.APPS) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          icon = {
            SegmentedButtonDefaults.Icon(active = selectedTab == DexStoreTab.APPS) {
              Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          },
          label = { Text(com.example.ui.localizedUiText("Apps"), maxLines = 1) },
        )
        SegmentedButton(
          selected = selectedTab == DexStoreTab.EXTENSIONS,
          onClick = { onTabChange(DexStoreTab.EXTENSIONS) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          icon = {
            SegmentedButtonDefaults.Icon(active = selectedTab == DexStoreTab.EXTENSIONS) {
              Icon(Icons.Filled.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          },
          label = {
            Text(
              text = com.example.ui.localizedUiText(if (readyExtCount > 0) "Extensiones ($readyExtCount)" else "Extensiones"),
              maxLines = 1,
            )
          },
        )
      }

      if (selectedTab == DexStoreTab.EXTENSIONS) {
        DexStoreExtensionsBrowser(
          query = query,
          installedExtensions = installedExtensions,
          extensionIcons = extensionIcons,
          onOpenDetail = onOpenExtensionDetail,
          onInstallUrl = onInstallExtensionFromUrl,
          onOpenPopup = onOpenExtensionPopup,
          onOpenAsPage = onOpenExtensionAsPage,
          onOpenOptions = onOpenExtensionOptions,
          onToggleEnabled = onToggleExtensionEnabled,
          onTogglePrivate = onToggleExtensionPrivate,
          onUninstall = onUninstallExtension,
          onImportLocalXpi = onImportLocalXpi,
          modifier = Modifier.weight(1f),
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DexStoreCatalog.categories.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { onCategoryChange(cat) },
              label = { Text(com.example.ui.localizedUiText(cat)) },
            )
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
        if (showFeatured && featuredItems.isNotEmpty()) {
          item(key = "featured_section") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = com.example.ui.localizedUiText("Destacadas"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              )
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(featuredItems, key = { "feat_${it.id}" }) { item ->
                  val installedApp = installedByUrl[item.url.trimEnd('/').lowercase()]
                  DexStoreFeaturedCard(
                    item = item,
                    iconBitmap = storeLogos[item.id] ?: installedApp?.let { webAppIcons[it.id] },
                    isInstalled = installedApp != null,
                    onOpenDetail = { onOpenDetail(item) },
                    onPrimaryAction = { onInstallItem(item, installedApp != null, false) },
                  )
                }
              }
            }
          }
        }

        item(key = "catalog_header") {
          Text(
            text = com.example.ui.localizedUiText(if (selectedCategory == "Todas") "Todas las aplicaciones" else selectedCategory),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          )
        }

        if (filteredItems.isEmpty()) {
          item(key = "empty_state") {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = com.example.ui.localizedUiText("No se encontraron apps para «$query»."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        } else {
          val columns = if (isWide) 2 else 1
          val rows = filteredItems.chunked(columns)
          items(rows.size, key = { "row_$it" }) { rowIndex ->
            val rowItems = rows[rowIndex]
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              rowItems.forEach { item ->
                val installedApp = installedByUrl[item.url.trimEnd('/').lowercase()]
                DexStoreCatalogCard(
                  item = item,
                  installedApp = installedApp,
                  iconBitmap = storeLogos[item.id] ?: installedApp?.let { webAppIcons[it.id] },
                  isPinnedBar = installedApp != null && installedApp.id in pinnedTaskbarAppIds,
                  onOpenDetail = { onOpenDetail(item) },
                  onInstallOrOpen = { onInstallItem(item, installedApp != null, false) },
                  onTogglePinTaskbar = { installedApp?.let { onTogglePinTaskbar(it.id) } },
                  modifier = Modifier.weight(1f),
                )
              }
              if (rowItems.size < columns) {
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

@Composable
private fun DexStoreFeaturedCard(
  item: DexStoreItem,
  iconBitmap: Bitmap?,
  isInstalled: Boolean,
  onOpenDetail: () -> Unit,
  onPrimaryAction: () -> Unit,
) {
  val primary = Color(item.colorHex)
  Surface(
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    tonalElevation = 3.dp,
    modifier = Modifier
      .width(300.dp)
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onOpenDetail)
      .testTag("store_featured_${item.id}"),
  ) {
    Column {
      // Mini preview banner matching the app's UI
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(112.dp),
      ) {
        item.screenshots.firstOrNull()?.let { shot ->
          DexStoreMiniaturePreview(
            item = item,
            layout = shot.layout,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
              ),
            ),
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = primary.copy(alpha = 0.92f),
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp),
        ) {
          Text(
            text = com.example.ui.localizedUiText(item.category),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DexStoreAppIcon(item = item, iconBitmap = iconBitmap, size = 44.dp, cornerRadius = 12.dp)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = com.example.ui.localizedUiText(item.title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = item.developer,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        FilledTonalButton(
          onClick = onPrimaryAction,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
        ) {
          Text(com.example.ui.localizedUiText(if (isInstalled) "Abrir" else "Instalar"), maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun DexStoreCatalogCard(
  item: DexStoreItem,
  installedApp: InstalledWebApp?,
  iconBitmap: Bitmap?,
  isPinnedBar: Boolean,
  onOpenDetail: () -> Unit,
  onInstallOrOpen: () -> Unit,
  onTogglePinTaskbar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onOpenDetail)
      .testTag("store_card_${item.id}"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DexStoreAppIcon(
        item = item,
        iconBitmap = iconBitmap,
        size = 54.dp,
        cornerRadius = 14.dp,
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = com.example.ui.localizedUiText(item.title),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${item.developer} · ${com.example.ui.localizedUiText(item.category)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = com.example.ui.localizedUiText(item.description),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (installedApp != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 2.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(13.dp),
            )
      Text(
        text = com.example.ui.localizedUiText(if (isPinnedBar) "Instalada · En barra" else "Instalada"),
        style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (installedApp == null) {
          Button(
            onClick = onInstallOrOpen,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          ) {
            Text(com.example.ui.localizedUiText("Instalar"), maxLines = 1)
          }
        } else {
          FilledTonalButton(
            onClick = onInstallOrOpen,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          ) {
            Text(com.example.ui.localizedUiText("Abrir"), maxLines = 1)
          }
          TextButton(
            onClick = onTogglePinTaskbar,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
          ) {
            Text(
              text = com.example.ui.localizedUiText(if (isPinnedBar) "En barra" else "Fijar"),
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DexStoreAppDetailPage(
  item: DexStoreItem,
  installedApp: InstalledWebApp?,
  iconBitmap: Bitmap?,
  isPinnedTaskbar: Boolean,
  isPinnedDesktop: Boolean,
  relatedItems: List<DexStoreItem>,
  installedByUrl: Map<String, InstalledWebApp>,
  webAppIcons: Map<String, Bitmap>,
  storeLogos: Map<String, Bitmap>,
  onBack: () -> Unit,
  onSelectRelated: (DexStoreItem) -> Unit,
  onInstallItem: (DexStoreItem, openNow: Boolean, pinTaskbar: Boolean) -> Unit,
  onTogglePinTaskbar: (String) -> Unit,
  onTogglePinDesktop: (String) -> Unit,
  onUninstallWebApp: (InstalledWebApp) -> Unit,
  onNotify: (String) -> Unit,
) {
  val context = LocalContext.current
  var lightboxIndex by remember { mutableStateOf<Int?>(null) }

  BackHandler(enabled = true) {
    if (lightboxIndex != null) {
      lightboxIndex = null
    } else {
      onBack()
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Top Play Store detail bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("store_detail_back"),
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver a Dex Store"))
      }
      Text(
        text = com.example.ui.localizedUiText("Dex Store"),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1f),
      )
      val copiedLinkPrefix = com.example.ui.localizedUiText("Enlace copiado:")
      IconButton(
        onClick = {
          val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
          cm?.setPrimaryClip(ClipData.newPlainText("url", item.url))
          onNotify("$copiedLinkPrefix ${UrlUtils.displayHost(item.url)}")
        },
        modifier = Modifier.testTag("store_detail_share"),
      ) {
        Icon(Icons.Filled.Share, contentDescription = com.example.ui.localizedUiText("Copiar enlace de ${item.title}"))
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        DexStoreAppIcon(
          item = item,
          iconBitmap = iconBitmap,
          size = 84.dp,
          cornerRadius = 22.dp,
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = com.example.ui.localizedUiText(item.title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = item.developer,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = com.example.ui.localizedUiText(item.category),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text = com.example.ui.localizedUiText("App Web · Ventana Dex"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Action buttons (Install / Open / Pin / Uninstall)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (installedApp == null) {
          Button(
            onClick = { onInstallItem(item, false, false) },
            modifier = Modifier.testTag("store_detail_install"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText("Instalar en Dex"))
          }
          FilledTonalButton(
            onClick = { onInstallItem(item, true, false) },
            modifier = Modifier.testTag("store_detail_open_now"),
          ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText("Abrir ahora"))
          }
        } else {
          Button(
            onClick = { onInstallItem(item, true, false) },
            modifier = Modifier.testTag("store_detail_open"),
          ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText("Abrir"))
          }
          FilledTonalButton(
            onClick = { onTogglePinTaskbar(installedApp.id) },
            modifier = Modifier.testTag("store_detail_pin_taskbar"),
          ) {
            Icon(
              imageVector = if (isPinnedTaskbar) Icons.Filled.Check else Icons.Filled.PushPin,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText(if (isPinnedTaskbar) "En la barra" else "Fijar en barra"))
          }
          OutlinedButton(
            onClick = { onTogglePinDesktop(installedApp.id) },
            modifier = Modifier.testTag("store_detail_pin_desktop"),
          ) {
            Icon(Icons.Filled.DesktopWindows, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(com.example.ui.localizedUiText(if (isPinnedDesktop) "En escritorio" else "Poner en escritorio"))
          }
          TextButton(
            onClick = { onUninstallWebApp(installedApp) },
            modifier = Modifier.testTag("store_detail_uninstall"),
          ) {
            Icon(
              Icons.Filled.DeleteOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Desinstalar"), color = MaterialTheme.colorScheme.error)
          }
        }
      }

      // Honest metadata strip (Play Store structure, zero invented metrics)
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DetailMetaCell(
            com.example.ui.localizedUiText("Categoría"),
            com.example.ui.localizedUiText(item.category),
            Modifier.weight(1f),
          )
          VerticalDivider(modifier = Modifier.height(28.dp))
          DetailMetaCell(
            com.example.ui.localizedUiText("Formato"),
            com.example.ui.localizedUiText("App Web"),
            Modifier.weight(1f),
          )
          VerticalDivider(modifier = Modifier.height(28.dp))
          DetailMetaCell(
            com.example.ui.localizedUiText("Dominio"),
            UrlUtils.displayHost(item.url),
            Modifier.weight(1.2f),
          )
        }
      }

      // Screenshots Carousel
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = com.example.ui.localizedUiText("Capturas de pantalla"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          )
          Text(
            text = com.example.ui.localizedUiText("Toca para ampliar"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(item.screenshots.indices.toList(), key = { "shot_${item.id}_$it" }) { idx ->
            DexStoreScreenshotCard(
              item = item,
              screenshot = item.screenshots[idx],
              onClick = { lightboxIndex = idx },
              modifier = Modifier.width(292.dp),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

      // About this app
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = com.example.ui.localizedUiText("Acerca de esta app"),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
          text = com.example.ui.localizedUiText(item.longDescription),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          item.highlights.forEach { bullet ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = com.example.ui.localizedUiText(bullet),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (relatedItems.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = com.example.ui.localizedUiText("Apps similares"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(relatedItems, key = { "rel_${it.id}" }) { rel ->
              val relInstalled = installedByUrl[rel.url.trimEnd('/').lowercase()]
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                  .width(172.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onSelectRelated(rel) },
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  DexStoreAppIcon(
                    item = rel,
                    iconBitmap = storeLogos[rel.id] ?: relInstalled?.let { webAppIcons[it.id] },
                    size = 42.dp,
                    cornerRadius = 11.dp,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = rel.title,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = rel.developer,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))
    }
  }

  lightboxIndex?.let { startIdx ->
    DexStoreScreenshotLightbox(
      item = item,
      initialIndex = startIdx,
      onDismiss = { lightboxIndex = null },
    )
  }
}

@Composable
private fun DetailMetaCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}
