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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Wallpaper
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.ActiveDownloadProgress
import com.example.data.BrowserSettings
import com.example.data.DesktopSnapMode
import com.example.data.DesktopToolType
import com.example.data.DesktopWallpaperPreset
import com.example.data.DesktopWindowKind
import com.example.data.DesktopWindowState
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState
import com.example.data.InstalledWebApp
import com.example.data.KomaSpace
import com.example.data.TabState
import com.example.engine.UrlUtils
import kotlinx.coroutines.delay
import org.mozilla.geckoview.GeckoSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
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
  var showLauncher by remember { mutableStateOf(false) }
  var showSpacesMenu by remember { mutableStateOf(false) }
  var showExtensionsTray by remember { mutableStateOf(false) }
  var currentTime by remember { mutableStateOf("") }
  var isLandscapeLayout by remember { mutableStateOf(true) }

  LaunchedEffect(isLandscapeLayout) {
    val fmtLandscape = SimpleDateFormat("EEE d MMM · HH:mm", Locale.getDefault())
    val fmtPortrait = SimpleDateFormat("HH:mm", Locale.getDefault())
    while (true) {
      val raw = (if (isLandscapeLayout) fmtLandscape else fmtPortrait).format(Date())
      currentTime = raw.replaceFirstChar { it.uppercase() }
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
    if (showExtensionsTray) {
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
          .statusBarsPadding()
          .navigationBarsPadding(),
      ) {
        // Desktop Canvas with Wallpaper + Pinned Shortcut Grid
        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          val density = LocalDensity.current
          val isLandscape = maxWidth > maxHeight
          LaunchedEffect(isLandscape) { isLandscapeLayout = isLandscape }
          val canvasWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
          val canvasHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

          DexWallpaperBackground(
            preset = settings.desktopWallpaper,
            customWallpaperUri = settings.customWallpaperUri,
            modifier = Modifier.fillMaxSize(),
          )

          // Free-positioned draggable & unpinnable desktop shortcuts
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
          val tileWidthPx = with(density) { 84.dp.toPx() }
          val tileHeightPx = with(density) { 88.dp.toPx() }
          val marginPx = with(density) { 16.dp.toPx() }
          val gapPx = with(density) { 10.dp.toPx() }
          val maxShortcutX = (canvasWidthPx - tileWidthPx).coerceAtLeast(1f)
          val maxShortcutY = (canvasHeightPx - tileHeightPx).coerceAtLeast(1f)
          val rowsPerColumn = (((canvasHeightPx - marginPx * 2f) + gapPx) / (tileHeightPx + gapPx))
            .toInt()
            .coerceAtLeast(1)

          val defaultSlotForIndex: (Int) -> Pair<Float, Float> = { idx ->
            val col = idx / rowsPerColumn
            val row = idx % rowsPerColumn
            val rawX = (marginPx + col * (tileWidthPx + gapPx)).coerceIn(0f, maxShortcutX)
            val rawY = (marginPx + row * (tileHeightPx + gapPx)).coerceIn(0f, maxShortcutY)
            (rawX / maxShortcutX) to (rawY / maxShortcutY)
          }

          systemShortcutEntries.forEachIndexed { idx, (keyId, label, icon) ->
            key(keyId) {
              val savedPos = desktopShortcutPositions[keyId] ?: defaultSlotForIndex(idx)
              val canHide = keyId == "sys_files"
              DraggableDesktopShortcutHost(
                shortcutKey = keyId,
                xFraction = savedPos.first,
                yFraction = savedPos.second,
                maxX = maxShortcutX,
                maxY = maxShortcutY,
                onTap = {
                  when (keyId) {
                    "sys_browser" -> onNewTabAndOpenWindow()
                    "sys_store" -> onOpenToolWindow(DesktopToolType.STORE)
                    "sys_files" -> onOpenToolWindow(DesktopToolType.FILES)
                    "sys_settings" -> onOpenToolWindow(DesktopToolType.SETTINGS)
                  }
                },
                onCommitPosition = { nx, ny -> onMoveDesktopShortcut(keyId, nx, ny) },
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

          pinnedDesktopApps.forEachIndexed { idx, app ->
            key("app_${app.id}") {
              val slotIdx = systemShortcutEntries.size + idx
              val savedPos = desktopShortcutPositions[app.id] ?: defaultSlotForIndex(slotIdx)
              val isPinnedBar = app.id in pinnedTaskbarAppIds
              DraggableDesktopShortcutHost(
                shortcutKey = app.id,
                xFraction = savedPos.first,
                yFraction = savedPos.second,
                maxX = maxShortcutX,
                maxY = maxShortcutY,
                onTap = { onOpenWebAppWindow(app) },
                onCommitPosition = { nx, ny -> onMoveDesktopShortcut(app.id, nx, ny) },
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
                    text = { Text(if (isPinnedBar) "Quitar de la barra" else "Anclar a la barra") },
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

            val xPx = (rx * canvasWidthPx).roundToInt()
            val yPx = (ry * canvasHeightPx).roundToInt()
            val widthDp = maxWidth * rw
            val heightDp = maxHeight * rh

            val windowTitle = when (win.kind) {
              DesktopWindowKind.TAB -> tabMap[win.tabId]?.title?.ifBlank { "Nueva pestaña" } ?: win.title
              DesktopWindowKind.WEB_APP -> appMap[win.webAppId]?.title ?: win.title
              DesktopWindowKind.TOOL -> win.toolType?.label ?: win.title
            }

            Surface(
              shape = if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                RoundedCornerShape(8.dp)
              } else {
                RoundedCornerShape(18.dp)
              },
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = if (isFocused) 6.dp else 1.dp,
              shadowElevation = if (isFocused) 8.dp else 2.dp,
              border = BorderStroke(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) {
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                } else {
                  MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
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
                            if (currentSnapMode != DesktopSnapMode.FLOATING) {
                              activeDragW = 0.82f.coerceAtMost(1f)
                              activeDragH = 0.72f.coerceAtMost(1f)
                              val touchFractionX = startOffset.x / currentCanvasW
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
                            val nextX = (activeDragX + dragAmount.x / currentCanvasW).coerceIn(0f, (1f - activeDragW).coerceAtLeast(0f))
                            val nextY = (activeDragY + dragAmount.y / currentCanvasH).coerceIn(0f, (1f - activeDragH).coerceAtLeast(0f))
                            activeDragX = nextX
                            activeDragY = nextY
                            onMoveOrResizeWindow(win.id, nextX, nextY, activeDragW, activeDragH)
                          },
                        )
                      }
                      .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      modifier = Modifier.weight(1f),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      if (win.desktopIndex == -1) {
                        Icon(
                          Icons.Filled.PushPin,
                          contentDescription = "Anclada en todos los espacios",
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

                    // Move to Space button & menu
                    var showMoveMenu by remember { mutableStateOf(false) }
                    Box {
                      DesktopTitleButton(
                        icon = if (win.desktopIndex == -1) Icons.Filled.PushPin else Icons.Filled.Workspaces,
                        contentDescription = "Mover ventana a otro espacio",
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
                      contentDescription = "Dividir pantalla a la izquierda",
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
                      contentDescription = "Dividir pantalla a la derecha",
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
                      contentDescription = "Minimizar ventana",
                      onClick = { onMinimizeWindow(win.id) },
                    )
                    DesktopTitleButton(
                      icon = if (win.snapMode == DesktopSnapMode.MAXIMIZED) {
                        Icons.Filled.FullscreenExit
                      } else {
                        Icons.Filled.CropSquare
                      },
                      contentDescription = if (win.snapMode == DesktopSnapMode.MAXIMIZED) "Restaurar ventana" else "Maximizar ventana",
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
                      contentDescription = "Cerrar ventana",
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
                          val session = sessionForTab(tab.id)
                          DesktopTabWindowBody(
                            tab = tab,
                            session = session,
                            onFocus = { onFocusWindow(win.id) },
                            onNavigate = { query -> onNavigateTab(tab.id, query) },
                            onInstallShortcut = { onInstallDexShortcut(tab.id) },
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
                          BrowserHostView(
                            session = appSession,
                            useTextureView = true,
                            modifier = Modifier.fillMaxSize(),
                          )
                        }
                      }
                      DesktopWindowKind.TOOL -> {
                        win.toolType?.let { tool ->
                          renderToolContent(tool)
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
                      contentDescription = "Redimensionar ventana",
                      tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                      modifier = Modifier.size(14.dp),
                    )
                  }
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
                  contentDescription = "Menú Inicio de Escritorio",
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
                    contentDescription = "Espacios",
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = buildString {
                      append(activeSpace?.name ?: "Espacio")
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
                            contentDescription = "Eliminar ${sp.name}",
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
                    var showBarMenu by remember { mutableStateOf(false) }
                    Box(contentAlignment = Alignment.Center) {
                      Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .size(34.dp)
                          .clip(RoundedCornerShape(10.dp))
                          .pointerInput(app.id) {
                            detectTapGestures(
                              onTap = { onOpenWebAppWindow(app) },
                              onLongPress = { showBarMenu = true },
                            )
                          },
                      ) {
                        if (bmp != null && !bmp.isRecycled) {
                          Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Abrir ${app.title} (mantener para opciones)",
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
                          text = { Text(if (isPinnedDesktop) "Quitar del escritorio" else "Anclar al escritorio") },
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
                  DesktopWindowKind.TAB -> tabMap[w.tabId]?.title?.ifBlank { "Pestaña" } ?: w.title
                  DesktopWindowKind.WEB_APP -> appMap[w.webAppId]?.title ?: w.title
                  DesktopWindowKind.TOOL -> w.toolType?.label ?: w.title
                }
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = when {
                    pillActive -> MaterialTheme.colorScheme.secondaryContainer
                    w.isMinimized -> MaterialTheme.colorScheme.surfaceContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                  },
                  border = if (pillActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      if (pillActive) onMinimizeWindow(w.id) else onFocusWindow(w.id)
                    },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    if (w.desktopIndex == -1) {
                      Icon(
                        Icons.Filled.PushPin,
                        contentDescription = "Anclada en todos los espacios",
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    }
                    Text(
                      text = if (w.isMinimized) "• $label" else label,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (pillActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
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
                  Icon(Icons.Filled.Download, contentDescription = "Descargas activas", modifier = Modifier.size(15.dp))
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
                  contentDescription = if (showExtensionsTray) "Ocultar extensiones" else "Mostrar extensiones",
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

            if (currentTime.isNotBlank()) {
              Text(
                text = currentTime,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp),
              )
            }

            // Show Desktop button (replaces old exit button, standard on desktop OS)
            DesktopTitleButton(
              icon = Icons.Filled.DesktopWindows,
              contentDescription = "Mostrar escritorio",
              tint = MaterialTheme.colorScheme.primary,
              onClick = onToggleShowDesktop,
            )
          }
        }
      }

      // Full-screen transparent dismissal scrim for Start Menu / Extensions Tray (zIndex 998f)
      if (showLauncher || showExtensionsTray) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .zIndex(998f)
            .pointerInput(Unit) {
              detectTapGestures {
                showLauncher = false
                showExtensionsTray = false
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
                    contentDescription = "Gestionar extensiones",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }
          }
        }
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
                  text = "${activeSpace?.name ?: "Espacio"} • $openCount ventanas activas",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              DesktopTitleButton(
                icon = Icons.Filled.Close,
                contentDescription = "Cerrar menú inicio",
                onClick = { showLauncher = false },
              )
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

            Button(
              onClick = {
                showLauncher = false
                onNewTabAndOpenWindow()
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Nueva ventana del navegador"))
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
                    Text(tool.label, style = MaterialTheme.typography.labelMedium)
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
                        contentDescription = if (isPinnedDesktop) "Quitar del escritorio" else "Anclar al escritorio",
                        tint = if (isPinnedDesktop) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        onClick = { onTogglePinDesktop(app.id) },
                      )
                      DesktopTitleButton(
                        icon = Icons.Filled.PushPin,
                        contentDescription = if (isPinnedBar) "Quitar de la barra" else "Anclar a la barra",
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
                    label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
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
                        text = t.title.ifBlank { "Nueva pestaña" },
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

@Composable
private fun DesktopTabWindowBody(
  tab: TabState,
  session: GeckoSession?,
  onFocus: () -> Unit,
  onNavigate: (String) -> Unit,
  onInstallShortcut: () -> Unit,
) {
  var addressInput by remember(tab.id, tab.url) { mutableStateOf(if (tab.isHomePage) "" else tab.url) }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 6.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Atrás",
        enabled = tab.canGoBack,
        onClick = { session?.goBack() },
      )
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Adelante",
        enabled = tab.canGoForward,
        onClick = { session?.goForward() },
      )
      DesktopTitleButton(
        icon = Icons.Filled.Refresh,
        contentDescription = "Recargar",
        onClick = {
          if (tab.isHomePage) {
            onNavigate(tab.url)
          } else {
            session?.reload()
          }
        },
      )

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
          .weight(1f)
          .height(32.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          BasicTextField(
            value = addressInput,
            onValueChange = { addressInput = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { if (addressInput.isNotBlank()) onNavigate(addressInput) }),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
              if (addressInput.isEmpty()) {
                Text(
                  text = com.example.ui.localizedUiText("Buscar o escribir URL"),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )
              }
              innerTextField()
            },
          )
        }
      }

      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Ir",
        enabled = addressInput.isNotBlank(),
        tint = MaterialTheme.colorScheme.primary,
        onClick = { if (addressInput.isNotBlank()) onNavigate(addressInput) },
      )
      if (!tab.isHomePage && tab.url.startsWith("http")) {
        DesktopTitleButton(
          icon = Icons.AutoMirrored.Filled.AddToHomeScreen,
          contentDescription = "Instalar en Dex",
          tint = MaterialTheme.colorScheme.primary,
          onClick = onInstallShortcut,
        )
      }
    }

    if (tab.isHomePage || session == null) {
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          Icons.Filled.Public,
          contentDescription = null,
          modifier = Modifier.size(40.dp),
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(10.dp))
        Text(com.example.ui.localizedUiText("Página de inicio"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
          com.example.ui.localizedUiText("Escribe una búsqueda o dirección en la barra superior para navegar."),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = addressInput,
          onValueChange = { addressInput = it },
          placeholder = { Text(com.example.ui.localizedUiText("Buscar en la web..."), style = MaterialTheme.typography.bodySmall) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(0.9f),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
          keyboardActions = KeyboardActions(onGo = { if (addressInput.isNotBlank()) onNavigate(addressInput) }),
        )
        Spacer(Modifier.height(8.dp))
        Button(
          onClick = { if (addressInput.isNotBlank()) onNavigate(addressInput) },
          enabled = addressInput.isNotBlank(),
        ) {
          Text(com.example.ui.localizedUiText("Abrir"))
        }
      }
    } else {
      BrowserHostView(
        session = session,
        useTextureView = true,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun DesktopTitleButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  iconModifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(32.dp)
      .clip(CircleShape)
      .clickable(enabled = enabled, onClick = onClick),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (enabled) tint else tint.copy(alpha = 0.35f),
      modifier = iconModifier.size(17.dp),
    )
  }
}

@Composable
private fun DraggableDesktopShortcutHost(
  shortcutKey: String,
  xFraction: Float,
  yFraction: Float,
  maxX: Float,
  maxY: Float,
  onTap: () -> Unit,
  onCommitPosition: (Float, Float) -> Unit,
  menuContent: @Composable (dismiss: () -> Unit) -> Unit,
  content: @Composable (isDragging: Boolean) -> Unit,
) {
  var isDragging by remember { mutableStateOf(false) }
  var dragDeltaX by remember { mutableFloatStateOf(0f) }
  var dragDeltaY by remember { mutableFloatStateOf(0f) }
  var showMenu by remember { mutableStateOf(false) }

  val baseX = (xFraction * maxX).coerceIn(0f, maxX)
  val baseY = (yFraction * maxY).coerceIn(0f, maxY)

  val latestBaseX by rememberUpdatedState(baseX)
  val latestBaseY by rememberUpdatedState(baseY)
  val latestMaxX by rememberUpdatedState(maxX)
  val latestMaxY by rememberUpdatedState(maxY)
  val latestOnTap by rememberUpdatedState(onTap)
  val latestOnCommit by rememberUpdatedState(onCommitPosition)

  Box(
    modifier = Modifier
      .offset { IntOffset(baseX.roundToInt(), baseY.roundToInt()) }
      .zIndex(if (isDragging) 12f else 0f)
      .pointerInput(shortcutKey) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val startPos = down.position
          val slop = viewConfiguration.touchSlop
          val longPressTimeout = viewConfiguration.longPressTimeoutMillis
          var dragging = false

          val outcome = withTimeoutOrNull(longPressTimeout) {
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull "CANCEL"
              if (!change.pressed) {
                return@withTimeoutOrNull "UP"
              }
              val displacement = change.position - startPos
              if (displacement.getDistance() > slop) {
                dragging = true
                change.consume()
                isDragging = true
                dragDeltaX = (latestBaseX + displacement.x).coerceIn(0f, latestMaxX) - latestBaseX
                dragDeltaY = (latestBaseY + displacement.y).coerceIn(0f, latestMaxY) - latestBaseY
                return@withTimeoutOrNull "DRAG"
              }
            }
            @Suppress("UNREACHABLE_CODE")
            "CANCEL"
          }

          when (outcome) {
            null -> {
              showMenu = true
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                change.consume()
              }
            }
            "UP" -> if (!dragging) latestOnTap()
            "DRAG" -> {
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val displacement = change.position - startPos
                change.consume()
                dragDeltaX = (latestBaseX + displacement.x).coerceIn(0f, latestMaxX) - latestBaseX
                dragDeltaY = (latestBaseY + displacement.y).coerceIn(0f, latestMaxY) - latestBaseY
              }
              val finalX = ((latestBaseX + dragDeltaX) / latestMaxX).coerceIn(0f, 1f)
              val finalY = ((latestBaseY + dragDeltaY) / latestMaxY).coerceIn(0f, 1f)
              isDragging = false
              dragDeltaX = 0f
              dragDeltaY = 0f
              latestOnCommit(finalX, finalY)
            }
          }
        }
      },
  ) {
    Box(
      modifier = Modifier.graphicsLayer {
        translationX = dragDeltaX
        translationY = dragDeltaY
        val s = if (isDragging) 1.06f else 1f
        scaleX = s
        scaleY = s
      },
    ) {
      content(isDragging)
    }

    DropdownMenu(
      expanded = showMenu,
      onDismissRequest = { showMenu = false },
    ) {
      menuContent { showMenu = false }
    }
  }
}

@Composable
private fun DesktopSystemShortcutTile(
  label: String,
  icon: ImageVector,
  isDragging: Boolean = false,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(84.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(
        if (isDragging) MaterialTheme.colorScheme.surface.copy(alpha = 0.25f) else Color.Transparent,
      )
      .padding(vertical = 8.dp, horizontal = 4.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
      tonalElevation = if (isDragging) 6.dp else 2.dp,
      border = if (isDragging) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
      modifier = Modifier.size(48.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(Modifier.height(4.dp))
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
      )
    }
  }
}

@Composable
private fun DesktopAppShortcutTile(
  app: InstalledWebApp,
  iconBitmap: Bitmap?,
  isDragging: Boolean = false,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(84.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(
        if (isDragging) MaterialTheme.colorScheme.surface.copy(alpha = 0.25f) else Color.Transparent,
      )
      .padding(vertical = 8.dp, horizontal = 4.dp),
  ) {
    if (iconBitmap != null && !iconBitmap.isRecycled) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        border = if (isDragging) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        tonalElevation = if (isDragging) 6.dp else 1.dp,
        modifier = Modifier.size(48.dp),
      ) {
        Image(
          bitmap = iconBitmap.asImageBitmap(),
          contentDescription = app.title,
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(app.colorHex),
        tonalElevation = if (isDragging) 6.dp else 2.dp,
        border = if (isDragging) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
    ) {
      Text(
        text = app.title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
      )
    }
  }
}
