package com.example

import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActiveScreen
import com.example.data.DesktopToolType
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionInstallStatus
import com.example.data.InspectorUiState
import com.example.data.MaterialYouSeed
import com.example.data.TabState
import com.example.data.ThemeMode
import com.example.data.ToolbarMode
import com.example.data.TranslateLanguageOption
import com.example.data.WorkspaceStore
import com.example.engine.AppIconManager
import com.example.engine.UrlUtils
import com.example.ui.BrowserViewModel
import com.example.ui.components.AmoInstallBanner
import com.example.ui.components.BitwardenAutofillBar
import com.example.ui.components.BookmarksScreen
import com.example.ui.components.BrowserHostView
import com.example.ui.components.BrowserMenuSheet
import com.example.ui.components.ChoicePromptDialog
import com.example.ui.components.CompactTopChrome
import com.example.ui.components.DesktopWorkspaceView
import com.example.ui.components.DexFilesView
import com.example.ui.components.DexOnboardingScreen
import com.example.ui.components.DexStoreView
import com.example.ui.components.DownloadConfirmDialog
import com.example.ui.components.DownloadsScreen
import com.example.ui.components.ExtensionFloatingMenuDialog
import com.example.ui.components.ExtensionInstallPromptDialog
import com.example.ui.components.ExtensionPopupSheet
import com.example.ui.components.ExtensionsScreen
import com.example.ui.components.ExternalAppConfirmDialog
import com.example.ui.components.FindInPageBar
import com.example.ui.components.HistoryScreen
import com.example.ui.components.InAppFilePickerSheet
import com.example.ui.components.InspectorPanel
import com.example.ui.components.InstallWebAppDialog
import com.example.ui.components.LeftRailChrome
import com.example.ui.components.LoadingProgressBar
import com.example.ui.components.NewTabPage
import com.example.ui.components.OmniboxOverlay
import com.example.ui.components.QuickAccessBottomChrome
import com.example.ui.components.QuickAccessCarouselTabs
import com.example.ui.components.SettingsScreen
import com.example.ui.components.SitePermissionsRuleDialog
import com.example.ui.components.SiteRulesManagerDialog
import com.example.ui.components.SiteSecurityDialog
import com.example.ui.components.TabsSwitcherScreen
import com.example.ui.components.ThemeStudioDialog
import com.example.ui.components.WebContextMenuDialog
import com.example.ui.components.WebPermissionRuntimeDialog
import com.example.ui.theme.KomaTheme
import org.json.JSONObject

class MainActivity : ComponentActivity() {

  private val viewModel: BrowserViewModel by viewModels()
  private var isInPipMode by mutableStateOf(false)

  override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(AppLocaleManager.wrap(newBase, AppLocaleManager.savedPreference(newBase)))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    handleIncomingIntent(intent)

    setContent {
      KomaAppRoot(
        viewModel = viewModel,
        isInPipMode = isInPipMode,
        onRequestPip = { enterPipMode() },
      )
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleIncomingIntent(intent)
  }

  override fun onUserLeaveHint() {
    super.onUserLeaveHint()
    if (!isFinishing && viewModel.settings.value.autoEnterPip && viewModel.hasPipEligibleMedia()) {
      enterPipMode()
    }
  }

  override fun onPictureInPictureModeChanged(
    isInPictureInPictureMode: Boolean,
    newConfig: Configuration,
  ) {
    super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
    isInPipMode = isInPictureInPictureMode
  }

  override fun onStop() {
    super.onStop()
    if (viewModel.settingsLoaded.value) {
      AppIconManager.syncLauncherIcon(this, viewModel.settings.value)
    }
  }

  override fun onDestroy() {
    if (isFinishing) {
      if (viewModel.settingsLoaded.value) {
        AppIconManager.syncLauncherIcon(this, viewModel.settings.value)
      }
      viewModel.runExitMaintenance()
    }
    super.onDestroy()
  }

  private fun enterPipMode() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val params = PictureInPictureParams.Builder()
        .setAspectRatio(Rational(16, 9))
        .build()
      runCatching { enterPictureInPictureMode(params) }
    }
  }

  private fun handleIncomingIntent(intent: Intent?) {
    if (intent?.action == Intent.ACTION_VIEW) {
      intent.dataString?.takeIf { it.isNotBlank() }?.let { url ->
        viewModel.openExternalUrl(url)
      }
    }
  }
}

