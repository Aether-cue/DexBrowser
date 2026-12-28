package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppIconStyle
import com.example.data.BookmarkEntity
import com.example.data.DesktopToolType
import com.example.data.FavoriteSite
import com.example.data.HistoryEntity
import com.example.data.InstalledWebApp
import com.example.data.TabState
import com.example.data.WebAppNavState
import com.example.engine.UrlUtils
import com.example.ui.localizedUiText
import org.mozilla.geckoview.GeckoSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DesktopOmniboxSuggestion(
  val title: String,
  val url: String,
  val isBookmark: Boolean,
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun DesktopTabWindowBody(
  tab: TabState,
  session: GeckoSession?,
  onFocus: () -> Unit,
  onNavigate: (String) -> Unit,
  onInstallShortcut: () -> Unit,
  openTabs: List<TabState> = listOf(tab),
  favorites: List<FavoriteSite> = emptyList(),
  bookmarks: List<BookmarkEntity> = emptyList(),
  history: List<HistoryEntity> = emptyList(),
  installedWebApps: List<InstalledWebApp> = emptyList(),
  webAppIcons: Map<String, Bitmap> = emptyMap(),
  activeExtensionsCount: Int = 0,
  isCurrentBookmarked: Boolean = false,
  onSelectTab: (String) -> Unit = {},
  onNewTab: () -> Unit = {},
  onNewPrivateTab: () -> Unit = {},
  onDuplicateTabInNewWindow: (String) -> Unit = {},
  onCloseTab: (String) -> Unit = {},
  onToggleBookmark: (String) -> Unit = {},
  onAdjustZoom: (String, Int) -> Unit = { _, _ -> },
  onResetZoom: (String) -> Unit = {},
  onToggleTabDesktopMode: (String) -> Unit = {},
  onOpenExtensionsMenu: () -> Unit = {},
  onOpenSecurityDialog: (String) -> Unit = {},
  onOpenToolWindow: (DesktopToolType) -> Unit = {},
  onOpenWebAppWindow: (InstalledWebApp) -> Unit = {},
  onExitDesktopMode: () -> Unit = {},
  customGreeting: String = "",
  canReopenClosedTab: Boolean = false,
  onReopenClosedTab: () -> Unit = {},
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  var addressInput by remember(tab.id, tab.url) {
    mutableStateOf(if (tab.isHomePage) "" else tab.url)
  }
  var isOmniboxFocused by remember { mutableStateOf(false) }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var showBookmarksBar by remember { mutableStateOf(false) }
  var showFindBar by remember { mutableStateOf(false) }
  var findQuery by remember(tab.id) { mutableStateOf("") }
  var findCurrentMatch by remember(tab.id) { mutableIntStateOf(0) }
  var findTotalMatches by remember(tab.id) { mutableIntStateOf(0) }
  val omniboxFocusRequester = remember { FocusRequester() }
  val findFocusRequester = remember { FocusRequester() }

  val isHttpUrl = tab.url.startsWith("http://", ignoreCase = true) ||
    tab.url.startsWith("https://", ignoreCase = true)
  val isAlreadyInstalledApp = remember(installedWebApps, tab.url) {
    isHttpUrl && installedWebApps.any { it.url.equals(tab.url, ignoreCase = true) }
  }

  val omniboxSuggestions = remember(isOmniboxFocused, addressInput, bookmarks, history) {
    if (!isOmniboxFocused) {
      emptyList()
    } else {
      val q = addressInput.trim().lowercase()
      val bmSuggestions = bookmarks
        .filter { q.isEmpty() || it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
        .take(3)
        .map { DesktopOmniboxSuggestion(it.title.ifBlank { UrlUtils.displayHost(it.url) }, it.url, isBookmark = true) }
      val bmUrls = bmSuggestions.map { it.url }.toSet()
      val histSuggestions = history
        .asSequence()
        .filter { it.url !in bmUrls }
        .filter { q.isEmpty() || it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
        .distinctBy { it.url }
        .take(6 - bmSuggestions.size)
        .map { DesktopOmniboxSuggestion(it.title.ifBlank { UrlUtils.displayHost(it.url) }, it.url, isBookmark = false) }
        .toList()
      bmSuggestions + histSuggestions
    }
  }

  fun runFind(query: String, flags: Int = 0) {
    val activeSession = session ?: return
    if (query.isBlank() || tab.isHomePage) {
      activeSession.finder.clear()
      findCurrentMatch = 0
      findTotalMatches = 0
      return
    }
    activeSession.finder.find(query, flags).accept { result ->
      if (result != null) {
        findCurrentMatch = result.current
        findTotalMatches = result.total
      }
    }
  }

  LaunchedEffect(showFindBar) {
    if (showFindBar) {
      runCatching { findFocusRequester.requestFocus() }
    } else {
      session?.finder?.clear()
      findCurrentMatch = 0
      findTotalMatches = 0
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .onPreviewKeyEvent { keyEvent ->
        if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Escape) {
          if (showFindBar) {
            showFindBar = false
            return@onPreviewKeyEvent true
          }
          if (isOmniboxFocused) {
            focusManager.clearFocus()
            return@onPreviewKeyEvent true
          }
        }
        if (keyEvent.type == KeyEventType.KeyDown && keyEvent.isCtrlPressed) {
          when (keyEvent.key) {
            Key.T -> {
              onFocus()
              onNewTab()
              true
            }
            Key.W -> {
              onFocus()
              onCloseTab(tab.id)
              true
            }
            Key.R -> {
              onFocus()
              if (tab.isHomePage) onNavigate(tab.url) else session?.reload()
              true
            }
            Key.L -> {
              onFocus()
              runCatching { omniboxFocusRequester.requestFocus() }
              true
            }
            Key.F -> {
              if (!tab.isHomePage) {
                onFocus()
                showFindBar = !showFindBar
                true
              } else false
            }
            else -> false
          }
        } else {
          false
        }
      },
  ) {
    // 1. Focused Search & Turn-Page-Into-App Toolbar (no multi-tab clutter)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 6.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = localizedUiText("Atrás"),
        enabled = tab.canGoBack,
        onClick = { onFocus(); session?.goBack() },
      )
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = localizedUiText("Adelante"),
        enabled = tab.canGoForward,
        onClick = { onFocus(); session?.goForward() },
      )
      DesktopTitleButton(
        icon = if (tab.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
        contentDescription = if (tab.isLoading) localizedUiText("Detener") else localizedUiText("Recargar"),
        onClick = {
          onFocus()
          when {
            tab.isHomePage -> onNavigate(tab.url)
            tab.isLoading -> session?.stop()
            else -> session?.reload()
          }
        },
      )
      DesktopTitleButton(
        icon = Icons.Filled.Home,
        contentDescription = localizedUiText("Inicio"),
        enabled = !tab.isHomePage,
        onClick = { onFocus(); onNavigate("koma://newtab") },
      )

      Spacer(Modifier.width(2.dp))

      // Material You Pill Omnibox
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isOmniboxFocused) {
          MaterialTheme.colorScheme.surface
        } else {
          MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
        },
        border = BorderStroke(
          width = if (isOmniboxFocused) 1.5.dp else 1.dp,
          color = if (isOmniboxFocused) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
          },
        ),
        modifier = Modifier
          .weight(1f)
          .height(34.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(start = 4.dp, end = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Security / Search badge
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(26.dp)
              .clip(CircleShape)
              .clickable(enabled = !tab.isHomePage) {
                onFocus()
                onOpenSecurityDialog(tab.id)
              },
          ) {
            Icon(
              imageVector = when {
                tab.isHomePage -> Icons.Filled.Search
                tab.isPrivate -> Icons.Filled.Shield
                tab.isSecure -> Icons.Filled.Lock
                else -> Icons.Filled.LockOpen
              },
              contentDescription = if (tab.isHomePage) null else localizedUiText("Seguridad del sitio"),
              tint = when {
                tab.isHomePage -> MaterialTheme.colorScheme.onSurfaceVariant
                tab.isSecure -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.error
              },
              modifier = Modifier.size(15.dp),
            )
          }

          BasicTextField(
            value = addressInput,
            onValueChange = { addressInput = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(
              onGo = {
                if (addressInput.isNotBlank()) {
                  onFocus()
                  focusManager.clearFocus()
                  onNavigate(addressInput)
                }
              },
            ),
            modifier = Modifier
              .weight(1f)
              .focusRequester(omniboxFocusRequester)
              .onFocusChanged { isOmniboxFocused = it.isFocused }
              .testTag("desktop_omnibox_input"),
            decorationBox = { innerTextField ->
              if (addressInput.isEmpty()) {
                Text(
                  text = localizedUiText("Buscar o escribir URL"),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              innerTextField()
            },
          )

          if (isOmniboxFocused && addressInput.isNotEmpty()) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(24.dp)
                .clip(CircleShape)
                .clickable { addressInput = "" },
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = localizedUiText("Limpiar"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
            }
          }

          if (!isOmniboxFocused && tab.zoomPercent != 100 && !tab.isHomePage) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { onResetZoom(tab.id) },
            ) {
              Text(
                text = "${tab.zoomPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }

          if (isHttpUrl) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(26.dp)
                .clip(CircleShape)
                .clickable {
                  onFocus()
                  onToggleBookmark(tab.id)
                }
                .testTag("desktop_bookmark_button"),
            ) {
              Icon(
                imageVector = if (isCurrentBookmarked) Icons.Filled.Star else Icons.Filled.StarOutline,
                contentDescription = if (isCurrentBookmarked) {
                  localizedUiText("Quitar marcador")
                } else {
                  localizedUiText("Guardar marcador")
                },
                tint = if (isCurrentBookmarked) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }

      Spacer(Modifier.width(2.dp))

      if (isHttpUrl) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isAlreadyInstalledApp) {
            MaterialTheme.colorScheme.secondaryContainer
          } else {
            MaterialTheme.colorScheme.primaryContainer
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable {
              onFocus()
              onInstallShortcut()
            }
            .testTag("desktop_make_webapp_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.AddToHomeScreen,
              contentDescription = null,
              tint = if (isAlreadyInstalledApp) {
                MaterialTheme.colorScheme.onSecondaryContainer
              } else {
                MaterialTheme.colorScheme.onPrimaryContainer
              },
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = localizedUiText(if (isAlreadyInstalledApp) "App lista" else "Volver app"),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (isAlreadyInstalledApp) {
                MaterialTheme.colorScheme.onSecondaryContainer
              } else {
                MaterialTheme.colorScheme.onPrimaryContainer
              },
              maxLines = 1,
            )
          }
        }
      }

      // Desktop Browser Overflow Menu (Zoom, Find in Page, User-Agent, Copy Link, Tools)
      Box {
        DesktopTitleButton(
          icon = Icons.Filled.MoreVert,
          contentDescription = localizedUiText("Más opciones"),
          onClick = {
            onFocus()
            showOverflowMenu = true
          },
          modifier = Modifier.testTag("desktop_browser_overflow_button"),
        )
        DropdownMenu(
          expanded = showOverflowMenu,
          onDismissRequest = { showOverflowMenu = false },
        ) {
          // Zoom controls row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ZoomIn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = localizedUiText("Zoom"),
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
            DesktopTitleButton(
              icon = Icons.Filled.Remove,
              contentDescription = localizedUiText("Alejar"),
              enabled = !tab.isHomePage && tab.zoomPercent > 50,
              onClick = { onAdjustZoom(tab.id, -10) },
            )
            Text(
              text = "${tab.zoomPercent}%",
              style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = !tab.isHomePage) { onResetZoom(tab.id) }
                .padding(horizontal = 6.dp, vertical = 4.dp),
            )
            DesktopTitleButton(
              icon = Icons.Filled.Add,
              contentDescription = localizedUiText("Acercar"),
              enabled = !tab.isHomePage && tab.zoomPercent < 200,
              onClick = { onAdjustZoom(tab.id, 10) },
            )
          }

          HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

          if (!tab.isHomePage) {
            DropdownMenuItem(
              text = { Text(localizedUiText("Buscar en la página (Ctrl+F)")) },
              leadingIcon = { Icon(Icons.Filled.FindInPage, contentDescription = null) },
              onClick = {
                showOverflowMenu = false
                showFindBar = true
              },
            )
          }

          if (isHttpUrl) {
            DropdownMenuItem(
              text = {
                Text(
                  localizedUiText(
                    if (isAlreadyInstalledApp) "Editar app web" else "Volver esta página una app",
                  ),
                )
              },
              leadingIcon = { Icon(Icons.AutoMirrored.Filled.AddToHomeScreen, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
              onClick = {
                showOverflowMenu = false
                onInstallShortcut()
              },
            )
          }

          DropdownMenuItem(
            text = { Text(localizedUiText("Extensiones ($activeExtensionsCount)")) },
            leadingIcon = { Icon(Icons.Filled.Extension, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenExtensionsMenu()
            },
          )

          DropdownMenuItem(
            text = {
              Text(
                localizedUiText(
                  if (showBookmarksBar) "Ocultar barra de marcadores" else "Mostrar barra de marcadores",
                ),
              )
            },
            leadingIcon = { Icon(Icons.Filled.Bookmarks, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              showBookmarksBar = !showBookmarksBar
            },
          )

          DropdownMenuItem(
            text = {
              Text(
                localizedUiText(
                  if (tab.isDesktopMode) "Sitio de escritorio activo" else "Sitio móvil",
                ),
              )
            },
            leadingIcon = {
              Icon(
                imageVector = if (tab.isDesktopMode) Icons.Filled.DesktopWindows else Icons.Filled.PhoneAndroid,
                contentDescription = null,
                tint = if (tab.isDesktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            onClick = {
              showOverflowMenu = false
              onToggleTabDesktopMode(tab.id)
            },
          )

          if (isHttpUrl) {
            DropdownMenuItem(
              text = { Text(localizedUiText("Copiar enlace")) },
              leadingIcon = {
                Icon(Icons.Filled.ContentCopy, contentDescription = null)
              },
              onClick = {
                showOverflowMenu = false
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("url", tab.url))
              },
            )
          }

          HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

          DropdownMenuItem(
            text = { Text(localizedUiText("Marcadores")) },
            leadingIcon = { Icon(Icons.Filled.Bookmarks, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenToolWindow(DesktopToolType.BOOKMARKS)
            },
          )
          DropdownMenuItem(
            text = { Text(localizedUiText("Historial")) },
            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenToolWindow(DesktopToolType.HISTORY)
            },
          )
          DropdownMenuItem(
            text = { Text(localizedUiText("Descargas")) },
            leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenToolWindow(DesktopToolType.DOWNLOADS)
            },
          )
          DropdownMenuItem(
            text = { Text(localizedUiText("Dex Store")) },
            leadingIcon = { Icon(Icons.Filled.Storefront, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenToolWindow(DesktopToolType.STORE)
            },
          )
          DropdownMenuItem(
            text = { Text(localizedUiText("Configuración")) },
            leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onOpenToolWindow(DesktopToolType.SETTINGS)
            },
          )
          DropdownMenuItem(
            text = { Text(localizedUiText("Abrir en navegador móvil")) },
            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
            onClick = {
              showOverflowMenu = false
              onExitDesktopMode()
            },
          )
        }
      }
    }

    // Live Omnibox History & Bookmark Suggestions Strip
    AnimatedVisibility(visible = omniboxSuggestions.isNotEmpty()) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
          omniboxSuggestions.forEach { sug ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  addressInput = sug.url
                  focusManager.clearFocus()
                  onFocus()
                  onNavigate(sug.url)
                }
                .padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = if (sug.isBookmark) Icons.Filled.Star else Icons.Filled.History,
                contentDescription = null,
                tint = if (sug.isBookmark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = sug.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = UrlUtils.displayHost(sug.url),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
              )
            }
          }
        }
      }
    }

    // Computer-Style Bookmarks Bar
    AnimatedVisibility(visible = showBookmarksBar && (bookmarks.isNotEmpty() || favorites.isNotEmpty())) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(32.dp)
          .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f))
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable {
              onFocus()
              onOpenToolWindow(DesktopToolType.BOOKMARKS)
            },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Bookmarks,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = localizedUiText("Marcadores"),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }

        val quickLinks = remember(bookmarks, favorites) {
          if (bookmarks.isNotEmpty()) {
            bookmarks.take(14).map { it.title.ifBlank { UrlUtils.displayHost(it.url) } to it.url }
          } else {
            favorites.take(10).map { it.title to it.url }
          }
        }
        quickLinks.forEach { (bmTitle, bmUrl) ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                onFocus()
                focusManager.clearFocus()
                onNavigate(bmUrl)
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = bmTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 128.dp),
              )
            }
          }
        }
      }
    }

    // Inline Desktop Find-In-Page Bar (Ctrl+F)
    AnimatedVisibility(visible = showFindBar && !tab.isHomePage) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.FindInPage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          BasicTextField(
            value = findQuery,
            onValueChange = { next ->
              findQuery = next
              runFind(next, 0)
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { runFind(findQuery, 0) }),
            modifier = Modifier
              .weight(1f)
              .focusRequester(findFocusRequester)
              .testTag("desktop_find_in_page_input"),
            decorationBox = { inner ->
              if (findQuery.isEmpty()) {
                Text(
                  text = localizedUiText("Buscar en esta página…"),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              inner()
            },
          )
          if (findQuery.isNotEmpty()) {
            Text(
              text = "$findCurrentMatch/$findTotalMatches",
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 4.dp),
            )
          }
          DesktopTitleButton(
            icon = Icons.Filled.KeyboardArrowUp,
            contentDescription = localizedUiText("Anterior"),
            enabled = findQuery.isNotBlank(),
            onClick = { runFind(findQuery, GeckoSession.FINDER_FIND_BACKWARDS) },
          )
          DesktopTitleButton(
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescription = localizedUiText("Siguiente"),
            enabled = findQuery.isNotBlank(),
            onClick = { runFind(findQuery, 0) },
          )
          DesktopTitleButton(
            icon = Icons.Filled.Close,
            contentDescription = localizedUiText("Cerrar búsqueda"),
            onClick = { showFindBar = false },
          )
        }
      }
    }

    // Inline progress indicator along bottom edge of toolbar
    AnimatedVisibility(visible = tab.isLoading) {
      LinearProgressIndicator(
        progress = { (tab.progress / 100f).coerceIn(0.05f, 1f) },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp),
      )
    }
    if (!tab.isLoading) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
    }

    // Load Error Banner
    val loadError = tab.loadError
    AnimatedVisibility(visible = !loadError.isNullOrBlank() && !tab.isHomePage) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = localizedUiText(loadError.orEmpty()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = { session?.reload() }) {
            Text(
              text = localizedUiText("Reintentar"),
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }
    }

    // 3. Body: Sleek Material You Desktop Start Page or GeckoView
    if (tab.isHomePage || session == null) {
      DesktopStartPage(
        query = addressInput,
        onQueryChange = { addressInput = it },
        onSubmitQuery = { q ->
          if (q.isNotBlank()) {
            onFocus()
            focusManager.clearFocus()
            onNavigate(q)
          }
        },
        customGreeting = customGreeting,
        favorites = favorites,
        bookmarks = bookmarks,
        history = history,
        canReopenClosedTab = canReopenClosedTab,
        onReopenClosedTab = onReopenClosedTab,
        installedWebApps = installedWebApps,
        webAppIcons = webAppIcons,
        onOpenToolWindow = {
          onFocus()
          onOpenToolWindow(it)
        },
        onOpenWebAppWindow = {
          onFocus()
          onOpenWebAppWindow(it)
        },
        modifier = Modifier.weight(1f),
      )
    } else {
      BrowserHostView(
        session = session,
        useTextureView = true,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      )
    }
  }
}

