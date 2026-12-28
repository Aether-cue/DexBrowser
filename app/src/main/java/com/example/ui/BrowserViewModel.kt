package com.example.ui

import android.app.Application
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.LruCache
import android.webkit.URLUtil
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.KomaApplication
import com.example.data.ActiveDownloadProgress
import com.example.data.ActiveScreen
import com.example.data.AnimationSpeed
import com.example.data.AutoplayPolicy
import com.example.data.BackupStatusState
import com.example.data.BookmarkEntity
import com.example.data.BookmarkHtmlSerializer
import com.example.data.BrowserSettings
import com.example.data.ClearDataOptions
import com.example.data.CornerStyle
import com.example.data.CustomMaterialYouPalette
import com.example.data.DesktopMediaType
import com.example.data.DesktopSnapMode
import com.example.data.DesktopToolType
import com.example.data.DesktopWallpaperPreset
import com.example.data.DesktopWindowCoordinator
import com.example.data.DesktopWindowState
import com.example.data.DexStoreItem
import com.example.data.DownloadEntity
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionCatalogItem
import com.example.data.ExternalAppBehavior
import com.example.data.ExternalAppRuleMode
import com.example.data.FavoriteSite
import com.example.data.FindInPageState
import com.example.data.HistoryEntity
import com.example.data.InstalledWebApp
import com.example.data.KomaBackupPayload
import com.example.data.InstalledExtensionState
import com.example.data.KomaSpace
import com.example.data.MaterialYouSeed
import com.example.data.PendingExtensionPrompt
import com.example.data.PendingExternalAppPrompt
import com.example.data.PendingWebPermissionPrompt
import com.example.data.PermissionDecision
import com.example.data.SearchEnginePreset
import com.example.data.SecurityInfo
import com.example.data.SiteRule
import com.example.data.SiteRuleTriState
import com.example.data.TabGroup
import com.example.data.TabState
import com.example.data.TabTranslationState
import com.example.data.ThemeMode
import com.example.data.ToolbarMode
import com.example.data.WebAppNavState
import com.example.data.TrackingLevel
import com.example.data.TranslationStatus
import com.example.data.UiDensity
import com.example.data.WebAppManager
import com.example.data.WebPermissionType
import com.example.data.WebThemeIntensity
import com.example.data.WorkspaceStore
import com.example.engine.ActivePopupState
import com.example.engine.ExternalAppGuard
import com.example.engine.PageTranslator
import com.example.engine.UrlUtils
import com.example.ui.components.PendingFileUploadRequest
import java.io.ByteArrayOutputStream
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.MediaSession as GeckoMediaSession
import org.mozilla.geckoview.WebResponse

data class UndoEvent(
  val message: String,
  val actionLabel: String? = null,
  val onUndo: (() -> Unit)? = null,
)

data class PendingWebPromptDialog(
  val title: String,
  val message: String,
  val isConfirm: Boolean = false,
  val hasInput: Boolean = false,
  val defaultInput: String = "",
  val onConfirm: (String?) -> Unit,
  val onCancel: () -> Unit,
)

data class PendingChoiceItem(
  val id: String,
  val label: String,
  val selected: Boolean,
  val disabled: Boolean,
  val isGroupHeader: Boolean = false,
  val choiceRef: GeckoSession.PromptDelegate.ChoicePrompt.Choice? = null,
)

data class PendingChoicePrompt(
  val title: String,
  val isMultiple: Boolean,
  val items: List<PendingChoiceItem>,
  val onSelectSingle: (GeckoSession.PromptDelegate.ChoicePrompt.Choice) -> Unit,
  val onSelectMultiple: (List<GeckoSession.PromptDelegate.ChoicePrompt.Choice>) -> Unit,
  val onCancel: () -> Unit,
)

data class PendingContextMenu(
  val title: String,
  val linkUrl: String?,
  val srcUrl: String?,
  val showBitwardenAction: Boolean,
  val onOpenInNewTab: () -> Unit,
  val onOpenPrivateTab: () -> Unit,
  val onOpenBitwardenPopup: () -> Unit,
  val onDismiss: () -> Unit,
)

