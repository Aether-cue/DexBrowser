package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewSidebar
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.ActiveDownloadProgress
import com.example.data.BookmarkEntity
import com.example.data.BrowserSettings
import com.example.data.DesktopMediaType
import com.example.data.DesktopSnapMode
import com.example.data.DesktopToolType
import com.example.data.DesktopWallpaperPreset
import com.example.data.DesktopWindowKind
import com.example.data.DesktopWindowState
import com.example.data.DownloadEntity
import com.example.data.ExtensionInstallStatus
import com.example.data.FavoriteSite
import com.example.data.HistoryEntity
import com.example.data.InstalledExtensionState
import com.example.data.InstalledWebApp
import com.example.data.KomaSpace
import com.example.data.TabState
import com.example.data.WebAppNavState
import com.example.engine.UrlUtils
import kotlinx.coroutines.delay
import org.mozilla.geckoview.GeckoSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun DesktopWorkspaceView(
  windows: List<DesktopWindowState>,
  tabs: List<TabState>,
  installedWebApps: List<InstalledWebApp>,
  webAppUrls: Map<String, String>,
  webAppIcons: Map<String, Bitmap>,
  spaces: List<KomaSpace>,
  activeSpaceId: String,
  activeDownloads: Map<Long, ActiveDownloadProgress>,
  settings: BrowserSettings,
  sessionForTab: (String) -> GeckoSession?,
  ensureWebAppSession: (InstalledWebApp) -> GeckoSession,
  onNavigateTab: (tabId: String, queryOrUrl: String) -> Unit,
  onSelectSpace: (String) -> Unit,
  onOpenTabWindow: (String) -> Unit,
  onNewTabAndOpenWindow: () -> Unit,
  onOpenWebAppWindow: (InstalledWebApp) -> Unit,
  onOpenToolWindow: (DesktopToolType) -> Unit,
  onFocusWindow: (String) -> Unit,
  onMinimizeWindow: (String) -> Unit,
  onCloseWindow: (String) -> Unit,
  onSnapWindow: (String, DesktopSnapMode) -> Unit,
  onMoveOrResizeWindow: (String, Float, Float, Float, Float) -> Unit,
  onExitDesktopMode: () -> Unit = {},
  onToggleShowDesktop: () -> Unit = {},
  renderToolContent: @Composable (DesktopToolType) -> Unit,
  modifier: Modifier = Modifier,
  desktopCount: Int = 2,
  activeDesktopIndex: Int = 0,
  onSelectDesktop: (Int) -> Unit = {},
  onAddDesktop: () -> Unit = {},
  onRemoveDesktop: (Int) -> Unit = {},
  onMoveWindowToDesktop: (String, Int) -> Unit = { _, _ -> },
  pinnedDesktopAppIds: Set<String> = emptySet(),
  pinnedTaskbarAppIds: Set<String> = emptySet(),
  desktopShortcutPositions: Map<String, Pair<Float, Float>> = emptyMap(),
  onTogglePinDesktop: (String) -> Unit = {},
  onTogglePinTaskbar: (String) -> Unit = {},
  onMoveDesktopShortcut: (String, Float, Float) -> Unit = { _, _, _ -> },
  onResetDesktopShortcuts: () -> Unit = {},
  onHideDexFilesTool: () -> Unit = {},
  onInstallDexShortcut: (String) -> Unit = {},
  onWallpaperChange: (DesktopWallpaperPreset) -> Unit = {},
  onCustomWallpaperSelected: (String?) -> Unit = {},
  onRepeatOnboarding: () -> Unit = {},
  extensions: List<InstalledExtensionState> = emptyList(),
  extensionIcons: Map<String, Bitmap> = emptyMap(),
  onOpenExtensionPopup: (String) -> Unit = {},
  onOpenExtensionAsPage: (String) -> Unit = {},
  onOpenExtensionOptions: (String) -> Unit = {},
  favorites: List<FavoriteSite> = emptyList(),
  bookmarkedUrls: Set<String> = emptySet(),
  activeExtensionsCount: Int = 0,
  onSwitchWindowTab: (windowId: String, tabId: String) -> Unit = { _, _ -> },
  onCloseTab: (String) -> Unit = {},
  onToggleBookmark: (String) -> Unit = {},
  onAdjustZoom: (String, Int) -> Unit = { _, _ -> },
  onResetZoom: (String) -> Unit = {},
  onToggleTabDesktopMode: (String) -> Unit = {},
  onOpenExtensionsMenu: () -> Unit = {},
  onOpenSecurityDialog: (String) -> Unit = {},
  onNewTabInWindow: (windowId: String) -> Unit = { _ -> onNewTabAndOpenWindow() },
  onToggleImmersiveMode: () -> Unit = {},
  bookmarks: List<BookmarkEntity> = emptyList(),
  history: List<HistoryEntity> = emptyList(),
  webAppNavStates: Map<String, WebAppNavState> = emptyMap(),
  onNewPrivateTabAndOpenWindow: () -> Unit = {},
  onDuplicateTabInNewWindow: (String) -> Unit = {},
  onCascadeWindows: () -> Unit = {},
  onTileWindows: (Boolean) -> Unit = {},
  onOpenUrlInNewBrowserWindow: (String) -> Unit = {},
  recentDownloads: List<DownloadEntity> = emptyList(),
  canReopenClosedTab: Boolean = false,
  onReopenClosedTab: () -> Unit = {},
  onCycleThemeMode: () -> Unit = {},
  onToggleTrackingLevel: () -> Unit = {},
  onOpenMediaInDesktop: (String, String, DesktopMediaType) -> Unit = { _, _, _ -> },
) {
  val context = LocalContext.current
  val wallpaperPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      onCustomWallpaperSelected(uri.toString())
    }
  }
  val deviceTelemetry = rememberDeviceTelemetryState()
  var showLauncher by remember { mutableStateOf(false) }
  var showSpacesMenu by remember { mutableStateOf(false) }
  var showExtensionsTray by remember { mutableStateOf(false) }
  var showControlCenter by remember { mutableStateOf(false) }
  var showArrangeMenu by remember { mutableStateOf(false) }
  var showDesktopContextMenu by remember { mutableStateOf(false) }
  var desktopMenuOffset by remember { mutableStateOf(DpOffset(24.dp, 24.dp)) }
  var dragSnapPreview by remember { mutableStateOf<DesktopSnapMode?>(null) }
  var startSearchQuery by remember { mutableStateOf("") }
  var currentTime by remember { mutableStateOf("") }
  var isLandscapeLayout by remember { mutableStateOf(true) }

  val configLocales = androidx.compose.ui.platform.LocalConfiguration.current.locales
  val activeClockLocale = remember(configLocales) {
    if (configLocales.isEmpty) Locale.getDefault() else configLocales[0] ?: Locale.getDefault()
  }

  LaunchedEffect(isLandscapeLayout, activeClockLocale) {
    val fmtLandscape = SimpleDateFormat("EEE d MMM · HH:mm", activeClockLocale)
    val fmtPortrait = SimpleDateFormat("HH:mm", activeClockLocale)
    while (true) {
      val raw = (if (isLandscapeLayout) fmtLandscape else fmtPortrait).format(Date())
      currentTime = raw.replaceFirstChar { it.uppercase(activeClockLocale) }
      delay(15_000L)
    }
  }

  val activeSpaceIndex = remember(spaces, activeSpaceId, activeDesktopIndex) {
    val idx = spaces.indexOfFirst { it.id == activeSpaceId }
    if (idx >= 0) idx else activeDesktopIndex
  }
  val activeSpace = remember(spaces, activeSpaceId) {
    spaces.find { it.id == activeSpaceId } ?: spaces.firstOrNull()
  }

  BackHandler {
    if (showControlCenter) {
      showControlCenter = false
    } else if (showExtensionsTray) {
      showExtensionsTray = false
    } else if (showLauncher) {
      showLauncher = false
    } else {
      // Prioritize in-tab navigation or window minimization in Dex mode
      val topWin = windows.filter { !it.isMinimized && (it.desktopIndex == activeSpaceIndex || it.desktopIndex == -1) }
        .maxByOrNull { it.zOrder }
      if (topWin != null) {
        val tab = tabs.find { it.id == topWin.tabId }
        val session = if (tab != null) sessionForTab(tab.id) else null
        if (session != null && tab != null && tab.canGoBack && !tab.isHomePage) {
          session.goBack()
        } else {
          onMinimizeWindow(topWin.id)
        }
      }
    }
  }

  val tabMap = remember(tabs) { tabs.associateBy { it.id } }
  val appMap = remember(installedWebApps) { installedWebApps.associateBy { it.id } }

  // Filter windows by active Space (or windows pinned to all with -1)
  val currentDesktopWindows = remember(windows, activeSpaceIndex) {
    windows.filter { it.desktopIndex == activeSpaceIndex || it.desktopIndex == -1 }
  }
  val visibleWindows = remember(currentDesktopWindows) {
    currentDesktopWindows.filter { !it.isMinimized }.sortedBy { it.zOrder }
  }
  val topWindowId = visibleWindows.lastOrNull()?.id
  val openCount = visibleWindows.size

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = modifier.fillMaxSize(),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .then(
            if (settings.immersiveMode) {
              Modifier
            } else {
              Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
            },
          ),
      ) {
        // Desktop Canvas with Wallpaper + Pinned Shortcut Grid
        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          val density = LocalDensity.current
          val canvasMaxWidth = maxWidth
          val canvasMaxHeight = maxHeight
          val isLandscape = canvasMaxWidth > canvasMaxHeight
          LaunchedEffect(isLandscape) { isLandscapeLayout = isLandscape }
          val canvasWidthPx = with(density) { canvasMaxWidth.toPx() }.coerceAtLeast(1f)
          val canvasHeightPx = with(density) { canvasMaxHeight.toPx() }.coerceAtLeast(1f)

          DexWallpaperBackground(
            preset = settings.desktopWallpaper,
            customWallpaperUri = settings.customWallpaperUri,
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(Unit) {
                detectTapGestures(
                  onLongPress = { pos ->
                    desktopMenuOffset = with(density) { DpOffset(pos.x.toDp(), pos.y.toDp()) }
                    showDesktopContextMenu = true
                  },
                )
              },
          )

          Box {
            DropdownMenu(
              expanded = showDesktopContextMenu,
              onDismissRequest = { showDesktopContextMenu = false },
              offset = desktopMenuOffset,
            ) {
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Nueva ventana del navegador")) },
                leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onNewTabAndOpenWindow()
                },
              )
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Nueva ventana privada")) },
                leadingIcon = { Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
                onClick = {
                  showDesktopContextMenu = false
                  onNewPrivateTabAndOpenWindow()
                },
              )
              HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Ventanas en cascada")) },
                leadingIcon = { Icon(Icons.Filled.Layers, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onCascadeWindows()
                },
              )
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Ventanas en mosaico")) },
                leadingIcon = { Icon(Icons.Filled.GridView, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onTileWindows(isLandscapeLayout)
                },
              )
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Mostrar / ocultar ventanas")) },
                leadingIcon = { Icon(Icons.Filled.DesktopWindows, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onToggleShowDesktop()
                },
              )
              HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Restablecer iconos")) },
                leadingIcon = { Icon(Icons.Filled.RestartAlt, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onResetDesktopShortcuts()
                },
              )
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Elegir fondo de pantalla")) },
                leadingIcon = { Icon(Icons.Filled.Wallpaper, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  wallpaperPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
              )
              DropdownMenuItem(
                text = {
                  Text(
                    com.example.ui.localizedUiText(
                      if (settings.immersiveMode) "Mostrar barras del dispositivo" else "Ocultar barras del dispositivo",
                    ),
                  )
                },
                leadingIcon = {
                  Icon(
                    if (settings.immersiveMode) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = null,
                  )
                },
                onClick = {
                  showDesktopContextMenu = false
                  onToggleImmersiveMode()
                },
              )
              HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
              DropdownMenuItem(
                text = { Text("Dex Store") },
                leadingIcon = { Icon(Icons.Filled.Storefront, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onOpenToolWindow(DesktopToolType.STORE)
                },
              )
              DropdownMenuItem(
                text = { Text(com.example.ui.localizedUiText("Configuración")) },
                leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                onClick = {
                  showDesktopContextMenu = false
                  onOpenToolWindow(DesktopToolType.SETTINGS)
                },
              )
            }
          }

          // Snap-to-grid collision-free desktop shortcuts
          val pinnedDesktopApps = remember(installedWebApps, pinnedDesktopAppIds) {
            installedWebApps.filter { it.id in pinnedDesktopAppIds }
          }
          val systemShortcutEntries = remember(settings.showDexFilesTool) {
            buildList {
              add(Triple("sys_browser", "Navegador", Icons.Filled.Public))
              add(Triple("sys_store", "Dex Store", Icons.Filled.Storefront))
              if (settings.showDexFilesTool) {
                add(Triple("sys_files", "Archivos", Icons.Filled.Folder))
              }
              add(Triple("sys_settings", "Ajustes", Icons.Filled.Settings))
            }
          }
          val tileWidthDp = 84.dp
          val tileHeightDp = 88.dp
          val tileWidthPx = with(density) { tileWidthDp.toPx() }
          val tileHeightPx = with(density) { tileHeightDp.toPx() }
          val marginPx = with(density) { 16.dp.toPx() }
          val gapPx = with(density) { 10.dp.toPx() }

          val iconGrid = remember(canvasWidthPx, canvasHeightPx, tileWidthPx, tileHeightPx, marginPx, gapPx) {
            DesktopIconGrid.compute(
              canvasWidthPx = canvasWidthPx,
              canvasHeightPx = canvasHeightPx,
              tileWidthPx = tileWidthPx,
              tileHeightPx = tileHeightPx,
              marginPx = marginPx,
              gapPx = gapPx,
            )
          }
          val allShortcutKeys = remember(systemShortcutEntries, pinnedDesktopApps) {
            systemShortcutEntries.map { it.first } + pinnedDesktopApps.map { it.id }
          }
          val resolvedCells = remember(iconGrid, allShortcutKeys, desktopShortcutPositions) {
            iconGrid.resolveNonOverlappingCells(allShortcutKeys, desktopShortcutPositions)
          }

          var activeDragKey by remember { mutableStateOf<String?>(null) }
          var activeDragTargetCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
          val occupiedByOthersForOverlay = remember(resolvedCells, activeDragKey) {
            resolvedCells.filterKeys { it != activeDragKey }.values.toSet()
          }

          DesktopGridSnapOverlay(
            grid = iconGrid,
            tileWidthDp = tileWidthDp,
            tileHeightDp = tileHeightDp,
            targetCell = activeDragTargetCell,
            occupiedCells = occupiedByOthersForOverlay,
          )

          systemShortcutEntries.forEach { (keyId, label, icon) ->
            key(keyId) {
              val assignedCell = resolvedCells[keyId] ?: (0 to 0)
              val occupiedWithoutSelf = remember(resolvedCells, keyId) {
                resolvedCells.filterKeys { it != keyId }.values.toSet()
              }
              val canHide = keyId == "sys_files"
              DraggableDesktopShortcutHost(
                shortcutKey = keyId,
                assignedCell = assignedCell,
                grid = iconGrid,
                occupiedCells = occupiedWithoutSelf,
                onTap = {
                  when (keyId) {
                    "sys_browser" -> onNewTabAndOpenWindow()
                    "sys_store" -> onOpenToolWindow(DesktopToolType.STORE)
                    "sys_files" -> onOpenToolWindow(DesktopToolType.FILES)
                    "sys_settings" -> onOpenToolWindow(DesktopToolType.SETTINGS)
                  }
                },
                onDragPreviewChange = { cell ->
                  if (cell != null) {
                    activeDragKey = keyId
                    activeDragTargetCell = cell
                  } else if (activeDragKey == keyId) {
                    activeDragKey = null
                    activeDragTargetCell = null
                  }
                },
                onCommitCell = { _, _, nx, ny -> onMoveDesktopShortcut(keyId, nx, ny) },
                menuContent = { dismiss ->
                  DropdownMenuItem(
                    text = { Text(com.example.ui.localizedUiText("Abrir $label")) },
                    leadingIcon = { Icon(icon, contentDescription = null) },
                    onClick = {
                      dismiss()
                      when (keyId) {
                        "sys_browser" -> onNewTabAndOpenWindow()
                        "sys_store" -> onOpenToolWindow(DesktopToolType.STORE)
                        "sys_files" -> onOpenToolWindow(DesktopToolType.FILES)
                        "sys_settings" -> onOpenToolWindow(DesktopToolType.SETTINGS)
                      }
                    },
                  )
                  if (canHide) {
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Quitar del escritorio")) },
                      leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                      onClick = {
                        dismiss()
                        onHideDexFilesTool()
                      },
                    )
                  }
                  DropdownMenuItem(
                    text = { Text(com.example.ui.localizedUiText("Restablecer iconos")) },
                    leadingIcon = { Icon(Icons.Filled.RestartAlt, contentDescription = null) },
                    onClick = {
                      dismiss()
                      onResetDesktopShortcuts()
                    },
                  )
                },
              ) { isDragging ->
                DesktopSystemShortcutTile(
                  label = label,
                  icon = icon,
                  isDragging = isDragging,
                )
              }
            }
          }

          pinnedDesktopApps.forEach { app ->
            key("app_${app.id}") {
              val assignedCell = resolvedCells[app.id] ?: (0 to 0)
              val occupiedWithoutSelf = remember(resolvedCells, app.id) {
                resolvedCells.filterKeys { it != app.id }.values.toSet()
              }
              val isPinnedBar = app.id in pinnedTaskbarAppIds
              DraggableDesktopShortcutHost(
                shortcutKey = app.id,
                assignedCell = assignedCell,
                grid = iconGrid,
                occupiedCells = occupiedWithoutSelf,
                onTap = { onOpenWebAppWindow(app) },
                onDragPreviewChange = { cell ->
                  if (cell != null) {
                    activeDragKey = app.id
                    activeDragTargetCell = cell
                  } else if (activeDragKey == app.id) {
                    activeDragKey = null
                    activeDragTargetCell = null
                  }
                },
                onCommitCell = { _, _, nx, ny -> onMoveDesktopShortcut(app.id, nx, ny) },
                menuContent = { dismiss ->
                  DropdownMenuItem(
                    text = { Text(com.example.ui.localizedUiText("Abrir en Dex")) },
                    leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null) },
                    onClick = {
                      dismiss()
                      onOpenWebAppWindow(app)
                    },
                  )
                  DropdownMenuItem(
                    text = {
                      Text(
                        com.example.ui.localizedUiText(if (isPinnedBar) "Quitar de la barra" else "Anclar a la barra"),
                      )
                    },
                    leadingIcon = { Icon(Icons.Filled.PushPin, contentDescription = null) },
                    onClick = {
                      dismiss()
                      onTogglePinTaskbar(app.id)
                    },
                  )
                  DropdownMenuItem(
                    text = { Text(com.example.ui.localizedUiText("Quitar del escritorio")) },
                    leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    onClick = {
                      dismiss()
                      onTogglePinDesktop(app.id)
                    },
                  )
                },
              ) { isDragging ->
                DesktopAppShortcutTile(
                  app = app,
                  iconBitmap = webAppIcons[app.id],
                  isDragging = isDragging,
                )
              }
            }
          }

          visibleWindows.forEachIndexed { index, win ->
            key(win.id) {
            val isFocused = win.id == topWindowId
            val (rx, ry, rw, rh) = remember(win.snapMode, win.xFraction, win.yFraction, win.widthFraction, win.heightFraction, isLandscape) {
              when (win.snapMode) {
                DesktopSnapMode.MAXIMIZED -> floatArrayOf(0f, 0f, 1f, 1f)
                DesktopSnapMode.LEFT_HALF -> floatArrayOf(0f, 0f, 0.5f, 1f)
                DesktopSnapMode.RIGHT_HALF -> floatArrayOf(0.5f, 0f, 0.5f, 1f)
                DesktopSnapMode.FLOATING -> floatArrayOf(
                  win.xFraction.coerceIn(0f, 0.85f),
                  win.yFraction.coerceIn(0f, 0.85f),
                  win.widthFraction.coerceIn(if (isLandscape) 0.35f else 0.32f, 1f),
                  win.heightFraction.coerceIn(if (isLandscape) 0.38f else 0.28f, 1f),
                )
              }
            }

            val currentSnapMode by rememberUpdatedState(win.snapMode)
            val currentXFraction by rememberUpdatedState(rx)
            val currentYFraction by rememberUpdatedState(ry)
            val currentWidthFraction by rememberUpdatedState(rw)
            val currentHeightFraction by rememberUpdatedState(rh)
            val currentCanvasW by rememberUpdatedState(canvasWidthPx)
            val currentCanvasH by rememberUpdatedState(canvasHeightPx)

            var activeDragX by remember { mutableFloatStateOf(0f) }
            var activeDragY by remember { mutableFloatStateOf(0f) }
            var activeDragW by remember { mutableFloatStateOf(0.82f) }
            var activeDragH by remember { mutableFloatStateOf(0.72f) }
            var activePointerX by remember { mutableFloatStateOf(0f) }
            var activePointerY by remember { mutableFloatStateOf(0f) }

            val xPx = (rx * canvasWidthPx).roundToInt()
            val yPx = (ry * canvasHeightPx).roundToInt()
            val widthDp = maxWidth * rw
            val heightDp = maxHeight * rh

            val windowTitle = when (win.kind) {
              DesktopWindowKind.TAB -> com.example.ui.localizedUiText(tabMap[win.tabId]?.title?.ifBlank { "Nueva pestaña" } ?: win.title)
              DesktopWindowKind.WEB_APP -> appMap[win.webAppId]?.title ?: win.title
              DesktopWindowKind.TOOL -> com.example.ui.localizedUiText(win.toolType?.label ?: win.title)
              DesktopWindowKind.MEDIA -> win.title
            }

            Surface(
              shape = if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                RoundedCornerShape(8.dp)
              } else {
                RoundedCornerShape(20.dp)
              },
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = if (isFocused) 6.dp else 1.dp,
              shadowElevation = if (isFocused) 12.dp else 3.dp,
              border = BorderStroke(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) {
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                } else {
                  MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                },
              ),
              modifier = Modifier
                .zIndex(index.toFloat() + 1f)
                .offset { IntOffset(xPx, yPx) }
                .size(widthDp, heightDp)
                .clickable { if (!isFocused) onFocusWindow(win.id) },
            ) {
              Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                  // Draggable Window Titlebar (keyed ONLY on win.id for butter-smooth gestures)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(40.dp)
                      .background(
                        if (isFocused) {
                          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                          MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                      )
                      .pointerInput(win.id) {
                        detectDragGestures(
                          onDragStart = { startOffset ->
                            onFocusWindow(win.id)
                            activePointerX = currentXFraction * currentCanvasW + startOffset.x
                            activePointerY = currentYFraction * currentCanvasH + startOffset.y
                            dragSnapPreview = null
                            if (currentSnapMode != DesktopSnapMode.FLOATING) {
                              activeDragW = 0.82f.coerceAtMost(1f)
                              activeDragH = 0.72f.coerceAtMost(1f)
                              val touchFractionX = activePointerX / currentCanvasW
                              activeDragX = (touchFractionX - activeDragW * 0.5f).coerceIn(0f, (1f - activeDragW).coerceAtLeast(0f))
                              activeDragY = 0.02f
                              onMoveOrResizeWindow(win.id, activeDragX, activeDragY, activeDragW, activeDragH)
                            } else {
                              activeDragW = currentWidthFraction
                              activeDragH = currentHeightFraction
                              activeDragX = currentXFraction
                              activeDragY = currentYFraction
                            }
                          },
                          onDrag = { change, dragAmount ->
                            change.consume()
                            activePointerX += dragAmount.x
                            activePointerY += dragAmount.y
                            val ptrFracX = (activePointerX / currentCanvasW).coerceIn(0f, 1f)
                            val ptrFracY = (activePointerY / currentCanvasH).coerceIn(0f, 1f)
                            dragSnapPreview = when {
                              ptrFracX <= 0.06f -> DesktopSnapMode.LEFT_HALF
                              ptrFracX >= 0.94f -> DesktopSnapMode.RIGHT_HALF
                              ptrFracY <= 0.045f -> DesktopSnapMode.MAXIMIZED
                              else -> null
                            }
                            val nextX = (activeDragX + dragAmount.x / currentCanvasW).coerceIn(0f, (1f - activeDragW).coerceAtLeast(0f))
                            val nextY = (activeDragY + dragAmount.y / currentCanvasH).coerceIn(0f, (1f - activeDragH).coerceAtLeast(0f))
                            activeDragX = nextX
                            activeDragY = nextY
                            onMoveOrResizeWindow(win.id, nextX, nextY, activeDragW, activeDragH)
                          },
                          onDragEnd = {
                            val snapTarget = dragSnapPreview
                            dragSnapPreview = null
                            if (snapTarget != null) {
                              onSnapWindow(win.id, snapTarget)
                            }
                          },
                          onDragCancel = {
                            dragSnapPreview = null
                          },
                        )
                      }
                      .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                          onClick = { if (!isFocused) onFocusWindow(win.id) },
                          onDoubleClick = {
                            onSnapWindow(
                              win.id,
                              if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                                DesktopSnapMode.FLOATING
                              } else {
                                DesktopSnapMode.MAXIMIZED
                              },
                            )
                          },
                        ),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      val titleIcon = when (win.kind) {
                        DesktopWindowKind.TAB -> Icons.Filled.Public
                        DesktopWindowKind.WEB_APP -> Icons.Filled.Apps
                        DesktopWindowKind.TOOL -> when (win.toolType) {
                          DesktopToolType.STORE -> Icons.Filled.Storefront
                          DesktopToolType.FILES -> Icons.Filled.Folder
                          DesktopToolType.BOOKMARKS -> Icons.Filled.Bookmarks
                          DesktopToolType.HISTORY -> Icons.Filled.History
                          DesktopToolType.DOWNLOADS -> Icons.Filled.Download
                          DesktopToolType.EXTENSIONS -> Icons.Filled.Extension
                          DesktopToolType.SETTINGS -> Icons.Filled.Settings
                          null -> Icons.Filled.DesktopWindows
                        }
                        DesktopWindowKind.MEDIA -> when (win.mediaType) {
                          DesktopMediaType.VIDEO -> Icons.Filled.Movie
                          DesktopMediaType.AUDIO -> Icons.Filled.MusicNote
                          DesktopMediaType.IMAGE -> Icons.Filled.Image
                          null -> Icons.Filled.Movie
                        }
                      }
                      Icon(
                        imageVector = titleIcon,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      if (win.desktopIndex == -1) {
                        Icon(
                          Icons.Filled.PushPin,
                          contentDescription = com.example.ui.localizedUiText("Anclada en todos los espacios"),
                          modifier = Modifier.size(13.dp),
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      }
                      Text(
                        text = windowTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }

                    // Reload Page button for browser tab & web app windows
                    val canReloadWindow = when (win.kind) {
                      DesktopWindowKind.TAB -> tabMap[win.tabId]?.let { !it.isHomePage } == true
                      DesktopWindowKind.WEB_APP -> appMap[win.webAppId] != null
                      DesktopWindowKind.TOOL, DesktopWindowKind.MEDIA -> false
                    }
                    if (win.kind == DesktopWindowKind.TAB || win.kind == DesktopWindowKind.WEB_APP) {
                      val isTabLoading = win.kind == DesktopWindowKind.TAB && tabMap[win.tabId]?.isLoading == true
                      DesktopTitleButton(
                        icon = Icons.Filled.Refresh,
                        contentDescription = com.example.ui.localizedUiText("Recargar página"),
                        enabled = canReloadWindow,
                        tint = if (isTabLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("window_reload_button"),
                        onClick = {
                          onFocusWindow(win.id)
                          when (win.kind) {
                            DesktopWindowKind.TAB -> {
                              val tab = tabMap[win.tabId]
                              if (tab != null && !tab.isHomePage) {
                                sessionForTab(tab.id)?.reload()
                              }
                            }
                            DesktopWindowKind.WEB_APP -> {
                              appMap[win.webAppId]?.let { app ->
                                ensureWebAppSession(app).reload()
                              }
                            }
                            DesktopWindowKind.TOOL, DesktopWindowKind.MEDIA -> Unit
                          }
                        },
                      )
                    }

                    // Move to Space button & menu
                    var showMoveMenu by remember { mutableStateOf(false) }
                    Box {
                      DesktopTitleButton(
                        icon = if (win.desktopIndex == -1) Icons.Filled.PushPin else Icons.Filled.Workspaces,
                        contentDescription = com.example.ui.localizedUiText("Mover ventana a otro espacio"),
                        tint = if (win.desktopIndex == -1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { showMoveMenu = true },
                      )
                      DropdownMenu(
                        expanded = showMoveMenu,
                        onDismissRequest = { showMoveMenu = false },
                      ) {
                        spaces.forEachIndexed { idx, sp ->
                          if (win.desktopIndex != idx) {
                            DropdownMenuItem(
                              text = { Text(com.example.ui.localizedUiText("Mover a ${sp.name}")) },
                              leadingIcon = {
                                Icon(Icons.Filled.Workspaces, contentDescription = null, modifier = Modifier.size(18.dp))
                              },
                              onClick = {
                                showMoveMenu = false
                                onMoveWindowToDesktop(win.id, idx)
                              },
                            )
                          }
                        }
                        HorizontalDivider()
                        if (win.desktopIndex == -1) {
                          DropdownMenuItem(
                            text = { Text(com.example.ui.localizedUiText("Desanclar (solo este espacio)")) },
                            leadingIcon = {
                              Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                              showMoveMenu = false
                              onMoveWindowToDesktop(win.id, activeSpaceIndex)
                            },
                          )
                        } else {
                          DropdownMenuItem(
                            text = { Text(com.example.ui.localizedUiText("Anclar en todos los espacios")) },
                            leadingIcon = {
                              Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                              showMoveMenu = false
                              onMoveWindowToDesktop(win.id, -1)
                            },
                          )
                        }
                      }
                    }

                    // Quick Split Screen Controls (Left half & Right half)
                    DesktopTitleButton(
                      icon = Icons.AutoMirrored.Filled.ViewSidebar,
                      contentDescription = com.example.ui.localizedUiText("Dividir pantalla a la izquierda"),
                      tint = if (win.snapMode == DesktopSnapMode.LEFT_HALF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      iconModifier = Modifier.graphicsLayer { scaleX = -1f },
                      onClick = {
                        onSnapWindow(
                          win.id,
                          if (win.snapMode == DesktopSnapMode.LEFT_HALF) DesktopSnapMode.FLOATING else DesktopSnapMode.LEFT_HALF,
                        )
                      },
                    )
                    DesktopTitleButton(
                      icon = Icons.AutoMirrored.Filled.ViewSidebar,
                      contentDescription = com.example.ui.localizedUiText("Dividir pantalla a la derecha"),
                      tint = if (win.snapMode == DesktopSnapMode.RIGHT_HALF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      onClick = {
                        onSnapWindow(
                          win.id,
                          if (win.snapMode == DesktopSnapMode.RIGHT_HALF) DesktopSnapMode.FLOATING else DesktopSnapMode.RIGHT_HALF,
                        )
                      },
                    )
                    DesktopTitleButton(
                      icon = Icons.Filled.Minimize,
                      contentDescription = com.example.ui.localizedUiText("Minimizar ventana"),
                      onClick = { onMinimizeWindow(win.id) },
                    )
                    DesktopTitleButton(
                      icon = if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                        Icons.Filled.FullscreenExit
                      } else {
                        Icons.Filled.CropSquare
                      },
                      contentDescription = com.example.ui.localizedUiText(
                        if (win.snapMode == DesktopSnapMode.MAXIMIZED) "Restaurar ventana" else "Maximizar ventana",
                      ),
                      onClick = {
                        onSnapWindow(
                          win.id,
                          if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                            DesktopSnapMode.FLOATING
                          } else {
                            DesktopSnapMode.MAXIMIZED
                          },
                        )
                      },
                    )
                    DesktopTitleButton(
                      icon = Icons.Filled.Close,
                      contentDescription = com.example.ui.localizedUiText("Cerrar ventana"),
                      tint = MaterialTheme.colorScheme.error,
                      onClick = { onCloseWindow(win.id) },
                    )
                  }

                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                  // Window Body
                  Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (win.kind) {
                      DesktopWindowKind.TAB -> {
                        val tab = tabMap[win.tabId]
                        if (tab == null) {
                          Column(
                            modifier = Modifier.align(Alignment.Center).padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                          ) {
                            Text(com.example.ui.localizedUiText("Pestaña no disponible"), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onCloseWindow(win.id) }) { Text(com.example.ui.localizedUiText("Cerrar")) }
                          }
                        } else {
                          val session = remember(tab.id, tab.isHomePage) {
                            if (tab.isHomePage) null else sessionForTab(tab.id)
                          }
                          DesktopTabWindowBody(
                            tab = tab,
                            session = session,
                            onFocus = { onFocusWindow(win.id) },
                            onNavigate = { query -> onNavigateTab(tab.id, query) },
                            onInstallShortcut = { onInstallDexShortcut(tab.id) },
                            openTabs = tabs.filter { !it.isPrivate },
                            favorites = favorites,
                            bookmarks = bookmarks,
                            history = history,
                            installedWebApps = installedWebApps,
                            webAppIcons = webAppIcons,
                            activeExtensionsCount = activeExtensionsCount,
                            isCurrentBookmarked = tab.url.isNotBlank() && tab.url in bookmarkedUrls,
                            onSelectTab = { nextTabId -> onSwitchWindowTab(win.id, nextTabId) },
                            onNewTab = { onNewTabInWindow(win.id) },
                            onNewPrivateTab = onNewPrivateTabAndOpenWindow,
                            onDuplicateTabInNewWindow = onDuplicateTabInNewWindow,
                            onCloseTab = { closeTabId -> onCloseTab(closeTabId) },
                            onToggleBookmark = onToggleBookmark,
                            onAdjustZoom = onAdjustZoom,
                            onResetZoom = onResetZoom,
                            onToggleTabDesktopMode = onToggleTabDesktopMode,
                            onOpenExtensionsMenu = onOpenExtensionsMenu,
                            onOpenSecurityDialog = onOpenSecurityDialog,
                            onOpenToolWindow = onOpenToolWindow,
                            onOpenWebAppWindow = onOpenWebAppWindow,
                            onExitDesktopMode = onExitDesktopMode,
                            customGreeting = settings.customNewTabGreeting,
                            canReopenClosedTab = canReopenClosedTab,
                            onReopenClosedTab = onReopenClosedTab,
                          )
                        }
                      }
                      DesktopWindowKind.WEB_APP -> {
                        val app = appMap[win.webAppId]
                        if (app == null) {
                          Column(
                            modifier = Modifier.align(Alignment.Center).padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                          ) {
                            Text(com.example.ui.localizedUiText("App web eliminada"), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onCloseWindow(win.id) }) { Text(com.example.ui.localizedUiText("Cerrar")) }
                          }
                        } else {
                          val appSession = remember(app.id) { ensureWebAppSession(app) }
                          val navState = webAppNavStates[app.id]
                            ?: WebAppNavState(url = webAppUrls[app.id] ?: app.url)
                          DesktopWebAppWindowBody(
                            app = app,
                            session = appSession,
                            navState = navState,
                            onFocus = { onFocusWindow(win.id) },
                            onOpenInBrowserTab = onOpenUrlInNewBrowserWindow,
                          )
                        }
                      }
                      DesktopWindowKind.TOOL -> {
                        win.toolType?.let { tool ->
                          renderToolContent(tool)
                        }
                      }
                      DesktopWindowKind.MEDIA -> {
                        val path = win.mediaPath
                        val mType = win.mediaType ?: DesktopMediaType.IMAGE
                        if (path.isNullOrBlank()) {
                          Column(
                            modifier = Modifier.align(Alignment.Center).padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                          ) {
                            Text(com.example.ui.localizedUiText("Archivo no disponible"), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onCloseWindow(win.id) }) { Text(com.example.ui.localizedUiText("Cerrar")) }
                          }
                        } else {
                          DesktopMediaWindowBody(
                            filePath = path,
                            mediaType = mType,
                            onOpenExternal = { file -> openLocalFileExternal(context, file) },
                          )
                        }
                      }
                    }
                  }
                }

                // Bottom-right Resize Handle for floating windows (keyed ONLY on win.id for smooth resizing)
                if (win.snapMode != DesktopSnapMode.MAXIMIZED) {
                  var activeResizeW by remember { mutableFloatStateOf(0.82f) }
                  var activeResizeH by remember { mutableFloatStateOf(0.72f) }

                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .minimumInteractiveComponentSize()
                      .size(28.dp)
                      .pointerInput(win.id) {
                        detectDragGestures(
                          onDragStart = {
                            onFocusWindow(win.id)
                            activeResizeW = currentWidthFraction
                            activeResizeH = currentHeightFraction
                          },
                          onDrag = { change, dragAmount ->
                            change.consume()
                            val maxAllowedW = (1f - currentXFraction).coerceAtLeast(0.32f)
                            val maxAllowedH = (1f - currentYFraction).coerceAtLeast(0.28f)
                            val nextW = (activeResizeW + dragAmount.x / currentCanvasW).coerceIn(0.32f, maxAllowedW)
                            val nextH = (activeResizeH + dragAmount.y / currentCanvasH).coerceIn(0.28f, maxAllowedH)
                            activeResizeW = nextW
                            activeResizeH = nextH
                            onMoveOrResizeWindow(win.id, currentXFraction, currentYFraction, nextW, nextH)
                          },
                        )
                      },
                  ) {
                    Icon(
                      imageVector = Icons.Filled.OpenInFull,
                      contentDescription = com.example.ui.localizedUiText("Redimensionar ventana"),
                      tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
            }
          }

          // Magnetic Edge Snap Visual Preview Overlay
          val snapPreview = dragSnapPreview
          androidx.compose.animation.AnimatedVisibility(
            visible = snapPreview != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
              .fillMaxSize()
              .zIndex(visibleWindows.size + 5f),
          ) {
            val activePreview = snapPreview ?: DesktopSnapMode.MAXIMIZED
            val (px, py, pw, ph) = when (activePreview) {
              DesktopSnapMode.LEFT_HALF -> floatArrayOf(0f, 0f, 0.5f, 1f)
              DesktopSnapMode.RIGHT_HALF -> floatArrayOf(0.5f, 0f, 0.5f, 1f)
              DesktopSnapMode.MAXIMIZED -> floatArrayOf(0f, 0f, 1f, 1f)
              DesktopSnapMode.FLOATING -> floatArrayOf(0f, 0f, 1f, 1f)
            }
            val previewLabel = when (activePreview) {
              DesktopSnapMode.LEFT_HALF -> com.example.ui.localizedUiText("Mitad izquierda")
              DesktopSnapMode.RIGHT_HALF -> com.example.ui.localizedUiText("Mitad derecha")
              DesktopSnapMode.MAXIMIZED -> com.example.ui.localizedUiText("Maximizar")
              DesktopSnapMode.FLOATING -> ""
            }
            Box(modifier = Modifier.fillMaxSize()) {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                modifier = Modifier
                  .offset {
                    IntOffset(
                      (px * canvasWidthPx).roundToInt(),
                      (py * canvasHeightPx).roundToInt(),
                    )
                  }
                  .size(canvasMaxWidth * pw, canvasMaxHeight * ph)
                  .padding(6.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                  ) {
                    Text(
                      text = previewLabel,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }
          }
        }

        // Bottom Material You Taskbar / Dock (Expanded for tablets)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          tonalElevation = 4.dp,
          modifier = Modifier
            .fillMaxWidth()
            .height(if (isLandscapeLayout) 60.dp else 56.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            // Prominent Start Button
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (showLauncher) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  showExtensionsTray = false
                  showControlCenter = false
                  showLauncher = !showLauncher
                }
                .testTag("desktop_start_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Apps,
                  contentDescription = com.example.ui.localizedUiText("Menú Inicio de Escritorio"),
                  tint = if (showLauncher) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = com.example.ui.localizedUiText("Inicio"),
                  style = MaterialTheme.typography.labelLarge,
                  color = if (showLauncher) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            // Compact Spaces button opening a dropdown menu
            Box {
              val activeCount = windows.count { it.desktopIndex == activeSpaceIndex }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (showSpacesMenu) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showSpacesMenu = true },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Workspaces,
                    contentDescription = com.example.ui.localizedUiText("Espacios"),
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = buildString {
                      append(com.example.ui.localizedUiText(activeSpace?.name ?: "Espacio"))
                      if (activeCount > 0) append(" ($activeCount)")
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 96.dp),
                  )
                  Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              DropdownMenu(
                expanded = showSpacesMenu,
                onDismissRequest = { showSpacesMenu = false },
              ) {
                Text(
                  text = com.example.ui.localizedUiText("Espacios (${spaces.size}/${com.example.data.WorkspaceStore.MAX_SPACES})"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
                spaces.forEachIndexed { idx, sp ->
                  val isSelected = idx == activeSpaceIndex
                  val canDelete = sp.id != KomaSpace.DEFAULT_SPACE_ID && spaces.size > 1
                  val count = windows.count { it.desktopIndex == idx }
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = if (count > 0) "${sp.name} ($count)" else sp.name,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    leadingIcon = {
                      Icon(
                        imageVector = if (isSelected) Icons.Filled.Check else Icons.Filled.Workspaces,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    },
                    trailingIcon = if (canDelete) {
                      {
                        Box(
                          contentAlignment = Alignment.Center,
                          modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                              showSpacesMenu = false
                              onRemoveDesktop(idx)
                            },
                        ) {
                          Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = com.example.ui.localizedUiText("Eliminar ${sp.name}"),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    } else null,
                    onClick = {
                      showSpacesMenu = false
                      onSelectSpace(sp.id)
                    },
                  )
                }
                if (spaces.size < com.example.data.WorkspaceStore.MAX_SPACES) {
                  HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                  DropdownMenuItem(
                    text = { Text(com.example.ui.localizedUiText("Nuevo espacio")) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    onClick = {
                      showSpacesMenu = false
                      onAddDesktop()
                    },
                  )
                }
              }
            }

            // Pinned apps in taskbar
            val pinnedBarApps = remember(installedWebApps, pinnedTaskbarAppIds) {
              installedWebApps.filter { it.id in pinnedTaskbarAppIds }
            }
            if (pinnedBarApps.isNotEmpty()) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                pinnedBarApps.forEach { app ->
                  key("bar_${app.id}") {
                    val bmp = webAppIcons[app.id]
                    val isPinnedDesktop = app.id in pinnedDesktopAppIds
                    val runningWin = currentDesktopWindows.find { it.webAppId == app.id }
                    val isAppFocused = runningWin != null && !runningWin.isMinimized && runningWin.id == topWindowId
                    var showBarMenu by remember { mutableStateOf(false) }
                    Box(contentAlignment = Alignment.Center) {
                      Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                      ) {
                        Box(
                          contentAlignment = Alignment.Center,
                          modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .pointerInput(app.id, runningWin?.id, isAppFocused) {
                              detectTapGestures(
                                onTap = {
                                  if (runningWin != null && isAppFocused) {
                                    onMinimizeWindow(runningWin.id)
                                  } else {
                                    onOpenWebAppWindow(app)
                                  }
                                },
                                onLongPress = { showBarMenu = true },
                              )
                            },
                        ) {
                          if (bmp != null && !bmp.isRecycled) {
                            Image(
                              bitmap = bmp.asImageBitmap(),
                              contentDescription = com.example.ui.localizedUiText("Abrir ${app.title} (mantener para opciones)"),
                              modifier = Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)),
                            )
                          } else {
                            Box(
                              modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(app.colorHex)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(
                                text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              )
                            }
                          }
                        }
                        if (runningWin != null) {
                          Box(
                            modifier = Modifier
                              .width(if (isAppFocused) 14.dp else 5.dp)
                              .height(2.5.dp)
                              .clip(CircleShape)
                              .background(
                                if (isAppFocused) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                              ),
                          )
                        }
                      }
                      DropdownMenu(
                        expanded = showBarMenu,
                        onDismissRequest = { showBarMenu = false },
                      ) {
                        DropdownMenuItem(
                          text = { Text(com.example.ui.localizedUiText("Abrir ${app.title}")) },
                          leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null) },
                          onClick = {
                            showBarMenu = false
                            onOpenWebAppWindow(app)
                          },
                        )
                        DropdownMenuItem(
                          text = {
                            Text(
                              com.example.ui.localizedUiText(
                                if (isPinnedDesktop) "Quitar del escritorio" else "Anclar al escritorio",
                              ),
                            )
                          },
                          leadingIcon = { Icon(Icons.Filled.DesktopWindows, contentDescription = null) },
                          onClick = {
                            showBarMenu = false
                            onTogglePinDesktop(app.id)
                          },
                        )
                        DropdownMenuItem(
                          text = { Text(com.example.ui.localizedUiText("Quitar de la barra")) },
                          leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                          onClick = {
                            showBarMenu = false
                            onTogglePinTaskbar(app.id)
                          },
                        )
                      }
                    }
                  }
                }
              }
            }

            // Running & minimized window pills for CURRENT desktop
            Row(
              modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              currentDesktopWindows.forEach { w ->
                val pillActive = !w.isMinimized && w.id == topWindowId
                val label = when (w.kind) {
                  DesktopWindowKind.TAB -> com.example.ui.localizedUiText(tabMap[w.tabId]?.title?.ifBlank { "Pestaña" } ?: w.title)
                  DesktopWindowKind.WEB_APP -> appMap[w.webAppId]?.title ?: w.title
                  DesktopWindowKind.TOOL -> com.example.ui.localizedUiText(w.toolType?.label ?: w.title)
                  DesktopWindowKind.MEDIA -> w.title
                }
                var showPillMenu by remember(w.id) { mutableStateOf(false) }
                Box {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                      pillActive -> MaterialTheme.colorScheme.secondaryContainer
                      w.isMinimized -> MaterialTheme.colorScheme.surfaceContainer
                      else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = if (pillActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)) else null,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .combinedClickable(
                        onClick = { if (pillActive) onMinimizeWindow(w.id) else onFocusWindow(w.id) },
                        onLongClick = { showPillMenu = true },
                      ),
                  ) {
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        if (w.desktopIndex == -1) {
                          Icon(
                            Icons.Filled.PushPin,
                            contentDescription = com.example.ui.localizedUiText("Anclada en todos los espacios"),
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.primary,
                          )
                        }
                        Text(
                          text = label,
                          style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (pillActive) FontWeight.SemiBold else FontWeight.Normal,
                          ),
                          color = if (pillActive) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                          } else if (w.isMinimized) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                          } else {
                            MaterialTheme.colorScheme.onSurface
                          },
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      Spacer(Modifier.height(2.dp))
                      Box(
                        modifier = Modifier
                          .width(if (pillActive) 18.dp else 6.dp)
                          .height(3.dp)
                          .clip(CircleShape)
                          .background(
                            if (pillActive) {
                              MaterialTheme.colorScheme.primary
                            } else if (w.isMinimized) {
                              MaterialTheme.colorScheme.outlineVariant
                            } else {
                              MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            },
                          ),
                      )
                    }
                  }
                  DropdownMenu(
                    expanded = showPillMenu,
                    onDismissRequest = { showPillMenu = false },
                  ) {
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText(if (w.snapMode == DesktopSnapMode.MAXIMIZED) "Restaurar" else "Maximizar")) },
                      leadingIcon = { Icon(Icons.Filled.CropSquare, contentDescription = null) },
                      onClick = {
                        showPillMenu = false
                        onSnapWindow(
                          w.id,
                          if (w.snapMode == DesktopSnapMode.MAXIMIZED) DesktopSnapMode.FLOATING else DesktopSnapMode.MAXIMIZED,
                        )
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Mitad izquierda")) },
                      leadingIcon = { Icon(Icons.AutoMirrored.Filled.ViewSidebar, contentDescription = null, modifier = Modifier.graphicsLayer { scaleX = -1f }) },
                      onClick = {
                        showPillMenu = false
                        onSnapWindow(w.id, DesktopSnapMode.LEFT_HALF)
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Mitad derecha")) },
                      leadingIcon = { Icon(Icons.AutoMirrored.Filled.ViewSidebar, contentDescription = null) },
                      onClick = {
                        showPillMenu = false
                        onSnapWindow(w.id, DesktopSnapMode.RIGHT_HALF)
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Cerrar ventana")) },
                      leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                      onClick = {
                        showPillMenu = false
                        onCloseWindow(w.id)
                      },
                    )
                  }
                }
              }
            }

            // Quick Window Layout / Arrange button
            Box {
              DesktopTitleButton(
                icon = Icons.Filled.ViewQuilt,
                contentDescription = com.example.ui.localizedUiText("Organizar ventanas"),
                onClick = { showArrangeMenu = true },
                modifier = Modifier.testTag("taskbar_arrange_windows_button"),
              )
              DropdownMenu(
                expanded = showArrangeMenu,
                onDismissRequest = { showArrangeMenu = false },
              ) {
                DropdownMenuItem(
                  text = { Text(com.example.ui.localizedUiText("Nueva ventana privada")) },
                  leadingIcon = { Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
                  onClick = {
                    showArrangeMenu = false
                    onNewPrivateTabAndOpenWindow()
                  },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                DropdownMenuItem(
                  text = { Text(com.example.ui.localizedUiText("Cascada")) },
                  leadingIcon = { Icon(Icons.Filled.Layers, contentDescription = null) },
                  onClick = {
                    showArrangeMenu = false
                    onCascadeWindows()
                  },
                )
                DropdownMenuItem(
                  text = { Text(com.example.ui.localizedUiText("Mosaico")) },
                  leadingIcon = { Icon(Icons.Filled.GridView, contentDescription = null) },
                  onClick = {
                    showArrangeMenu = false
                    onTileWindows(isLandscapeLayout)
                  },
                )
              }
            }

            if (activeDownloads.isNotEmpty()) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable { onOpenToolWindow(DesktopToolType.DOWNLOADS) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Filled.Download, contentDescription = com.example.ui.localizedUiText("Descargas activas"), modifier = Modifier.size(15.dp))
                  Text(com.example.ui.localizedUiText("${activeDownloads.size}"), style = MaterialTheme.typography.labelSmall)
                }
              }
            }

            // Windows 11-style tray overflow chevron for Firefox extensions
            val readyTrayExtensions = remember(extensions) {
              extensions.filter { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
            }
            val chevronRotation by animateFloatAsState(
              targetValue = if (showExtensionsTray) 180f else 0f,
              label = "ext_tray_chevron",
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (showExtensionsTray) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  showLauncher = false
                  showControlCenter = false
                  showExtensionsTray = !showExtensionsTray
                }
                .testTag("taskbar_extensions_tray_toggle"),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.KeyboardArrowUp,
                  contentDescription = com.example.ui.localizedUiText(
                    if (showExtensionsTray) "Ocultar extensiones" else "Mostrar extensiones",
                  ),
                  tint = if (showExtensionsTray || readyTrayExtensions.isNotEmpty()) {
                    MaterialTheme.colorScheme.onSurface
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                  modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = chevronRotation },
                )
              }
            }

            // Real Device Status & Quick Control Center Pill (Wi-Fi, Battery, Clock)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (showControlCenter) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  showLauncher = false
                  showExtensionsTray = false
                  showControlCenter = !showControlCenter
                }
                .testTag("taskbar_quick_center_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = when {
                    !deviceTelemetry.isConnected -> Icons.Filled.WifiOff
                    deviceTelemetry.isWifi -> Icons.Filled.Wifi
                    else -> Icons.Filled.SignalCellularAlt
                  },
                  contentDescription = com.example.ui.localizedUiText(deviceTelemetry.networkLabel),
                  tint = if (deviceTelemetry.isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(15.dp),
                )
                if (deviceTelemetry.batteryPercent >= 0) {
                  Icon(
                    imageVector = if (deviceTelemetry.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "${deviceTelemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (currentTime.isNotBlank()) {
                  Text(
                    text = currentTime,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            // One-tap toggle to hide/show Android system bars while using Dex
            DesktopTitleButton(
              icon = if (settings.immersiveMode) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
              contentDescription = com.example.ui.localizedUiText(
                if (settings.immersiveMode) {
                  "Mostrar barras del dispositivo"
                } else {
                  "Ocultar barras del dispositivo"
                },
              ),
              tint = if (settings.immersiveMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              onClick = onToggleImmersiveMode,
              modifier = Modifier.testTag("taskbar_immersive_toggle"),
            )

            // Show Desktop button (replaces old exit button, standard on desktop OS)
            DesktopTitleButton(
              icon = Icons.Filled.DesktopWindows,
              contentDescription = com.example.ui.localizedUiText("Mostrar escritorio"),
              tint = MaterialTheme.colorScheme.primary,
              onClick = onToggleShowDesktop,
            )
          }
        }
      }

      // Full-screen transparent dismissal scrim for Start Menu / Extensions Tray / Control Center (zIndex 998f)
      if (showLauncher || showExtensionsTray || showControlCenter) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .zIndex(998f)
            .pointerInput(Unit) {
              detectTapGestures {
                showLauncher = false
                showExtensionsTray = false
                showControlCenter = false
              }
            },
        )
      }

      // PC-style Extensions Tray Overflow Popup (zIndex 999f)
      val readyTrayPopupExtensions = remember(extensions) {
        extensions.filter { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
      }
      AnimatedVisibility(
        visible = showExtensionsTray,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 },
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .zIndex(999f)
          .padding(end = if (isLandscapeLayout) 118.dp else 64.dp, bottom = 64.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          tonalElevation = 10.dp,
          shadowElevation = 12.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
          modifier = Modifier
            .widthIn(min = 112.dp, max = 264.dp)
            .testTag("taskbar_extensions_tray_popup"),
        ) {
          FlowRow(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            maxItemsInEachRow = 4,
          ) {
            readyTrayPopupExtensions.forEach { ext ->
              key("tray_ext_${ext.id}") {
                var showExtMenu by remember { mutableStateOf(false) }
                Box(contentAlignment = Alignment.Center) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .pointerInput(ext.id) {
                        detectTapGestures(
                          onTap = {
                            showExtensionsTray = false
                            onOpenExtensionPopup(ext.id)
                          },
                          onLongPress = { showExtMenu = true },
                        )
                      }
                      .testTag("tray_extension_${ext.id}"),
                  ) {
                    ExtensionIconBadge(
                      ext = ext,
                      bitmap = extensionIcons[ext.id],
                      modifier = Modifier.size(34.dp),
                    )
                  }
                  DropdownMenu(
                    expanded = showExtMenu,
                    onDismissRequest = { showExtMenu = false },
                  ) {
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Abrir ${ext.name}")) },
                      onClick = {
                        showExtMenu = false
                        showExtensionsTray = false
                        onOpenExtensionPopup(ext.id)
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Abrir como página")) },
                      onClick = {
                        showExtMenu = false
                        showExtensionsTray = false
                        onOpenExtensionAsPage(ext.id)
                      },
                    )
                    if (!ext.optionsPageUrl.isNullOrBlank()) {
                      DropdownMenuItem(
                        text = { Text(com.example.ui.localizedUiText("Opciones")) },
                        onClick = {
                          showExtMenu = false
                          showExtensionsTray = false
                          onOpenExtensionOptions(ext.id)
                        },
                      )
                    }
                  }
                }
              }
            }

            // Manage / Install extensions button
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  showExtensionsTray = false
                  onOpenToolWindow(DesktopToolType.EXTENSIONS)
                }
                .testTag("tray_manage_extensions_button"),
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(34.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.Extension,
                    contentDescription = com.example.ui.localizedUiText("Gestionar extensiones"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }
          }
        }
      }

      // PC-style Quick Control & Notification Center Popup (zIndex 999f)
      AnimatedVisibility(
        visible = showControlCenter,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 },
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .zIndex(999f)
          .padding(end = 12.dp, bottom = 64.dp, start = 12.dp),
      ) {
        DesktopControlCenterPopup(
          telemetry = deviceTelemetry,
          settings = settings,
          activeDownloads = activeDownloads,
          recentDownloads = recentDownloads,
          canReopenClosedTab = canReopenClosedTab,
          onCycleThemeMode = onCycleThemeMode,
          onToggleImmersiveMode = onToggleImmersiveMode,
          onToggleTrackingLevel = onToggleTrackingLevel,
          onReopenClosedTab = onReopenClosedTab,
          onNewPrivateTab = onNewPrivateTabAndOpenWindow,
          onOpenDownloadsTool = { onOpenToolWindow(DesktopToolType.DOWNLOADS) },
          onOpenFilesTool = { onOpenToolWindow(DesktopToolType.FILES) },
          onOpenMediaInDesktop = onOpenMediaInDesktop,
          onClose = { showControlCenter = false },
        )
      }

      // Start / App Launcher Popup Overlay (zIndex 999f - floats ABOVE EVERYTHING)
      AnimatedVisibility(
        visible = showLauncher,
        enter = fadeIn() + slideInVertically { it / 6 },
        exit = fadeOut() + slideOutVertically { it / 6 },
        modifier = Modifier
          .align(Alignment.BottomStart)
          .zIndex(999f)
          .padding(start = 12.dp, bottom = 64.dp, end = 12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          tonalElevation = 10.dp,
          shadowElevation = 12.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
          modifier = Modifier
            .widthIn(max = if (isLandscapeLayout) 660.dp else 420.dp)
            .heightIn(max = if (isLandscapeLayout) 440.dp else 520.dp),
        ) {
          Column(
            modifier = Modifier
              .padding(16.dp)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = com.example.ui.localizedUiText("Inicio de DexBrowser"),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                  text = com.example.ui.localizedUiText("${activeSpace?.name ?: "Espacio"} • $openCount ventanas activas"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              DesktopTitleButton(
                icon = Icons.Filled.Close,
                contentDescription = com.example.ui.localizedUiText("Cerrar menú inicio"),
                onClick = { showLauncher = false },
              )
            }

            // Unified Search inside Start Menu
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
              modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                BasicTextField(
                  value = startSearchQuery,
                  onValueChange = { startSearchQuery = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                  cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                  modifier = Modifier.weight(1f),
                  decorationBox = { inner ->
                    if (startSearchQuery.isEmpty()) {
                      Text(
                        text = com.example.ui.localizedUiText("Buscar apps, marcadores, historial..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    inner()
                  },
                )
                if (startSearchQuery.isNotEmpty()) {
                  DesktopTitleButton(
                    icon = Icons.Filled.Close,
                    contentDescription = com.example.ui.localizedUiText("Limpiar"),
                    onClick = { startSearchQuery = "" },
                  )
                }
              }
            }

            val qStart = startSearchQuery.trim().lowercase()
            if (qStart.isNotEmpty()) {
              val matchedApps = installedWebApps.filter {
                it.title.contains(qStart, ignoreCase = true) || it.url.contains(qStart, ignoreCase = true)
              }
              val matchedBookmarks = bookmarks.filter {
                it.title.contains(qStart, ignoreCase = true) || it.url.contains(qStart, ignoreCase = true)
              }.take(6)
              val matchedHistory = history.filter {
                it.title.contains(qStart, ignoreCase = true) || it.url.contains(qStart, ignoreCase = true)
              }.distinctBy { it.url }.take(6)
              val matchedTools = DesktopToolType.entries
                .filter { it != DesktopToolType.FILES || settings.showDexFilesTool }
                .filter { it.label.contains(qStart, ignoreCase = true) }

              if (matchedApps.isEmpty() && matchedBookmarks.isEmpty() && matchedHistory.isEmpty() && matchedTools.isEmpty()) {
                Button(
                  onClick = {
                    val queryCopy = startSearchQuery
                    startSearchQuery = ""
                    showLauncher = false
                    onOpenUrlInNewBrowserWindow(queryCopy)
                  },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(com.example.ui.localizedUiText("Buscar en la web: $startSearchQuery"))
                }
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  matchedTools.forEach { tool ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          startSearchQuery = ""
                          showLauncher = false
                          onOpenToolWindow(tool)
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(com.example.ui.localizedUiText(tool.label), style = MaterialTheme.typography.bodySmall)
                      }
                    }
                  }
                  matchedApps.forEach { app ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          startSearchQuery = ""
                          showLauncher = false
                          onOpenWebAppWindow(app)
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(Icons.Filled.Apps, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(app.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                  matchedBookmarks.forEach { bm ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          startSearchQuery = ""
                          showLauncher = false
                          onOpenUrlInNewBrowserWindow(bm.url)
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(bm.title.ifBlank { bm.url }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                  matchedHistory.forEach { h ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          startSearchQuery = ""
                          showLauncher = false
                          onOpenUrlInNewBrowserWindow(h.url)
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(h.title.ifBlank { h.url }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                }
              }
            }

            // Unified Spaces row inside Start Menu
            Text(com.example.ui.localizedUiText("Espacios"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              spaces.forEachIndexed { idx, sp ->
                FilterChip(
                  selected = sp.id == activeSpaceId,
                  onClick = {
                    onSelectSpace(sp.id)
                    showLauncher = false
                  },
                  label = {
                    val count = windows.count { it.desktopIndex == idx }
                    Text(if (count > 0) "${sp.name} ($count)" else sp.name, style = MaterialTheme.typography.labelSmall)
                  },
                  leadingIcon = {
                    Icon(Icons.Filled.Workspaces, contentDescription = null, modifier = Modifier.size(14.dp))
                  },
                )
              }
              if (spaces.size < com.example.data.WorkspaceStore.MAX_SPACES) {
                TextButton(
                  onClick = { onAddDesktop() },
                ) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(com.example.ui.localizedUiText("Añadir espacio"))
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  showLauncher = false
                  onNewTabAndOpenWindow()
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Nueva ventana"), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = {
                  showLauncher = false
                  onNewPrivateTabAndOpenWindow()
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Ventana privada"), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }

            Text(com.example.ui.localizedUiText("Herramientas del sistema"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              DesktopToolType.entries
                .filter { it != DesktopToolType.FILES || settings.showDexFilesTool }
                .forEach { tool ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      showLauncher = false
                      onOpenToolWindow(tool)
                    },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    val icon = when (tool) {
                      DesktopToolType.STORE -> Icons.Filled.Storefront
                      DesktopToolType.FILES -> Icons.Filled.Folder
                      DesktopToolType.BOOKMARKS -> Icons.Filled.Bookmarks
                      DesktopToolType.HISTORY -> Icons.Filled.History
                      DesktopToolType.DOWNLOADS -> Icons.Filled.Download
                      DesktopToolType.EXTENSIONS -> Icons.Filled.Extension
                      DesktopToolType.SETTINGS -> Icons.Filled.Settings
                    }
                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(com.example.ui.localizedUiText(tool.label), style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }

            if (installedWebApps.isNotEmpty()) {
              Text(com.example.ui.localizedUiText("Accesos directos de Dex"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                installedWebApps.forEach { app ->
                  val bmp = webAppIcons[app.id]
                  val isPinnedDesktop = app.id in pinnedDesktopAppIds
                  val isPinnedBar = app.id in pinnedTaskbarAppIds
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        showLauncher = false
                        onOpenWebAppWindow(app)
                      },
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      if (bmp != null && !bmp.isRecycled) {
                        Image(
                          bitmap = bmp.asImageBitmap(),
                          contentDescription = app.title,
                          modifier = Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)),
                        )
                      } else {
                        Box(
                          modifier = Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(Color(app.colorHex)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Text(
                            text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                          )
                        }
                      }
                      Text(
                        app.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                      DesktopTitleButton(
                        icon = Icons.Filled.DesktopWindows,
                        contentDescription = com.example.ui.localizedUiText(
                          if (isPinnedDesktop) "Quitar del escritorio" else "Anclar al escritorio",
                        ),
                        tint = if (isPinnedDesktop) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        onClick = { onTogglePinDesktop(app.id) },
                      )
                      DesktopTitleButton(
                        icon = Icons.Filled.PushPin,
                        contentDescription = com.example.ui.localizedUiText(
                          if (isPinnedBar) "Quitar de la barra" else "Anclar a la barra",
                        ),
                        tint = if (isPinnedBar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        onClick = { onTogglePinTaskbar(app.id) },
                      )
                    }
                  }
                }
              }
            }

            // Wallpaper switcher & repeatable onboarding inside Start Menu
            Text(com.example.ui.localizedUiText("Fondo de pantalla"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              DesktopWallpaperPreset.entries
                .filter { it != DesktopWallpaperPreset.CUSTOM_PHOTO }
                .forEach { preset ->
                  FilterChip(
                    selected = settings.desktopWallpaper == preset,
                    onClick = { onWallpaperChange(preset) },
                    label = { Text(com.example.ui.localizedUiText(preset.label), style = MaterialTheme.typography.labelSmall) },
                  )
                }
              FilterChip(
                selected = settings.desktopWallpaper == DesktopWallpaperPreset.CUSTOM_PHOTO,
                onClick = {
                  wallpaperPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                label = { Text(com.example.ui.localizedUiText("Foto propia"), style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                  Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(14.dp))
                },
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  showLauncher = false
                  onResetDesktopShortcuts()
                },
                modifier = Modifier
                  .weight(1f)
                  .testTag("start_reset_icons_button"),
              ) {
                Icon(Icons.Filled.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Restablecer iconos"), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = {
                  showLauncher = false
                  onRepeatOnboarding()
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Guía de inicio"), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
            OutlinedButton(
              onClick = {
                showLauncher = false
                onExitDesktopMode()
              },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("start_switch_normal_mode_button"),
            ) {
              Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Cambiar a navegador móvil normal"))
            }

            val nonPrivateTabs = tabs.filter { !it.isPrivate }.take(8)
            if (nonPrivateTabs.isNotEmpty()) {
              Text(com.example.ui.localizedUiText("Pestañas recientes"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                nonPrivateTabs.forEach { t ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        showLauncher = false
                        onOpenTabWindow(t.id)
                      },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                      Text(
                        text = com.example.ui.localizedUiText(t.title.ifBlank { "Nueva pestaña" }),
                        style = MaterialTheme.typography.bodySmall,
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
      }
    }
  }
}