@Composable
private fun KomaAppRoot(
  viewModel: BrowserViewModel,
  isInPipMode: Boolean,
  onRequestPip: () -> Unit,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val tabs by viewModel.tabs.collectAsStateWithLifecycle()
  val activeTabId by viewModel.activeTabId.collectAsStateWithLifecycle()
  val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
  val isOmniboxFocused by viewModel.isOmniboxFocused.collectAsStateWithLifecycle()
  val findState by viewModel.findState.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()
  val downloads by viewModel.downloads.collectAsStateWithLifecycle()
  val activeDownloadProgress by viewModel.activeDownloadProgress.collectAsStateWithLifecycle()
  val extensions by viewModel.extensions.collectAsStateWithLifecycle()
  val extensionIcons by viewModel.extensionIcons.collectAsStateWithLifecycle()
  val showMenuSheet by viewModel.showMenuSheet.collectAsStateWithLifecycle()
  val showExtensionsMenu by viewModel.showExtensionsMenu.collectAsStateWithLifecycle()
  val showSecurityDialog by viewModel.showSecurityDialog.collectAsStateWithLifecycle()
  val pendingPrompt by viewModel.pendingExtensionPrompt.collectAsStateWithLifecycle()
  val activePopup by viewModel.activeExtensionPopup.collectAsStateWithLifecycle()
  val inspectorState by viewModel.inspectorState.collectAsStateWithLifecycle()
  val tabThumbnails by viewModel.tabThumbnails.collectAsStateWithLifecycle()
  val tabFavicons by viewModel.tabFavicons.collectAsStateWithLifecycle()
  val pendingFileUpload by viewModel.pendingFileUpload.collectAsStateWithLifecycle()
  val pendingWebDialog by viewModel.pendingWebDialog.collectAsStateWithLifecycle()
  val pendingChoicePrompt by viewModel.pendingChoicePrompt.collectAsStateWithLifecycle()
  val pendingContextMenu by viewModel.pendingContextMenu.collectAsStateWithLifecycle()
  val loginFieldPrompt by viewModel.loginFieldPrompt.collectAsStateWithLifecycle()
  val backupStatus by viewModel.backupStatus.collectAsStateWithLifecycle()
  val tabGroups by viewModel.tabGroups.collectAsStateWithLifecycle()
  val spaces by viewModel.spaces.collectAsStateWithLifecycle()
  val favorites by viewModel.favorites.collectAsStateWithLifecycle()
  val dexStoreExtensionsOpenRequest by viewModel.dexStoreExtensionsOpenRequest.collectAsStateWithLifecycle()
  val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
  val installedWebApps by viewModel.installedWebApps.collectAsStateWithLifecycle()
  val webAppIcons by viewModel.webAppIcons.collectAsStateWithLifecycle()
  val webAppUrls by viewModel.webAppUrls.collectAsStateWithLifecycle()
  val siteRules by viewModel.siteRules.collectAsStateWithLifecycle()
  val desktopWindows by viewModel.desktopWindows.collectAsStateWithLifecycle()
  val desktopCount by viewModel.desktopCount.collectAsStateWithLifecycle()
  val activeDesktopIndex by viewModel.activeDesktopIndex.collectAsStateWithLifecycle()
  val pinnedDesktopAppIds by viewModel.pinnedDesktopAppIds.collectAsStateWithLifecycle()
  val pinnedTaskbarAppIds by viewModel.pinnedTaskbarAppIds.collectAsStateWithLifecycle()
  val desktopShortcutPositions by viewModel.desktopShortcutPositions.collectAsStateWithLifecycle()
  val pendingDownloadConfirm by viewModel.pendingDownloadConfirm.collectAsStateWithLifecycle()
  val pendingWebPermission by viewModel.pendingWebPermission.collectAsStateWithLifecycle()
  val pendingExternalApp by viewModel.pendingExternalApp.collectAsStateWithLifecycle()
  val editingSiteRuleHost by viewModel.editingSiteRuleHost.collectAsStateWithLifecycle()
  val showSiteRulesManager by viewModel.showSiteRulesManager.collectAsStateWithLifecycle()
  val showThemeStudio by viewModel.showThemeStudio.collectAsStateWithLifecycle()
  val installWebAppDraft by viewModel.installWebAppDraft.collectAsStateWithLifecycle()
  val canReopenClosedTab by viewModel.canReopenClosedTab.collectAsStateWithLifecycle()

  fun pulseHaptic() {
    if (settings.hapticFeedbackEnabled) {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  val activeTab = remember(tabs, activeTabId) {
    tabs.find { it.id == activeTabId } ?: tabs.firstOrNull() ?: TabState(id = "placeholder")
  }
  val activeSpace = remember(spaces, settings.activeSpaceId) {
    spaces.find { it.id == settings.activeSpaceId } ?: spaces.firstOrNull()
  }
  val isBookmarked = remember(bookmarks, activeTab.url) {
    activeTab.url.isNotBlank() && bookmarks.any { it.url == activeTab.url }
  }
  val isFavorite = remember(favorites, activeTab.url) {
    activeTab.url.isNotBlank() && favorites.any { it.url.equals(activeTab.url, ignoreCase = true) }
  }
  val isWebAppInstalled = remember(installedWebApps, activeTab.url) {
    activeTab.url.isNotBlank() && installedWebApps.any { it.url.equals(activeTab.url, ignoreCase = true) }
  }

  // Real Android Window flags for privacy screenshots, keep screen on, and immersive mode
  val activity = context as? ComponentActivity
  val shouldSecureWindow = settings.blockPrivateScreenshots &&
    activeTab.isPrivate &&
    activeScreen == ActiveScreen.Browser &&
    !settings.desktopModeEnabled
  val shouldImmersive = settings.immersiveMode &&
    activeScreen == ActiveScreen.Browser &&
    !isInPipMode
  LaunchedEffect(activity, shouldSecureWindow, settings.keepScreenOn, shouldImmersive) {
    val win = activity?.window ?: return@LaunchedEffect
    if (shouldSecureWindow) {
      win.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    } else {
      win.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
    if (settings.keepScreenOn) {
      win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      win.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    val controller = WindowCompat.getInsetsController(win, win.decorView)
    if (shouldImmersive) {
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
      controller.show(WindowInsetsCompat.Type.systemBars())
    }
  }
  val uBlockBadge = remember(extensions) {
    extensions.find { it.id == ExtensionCatalog.UBLOCK_ID }?.badgeText
  }
  val isBitwardenReady = remember(extensions) {
    extensions.any {
      it.id == ExtensionCatalog.BITWARDEN_ID &&
        it.installStatus == ExtensionInstallStatus.READY &&
        it.enabled
    }
  }
  val activeExtensionsCount = remember(extensions) {
    extensions.count { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
  }
  val sameModeCount = remember(tabs, activeTab.isPrivate, settings.activeSpaceId) {
    tabs.count {
      it.isPrivate == activeTab.isPrivate &&
        (it.isPrivate || it.spaceId == settings.activeSpaceId)
    }
  }

  val snackbarHostState = remember { SnackbarHostState() }

  // Local .xpi picker using Storage Access Framework (no storage permissions needed)
  val xpiPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      viewModel.installExtensionFromLocalUri(uri)
    }
  }

  // Zero-permission SAF launchers for local backup & HTML bookmarks export/import
  val backupExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportBackupToUri(uri)
    }
  }
  val backupImportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      viewModel.importBackupFromUri(uri)
    }
  }
  val bookmarksHtmlExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/html"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportBookmarksHtml(uri)
    }
  }
  val bookmarksHtmlImportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      viewModel.importBookmarksHtml(uri)
    }
  }

  // File/folder access prompts are requested contextually inside DexFilesView instead of on startup.

  LaunchedEffect(Unit) {
    viewModel.snackbars.collect { event ->
      val result = snackbarHostState.showSnackbar(
        message = event.message,
        actionLabel = event.actionLabel,
        duration = SnackbarDuration.Short,
      )
      if (result == SnackbarResult.ActionPerformed) {
        event.onUndo?.invoke()
      }
    }
  }

  BackHandler(enabled = false) {
    viewModel.handleBackPressed()
  }

  val systemDark = isSystemInDarkTheme()
  val isDarkPreview = when (settings.themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> systemDark
  }
  val effectiveCustomPalette = remember(activeSpace, settings.activeCustomPaletteId, settings.customPalettes) {
    val spacePalId = activeSpace?.customPaletteId
    if (spacePalId != null) {
      settings.customPalettes.find { it.id == spacePalId } ?: settings.resolveActiveCustomPalette()
    } else {
      settings.resolveActiveCustomPalette()
    }
  }
  val effectiveSeed = remember(activeSpace, settings.materialYouSeed) {
    val spaceSeed = activeSpace?.seed
    if (spaceSeed != null && spaceSeed != MaterialYouSeed.SYSTEM) spaceSeed else settings.materialYouSeed
  }
  val chameleonBrand = if (settings.chameleonMaterialYou &&
    !activeTab.isPrivate &&
    !activeTab.isHomePage &&
    activeScreen == ActiveScreen.Browser
  ) {
    activeTab.brandColorArgb
  } else {
    null
  }

  KomaTheme(
    themeMode = settings.themeMode,
    dynamicColor = settings.dynamicColor,
    materialYouSeed = effectiveSeed,
    customPalette = effectiveCustomPalette,
    chameleonBrandArgb = chameleonBrand,
    amoledBlack = settings.amoledBlack,
    cornerStyle = settings.cornerStyle,
    uiDensity = settings.uiDensity,
    animationSpeed = settings.animationSpeed,
    isPrivate = activeTab.isPrivate && activeScreen == ActiveScreen.Browser && !settings.desktopModeEnabled,
  ) {
    val colorScheme = MaterialTheme.colorScheme
    LaunchedEffect(settings.experimentalMaterialYouWeb, settings.webThemeIntensity, colorScheme) {
      val paletteJson = JSONObject()
        .put("intensity", settings.webThemeIntensity.wireValue)
        .put("isDark", colorScheme.surface.luminance() < 0.5f)
        .put("surface", colorScheme.surface.toCssHex())
        .put("surfaceDim", colorScheme.surfaceDim.toCssHex())
        .put("surfaceBright", colorScheme.surfaceBright.toCssHex())
        .put("surfaceContainerLowest", colorScheme.surfaceContainerLowest.toCssHex())
        .put("surfaceContainerLow", colorScheme.surfaceContainerLow.toCssHex())
        .put("surfaceContainer", colorScheme.surfaceContainer.toCssHex())
        .put("surfaceContainerHigh", colorScheme.surfaceContainerHigh.toCssHex())
        .put("surfaceContainerHighest", colorScheme.surfaceContainerHighest.toCssHex())
        .put("onSurface", colorScheme.onSurface.toCssHex())
        .put("onSurfaceVariant", colorScheme.onSurfaceVariant.toCssHex())
        .put("primary", colorScheme.primary.toCssHex())
        .put("onPrimary", colorScheme.onPrimary.toCssHex())
        .put("primaryContainer", colorScheme.primaryContainer.toCssHex())
        .put("onPrimaryContainer", colorScheme.onPrimaryContainer.toCssHex())
        .put("secondary", colorScheme.secondary.toCssHex())
        .put("onSecondary", colorScheme.onSecondary.toCssHex())
        .put("secondaryContainer", colorScheme.secondaryContainer.toCssHex())
        .put("onSecondaryContainer", colorScheme.onSecondaryContainer.toCssHex())
        .put("tertiary", colorScheme.tertiary.toCssHex())
        .put("onTertiary", colorScheme.onTertiary.toCssHex())
        .put("tertiaryContainer", colorScheme.tertiaryContainer.toCssHex())
        .put("onTertiaryContainer", colorScheme.onTertiaryContainer.toCssHex())
        .put("outline", colorScheme.outline.toCssHex())
        .put("outlineVariant", colorScheme.outlineVariant.toCssHex())
        .put("error", colorScheme.error.toCssHex())
        .put("errorContainer", colorScheme.errorContainer.toCssHex())
        .put("onErrorContainer", colorScheme.onErrorContainer.toCssHex())
      viewModel.syncMaterialYouWebPalette(settings.experimentalMaterialYouWeb, paletteJson)
    }

    val renderSettings: @Composable (Boolean) -> Unit = { embedded ->
      SettingsScreen(
        settings = settings,
        activeExtensionsCount = activeExtensionsCount,
        installedWebApps = installedWebApps,
        webAppIcons = webAppIcons,
        bookmarkCount = bookmarks.size,
        tabCount = tabs.size,
        favoriteCount = favorites.size,
        recentSearchCount = recentSearches.size,
        spaces = spaces,
        activeSpaceId = settings.activeSpaceId,
        siteRuleCount = siteRules.size,
        embeddedInWindow = embedded,
        onToolbarModeChange = { viewModel.updateToolbarMode(it) },
        onSearchEngineChange = { id, custom -> viewModel.updateSearchEngine(id, custom) },
        onThemeModeChange = { viewModel.updateThemeMode(it) },
        onDynamicColorChange = { viewModel.updateDynamicColor(it) },
        onMaterialYouSeedChange = { viewModel.updateMaterialYouSeed(it) },
        onAmoledBlackChange = { viewModel.updateAmoledBlack(it) },
        onWebThemeIntensityChange = { viewModel.updateWebThemeIntensity(it) },
        onOpenThemeStudio = { viewModel.setShowThemeStudio(true) },
        onSelectCustomPalette = { viewModel.selectCustomPalette(it) },
        onChameleonChange = { viewModel.updateChameleonMaterialYou(it) },
        onCornerStyleChange = { viewModel.updateCornerStyle(it) },
        onUiDensityChange = { viewModel.updateUiDensity(it) },
        onAnimationSpeedChange = { viewModel.updateAnimationSpeed(it) },
        onHapticChange = { viewModel.updateHapticFeedbackEnabled(it) },
        onCustomGreetingChange = { viewModel.updateCustomNewTabGreeting(it) },
        onShowFavoritesChange = { viewModel.updateShowNewTabFavorites(it) },
        onShowWebAppsChange = { viewModel.updateShowNewTabWebApps(it) },
        onShowShortcutsChange = { viewModel.updateShowNewTabShortcuts(it) },
        onSwitchSpace = { pulseHaptic(); viewModel.switchSpace(it) },
        onCreateSpace = { n, ik, s, cp -> viewModel.createSpace(n, ik, s, cp) },
        onUpdateSpace = { id, n, ik, s, cp -> viewModel.updateSpace(id, n, ik, s, cp) },
        onDeleteSpace = { viewModel.deleteSpace(it) },
        onTrackingLevelChange = { viewModel.updateTrackingLevel(it) },
        onSafeBrowsingChange = { viewModel.updateSafeBrowsing(it) },
        onHttpsOnlyChange = { viewModel.updateHttpsOnly(it) },
        onDoNotTrackChange = { viewModel.updateDoNotTrack(it) },
        onGlobalPrivacyControlChange = { viewModel.updateGlobalPrivacyControl(it) },
        onBlockThirdPartyCookiesChange = { viewModel.updateBlockThirdPartyCookies(it) },
        onAutoClearCacheOnExitChange = { viewModel.updateAutoClearCacheOnExit(it) },
        onAutoClearCookiesOnExitChange = { viewModel.updateAutoClearCookiesOnExit(it) },
        onAutoClearHistoryOnExitChange = { viewModel.updateAutoClearHistoryOnExit(it) },
        onExternalAppBehaviorChange = { viewModel.updateExternalAppBehavior(it) },
        onBlockExternalInDesktopChange = { viewModel.updateBlockExternalAppsInDesktopMode(it) },
        onOpenSiteRulesManager = { viewModel.openSiteRulesManager() },
        onBlockPrivateScreenshotsChange = { viewModel.updateBlockPrivateScreenshots(it) },
        onClosePrivateTabsOnExitChange = { viewModel.updateClosePrivateTabsOnExit(it) },
        onJavaScriptChange = { viewModel.updateJavaScriptEnabled(it) },
        onBlockPopupsChange = { viewModel.updateBlockPopups(it) },
        onDefaultDesktopChange = { viewModel.updateDefaultDesktopMode(it) },
        onDesktopModeEnabledChange = { pulseHaptic(); viewModel.setDesktopMode(it) },
        onWallpaperChange = { viewModel.updateDesktopWallpaper(it) },
        onCustomWallpaperSelected = { viewModel.updateCustomWallpaperUri(it) },
        onShowDexFilesToolChange = { viewModel.updateShowDexFilesTool(it) },
        onRepeatOnboarding = { viewModel.resetOnboarding() },
        onRestoreTabsChange = { viewModel.updateRestoreTabs(it) },
        onConfirmDownloadsChange = { viewModel.updateConfirmDownloads(it) },
        onWifiWarningChange = { viewModel.updateWifiOnlyDownloadWarning(it) },
        onMaxConcurrentDownloadsChange = { viewModel.updateMaxConcurrentDownloads(it) },
        onKeepScreenOnChange = { viewModel.updateKeepScreenOn(it) },
        onSaveRecentSearchesChange = { viewModel.updateSaveRecentSearches(it) },
        onImmersiveModeChange = { viewModel.updateImmersiveMode(it) },
        onHomePageUrlChange = { viewModel.updateHomePageUrl(it) },
        onBitwardenServerChange = { viewModel.updateBitwardenServer(it) },
        onTextZoomChange = { viewModel.updateTextZoom(it) },
        onDefaultZoomChange = { viewModel.updateDefaultZoomPercent(it) },
        onForceEnableZoomChange = { viewModel.updateForceEnableZoom(it) },
        onPreferredTranslateLangChange = { viewModel.updatePreferredTranslateLang(it) },
        onAutoplayPolicyChange = { viewModel.updateAutoplayPolicy(it) },
        onAutoEnterPipChange = { viewModel.updateAutoEnterPip(it) },
        onExperimentalMaterialYouWebChange = { viewModel.updateExperimentalMaterialYouWeb(it) },
        onOpenExtensions = {
          if (settings.desktopModeEnabled) viewModel.openToolInDesktop(DesktopToolType.EXTENSIONS)
          else viewModel.setActiveScreen(ActiveScreen.Extensions)
        },
        onOpenBitwardenVault = { viewModel.openBitwardenVault() },
        onInstallWebApp = { viewModel.openInstallWebAppDialogForCurrentTab() },
        onLaunchWebApp = {
          pulseHaptic()
          if (!settings.desktopModeEnabled) viewModel.setDesktopMode(true)
          viewModel.openWebAppInDesktop(it)
        },
        onEditWebApp = { viewModel.openInstallWebAppDialogForEdit(it) },
        onRepinWebApp = { viewModel.togglePinAppToDesktop(it.id) },
        onDeleteWebApp = { viewModel.removeInstalledWebApp(it) },
        backupStatus = backupStatus,
        onExportBackup = { backupExportLauncher.launch("koma_backup.json") },
        onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
        onClearRecentSearches = {
          viewModel.clearRecentSearches()
          viewModel.notifyMessage("Búsquedas recientes limpiadas")
        },
        onClearSelectedData = { viewModel.clearSelectedBrowsingData(it) },
        onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
      )
    }

    val renderBookmarks: @Composable (Boolean) -> Unit = { embedded ->
      BookmarksScreen(
        bookmarks = bookmarks,
        onOpenUrl = { url ->
          if (settings.desktopModeEnabled) {
            viewModel.createNewTab(url = url, isPrivate = false, focus = true)
            viewModel.currentTab()?.let { viewModel.openTabInDesktop(it.id) }
          } else {
            viewModel.navigateTo(url)
          }
        },
        onAdd = { t, u, f -> viewModel.addBookmark(t, u, f) },
        onEdit = { id, t, u, f -> viewModel.updateBookmark(id, t, u, f) },
        onDelete = { viewModel.deleteBookmark(it) },
        onImportHtml = { bookmarksHtmlImportLauncher.launch(arrayOf("text/html", "application/xhtml+xml", "*/*")) },
        onExportHtml = { bookmarksHtmlExportLauncher.launch("koma_marcadores.html") },
        onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
        embeddedInWindow = embedded,
      )
    }

    val renderHistory: @Composable (Boolean) -> Unit = { embedded ->
      HistoryScreen(
        history = history,
        onOpenUrl = { url ->
          if (settings.desktopModeEnabled) {
            viewModel.createNewTab(url = url, isPrivate = false, focus = true)
            viewModel.currentTab()?.let { viewModel.openTabInDesktop(it.id) }
          } else {
            viewModel.navigateTo(url)
          }
        },
        onDeleteItem = { viewModel.deleteHistoryItem(it) },
        onClearAll = { viewModel.clearAllHistory() },
        onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
        embeddedInWindow = embedded,
      )
    }

    val renderDownloads: @Composable (Boolean) -> Unit = { embedded ->
      DownloadsScreen(
        downloads = downloads,
        activeProgress = activeDownloadProgress,
        onPause = { viewModel.pauseDownload(it) },
        onResume = { viewModel.resumeDownload(it) },
        onCancel = { viewModel.cancelDownload(it) },
        onRetry = { viewModel.retryDownload(it) },
        onDelete = { viewModel.deleteDownload(it) },
        onClearAll = { viewModel.clearDownloads() },
        onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
        embeddedInWindow = embedded,
      )
    }

    val renderExtensions: @Composable (Boolean) -> Unit = { embedded ->
      ExtensionsScreen(
        installed = extensions,
        icons = extensionIcons,
        isUrlInstalled = { viewModel.isExtensionInstalled(it) },
        onInstallCatalogItem = { viewModel.installCatalogExtension(it) },
        onInstallFromUrl = { viewModel.installExtensionFromUrl(it) },
        onImportLocalXpi = {
          xpiPickerLauncher.launch(arrayOf("application/x-xpinstall", "application/octet-stream", "*/*"))
        },
        onRetryDefaults = { viewModel.retryDefaultExtensions() },
        onToggleEnabled = { ext, enabled -> viewModel.toggleExtensionEnabled(ext, enabled) },
        onTogglePrivate = { ext, allowed -> viewModel.toggleExtensionPrivate(ext, allowed) },
        onOpenPopup = { viewModel.openExtensionPopup(it) },
        onOpenAsPage = { viewModel.openExtensionAsPage(it) },
        onOpenOptions = { viewModel.openExtensionOptions(it) },
        onUninstall = { viewModel.uninstallExtension(it) },
        onOpenAmoStore = {
          viewModel.createNewTab(url = "https://addons.mozilla.org/es/firefox/", focus = true)
          if (settings.desktopModeEnabled) {
            viewModel.currentTab()?.let { viewModel.openTabInDesktop(it.id) }
          }
        },
        onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
        embeddedInWindow = embedded,
      )
    }

    Box(modifier = Modifier.fillMaxSize()) {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
      ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
          if (isInPipMode) {
            BrowserHostView(
              session = viewModel.activeSession(),
              onViewAttached = { viewModel.attachGeckoView(it) },
              onViewDetached = { viewModel.detachGeckoView(it) },
              modifier = Modifier.fillMaxSize(),
            )
          } else if (!settings.onboardingCompleted) {
            DexOnboardingScreen(
              currentSettings = settings,
              onComplete = { useDex, dyn, wp, engine, blockExt, language ->
                pulseHaptic()
                val languageChanged = settings.appLanguage != language
                AppLocaleManager.savePreference(context, language)
                viewModel.completeOnboarding(useDex, dyn, wp, engine, blockExt, language)
                if (languageChanged) activity?.recreate()
              },
            )
          } else if (settings.desktopModeEnabled) {
            DesktopWorkspaceView(
              windows = desktopWindows,
              tabs = tabs,
              installedWebApps = installedWebApps,
              webAppUrls = webAppUrls,
              webAppIcons = webAppIcons,
              spaces = spaces,
              activeSpaceId = settings.activeSpaceId,
              activeDownloads = activeDownloadProgress,
              settings = settings,
              sessionForTab = { viewModel.sessionForTab(it) },
              ensureWebAppSession = { viewModel.ensureWebAppSession(it) },
              onNavigateTab = { tabId, q -> viewModel.navigateTo(q, tabId) },
              onSelectSpace = { pulseHaptic(); viewModel.switchSpace(it) },
              onOpenTabWindow = { pulseHaptic(); viewModel.openTabInDesktop(it) },
              onNewTabAndOpenWindow = {
                pulseHaptic()
                viewModel.createNewTab(url = "", isPrivate = false, focus = true)
                viewModel.currentTab()?.let { viewModel.openTabInDesktop(it.id) }
              },
              onOpenWebAppWindow = { pulseHaptic(); viewModel.openWebAppInDesktop(it) },
              onOpenToolWindow = { pulseHaptic(); viewModel.openToolInDesktop(it) },
              onFocusWindow = { pulseHaptic(); viewModel.focusDesktopWindow(it) },
              onMinimizeWindow = { pulseHaptic(); viewModel.minimizeDesktopWindow(it) },
              onCloseWindow = { pulseHaptic(); viewModel.closeDesktopWindow(it) },
              onSnapWindow = { id, snap -> pulseHaptic(); viewModel.snapDesktopWindow(id, snap) },
              onMoveOrResizeWindow = { id, x, y, w, h -> viewModel.moveOrResizeDesktopWindow(id, x, y, w, h) },
              onExitDesktopMode = { pulseHaptic(); viewModel.setDesktopMode(false) },
              onToggleShowDesktop = { pulseHaptic(); viewModel.toggleShowDesktop() },
              desktopCount = desktopCount,
              activeDesktopIndex = activeDesktopIndex,
              onSelectDesktop = { idx -> pulseHaptic(); viewModel.setActiveDesktopIndex(idx) },
              onAddDesktop = { pulseHaptic(); viewModel.addVirtualDesktop() },
              onRemoveDesktop = { idx -> pulseHaptic(); viewModel.removeVirtualDesktop(idx) },
              onMoveWindowToDesktop = { winId, destIdx -> pulseHaptic(); viewModel.moveWindowToDesktop(winId, destIdx) },
              pinnedDesktopAppIds = pinnedDesktopAppIds,
              pinnedTaskbarAppIds = pinnedTaskbarAppIds,
              desktopShortcutPositions = desktopShortcutPositions,
              onTogglePinDesktop = { pulseHaptic(); viewModel.togglePinAppToDesktop(it) },
              onTogglePinTaskbar = { pulseHaptic(); viewModel.togglePinAppToTaskbar(it) },
              onMoveDesktopShortcut = { key, x, y -> viewModel.updateDesktopShortcutPosition(key, x, y) },
              onResetDesktopShortcuts = { pulseHaptic(); viewModel.resetDesktopShortcutPositions() },
              onHideDexFilesTool = { pulseHaptic(); viewModel.updateShowDexFilesTool(false) },
              onInstallDexShortcut = { pulseHaptic(); viewModel.installDexShortcutFromTab(it) },
              onWallpaperChange = { viewModel.updateDesktopWallpaper(it) },
              onCustomWallpaperSelected = { viewModel.updateCustomWallpaperUri(it) },
              onRepeatOnboarding = { pulseHaptic(); viewModel.resetOnboarding() },
              extensions = extensions,
              extensionIcons = extensionIcons,
              onOpenExtensionPopup = { pulseHaptic(); viewModel.openExtensionPopup(it) },
              onOpenExtensionAsPage = { pulseHaptic(); viewModel.openExtensionAsPage(it) },
              onOpenExtensionOptions = { pulseHaptic(); viewModel.openExtensionOptions(it) },
              renderToolContent = { tool ->
                when (tool) {
                  DesktopToolType.STORE -> DexStoreView(
                    installedWebApps = installedWebApps,
                    pinnedTaskbarAppIds = pinnedTaskbarAppIds,
                    extensionOpenRequest = dexStoreExtensionsOpenRequest,
                    webAppIcons = webAppIcons,
                    pinnedDesktopAppIds = pinnedDesktopAppIds,
                    onInstallItem = { item, openNow, pinBar ->
                      pulseHaptic()
                      viewModel.installDexStoreItem(item, openNow, pinBar)
                    },
                    onTogglePinTaskbar = {
                      pulseHaptic()
                      viewModel.togglePinAppToTaskbar(it)
                    },
                    onTogglePinDesktop = {
                      pulseHaptic()
                      viewModel.togglePinAppToDesktop(it)
                    },
                    onUninstallWebApp = {
                      pulseHaptic()
                      viewModel.removeInstalledWebApp(it)
                    },
                    onFetchLogo = { viewModel.fetchStoreLogo(it) },
                    onNotify = { viewModel.notifyMessage(it) },
                    installedExtensions = extensions,
                    extensionIcons = extensionIcons,
                    onInstallExtensionFromUrl = { viewModel.installExtensionFromUrl(it) },
                    onImportLocalXpi = {
                      xpiPickerLauncher.launch(arrayOf("application/x-xpinstall", "application/octet-stream", "*/*"))
                    },
                    onToggleExtensionEnabled = { ext, enabled -> viewModel.toggleExtensionEnabled(ext, enabled) },
                    onToggleExtensionPrivate = { ext, allowed -> viewModel.toggleExtensionPrivate(ext, allowed) },
                    onOpenExtensionPopup = { viewModel.openExtensionPopup(it) },
                    onOpenExtensionAsPage = { viewModel.openExtensionAsPage(it) },
                    onOpenExtensionOptions = { viewModel.openExtensionOptions(it) },
                    onUninstallExtension = { viewModel.uninstallExtension(it) },
                    onOpenAmoPage = { url ->
                      viewModel.createNewTab(url = url, focus = true)
                      if (settings.desktopModeEnabled) {
                        viewModel.currentTab()?.let { viewModel.openTabInDesktop(it.id) }
                      }
                    },
                  )
                  DesktopToolType.FILES -> DexFilesView(
                    downloads = downloads,
                    onOpenDownloadsTab = { viewModel.openToolInDesktop(DesktopToolType.DOWNLOADS) },
                  )
                  DesktopToolType.BOOKMARKS -> renderBookmarks(true)
                  DesktopToolType.HISTORY -> renderHistory(true)
                  DesktopToolType.DOWNLOADS -> renderDownloads(true)
                  DesktopToolType.EXTENSIONS -> renderExtensions(true)
                  DesktopToolType.SETTINGS -> renderSettings(true)
                }
              },
            )
          } else {
            when (activeScreen) {
              ActiveScreen.Browser -> {
                val searchEngineName = remember(settings.searchEngineId) {
                  com.example.data.SearchEnginePreset.entries.find { it.id == settings.searchEngineId }?.displayName ?: "Buscador"
                }
                BrowserMainLayout(
                  toolbarMode = settings.toolbarMode,
                  tabs = tabs,
                  activeTab = activeTab,
                  sameModeCount = sameModeCount,
                  uBlockBadge = uBlockBadge,
                  searchEngineName = searchEngineName,
                  favorites = favorites,
                  bookmarks = bookmarks,
                  extensions = extensions,
                  installedWebApps = installedWebApps,
                  webAppIcons = webAppIcons,
                  spaces = spaces,
                  activeSpace = activeSpace,
                  settings = settings,
                  findState = findState,
                  inspectorState = inspectorState,
                  viewModel = viewModel,
                  onPulseHaptic = { pulseHaptic() },
                )
              }
              ActiveScreen.Tabs -> TabsSwitcherScreen(
                tabs = tabs,
                groups = tabGroups,
                activeTabId = activeTab.id,
                initialPrivateLane = activeTab.isPrivate,
                thumbnails = tabThumbnails,
                favicons = tabFavicons,
                spaces = spaces,
                activeSpaceId = settings.activeSpaceId,
                onSelectSpace = { pulseHaptic(); viewModel.switchSpace(it) },
                onSelectTab = {
                  pulseHaptic()
                  viewModel.selectTab(it)
                  viewModel.setActiveScreen(ActiveScreen.Browser)
                },
                onCloseTab = { viewModel.closeTab(it) },
                onCloseAllInLane = { viewModel.closeAllTabs(it) },
                onNewTab = { isPriv, groupId ->
                  viewModel.createNewTab(url = "", isPrivate = isPriv, focus = true, groupId = groupId)
                  viewModel.setActiveScreen(ActiveScreen.Browser)
                },
                onCreateGroup = { name, colorIdx, tabId -> viewModel.createTabGroup(name, colorIdx, tabId) },
                onUpdateGroup = { gid, name, colorIdx -> viewModel.updateTabGroup(gid, name, colorIdx) },
                onToggleGroupCollapsed = { viewModel.toggleTabGroupCollapsed(it) },
                onDeleteGroup = { viewModel.deleteTabGroup(it) },
                onAssignTabToGroup = { tid, gid -> viewModel.assignTabToGroup(tid, gid) },
                onTogglePinTab = { viewModel.togglePinTab(it) },
                onToggleMuteTab = { viewModel.toggleTabMute(it) },
                onCloseDuplicates = { isPriv, spId -> viewModel.closeDuplicateTabs(isPriv, spId) },
                onOpenInDesktopWindow = { tabId ->
                  pulseHaptic()
                  viewModel.setDesktopMode(true)
                  viewModel.openTabInDesktop(tabId)
                },
                canReopenClosedTab = canReopenClosedTab,
                onReopenClosedTab = { viewModel.undoCloseTab() },
                onBack = { viewModel.setActiveScreen(ActiveScreen.Browser) },
              )
              ActiveScreen.Bookmarks -> renderBookmarks(false)
              ActiveScreen.History -> renderHistory(false)
              ActiveScreen.Downloads -> renderDownloads(false)
              ActiveScreen.Files -> {
                BackHandler { viewModel.setActiveScreen(ActiveScreen.Browser) }
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    IconButton(onClick = { viewModel.setActiveScreen(ActiveScreen.Browser) }) {
                      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al navegador")
                    }
                    Text(
                      text = com.example.ui.localizedUiText("Gestor de archivos"),
                      style = MaterialTheme.typography.titleMedium,
                    )
                  }
                  HorizontalDivider()
                  DexFilesView(
                    downloads = downloads,
                    onOpenDownloadsTab = { viewModel.setActiveScreen(ActiveScreen.Downloads) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              ActiveScreen.Store -> {
                BackHandler { viewModel.setActiveScreen(ActiveScreen.Browser) }
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    IconButton(onClick = { viewModel.setActiveScreen(ActiveScreen.Browser) }) {
                      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al navegador")
                    }
                    Text(
                      text = com.example.ui.localizedUiText("Dex Store"),
                      style = MaterialTheme.typography.titleMedium,
                    )
                  }
                  HorizontalDivider()
                  DexStoreView(
                    installedWebApps = installedWebApps,
                    pinnedTaskbarAppIds = pinnedTaskbarAppIds,
                    extensionOpenRequest = dexStoreExtensionsOpenRequest,
                    webAppIcons = webAppIcons,
                    pinnedDesktopAppIds = pinnedDesktopAppIds,
                    onInstallItem = { item, openNow, pinBar ->
                      pulseHaptic()
                      viewModel.installDexStoreItem(item, openNow, pinBar)
                      if (openNow) viewModel.setActiveScreen(ActiveScreen.Browser)
                    },
                    onTogglePinTaskbar = {
                      pulseHaptic()
                      viewModel.togglePinAppToTaskbar(it)
                    },
                    onTogglePinDesktop = {
                      pulseHaptic()
                      viewModel.togglePinAppToDesktop(it)
                    },
                    onUninstallWebApp = {
                      pulseHaptic()
                      viewModel.removeInstalledWebApp(it)
                    },
                    onFetchLogo = { viewModel.fetchStoreLogo(it) },
                    onNotify = { viewModel.notifyMessage(it) },
                    installedExtensions = extensions,
                    extensionIcons = extensionIcons,
                    onInstallExtensionFromUrl = { viewModel.installExtensionFromUrl(it) },
                    onImportLocalXpi = {
                      xpiPickerLauncher.launch(arrayOf("application/x-xpinstall", "application/octet-stream", "*/*"))
                    },
                    onToggleExtensionEnabled = { ext, enabled -> viewModel.toggleExtensionEnabled(ext, enabled) },
                    onToggleExtensionPrivate = { ext, allowed -> viewModel.toggleExtensionPrivate(ext, allowed) },
                    onOpenExtensionPopup = { viewModel.openExtensionPopup(it) },
                    onOpenExtensionAsPage = { viewModel.openExtensionAsPage(it) },
                    onOpenExtensionOptions = { viewModel.openExtensionOptions(it) },
                    onUninstallExtension = { viewModel.uninstallExtension(it) },
                    onOpenAmoPage = { url -> viewModel.createNewTab(url = url, focus = true) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              ActiveScreen.Extensions -> renderExtensions(false)
              ActiveScreen.Settings -> renderSettings(false)
            }
          }
        }
      }

      if (showMenuSheet && !isInPipMode) {
        val translateLabel = remember(settings.preferredTranslateLang) {
          TranslateLanguageOption.entries.find { it.code == settings.preferredTranslateLang }?.label ?: "Español"
        }
        BrowserMenuSheet(
          activeTab = activeTab,
          isBookmarked = isBookmarked,
          isFavorite = isFavorite,
          isWebAppInstalled = isWebAppInstalled,
          toolbarMode = settings.toolbarMode,
          materialYouSeed = settings.materialYouSeed,
          experimentalMaterialYouWeb = settings.experimentalMaterialYouWeb,
          webThemeIntensity = settings.webThemeIntensity,
          immersiveMode = settings.immersiveMode,
          canReopenClosedTab = canReopenClosedTab,
          translateLangLabel = translateLabel,
          isDesktopWorkspaceEnabled = settings.desktopModeEnabled,
          hasPipMedia = viewModel.hasPipEligibleMedia(),
          onDismiss = { viewModel.setShowMenuSheet(false) },
          onBack = { viewModel.goBack() },
          onForward = { viewModel.goForward() },
          onReload = { viewModel.reloadOrStop() },
          onHome = { viewModel.goHome() },
          onToggleBookmark = { pulseHaptic(); viewModel.toggleCurrentBookmark() },
          onToggleFavorite = {
            pulseHaptic()
            val existingFav = favorites.find { it.url.equals(activeTab.url, ignoreCase = true) }
            if (existingFav != null) {
              viewModel.removeFavorite(existingFav.id)
              viewModel.notifyMessage("Eliminado de favoritos")
            } else {
              viewModel.addFavorite(activeTab.title, activeTab.url)
            }
          },
          onTogglePinTab = { pulseHaptic(); viewModel.togglePinTab(activeTab.id) },
          onToggleTabMute = { pulseHaptic(); viewModel.toggleTabMute(activeTab.id) },
          onTranslatePage = { viewModel.translateCurrentTab() },
          onRestoreOriginalPage = { viewModel.restoreOriginalPage() },
          onEditSiteRules = {
            val h = UrlUtils.displayHost(activeTab.url)
            if (h.isNotBlank()) viewModel.openSiteRuleEditor(h)
          },
          onToggleDesktopWorkspace = {
            pulseHaptic()
            viewModel.setDesktopMode(true)
          },
          onEnterPip = {
            viewModel.setShowMenuSheet(false)
            onRequestPip()
          },
          onOpenThemeStudio = {
            viewModel.setShowMenuSheet(false)
            viewModel.setShowThemeStudio(true)
          },
          onCopyLink = {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("url", activeTab.url))
            viewModel.notifyMessage("Enlace copiado")
          },
          onShare = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
              putExtra(Intent.EXTRA_TEXT, activeTab.url)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Compartir enlace"))
          },
          onOpenExternal = {
            runCatching {
              val viewIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(activeTab.url))
              context.startActivity(Intent.createChooser(viewIntent, "Abrir con…"))
            }.onFailure {
              viewModel.notifyMessage("No hay otra app disponible para abrir este enlace")
            }
          },
          onInstallWebApp = { viewModel.openInstallWebAppDialogForCurrentTab() },
          onNewTab = { viewModel.createNewTab(isPrivate = false, focus = true) },
          onNewPrivateTab = { viewModel.createNewTab(isPrivate = true, focus = true) },
          onReopenClosedTab = { viewModel.undoCloseTab() },
          onOpenBitwardenVault = { viewModel.openBitwardenVault() },
          onOpenExtensions = { viewModel.setActiveScreen(ActiveScreen.Extensions) },
          onOpenBookmarks = { viewModel.setActiveScreen(ActiveScreen.Bookmarks) },
          onOpenHistory = { viewModel.setActiveScreen(ActiveScreen.History) },
          onOpenDownloads = { viewModel.setActiveScreen(ActiveScreen.Downloads) },
          onOpenFiles = { viewModel.setActiveScreen(ActiveScreen.Files) },
          onOpenStore = { viewModel.setActiveScreen(ActiveScreen.Store) },
          onOpenFindInPage = { viewModel.openFindInPage() },
          onOpenInspector = { viewModel.openInspector() },
          onZoomOut = { viewModel.adjustPageZoom(-10) },
          onResetZoom = { viewModel.resetPageZoom() },
          onZoomIn = { viewModel.adjustPageZoom(10) },
          onToggleDesktopMode = { viewModel.toggleDesktopMode() },
          onToggleImmersiveMode = { viewModel.updateImmersiveMode(!settings.immersiveMode) },
          onToggleExperimentalMaterialYouWeb = {
            viewModel.updateExperimentalMaterialYouWeb(!settings.experimentalMaterialYouWeb)
          },
          onSelectWebThemeIntensity = { viewModel.updateWebThemeIntensity(it) },
          onSelectMaterialYouSeed = { viewModel.updateMaterialYouSeed(it) },
          onOpenSecurity = { viewModel.setShowSecurityDialog(true) },
          onSelectToolbarMode = { viewModel.updateToolbarMode(it) },
          onOpenSettings = { viewModel.setActiveScreen(ActiveScreen.Settings) },
        )
      }

      if (showExtensionsMenu) {
        ExtensionFloatingMenuDialog(
          extensions = extensions,
          icons = extensionIcons,
          onOpenPopup = { viewModel.openExtensionPopup(it) },
          onOpenAsPage = { viewModel.openExtensionAsPage(it) },
          onOpenOptions = { viewModel.openExtensionOptions(it) },
          onOpenBitwardenVault = { viewModel.openBitwardenVault() },
          onManageExtensions = {
            if (settings.desktopModeEnabled) viewModel.openToolInDesktop(DesktopToolType.EXTENSIONS)
            else viewModel.setActiveScreen(ActiveScreen.Extensions)
          },
          onDismiss = { viewModel.setShowExtensionsMenu(false) },
        )
      }

      if (showSecurityDialog) {
        val currentHost = UrlUtils.displayHost(activeTab.url)
        SiteSecurityDialog(
          url = activeTab.url,
          securityInfo = activeTab.securityInfo,
          trackersBlocked = activeTab.trackersBlocked,
          siteRule = if (currentHost.isNotBlank()) siteRules[currentHost] else null,
          onEditSiteRules = if (currentHost.isNotBlank()) {
            { viewModel.openSiteRuleEditor(currentHost) }
          } else {
            null
          },
          onDismiss = { viewModel.setShowSecurityDialog(false) },
        )
      }

      pendingPrompt?.let { prompt ->
        ExtensionInstallPromptDialog(prompt = prompt)
      }

    val showAutofillBar = activeScreen == ActiveScreen.Browser &&
      !activeTab.isHomePage &&
      !activeTab.isExtensionPage &&
      isBitwardenReady &&
      activePopup == null &&
      !isOmniboxFocused &&
      loginFieldPrompt != null

    AnimatedVisibility(
      visible = showAutofillBar,
      enter = fadeIn(spring(stiffness = 460f)) + slideInVertically { it / 2 },
      exit = fadeOut(spring(stiffness = 500f)) + slideOutVertically { it / 2 },
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .navigationBarsPadding()
        .imePadding()
        .padding(
          horizontal = 16.dp,
          vertical = if (settings.toolbarMode == ToolbarMode.QUICK_ACCESS) 76.dp else 14.dp,
        ),
    ) {
      BitwardenAutofillBar(
        host = loginFieldPrompt?.host.orEmpty(),
        onFillClick = {
          viewModel.dismissLoginFieldPrompt()
          viewModel.openBitwardenExtension()
        },
        onDismiss = { viewModel.dismissLoginFieldPrompt() },
      )
    }

    activePopup?.let { popup ->
      ExtensionPopupSheet(
        popup = popup,
        onOpenAsPage = { viewModel.convertActivePopupToTab() },
        onOpenOptions = { viewModel.openExtensionOptions(popup.extensionId) },
        onDismiss = { viewModel.dismissExtensionPopup() },
      )
    }

    pendingChoicePrompt?.let { choicePrompt ->
      ChoicePromptDialog(prompt = choicePrompt)
    }

    pendingContextMenu?.let { contextMenu ->
      WebContextMenuDialog(
        menu = contextMenu,
        onCopyUrl = { urlToCopy ->
          val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          cm.setPrimaryClip(ClipData.newPlainText("url", urlToCopy))
        },
      )
    }

    pendingFileUpload?.let { uploadReq ->
      InAppFilePickerSheet(
        request = uploadReq,
        downloads = downloads,
        onDismiss = { uploadReq.onCancel() },
      )
    }

    pendingDownloadConfirm?.let { downloadReq ->
      DownloadConfirmDialog(request = downloadReq)
    }

    installWebAppDraft?.let { draft ->
      val matchingTabId = remember(tabs, draft.url) {
        tabs.find { it.url.equals(draft.url, ignoreCase = true) }?.id
      }
      val previewFavicon = matchingTabId?.let { tabFavicons[it] }
        ?: if (draft.url.isNotBlank() && draft.url.equals(activeTab.url, ignoreCase = true)) {
          tabFavicons[activeTab.id]
        } else null
      val isExisting = remember(installedWebApps, draft.id) {
        installedWebApps.any { it.id == draft.id }
      }
      InstallWebAppDialog(
        initialDraft = draft,
        isExisting = isExisting,
        pageFavicon = previewFavicon ?: webAppIcons[draft.id],
        onConfirm = { updated, pinShortcut, openNow ->
          viewModel.installOrUpdateWebApp(updated, pinShortcut, openNow)
        },
        onDismiss = { viewModel.dismissInstallWebAppDialog() },
      )
    }

      pendingWebDialog?.let { dlg ->
        var inputText by remember(dlg) { mutableStateOf(dlg.defaultInput) }
        AlertDialog(
          onDismissRequest = { dlg.onCancel() },
          title = { Text(dlg.title) },
          text = {
            Column {
              if (dlg.message.isNotBlank()) {
                Text(dlg.message)
              }
              if (dlg.hasInput) {
                OutlinedTextField(
                  value = inputText,
                  onValueChange = { inputText = it },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                )
              }
            }
          },
          confirmButton = {
            Button(onClick = { dlg.onConfirm(if (dlg.hasInput) inputText else null) }) {
              Text(com.example.ui.localizedUiText("Aceptar"))
            }
          },
          dismissButton = if (dlg.isConfirm) {
            {
              TextButton(onClick = { dlg.onCancel() }) {
                Text(com.example.ui.localizedUiText("Cancelar"))
              }
            }
          } else null,
        )
      }

      editingSiteRuleHost?.let { ruleHost ->
        SitePermissionsRuleDialog(
          host = ruleHost,
          initialRule = siteRules[ruleHost],
          onSave = { viewModel.saveSiteRule(it) },
          onReset = { viewModel.resetSiteRule(it) },
          onDismiss = { viewModel.dismissSiteRuleEditor() },
        )
      }

      if (showSiteRulesManager) {
        SiteRulesManagerDialog(
          rules = siteRules,
          currentHost = UrlUtils.displayHost(activeTab.url).ifBlank { null },
          onEditRule = { host ->
            viewModel.dismissSiteRulesManager()
            viewModel.openSiteRuleEditor(host)
          },
          onDeleteRule = { host -> viewModel.resetSiteRule(host) },
          onDismiss = { viewModel.dismissSiteRulesManager() },
        )
      }

      pendingWebPermission?.let { permPrompt ->
        WebPermissionRuntimeDialog(prompt = permPrompt)
      }

      pendingExternalApp?.let { extPrompt ->
        ExternalAppConfirmDialog(prompt = extPrompt)
      }

      if (showThemeStudio) {
        ThemeStudioDialog(
          initialPalettes = settings.customPalettes,
          activePaletteId = settings.activeCustomPaletteId,
          isDarkPreview = isDarkPreview,
          onSavePalettes = { pals, activeId -> viewModel.saveCustomPalettes(pals, activeId) },
          onDismiss = { viewModel.setShowThemeStudio(false) },
        )
      }
    }
  }
}