data class PendingDownloadConfirm(
  val url: String,
  val fileName: String,
  val mimeType: String,
  val contentLength: Long,
  val onConfirm: () -> Unit,
  val onCancel: () -> Unit,
)

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

  private val container: AppContainer = (application as KomaApplication).container
  private val localRepo = container.localRepository
  private val settingsRepo = container.settingsRepository
  private val backupManager = container.backupManager
  private val workspaceStore = container.workspaceStore
  private val downloadController = container.downloadController
  val webAppManager = container.webAppManager
  val geckoEngine = container.geckoEngine
  val backupStatus: StateFlow<BackupStatusState> = backupManager.status
  val tabGroups: StateFlow<List<TabGroup>> = workspaceStore.tabGroups
  val spaces: StateFlow<List<KomaSpace>> = workspaceStore.spaces
  val spaceFavorites: StateFlow<Map<String, List<FavoriteSite>>> = workspaceStore.spaceFavorites
  val favorites: StateFlow<List<FavoriteSite>> = workspaceStore.favorites
  val recentSearches: StateFlow<List<String>> = workspaceStore.recentSearches
  val installedWebApps: StateFlow<List<InstalledWebApp>> = workspaceStore.installedWebApps
  val siteRules: StateFlow<Map<String, SiteRule>> = workspaceStore.siteRules
  val desktopWindows: StateFlow<List<DesktopWindowState>> = workspaceStore.desktopWindows
  val desktopCount: StateFlow<Int> = workspaceStore.desktopCount
  val activeDesktopIndex: StateFlow<Int> = workspaceStore.activeDesktopIndex
  val pinnedDesktopAppIds: StateFlow<Set<String>> = workspaceStore.pinnedDesktopAppIds
  val pinnedTaskbarAppIds: StateFlow<Set<String>> = workspaceStore.pinnedTaskbarAppIds
  val desktopShortcutPositions: StateFlow<Map<String, Pair<Float, Float>>> =
    workspaceStore.desktopShortcutPositions
  val activeDownloadProgress: StateFlow<Map<Long, ActiveDownloadProgress>> = downloadController.activeProgress

  private val _dexStoreExtensionsOpenRequest = MutableStateFlow(0)
  val dexStoreExtensionsOpenRequest: StateFlow<Int> = _dexStoreExtensionsOpenRequest.asStateFlow()

  private val _webAppIcons = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
  val webAppIcons: StateFlow<Map<String, Bitmap>> = _webAppIcons.asStateFlow()

  private val _pendingDownloadConfirm = MutableStateFlow<PendingDownloadConfirm?>(null)
  val pendingDownloadConfirm: StateFlow<PendingDownloadConfirm?> = _pendingDownloadConfirm.asStateFlow()

  private val _pendingWebPermission = MutableStateFlow<PendingWebPermissionPrompt?>(null)
  val pendingWebPermission: StateFlow<PendingWebPermissionPrompt?> = _pendingWebPermission.asStateFlow()

  private val _pendingExternalApp = MutableStateFlow<PendingExternalAppPrompt?>(null)
  val pendingExternalApp: StateFlow<PendingExternalAppPrompt?> = _pendingExternalApp.asStateFlow()

  private val _editingSiteRuleHost = MutableStateFlow<String?>(null)
  val editingSiteRuleHost: StateFlow<String?> = _editingSiteRuleHost.asStateFlow()

  private val _showSiteRulesManager = MutableStateFlow(false)
  val showSiteRulesManager: StateFlow<Boolean> = _showSiteRulesManager.asStateFlow()

  private val _showThemeStudio = MutableStateFlow(false)
  val showThemeStudio: StateFlow<Boolean> = _showThemeStudio.asStateFlow()

  private val _installWebAppDraft = MutableStateFlow<InstalledWebApp?>(null)
  val installWebAppDraft: StateFlow<InstalledWebApp?> = _installWebAppDraft.asStateFlow()

  private val _settingsLoaded = MutableStateFlow(false)
  val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

  val settings: StateFlow<BrowserSettings> = settingsRepo.settingsFlow
    .onEach { _settingsLoaded.value = true }
    .catch { emit(BrowserSettings()) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = BrowserSettings(),
    )

  val bookmarks: StateFlow<List<BookmarkEntity>> = localRepo.bookmarks
    .catch { emit(emptyList()) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val history: StateFlow<List<HistoryEntity>> = localRepo.history
    .catch { emit(emptyList()) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val downloads: StateFlow<List<DownloadEntity>> = localRepo.downloads
    .catch { emit(emptyList()) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val extensions: StateFlow<List<InstalledExtensionState>> = geckoEngine.extensions
  val extensionIcons: StateFlow<Map<String, Bitmap>> = geckoEngine.extensionIcons
  val pendingExtensionPrompt: StateFlow<PendingExtensionPrompt?> = geckoEngine.pendingPrompt
  val activeExtensionPopup: StateFlow<ActivePopupState?> = geckoEngine.activePopup
  val inspectorState = geckoEngine.inspectorBridge.state
  val loginFieldPrompt = geckoEngine.inspectorBridge.loginFieldPrompt
  val activePageHasLoginForm = geckoEngine.inspectorBridge.activePageHasLoginForm

  private val _activeScreen = MutableStateFlow<ActiveScreen>(ActiveScreen.Browser)
  val activeScreen: StateFlow<ActiveScreen> = _activeScreen.asStateFlow()

  private val _tabs = MutableStateFlow<List<TabState>>(emptyList())
  val tabs: StateFlow<List<TabState>> = _tabs.asStateFlow()

  private val _activeTabId = MutableStateFlow("")
  val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

  private val _isOmniboxFocused = MutableStateFlow(false)
  val isOmniboxFocused: StateFlow<Boolean> = _isOmniboxFocused.asStateFlow()

  private val _findState = MutableStateFlow(FindInPageState())
  val findState: StateFlow<FindInPageState> = _findState.asStateFlow()

  private val _showMenuSheet = MutableStateFlow(false)
  val showMenuSheet: StateFlow<Boolean> = _showMenuSheet.asStateFlow()

  private val _showExtensionsMenu = MutableStateFlow(false)
  val showExtensionsMenu: StateFlow<Boolean> = _showExtensionsMenu.asStateFlow()

  private val _showSecurityDialog = MutableStateFlow(false)
  val showSecurityDialog: StateFlow<Boolean> = _showSecurityDialog.asStateFlow()

  private val _showBookmarkDialog = MutableStateFlow(false)
  val showBookmarkDialog: StateFlow<Boolean> = _showBookmarkDialog.asStateFlow()

  private val _snackbars = MutableSharedFlow<UndoEvent>(extraBufferCapacity = 8)
  val snackbars: SharedFlow<UndoEvent> = _snackbars.asSharedFlow()

  private val _tabThumbnails = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
  val tabThumbnails: StateFlow<Map<String, Bitmap>> = _tabThumbnails.asStateFlow()

  private val _tabFavicons = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
  val tabFavicons: StateFlow<Map<String, Bitmap>> = _tabFavicons.asStateFlow()

  private val _pendingFileUpload = MutableStateFlow<PendingFileUploadRequest?>(null)
  val pendingFileUpload: StateFlow<PendingFileUploadRequest?> = _pendingFileUpload.asStateFlow()

  private val _pendingWebDialog = MutableStateFlow<PendingWebPromptDialog?>(null)
  val pendingWebDialog: StateFlow<PendingWebPromptDialog?> = _pendingWebDialog.asStateFlow()

  private val _pendingChoicePrompt = MutableStateFlow<PendingChoicePrompt?>(null)
  val pendingChoicePrompt: StateFlow<PendingChoicePrompt?> = _pendingChoicePrompt.asStateFlow()

  private val _pendingContextMenu = MutableStateFlow<PendingContextMenu?>(null)
  val pendingContextMenu: StateFlow<PendingContextMenu?> = _pendingContextMenu.asStateFlow()

  private val faviconCache = LruCache<String, Bitmap>(64)
  private val failedFaviconUrls = ConcurrentHashMap.newKeySet<String>()
  private var attachedGeckoView: WeakReference<GeckoView>? = null
  private val mainHandler = Handler(Looper.getMainLooper())

  private val sessions = mutableMapOf<String, GeckoSession>()
  private val webAppSessions = mutableMapOf<String, GeckoSession>()
  private val _webAppUrls = MutableStateFlow<Map<String, String>>(emptyMap())
  val webAppUrls: StateFlow<Map<String, String>> = _webAppUrls.asStateFlow()
  private val _webAppNavStates = MutableStateFlow<Map<String, WebAppNavState>>(emptyMap())
  val webAppNavStates: StateFlow<Map<String, WebAppNavState>> = _webAppNavStates.asStateFlow()
  private val pendingTranslationRequests = ConcurrentHashMap<String, Pair<String, String>>()
  private var lastActiveSession: GeckoSession? = null
  private var lastClosedTab: Pair<TabState, Int>? = null
  private val _canReopenClosedTab = MutableStateFlow(false)
  val canReopenClosedTab: StateFlow<Boolean> = _canReopenClosedTab.asStateFlow()
  private var initializedTabs = false
  private var autoBackupJob: kotlinx.coroutines.Job? = null

  init {
    geckoEngine.attachCallbacks(
      activeSessionProvider = { sessions[_activeTabId.value] },
      allSessionsProvider = { (sessions.values + webAppSessions.values).toList() },
      onOpenNewTab = { url, isPrivate ->
        mainHandler.post {
          createNewTab(url = url, isPrivate = isPrivate, focus = true)
        }
      },
      onCreateExtensionTabSession = { url, active ->
        createExtensionTabSessionResult(url, active)
      },
      onCloseExtensionTabSession = { targetSession ->
        mainHandler.post {
          val matchingTabId = sessions.entries.find { it.value === targetSession }?.key
          if (matchingTabId != null) {
            closeTab(matchingTabId)
          }
        }
      },
      onActivateExtensionTabSession = { targetSession ->
        mainHandler.post {
          val matchingTabId = sessions.entries.find { it.value === targetSession }?.key
          if (matchingTabId != null) {
            selectTab(matchingTabId)
          }
        }
      },
      popupPromptDelegateProvider = { buildPromptDelegate() },
    )

    geckoEngine.inspectorBridge.onFaviconDetected = { session, iconUrl ->
      val tabId = sessions.entries.find { it.value === session }?.key
      if (tabId != null) {
        fetchFaviconForTab(tabId, iconUrl)
      }
    }

    geckoEngine.inspectorBridge.onBrandColorDetected = { session, argb ->
      val tabId = sessions.entries.find { it.value === session }?.key
      if (tabId != null) {
        updateTab(tabId) { it.copy(brandColorArgb = argb) }
      }
    }

    geckoEngine.inspectorBridge.onMediaStateDetected = { session, playingAudio, playingVideo, _ ->
      val tabId = sessions.entries.find { it.value === session }?.key
      if (tabId != null) {
        updateTab(tabId) {
          it.copy(
            hasAudioPlaying = playingAudio,
            hasVideoPlaying = playingVideo,
          )
        }
      }
    }

    geckoEngine.inspectorBridge.onTranslateNodesCollected = { session, reqId, nodes ->
      val req = pendingTranslationRequests.remove(reqId)
      val tabId = req?.first ?: sessions.entries.find { it.value === session }?.key
      val targetLang = req?.second ?: settings.value.preferredTranslateLang
      if (tabId != null) {
        if (nodes.isEmpty()) {
          updateTab(tabId) {
            it.copy(
              translationState = TabTranslationState(
                status = TranslationStatus.ERROR,
                targetLang = targetLang,
                errorMessage = "No se encontró texto traducible",
              ),
            )
          }
        } else {
          viewModelScope.launch {
            PageTranslator.translateSegments(nodes, targetLang)
              .onSuccess { translated ->
                mainHandler.post {
                  geckoEngine.inspectorBridge.applyTranslatedNodes(session, translated)
                }
                updateTab(tabId) {
                  it.copy(
                    translationState = TabTranslationState(
                      status = TranslationStatus.TRANSLATED,
                      targetLang = targetLang,
                      segmentsTranslated = translated.size,
                    ),
                  )
                }
                _snackbars.emit(UndoEvent("Página traducida (${translated.size} bloques)"))
              }
              .onFailure { err ->
                updateTab(tabId) {
                  it.copy(
                    translationState = TabTranslationState(
                      status = TranslationStatus.ERROR,
                      targetLang = targetLang,
                      errorMessage = err.message ?: "Error al traducir",
                    ),
                  )
                }
                _snackbars.emit(UndoEvent("No se pudo traducir: ${err.message ?: "error de red"}"))
              }
          }
        }
      }
    }

    viewModelScope.launch {
      settings.collect { currentSettings ->
        runCatching {
          geckoEngine.applySettings(currentSettings)
          downloadController.updateMaxConcurrentDownloads(currentSettings.maxConcurrentDownloads)
          workspaceStore.setActiveSpace(currentSettings.activeSpaceId)
        }
      }
    }

    viewModelScope.launch {
      geckoEngine.extensionMessage.collect { msg ->
        if (!msg.isNullOrBlank()) {
          _snackbars.emit(UndoEvent(msg))
          geckoEngine.consumeMessage()
        }
      }
    }

    bootstrapInitialTabs()
    loadWebAppIcons()
    scheduleAutoBackup(delayMs = 4000L)
  }

  private fun loadWebAppIcons() {
    viewModelScope.launch(Dispatchers.IO) {
      val apps = workspaceStore.installedWebApps.value
      val map = buildMap<String, Bitmap> {
        apps.forEach { app ->
          runCatching { webAppManager.resolveOrCreateIcon(app) }
            .onSuccess { put(app.id, it) }
        }
      }
      _webAppIcons.value = map
      // Upgrade any fallback icons with real site logos in the background
      apps.filter { !webAppManager.hasRealLogo(it.id) }.forEach { app ->
        runCatching {
          val logo = webAppManager.fetchSiteLogo(app.url)
          if (logo != null) {
            val composed = webAppManager.saveRealAppIcon(app.id, app.title, app.colorHex, logo)
            _webAppIcons.update { it + (app.id to composed) }
          }
        }
      }
    }
  }

  suspend fun fetchStoreLogo(url: String): Bitmap? = webAppManager.fetchSiteLogo(url)

  private fun createExtensionTabSessionResult(url: String, active: Boolean): GeckoResult<GeckoSession> {
    val result = GeckoResult<GeckoSession>()
    val createBlock = {
      val newTabId = UUID.randomUUID().toString()
      val resolved = url.takeIf { it.isNotBlank() && it != "about:blank" }.orEmpty()
      val titleGuess = if (resolved.startsWith("moz-extension://", ignoreCase = true)) {
        "Extensión"
      } else {
        UrlUtils.displayHost(resolved).ifBlank { "Nueva pestaña" }
      }
      val newTab = TabState(
        id = newTabId,
        url = resolved,
        title = titleGuess,
        isPrivate = false,
        isDesktopMode = settings.value.defaultDesktopMode,
        isBitwardenVault = UrlUtils.isBitwardenVaultUrl(resolved, settings.value.bitwardenServerUrl),
        zoomPercent = settings.value.defaultZoomPercent,
        spaceId = settings.value.activeSpaceId,
        lastAccessed = System.currentTimeMillis(),
      )
      _tabs.update { it + newTab }
      if (active) {
        _activeTabId.value = newTabId
        _activeScreen.value = ActiveScreen.Browser
        _isOmniboxFocused.value = false
      }
      val newSession = ensureSession(newTab, openImmediately = false)
      persistNormalTabs()
      result.complete(newSession)
    }
    if (Looper.myLooper() == Looper.getMainLooper()) {
      createBlock()
    } else {
      mainHandler.post { createBlock() }
    }
    return result
  }

  private fun notifyActiveSessionChanged(nextSession: GeckoSession?) {
    val prev = lastActiveSession
    if (prev !== nextSession) {
      lastActiveSession = nextSession
      geckoEngine.onSessionActivated(prev, nextSession)
      geckoEngine.inspectorBridge.onSessionActivated(nextSession)
    } else if (nextSession != null) {
      geckoEngine.onSessionActivated(null, nextSession)
      geckoEngine.inspectorBridge.onSessionActivated(nextSession)
    }
  }

  private fun bootstrapInitialTabs() {
    if (initializedTabs) return
    initializedTabs = true
    viewModelScope.launch {
      runCatching {
        if (localRepo.isUserDataEmpty()) {
          val snapshot = backupManager.loadInternalBackupIfPresent()
          if (snapshot != null && (snapshot.bookmarks.isNotEmpty() || snapshot.savedTabs.isNotEmpty() || snapshot.history.isNotEmpty() || snapshot.favorites.isNotEmpty() || snapshot.tabGroups.isNotEmpty())) {
            settingsRepo.restoreAllSettings(snapshot.settings)
            localRepo.restoreBackupData(
              bookmarks = snapshot.bookmarks,
              history = snapshot.history,
              downloads = snapshot.downloads,
              savedTabs = snapshot.savedTabs,
            )
            workspaceStore.restoreWorkspace(
              groups = snapshot.tabGroups,
              assignments = snapshot.tabGroupAssignments,
              favorites = snapshot.favorites,
              recentSearches = snapshot.recentSearches,
              installedWebApps = snapshot.installedWebApps,
              spaces = snapshot.spaces,
              spaceFavorites = snapshot.spaceFavorites,
              siteRules = snapshot.siteRules,
            )
            loadWebAppIcons()
          }
        }

        val saved = if (settings.value.restoreTabs) localRepo.loadSavedTabs() else emptyList()
        if (saved.isNotEmpty()) {
          val restored = saved.map { entity ->
            TabState(
              id = entity.id,
              url = entity.url,
              title = entity.title.ifBlank { "Nueva pestaña" },
              isPrivate = false,
              isDesktopMode = entity.isDesktopMode,
              isBitwardenVault = UrlUtils.isBitwardenVaultUrl(entity.url, settings.value.bitwardenServerUrl),
              zoomPercent = settings.value.defaultZoomPercent,
              lastAccessed = entity.lastAccessed,
              groupId = workspaceStore.groupIdForTab(entity.id),
              isPinned = entity.isPinned,
              spaceId = entity.spaceId.ifBlank { KomaSpace.DEFAULT_SPACE_ID },
              isMuted = entity.isMuted,
            )
          }
          _tabs.value = restored
          val targetActive = saved.firstOrNull { it.isActive }?.id ?: restored.first().id
          _activeTabId.value = targetActive
          restored.firstOrNull { it.id == targetActive }?.let { activeTab ->
            if (!activeTab.isHomePage) {
              ensureSession(activeTab).loadUri(activeTab.url)
            }
          }
        } else {
          createNewTab(url = "", isPrivate = false, focus = true)
        }
      }.onFailure {
        if (_tabs.value.isEmpty()) {
          createNewTab(url = "", isPrivate = false, focus = true)
        }
      }
    }
  }

  fun currentTab(): TabState? = _tabs.value.find { it.id == _activeTabId.value }

  fun activeSession(): GeckoSession? {
    val tab = currentTab() ?: return null
    if (tab.isHomePage) return null
    return ensureSession(tab)
  }

  fun sessionForTab(tabId: String): GeckoSession? {
    val tab = _tabs.value.find { it.id == tabId } ?: return null
    if (tab.isHomePage) return null
    return ensureSession(tab)
  }

  private fun ensureSession(tab: TabState, openImmediately: Boolean = true): GeckoSession {
    sessions[tab.id]?.let { return it }
    val session = geckoEngine.createSession(
      isPrivate = tab.isPrivate,
      desktopMode = tab.isDesktopMode,
      openImmediately = openImmediately,
    )
    attachSessionDelegates(tab.id, tab.isPrivate, session)
    sessions[tab.id] = session
    if (tab.isMuted) {
      geckoEngine.inspectorBridge.setSessionMuted(session, true)
    }
    if (tab.zoomPercent != 100) {
      geckoEngine.inspectorBridge.setSessionZoom(session, tab.zoomPercent)
    }
    if (openImmediately && tab.id == _activeTabId.value) {
      notifyActiveSessionChanged(session)
    }
    return session
  }

  private fun handleExternalNavigationRequest(
    targetUri: String,
    sourceUrl: String,
    hasUserGesture: Boolean,
    tabDesktopMode: Boolean,
  ): GeckoResult<AllowOrDeny> {
    val host = UrlUtils.displayHost(sourceUrl).ifBlank { UrlUtils.displayHost(targetUri) }
    val rule = if (host.isNotBlank()) workspaceStore.ruleForHost(host) else null
    val decision = ExternalAppGuard.evaluateNavigation(
      targetUrl = targetUri,
      sourceUrl = sourceUrl,
      isUserGesture = hasUserGesture,
      tabDesktopMode = tabDesktopMode,
      settings = settings.value,
      siteRule = rule,
    )
    return when (decision) {
      ExternalAppGuard.InterceptDecision.AllowInBrowser -> GeckoResult.fromValue(AllowOrDeny.ALLOW)
      is ExternalAppGuard.InterceptDecision.BlockSilently -> {
        viewModelScope.launch { _snackbars.emit(UndoEvent(decision.reasonMessage)) }
        GeckoResult.fromValue(AllowOrDeny.DENY)
      }
      is ExternalAppGuard.InterceptDecision.LaunchExternal -> {
        val launched = ExternalAppGuard.launchExternalUri(getApplication(), decision.url)
        if (!launched) {
          viewModelScope.launch { _snackbars.emit(UndoEvent("No se pudo abrir en aplicación externa")) }
        }
        GeckoResult.fromValue(AllowOrDeny.DENY)
      }
      is ExternalAppGuard.InterceptDecision.AskUser -> {
        val result = GeckoResult<AllowOrDeny>()
        _pendingExternalApp.value = PendingExternalAppPrompt(
          url = decision.url,
          sourceHost = decision.sourceHost,
          isPlayStore = decision.isPlayStore,
          onDecision = { allow, ruleMode, durationMinutes ->
            _pendingExternalApp.value = null
            if (ruleMode != null && decision.sourceHost.isNotBlank()) {
              val existing = workspaceStore.ruleForHost(decision.sourceHost)
                ?: SiteRule(host = decision.sourceHost)
              val until = if (ruleMode == ExternalAppRuleMode.ALLOW_TEMPORARY ||
                ruleMode == ExternalAppRuleMode.BLOCK_TEMPORARY
              ) {
                System.currentTimeMillis() + durationMinutes.coerceAtLeast(1) * 60_000L
              } else {
                0L
              }
              workspaceStore.upsertSiteRule(
                existing.copy(
                  externalAppMode = ruleMode,
                  externalAppUntilMillis = until,
                ),
              )
            }
            if (allow) {
              val ok = ExternalAppGuard.launchExternalUri(getApplication(), decision.url)
              if (!ok) {
                viewModelScope.launch { _snackbars.emit(UndoEvent("No se encontró aplicación para abrir")) }
              }
            }
            result.complete(AllowOrDeny.DENY)
          },
        )
        result
      }
    }
  }

  private fun attachSessionDelegates(tabId: String, isPrivate: Boolean, session: GeckoSession) {
    session.navigationDelegate = object : GeckoSession.NavigationDelegate {
      override fun onLoadRequest(
        s: GeckoSession,
        request: GeckoSession.NavigationDelegate.LoadRequest,
      ): GeckoResult<AllowOrDeny> {
        val tab = _tabs.value.find { it.id == tabId }
        return handleExternalNavigationRequest(
          targetUri = request.uri,
          sourceUrl = tab?.url.orEmpty(),
          hasUserGesture = request.hasUserGesture,
          tabDesktopMode = tab?.isDesktopMode == true,
        )
      }

      override fun onLocationChange(
        s: GeckoSession,
        url: String?,
        perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
        hasUserGesture: Boolean,
      ) {
        val resolvedUrl = url.orEmpty()
        val currentTab = _tabs.value.find { it.id == tabId }
        if (_activeTabId.value == tabId && lastActiveSession !== s) {
          notifyActiveSessionChanged(s)
        }
        val prevHost = UrlUtils.displayHost(currentTab?.url.orEmpty())
        val nextHost = UrlUtils.displayHost(resolvedUrl)
        val hostChanged = prevHost.isNotBlank() && nextHost.isNotBlank() && prevHost != nextHost
        if (resolvedUrl == "about:blank" || hostChanged) {
          _tabFavicons.update { it - tabId }
          if (resolvedUrl == "about:blank") {
            _tabThumbnails.update { it - tabId }
          }
        }
        val rule = if (nextHost.isNotBlank()) workspaceStore.ruleForHost(nextHost) else null
        if (rule != null) {
          when (rule.desktopMode) {
            SiteRuleTriState.ALLOW -> s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
            SiteRuleTriState.DENY -> s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            SiteRuleTriState.DEFAULT -> Unit
          }
          rule.customZoomPercent?.let { z ->
            geckoEngine.inspectorBridge.setSessionZoom(s, z)
          }
        }
        geckoEngine.inspectorBridge.setSessionMaterialYouOverride(
          s,
          rule?.materialYouWeb ?: SiteRuleTriState.DEFAULT,
        )
        val effectiveDesktop = when (rule?.desktopMode) {
          SiteRuleTriState.ALLOW -> true
          SiteRuleTriState.DENY -> false
          else -> currentTab?.isDesktopMode ?: settings.value.defaultDesktopMode
        }
        val effectiveZoom = rule?.customZoomPercent ?: currentTab?.zoomPercent ?: settings.value.defaultZoomPercent
        val detected = UrlUtils.detectAmoExtension(resolvedUrl)
        val isVault = UrlUtils.isBitwardenVaultUrl(resolvedUrl, settings.value.bitwardenServerUrl)
        updateTab(tabId) {
          it.copy(
            url = if (resolvedUrl == "about:blank") "" else resolvedUrl,
            isSecure = resolvedUrl.startsWith("https://", ignoreCase = true),
            isBitwardenVault = isVault,
            isDesktopMode = effectiveDesktop,
            zoomPercent = effectiveZoom,
            detectedAmoXpiUrl = detected?.first,
            detectedAmoTitle = detected?.second,
            loadError = null,
            brandColorArgb = if (hostChanged || resolvedUrl == "about:blank") null else it.brandColorArgb,
            translationState = TabTranslationState(),
            hasAudioPlaying = false,
            hasVideoPlaying = false,
            isMediaFullscreen = false,
            lastAccessed = System.currentTimeMillis(),
          )
        }
        if (!isPrivate && resolvedUrl.startsWith("http")) {
          val currentTitle = _tabs.value.find { it.id == tabId }?.title.orEmpty()
          viewModelScope.launch {
            localRepo.recordVisit(currentTitle, resolvedUrl)
          }
        }
        persistNormalTabs()
      }

      override fun onCanGoBack(s: GeckoSession, canGoBack: Boolean) {
        updateTab(tabId) { it.copy(canGoBack = canGoBack) }
      }

      override fun onCanGoForward(s: GeckoSession, canGoForward: Boolean) {
        updateTab(tabId) { it.copy(canGoForward = canGoForward) }
      }

      override fun onNewSession(s: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
        val parentTab = _tabs.value.find { it.id == tabId }
        val effectiveTabDesktop = (parentTab?.isDesktopMode == true) ||
          settings.value.desktopModeEnabled ||
          settings.value.defaultDesktopMode
        if (ExternalAppGuard.isExternalAppTarget(uri)) {
          handleExternalNavigationRequest(
            targetUri = uri,
            sourceUrl = parentTab?.url.orEmpty(),
            hasUserGesture = true,
            tabDesktopMode = effectiveTabDesktop,
          )
          return null
        }
        val newTabId = UUID.randomUUID().toString()
        val newTab = TabState(
          id = newTabId,
          url = uri,
          title = UrlUtils.displayHost(uri).ifBlank { "Nueva pestaña" },
          isPrivate = isPrivate,
          isDesktopMode = effectiveTabDesktop,
          isBitwardenVault = UrlUtils.isBitwardenVaultUrl(uri, settings.value.bitwardenServerUrl),
          zoomPercent = settings.value.defaultZoomPercent,
          spaceId = settings.value.activeSpaceId,
          lastAccessed = System.currentTimeMillis(),
        )
        _tabs.update { it + newTab }
        _activeTabId.value = newTabId
        val newSession = ensureSession(newTab, openImmediately = false)
        persistNormalTabs()
        return GeckoResult.fromValue(newSession)
      }

      override fun onLoadError(
        s: GeckoSession,
        uri: String?,
        error: org.mozilla.geckoview.WebRequestError,
      ): GeckoResult<String>? {
        updateTab(tabId) {
          it.copy(
            isLoading = false,
            loadError = "No se pudo cargar ${uri.orEmpty()} (${error.code})",
          )
        }
        return null
      }
    }

    session.contentDelegate = object : GeckoSession.ContentDelegate {
      override fun onTitleChange(s: GeckoSession, title: String?) {
        val clean = title?.takeIf { it.isNotBlank() } ?: return
        updateTab(tabId) { it.copy(title = clean) }
        persistNormalTabs()
      }

      override fun onCloseRequest(s: GeckoSession) {
        closeTab(tabId)
      }

      override fun onContextMenu(
        s: GeckoSession,
        screenX: Int,
        screenY: Int,
        element: GeckoSession.ContentDelegate.ContextElement,
      ) {
        val link = element.linkUri?.takeIf { it.isNotBlank() }
        val src = element.srcUri?.takeIf { it.isNotBlank() }
        val hasBitwarden = extensions.value.any {
          it.id == ExtensionCatalog.BITWARDEN_ID && it.enabled && it.installStatus == com.example.data.ExtensionInstallStatus.READY
        }
        if (link == null && src == null && !hasBitwarden) return
        val heading = element.title?.takeIf { it.isNotBlank() }
          ?: element.textContent?.takeIf { it.isNotBlank() }?.take(48)
          ?: link?.let { UrlUtils.displayHost(it) }
          ?: if (hasBitwarden) "Opciones de página y relleno" else "Opciones"
        _pendingContextMenu.value = PendingContextMenu(
          title = heading,
          linkUrl = link,
          srcUrl = src,
          showBitwardenAction = hasBitwarden,
          onOpenInNewTab = {
            _pendingContextMenu.value = null
            (link ?: src)?.let { createNewTab(url = it, isPrivate = isPrivate, focus = true) }
          },
          onOpenPrivateTab = {
            _pendingContextMenu.value = null
            (link ?: src)?.let { createNewTab(url = it, isPrivate = true, focus = true) }
          },
          onOpenBitwardenPopup = {
            _pendingContextMenu.value = null
            openExtensionPopup(ExtensionCatalog.BITWARDEN_ID)
          },
          onDismiss = { _pendingContextMenu.value = null },
        )
      }

      override fun onExternalResponse(s: GeckoSession, response: WebResponse) {
        val uri = response.uri
        if (uri.isNotBlank()) {
          val guessedFileName = URLUtil.guessFileName(
            uri,
            response.headers["Content-Disposition"],
            response.headers["Content-Type"],
          )
          if (guessedFileName.endsWith(".xpi", ignoreCase = true) ||
            response.headers["Content-Type"]?.contains("xpinstall", ignoreCase = true) == true
          ) {
            geckoEngine.installFromUrl(uri)
            return
          }
          val contentLength = response.headers["Content-Length"]?.toLongOrNull() ?: -1L
          val mimeType = response.headers["Content-Type"] ?: "application/octet-stream"
          if (settings.value.confirmDownloads) {
            _pendingDownloadConfirm.value = PendingDownloadConfirm(
              url = uri,
              fileName = guessedFileName,
              mimeType = mimeType,
              contentLength = contentLength,
              onConfirm = {
                _pendingDownloadConfirm.value = null
                enqueueDownload(uri, guessedFileName, mimeType, contentLength)
              },
              onCancel = { _pendingDownloadConfirm.value = null },
            )
          } else {
            enqueueDownload(
              url = uri,
              fileName = guessedFileName,
              mimeType = mimeType,
              contentLength = contentLength,
            )
          }
        }
      }
    }

    session.progressDelegate = object : GeckoSession.ProgressDelegate {
      override fun onProgressChange(s: GeckoSession, progress: Int) {
        updateTab(tabId) {
          it.copy(progress = progress, isLoading = progress in 1..99)
        }
      }

      override fun onPageStart(s: GeckoSession, url: String) {
        updateTab(tabId) {
          it.copy(
            isLoading = true,
            progress = 10,
            trackersBlocked = 0,
            loadError = null,
          )
        }
      }

      override fun onPageStop(s: GeckoSession, success: Boolean) {
        updateTab(tabId) { it.copy(isLoading = false, progress = if (success) 100 else 0) }
        if (success) {
          geckoEngine.inspectorBridge.applyStoredZoom(s)
          mainHandler.postDelayed({
            if (_activeScreen.value == ActiveScreen.Browser && _activeTabId.value == tabId) {
              captureCurrentTabThumbnail()
            }
          }, 160L)
          if (_tabFavicons.value[tabId] == null) {
            val tabUrl = _tabs.value.find { it.id == tabId }?.url.orEmpty()
            val parsed = runCatching { Uri.parse(tabUrl) }.getOrNull()
            val scheme = parsed?.scheme
            val authority = parsed?.authority
            if ((scheme == "http" || scheme == "https") && !authority.isNullOrBlank()) {
              fetchFaviconForTab(tabId, "$scheme://$authority/favicon.ico")
            }
          }
        }
      }

      override fun onSecurityChange(
        s: GeckoSession,
        securityInfo: GeckoSession.ProgressDelegate.SecurityInformation,
      ) {
        val info = SecurityInfo(
          isSecure = securityInfo.isSecure,
          host = securityInfo.host.orEmpty(),
          issuer = securityInfo.certificate?.issuerX500Principal?.name.orEmpty(),
          protocol = securityInfo.securityMode.toString(),
        )
        updateTab(tabId) { it.copy(isSecure = securityInfo.isSecure, securityInfo = info) }
      }
    }

    session.contentBlockingDelegate = object : ContentBlocking.Delegate {
      override fun onContentBlocked(s: GeckoSession, event: ContentBlocking.BlockEvent) {
        updateTab(tabId) { it.copy(trackersBlocked = it.trackersBlocked + 1) }
      }
    }

    session.permissionDelegate = buildPermissionDelegate()
    session.mediaSessionDelegate = buildMediaSessionDelegate(tabId)
    session.promptDelegate = buildPromptDelegate()
  }

  private fun buildPermissionDelegate(): GeckoSession.PermissionDelegate =
    object : GeckoSession.PermissionDelegate {
      override fun onAndroidPermissionsRequest(
        s: GeckoSession,
        permissions: Array<out String>?,
        callback: GeckoSession.PermissionDelegate.Callback,
      ) {
        val appCtx = getApplication<Application>()
        val granted = permissions.orEmpty().all { perm ->
          ContextCompat.checkSelfPermission(appCtx, perm) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) callback.grant() else callback.reject()
      }

      override fun onContentPermissionRequest(
        s: GeckoSession,
        perm: GeckoSession.PermissionDelegate.ContentPermission,
      ): GeckoResult<Int> {
        when (perm.permission) {
          GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_AUDIBLE -> {
            val allow = settings.value.autoplayPolicy == AutoplayPolicy.ALLOW
            return GeckoResult.fromValue(
              if (allow) GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
              else GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY,
            )
          }
          GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE -> {
            val allow = settings.value.autoplayPolicy != AutoplayPolicy.BLOCK
            return GeckoResult.fromValue(
              if (allow) GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
              else GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY,
            )
          }
        }

        val webType = when (perm.permission) {
          GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION -> WebPermissionType.LOCATION
          GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION -> WebPermissionType.NOTIFICATIONS
          else -> return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
        }
        val host = UrlUtils.displayHost(perm.uri).ifBlank { "este sitio" }
        val existingRule = workspaceStore.ruleForHost(host)
        val decision = when (webType) {
          WebPermissionType.LOCATION -> existingRule?.location ?: PermissionDecision.ASK
          WebPermissionType.NOTIFICATIONS -> existingRule?.notifications ?: PermissionDecision.ASK
          else -> PermissionDecision.ASK
        }
        return when (decision) {
          PermissionDecision.ALLOW -> GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
          PermissionDecision.DENY -> GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
          PermissionDecision.ASK -> {
            val res = GeckoResult<Int>()
            _pendingWebPermission.value = PendingWebPermissionPrompt(
              host = host,
              permissionType = webType,
              uri = perm.uri,
              onDecision = { allow, rememberForSite ->
                _pendingWebPermission.value = null
                if (rememberForSite && host != "este sitio") {
                  val base = workspaceStore.ruleForHost(host) ?: SiteRule(host = host)
                  val d = if (allow) PermissionDecision.ALLOW else PermissionDecision.DENY
                  workspaceStore.upsertSiteRule(
                    when (webType) {
                      WebPermissionType.LOCATION -> base.copy(location = d)
                      WebPermissionType.NOTIFICATIONS -> base.copy(notifications = d)
                      else -> base
                    },
                  )
                }
                res.complete(
                  if (allow) GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                  else GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY,
                )
              },
            )
            res
          }
        }
      }

      override fun onMediaPermissionRequest(
        s: GeckoSession,
        uri: String,
        video: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
        audio: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
        callback: GeckoSession.PermissionDelegate.MediaCallback,
      ) {
        val host = UrlUtils.displayHost(uri).ifBlank { "este sitio" }
        val rule = workspaceStore.ruleForHost(host)
        val needsVideo = !video.isNullOrEmpty()
        val needsAudio = !audio.isNullOrEmpty()
        val camDec = if (needsVideo) (rule?.camera ?: PermissionDecision.ASK) else PermissionDecision.ALLOW
        val micDec = if (needsAudio) (rule?.microphone ?: PermissionDecision.ASK) else PermissionDecision.ALLOW

        if (camDec == PermissionDecision.DENY || micDec == PermissionDecision.DENY) {
          callback.reject()
          return
        }
        if (camDec == PermissionDecision.ALLOW && micDec == PermissionDecision.ALLOW) {
          callback.grant(video?.firstOrNull(), audio?.firstOrNull())
          return
        }
        val promptType = if (needsVideo) WebPermissionType.CAMERA else WebPermissionType.MICROPHONE
        _pendingWebPermission.value = PendingWebPermissionPrompt(
          host = host,
          permissionType = promptType,
          uri = uri,
          onDecision = { allow, rememberForSite ->
            _pendingWebPermission.value = null
            if (rememberForSite && host != "este sitio") {
              val base = workspaceStore.ruleForHost(host) ?: SiteRule(host = host)
              val d = if (allow) PermissionDecision.ALLOW else PermissionDecision.DENY
              workspaceStore.upsertSiteRule(
                base.copy(
                  camera = if (needsVideo) d else base.camera,
                  microphone = if (needsAudio) d else base.microphone,
                ),
              )
            }
            if (allow) {
              callback.grant(video?.firstOrNull(), audio?.firstOrNull())
            } else {
              callback.reject()
            }
          },
        )
      }
    }

  private fun buildMediaSessionDelegate(tabId: String): GeckoMediaSession.Delegate =
    object : GeckoMediaSession.Delegate {
      override fun onPlay(s: GeckoSession, mediaSession: GeckoMediaSession) {
        updateTab(tabId) { it.copy(hasAudioPlaying = true) }
      }

      override fun onPause(s: GeckoSession, mediaSession: GeckoMediaSession) {
        updateTab(tabId) { it.copy(hasAudioPlaying = false) }
      }

      override fun onStop(s: GeckoSession, mediaSession: GeckoMediaSession) {
        updateTab(tabId) { it.copy(hasAudioPlaying = false, isMediaFullscreen = false) }
      }

      override fun onFullscreen(
        s: GeckoSession,
        mediaSession: GeckoMediaSession,
        enabled: Boolean,
        meta: GeckoMediaSession.ElementMetadata?,
      ) {
        updateTab(tabId) { it.copy(isMediaFullscreen = enabled, hasVideoPlaying = enabled || it.hasVideoPlaying) }
      }
    }

  private fun buildPromptDelegate(): GeckoSession.PromptDelegate = object : GeckoSession.PromptDelegate {
    override fun onFilePrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.FilePrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      val isMultiple = prompt.type == GeckoSession.PromptDelegate.FilePrompt.Type.MULTIPLE
      val isFolder = prompt.type == GeckoSession.PromptDelegate.FilePrompt.Type.FOLDER
      val accepted = prompt.mimeTypes?.filter { it.isNotBlank() }?.toTypedArray() ?: emptyArray()
      val appCtx = getApplication<Application>()
      _pendingFileUpload.value = PendingFileUploadRequest(
        title = prompt.title?.takeIf { it.isNotBlank() }
          ?: when {
            isFolder -> "Seleccionar carpeta"
            isMultiple -> "Seleccionar archivos"
            else -> "Subir archivo"
          },
        isMultiple = isMultiple,
        isFolder = isFolder,
        mimeTypes = accepted,
        onSelectUris = { uris ->
          _pendingFileUpload.value = null
          if (uris.isEmpty()) {
            result.complete(prompt.dismiss())
          } else if (isMultiple && !isFolder) {
            result.complete(prompt.confirm(appCtx, uris.toTypedArray()))
          } else {
            result.complete(prompt.confirm(appCtx, uris.first()))
          }
        },
        onCancel = {
          _pendingFileUpload.value = null
          result.complete(prompt.dismiss())
        },
      )
      return result
    }

    override fun onChoicePrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.ChoicePrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      val flatItems = buildList {
        prompt.choices.orEmpty().forEach { choice ->
          if (choice.separator) return@forEach
          val nested = choice.items
          if (!nested.isNullOrEmpty()) {
            if (!choice.label.isNullOrBlank()) {
              add(
                PendingChoiceItem(
                  id = choice.id,
                  label = choice.label,
                  selected = false,
                  disabled = true,
                  isGroupHeader = true,
                  choiceRef = null,
                ),
              )
            }
            nested.forEach { child ->
              if (!child.separator) {
                add(
                  PendingChoiceItem(
                    id = child.id,
                    label = child.label.orEmpty(),
                    selected = child.selected,
                    disabled = child.disabled,
                    isGroupHeader = false,
                    choiceRef = child,
                  ),
                )
              }
            }
          } else {
            add(
              PendingChoiceItem(
                id = choice.id,
                label = choice.label.orEmpty(),
                selected = choice.selected,
                disabled = choice.disabled,
                isGroupHeader = false,
                choiceRef = choice,
              ),
            )
          }
        }
      }
      val isMultiple = prompt.type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE
      _pendingChoicePrompt.value = PendingChoicePrompt(
        title = prompt.title?.takeIf { it.isNotBlank() }
          ?: prompt.message?.takeIf { it.isNotBlank() }
          ?: "Seleccionar opción",
        isMultiple = isMultiple,
        items = flatItems,
        onSelectSingle = { selected ->
          _pendingChoicePrompt.value = null
          result.complete(prompt.confirm(selected))
        },
        onSelectMultiple = { selectedList ->
          _pendingChoicePrompt.value = null
          result.complete(prompt.confirm(selectedList.toTypedArray()))
        },
        onCancel = {
          _pendingChoicePrompt.value = null
          result.complete(prompt.dismiss())
        },
      )
      return result
    }

    override fun onAlertPrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.AlertPrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      _pendingWebDialog.value = PendingWebPromptDialog(
        title = prompt.title?.takeIf { it.isNotBlank() } ?: "Aviso",
        message = prompt.message.orEmpty(),
        onConfirm = {
          _pendingWebDialog.value = null
          result.complete(prompt.dismiss())
        },
        onCancel = {
          _pendingWebDialog.value = null
          result.complete(prompt.dismiss())
        },
      )
      return result
    }

    override fun onButtonPrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.ButtonPrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      _pendingWebDialog.value = PendingWebPromptDialog(
        title = prompt.title?.takeIf { it.isNotBlank() } ?: "Confirmación",
        message = prompt.message.orEmpty(),
        isConfirm = true,
        onConfirm = {
          _pendingWebDialog.value = null
          result.complete(prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.POSITIVE))
        },
        onCancel = {
          _pendingWebDialog.value = null
          result.complete(prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.NEGATIVE))
        },
      )
      return result
    }

    override fun onTextPrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.TextPrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      _pendingWebDialog.value = PendingWebPromptDialog(
        title = prompt.title?.takeIf { it.isNotBlank() } ?: "Entrada",
        message = prompt.message.orEmpty(),
        isConfirm = true,
        hasInput = true,
        defaultInput = prompt.defaultValue.orEmpty(),
        onConfirm = { value ->
          _pendingWebDialog.value = null
          result.complete(prompt.confirm(value.orEmpty()))
        },
        onCancel = {
          _pendingWebDialog.value = null
          result.complete(prompt.dismiss())
        },
      )
      return result
    }

    override fun onBeforeUnloadPrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.BeforeUnloadPrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
      _pendingWebDialog.value = PendingWebPromptDialog(
        title = prompt.title?.takeIf { it.isNotBlank() } ?: "¿Salir de la página?",
        message = "Es posible que los cambios no guardados se pierdan.",
        isConfirm = true,
        onConfirm = {
          _pendingWebDialog.value = null
          result.complete(prompt.confirm(AllowOrDeny.ALLOW))
        },
        onCancel = {
          _pendingWebDialog.value = null
          result.complete(prompt.confirm(AllowOrDeny.DENY))
        },
      )
      return result
    }

    override fun onPopupPrompt(
      s: GeckoSession,
      prompt: GeckoSession.PromptDelegate.PopupPrompt,
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
      val decision = if (settings.value.blockPopups) AllowOrDeny.DENY else AllowOrDeny.ALLOW
      return GeckoResult.fromValue(prompt.confirm(decision))
    }
  }

  private fun isRawSearchQuery(input: String): Boolean {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return false
    if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true) ||
      trimmed.startsWith("about:", ignoreCase = true) ||
      trimmed.startsWith("moz-extension://", ignoreCase = true) ||
      trimmed.startsWith("koma://", ignoreCase = true)
    ) {
      return false
    }
    return trimmed.contains(' ') || !trimmed.contains('.')
  }

  fun navigateTo(input: String, tabId: String = _activeTabId.value) {
    val trimmedInput = input.trim()
    if (trimmedInput.equals("koma://bitwarden", ignoreCase = true)) {
      openBitwardenVault()
      return
    }
    if (trimmedInput.equals(WorkspaceStore.DEX_STORE_EXTENSIONS_URL, ignoreCase = true)) {
      if (settings.value.desktopModeEnabled) {
        openToolInDesktop(DesktopToolType.STORE)
      } else {
        openDexStoreExtensions()
      }
      return
    }
    val resolved = UrlUtils.resolveInput(input, settings.value.resolveSearchTemplate())
    if (resolved.isBlank()) return
    val tab = _tabs.value.find { it.id == tabId } ?: return
    if (!tab.isPrivate && settings.value.saveRecentSearches && isRawSearchQuery(input)) {
      workspaceStore.recordSearch(input)
      scheduleAutoBackup()
    }
    val session = ensureSession(tab)
    updateTab(tabId) {
      it.copy(
        url = resolved,
        title = UrlUtils.displayHost(resolved).ifBlank { resolved },
        isLoading = true,
        progress = 10,
        loadError = null,
        isBitwardenVault = UrlUtils.isBitwardenVaultUrl(resolved, settings.value.bitwardenServerUrl),
        lastAccessed = System.currentTimeMillis(),
      )
    }
    _isOmniboxFocused.value = false
    _activeScreen.value = ActiveScreen.Browser
    session.loadUri(resolved)
    persistNormalTabs()
  }

  fun navigateToWithEngine(input: String, engineId: String) {
    val preset = SearchEnginePreset.entries.find { it.id == engineId } ?: SearchEnginePreset.DUCKDUCKGO
    val template = if (preset == SearchEnginePreset.CUSTOM && settings.value.customSearchTemplate.contains("%s")) {
      settings.value.customSearchTemplate
    } else {
      preset.searchTemplate
    }
    updateSearchEngine(engineId, null)
    val resolved = UrlUtils.resolveInput(input, template)
    if (resolved.isBlank()) return
    val tabId = _activeTabId.value
    val tab = _tabs.value.find { it.id == tabId } ?: return
    if (!tab.isPrivate && settings.value.saveRecentSearches && isRawSearchQuery(input)) {
      workspaceStore.recordSearch(input)
      scheduleAutoBackup()
    }
    val session = ensureSession(tab)
    updateTab(tabId) {
      it.copy(
        url = resolved,
        title = UrlUtils.displayHost(resolved).ifBlank { resolved },
        isLoading = true,
        progress = 10,
        loadError = null,
        isBitwardenVault = UrlUtils.isBitwardenVaultUrl(resolved, settings.value.bitwardenServerUrl),
        lastAccessed = System.currentTimeMillis(),
      )
    }
    _isOmniboxFocused.value = false
    _activeScreen.value = ActiveScreen.Browser
    session.loadUri(resolved)
    persistNormalTabs()
  }

  fun openExternalUrl(url: String) {
    val trimmed = url.trim()
    if (trimmed.equals("koma://bitwarden", ignoreCase = true)) {
      openBitwardenVault()
      return
    }
    if (trimmed.equals(WorkspaceStore.DEX_STORE_EXTENSIONS_URL, ignoreCase = true)) {
      if (settings.value.desktopModeEnabled) {
        openToolInDesktop(DesktopToolType.STORE)
      } else {
        openDexStoreExtensions()
      }
      return
    }
    val resolved = UrlUtils.resolveInput(url, settings.value.resolveSearchTemplate())
    if (resolved.isBlank()) return
    createNewTab(url = resolved, isPrivate = false, focus = true)
    _activeScreen.value = ActiveScreen.Browser
  }

  fun openBitwardenVault() {
    val serverUrl = UrlUtils.normalizeServerUrl(settings.value.bitwardenServerUrl)
    _showMenuSheet.value = false
    _showExtensionsMenu.value = false
    _isOmniboxFocused.value = false
    _activeScreen.value = ActiveScreen.Browser
    if (settings.value.desktopModeEnabled) {
      val existingDesktop = _tabs.value.firstOrNull {
        !it.isPrivate && (it.isBitwardenVault || UrlUtils.isBitwardenVaultUrl(it.url, serverUrl))
      }
      if (existingDesktop != null) {
        openTabInDesktop(existingDesktop.id)
      } else {
        createNewTab(url = serverUrl, isPrivate = false, focus = true, markBitwarden = true)
        if (_activeTabId.value.isNotBlank()) {
          openTabInDesktop(_activeTabId.value)
        }
      }
      return
    }
    val existing = _tabs.value.firstOrNull {
      !it.isPrivate && (it.isBitwardenVault || UrlUtils.isBitwardenVaultUrl(it.url, serverUrl))
    }
    if (existing != null) {
      selectTab(existing.id)
    } else {
      createNewTab(url = serverUrl, isPrivate = false, focus = true, markBitwarden = true)
    }
  }

  fun openBitwardenExtension() {
    _showMenuSheet.value = false
    _showExtensionsMenu.value = false
    val bw = extensions.value.find { it.id == ExtensionCatalog.BITWARDEN_ID }
    val onRealPage = currentTab()?.isHomePage == false
    if (onRealPage && bw?.installStatus == com.example.data.ExtensionInstallStatus.READY && bw.enabled) {
      geckoEngine.openExtensionPopupById(ExtensionCatalog.BITWARDEN_ID, openAsPage = false)
      viewModelScope.launch {
        kotlinx.coroutines.delay(350L)
        if (geckoEngine.activePopup.value == null && _activeScreen.value == ActiveScreen.Browser) {
          openBitwardenVault()
        }
      }
    } else {
      openBitwardenVault()
    }
  }

  fun createNewTab(
    url: String = "",
    isPrivate: Boolean = false,
    focus: Boolean = true,
    markBitwarden: Boolean = false,
    groupId: String? = null,
  ) {
    if (focus && _activeScreen.value == ActiveScreen.Browser) {
      captureCurrentTabThumbnail()
    }
    val newId = UUID.randomUUID().toString()
    val resolvedUrl = if (url.isNotBlank()) UrlUtils.resolveInput(url, settings.value.resolveSearchTemplate()) else ""
    val tab = TabState(
      id = newId,
      url = resolvedUrl,
      title = if (markBitwarden) "Bóveda Bitwarden"
      else if (resolvedUrl.startsWith("moz-extension://", ignoreCase = true)) "Extensión"
      else if (resolvedUrl.isBlank()) "Nueva pestaña"
      else UrlUtils.displayHost(resolvedUrl),
      isPrivate = isPrivate,
      isDesktopMode = settings.value.defaultDesktopMode,
      isBitwardenVault = markBitwarden || UrlUtils.isBitwardenVaultUrl(resolvedUrl, settings.value.bitwardenServerUrl),
      zoomPercent = settings.value.defaultZoomPercent,
      lastAccessed = System.currentTimeMillis(),
      groupId = groupId,
      spaceId = settings.value.activeSpaceId,
    )
    if (groupId != null) {
      workspaceStore.assignTab(newId, groupId)
    }
    _tabs.update { it + tab }
    if (focus) {
      _activeTabId.value = newId
      _activeScreen.value = ActiveScreen.Browser
      _isOmniboxFocused.value = false
    }
    if (resolvedUrl.isNotBlank()) {
      val s = ensureSession(tab)
      if (focus) notifyActiveSessionChanged(s)
      s.loadUri(resolvedUrl)
    } else if (focus) {
      notifyActiveSessionChanged(null)
    }
    persistNormalTabs()
  }

  fun selectTab(tabId: String) {
    val tab = _tabs.value.find { it.id == tabId } ?: return
    if (_activeScreen.value == ActiveScreen.Browser && _activeTabId.value != tabId) {
      captureCurrentTabThumbnail()
    }
    _activeTabId.value = tabId
    _activeScreen.value = ActiveScreen.Browser
    _findState.value = FindInPageState()
    if (!tab.isHomePage && sessions[tabId] == null) {
      ensureSession(tab).loadUri(tab.url)
    }
    notifyActiveSessionChanged(if (tab.isHomePage) null else sessions[tabId])
    updateTab(tabId) { it.copy(lastAccessed = System.currentTimeMillis()) }
    persistNormalTabs()
  }

  fun closeTab(tabId: String) {
    val currentList = _tabs.value
    val index = currentList.indexOfFirst { it.id == tabId }
    if (index < 0) return
    val removed = currentList[index]
    lastClosedTab = removed to index
    _canReopenClosedTab.value = true
    _tabThumbnails.update { it - tabId }
    _tabFavicons.update { it - tabId }
    sessions.remove(tabId)?.let { removedSession ->
      geckoEngine.onSessionClosed(removedSession)
      geckoEngine.inspectorBridge.onSessionClosed(removedSession)
      if (lastActiveSession === removedSession) lastActiveSession = null
      removedSession.close()
    }

    val remaining = currentList.toMutableList().apply { removeAt(index) }
    if (remaining.isEmpty()) {
      _tabs.value = emptyList()
      createNewTab(url = "", isPrivate = removed.isPrivate, focus = true)
    } else {
      _tabs.value = remaining
      if (_activeTabId.value == tabId) {
        val next = remaining.getOrNull(index.coerceAtMost(remaining.lastIndex)) ?: remaining.last()
        _activeTabId.value = next.id
        if (!next.isHomePage && sessions[next.id] == null) {
          ensureSession(next).loadUri(next.url)
        }
        notifyActiveSessionChanged(if (next.isHomePage) null else sessions[next.id])
      }
      persistNormalTabs()
    }

    viewModelScope.launch {
      _snackbars.emit(
        UndoEvent(
          message = "Pestaña cerrada",
          actionLabel = "Deshacer",
          onUndo = { undoCloseTab() },
        ),
      )
    }
  }

  fun undoCloseTab() {
    val (tab, idx) = lastClosedTab ?: return
    lastClosedTab = null
    _canReopenClosedTab.value = false
    _tabs.update { list ->
      val mutable = list.toMutableList()
      val safeIndex = idx.coerceIn(0, mutable.size)
      mutable.add(safeIndex, tab)
      mutable
    }
    _activeTabId.value = tab.id
    if (!tab.isHomePage) {
      val s = ensureSession(tab)
      notifyActiveSessionChanged(s)
      s.loadUri(tab.url)
    } else {
      notifyActiveSessionChanged(null)
    }
    persistNormalTabs()
  }

  fun closeAllTabs(isPrivate: Boolean, respectPinned: Boolean = true) {
    val toClose = _tabs.value.filter { it.isPrivate == isPrivate && (!respectPinned || !it.isPinned) }
    val closedIds = toClose.map { it.id }.toSet()
    _tabThumbnails.update { it - closedIds }
    _tabFavicons.update { it - closedIds }
    toClose.forEach { tab ->
      sessions.remove(tab.id)?.let { s ->
        geckoEngine.onSessionClosed(s)
        geckoEngine.inspectorBridge.onSessionClosed(s)
        if (lastActiveSession === s) lastActiveSession = null
        s.close()
      }
    }
    val remaining = _tabs.value.filterNot { it.id in closedIds }
    _tabs.value = remaining
    if (remaining.isEmpty()) {
      createNewTab(url = "", isPrivate = false, focus = true)
    } else {
      val next = remaining.find { it.id == _activeTabId.value } ?: remaining.last()
      _activeTabId.value = next.id
      if (!next.isHomePage && sessions[next.id] == null) {
        ensureSession(next).loadUri(next.url)
      }
      notifyActiveSessionChanged(if (next.isHomePage) null else sessions[next.id])
      persistNormalTabs()
    }
  }

  fun togglePinTab(tabId: String) {
    val target = _tabs.value.find { it.id == tabId } ?: return
    val nextPinned = !target.isPinned
    updateTab(tabId) { it.copy(isPinned = nextPinned) }
    persistNormalTabs()
    viewModelScope.launch {
      _snackbars.emit(UndoEvent(if (nextPinned) "Pestaña fijada" else "Pestaña desfijada"))
    }
  }

  fun toggleTabMute(tabId: String) {
    val target = _tabs.value.find { it.id == tabId } ?: return
    val nextMuted = !target.isMuted
    updateTab(tabId) { it.copy(isMuted = nextMuted) }
    sessions[tabId]?.let { geckoEngine.inspectorBridge.setSessionMuted(it, nextMuted) }
    persistNormalTabs()
  }

  fun closeDuplicateTabs(isPrivate: Boolean, spaceId: String? = null) {
    val seenUrls = mutableSetOf<String>()
    val candidates = _tabs.value
      .filter { it.isPrivate == isPrivate && (spaceId == null || it.spaceId == spaceId) }
      .sortedWith(
        compareByDescending<TabState> { it.isPinned }
          .thenByDescending { it.id == _activeTabId.value }
          .thenByDescending { it.lastAccessed },
      )
    val dupIds = mutableSetOf<String>()
    candidates.forEach { tab ->
      val key = tab.url.trim().trimEnd('/').lowercase()
      if (key.isNotBlank() && !tab.isHomePage && !seenUrls.add(key) && !tab.isPinned) {
        dupIds.add(tab.id)
      }
    }
    if (dupIds.isEmpty()) {
      viewModelScope.launch { _snackbars.emit(UndoEvent("No hay pestañas duplicadas")) }
      return
    }
    dupIds.forEach { id ->
      sessions.remove(id)?.let { s ->
        geckoEngine.onSessionClosed(s)
        geckoEngine.inspectorBridge.onSessionClosed(s)
        if (lastActiveSession === s) lastActiveSession = null
        runCatching { s.close() }
      }
    }
    _tabThumbnails.update { it - dupIds }
    _tabFavicons.update { it - dupIds }
    val remaining = _tabs.value.filterNot { it.id in dupIds }
    _tabs.value = remaining
    if (remaining.none { it.id == _activeTabId.value } && remaining.isNotEmpty()) {
      selectTab(remaining.last().id)
    } else {
      persistNormalTabs()
    }
    viewModelScope.launch {
      _snackbars.emit(UndoEvent("${dupIds.size} pestaña(s) duplicada(s) cerradas"))
    }
  }

  fun translateCurrentTab(targetLang: String = settings.value.preferredTranslateLang) {
    _showMenuSheet.value = false
    val tab = currentTab() ?: return
    if (tab.isHomePage || tab.isExtensionPage) return
    val session = sessions[tab.id] ?: activeSession() ?: return
    val reqId = UUID.randomUUID().toString()
    pendingTranslationRequests[reqId] = tab.id to targetLang
    updateTab(tab.id) {
      it.copy(
        translationState = TabTranslationState(
          status = TranslationStatus.TRANSLATING,
          targetLang = targetLang,
        ),
      )
    }
    val sent = geckoEngine.inspectorBridge.requestTranslateCollect(session, reqId)
    if (!sent) {
      pendingTranslationRequests.remove(reqId)
      updateTab(tab.id) {
        it.copy(
          translationState = TabTranslationState(
            status = TranslationStatus.ERROR,
            targetLang = targetLang,
            errorMessage = "La página aún está cargando",
          ),
        )
      }
    }
  }

  fun restoreOriginalPage(tabId: String = _activeTabId.value) {
    _showMenuSheet.value = false
    val session = sessions[tabId] ?: return
    geckoEngine.inspectorBridge.restoreOriginalText(session)
    updateTab(tabId) { it.copy(translationState = TabTranslationState()) }
  }

  fun hasPipEligibleMedia(): Boolean {
    val tab = currentTab() ?: return false
    return !tab.isHomePage && (tab.hasVideoPlaying || tab.isMediaFullscreen)
  }

  fun goBack() {
    activeSession()?.goBack()
  }

  fun goForward() {
    activeSession()?.goForward()
  }

  fun reloadOrStop() {
    val tab = currentTab() ?: return
    val session = activeSession() ?: return
    if (tab.isLoading) session.stop() else session.reload()
  }

  fun goHome() {
    val tab = currentTab() ?: return
    val customHome = settings.value.homePageUrl.trim()
    if (customHome.isNotBlank()) {
      navigateTo(customHome, tab.id)
      return
    }
    _tabThumbnails.update { it - tab.id }
    _tabFavicons.update { it - tab.id }
    updateTab(tab.id) {
      it.copy(
        url = "",
        title = "Nueva pestaña",
        isLoading = false,
        progress = 0,
        canGoBack = false,
        canGoForward = false,
        isBitwardenVault = false,
        zoomPercent = 100,
        detectedAmoXpiUrl = null,
        detectedAmoTitle = null,
        loadError = null,
      )
    }
    sessions.remove(tab.id)?.let { oldSession ->
      geckoEngine.onSessionClosed(oldSession)
      geckoEngine.inspectorBridge.onSessionClosed(oldSession)
      if (lastActiveSession === oldSession) lastActiveSession = null
      oldSession.close()
    }
    notifyActiveSessionChanged(null)
    geckoEngine.inspectorBridge.closeInspector()
    persistNormalTabs()
  }

  fun attachGeckoView(view: GeckoView) {
    attachedGeckoView = WeakReference(view)
  }

  fun detachGeckoView(view: GeckoView) {
    if (attachedGeckoView?.get() === view) {
      attachedGeckoView = null
    }
  }

  fun openTabsScreen() {
    _showMenuSheet.value = false
    _isOmniboxFocused.value = false
    val tab = currentTab()
    if (tab != null && !tab.isHomePage && _activeScreen.value == ActiveScreen.Browser) {
      captureCurrentTabThumbnail {
        _activeScreen.value = ActiveScreen.Tabs
      }
    } else {
      _activeScreen.value = ActiveScreen.Tabs
    }
  }

  private fun captureCurrentTabThumbnail(onComplete: (() -> Unit)? = null) {
    val tab = currentTab()
    val gv = attachedGeckoView?.get()
    if (tab == null || tab.isHomePage || gv == null || gv.width <= 0 || gv.height <= 0) {
      onComplete?.invoke()
      return
    }
    val done = AtomicBoolean(false)
    fun finish() {
      if (done.compareAndSet(false, true)) {
        onComplete?.invoke()
      }
    }
    if (onComplete != null) {
      mainHandler.postDelayed({ finish() }, 180L)
    }
    runCatching {
      gv.capturePixels().accept(
        { bitmap ->
          if (bitmap != null && bitmap.width > 0 && bitmap.height > 0) {
            val scaled = scaleBitmap(bitmap, maxWidth = 480)
            _tabThumbnails.update { it + (tab.id to scaled) }
          }
          finish()
        },
        { _ -> finish() },
      )
    }.onFailure { finish() }
  }

  private fun fetchFaviconForTab(tabId: String, iconUrl: String) {
    val clean = iconUrl.trim()
    if (clean.isBlank()) return

    if (clean.startsWith("data:image/", ignoreCase = true)) {
      val base64Part = clean.substringAfter("base64,", "")
      if (base64Part.isNotBlank()) {
        viewModelScope.launch(Dispatchers.IO) {
          runCatching {
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { bmp ->
              val scaled = scaleBitmap(bmp, maxWidth = 96)
              _tabFavicons.update { it + (tabId to scaled) }
            }
          }
        }
      }
      return
    }

    if (!clean.startsWith("http://") && !clean.startsWith("https://")) return
    faviconCache.get(clean)?.let { cached ->
      _tabFavicons.update { it + (tabId to cached) }
      return
    }
    if (clean in failedFaviconUrls) return

    viewModelScope.launch(Dispatchers.IO) {
      val bitmap = runCatching {
        val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
          connectTimeout = 5000
          readTimeout = 5000
          instanceFollowRedirects = true
          setRequestProperty("User-Agent", "Mozilla/5.0")
        }
        try {
          if (conn.responseCode in 200..299) {
            conn.inputStream.use { stream ->
              val out = ByteArrayOutputStream()
              val buf = ByteArray(4096)
              var total = 0
              while (total < 512 * 1024) {
                val read = stream.read(buf)
                if (read <= 0) break
                out.write(buf, 0, read)
                total += read
              }
              val bytes = out.toByteArray()
              BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let {
                scaleBitmap(it, maxWidth = 96)
              }
            }
          } else {
            null
          }
        } finally {
          conn.disconnect()
        }
      }.getOrNull()

      if (bitmap != null) {
        faviconCache.put(clean, bitmap)
        _tabFavicons.update { it + (tabId to bitmap) }
      } else {
        failedFaviconUrls.add(clean)
      }
    }
  }

  private fun scaleBitmap(src: Bitmap, maxWidth: Int): Bitmap {
    if (src.width <= maxWidth) return src
    val ratio = maxWidth.toFloat() / src.width.toFloat()
    val targetH = (src.height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(src, maxWidth, targetH, true)
  }

  fun dismissLoginFieldPrompt() {
    geckoEngine.inspectorBridge.dismissLoginFieldPrompt()
  }

  fun adjustPageZoom(deltaPercent: Int) {
    val tab = currentTab() ?: return
    if (tab.isHomePage) return
    val nextZoom = (tab.zoomPercent + deltaPercent).coerceIn(50, 200)
    if (nextZoom == tab.zoomPercent) return
    updateTab(tab.id) { it.copy(zoomPercent = nextZoom) }
    geckoEngine.inspectorBridge.setSessionZoom(sessions[tab.id] ?: activeSession(), nextZoom)
  }

  fun resetPageZoom() {
    val tab = currentTab() ?: return
    if (tab.isHomePage) return
    updateTab(tab.id) { it.copy(zoomPercent = 100) }
    geckoEngine.inspectorBridge.setSessionZoom(sessions[tab.id] ?: activeSession(), 100)
  }

  fun toggleDesktopMode() {
    val tab = currentTab() ?: return
    val next = !tab.isDesktopMode
    updateTab(tab.id) { it.copy(isDesktopMode = next) }
    sessions[tab.id]?.let { session ->
      session.settings.userAgentMode = if (next) {
        GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
      } else {
        GeckoSessionSettings.USER_AGENT_MODE_MOBILE
      }
      if (!tab.isHomePage) session.reload()
    }
    persistNormalTabs()
  }

  fun setOmniboxFocused(focused: Boolean) {
    _isOmniboxFocused.value = focused
  }

  fun setActiveScreen(screen: ActiveScreen) {
    _showMenuSheet.value = false
    _showExtensionsMenu.value = false
    _isOmniboxFocused.value = false
    if (screen == ActiveScreen.Extensions) {
      geckoEngine.refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false)
    }
    _activeScreen.value = screen
  }

  fun openDexStoreExtensions() {
    _dexStoreExtensionsOpenRequest.value += 1
    if (settings.value.desktopModeEnabled) {
      openToolInDesktop(DesktopToolType.STORE)
    } else {
      setActiveScreen(ActiveScreen.Store)
    }
  }

  fun setShowMenuSheet(show: Boolean) {
    if (show) _showExtensionsMenu.value = false
    _showMenuSheet.value = show
  }

  fun setShowExtensionsMenu(show: Boolean) {
    if (show) {
      _showMenuSheet.value = false
      geckoEngine.refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false)
    }
    _showExtensionsMenu.value = show
  }

  fun setShowSecurityDialog(show: Boolean) {
    _showSecurityDialog.value = show
  }

  fun setShowBookmarkDialog(show: Boolean) {
    _showBookmarkDialog.value = show
  }

  fun handleBackPressed(): Boolean {
    if (activeExtensionPopup.value != null) {
      geckoEngine.closeActivePopup()
      return true
    }
    if (_showExtensionsMenu.value) {
      _showExtensionsMenu.value = false
      return true
    }
    if (_showMenuSheet.value) {
      _showMenuSheet.value = false
      return true
    }
    if (_showSecurityDialog.value) {
      _showSecurityDialog.value = false
      return true
    }
    if (_showBookmarkDialog.value) {
      _showBookmarkDialog.value = false
      return true
    }
    if (_isOmniboxFocused.value) {
      _isOmniboxFocused.value = false
      return true
    }
    if (_findState.value.isVisible) {
      closeFindInPage()
      return true
    }
    if (inspectorState.value.isOpen) {
      closeInspector()
      return true
    }
    if (_activeScreen.value != ActiveScreen.Browser) {
      _activeScreen.value = ActiveScreen.Browser
      return true
    }
    val tab = currentTab()
    if (tab != null && tab.canGoBack && !tab.isHomePage) {
      goBack()
      return true
    }
    return false
  }

  // Live Web Inspector (mobile / tablet DevTools)
  fun openInspector() {
    _showMenuSheet.value = false
    val session = activeSession()
    geckoEngine.inspectorBridge.openInspector(session)
  }

  fun closeInspector() {
    geckoEngine.inspectorBridge.closeInspector()
  }

  // Find in page
  fun openFindInPage() {
    _showMenuSheet.value = false
    _findState.value = FindInPageState(isVisible = true)
  }

  fun updateFindQuery(query: String) {
    _findState.update { it.copy(query = query) }
    val session = activeSession() ?: return
    if (query.isBlank()) {
      session.finder.clear()
      _findState.update { it.copy(currentMatch = 0, totalMatches = 0) }
      return
    }
    session.finder.find(query, 0).accept { result ->
      if (result != null) {
        _findState.update { it.copy(currentMatch = result.current, totalMatches = result.total) }
      }
    }
  }

  fun findNext(backwards: Boolean) {
    val query = _findState.value.query
    val session = activeSession() ?: return
    if (query.isBlank()) return
    val flags = if (backwards) GeckoSession.FINDER_FIND_BACKWARDS else 0
    session.finder.find(query, flags).accept { result ->
      if (result != null) {
        _findState.update { it.copy(currentMatch = result.current, totalMatches = result.total) }
      }
    }
  }

  fun closeFindInPage() {
    activeSession()?.finder?.clear()
    _findState.value = FindInPageState(isVisible = false)
  }

  // Bookmarks
  fun toggleCurrentBookmark() {
    val tab = currentTab() ?: return
    if (tab.isHomePage) return
    viewModelScope.launch {
      val added = localRepo.toggleBookmark(tab.title, tab.url)
      scheduleAutoBackup(delayMs = 1000L)
      _snackbars.emit(
        UndoEvent(
          message = if (added) "Guardado en marcadores" else "Marcador eliminado",
          actionLabel = "Deshacer",
          onUndo = {
            viewModelScope.launch {
              localRepo.toggleBookmark(tab.title, tab.url)
              scheduleAutoBackup(delayMs = 1000L)
            }
          },
        ),
      )
    }
  }

  fun addBookmark(title: String, url: String, folder: String = "General") {
    viewModelScope.launch {
      localRepo.addBookmark(title, UrlUtils.resolveInput(url, settings.value.resolveSearchTemplate()), folder)
      scheduleAutoBackup(delayMs = 1000L)
      _snackbars.emit(UndoEvent("Marcador guardado"))
    }
  }

  fun updateBookmark(id: Long, title: String, url: String, folder: String) {
    viewModelScope.launch {
      localRepo.updateBookmark(id, title, url, folder)
      scheduleAutoBackup(delayMs = 1000L)
    }
  }

  fun deleteBookmark(bookmark: BookmarkEntity) {
    viewModelScope.launch {
      localRepo.deleteBookmark(bookmark.id)
      scheduleAutoBackup(delayMs = 1000L)
      _snackbars.emit(
        UndoEvent(
          message = "Marcador eliminado",
          actionLabel = "Deshacer",
          onUndo = {
            viewModelScope.launch {
              localRepo.addBookmark(bookmark.title, bookmark.url, bookmark.folder)
              scheduleAutoBackup(delayMs = 1000L)
            }
          },
        ),
      )
    }
  }

  fun exportBookmarksHtml(uri: Uri) {
    viewModelScope.launch {
      runCatching {
        val list = localRepo.getAllBookmarks()
        val html = BookmarkHtmlSerializer.exportToHtml(list)
        withContext(Dispatchers.IO) {
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
            out.write(html.toByteArray(Charsets.UTF_8))
          } ?: error("No se pudo abrir destino")
        }
        list.size
      }.onSuccess { count ->
        _snackbars.emit(UndoEvent("Exportados $count marcadores en HTML"))
      }.onFailure { err ->
        _snackbars.emit(UndoEvent("Error al exportar HTML: ${err.message ?: "desconocido"}"))
      }
    }
  }

  fun importBookmarksHtml(uri: Uri) {
    viewModelScope.launch {
      runCatching {
        val html = withContext(Dispatchers.IO) {
          getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
          } ?: error("No se pudo leer el archivo HTML")
        }
        val parsed = BookmarkHtmlSerializer.parseFromHtml(html)
        val added = localRepo.importBookmarksBulk(parsed)
        scheduleAutoBackup(delayMs = 1000L)
        added to parsed.size
      }.onSuccess { (added, total) ->
        _snackbars.emit(UndoEvent("Importados $added marcadores nuevos ($total leídos)"))
      }.onFailure { err ->
        _snackbars.emit(UndoEvent("Error al importar HTML: ${err.message ?: "desconocido"}"))
      }
    }
  }

  // History
  fun deleteHistoryItem(id: Long) {
    viewModelScope.launch { localRepo.deleteHistoryItem(id) }
  }

  fun deleteHistorySince(sinceMillis: Long) {
    viewModelScope.launch { localRepo.deleteHistorySince(sinceMillis) }
  }

  fun clearAllHistory() {
    viewModelScope.launch {
      localRepo.clearHistory()
      _snackbars.emit(UndoEvent("Historial limpiado"))
    }
  }

  // Downloads
  private fun enqueueDownload(
    url: String,
    fileName: String,
    mimeType: String,
    contentLength: Long,
  ) {
    if (settings.value.wifiOnlyDownloadWarning && !downloadController.isWifiConnected()) {
      _pendingDownloadConfirm.value = PendingDownloadConfirm(
        url = url,
        fileName = fileName,
        mimeType = mimeType,
        contentLength = contentLength,
        onConfirm = {
          _pendingDownloadConfirm.value = null
          startRealDownload(url, fileName, mimeType, contentLength)
        },
        onCancel = { _pendingDownloadConfirm.value = null },
      )
      return
    }
    startRealDownload(url, fileName, mimeType, contentLength)
  }

  private fun startRealDownload(
    url: String,
    fileName: String,
    mimeType: String,
    contentLength: Long,
  ) {
    downloadController.updateMaxConcurrentDownloads(settings.value.maxConcurrentDownloads)
    downloadController.enqueue(
      url = url,
      fileName = fileName,
      mimeType = mimeType,
      contentLength = contentLength,
      onResultMessage = { msg ->
        viewModelScope.launch { _snackbars.emit(UndoEvent(msg)) }
      },
    )
    viewModelScope.launch {
      _snackbars.emit(UndoEvent("Descargando $fileName"))
    }
  }

  fun pauseDownload(id: Long) {
    downloadController.pause(id)
  }

  fun resumeDownload(id: Long) {
    downloadController.resume(id) { msg ->
      viewModelScope.launch { _snackbars.emit(UndoEvent(msg)) }
    }
  }

  fun cancelDownload(id: Long) {
    downloadController.cancel(id)
  }

  fun retryDownload(id: Long) {
    downloadController.retry(id) { msg ->
      viewModelScope.launch { _snackbars.emit(UndoEvent(msg)) }
    }
  }

  fun deleteDownload(id: Long) {
    downloadController.removeDownloadArtifacts(id)
    viewModelScope.launch { localRepo.deleteDownload(id) }
  }

  fun clearDownloads() {
    downloads.value.forEach { downloadController.removeDownloadArtifacts(it.id) }
    viewModelScope.launch { localRepo.clearDownloads() }
  }

  // Extensions
  fun installCatalogExtension(item: ExtensionCatalogItem) {
    geckoEngine.installCatalogItem(item)
  }

  fun installExtensionFromUrl(url: String) {
    val detected = UrlUtils.detectAmoExtension(url)?.first ?: url
    geckoEngine.installFromUrl(detected)
  }

  fun installExtensionFromLocalUri(uri: Uri) {
    geckoEngine.installFromContentUri(uri)
  }

  fun openExtensionPopup(extensionId: String) {
    _showExtensionsMenu.value = false
    _showMenuSheet.value = false
    geckoEngine.openExtensionPopupById(extensionId, openAsPage = false)
  }

  fun openExtensionAsPage(extensionId: String) {
    _showExtensionsMenu.value = false
    _showMenuSheet.value = false
    geckoEngine.openExtensionPopupById(extensionId, openAsPage = true)
  }

  fun openExtensionOptions(extensionId: String) {
    _showExtensionsMenu.value = false
    _showMenuSheet.value = false
    geckoEngine.openExtensionOptionsById(extensionId)
  }

  fun convertActivePopupToTab() {
    geckoEngine.convertActivePopupToTab()
  }

  fun dismissExtensionPopup() {
    geckoEngine.closeActivePopup()
  }

  fun toggleExtensionEnabled(state: InstalledExtensionState, enabled: Boolean) {
    geckoEngine.setExtensionEnabled(state, enabled)
  }

  fun toggleExtensionPrivate(state: InstalledExtensionState, allowed: Boolean) {
    geckoEngine.setAllowedInPrivate(state, allowed)
  }

  fun uninstallExtension(state: InstalledExtensionState) {
    geckoEngine.uninstallExtension(state)
  }

  fun retryDefaultExtensions() {
    geckoEngine.retryDefaultExtensions()
  }

  fun isExtensionInstalled(urlOrId: String): Boolean =
    geckoEngine.isExtensionInstalled(urlOrId)

  fun dismissAmoBanner() {
    currentTab()?.let { tab ->
      updateTab(tab.id) { it.copy(detectedAmoXpiUrl = null, detectedAmoTitle = null) }
    }
  }

  // Settings
  fun updateToolbarMode(mode: ToolbarMode) {
    viewModelScope.launch { settingsRepo.updateToolbarMode(mode); scheduleAutoBackup() }
  }

  fun updateSearchEngine(engineId: String, customTemplate: String? = null) {
    viewModelScope.launch { settingsRepo.updateSearchEngine(engineId, customTemplate); scheduleAutoBackup() }
  }

  fun updateThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsRepo.updateThemeMode(mode); scheduleAutoBackup() }
  }

  fun updateDynamicColor(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateDynamicColor(enabled); scheduleAutoBackup() }
  }

  fun updateMaterialYouSeed(seed: MaterialYouSeed) {
    viewModelScope.launch { settingsRepo.updateMaterialYouSeed(seed); scheduleAutoBackup() }
  }

  fun updateAmoledBlack(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateAmoledBlack(enabled); scheduleAutoBackup() }
  }

  fun updateTrackingLevel(level: TrackingLevel) {
    viewModelScope.launch { settingsRepo.updateTrackingLevel(level); scheduleAutoBackup() }
  }

  fun updateHttpsOnly(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateHttpsOnly(enabled); scheduleAutoBackup() }
  }

  fun updateDoNotTrack(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateDoNotTrack(enabled); scheduleAutoBackup() }
  }

  fun updateJavaScriptEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateJavaScriptEnabled(enabled); scheduleAutoBackup() }
  }

  fun updateBlockPopups(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateBlockPopups(enabled); scheduleAutoBackup() }
  }

  fun updateDefaultDesktopMode(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateDefaultDesktopMode(enabled); scheduleAutoBackup() }
  }

  fun updateRestoreTabs(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateRestoreTabs(enabled); scheduleAutoBackup() }
  }

  fun updateBitwardenServer(url: String) {
    viewModelScope.launch { settingsRepo.updateBitwardenServer(UrlUtils.normalizeServerUrl(url)); scheduleAutoBackup() }
  }

  fun updateTextZoom(percent: Int) {
    viewModelScope.launch { settingsRepo.updateTextZoom(percent); scheduleAutoBackup() }
  }

  fun updateExperimentalMaterialYouWeb(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateExperimentalMaterialYouWeb(enabled); scheduleAutoBackup() }
  }

  fun updateWebThemeIntensity(intensity: WebThemeIntensity) {
    viewModelScope.launch { settingsRepo.updateWebThemeIntensity(intensity); scheduleAutoBackup() }
  }

  fun updateSafeBrowsing(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateSafeBrowsing(enabled); scheduleAutoBackup() }
  }

  fun updateBlockPrivateScreenshots(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateBlockPrivateScreenshots(enabled); scheduleAutoBackup() }
  }

  fun updateClosePrivateTabsOnExit(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateClosePrivateTabsOnExit(enabled); scheduleAutoBackup() }
  }

  fun updateConfirmDownloads(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateConfirmDownloads(enabled); scheduleAutoBackup() }
  }

  fun updateKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateKeepScreenOn(enabled); scheduleAutoBackup() }
  }

  fun updateSaveRecentSearches(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateSaveRecentSearches(enabled); scheduleAutoBackup() }
  }

  fun updateImmersiveMode(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateImmersiveMode(enabled); scheduleAutoBackup() }
  }

  fun updateHomePageUrl(url: String) {
    val clean = url.trim().let {
      if (it.isBlank()) "" else UrlUtils.resolveInput(it, settings.value.resolveSearchTemplate())
    }
    viewModelScope.launch { settingsRepo.updateHomePageUrl(clean); scheduleAutoBackup() }
  }

  fun updateDefaultZoomPercent(percent: Int) {
    viewModelScope.launch { settingsRepo.updateDefaultZoomPercent(percent); scheduleAutoBackup() }
  }

  fun updateForceEnableZoom(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateForceEnableZoom(enabled); scheduleAutoBackup() }
  }

  fun updateChameleonMaterialYou(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateChameleonMaterialYou(enabled); scheduleAutoBackup() }
  }

  fun updateCornerStyle(style: CornerStyle) {
    viewModelScope.launch { settingsRepo.updateCornerStyle(style); scheduleAutoBackup() }
  }

  fun updateUiDensity(density: UiDensity) {
    viewModelScope.launch { settingsRepo.updateUiDensity(density); scheduleAutoBackup() }
  }

  fun updateAnimationSpeed(speed: AnimationSpeed) {
    viewModelScope.launch { settingsRepo.updateAnimationSpeed(speed); scheduleAutoBackup() }
  }

  fun updateHapticFeedbackEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateHapticFeedbackEnabled(enabled); scheduleAutoBackup() }
  }

  fun updateGlobalPrivacyControl(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateGlobalPrivacyControl(enabled); scheduleAutoBackup() }
  }

  fun updateBlockThirdPartyCookies(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateBlockThirdPartyCookies(enabled); scheduleAutoBackup() }
  }

  fun updateAutoClearCacheOnExit(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateAutoClearCacheOnExit(enabled); scheduleAutoBackup() }
  }

  fun updateAutoClearCookiesOnExit(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateAutoClearCookiesOnExit(enabled); scheduleAutoBackup() }
  }

  fun updateAutoClearHistoryOnExit(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateAutoClearHistoryOnExit(enabled); scheduleAutoBackup() }
  }

  fun updateWifiOnlyDownloadWarning(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateWifiOnlyDownloadWarning(enabled); scheduleAutoBackup() }
  }

  fun updateMaxConcurrentDownloads(count: Int) {
    viewModelScope.launch { settingsRepo.updateMaxConcurrentDownloads(count); scheduleAutoBackup() }
  }

  fun updatePreferredTranslateLang(langCode: String) {
    viewModelScope.launch { settingsRepo.updatePreferredTranslateLang(langCode); scheduleAutoBackup() }
  }

  fun updateExternalAppBehavior(behavior: ExternalAppBehavior) {
    viewModelScope.launch { settingsRepo.updateExternalAppBehavior(behavior); scheduleAutoBackup() }
  }

  fun updateBlockExternalAppsInDesktopMode(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateBlockExternalAppsInDesktopMode(enabled); scheduleAutoBackup() }
  }

  fun updateAutoplayPolicy(policy: AutoplayPolicy) {
    viewModelScope.launch { settingsRepo.updateAutoplayPolicy(policy); scheduleAutoBackup() }
  }

  fun updateAutoEnterPip(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateAutoEnterPip(enabled); scheduleAutoBackup() }
  }

  fun updateCustomNewTabGreeting(text: String) {
    viewModelScope.launch { settingsRepo.updateCustomNewTabGreeting(text); scheduleAutoBackup() }
  }

  fun updateShowNewTabFavorites(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateShowNewTabFavorites(enabled); scheduleAutoBackup() }
  }

  fun updateShowNewTabWebApps(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateShowNewTabWebApps(enabled); scheduleAutoBackup() }
  }

  fun updateShowNewTabShortcuts(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.updateShowNewTabShortcuts(enabled); scheduleAutoBackup() }
  }

  fun saveCustomPalettes(palettes: List<CustomMaterialYouPalette>, activeId: String? = null) {
    viewModelScope.launch {
      settingsRepo.saveCustomPalettes(palettes, activeId)
      scheduleAutoBackup()
    }
  }

  fun selectCustomPalette(paletteId: String?) {
    viewModelScope.launch {
      settingsRepo.selectCustomPalette(paletteId)
      scheduleAutoBackup()
    }
  }

  fun setShowThemeStudio(show: Boolean) {
    _showThemeStudio.value = show
  }

  // Spaces
  fun activeSpace(): KomaSpace =
    spaces.value.find { it.id == settings.value.activeSpaceId } ?: spaces.value.first()

  fun switchSpace(spaceId: String) {
    workspaceStore.setActiveSpace(spaceId)
    val spaceIdx = spaces.value.indexOfFirst { it.id == spaceId }
    if (spaceIdx >= 0) {
      workspaceStore.setActiveDesktopIndex(spaceIdx)
    }
    viewModelScope.launch {
      settingsRepo.updateActiveSpaceId(spaceId)
      val spaceTabs = _tabs.value.filter { !it.isPrivate && it.spaceId == spaceId }
      if (spaceTabs.isEmpty()) {
        createNewTab(url = "", isPrivate = false, focus = true)
      } else {
        val current = currentTab()
        if (current == null || current.isPrivate || current.spaceId != spaceId) {
          selectTab(spaceTabs.maxByOrNull { it.lastAccessed }?.id ?: spaceTabs.first().id)
        }
      }
      scheduleAutoBackup()
    }
  }

  fun createSpace(
    name: String,
    iconKey: String,
    seed: MaterialYouSeed,
    customPaletteId: String? = null,
  ) {
    val created = workspaceStore.createSpace(name, iconKey, seed, customPaletteId)
    if (created != null) {
      switchSpace(created.id)
    } else {
      notifyMessage("Máximo ${WorkspaceStore.MAX_SPACES} espacios permitidos")
    }
  }

  fun updateSpace(
    spaceId: String,
    name: String,
    iconKey: String,
    seed: MaterialYouSeed,
    customPaletteId: String? = null,
  ) {
    workspaceStore.updateSpace(spaceId, name, iconKey, seed, customPaletteId)
    scheduleAutoBackup()
  }

  fun deleteSpace(spaceId: String) {
    workspaceStore.deleteSpace(spaceId)
    _tabs.update { list ->
      list.map { if (it.spaceId == spaceId) it.copy(spaceId = KomaSpace.DEFAULT_SPACE_ID) else it }
    }
    if (settings.value.activeSpaceId == spaceId) {
      switchSpace(KomaSpace.DEFAULT_SPACE_ID)
    }
    persistNormalTabs()
  }

  // Site Rules
  fun openSiteRuleEditor(host: String) {
    _showMenuSheet.value = false
    _showSecurityDialog.value = false
    if (host.isNotBlank()) {
      _editingSiteRuleHost.value = host.lowercase().trim()
    }
  }

  fun dismissSiteRuleEditor() {
    _editingSiteRuleHost.value = null
  }

  fun saveSiteRule(rule: SiteRule) {
    workspaceStore.upsertSiteRule(rule)
    _editingSiteRuleHost.value = null
    val active = currentTab()
    if (active != null && UrlUtils.displayHost(active.url).equals(rule.host, ignoreCase = true)) {
      sessions[active.id]?.let { s ->
        geckoEngine.inspectorBridge.setSessionMaterialYouOverride(s, rule.materialYouWeb)
        rule.customZoomPercent?.let { geckoEngine.inspectorBridge.setSessionZoom(s, it) }
        when (rule.desktopMode) {
          SiteRuleTriState.ALLOW -> s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
          SiteRuleTriState.DENY -> s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_MOBILE
          SiteRuleTriState.DEFAULT -> Unit
        }
      }
    }
    scheduleAutoBackup()
    notifyMessage("Reglas guardadas para ${rule.host}")
  }

  fun resetSiteRule(host: String) {
    workspaceStore.removeSiteRule(host)
    _editingSiteRuleHost.value = null
    scheduleAutoBackup()
    notifyMessage("Reglas restauradas para $host")
  }

  fun openSiteRulesManager() {
    _showSiteRulesManager.value = true
  }

  fun dismissSiteRulesManager() {
    _showSiteRulesManager.value = false
  }

  // Desktop Multi-Window Mode
  fun setDesktopMode(enabled: Boolean) {
    _showMenuSheet.value = false
    _isOmniboxFocused.value = false
    viewModelScope.launch { settingsRepo.updateDesktopModeEnabled(enabled) }
    if (enabled && desktopWindows.value.isEmpty()) {
      val tab = currentTab()
      if (tab != null) {
        val (updated, _) = DesktopWindowCoordinator.openOrFocusTabWindow(
          current = emptyList(),
          tab = tab,
          targetDesktopIndex = activeDesktopIndex.value,
        )
        workspaceStore.updateDesktopWindows(updated)
      }
    }
  }

  fun setActiveDesktopIndex(index: Int) {
    val space = spaces.value.getOrNull(index)
    if (space != null) {
      switchSpace(space.id)
    } else {
      workspaceStore.setActiveDesktopIndex(index)
    }
  }

  fun addVirtualDesktop() {
    val nextNum = spaces.value.size + 1
    val created = workspaceStore.createSpace(
      name = "Espacio $nextNum",
      iconKey = "workspaces",
      seed = MaterialYouSeed.SYSTEM,
    )
    if (created != null) {
      switchSpace(created.id)
      notifyMessage("Espacio «${created.name}» creado")
    } else {
      notifyMessage("Máximo ${WorkspaceStore.MAX_SPACES} espacios permitidos")
    }
  }

  fun removeVirtualDesktop(index: Int) {
    val space = spaces.value.getOrNull(index)
    if (space != null && space.id != KomaSpace.DEFAULT_SPACE_ID) {
      deleteSpace(space.id)
      notifyMessage("Espacio «${space.name}» eliminado")
    } else if (space == null) {
      workspaceStore.removeVirtualDesktop(index)
      notifyMessage("Espacio ${index + 1} eliminado")
    } else {
      notifyMessage("El espacio principal no se puede eliminar")
    }
  }

  fun moveWindowToDesktop(windowId: String, desktopIndex: Int) {
    workspaceStore.moveWindowToDesktop(windowId, desktopIndex)
    val destName = if (desktopIndex == -1) {
      "todos los espacios"
    } else {
      spaces.value.getOrNull(desktopIndex)?.name?.let { "«$it»" } ?: "Espacio ${desktopIndex + 1}"
    }
    notifyMessage("Ventana movida a $destName")
  }

  fun completeOnboarding(
    useDexMode: Boolean,
    dynamicColor: Boolean,
    wallpaper: DesktopWallpaperPreset,
    searchEngineId: String,
    blockExternalInDex: Boolean,
    appLanguage: String,
  ) {
    viewModelScope.launch {
      settingsRepo.updateDesktopModeEnabled(useDexMode)
      settingsRepo.updateDynamicColor(dynamicColor)
      settingsRepo.updateDesktopWallpaper(wallpaper)
      settingsRepo.updateSearchEngine(searchEngineId)
      settingsRepo.updateBlockExternalAppsInDesktopMode(blockExternalInDex)
      settingsRepo.updateAppLanguage(appLanguage)
      settingsRepo.updateOnboardingCompleted(true)
    }
    if (useDexMode && desktopWindows.value.isEmpty()) {
      currentTab()?.let { tab ->
        val (updated, _) = DesktopWindowCoordinator.openOrFocusTabWindow(
          current = emptyList(),
          tab = tab,
          targetDesktopIndex = activeDesktopIndex.value,
        )
        workspaceStore.updateDesktopWindows(updated)
      }
    }
  }

  fun resetOnboarding() {
    viewModelScope.launch { settingsRepo.updateOnboardingCompleted(false) }
  }

  fun updateAppLanguage(preference: String) {
    viewModelScope.launch { settingsRepo.updateAppLanguage(preference) }
  }

  fun updateDesktopWallpaper(preset: DesktopWallpaperPreset) {
    viewModelScope.launch { settingsRepo.updateDesktopWallpaper(preset) }
  }

  fun updateCustomWallpaperUri(uri: String?) {
    viewModelScope.launch { settingsRepo.updateCustomWallpaperUri(uri) }
  }

  fun updateShowDexFilesTool(show: Boolean) {
    viewModelScope.launch { settingsRepo.updateShowDexFilesTool(show) }
  }

  fun togglePinAppToDesktop(appId: String) {
    val pinned = workspaceStore.togglePinAppToDesktop(appId)
    notifyMessage(if (pinned) "Anclada al escritorio Dex" else "Quitada del escritorio Dex")
  }

  fun togglePinAppToTaskbar(appId: String) {
    val pinned = workspaceStore.togglePinAppToTaskbar(appId)
    notifyMessage(if (pinned) "Anclada a la barra de tareas" else "Quitada de la barra de tareas")
  }

  fun updateDesktopShortcutPosition(key: String, xFraction: Float, yFraction: Float) {
    workspaceStore.updateDesktopShortcutPosition(key, xFraction, yFraction)
  }

  fun resetDesktopShortcutPositions() {
    workspaceStore.resetDesktopShortcutPositions()
    notifyMessage("Iconos del escritorio restablecidos")
  }

  fun installDexShortcutFromTab(tabId: String) {
    val tab = _tabs.value.find { it.id == tabId } ?: return
    val url = tab.url.trim()
    if (tab.isHomePage || (!url.startsWith("http://") && !url.startsWith("https://"))) {
      notifyMessage("Abre una página web válida para instalarla en Dex")
      return
    }
    val existing = workspaceStore.findWebAppByUrl(url)
    val app = existing ?: InstalledWebApp(
      id = "dex_${java.util.UUID.randomUUID().toString().take(8)}",
      title = tab.title.ifBlank { UrlUtils.displayHost(url).ifBlank { "App Web" } }.take(32),
      url = url,
      colorHex = com.example.data.WebAppColor.entries[
        kotlin.math.abs(url.hashCode()) % com.example.data.WebAppColor.entries.size
      ].hex,
    )
    if (existing == null) {
      workspaceStore.upsertWebApp(app)
      scheduleAutoBackup(delayMs = 800L)
    }
    workspaceStore.pinAppToDesktop(app.id)
    notifyMessage("«${app.title}» instalada en el escritorio Dex")
  }

  fun installDexStoreItem(item: DexStoreItem, openNow: Boolean = false, pinTaskbar: Boolean = false) {
    val existing = workspaceStore.findWebAppByUrl(item.url)
    val app = existing ?: InstalledWebApp(
      id = item.id,
      title = item.title,
      url = item.url,
      colorHex = item.colorHex,
    )
    if (existing == null) {
      workspaceStore.upsertWebApp(app)
      scheduleAutoBackup(delayMs = 800L)
    }
    if (!webAppManager.hasRealLogo(app.id)) {
      viewModelScope.launch(Dispatchers.IO) {
        val cached = webAppManager.getCachedSiteLogo(app.url)
        val logo = cached ?: webAppManager.fetchSiteLogo(app.url)
        if (logo != null) {
          val composed = webAppManager.saveRealAppIcon(app.id, app.title, app.colorHex, logo)
          _webAppIcons.update { it + (app.id to composed) }
        } else {
          val fallback = webAppManager.resolveOrCreateIcon(app)
          _webAppIcons.update { current -> if (app.id in current) current else current + (app.id to fallback) }
        }
      }
    }
    workspaceStore.pinAppToDesktop(app.id)
    if (pinTaskbar && app.id !in pinnedTaskbarAppIds.value) {
      workspaceStore.togglePinAppToTaskbar(app.id)
    }
    if (openNow) {
      openWebAppInDesktop(app)
    } else {
      notifyMessage("«${app.title}» añadida al escritorio Dex")
    }
  }

  fun openTabInDesktop(tabId: String) {
    val tab = _tabs.value.find { it.id == tabId } ?: return
    if (!tab.isHomePage && sessions[tab.id] == null) {
      ensureSession(tab).loadUri(tab.url)
    }
    val (updated, ok) = DesktopWindowCoordinator.openOrFocusTabWindow(
      current = desktopWindows.value,
      tab = tab,
      targetDesktopIndex = activeDesktopIndex.value,
    )
    if (!ok) {
      notifyMessage("Máximo ${DesktopWindowState.MAX_OPEN_WINDOWS} ventanas abiertas a la vez")
    } else {
      workspaceStore.updateDesktopWindows(updated)
      if (!settings.value.desktopModeEnabled) {
        viewModelScope.launch { settingsRepo.updateDesktopModeEnabled(true) }
      }
    }
  }

  fun switchDesktopWindowTab(windowId: String, tabId: String) {
    val tab = _tabs.value.find { it.id == tabId } ?: return
    if (!tab.isHomePage && sessions[tab.id] == null) {
      ensureSession(tab).loadUri(tab.url)
    }
    _activeTabId.value = tabId
    notifyActiveSessionChanged(if (tab.isHomePage) null else sessions[tabId])
    workspaceStore.updateDesktopWindows(
      DesktopWindowCoordinator.switchWindowTab(desktopWindows.value, windowId, tab),
    )
    updateTab(tabId) { it.copy(lastAccessed = System.currentTimeMillis()) }
    persistNormalTabs()
  }

  fun openWebAppInDesktop(app: InstalledWebApp) {
    ensureWebAppSession(app)
    val (updated, ok) = DesktopWindowCoordinator.openOrFocusWebAppWindow(
      current = desktopWindows.value,
      app = app,
      targetDesktopIndex = activeDesktopIndex.value,
    )
    if (!ok) {
      notifyMessage("Máximo ${DesktopWindowState.MAX_OPEN_WINDOWS} ventanas abiertas a la vez")
    } else {
      workspaceStore.updateDesktopWindows(updated)
      if (!settings.value.desktopModeEnabled) {
        viewModelScope.launch { settingsRepo.updateDesktopModeEnabled(true) }
      }
    }
  }

  fun openToolInDesktop(tool: DesktopToolType) {
    val (updated, ok) = DesktopWindowCoordinator.openOrFocusToolWindow(
      current = desktopWindows.value,
      toolType = tool,
      targetDesktopIndex = activeDesktopIndex.value,
    )
    if (!ok) {
      notifyMessage("Máximo ${DesktopWindowState.MAX_OPEN_WINDOWS} ventanas abiertas a la vez")
    } else {
      workspaceStore.updateDesktopWindows(updated)
    }
  }

  fun openMediaInDesktop(filePath: String, title: String, mediaType: DesktopMediaType) {
    val (updated, ok) = DesktopWindowCoordinator.openOrFocusMediaWindow(
      current = desktopWindows.value,
      filePath = filePath,
      title = title,
      mediaType = mediaType,
      targetDesktopIndex = activeDesktopIndex.value,
    )
    if (!ok) {
      notifyMessage("Máximo ${DesktopWindowState.MAX_OPEN_WINDOWS} ventanas abiertas a la vez")
    } else {
      workspaceStore.updateDesktopWindows(updated)
      if (!settings.value.desktopModeEnabled) {
        viewModelScope.launch { settingsRepo.updateDesktopModeEnabled(true) }
      }
    }
  }

  fun focusDesktopWindow(windowId: String) {
    val updated = DesktopWindowCoordinator.focusWindow(desktopWindows.value, windowId)
    workspaceStore.updateDesktopWindows(updated)
  }

  fun minimizeDesktopWindow(windowId: String) {
    workspaceStore.updateDesktopWindows(DesktopWindowCoordinator.minimizeWindow(desktopWindows.value, windowId))
  }

  fun closeDesktopWindow(windowId: String) {
    val target = desktopWindows.value.find { it.id == windowId }
    if (target?.webAppId != null) {
      webAppSessions.remove(target.webAppId)?.let { s ->
        geckoEngine.onSessionClosed(s)
        geckoEngine.inspectorBridge.onSessionClosed(s)
        runCatching { s.close() }
      }
    }
    workspaceStore.updateDesktopWindows(DesktopWindowCoordinator.closeWindow(desktopWindows.value, windowId))
  }

  fun snapDesktopWindow(windowId: String, snapMode: DesktopSnapMode) {
    workspaceStore.updateDesktopWindows(DesktopWindowCoordinator.snapWindow(desktopWindows.value, windowId, snapMode))
  }

  fun toggleShowDesktop() {
    val activeIdx = activeDesktopIndex.value
    val currentOnDesktop = desktopWindows.value.filter { it.desktopIndex == activeIdx || it.desktopIndex == -1 }
    val hasVisible = currentOnDesktop.any { !it.isMinimized }
    val updated = if (hasVisible) {
      DesktopWindowCoordinator.minimizeAllWindows(desktopWindows.value, activeIdx)
    } else {
      DesktopWindowCoordinator.restoreAllWindows(desktopWindows.value, activeIdx)
    }
    workspaceStore.updateDesktopWindows(updated)
  }

  fun duplicateTabInDesktopWindow(sourceTabId: String) {
    val source = _tabs.value.find { it.id == sourceTabId } ?: return
    createNewTab(url = source.url, isPrivate = source.isPrivate, focus = true)
    currentTab()?.let { openTabInDesktop(it.id) }
  }

  fun cascadeDesktopWindows() {
    val updated = DesktopWindowCoordinator.cascadeWindows(desktopWindows.value, activeDesktopIndex.value)
    workspaceStore.updateDesktopWindows(updated)
  }

  fun tileDesktopWindows(isLandscape: Boolean = true) {
    val updated = DesktopWindowCoordinator.tileWindows(desktopWindows.value, activeDesktopIndex.value, isLandscape)
    workspaceStore.updateDesktopWindows(updated)
  }

  fun moveOrResizeDesktopWindow(
    windowId: String,
    xFraction: Float,
    yFraction: Float,
    widthFraction: Float,
    heightFraction: Float,
  ) {
    workspaceStore.updateDesktopWindows(
      DesktopWindowCoordinator.moveOrResizeWindow(
        desktopWindows.value,
        windowId,
        xFraction,
        yFraction,
        widthFraction,
        heightFraction,
      ),
    )
  }

  fun ensureWebAppSession(app: InstalledWebApp): GeckoSession {
    webAppSessions[app.id]?.let { return it }
    val session = geckoEngine.createSession(isPrivate = false, desktopMode = true)
    session.navigationDelegate = object : GeckoSession.NavigationDelegate {
      override fun onLoadRequest(
        s: GeckoSession,
        request: GeckoSession.NavigationDelegate.LoadRequest,
      ): GeckoResult<AllowOrDeny> = handleExternalNavigationRequest(
        targetUri = request.uri,
        sourceUrl = _webAppUrls.value[app.id] ?: app.url,
        hasUserGesture = request.hasUserGesture,
        tabDesktopMode = true,
      )

      override fun onLocationChange(
        s: GeckoSession,
        url: String?,
        perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
        hasUserGesture: Boolean,
      ) {
        if (!url.isNullOrBlank()) {
          _webAppUrls.update { it + (app.id to url) }
          _webAppNavStates.update { map ->
            val prev = map[app.id] ?: WebAppNavState(url = app.url)
            map + (app.id to prev.copy(url = url))
          }
        }
      }

      override fun onCanGoBack(s: GeckoSession, canGoBack: Boolean) {
        _webAppNavStates.update { map ->
          val prev = map[app.id] ?: WebAppNavState(url = app.url)
          map + (app.id to prev.copy(canGoBack = canGoBack))
        }
      }

      override fun onCanGoForward(s: GeckoSession, canGoForward: Boolean) {
        _webAppNavStates.update { map ->
          val prev = map[app.id] ?: WebAppNavState(url = app.url)
          map + (app.id to prev.copy(canGoForward = canGoForward))
        }
      }
    }
    session.progressDelegate = object : GeckoSession.ProgressDelegate {
      override fun onPageStart(s: GeckoSession, url: String) {
        _webAppNavStates.update { map ->
          val prev = map[app.id] ?: WebAppNavState(url = url)
          map + (app.id to prev.copy(url = url.ifBlank { prev.url }, isLoading = true, progress = 10))
        }
      }

      override fun onProgressChange(s: GeckoSession, progress: Int) {
        _webAppNavStates.update { map ->
          val prev = map[app.id] ?: WebAppNavState(url = app.url)
          map + (app.id to prev.copy(isLoading = progress in 1..99, progress = progress))
        }
      }

      override fun onPageStop(s: GeckoSession, success: Boolean) {
        _webAppNavStates.update { map ->
          val prev = map[app.id] ?: WebAppNavState(url = app.url)
          map + (app.id to prev.copy(isLoading = false, progress = if (success) 100 else 0))
        }
      }
    }
    session.permissionDelegate = buildPermissionDelegate()
    session.promptDelegate = buildPromptDelegate()
    webAppSessions[app.id] = session
    _webAppUrls.update { it + (app.id to app.url) }
    _webAppNavStates.update { it + (app.id to WebAppNavState(url = app.url, isLoading = true, progress = 10)) }
    session.loadUri(app.url)
    return session
  }

  fun runExitMaintenance() {
    closePrivateTabsIfConfigured()
    val s = settings.value
    if (s.autoClearCacheOnExit || s.autoClearCookiesOnExit || s.autoClearHistoryOnExit) {
      geckoEngine.clearSelectedData(
        ClearDataOptions(
          cache = s.autoClearCacheOnExit,
          cookiesAndLogins = s.autoClearCookiesOnExit,
          history = s.autoClearHistoryOnExit,
          recentSearches = false,
          downloads = false,
        ),
      ) {
        if (s.autoClearHistoryOnExit) {
          viewModelScope.launch { localRepo.clearHistory() }
        }
      }
    }
  }

  fun closePrivateTabsIfConfigured() {
    if (!settings.value.closePrivateTabsOnExit) return
    val privateIds = _tabs.value.filter { it.isPrivate }.map { it.id }
    if (privateIds.isEmpty()) return
    privateIds.forEach { id ->
      sessions.remove(id)?.let { s ->
        geckoEngine.onSessionClosed(s)
        geckoEngine.inspectorBridge.onSessionClosed(s)
        if (lastActiveSession === s) lastActiveSession = null
        runCatching { s.close() }
      }
    }
    _tabThumbnails.update { it - privateIds.toSet() }
    _tabFavicons.update { it - privateIds.toSet() }
    val remaining = _tabs.value.filterNot { it.isPrivate }
    _tabs.value = remaining
    if (remaining.isEmpty()) {
      createNewTab(url = "", isPrivate = false, focus = true)
    } else if (remaining.none { it.id == _activeTabId.value }) {
      _activeTabId.value = remaining.last().id
    }
  }

  fun syncMaterialYouWebPalette(enabled: Boolean, paletteJson: org.json.JSONObject) {
    geckoEngine.inspectorBridge.setMaterialYouTheme(enabled, paletteJson)
  }

  fun clearAllBrowsingData() {
    geckoEngine.clearBrowsingData {
      viewModelScope.launch {
        localRepo.clearHistory()
        workspaceStore.clearSearches()
        scheduleAutoBackup(delayMs = 800L)
        _snackbars.emit(UndoEvent("Datos de navegación borrados"))
      }
    }
  }

  fun clearSelectedBrowsingData(options: ClearDataOptions) {
    geckoEngine.clearSelectedData(options) {
      viewModelScope.launch {
        if (options.history) localRepo.clearHistory()
        if (options.recentSearches) workspaceStore.clearSearches()
        if (options.downloads) localRepo.clearDownloads()
        scheduleAutoBackup(delayMs = 800L)
        _snackbars.emit(UndoEvent("Datos seleccionados borrados"))
      }
    }
  }

  fun openInstallWebAppDialogForCurrentTab() {
    _showMenuSheet.value = false
    openInstallWebAppDialogForTab(_activeTabId.value)
  }

  fun openInstallWebAppDialogForTab(tabId: String) {
    _showMenuSheet.value = false
    val tab = _tabs.value.find { it.id == tabId } ?: currentTab()
    val url = tab?.url?.takeIf { WebAppManager.isSafeWebUrl(it) }.orEmpty()
    val existing = if (url.isNotBlank()) workspaceStore.findWebAppByUrl(url) else null
    _installWebAppDraft.value = existing ?: InstalledWebApp(
      id = UUID.randomUUID().toString(),
      title = if (url.isNotBlank()) webAppManager.suggestTitleFromPage(tab?.title.orEmpty(), url) else "",
      url = url,
    )
  }

  fun openInstallWebAppDialogForEdit(app: InstalledWebApp) {
    _installWebAppDraft.value = app
  }

  fun dismissInstallWebAppDialog() {
    _installWebAppDraft.value = null
  }

  fun installOrUpdateWebApp(
    draft: InstalledWebApp,
    pinShortcut: Boolean,
    openNow: Boolean,
  ) {
    val normalizedUrl = WebAppManager.normalizeAppUrl(draft.url)
    if (!WebAppManager.isSafeWebUrl(normalizedUrl)) {
      viewModelScope.launch {
        _snackbars.emit(UndoEvent("Introduce una URL válida (https://...)"))
      }
      return
    }
    val cleanApp = draft.copy(
      title = draft.title.trim().ifBlank { webAppManager.suggestTitleFromPage("", normalizedUrl) },
      url = normalizedUrl,
    )
    _installWebAppDraft.value = null
    val matchingTabId = _tabs.value.find { it.url.equals(normalizedUrl, ignoreCase = true) }?.id
    val tabFavicon = matchingTabId?.let { _tabFavicons.value[it] } ?: _tabFavicons.value[_activeTabId.value]
      ?.takeIf { currentTab()?.url?.equals(normalizedUrl, ignoreCase = true) == true }

    viewModelScope.launch(Dispatchers.IO) {
      val iconBitmap = webAppManager.generateAppIcon(cleanApp.title, cleanApp.colorHex, tabFavicon)
      webAppManager.saveIcon(cleanApp.id, iconBitmap)
      workspaceStore.upsertWebApp(cleanApp)
      if (settings.value.desktopModeEnabled) {
        workspaceStore.pinAppToDesktop(cleanApp.id)
      }
      _webAppIcons.update { it + (cleanApp.id to iconBitmap) }
      scheduleAutoBackup(delayMs = 800L)

      val pinned = if (pinShortcut) webAppManager.pinShortcutToHomeScreen(cleanApp, iconBitmap) else false
      if (openNow) {
        mainHandler.post {
          if (settings.value.desktopModeEnabled) {
            openWebAppInDesktop(cleanApp)
          } else {
            webAppManager.launchWebApp(cleanApp)
          }
        }
      }
      _snackbars.emit(
        UndoEvent(
          when {
            settings.value.desktopModeEnabled && openNow -> "«${cleanApp.title}» convertida en app y abierta en Dex"
            settings.value.desktopModeEnabled -> "«${cleanApp.title}» añadida al escritorio Dex"
            pinned -> "Instalando «${cleanApp.title}» en la pantalla de inicio"
            openNow -> "Abriendo «${cleanApp.title}» como app independiente"
            else -> "App «${cleanApp.title}» guardada"
          },
        ),
      )
    }
  }

  fun launchInstalledWebApp(app: InstalledWebApp) {
    if (!webAppManager.launchWebApp(app)) {
      viewModelScope.launch { _snackbars.emit(UndoEvent("No se pudo abrir ${app.title}")) }
    }
  }

  fun repinInstalledWebApp(app: InstalledWebApp) {
    viewModelScope.launch(Dispatchers.IO) {
      val icon = webAppManager.resolveOrCreateIcon(app)
      val ok = webAppManager.pinShortcutToHomeScreen(app, icon)
      _snackbars.emit(
        UndoEvent(
          if (ok) "Acceso directo de «${app.title}» enviado a inicio"
          else "Tu launcher no permite fijar accesos directos automáticamente",
        ),
      )
    }
  }

  fun removeInstalledWebApp(app: InstalledWebApp) {
    workspaceStore.removeWebApp(app.id)
    webAppManager.deleteIcon(app.id)
    _webAppIcons.update { it - app.id }
    scheduleAutoBackup(delayMs = 800L)
    viewModelScope.launch {
      _snackbars.emit(UndoEvent("«${app.title}» eliminada de DexBrowser"))
    }
  }

  fun notifyMessage(message: String) {
    viewModelScope.launch { _snackbars.emit(UndoEvent(message)) }
  }

  private suspend fun buildBackupPayload(): KomaBackupPayload = KomaBackupPayload(
    exportedAt = System.currentTimeMillis(),
    settings = settings.value,
    bookmarks = localRepo.getAllBookmarks(),
    history = localRepo.getRecentHistory(),
    downloads = localRepo.getAllDownloads(),
    savedTabs = localRepo.loadSavedTabs(),
    tabGroups = workspaceStore.tabGroups.value,
    tabGroupAssignments = workspaceStore.tabGroupAssignments.value,
    favorites = workspaceStore.favorites.value,
    recentSearches = workspaceStore.recentSearches.value,
    installedWebApps = workspaceStore.installedWebApps.value,
    spaces = workspaceStore.spaces.value,
    spaceFavorites = workspaceStore.spaceFavorites.value,
    siteRules = workspaceStore.siteRules.value,
  )

  fun removeRecentSearch(query: String) {
    workspaceStore.removeSearch(query)
    scheduleAutoBackup()
  }

  fun clearRecentSearches() {
    workspaceStore.clearSearches()
    scheduleAutoBackup()
  }

  fun createTabGroup(name: String, colorIndex: Int, initialTabId: String? = null) {
    val group = workspaceStore.createGroup(name, colorIndex)
    if (initialTabId != null) {
      assignTabToGroup(initialTabId, group.id)
    } else {
      scheduleAutoBackup()
    }
  }

  fun updateTabGroup(groupId: String, name: String, colorIndex: Int) {
    workspaceStore.updateGroup(groupId, name, colorIndex)
    scheduleAutoBackup()
  }

  fun toggleTabGroupCollapsed(groupId: String) {
    workspaceStore.toggleGroupCollapsed(groupId)
  }

  fun deleteTabGroup(groupId: String) {
    workspaceStore.deleteGroup(groupId)
    _tabs.update { list -> list.map { if (it.groupId == groupId) it.copy(groupId = null) else it } }
    scheduleAutoBackup()
  }

  fun assignTabToGroup(tabId: String, groupId: String?) {
    workspaceStore.assignTab(tabId, groupId)
    updateTab(tabId) { it.copy(groupId = groupId) }
    scheduleAutoBackup()
  }

  fun addFavorite(title: String, url: String) {
    val normalized = if (url == "koma://bitwarden") url else UrlUtils.resolveInput(url, settings.value.resolveSearchTemplate())
    if (normalized.isBlank()) return
    val ok = workspaceStore.addFavorite(title.ifBlank { UrlUtils.displayHost(normalized) }, normalized)
    viewModelScope.launch {
      if (ok) {
        scheduleAutoBackup()
        _snackbars.emit(UndoEvent("Favorito guardado"))
      } else {
        _snackbars.emit(UndoEvent("Máximo ${WorkspaceStore.MAX_FAVORITES} favoritos permitidos"))
      }
    }
  }

  fun updateFavorite(id: String, title: String, url: String) {
    val normalized = if (url == "koma://bitwarden") url else UrlUtils.resolveInput(url, settings.value.resolveSearchTemplate())
    if (normalized.isBlank()) return
    workspaceStore.updateFavorite(id, title, normalized)
    scheduleAutoBackup()
  }

  fun removeFavorite(id: String) {
    workspaceStore.removeFavorite(id)
    scheduleAutoBackup()
  }

  private fun scheduleAutoBackup(delayMs: Long = 2000L) {
    autoBackupJob?.cancel()
    autoBackupJob = viewModelScope.launch {
      kotlinx.coroutines.delay(delayMs)
      val payload = buildBackupPayload()
      backupManager.saveAutoBackup(payload)
    }
  }

  fun exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
      val payload = buildBackupPayload()
      backupManager.saveAutoBackup(payload)
      backupManager.exportToUri(uri, payload).onSuccess {
        _snackbars.emit(UndoEvent("Copia local guardada (${payload.bookmarks.size} marcadores)"))
      }.onFailure { err ->
        _snackbars.emit(UndoEvent("No se pudo guardar la copia: ${err.message ?: "error"}"))
      }
    }
  }

  fun importBackupFromUri(uri: Uri) {
    viewModelScope.launch {
      backupManager.importFromUri(uri).onSuccess { payload ->
        settingsRepo.restoreAllSettings(payload.settings)
        localRepo.restoreBackupData(
          bookmarks = payload.bookmarks,
          history = payload.history,
          downloads = payload.downloads,
          savedTabs = payload.savedTabs,
        )
        workspaceStore.restoreWorkspace(
          groups = payload.tabGroups,
          assignments = payload.tabGroupAssignments,
          favorites = payload.favorites,
          recentSearches = payload.recentSearches,
          installedWebApps = payload.installedWebApps,
          spaces = payload.spaces,
          spaceFavorites = payload.spaceFavorites,
          siteRules = payload.siteRules,
        )
        loadWebAppIcons()
        backupManager.saveAutoBackup(payload)
        if (payload.savedTabs.isNotEmpty()) {
          val restoredTabs = payload.savedTabs.map { entity ->
            TabState(
              id = entity.id,
              url = entity.url,
              title = entity.title.ifBlank { "Nueva pestaña" },
              isPrivate = false,
              isDesktopMode = entity.isDesktopMode,
              isBitwardenVault = UrlUtils.isBitwardenVaultUrl(entity.url, payload.settings.bitwardenServerUrl),
              zoomPercent = payload.settings.defaultZoomPercent,
              lastAccessed = entity.lastAccessed,
              groupId = workspaceStore.groupIdForTab(entity.id),
              isPinned = entity.isPinned,
              spaceId = entity.spaceId.ifBlank { KomaSpace.DEFAULT_SPACE_ID },
              isMuted = entity.isMuted,
            )
          }
          sessions.values.forEach { runCatching { it.close() } }
          sessions.clear()
          lastActiveSession = null
          _tabs.value = restoredTabs
          val targetActive = payload.savedTabs.firstOrNull { it.isActive }?.id ?: restoredTabs.first().id
          _activeTabId.value = targetActive
          restoredTabs.firstOrNull { it.id == targetActive }?.let { activeTab ->
            if (!activeTab.isHomePage) {
              ensureSession(activeTab).loadUri(activeTab.url)
            }
          }
        }
        _snackbars.emit(
          UndoEvent("Datos restaurados (${payload.bookmarks.size} marcadores, ${payload.savedTabs.size} pestañas)"),
        )
      }.onFailure { err ->
        _snackbars.emit(UndoEvent("Copia inválida: ${err.message ?: "error"}"))
      }
    }
  }

  private fun updateTab(tabId: String, transform: (TabState) -> TabState) {
    _tabs.update { list ->
      list.map { if (it.id == tabId) transform(it) else it }
    }
  }

  private fun persistNormalTabs() {
    if (!settings.value.restoreTabs) return
    val snapshot = _tabs.value
    val active = _activeTabId.value
    viewModelScope.launch {
      localRepo.persistTabs(snapshot, active)
      scheduleAutoBackup(delayMs = 2500L)
    }
  }

  override fun onCleared() {
    super.onCleared()
    autoBackupJob?.cancel()
    mainHandler.removeCallbacksAndMessages(null)
    geckoEngine.clearCallbacks()
    geckoEngine.inspectorBridge.onFaviconDetected = null
    geckoEngine.inspectorBridge.onBrandColorDetected = null
    geckoEngine.inspectorBridge.onMediaStateDetected = null
    geckoEngine.inspectorBridge.onTranslateNodesCollected = null
    faviconCache.evictAll()
    failedFaviconUrls.clear()
    attachedGeckoView = null
    sessions.values.forEach { runCatching { it.close() } }
    sessions.clear()
    webAppSessions.values.forEach { runCatching { it.close() } }
    webAppSessions.clear()
  }
}
