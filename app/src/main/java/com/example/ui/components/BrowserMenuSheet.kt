package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.data.MaterialYouSeed
import com.example.data.TabState
import com.example.data.ToolbarMode
import com.example.data.TranslationStatus
import com.example.data.WebThemeIntensity
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMenuSheet(
  activeTab: TabState,
  isBookmarked: Boolean,
  isFavorite: Boolean,
  isWebAppInstalled: Boolean,
  toolbarMode: ToolbarMode,
  materialYouSeed: MaterialYouSeed = MaterialYouSeed.SYSTEM,
  experimentalMaterialYouWeb: Boolean,
  webThemeIntensity: WebThemeIntensity = WebThemeIntensity.BALANCED,
  canReopenClosedTab: Boolean = false,
  immersiveMode: Boolean,
  translateLangLabel: String = "Español",
  isDesktopWorkspaceEnabled: Boolean = false,
  hasPipMedia: Boolean = false,
  onDismiss: () -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReload: () -> Unit,
  onHome: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleFavorite: () -> Unit,
  onTogglePinTab: () -> Unit = {},
  onToggleTabMute: () -> Unit = {},
  onTranslatePage: () -> Unit = {},
  onRestoreOriginalPage: () -> Unit = {},
  onEditSiteRules: () -> Unit = {},
  onToggleDesktopWorkspace: () -> Unit = {},
  onEnterPip: () -> Unit = {},
  onOpenThemeStudio: () -> Unit = {},
  onCopyLink: () -> Unit,
  onShare: () -> Unit,
  onOpenExternal: () -> Unit,
  onInstallWebApp: () -> Unit,
  onNewTab: () -> Unit,
  onNewPrivateTab: () -> Unit,
  onReopenClosedTab: () -> Unit = {},
  onOpenBitwardenVault: () -> Unit,
  onOpenExtensions: () -> Unit,
  onOpenBookmarks: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenDownloads: () -> Unit,
  onOpenFiles: () -> Unit = {},
  onOpenStore: () -> Unit = {},
  onOpenFindInPage: () -> Unit,
  onOpenInspector: () -> Unit,
  onZoomOut: () -> Unit,
  onResetZoom: () -> Unit,
  onZoomIn: () -> Unit,
  onToggleDesktopMode: () -> Unit,
  onToggleImmersiveMode: () -> Unit,
  onToggleExperimentalMaterialYouWeb: () -> Unit,
  onSelectWebThemeIntensity: (WebThemeIntensity) -> Unit = {},
  onSelectMaterialYouSeed: (MaterialYouSeed) -> Unit = {},
  onOpenSecurity: () -> Unit,
  onSelectToolbarMode: (ToolbarMode) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isWebPage = activeTab.url.startsWith("https://", ignoreCase = true) ||
    activeTab.url.startsWith("http://", ignoreCase = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .animateContentSize(
          animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow,
          ),
        )
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(bottom = 16.dp),
    ) {
      // Quick icon actions strip
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(onClick = { onBack(); onDismiss() }, enabled = activeTab.canGoBack && !activeTab.isHomePage) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Atrás"))
          }
          IconButton(onClick = { onForward(); onDismiss() }, enabled = activeTab.canGoForward && !activeTab.isHomePage) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = com.example.ui.localizedUiText("Adelante"))
          }
          IconButton(onClick = { onReload(); onDismiss() }, enabled = !activeTab.isHomePage) {
            Icon(Icons.Filled.Refresh, contentDescription = com.example.ui.localizedUiText("Recargar"))
          }
          IconButton(onClick = { onHome(); onDismiss() }) {
            Icon(Icons.Filled.Home, contentDescription = com.example.ui.localizedUiText("Inicio"))
          }
          IconButton(onClick = { onToggleBookmark(); onDismiss() }, enabled = !activeTab.isHomePage) {
            Icon(
              imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = com.example.ui.localizedUiText(if (isBookmarked) "Quitar marcador" else "Guardar marcador"),
              tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(onClick = { onCopyLink(); onDismiss() }, enabled = !activeTab.isHomePage) {
            Icon(Icons.Filled.ContentCopy, contentDescription = com.example.ui.localizedUiText("Copiar enlace"))
          }
          IconButton(onClick = { onShare(); onDismiss() }, enabled = !activeTab.isHomePage) {
            Icon(Icons.Filled.Share, contentDescription = com.example.ui.localizedUiText("Compartir"))
          }
        }
      }

      // Quick toolbar mode selector
      Text(
        text = com.example.ui.localizedUiText("Disposición de barra"),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ToolbarMode.entries.forEach { mode ->
          val shortLabel = when (mode) {
            ToolbarMode.COMPACT_TOP -> "Compacto"
            ToolbarMode.LEFT_RAIL -> "Lateral"
            ToolbarMode.QUICK_ACCESS -> "Rápido"
          }
          FilterChip(
            selected = toolbarMode == mode,
            onClick = { onSelectToolbarMode(mode) },
            label = { Text(com.example.ui.localizedUiText(shortLabel), style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("menu_mode_${mode.name.lowercase()}"),
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      // Core actions
      MenuItemRow(Icons.Filled.Add, "Nueva pestaña", onClick = onNewTab, testTag = "menu_new_tab")
      MenuItemRow(Icons.Filled.VisibilityOff, "Nueva pestaña privada", onClick = onNewPrivateTab, testTag = "menu_new_private_tab")
      if (canReopenClosedTab) {
        MenuItemRow(
          icon = Icons.AutoMirrored.Filled.Undo,
          label = "Reabrir pestaña cerrada",
          onClick = { onReopenClosedTab(); onDismiss() },
          testTag = "menu_reopen_closed_tab",
          highlight = true,
        )
      }

      MenuItemRow(
        icon = Icons.Filled.PushPin,
        label = if (activeTab.isPinned) "Desfijar pestaña actual" else "Fijar pestaña actual",
        onClick = { onTogglePinTab(); onDismiss() },
        testTag = "menu_pin_tab",
        highlight = activeTab.isPinned,
      )
      MenuItemRow(
        icon = Icons.Filled.WebAsset,
        label = if (isDesktopWorkspaceEnabled) "Salir de escritorio por ventanas" else "Modo escritorio por ventanas",
        onClick = { onToggleDesktopWorkspace(); onDismiss() },
        testTag = "menu_desktop_workspace",
        highlight = isDesktopWorkspaceEnabled,
      )

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      )

      // Bitwarden & Extensions highlighted
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp),
      ) {
        Column {
          MenuItemRow(
            icon = Icons.Filled.VpnKey,
            label = "Bóveda web Bitwarden",
            onClick = onOpenBitwardenVault,
            testTag = "menu_bitwarden_vault",
            highlight = false,
          )
          MenuItemRow(
            icon = Icons.Filled.Extension,
            label = "Administrar extensiones",
            onClick = onOpenExtensions,
            testTag = "menu_extensions",
            highlight = false,
          )
          if (!activeTab.isHomePage) {
            MenuItemRow(
              icon = Icons.Filled.Code,
              label = "Inspeccionar página",
              onClick = { onOpenInspector(); onDismiss() },
              testTag = "menu_inspector",
              highlight = true,
            )
          }
          if (isWebPage) {
            MenuItemRow(
              icon = Icons.Filled.AddToHomeScreen,
              label = if (isWebAppInstalled) "Abrir / editar como app" else "Instalar como app (sin PWA)",
              onClick = { onInstallWebApp() },
              testTag = "menu_install_webapp",
              highlight = true,
            )
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      MenuItemRow(Icons.Filled.Bookmarks, "Marcadores", onClick = onOpenBookmarks, testTag = "menu_bookmarks")
      MenuItemRow(Icons.Filled.History, "Historial", onClick = onOpenHistory, testTag = "menu_history")
      MenuItemRow(Icons.Filled.Download, "Descargas", onClick = onOpenDownloads, testTag = "menu_downloads")
      MenuItemRow(Icons.Filled.Folder, "Archivos", onClick = onOpenFiles, testTag = "menu_files")
      MenuItemRow(Icons.Filled.Storefront, "Dex Store (Apps y extensiones)", onClick = onOpenStore, testTag = "menu_dex_store")

      if (!activeTab.isHomePage) {
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 6.dp),
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
        MenuItemRow(Icons.Filled.FindInPage, "Buscar en la página", onClick = onOpenFindInPage, testTag = "menu_find_in_page")
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.ZoomIn,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.width(16.dp))
          Text(
            text = com.example.ui.localizedUiText("Zoom de página"),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onZoomOut,
            enabled = activeTab.zoomPercent > 50,
            modifier = Modifier.testTag("menu_zoom_out"),
          ) {
            Icon(Icons.Filled.Remove, contentDescription = com.example.ui.localizedUiText("Alejar zoom"))
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onResetZoom() }
              .padding(horizontal = 2.dp)
              .testTag("menu_zoom_reset"),
          ) {
            Text(
              text = com.example.ui.localizedUiText("${activeTab.zoomPercent}%"),
              style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
              color = if (activeTab.zoomPercent != 100) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurface
              },
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
          }
          IconButton(
            onClick = onZoomIn,
            enabled = activeTab.zoomPercent < 200,
            modifier = Modifier.testTag("menu_zoom_in"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = com.example.ui.localizedUiText("Acercar zoom"))
          }
        }
        MenuItemRow(
          icon = Icons.Filled.Shield,
          label = if (activeTab.trackersBlocked > 0) {
            "Seguridad y rastreo (${activeTab.trackersBlocked} bloqueados)"
          } else {
            "Seguridad del sitio"
          },
          onClick = { onOpenSecurity(); onDismiss() },
          testTag = "menu_security",
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleDesktopMode() }
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("menu_desktop_mode"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.DesktopWindows,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.width(16.dp))
          Text(
            text = com.example.ui.localizedUiText("Sitio de escritorio"),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
          )
          Switch(
            checked = activeTab.isDesktopMode,
            onCheckedChange = { onToggleDesktopMode() },
          )
        }
        if (isWebPage) {
          val isTranslated = activeTab.translationState.status == TranslationStatus.TRANSLATED
          val isTranslating = activeTab.translationState.status == TranslationStatus.TRANSLATING
          val localizedTargetLang = com.example.ui.localizedUiText(translateLangLabel)
          MenuItemRow(
            icon = Icons.Filled.Translate,
            label = when {
              isTranslating -> "Traduciendo página…"
              isTranslated -> "Restaurar idioma original"
              else -> "Traducir página a $localizedTargetLang"
            },
            onClick = {
              if (isTranslated) onRestoreOriginalPage() else onTranslatePage()
              onDismiss()
            },
            testTag = "menu_translate_page",
            highlight = isTranslated,
          )
          MenuItemRow(
            icon = if (activeTab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            label = if (activeTab.isMuted) "Activar audio de la pestaña" else "Silenciar audio de la pestaña",
            onClick = { onToggleTabMute(); onDismiss() },
            testTag = "menu_mute_tab",
            highlight = activeTab.isMuted,
          )
          if (hasPipMedia || activeTab.hasVideoPlaying) {
            MenuItemRow(
              icon = Icons.Filled.PictureInPictureAlt,
              label = "Ventana flotante (PiP)",
              onClick = { onEnterPip(); onDismiss() },
              testTag = "menu_pip_mode",
              highlight = true,
            )
          }
          MenuItemRow(
            icon = Icons.Filled.Tune,
            label = "Reglas y permisos de este sitio",
            onClick = { onEditSiteRules(); onDismiss() },
            testTag = "menu_site_rules",
          )
          MenuItemRow(
            icon = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
            label = if (isFavorite) "Quitar de favoritos de inicio" else "Agregar a favoritos de inicio",
            onClick = { onToggleFavorite(); onDismiss() },
            testTag = "menu_toggle_favorite",
            highlight = isFavorite,
          )
          MenuItemRow(
            icon = Icons.Filled.OpenInBrowser,
            label = "Abrir en otra app",
            onClick = { onOpenExternal(); onDismiss() },
            testTag = "menu_open_external",
          )
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onToggleImmersiveMode() }
          .padding(horizontal = 20.dp, vertical = 8.dp)
          .testTag("menu_immersive_mode"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Fullscreen,
          contentDescription = null,
          modifier = Modifier.size(22.dp),
          tint = if (immersiveMode) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = com.example.ui.localizedUiText("Pantalla completa"),
            style = MaterialTheme.typography.bodyLarge,
          )
          Text(
            text = com.example.ui.localizedUiText("Oculta las barras del sistema al leer"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
          checked = immersiveMode,
          onCheckedChange = { onToggleImmersiveMode() },
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onToggleExperimentalMaterialYouWeb() }
          .padding(horizontal = 20.dp, vertical = 8.dp)
          .testTag("menu_material_you_web"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Palette,
          contentDescription = null,
          modifier = Modifier.size(22.dp),
          tint = if (experimentalMaterialYouWeb) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = com.example.ui.localizedUiText("Material You en webs"),
            style = MaterialTheme.typography.bodyLarge,
          )
          Text(
            text = com.example.ui.localizedUiText("Motor v3 · armoniza webs respetando fotos y código"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
          checked = experimentalMaterialYouWeb,
          onCheckedChange = { onToggleExperimentalMaterialYouWeb() },
        )
      }
      AnimatedVisibility(
        visible = experimentalMaterialYouWeb,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column(modifier = Modifier.padding(bottom = 6.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 58.dp, end = 16.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WebThemeIntensity.entries.forEach { level ->
              FilterChip(
                selected = webThemeIntensity == level,
                onClick = { onSelectWebThemeIntensity(level) },
                label = { Text(com.example.ui.localizedUiText(level.label), style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.testTag("menu_web_intensity_${level.wireValue}"),
              )
            }
          }
          // Compact live Material You palette switcher right inside the browser menu
          val quickSeeds = remember {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
              MaterialYouSeed.entries
            } else {
              MaterialYouSeed.entries.filter { it != MaterialYouSeed.SYSTEM }
            }
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(start = 58.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            quickSeeds.forEach { seed ->
              val selected = materialYouSeed == seed
              val swatchColor = if (seed == MaterialYouSeed.SYSTEM) {
                MaterialTheme.colorScheme.primary
              } else {
                Color(seed.previewArgb)
              }
              val checkTint = if (swatchColor.luminance() > 0.52f) Color(0xFF1A1A1A) else Color.White
              val seedInteraction = rememberKomaInteraction()
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .komaBouncyScale(seedInteraction, pressedScale = 0.88f)
                  .size(30.dp)
                  .clip(CircleShape)
                  .background(swatchColor)
                  .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                  )
                  .clickable(
                    interactionSource = seedInteraction,
                    indication = LocalIndication.current,
                  ) { onSelectMaterialYouSeed(seed) }
                  .testTag("menu_seed_${seed.name.lowercase()}"),
              ) {
                androidx.compose.animation.AnimatedVisibility(
                  visible = selected,
                  enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
                  exit = scaleOut() + fadeOut(),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = com.example.ui.localizedUiText("${seed.label} activo"),
                    tint = checkTint,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
            }
          }
        }
      }

      MenuItemRow(
        icon = Icons.Filled.Palette,
        label = "Studio de paletas Material You (hasta 3)",
        onClick = { onOpenThemeStudio(); onDismiss() },
        testTag = "menu_theme_studio",
      )
      MenuItemRow(Icons.Filled.Settings, "Ajustes", onClick = onOpenSettings, testTag = "menu_settings")
    }
  }
}

@Composable
private fun MenuItemRow(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  highlight: Boolean = false,
) {
  val interaction = rememberKomaInteraction()
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .komaBouncyScale(interaction, pressedScale = 0.98f)
      .padding(horizontal = 8.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
      ) { onClick() }
      .padding(horizontal = 12.dp, vertical = 13.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      modifier = Modifier.size(22.dp),
      tint = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.width(16.dp))
    Text(
      text = com.example.ui.localizedUiText(label),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