@Composable
private fun BrowserMainLayout(
  toolbarMode: ToolbarMode,
  tabs: List<TabState>,
  activeTab: TabState,
  sameModeCount: Int,
  uBlockBadge: String?,
  searchEngineName: String,
  favorites: List<com.example.data.FavoriteSite>,
  bookmarks: List<com.example.data.BookmarkEntity>,
  extensions: List<com.example.data.InstalledExtensionState>,
  installedWebApps: List<com.example.data.InstalledWebApp>,
  webAppIcons: Map<String, android.graphics.Bitmap>,
  spaces: List<com.example.data.KomaSpace>,
  activeSpace: com.example.data.KomaSpace?,
  settings: com.example.data.BrowserSettings,
  findState: com.example.data.FindInPageState,
  inspectorState: InspectorUiState,
  viewModel: BrowserViewModel,
  onPulseHaptic: () -> Unit,
) {
  val inspectorBridge = viewModel.geckoEngine.inspectorBridge
  val contentArea: @Composable (Modifier) -> Unit = { mod ->
    Column(modifier = mod) {
      // AMO extension detection banner
      AnimatedVisibility(
        visible = activeTab.detectedAmoXpiUrl != null,
        enter = expandVertically(spring(dampingRatio = 0.82f)) + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        val xpiUrl = activeTab.detectedAmoXpiUrl.orEmpty()
        val extName = activeTab.detectedAmoTitle.orEmpty()
        val alreadyInstalled = remember(xpiUrl, extensions) {
          viewModel.isExtensionInstalled(xpiUrl) || viewModel.isExtensionInstalled(activeTab.url)
        }
        AmoInstallBanner(
          extensionName = extName,
          isAlreadyInstalled = alreadyInstalled,
          onInstall = {
            viewModel.installExtensionFromUrl(xpiUrl)
            viewModel.dismissAmoBanner()
          },
          onOpenExtensions = {
            viewModel.dismissAmoBanner()
            viewModel.setActiveScreen(ActiveScreen.Extensions)
          },
          onDismiss = { viewModel.dismissAmoBanner() },
        )
      }

      val navPadMod = if (toolbarMode == ToolbarMode.QUICK_ACCESS) Modifier else Modifier.navigationBarsPadding()
      val showInspector = inspectorState.isOpen && !activeTab.isHomePage

      val pageContent: @Composable (Modifier) -> Unit = { pageMod ->
        Box(modifier = pageMod) {
          if (activeTab.isHomePage) {
            NewTabPage(
              isPrivate = activeTab.isPrivate,
              searchEngineName = searchEngineName,
              favorites = favorites,
              bookmarks = bookmarks,
              extensions = extensions,
              installedWebApps = installedWebApps,
              webAppIcons = webAppIcons,
              spaces = spaces,
              activeSpaceId = settings.activeSpaceId,
              customGreeting = settings.customNewTabGreeting,
              showFavorites = settings.showNewTabFavorites,
              showWebApps = settings.showNewTabWebApps,
              showShortcuts = settings.showNewTabShortcuts,
              onSelectSpace = { onPulseHaptic(); viewModel.switchSpace(it) },
              onOpenOmnibox = { viewModel.setOmniboxFocused(true) },
              onNavigate = { url ->
                if (url == WorkspaceStore.DEX_STORE_EXTENSIONS_URL) {
                  viewModel.openDexStoreExtensions()
                } else {
                  viewModel.navigateTo(url)
                }
              },
              onOpenBitwarden = { viewModel.openBitwardenVault() },
              onOpenExtensions = { viewModel.setActiveScreen(ActiveScreen.Extensions) },
              onRetryDefaults = { viewModel.retryDefaultExtensions() },
              onAddFavorite = { title, url -> viewModel.addFavorite(title, url) },
              onUpdateFavorite = { id, title, url -> viewModel.updateFavorite(id, title, url) },
              onRemoveFavorite = { id -> viewModel.removeFavorite(id) },
              onLaunchWebApp = { viewModel.launchInstalledWebApp(it) },
              onOpenBookmarks = { viewModel.setActiveScreen(ActiveScreen.Bookmarks) },
              onOpenHistory = { viewModel.setActiveScreen(ActiveScreen.History) },
              onOpenDownloads = { viewModel.setActiveScreen(ActiveScreen.Downloads) },
              onOpenSettings = { viewModel.setActiveScreen(ActiveScreen.Settings) },
            )
          } else {
            BrowserHostView(
              session = viewModel.activeSession(),
              onViewAttached = { viewModel.attachGeckoView(it) },
              onViewDetached = { viewModel.detachGeckoView(it) },
              modifier = Modifier.fillMaxSize(),
            )

            androidx.compose.animation.AnimatedVisibility(
              visible = activeTab.loadError != null,
              enter = fadeIn() + slideInVertically { it / 2 },
              exit = fadeOut() + slideOutVertically { it / 2 },
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 4.dp,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = activeTab.loadError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                  )
                  TextButton(onClick = { viewModel.reloadOrStop() }) {
                    Text(com.example.ui.localizedUiText("Reintentar"))
                  }
                }
              }
            }
          }
        }
      }

      val inspectorContent: @Composable (Boolean, Modifier) -> Unit = { isSidePane, inspMod ->
        InspectorPanel(
          state = inspectorState,
          isSidePane = isSidePane,
          onSelectTab = { inspectorBridge.selectTab(it) },
          onTogglePicker = { inspectorBridge.toggleElementPicker() },
          onToggleDesignMode = { inspectorBridge.toggleDesignMode() },
          onRefresh = {
            inspectorBridge.requestDomSnapshot()
            inspectorBridge.requestStorageSnapshot()
          },
          onReloadPage = { viewModel.reloadOrStop() },
          onToggleExpand = { inspectorBridge.toggleExpanded() },
          onClose = { viewModel.closeInspector() },
          onSelectDomNode = { inspectorBridge.selectDomNode(it) },
          onClearSelectedElement = { inspectorBridge.clearSelectedElement() },
          onEditStyle = { sel, prop, value, remove -> inspectorBridge.editStyle(sel, prop, value, remove) },
          onEditAttribute = { sel, name, value, remove -> inspectorBridge.editAttribute(sel, name, value, remove) },
          onEditText = { sel, text -> inspectorBridge.editText(sel, text) },
          onEditHtml = { sel, html -> inspectorBridge.editHtml(sel, html) },
          onToggleHideNode = { sel -> inspectorBridge.toggleHideNode(sel) },
          onDuplicateNode = { sel -> inspectorBridge.duplicateNode(sel) },
          onDeleteNode = { sel -> inspectorBridge.deleteNode(sel) },
          onConsoleFilterChange = { inspectorBridge.setConsoleFilter(it) },
          onEvalJs = { inspectorBridge.evalJs(it) },
          onClearConsole = { inspectorBridge.clearConsole() },
          onNetworkFilterChange = { inspectorBridge.setNetworkFilter(it) },
          onClearNetwork = { inspectorBridge.clearNetwork() },
          onSetStorageKey = { scope, key, value -> inspectorBridge.setStorageKey(scope, key, value) },
          onDeleteStorageKey = { scope, key -> inspectorBridge.deleteStorageKey(scope, key) },
          onClearStatusMessage = { inspectorBridge.clearStatusMessage() },
          modifier = inspMod,
        )
      }

      BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val isWide = maxWidth >= 700.dp
        if (showInspector && isWide) {
          Row(modifier = Modifier.fillMaxSize()) {
            pageContent(Modifier.weight(1f).fillMaxHeight().then(navPadMod))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            inspectorContent(
              true,
              Modifier
                .width(380.dp)
                .fillMaxHeight()
                .then(navPadMod)
                .imePadding(),
            )
          }
        } else if (showInspector) {
          Column(modifier = Modifier.fillMaxSize()) {
            pageContent(
              Modifier
                .weight(if (inspectorState.isExpanded) 0.22f else 0.52f)
                .fillMaxWidth(),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            inspectorContent(
              false,
              Modifier
                .weight(if (inspectorState.isExpanded) 0.78f else 0.48f)
                .fillMaxWidth()
                .then(navPadMod)
                .imePadding(),
            )
          }
        } else {
          pageContent(Modifier.fillMaxSize().then(navPadMod))
        }
      }

      FindInPageBar(
        state = findState,
        onQueryChange = { viewModel.updateFindQuery(it) },
        onPrev = { viewModel.findNext(backwards = true) },
        onNext = { viewModel.findNext(backwards = false) },
        onClose = { viewModel.closeFindInPage() },
      )
    }
  }

  val activeExtensionsCount = remember(extensions) {
    extensions.count { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
  }
  AnimatedContent(
    targetState = toolbarMode,
    transitionSpec = { fadeIn(spring(stiffness = 380f)) togetherWith fadeOut(spring(stiffness = 420f)) },
    label = "toolbar_mode_switch",
    modifier = Modifier.fillMaxSize(),
  ) { mode ->
    when (mode) {
      ToolbarMode.COMPACT_TOP -> {
        Column(modifier = Modifier.fillMaxSize()) {
          CompactTopChrome(
            tabCount = sameModeCount,
            activeTab = activeTab,
            uBlockBadge = uBlockBadge,
            activeExtensionsCount = activeExtensionsCount,
            activeSpace = activeSpace,
            onToggleTabMute = { onPulseHaptic(); viewModel.toggleTabMute(activeTab.id) },
            onOpenTranslationRestore = { viewModel.restoreOriginalPage() },
            onOpenOmnibox = { viewModel.setOmniboxFocused(true) },
            onBack = { viewModel.goBack() },
            onForward = { viewModel.goForward() },
            onReloadOrStop = { viewModel.reloadOrStop() },
            onOpenUBlock = { viewModel.openExtensionPopup(ExtensionCatalog.UBLOCK_ID) },
            onOpenBitwarden = { viewModel.openBitwardenExtension() },
            onOpenExtensionsMenu = { viewModel.setShowExtensionsMenu(true) },
            onOpenTabs = { onPulseHaptic(); viewModel.openTabsScreen() },
            onOpenMenu = { viewModel.setShowMenuSheet(true) },
            onOpenSecurity = { viewModel.setShowSecurityDialog(true) },
          )
          contentArea(Modifier.weight(1f).fillMaxWidth())
        }
      }

      ToolbarMode.LEFT_RAIL -> {
        Row(modifier = Modifier.fillMaxSize()) {
          LeftRailChrome(
            tabCount = sameModeCount,
            activeTab = activeTab,
            uBlockBadge = uBlockBadge,
            activeExtensionsCount = activeExtensionsCount,
            onOpenOmnibox = { viewModel.setOmniboxFocused(true) },
            onBack = { viewModel.goBack() },
            onForward = { viewModel.goForward() },
            onReloadOrStop = { viewModel.reloadOrStop() },
            onOpenUBlock = { viewModel.openExtensionPopup(ExtensionCatalog.UBLOCK_ID) },
            onOpenBitwarden = { viewModel.openBitwardenExtension() },
            onOpenExtensionsMenu = { viewModel.setShowExtensionsMenu(true) },
            onOpenTabs = { viewModel.openTabsScreen() },
            onOpenMenu = { viewModel.setShowMenuSheet(true) },
          )
          Column(modifier = Modifier.weight(1f).fillMaxHeight().statusBarsPadding()) {
            LoadingProgressBar(tab = activeTab)
            contentArea(Modifier.weight(1f).fillMaxWidth())
          }
        }
      }

      ToolbarMode.QUICK_ACCESS -> {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
          contentArea(Modifier.weight(1f).fillMaxWidth())
          QuickAccessBottomChrome(
            tabCount = sameModeCount,
            activeTab = activeTab,
            uBlockBadge = uBlockBadge,
            activeExtensionsCount = activeExtensionsCount,
            isTabsViewOpen = false,
            onOpenOmnibox = { viewModel.setOmniboxFocused(true) },
            onBack = { viewModel.goBack() },
            onForward = { viewModel.goForward() },
            onOpenUBlock = { viewModel.openExtensionPopup(ExtensionCatalog.UBLOCK_ID) },
            onOpenBitwarden = { viewModel.openBitwardenExtension() },
            onOpenExtensionsMenu = { viewModel.setShowExtensionsMenu(true) },
            onToggleTabs = { viewModel.openTabsScreen() },
            onOpenMenu = { viewModel.setShowMenuSheet(true) },
          )
        }
      }
    }
  }
}

private fun Color.toCssHex(): String {
  val rgb = toArgb() and 0xFFFFFF
  return String.format("#%06X", rgb)
}
