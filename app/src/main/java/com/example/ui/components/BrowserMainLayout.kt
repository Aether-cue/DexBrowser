package com.example.ui.components

import android.graphics.Bitmap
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.ActiveScreen
import com.example.data.BookmarkEntity
import com.example.data.BrowserSettings
import com.example.data.DesktopToolType
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionInstallStatus
import com.example.data.FavoriteSite
import com.example.data.FindInPageState
import com.example.data.HistoryEntity
import com.example.data.InspectorUiState
import com.example.data.InstalledExtensionState
import com.example.data.InstalledWebApp
import com.example.data.KomaSpace
import com.example.data.TabState
import com.example.data.ToolbarMode
import com.example.data.WorkspaceStore
import com.example.ui.BrowserViewModel
import com.example.ui.localizedUiText

@Composable
fun BrowserMainLayout(
  toolbarMode: ToolbarMode,
  tabs: List<TabState>,
  activeTab: TabState,
  sameModeCount: Int,
  uBlockBadge: String?,
  searchEngineName: String,
  favorites: List<FavoriteSite>,
  bookmarks: List<BookmarkEntity>,
  extensions: List<InstalledExtensionState>,
  installedWebApps: List<InstalledWebApp>,
  webAppIcons: Map<String, Bitmap>,
  spaces: List<KomaSpace>,
  activeSpace: KomaSpace?,
  settings: BrowserSettings,
  findState: FindInPageState,
  inspectorState: InspectorUiState,
  viewModel: BrowserViewModel,
  onPulseHaptic: () -> Unit,
  history: List<HistoryEntity> = emptyList(),
  canReopenClosedTab: Boolean = false,
) {
  val inspectorBridge = viewModel.geckoEngine.inspectorBridge
  val contentArea: @Composable (Modifier) -> Unit = { mod ->
    Column(modifier = mod) {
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
              desktopModeEnabled = settings.desktopModeEnabled,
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
              history = history,
              canReopenClosedTab = canReopenClosedTab,
              onReopenClosedTab = { onPulseHaptic(); viewModel.undoCloseTab() },
              onOpenDexStore = {
                onPulseHaptic()
                viewModel.setDesktopMode(true)
                viewModel.openToolInDesktop(DesktopToolType.STORE)
              },
            )
          } else {
            val activeSession = remember(activeTab.id, activeTab.isHomePage) {
              viewModel.activeSession()
            }
            BrowserHostView(
              session = activeSession,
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
                    text = localizedUiText(activeTab.loadError.orEmpty()),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                  )
                  TextButton(onClick = { viewModel.reloadOrStop() }) {
                    Text(localizedUiText("Reintentar"))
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
