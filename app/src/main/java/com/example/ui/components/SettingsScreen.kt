package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.KomaMotion
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction
import com.example.data.AnimationSpeed
import com.example.data.AutoplayPolicy
import com.example.data.BackupStatusState
import com.example.data.BitwardenRegion
import com.example.data.BrowserSettings
import com.example.data.ClearDataOptions
import com.example.data.CornerStyle
import com.example.data.DesktopWallpaperPreset
import com.example.data.ExternalAppBehavior
import com.example.data.InstalledWebApp
import com.example.data.KomaSpace
import com.example.data.MaterialYouSeed
import com.example.data.SearchEnginePreset
import com.example.data.ThemeMode
import com.example.data.ToolbarMode
import com.example.data.TrackingLevel
import com.example.data.UiDensity
import com.example.data.WebThemeIntensity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsCategory(val label: String, val icon: ImageVector) {
  ALL("Todas", Icons.Filled.Tune),
  APPEARANCE("Apariencia", Icons.Filled.Palette),
  SPACES("Espacios", Icons.Filled.Workspaces),
  PRIVACY("Privacidad", Icons.Filled.Security),
  DESKTOP("Escritorio", Icons.Filled.DesktopWindows),
  NAVIGATION("Navegación", Icons.Filled.Public),
  APPS("Apps y ext.", Icons.Filled.Apps),
  BACKUP("Copia", Icons.Filled.CloudUpload),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  settings: BrowserSettings,
  activeExtensionsCount: Int,
  installedWebApps: List<InstalledWebApp>,
  webAppIcons: Map<String, Bitmap>,
  bookmarkCount: Int,
  tabCount: Int,
  favoriteCount: Int,
  recentSearchCount: Int,
  spaces: List<KomaSpace> = emptyList(),
  activeSpaceId: String = KomaSpace.DEFAULT_SPACE_ID,
  siteRuleCount: Int = 0,
  embeddedInWindow: Boolean = false,
  onToolbarModeChange: (ToolbarMode) -> Unit,
  onSearchEngineChange: (String, String?) -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  onAppLanguageChange: (String) -> Unit = {},
  onDynamicColorChange: (Boolean) -> Unit,
  onMaterialYouSeedChange: (MaterialYouSeed) -> Unit = {},
  onAmoledBlackChange: (Boolean) -> Unit = {},
  onWebThemeIntensityChange: (WebThemeIntensity) -> Unit = {},
  onOpenThemeStudio: () -> Unit = {},
  onSelectCustomPalette: (String?) -> Unit = {},
  onChameleonChange: (Boolean) -> Unit = {},
  onCornerStyleChange: (CornerStyle) -> Unit = {},
  onUiDensityChange: (UiDensity) -> Unit = {},
  onAnimationSpeedChange: (AnimationSpeed) -> Unit = {},
  onHapticChange: (Boolean) -> Unit = {},
  onCustomGreetingChange: (String) -> Unit = {},
  onShowFavoritesChange: (Boolean) -> Unit = {},
  onShowWebAppsChange: (Boolean) -> Unit = {},
  onShowShortcutsChange: (Boolean) -> Unit = {},
  onSwitchSpace: (String) -> Unit = {},
  onCreateSpace: (String, String, MaterialYouSeed, String?) -> Unit = { _, _, _, _ -> },
  onUpdateSpace: (String, String, String, MaterialYouSeed, String?) -> Unit = { _, _, _, _, _ -> },
  onDeleteSpace: (String) -> Unit = {},
  onTrackingLevelChange: (TrackingLevel) -> Unit,
  onSafeBrowsingChange: (Boolean) -> Unit,
  onHttpsOnlyChange: (Boolean) -> Unit,
  onDoNotTrackChange: (Boolean) -> Unit,
  onGlobalPrivacyControlChange: (Boolean) -> Unit = {},
  onBlockThirdPartyCookiesChange: (Boolean) -> Unit = {},
  onAutoClearCacheOnExitChange: (Boolean) -> Unit = {},
  onAutoClearCookiesOnExitChange: (Boolean) -> Unit = {},
  onAutoClearHistoryOnExitChange: (Boolean) -> Unit = {},
  onExternalAppBehaviorChange: (ExternalAppBehavior) -> Unit = {},
  onBlockExternalInDesktopChange: (Boolean) -> Unit = {},
  onOpenSiteRulesManager: () -> Unit = {},
  onBlockPrivateScreenshotsChange: (Boolean) -> Unit,
  onClosePrivateTabsOnExitChange: (Boolean) -> Unit,
  onJavaScriptChange: (Boolean) -> Unit,
  onBlockPopupsChange: (Boolean) -> Unit,
  onDefaultDesktopChange: (Boolean) -> Unit,
  onDesktopModeEnabledChange: (Boolean) -> Unit = {},
  onWallpaperChange: (DesktopWallpaperPreset) -> Unit = {},
  onCustomWallpaperSelected: (String?) -> Unit = {},
  onShowDexFilesToolChange: (Boolean) -> Unit = {},
  onRepeatOnboarding: () -> Unit = {},
  onRestoreTabsChange: (Boolean) -> Unit,
  onConfirmDownloadsChange: (Boolean) -> Unit,
  onWifiWarningChange: (Boolean) -> Unit = {},
  onMaxConcurrentDownloadsChange: (Int) -> Unit = {},
  onKeepScreenOnChange: (Boolean) -> Unit,
  onSaveRecentSearchesChange: (Boolean) -> Unit,
  onImmersiveModeChange: (Boolean) -> Unit,
  onHomePageUrlChange: (String) -> Unit,
  onBitwardenServerChange: (String) -> Unit,
  onTextZoomChange: (Int) -> Unit,
  onDefaultZoomChange: (Int) -> Unit,
  onForceEnableZoomChange: (Boolean) -> Unit = {},
  onPreferredTranslateLangChange: (String) -> Unit = {},
  onAutoplayPolicyChange: (AutoplayPolicy) -> Unit = {},
  onAutoEnterPipChange: (Boolean) -> Unit = {},
  onExperimentalMaterialYouWebChange: (Boolean) -> Unit,
  onOpenExtensions: () -> Unit,
  onOpenBitwardenVault: () -> Unit,
  onInstallWebApp: () -> Unit,
  onLaunchWebApp: (InstalledWebApp) -> Unit,
  onEditWebApp: (InstalledWebApp) -> Unit,
  onRepinWebApp: (InstalledWebApp) -> Unit,
  onDeleteWebApp: (InstalledWebApp) -> Unit,
  backupStatus: BackupStatusState,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  onClearRecentSearches: () -> Unit,
  onClearSelectedData: (ClearDataOptions) -> Unit,
  onBack: () -> Unit,
) {
  if (!embeddedInWindow) {
    BackHandler { onBack() }
  }

  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(SettingsCategory.ALL) }
  var customBitwardenInput by remember(settings.bitwardenServerUrl) {
    mutableStateOf(settings.bitwardenServerUrl)
  }
  var customSearchInput by remember(settings.customSearchTemplate) {
    mutableStateOf(settings.customSearchTemplate)
  }
  var homePageInput by remember(settings.homePageUrl) {
    mutableStateOf(settings.homePageUrl)
  }
  var showClearDialog by remember { mutableStateOf(false) }

  val q = searchQuery.trim().lowercase()
  fun matchesCategory(cat: SettingsCategory): Boolean =
    q.isNotBlank() || selectedCategory == SettingsCategory.ALL || selectedCategory == cat

  fun matches(cat: SettingsCategory, vararg keywords: String): Boolean =
    matchesCategory(cat) && (q.isBlank() || keywords.any { it.lowercase().contains(q) })

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(com.example.ui.localizedUiText("Ajustes"), style = MaterialTheme.typography.titleLarge)
            Text(
              text = "${settings.activeSearchEngine().displayName} · ${com.example.ui.localizedUiText("ETP ${settings.trackingLevel.label}")} · ${installedWebApps.size} apps",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          if (!embeddedInWindow) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
            }
          }
        },
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWideDesktop = maxWidth >= 720.dp
      val containerMaxWidth = if (maxWidth >= 900.dp) 960.dp else 720.dp
      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
      ) {
        if (isWideDesktop) {
          // Two-pane Desktop Control Center Sidebar
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
              .width(232.dp)
              .fillMaxHeight(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(com.example.ui.localizedUiText("Buscar…"), style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (searchQuery.isNotBlank()) {
                  {
                    IconButton(onClick = { searchQuery = "" }) {
                      Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"), modifier = Modifier.size(16.dp))
                    }
                  }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                textStyle = MaterialTheme.typography.bodySmall,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_search_input"),
              )
              Spacer(Modifier.height(4.dp))
              SettingsCategory.entries.forEach { cat ->
                val selected = q.isBlank() && selectedCategory == cat
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                  } else {
                    Color.Transparent
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                      searchQuery = ""
                      selectedCategory = cat
                    }
                    .testTag("settings_sidebar_${cat.name.lowercase()}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = cat.icon,
                      contentDescription = null,
                      tint = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = com.example.ui.localizedUiText(cat.label),
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                      ),
                      color = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                      } else {
                        MaterialTheme.colorScheme.onSurface
                      },
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
          Box(
            modifier = Modifier
              .width(1.dp)
              .fillMaxHeight()
              .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
          )
        }

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .widthIn(max = containerMaxWidth),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Compact search bar + category chips for narrow screens only
          if (!isWideDesktop) {
            item(key = "settings_search") {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                  value = searchQuery,
                  onValueChange = { searchQuery = it },
                  placeholder = { Text(com.example.ui.localizedUiText("Buscar en ajustes…")) },
                  leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                  trailingIcon = if (searchQuery.isNotBlank()) {
                    {
                      IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"))
                      }
                    }
                  } else null,
                  singleLine = true,
                  shape = RoundedCornerShape(28.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_search_input"),
                )
                if (q.isBlank()) {
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SettingsCategory.entries) { cat ->
                      FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        leadingIcon = {
                          Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(com.example.ui.localizedUiText(cat.label)) },
                      )
                    }
                  }
                }
              }
            }
          }

      // 1. Appearance & Toolbar
      val showSecAppearance = matches(SettingsCategory.APPEARANCE, "apariencia", "tema", "oscuro", "claro", "material you", "barra", "compacto", "lateral", "color", "pantalla completa", "amoled", "negro", "paleta", "intensidad", "idioma", "language", "español", "english", "appearance", "theme", "dark", "light", "toolbar", "palette", "fullscreen")
      if (showSecAppearance) {
        item(key = "sec_appearance") {
          SettingsSectionCard(
            title = "Apariencia y diseño",
            icon = Icons.Filled.Palette,
          ) {
            MaterialYouPreviewCard(
              activeSeed = settings.materialYouSeed,
              amoledBlack = settings.amoledBlack,
              webThemeEnabled = settings.experimentalMaterialYouWeb,
              webIntensity = settings.webThemeIntensity,
              onOpenThemeStudio = onOpenThemeStudio,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = com.example.ui.localizedUiText("Entorno de escritorio Dex activo (optimizado para tablets en horizontal). La disposición móvil está oculta temporalmente."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
            Spacer(Modifier.height(12.dp))
            Text(
              text = com.example.ui.localizedUiText("Idioma de la app"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                "auto" to "Auto",
                "es" to "Español",
                "en" to "English",
              ).forEach { (code, label) ->
                FilterChip(
                  selected = settings.appLanguage == code,
                  onClick = { onAppLanguageChange(code) },
                  label = { Text(com.example.ui.localizedUiText(label)) },
                  modifier = Modifier.testTag("settings_language_$code"),
                )
              }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ThemeMode.entries.forEach { mode ->
                FilterChip(
                  selected = settings.themeMode == mode,
                  onClick = { onThemeModeChange(mode) },
                  label = { Text(com.example.ui.localizedUiText(mode.label)) },
                )
              }
            }
            AnimatedVisibility(
              visible = settings.themeMode != ThemeMode.LIGHT,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically(),
            ) {
              ToggleRow(
                title = "Negro puro (AMOLED)",
                subtitle = "Usa fondo negro #000000 en modo oscuro para mayor contraste",
                checked = settings.amoledBlack,
                onCheckedChange = onAmoledBlackChange,
              )
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = com.example.ui.localizedUiText("Paleta de color Material You"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            val availableSeeds = remember {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MaterialYouSeed.entries
              } else {
                MaterialYouSeed.entries.filter { it != MaterialYouSeed.SYSTEM }
              }
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              availableSeeds.forEach { seed ->
                val isSelected = if (seed == MaterialYouSeed.SYSTEM) {
                  settings.materialYouSeed == MaterialYouSeed.SYSTEM && settings.dynamicColor
                } else {
                  settings.materialYouSeed == seed
                }
                val swatchColor by animateColorAsState(
                  targetValue = if (seed == MaterialYouSeed.SYSTEM) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    Color(seed.previewArgb)
                  },
                  animationSpec = KomaMotion.ColorSpring,
                  label = "swatch_color",
                )
                val borderWidth by animateDpAsState(
                  targetValue = if (isSelected) 3.dp else 1.dp,
                  animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                  label = "swatch_border_width",
                )
                val borderColor by animateColorAsState(
                  targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onSurface
                  } else {
                    MaterialTheme.colorScheme.outlineVariant
                  },
                  animationSpec = KomaMotion.ColorSpring,
                  label = "swatch_border_color",
                )
                val checkTint = if (swatchColor.luminance() > 0.52f) {
                  Color(0xFF1A1A1A)
                } else {
                  Color.White
                }
                val swatchInteraction = rememberKomaInteraction()
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier
                    .komaBouncyScale(swatchInteraction, pressedScale = 0.90f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                      interactionSource = swatchInteraction,
                      indication = LocalIndication.current,
                    ) {
                      onMaterialYouSeedChange(seed)
                      if (seed == MaterialYouSeed.SYSTEM) {
                        onDynamicColorChange(true)
                      }
                    }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("settings_seed_${seed.name.lowercase()}"),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .size(44.dp)
                      .clip(CircleShape)
                      .background(swatchColor)
                      .border(borderWidth, borderColor, CircleShape),
                  ) {
                    androidx.compose.animation.AnimatedVisibility(
                      visible = isSelected,
                      enter = scaleIn(
                        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                      ) + fadeIn(),
                      exit = scaleOut() + fadeOut(),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = com.example.ui.localizedUiText("${seed.label} seleccionado"),
                        tint = checkTint,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = com.example.ui.localizedUiText(seed.label),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                  )
                }
              }
            }
            AnimatedVisibility(
              visible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.materialYouSeed == MaterialYouSeed.SYSTEM,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically(),
            ) {
              ToggleRow(
                title = "Color dinámico del sistema",
                subtitle = "Extrae tonos directamente de tu fondo de pantalla",
                checked = settings.dynamicColor,
                onCheckedChange = onDynamicColorChange,
              )
            }
            SettingsDivider()
            ToggleRow(
              title = "Material You en páginas web (Motor v3)",
              subtitle = "Sin destello blanco inicial, soporte Tailwind/OKLCH, Shadow DOM y contraste WCAG.",
              checked = settings.experimentalMaterialYouWeb,
              onCheckedChange = onExperimentalMaterialYouWebChange,
            )
            AnimatedVisibility(
              visible = settings.experimentalMaterialYouWeb,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically(),
            ) {
              Column(modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)) {
                Text(
                  text = com.example.ui.localizedUiText("Intensidad en sitios web"),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  WebThemeIntensity.entries.forEach { level ->
                    FilterChip(
                      selected = settings.webThemeIntensity == level,
                      onClick = { onWebThemeIntensityChange(level) },
                      label = { Text(com.example.ui.localizedUiText(level.label)) },
                      modifier = Modifier.testTag("settings_web_intensity_${level.wireValue}"),
                    )
                  }
                }
                AnimatedContent(
                  targetState = settings.webThemeIntensity,
                  transitionSpec = { fadeIn() togetherWith fadeOut() },
                  label = "intensity_desc",
                ) { intensity ->
                  Text(
                    text = com.example.ui.localizedUiText(
                      when (intensity) {
                        WebThemeIntensity.SUBTLE -> "Solo superficies neutras, variables CSS y contraste de texto."
                        WebThemeIntensity.BALANCED -> "Incluye barras translúcidas, pestañas activas, iconos SVG y botones."
                        WebThemeIntensity.FULL -> "Adapta botones principales CTA, tarjetas y tintes claros/oscuros al máximo."
                      },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
            ToggleRow(
              title = "Pantalla completa inmersiva",
              subtitle = "Oculta las barras del sistema al navegar",
              checked = settings.immersiveMode,
              onCheckedChange = onImmersiveModeChange,
            )
          }
        }
      }

      val showSecStudio = matches(SettingsCategory.APPEARANCE, "studio", "paleta", "personalización", "camaleon", "camaleón", "esquinas", "densidad", "animaciones", "haptica", "háptica", "saludo", "inicio", "palette", "customization", "chameleon", "corners", "density", "animations", "haptic", "home")
      if (showSecStudio) {
        item(key = "sec_studio") {
          AdvancedCustomizationSettingsCard(
            settings = settings,
            onOpenThemeStudio = onOpenThemeStudio,
            onSelectCustomPalette = onSelectCustomPalette,
            onChameleonChange = onChameleonChange,
            onCornerStyleChange = onCornerStyleChange,
            onUiDensityChange = onUiDensityChange,
            onAnimationSpeedChange = onAnimationSpeedChange,
            onHapticChange = onHapticChange,
            onCustomGreetingChange = onCustomGreetingChange,
            onShowFavoritesChange = onShowFavoritesChange,
            onShowWebAppsChange = onShowWebAppsChange,
            onShowShortcutsChange = onShowShortcutsChange,
          )
        }
      }

      val showSecSpaces = matches(SettingsCategory.SPACES, "espacios", "espacio", "trabajo", "estudio", "personal", "contexto", "workspace", "spaces", "space", "work")
      if (showSecSpaces) {
        item(key = "sec_spaces") {
          SpacesSettingsCard(
            spaces = spaces,
            activeSpaceId = activeSpaceId,
            customPalettes = settings.customPalettes,
            onSwitchSpace = onSwitchSpace,
            onCreateSpace = onCreateSpace,
            onUpdateSpace = onUpdateSpace,
            onDeleteSpace = onDeleteSpace,
          )
        }
      }

      // 2. Dex Desktop Shortcuts (replaces standalone PWA launcher for now)
      val showSecWebApps = matches(SettingsCategory.APPS, "apps", "app", "dex", "store", "instalar", "web app", "acceso directo", "icono", "escritorio", "install", "shortcut", "desktop")
      if (showSecWebApps) {
        item(key = "sec_webapps") {
          SettingsSectionCard(
            title = "Accesos directos de Dex (${installedWebApps.size})",
            icon = Icons.Filled.AddToHomeScreen,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Las apps web se abren directamente en ventanas de DexBrowser y pueden fijarse al escritorio o a la barra de tareas. Las PWA independientes están ocultas temporalmente."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            if (installedWebApps.isEmpty()) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    Icons.Filled.AddToHomeScreen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Aún no tienes accesos directos. Abre Dex Store o pulsa «Instalar en Dex» desde cualquier ventana web."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                installedWebApps.forEach { app ->
                  val icon = webAppIcons[app.id]
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(16.dp))
                      .clickable { onLaunchWebApp(app) },
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      if (icon != null && !icon.isRecycled) {
                        Image(
                          bitmap = icon.asImageBitmap(),
                          contentDescription = app.title,
                          modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        )
                      } else {
                        Box(
                          modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(app.colorHex)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Text(
                            text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                          )
                        }
                      }
                      Spacer(Modifier.width(12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = app.title,
                          style = MaterialTheme.typography.bodyLarge,
                          fontWeight = FontWeight.Medium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = (runCatching { Uri.parse(app.url).host?.removePrefix("www.") }.getOrNull() ?: app.url) +
                            if (app.isFullscreen) com.example.ui.localizedUiText(" · Pantalla completa") else "",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      IconButton(onClick = { onRepinWebApp(app) }) {
                        Icon(Icons.Filled.PushPin, contentDescription = com.example.ui.localizedUiText("Fijar en inicio"), modifier = Modifier.size(18.dp))
                      }
                      IconButton(onClick = { onEditWebApp(app) }) {
                        Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar"), modifier = Modifier.size(18.dp))
                      }
                      IconButton(onClick = { onDeleteWebApp(app) }) {
                        Icon(
                          Icons.Filled.DeleteOutline,
                          contentDescription = com.example.ui.localizedUiText("Eliminar"),
                          tint = MaterialTheme.colorScheme.error,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
              onClick = onInstallWebApp,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_install_webapp"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Añadir acceso directo a Dex"))
            }
          }
        }
      }

      // 3. Search & Home
      val showSecSearch = matches(SettingsCategory.NAVIGATION, "motor", "busqueda", "búsqueda", "google", "duckduckgo", "brave", "inicio", "busquedas recientes", "portada", "search", "engine", "home")
      if (showSecSearch) {
        item(key = "sec_search") {
          SettingsSectionCard(
            title = "Buscador y página de inicio",
            icon = Icons.Filled.Search,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SearchEnginePreset.entries.forEach { preset ->
                  FilterChip(
                    selected = settings.searchEngineId == preset.id,
                    onClick = { onSearchEngineChange(preset.id, null) },
                    label = { Text(preset.displayName, style = MaterialTheme.typography.labelMedium) },
                  )
                }
              }
              if (settings.searchEngineId == SearchEnginePreset.CUSTOM.id) {
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                  value = customSearchInput,
                  onValueChange = { customSearchInput = it },
                  label = { Text(com.example.ui.localizedUiText("Plantilla (usa %s para la consulta)")) },
                  singleLine = true,
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                  onClick = { onSearchEngineChange(SearchEnginePreset.CUSTOM.id, customSearchInput) },
                ) {
                  Text(com.example.ui.localizedUiText("Aplicar motor personalizado"))
                }
              }
            }
            SettingsDivider()
            ToggleRow(
              title = "Recordar búsquedas recientes",
              subtitle = "Muestra tus últimas consultas en el buscador ($recentSearchCount guardadas)",
              checked = settings.saveRecentSearches,
              onCheckedChange = onSaveRecentSearchesChange,
            )
            if (recentSearchCount > 0) {
              TextButton(onClick = onClearRecentSearches) {
                Text(com.example.ui.localizedUiText("Limpiar búsquedas recientes"))
              }
            }
            SettingsDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = homePageInput,
                onValueChange = { homePageInput = it },
                label = { Text(com.example.ui.localizedUiText("Página de inicio (vacío = Nueva pestaña)")) },
                leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(6.dp))
              TextButton(onClick = { onHomePageUrlChange(homePageInput) }) {
                Text(com.example.ui.localizedUiText("Guardar"))
              }
            }
          }
        }
      }

      // 4. Privacy & Security
      val showSecPrivacy = matches(SettingsCategory.PRIVACY, "privacidad", "seguridad", "etp", "https", "rastrear", "dnt", "capturas", "privadas", "phishing", "navegación segura", "borrar", "cookies", "privacy", "security", "trackers", "screenshots", "safe browsing", "clear")
      if (showSecPrivacy) {
        item(key = "sec_privacy") {
          SettingsSectionCard(
            title = "Privacidad y seguridad",
            icon = Icons.Filled.Security,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Protección contra rastreo (ETP)"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TrackingLevel.entries.forEach { level ->
                FilterChip(
                  selected = settings.trackingLevel == level,
                  onClick = { onTrackingLevelChange(level) },
                  label = { Text("ETP ${com.example.ui.localizedUiText(level.label)}") },
                )
              }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow(
              title = "Navegación segura",
              subtitle = "Advierte sobre sitios maliciosos o de suplantación (phishing)",
              checked = settings.safeBrowsing,
              onCheckedChange = onSafeBrowsingChange,
            )
            ToggleRow(
              title = "Modo solo HTTPS",
              subtitle = "Prioriza conexiones cifradas siempre que sea posible",
              checked = settings.httpsOnly,
              onCheckedChange = onHttpsOnlyChange,
            )
            ToggleRow(
              title = "No rastrear (Do Not Track)",
              subtitle = "Envía solicitud de no seguimiento a los sitios web",
              checked = settings.doNotTrack,
              onCheckedChange = onDoNotTrackChange,
            )
            SettingsDivider()
            ToggleRow(
              title = "Bloquear capturas en modo privado",
              subtitle = "Oculta pestañas privadas en Recientes y capturas",
              checked = settings.blockPrivateScreenshots,
              onCheckedChange = onBlockPrivateScreenshotsChange,
            )
            ToggleRow(
              title = "Cerrar pestañas privadas al salir",
              subtitle = "Limpia la sesión privada automáticamente al cerrar DexBrowser",
              checked = settings.closePrivateTabsOnExit,
              onCheckedChange = onClosePrivateTabsOnExitChange,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showClearDialog = true }
                .testTag("settings_clear_data_button"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Filled.DeleteForever,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    com.example.ui.localizedUiText("Borrar datos de navegación…"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    com.example.ui.localizedUiText("Elige qué eliminar: caché, historial, búsquedas o cookies"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(
                  Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      val showSecExternalPrivacy = matches(SettingsCategory.PRIVACY, "gpc", "terceros", "play store", "apps externas", "aplicaciones externas", "bloquear", "enlaces", "limpiar al salir", "permisos", "reglas", "exclusiones", "escritorio", "dex", "third-party", "external apps", "block", "permissions", "rules", "clear on exit")
      if (showSecExternalPrivacy) {
        item(key = "sec_external_privacy") {
          ExternalAppsAndRulesSettingsCard(
            settings = settings,
            siteRuleCount = siteRuleCount,
            onGlobalPrivacyControlChange = onGlobalPrivacyControlChange,
            onBlockThirdPartyCookiesChange = onBlockThirdPartyCookiesChange,
            onAutoClearCacheOnExitChange = onAutoClearCacheOnExitChange,
            onAutoClearCookiesOnExitChange = onAutoClearCookiesOnExitChange,
            onAutoClearHistoryOnExitChange = onAutoClearHistoryOnExitChange,
            onExternalAppBehaviorChange = onExternalAppBehaviorChange,
            onBlockExternalInDesktopChange = onBlockExternalInDesktopChange,
            onOpenSiteRulesManager = onOpenSiteRulesManager,
          )
        }
      }

      val showSecDesktopDownloads = matches(SettingsCategory.DESKTOP, "escritorio", "dex", "fondo", "wallpaper", "archivos", "icono", "ícono", "logo", "guia", "guía", "onboarding", "ventanas", "descargas", "wifi", "simultaneas", "simultáneas", "zoom", "forzar", "apps externas", "aplicaciones externas", "play store", "bloquear", "desktop", "files", "icon", "guide", "windows", "downloads", "concurrent")
      if (showSecDesktopDownloads) {
        item(key = "sec_desktop_downloads") {
          DesktopAndDownloadsSettingsCard(
            settings = settings,
            onDesktopModeEnabledChange = onDesktopModeEnabledChange,
            onBlockExternalInDesktopChange = onBlockExternalInDesktopChange,
            onWallpaperChange = onWallpaperChange,
            onCustomWallpaperSelected = onCustomWallpaperSelected,
            onShowDexFilesToolChange = onShowDexFilesToolChange,
            onRepeatOnboarding = onRepeatOnboarding,
            onWifiWarningChange = onWifiWarningChange,
            onMaxConcurrentDownloadsChange = onMaxConcurrentDownloadsChange,
            onForceEnableZoomChange = onForceEnableZoomChange,
          )
        }
      }

      // 5. Navigation & Content
      val showSecNav = matches(SettingsCategory.NAVIGATION, "navegación", "navegacion", "javascript", "emergentes", "popups", "escritorio", "pestañas", "restaurar", "texto", "zoom", "pantalla encendida", "descargas", "confirmar", "browsing", "tabs", "restore", "screen on", "downloads")
      if (showSecNav) {
        item(key = "sec_nav") {
          SettingsSectionCard(
            title = "Navegación y contenido",
            icon = Icons.Filled.Settings,
          ) {
            ToggleRow(
              title = "Restaurar pestañas al iniciar",
              subtitle = "Conserva tus pestañas normales al volver a DexBrowser",
              checked = settings.restoreTabs,
              onCheckedChange = onRestoreTabsChange,
            )
            ToggleRow(
              title = "Preguntar antes de descargar",
              subtitle = "Muestra nombre, tamaño y origen antes de iniciar una descarga",
              checked = settings.confirmDownloads,
              onCheckedChange = onConfirmDownloadsChange,
            )
            ToggleRow(
              title = "Sitio de escritorio por defecto",
              subtitle = "Abre pestañas nuevas en versión de escritorio",
              checked = settings.defaultDesktopMode,
              onCheckedChange = onDefaultDesktopChange,
            )
            ToggleRow(
              title = "Mantener pantalla encendida",
              subtitle = "Evita que el teléfono se apague mientras lees o ves vídeos",
              checked = settings.keepScreenOn,
              onCheckedChange = onKeepScreenOnChange,
            )
            SettingsDivider()
            ToggleRow(
              title = "JavaScript habilitado",
              subtitle = "Necesario para la mayoría de sitios modernos y Bitwarden",
              checked = settings.javaScriptEnabled,
              onCheckedChange = onJavaScriptChange,
            )
            ToggleRow(
              title = "Bloquear ventanas emergentes",
              subtitle = "Evita aperturas intrusivas sin permiso",
              checked = settings.blockPopups,
              onCheckedChange = onBlockPopupsChange,
            )
            SettingsDivider()
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = com.example.ui.localizedUiText("Tamaño de texto (${settings.textZoomPercent}%)"),
                style = MaterialTheme.typography.bodyLarge,
              )
              if (settings.textZoomPercent != 100) {
                TextButton(onClick = { onTextZoomChange(100) }) {
                  Text(com.example.ui.localizedUiText("Restablecer"))
                }
              }
            }
            Slider(
              value = settings.textZoomPercent.toFloat(),
              onValueChange = { onTextZoomChange(it.toInt()) },
              valueRange = 75f..175f,
              steps = 9,
            )
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHighest,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = com.example.ui.localizedUiText("Vista previa: así se verá el texto en tus páginas web."),
                fontSize = (14f * (settings.textZoomPercent / 100f)).sp,
                lineHeight = (20f * (settings.textZoomPercent / 100f)).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
            SettingsDivider()
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = com.example.ui.localizedUiText("Zoom por defecto en páginas (${settings.defaultZoomPercent}%)"),
                style = MaterialTheme.typography.bodyLarge,
              )
              if (settings.defaultZoomPercent != 100) {
                TextButton(onClick = { onDefaultZoomChange(100) }) {
                  Text(com.example.ui.localizedUiText("Restablecer"))
                }
              }
            }
            Slider(
              value = settings.defaultZoomPercent.toFloat(),
              onValueChange = { onDefaultZoomChange(it.toInt()) },
              valueRange = 50f..200f,
              steps = 14,
            )
            Text(
              text = com.example.ui.localizedUiText("Las nuevas pestañas se abrirán automáticamente con este nivel de zoom."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      val showSecTranslationMedia = matches(SettingsCategory.NAVIGATION, "traduccion", "traducción", "idioma", "autoplay", "reproduccion", "reproducción", "pip", "picture-in-picture", "video", "vídeo", "translation", "language", "playback", "media")
      if (showSecTranslationMedia) {
        item(key = "sec_translation_media") {
          TranslationAndMediaSettingsCard(
            settings = settings,
            onPreferredTranslateLangChange = onPreferredTranslateLangChange,
            onAutoplayPolicyChange = onAutoplayPolicyChange,
            onAutoEnterPipChange = onAutoEnterPipChange,
          )
        }
      }

      // 6. Extensions & Bitwarden
      val showSecBitwarden = matches(SettingsCategory.APPS, "extensiones", "bitwarden", "contraseñas", "boveda", "bóveda", "ublock", "servidor", "extensions", "passwords", "vault", "server")
      if (showSecBitwarden) {
        item(key = "sec_bitwarden") {
          SettingsSectionCard(
            title = "Extensiones y Bitwarden",
            icon = Icons.Filled.Extension,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenExtensions() },
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(com.example.ui.localizedUiText("Administrar extensiones"), style = MaterialTheme.typography.bodyLarge)
                  Text(
                    com.example.ui.localizedUiText("$activeExtensionsCount activas · compatible con archivos .xpi"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
              }
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = com.example.ui.localizedUiText("Servidor de Bitwarden"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BitwardenRegion.entries.forEach { region ->
                val selected = when (region) {
                  BitwardenRegion.US -> settings.bitwardenServerUrl == BitwardenRegion.US.url
                  BitwardenRegion.EU -> settings.bitwardenServerUrl == BitwardenRegion.EU.url
                  BitwardenRegion.CUSTOM -> settings.bitwardenServerUrl != BitwardenRegion.US.url &&
                    settings.bitwardenServerUrl != BitwardenRegion.EU.url
                }
                FilterChip(
                  selected = selected,
                  onClick = {
                    if (region.url.isNotBlank()) {
                      customBitwardenInput = region.url
                      onBitwardenServerChange(region.url)
                    }
                  },
                  label = { Text(region.label, style = MaterialTheme.typography.labelMedium) },
                )
              }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = customBitwardenInput,
                onValueChange = { customBitwardenInput = it },
                label = { Text(com.example.ui.localizedUiText("URL del servidor Bitwarden")) },
                leadingIcon = { Icon(Icons.Filled.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(6.dp))
              TextButton(onClick = { onBitwardenServerChange(customBitwardenInput) }) {
                Text(com.example.ui.localizedUiText("Guardar"))
              }
            }
            TextButton(onClick = onOpenBitwardenVault) {
              Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Abrir bóveda web"))
            }
          }
        }
      }

      // 7. Local Backup & Restore
      val showSecBackup = matches(SettingsCategory.BACKUP, "copia", "backup", "respaldo", "restaurar", "guardar", "desinstalar", "datos locales", "restore", "save", "local data")
      if (showSecBackup) {
        item(key = "sec_backup") {
          SettingsSectionCard(
            title = "Copia y datos locales",
            icon = Icons.Filled.Storage,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Al desinstalar, Android puede conservar tus datos de DexBrowser (incluyendo extensiones y sesiones). Además se guarda una copia automática en Descargas/DexBrowser/dexbrowser_backup.json."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val lastTs = backupStatus.lastBackupMillis
            if (lastTs != null) {
              val formatted = remember(lastTs) {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(lastTs))
              }
              Spacer(Modifier.height(8.dp))
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                  Text(
                    text = com.example.ui.localizedUiText("Última copia: $formatted"),
                    style = MaterialTheme.typography.labelMedium,
                  )
                  val details = buildList {
                    if (backupStatus.bookmarkCount > 0) add("${backupStatus.bookmarkCount} marcadores")
                    if (backupStatus.tabCount > 0) add("${backupStatus.tabCount} pestañas")
                    if (installedWebApps.isNotEmpty()) add("${installedWebApps.size} apps web")
                    if (backupStatus.savedToDownloads) add("en Descargas/Koma")
                  }
                  if (details.isNotEmpty()) {
                    Text(
                      text = details.joinToString(" · "),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              FilledTonalButton(
                onClick = onExportBackup,
                modifier = Modifier
                  .weight(1f)
                  .testTag("settings_export_backup"),
              ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Guardar copia"), maxLines = 1)
              }
              OutlinedButton(
                onClick = onImportBackup,
                modifier = Modifier
                  .weight(1f)
                  .testTag("settings_import_backup"),
              ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(com.example.ui.localizedUiText("Restaurar"), maxLines = 1)
              }
            }
          }
        }
      }

      // 8. About DexBrowser
      val showSecAbout = matches(SettingsCategory.BACKUP, "acerca", "version", "versión", "dexbrowser", "koma", "geckoview", "info", "about")
      if (showSecAbout) {
        item(key = "sec_about") {
          SettingsSectionCard(
            title = "Acerca de DexBrowser",
            icon = Icons.Filled.Info,
          ) {
            Text(
              text = com.example.ui.localizedUiText("DexBrowser 3.0 · Motor Mozilla GeckoView 144"),
              style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StatPill("$tabCount", "Pestañas", Modifier.weight(1f))
              StatPill("$bookmarkCount", "Marcadores", Modifier.weight(1f))
              StatPill("$favoriteCount", "Favoritos", Modifier.weight(1f))
              StatPill("${installedWebApps.size}", "Apps", Modifier.weight(1f))
            }
          }
        }
      }

      val hasAnyVisible = showSecAppearance || showSecStudio || showSecSpaces ||
        showSecWebApps || showSecSearch || showSecPrivacy || showSecExternalPrivacy ||
        showSecDesktopDownloads || showSecNav || showSecTranslationMedia ||
        showSecBitwarden || showSecBackup || showSecAbout

      if (q.isNotBlank() && !hasAnyVisible) {
        item(key = "settings_no_results") {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = com.example.ui.localizedUiText("Sin resultados para «$searchQuery»"),
                style = MaterialTheme.typography.titleSmall,
              )
              Spacer(Modifier.height(4.dp))
              TextButton(onClick = { searchQuery = "" }) {
                Text(com.example.ui.localizedUiText("Limpiar búsqueda"))
              }
            }
          }
        }
      }

      item(key = "bottom_spacer") {
        Spacer(Modifier.height(24.dp))
      }
      }
      }
    }
  }

  if (showClearDialog) {
    ClearDataDialog(
      onConfirm = { options ->
        onClearSelectedData(options)
        showClearDialog = false
      },
      onDismiss = { showClearDialog = false },
    )
  }
}

@Composable
private fun StatPill(value: String, label: String, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          fontFeatureSettings = "tnum",
        ),
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SettingsDivider() {
  HorizontalDivider(
    modifier = Modifier.padding(vertical = 6.dp),
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
  )
}

@Composable
private fun SettingsSectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(
        animationSpec = spring(
          dampingRatio = 0.82f,
          stiffness = Spring.StiffnessMediumLow,
        ),
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = com.example.ui.localizedUiText(title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun ToggleRow(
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
      .padding(vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(com.example.ui.localizedUiText(title), style = MaterialTheme.typography.bodyLarge)
      Text(
        com.example.ui.localizedUiText(subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.width(12.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun ToolbarModeMiniPreview(mode: ToolbarMode, active: Boolean) {
  val frameColor = MaterialTheme.colorScheme.surface
  val barColor by animateColorAsState(
    targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
    animationSpec = KomaMotion.ColorSpring,
    label = "mini_preview_bar",
  )
  Box(
    modifier = Modifier
      .width(64.dp)
      .height(48.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(frameColor)
      .padding(4.dp),
  ) {
    when (mode) {
      ToolbarMode.COMPACT_TOP -> {
        Box(Modifier.fillMaxWidth().height(10.dp).background(barColor, RoundedCornerShape(5.dp)))
      }
      ToolbarMode.LEFT_RAIL -> {
        Row(modifier = Modifier.fillMaxSize()) {
          Box(Modifier.width(11.dp).fillMaxHeight().background(barColor, RoundedCornerShape(4.dp)))
        }
      }
      ToolbarMode.QUICK_ACCESS -> {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.Bottom,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .background(barColor.copy(alpha = 0.55f), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              Modifier
                .width(16.dp)
                .height(8.dp)
                .background(barColor, RoundedCornerShape(3.dp)),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MaterialYouPreviewCard(
  activeSeed: MaterialYouSeed,
  amoledBlack: Boolean,
  webThemeEnabled: Boolean,
  webIntensity: WebThemeIntensity,
  onOpenThemeStudio: () -> Unit = {},
) {
  val cardSurface by animateColorAsState(
    targetValue = MaterialTheme.colorScheme.surface,
    animationSpec = KomaMotion.ColorSpring,
    label = "preview_surface",
  )
  val borderTint by animateColorAsState(
    targetValue = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    animationSpec = KomaMotion.ColorSpring,
    label = "preview_border",
  )
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardSurface,
    border = BorderStroke(1.dp, borderTint),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(
        animationSpec = spring(
          dampingRatio = 0.8f,
          stiffness = Spring.StiffnessMediumLow,
        ),
      ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = com.example.ui.localizedUiText("Vista previa en vivo"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          AnimatedContent(
            targetState = buildString {
              append(com.example.ui.localizedUiText(activeSeed.label))
              if (amoledBlack) append(" · AMOLED")
              if (webThemeEnabled) append(" · Web ${com.example.ui.localizedUiText(webIntensity.label)}")
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "preview_title",
          ) { titleText ->
            Text(
              text = titleText,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primaryContainer,
          ).forEach { dotColor ->
            Box(
              modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(dotColor),
            )
          }
        }
      }

      // Live Mini-Desktop Window Preview
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          // Mini floating window
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                  .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error.copy(alpha = 0.8f)))
                Spacer(Modifier.width(4.dp))
                Text(
                  text = com.example.ui.localizedUiText("Ventana de ejemplo"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  maxLines = 1,
                  modifier = Modifier.weight(1f),
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = if (webThemeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = if (webThemeEnabled) "Web ON" else "Web",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (webThemeEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                  )
                }
              }
              Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerHighest,
                  modifier = Modifier.weight(1f).height(20.dp),
                ) {
                  Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                    )
                  }
                }
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.height(20.dp),
                ) {
                  Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    Box(
                      modifier = Modifier
                        .width(20.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.onPrimary),
                    )
                  }
                }
              }
            }
          }
          // Mini taskbar bar
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().height(16.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(Modifier.size(16.dp, 8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.primary))
              Box(Modifier.size(26.dp, 8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.secondaryContainer))
              Box(Modifier.size(20.dp, 8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest))
              Spacer(Modifier.weight(1f))
              Box(Modifier.size(18.dp, 5.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)))
            }
          }
        }
      }

      FilledTonalButton(
        onClick = onOpenThemeStudio,
        modifier = Modifier.fillMaxWidth().testTag("settings_open_theme_studio_button"),
      ) {
        Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(com.example.ui.localizedUiText("Estudio Material You"))
      }
    }
  }
}