@Composable
internal fun DesktopWebAppWindowBody(
  app: InstalledWebApp,
  session: GeckoSession,
  navState: WebAppNavState,
  onFocus: () -> Unit,
  onOpenInBrowserTab: (String) -> Unit,
) {
  val context = LocalContext.current
  val currentUrl = navState.url.ifBlank { app.url }
  val host = remember(currentUrl) { UrlUtils.displayHost(currentUrl).ifBlank { app.title } }
  val isHttps = currentUrl.startsWith("https://", ignoreCase = true)

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(38.dp)
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = localizedUiText("Atrás"),
        enabled = navState.canGoBack,
        onClick = { onFocus(); session.goBack() },
      )
      DesktopTitleButton(
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = localizedUiText("Adelante"),
        enabled = navState.canGoForward,
        onClick = { onFocus(); session.goForward() },
      )
      DesktopTitleButton(
        icon = if (navState.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
        contentDescription = if (navState.isLoading) localizedUiText("Detener") else localizedUiText("Recargar"),
        onClick = {
          onFocus()
          if (navState.isLoading) session.stop() else session.reload()
        },
      )
      DesktopTitleButton(
        icon = Icons.Filled.Home,
        contentDescription = localizedUiText("Inicio de la app"),
        onClick = {
          onFocus()
          session.loadUri(app.url)
        },
      )

      Spacer(Modifier.width(4.dp))

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier
          .weight(1f)
          .height(28.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable {
            onFocus()
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("url", currentUrl))
          },
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (isHttps) Icons.Filled.Lock else Icons.Filled.Public,
            contentDescription = null,
            tint = if (isHttps) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = host,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = localizedUiText("Copiar enlace"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(12.dp),
          )
        }
      }

      Spacer(Modifier.width(2.dp))

      DesktopTitleButton(
        icon = Icons.Filled.OpenInNew,
        contentDescription = localizedUiText("Abrir en pestaña del navegador"),
        tint = MaterialTheme.colorScheme.primary,
        onClick = {
          onFocus()
          onOpenInBrowserTab(currentUrl)
        },
        modifier = Modifier.testTag("webapp_open_in_browser_${app.id}"),
      )
    }

    AnimatedVisibility(visible = navState.isLoading) {
      LinearProgressIndicator(
        progress = { (navState.progress / 100f).coerceIn(0.05f, 1f) },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp),
      )
    }
    if (!navState.isLoading) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
    }

    BrowserHostView(
      session = session,
      useTextureView = true,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesktopStartPage(
  query: String,
  onQueryChange: (String) -> Unit,
  onSubmitQuery: (String) -> Unit,
  customGreeting: String,
  favorites: List<FavoriteSite>,
  bookmarks: List<BookmarkEntity>,
  history: List<HistoryEntity>,
  canReopenClosedTab: Boolean,
  onReopenClosedTab: () -> Unit,
  installedWebApps: List<InstalledWebApp>,
  webAppIcons: Map<String, Bitmap>,
  onOpenToolWindow: (DesktopToolType) -> Unit,
  onOpenWebAppWindow: (InstalledWebApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgBrush = Brush.verticalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.surfaceContainerLow,
      MaterialTheme.colorScheme.surface,
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f),
    ),
  )
  val configLocales = androidx.compose.ui.platform.LocalConfiguration.current.locales
  val currentLocale = if (configLocales.isEmpty) Locale.getDefault() else configLocales[0] ?: Locale.getDefault()
  val formattedDate = remember(currentLocale) {
    val pattern = if (currentLocale.language == "en") "EEEE, MMMM d" else "EEEE d 'de' MMMM"
    SimpleDateFormat(pattern, currentLocale)
      .format(Date())
      .replaceFirstChar { it.uppercase() }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(bgBrush)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 24.dp, vertical = 22.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    Spacer(Modifier.height(4.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MaterialYouIconBadge(
        style = AppIconStyle.ORBIT,
        cornerRadius = 16.dp,
        modifier = Modifier.size(48.dp),
      )
      Column {
        Text(
          text = customGreeting.ifBlank { localizedUiText("Buscador de DexBrowser") },
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$formattedDate · ${localizedUiText("Busca páginas y conviértelas en apps")}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Pill Search Bar
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 4.dp,
      shadowElevation = 2.dp,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .height(48.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(start = 16.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
          keyboardActions = KeyboardActions(onGo = { onSubmitQuery(query) }),
          modifier = Modifier.weight(1f),
          decorationBox = { innerTextField ->
            if (query.isEmpty()) {
              Text(
                text = localizedUiText("Buscar páginas o escribir URL..."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            innerTextField()
          },
        )
        Surface(
          shape = CircleShape,
          color = if (query.isNotBlank()) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .clickable(enabled = query.isNotBlank()) { onSubmitQuery(query) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = localizedUiText("Ir"),
              tint = if (query.isNotBlank()) {
                MaterialTheme.colorScheme.onPrimary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
              },
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    // Quick Tools Row
    FlowRow(
      modifier = Modifier.widthIn(max = 640.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      DesktopStartQuickChip(
        label = "Dex Store",
        icon = Icons.Filled.Storefront,
        onClick = { onOpenToolWindow(DesktopToolType.STORE) },
      )
      DesktopStartQuickChip(
        label = localizedUiText("Marcadores"),
        icon = Icons.Filled.Bookmarks,
        onClick = { onOpenToolWindow(DesktopToolType.BOOKMARKS) },
      )
      DesktopStartQuickChip(
        label = localizedUiText("Historial"),
        icon = Icons.Filled.History,
        onClick = { onOpenToolWindow(DesktopToolType.HISTORY) },
      )
      DesktopStartQuickChip(
        label = localizedUiText("Configuración"),
        icon = Icons.Filled.Settings,
        onClick = { onOpenToolWindow(DesktopToolType.SETTINGS) },
      )
      if (canReopenClosedTab) {
        DesktopStartQuickChip(
          label = localizedUiText("Reabrir última pestaña cerrada"),
          icon = Icons.Filled.History,
          onClick = onReopenClosedTab,
        )
      }
    }

    // Continue Where You Left Off (Recent History)
    val recentVisits = remember(history) {
      history.distinctBy { it.url }.take(4)
    }
    if (recentVisits.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = localizedUiText("Continuar donde lo dejaste"),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = localizedUiText("Ver todo"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onOpenToolWindow(DesktopToolType.HISTORY) }
              .padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          recentVisits.forEach { visit ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
              modifier = Modifier
                .widthIn(min = 160.dp, max = 290.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSubmitQuery(visit.url) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(15.dp),
                )
                Column {
                  Text(
                    text = visit.title.ifBlank { UrlUtils.displayHost(visit.url) },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = UrlUtils.displayHost(visit.url),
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

    // Quick Favorites Grid
    if (favorites.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = localizedUiText("Favoritos rápidos"),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          favorites.take(10).forEach { fav ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
              modifier = Modifier
                .width(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSubmitQuery(fav.url) },
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(34.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = fav.title.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
                Text(
                  text = fav.title,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }
    }

    // Recent Bookmarks Section
    if (bookmarks.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = localizedUiText("Marcadores guardados"),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          bookmarks.take(8).forEach { bm ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSubmitQuery(bm.url) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = bm.title.ifBlank { UrlUtils.displayHost(bm.url) },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.widthIn(max = 150.dp),
                )
              }
            }
          }
        }
      }
    }

    // Installed Web Apps Row
    if (installedWebApps.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = localizedUiText("Apps instaladas"),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          installedWebApps.take(8).forEach { app ->
            val bmp = webAppIcons[app.id]
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenWebAppWindow(app) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (bmp != null && !bmp.isRecycled) {
                  Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = app.title,
                    modifier = Modifier
                      .size(22.dp)
                      .clip(RoundedCornerShape(6.dp)),
                  )
                } else {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .size(22.dp)
                      .clip(RoundedCornerShape(6.dp))
                      .background(Color(app.colorHex)),
                  ) {
                    Text(
                      text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                    )
                  }
                }
                Text(
                  text = app.title,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun DesktopStartQuickChip(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
internal fun DesktopTitleButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  iconModifier: Modifier = Modifier,
  modifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(30.dp)
      .clip(CircleShape)
      .clickable(enabled = enabled, onClick = onClick),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (enabled) tint else tint.copy(alpha = 0.35f),
      modifier = iconModifier.size(16.dp),
    )
  }
}
