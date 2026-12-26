package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ViewSidebar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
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
  onExitDesktopMode: () -> Unit,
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
  onTogglePinDesktop: (String) -> Unit = {},
  onTogglePinTaskbar: (String) -> Unit = {},
  onInstallDexShortcut: (String) -> Unit = {},
  onWallpaperChange: (DesktopWallpaperPreset) -> Unit = {},
  onCustomWallpaperSelected: (String?) -> Unit = {},
  onRepeatOnboarding: () -> Unit = {},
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
  var currentTime by remember { mutableStateOf("") }

  LaunchedEffect(Unit) {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    while (true) {
      currentTime = fmt.format(Date())
      delay(15_000L)
    }
  }

  BackHandler {
    if (showLauncher) {
      showLauncher = false
    } else {
      onExitDesktopMode()
    }
  }

  val tabMap = remember(tabs) { tabs.associateBy { it.id } }
  val appMap = remember(installedWebApps) { installedWebApps.associateBy { it.id } }

  // Filter windows by active virtual desktop (or windows pinned to all with -1)
  val currentDesktopWindows = remember(windows, activeDesktopIndex) {
    windows.filter { it.desktopIndex == activeDesktopIndex || it.desktopIndex == -1 }
  }
  val visibleWindows = remember(currentDesktopWindows) {
    currentDesktopWindows.filter { !it.isMinimized }.sortedBy { it.zOrder }
  }
  val topWindowId = visibleWindows.lastOrNull()?.id
  val openCount = visibleWindows.size

  val activeSpace = remember(spaces, activeSpaceId) {
    spaces.find { it.id == activeSpaceId } ?: spaces.firstOrNull()
  }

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
          val canvasWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
          val canvasHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

          DexWallpaperBackground(
            preset = settings.desktopWallpaper,
            customWallpaperUri = settings.customWallpaperUri,
            modifier = Modifier.fillMaxSize(),
          )

          // Desktop shortcut grid (behind floating windows)
          val pinnedDesktopApps = remember(installedWebApps, pinnedDesktopAppIds) {
            installedWebApps.filter { it.id in pinnedDesktopAppIds }
          }
          FlowRow(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(16.dp)
              .verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            DesktopSystemShortcutTile(
              label = "Navegador",
              icon = Icons.Filled.Public,
              onClick = onNewTabAndOpenWindow,
            )
            DesktopSystemShortcutTile(
              label = "Dex Store",
              icon = Icons.Filled.Storefront,
              onClick = { onOpenToolWindow(DesktopToolType.STORE) },
            )
            if (settings.showDexFilesTool) {
              DesktopSystemShortcutTile(
                label = "Archivos",
                icon = Icons.Filled.Folder,
                onClick = { onOpenToolWindow(DesktopToolType.FILES) },
              )
            }
            DesktopSystemShortcutTile(
              label = "Ajustes",
              icon = Icons.Filled.Settings,
              onClick = { onOpenToolWindow(DesktopToolType.SETTINGS) },
            )
            pinnedDesktopApps.forEach { app ->
              DesktopAppShortcutTile(
                app = app,
                iconBitmap = webAppIcons[app.id],
                isPinnedTaskbar = app.id in pinnedTaskbarAppIds,
                onOpen = { onOpenWebAppWindow(app) },
                onTogglePinTaskbar = { onTogglePinTaskbar(app.id) },
                onUnpinDesktop = { onTogglePinDesktop(app.id) },
              )
            }
          }

          if (visibleWindows.isEmpty()) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Escritorio ${activeDesktopIndex + 1}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = onNewTabAndOpenWindow) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Ventana web")
                }
                TextButton(onClick = { showLauncher = true }) {
                  Text("Inicio")
                }
              }
            }
          }

          visibleWindows.forEachIndexed { index, win ->
            key(win.id) {
            val isFocused = win.id == topWindowId
            val (rx, ry, rw, rh) = remember(win.snapMode, win.xFraction, win.yFraction, win.widthFraction, win.heightFraction) {
              when (win.snapMode) {
                DesktopSnapMode.MAXIMIZED -> floatArrayOf(0f, 0f, 1f, 1f)
                DesktopSnapMode.LEFT_HALF -> floatArrayOf(0f, 0f, 0.5f, 1f)
                DesktopSnapMode.RIGHT_HALF -> floatArrayOf(0.5f, 0f, 0.5f, 1f)
                DesktopSnapMode.FLOATING -> floatArrayOf(
                  win.xFraction.coerceIn(0f, 0.85f),
                  win.yFraction.coerceIn(0f, 0.85f),
                  win.widthFraction.coerceIn(0.32f, 1f),
                  win.heightFraction.coerceIn(0.28f, 1f),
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
                          contentDescription = "Anclada en todos los escritorios",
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

                    // Move to virtual desktop button & menu
                    var showMoveMenu by remember { mutableStateOf(false) }
                    Box {
                      DesktopTitleButton(
                        icon = if (win.desktopIndex == -1) Icons.Filled.PushPin else Icons.Filled.DesktopWindows,
                        contentDescription = "Cambiar escritorio de ventana",
                        tint = if (win.desktopIndex == -1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { showMoveMenu = true },
                      )
                      DropdownMenu(
                        expanded = showMoveMenu,
                        onDismissRequest = { showMoveMenu = false },
                      ) {
                        for (d in 0 until desktopCount) {
                          if (win.desktopIndex != d) {
                            DropdownMenuItem(
                              text = { Text("Mover a Escritorio ${d + 1}") },
                              leadingIcon = {
                                Icon(Icons.Filled.DesktopWindows, contentDescription = null, modifier = Modifier.size(18.dp))
                              },
                              onClick = {
                                showMoveMenu = false
                                onMoveWindowToDesktop(win.id, d)
                              },
                            )
                          }
                        }
                        HorizontalDivider()
                        if (win.desktopIndex == -1) {
                          DropdownMenuItem(
                            text = { Text("Desanclar (solo este escritorio)") },
                            leadingIcon = {
                              Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                              showMoveMenu = false
                              onMoveWindowToDesktop(win.id, activeDesktopIndex)
                            },
                          )
                        } else {
                          DropdownMenuItem(
                            text = { Text("Anclar en todos los escritorios") },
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

                    DesktopTitleButton(
                      icon = Icons.Filled.ViewSidebar,
                      contentDescription = "Acoplar izquierda",
                      onClick = {
                        onSnapWindow(
                          win.id,
                          if (win.snapMode == DesktopSnapMode.LEFT_HALF) DesktopSnapMode.RIGHT_HALF else DesktopSnapMode.LEFT_HALF,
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
                            Text("Pestaña no disponible", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onCloseWindow(win.id) }) { Text("Cerrar") }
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
                            Text("App web eliminada", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onCloseWindow(win.id) }) { Text("Cerrar") }
                          }
                        } else {
                          val appSession = remember(app.id) { ensureWebAppSession(app) }
                          val currentUrl = webAppUrls[app.id] ?: app.url
                          Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                              modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                              verticalAlignment = Alignment.CenterVertically,
                              horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                              DesktopTitleButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás",
                                onClick = { appSession.goBack() },
                              )
                              DesktopTitleButton(
                                icon = Icons.Filled.Refresh,
                                contentDescription = "Recargar app",
                                onClick = { appSession.reload() },
                              )
                              Text(
                                text = UrlUtils.displayHost(currentUrl).ifBlank { currentUrl },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                              )
                            }
                            BrowserHostView(
                              session = appSession,
                              useTextureView = true,
                              modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                          }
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

        // Bottom Material You Taskbar / Dock
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          tonalElevation = 4.dp,
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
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
                .clickable { showLauncher = !showLauncher }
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
                  text = "Inicio",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (showLauncher) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            // Virtual Desktops Switcher (E1, E2, E3 + add)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHighest,
              modifier = Modifier.clip(RoundedCornerShape(12.dp)),
            ) {
              Row(
                modifier = Modifier.padding(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                for (d in 0 until desktopCount) {
                  val isSelected = d == activeDesktopIndex
                  var showRemoveMenu by remember { mutableStateOf(false) }
                  Box {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                      modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                          if (isSelected && desktopCount > 1) {
                            showRemoveMenu = true
                          } else {
                            onSelectDesktop(d)
                          }
                        },
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.DesktopWindows,
                          contentDescription = null,
                          modifier = Modifier.size(13.dp),
                          tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val count = windows.count { it.desktopIndex == d }
                        Text(
                          text = if (count > 0) "E${d + 1} ($count)" else "E${d + 1}",
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                          color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }

                    if (showRemoveMenu && desktopCount > 1) {
                      DropdownMenu(
                        expanded = showRemoveMenu,
                        onDismissRequest = { showRemoveMenu = false },
                      ) {
                        DropdownMenuItem(
                          text = { Text("Eliminar Escritorio ${d + 1}") },
                          leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                          onClick = {
                            showRemoveMenu = false
                            onRemoveDesktop(d)
                          },
                        )
                      }
                    }
                  }
                }

                if (desktopCount < DesktopWindowState.MAX_VIRTUAL_DESKTOPS) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onAddDesktop() },
                  ) {
                    Box(
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Añadir escritorio virtual",
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }

            if (activeSpace != null && spaces.size > 1) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showLauncher = true },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Filled.Workspaces, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                  Text(activeSpace.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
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
                  val bmp = webAppIcons[app.id]
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .size(34.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onOpenWebAppWindow(app) },
                  ) {
                    if (bmp != null && !bmp.isRecycled) {
                      Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Abrir ${app.title}",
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
                        contentDescription = "Anclada en todos los escritorios",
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
                  Text("${activeDownloads.size}", style = MaterialTheme.typography.labelSmall)
                }
              }
            }

            if (currentTime.isNotBlank()) {
              Text(
                text = currentTime,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
            }

            DesktopTitleButton(
              icon = Icons.AutoMirrored.Filled.ExitToApp,
              contentDescription = "Salir de modo escritorio",
              tint = MaterialTheme.colorScheme.primary,
              onClick = onExitDesktopMode,
            )
          }
        }
      }

      // Full-screen transparent dismissal scrim for Start Menu (zIndex 998f)
      if (showLauncher) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .zIndex(998f)
            .pointerInput(Unit) {
              detectTapGestures { showLauncher = false }
            },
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
            .widthIn(max = 420.dp)
            .heightIn(max = 520.dp),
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
                  text = "Inicio de DexBrowser",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                  text = "Escritorio ${activeDesktopIndex + 1} de $desktopCount • $openCount ventanas activas",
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

            // Virtual Desktops row inside Start Menu
            Text("Escritorios Virtuales", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              for (d in 0 until desktopCount) {
                FilterChip(
                  selected = d == activeDesktopIndex,
                  onClick = {
                    onSelectDesktop(d)
                    showLauncher = false
                  },
                  label = {
                    val count = windows.count { it.desktopIndex == d }
                    Text(if (count > 0) "Escritorio ${d + 1} ($count)" else "Escritorio ${d + 1}", style = MaterialTheme.typography.labelSmall)
                  },
                  leadingIcon = {
                    Icon(Icons.Filled.DesktopWindows, contentDescription = null, modifier = Modifier.size(14.dp))
                  },
                )
              }
              if (desktopCount < DesktopWindowState.MAX_VIRTUAL_DESKTOPS) {
                TextButton(
                  onClick = {
                    onAddDesktop()
                  },
                ) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Añadir escritorio")
                }
              }
            }

            // Spaces row
            if (spaces.size > 1) {
              Text("Espacio de navegación", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                spaces.forEach { sp ->
                  FilterChip(
                    selected = sp.id == activeSpaceId,
                    onClick = { onSelectSpace(sp.id) },
                    label = { Text(sp.name, style = MaterialTheme.typography.labelSmall) },
                  )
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
              Text("Nueva ventana del navegador")
            }

            Text("Herramientas del sistema", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
              Text("Accesos directos de Dex", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
            Text("Fondo de pantalla", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
                label = { Text("Foto propia", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                  Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(14.dp))
                },
              )
            }
            OutlinedButton(
              onClick = {
                showLauncher = false
                onRepeatOnboarding()
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Repetir guía de inicio")
            }

            val nonPrivateTabs = tabs.filter { !it.isPrivate }.take(8)
            if (nonPrivateTabs.isNotEmpty()) {
              Text("Pestañas recientes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
                  text = "Buscar o escribir URL",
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
          icon = Icons.Filled.AddToHomeScreen,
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
        Text("Página de inicio", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
          "Escribe una búsqueda o dirección en la barra superior para navegar.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = addressInput,
          onValueChange = { addressInput = it },
          placeholder = { Text("Buscar en la web...", style = MaterialTheme.typography.bodySmall) },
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
          Text("Abrir")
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
      modifier = Modifier.size(17.dp),
    )
  }
}

@Composable
private fun DesktopSystemShortcutTile(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(76.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp, horizontal = 4.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
      tonalElevation = 2.dp,
      modifier = Modifier.size(46.dp),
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
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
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
  isPinnedTaskbar: Boolean,
  onOpen: () -> Unit,
  onTogglePinTaskbar: () -> Unit,
  onUnpinDesktop: () -> Unit,
) {
  var showMenu by remember { mutableStateOf(false) }
  Box {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .width(76.dp)
        .clip(RoundedCornerShape(14.dp))
        .pointerInput(app.id) {
          detectTapGestures(
            onTap = { onOpen() },
            onLongPress = { showMenu = true },
          )
        }
        .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
      if (iconBitmap != null && !iconBitmap.isRecycled) {
        Image(
          bitmap = iconBitmap.asImageBitmap(),
          contentDescription = app.title,
          modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp)),
        )
      } else {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(app.colorHex),
          tonalElevation = 2.dp,
          modifier = Modifier.size(46.dp),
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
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

    DropdownMenu(
      expanded = showMenu,
      onDismissRequest = { showMenu = false },
    ) {
      DropdownMenuItem(
        text = { Text("Abrir en Dex") },
        leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null) },
        onClick = {
          showMenu = false
          onOpen()
        },
      )
      DropdownMenuItem(
        text = { Text(if (isPinnedTaskbar) "Quitar de la barra" else "Anclar a la barra") },
        leadingIcon = { Icon(Icons.Filled.PushPin, contentDescription = null) },
        onClick = {
          showMenu = false
          onTogglePinTaskbar()
        },
      )
      DropdownMenuItem(
        text = { Text("Quitar del escritorio") },
        leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        onClick = {
          showMenu = false
          onUnpinDesktop()
        },
      )
    }
  }
}
