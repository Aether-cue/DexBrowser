package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.example.data.BrowserSettings
import com.example.data.ClearDataOptions
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionCatalogItem
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState
import com.example.data.PendingExtensionPrompt
import com.example.data.ThemeMode
import com.example.data.TrackingLevel
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.Image
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController
import org.mozilla.geckoview.WebRequestError

data class ActivePopupState(
  val extensionId: String,
  val extensionName: String,
  val session: GeckoSession,
  val popupUrl: String? = null,
  val optionsPageUrl: String? = null,
  val iconBitmap: Bitmap? = null,
)

class GeckoEngineManager(private val appContext: Context) {

  private val tag = "KomaGeckoEngine"

  @Volatile
  private var _runtime: GeckoRuntime? = null
  val runtime: GeckoRuntime
    get() = getOrCreateRuntime()

  private val _extensions = MutableStateFlow<List<InstalledExtensionState>>(emptyList())
  val extensions: StateFlow<List<InstalledExtensionState>> = _extensions.asStateFlow()

  private val _extensionIcons = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
  val extensionIcons: StateFlow<Map<String, Bitmap>> = _extensionIcons.asStateFlow()

  private val _pendingPrompt = MutableStateFlow<PendingExtensionPrompt?>(null)
  val pendingPrompt: StateFlow<PendingExtensionPrompt?> = _pendingPrompt.asStateFlow()

  private val _activePopup = MutableStateFlow<ActivePopupState?>(null)
  val activePopup: StateFlow<ActivePopupState?> = _activePopup.asStateFlow()

  private val _extensionMessage = MutableStateFlow<String?>(null)
  val extensionMessage: StateFlow<String?> = _extensionMessage.asStateFlow()

  val inspectorBridge = KomaInspectorBridge()
  private val defaultInstallAutoApproveIds = ConcurrentHashMap.newKeySet<String>()
  private val installedWebExtensions = ConcurrentHashMap<String, WebExtension>()
  private val defaultActions = ConcurrentHashMap<String, WebExtension.Action>()
  private val sessionActions = ConcurrentHashMap<GeckoSession, ConcurrentHashMap<String, WebExtension.Action>>()
  private val pendingInstalls = ConcurrentHashMap<String, InstalledExtensionState>()
  private val installedUrlToId = ConcurrentHashMap<String, String>()
  private val knownPopupUrls = ConcurrentHashMap<String, String>()
  private val pendingOpenAsTabExtIds = ConcurrentHashMap.newKeySet<String>()

  private var didBootstrapDefaults = false
  private var activeTabProvider: (() -> GeckoSession?)? = null
  private var allSessionsProvider: (() -> List<GeckoSession>)? = null
  private var openUrlCallback: ((String, Boolean) -> Unit)? = null
  private var createExtensionTabCallback: ((String, Boolean) -> GeckoResult<GeckoSession>)? = null
  private var closeExtensionTabCallback: ((GeckoSession) -> Unit)? = null
  private var activateExtensionTabCallback: ((GeckoSession) -> Unit)? = null
  private var popupPromptDelegateProvider: (() -> GeckoSession.PromptDelegate)? = null

  fun attachCallbacks(
    activeSessionProvider: () -> GeckoSession?,
    allSessionsProvider: () -> List<GeckoSession>,
    onOpenNewTab: (url: String, isPrivate: Boolean) -> Unit,
    onCreateExtensionTabSession: (url: String, active: Boolean) -> GeckoResult<GeckoSession>,
    onCloseExtensionTabSession: (GeckoSession) -> Unit,
    onActivateExtensionTabSession: (GeckoSession) -> Unit,
    popupPromptDelegateProvider: () -> GeckoSession.PromptDelegate,
  ) {
    this.activeTabProvider = activeSessionProvider
    this.allSessionsProvider = allSessionsProvider
    this.openUrlCallback = onOpenNewTab
    this.createExtensionTabCallback = onCreateExtensionTabSession
    this.closeExtensionTabCallback = onCloseExtensionTabSession
    this.activateExtensionTabCallback = onActivateExtensionTabSession
    this.popupPromptDelegateProvider = popupPromptDelegateProvider
  }

  fun clearCallbacks() {
    this.activeTabProvider = null
    this.allSessionsProvider = null
    this.openUrlCallback = null
    this.createExtensionTabCallback = null
    this.closeExtensionTabCallback = null
    this.activateExtensionTabCallback = null
    this.popupPromptDelegateProvider = null
  }

  private fun getOrCreateRuntime(): GeckoRuntime {
    _runtime?.let { return it }
    return synchronized(this) {
      _runtime?.let { return@synchronized it }
      val contentBlocking = ContentBlocking.Settings.Builder()
        .antiTracking(
          ContentBlocking.AntiTracking.DEFAULT or
            ContentBlocking.AntiTracking.STP or
            ContentBlocking.AntiTracking.CRYPTOMINING or
            ContentBlocking.AntiTracking.FINGERPRINTING,
        )
        .safeBrowsing(ContentBlocking.SafeBrowsing.DEFAULT)
        .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS)
        .cookieBehaviorPrivateMode(ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY)
        .enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.STRICT)
        .build()

      val settings = GeckoRuntimeSettings.Builder()
        .contentBlocking(contentBlocking)
        .javaScriptEnabled(true)
        .aboutConfigEnabled(false)
        .consoleOutput(false)
        .automaticFontSizeAdjustment(true)
        .allowInsecureConnections(GeckoRuntimeSettings.HTTPS_ONLY_PRIVATE)
        .build()

      val created = runCatching {
        GeckoRuntime.create(appContext, settings)
      }.getOrElse {
        GeckoRuntime.getDefault(appContext)
      }
      _runtime = created
      configureWebExtensions(created)
      created
    }
  }

  fun applySettings(settings: BrowserSettings) {
    val rtSettings = runtime.settings
    rtSettings.javaScriptEnabled = settings.javaScriptEnabled
    rtSettings.preferredColorScheme = when (settings.themeMode) {
      ThemeMode.LIGHT -> GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
      ThemeMode.DARK -> GeckoRuntimeSettings.COLOR_SCHEME_DARK
      ThemeMode.SYSTEM -> GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
    }
    rtSettings.allowInsecureConnections = if (settings.httpsOnly) {
      GeckoRuntimeSettings.HTTPS_ONLY
    } else {
      GeckoRuntimeSettings.HTTPS_ONLY_PRIVATE
    }

    val etpLevel = when (settings.trackingLevel) {
      TrackingLevel.STRICT -> ContentBlocking.EtpLevel.STRICT
      TrackingLevel.STANDARD -> ContentBlocking.EtpLevel.DEFAULT
    }
    rtSettings.contentBlocking.enhancedTrackingProtectionLevel = etpLevel
    val cookiePolicy = when {
      settings.blockThirdPartyCookies -> ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS
      settings.trackingLevel == TrackingLevel.STRICT -> ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY
      else -> ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS
    }
    rtSettings.contentBlocking.cookieBehavior = cookiePolicy
    rtSettings.contentBlocking.cookieBehaviorPrivateMode = cookiePolicy
    rtSettings.contentBlocking.setSafeBrowsing(
      if (settings.safeBrowsing) ContentBlocking.SafeBrowsing.DEFAULT
      else ContentBlocking.SafeBrowsing.NONE,
    )
    runCatching {
      rtSettings.setGlobalPrivacyControl(settings.globalPrivacyControl)
      rtSettings.setForceUserScalableEnabled(settings.forceEnableZoom)
    }.onFailure { err ->
      Log.w(tag, "Failed updating privacy/zoom runtime settings: ${err.message}")
    }
    runCatching {
      if (settings.textZoomPercent == 100) {
        if (!rtSettings.automaticFontSizeAdjustment) {
          rtSettings.fontSizeFactor = 1.0f
          rtSettings.automaticFontSizeAdjustment = true
        }
      } else {
        rtSettings.automaticFontSizeAdjustment = false
        rtSettings.fontSizeFactor = (settings.textZoomPercent / 100f).coerceIn(0.75f, 1.75f)
      }
    }.onFailure { err ->
      Log.w(tag, "Failed updating font size settings: ${err.message}")
    }
  }

  fun createSession(
    isPrivate: Boolean,
    desktopMode: Boolean,
    openImmediately: Boolean = true,
  ): GeckoSession {
    val sessionSettings = GeckoSessionSettings.Builder()
      .usePrivateMode(isPrivate)
      .useTrackingProtection(true)
      .userAgentMode(
        if (desktopMode) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
        else GeckoSessionSettings.USER_AGENT_MODE_MOBILE,
      )
      .build()
    return GeckoSession(sessionSettings).apply {
      if (openImmediately) open(runtime)
      inspectorBridge.attachToSession(this)
      attachExtensionsToSession(this)
    }
  }

  fun onSessionActivated(previous: GeckoSession?, next: GeckoSession?) {
    val controller = runtime.webExtensionController
    if (previous != null && previous !== next) {
      runCatching { controller.setTabActive(previous, false) }
    }
    if (next != null) {
      runCatching { controller.setTabActive(next, true) }
    }
  }

  fun onSessionClosed(session: GeckoSession) {
    sessionActions.remove(session)
    runCatching { runtime.webExtensionController.setTabActive(session, false) }
  }

  fun clearBrowsingData(onComplete: () -> Unit) {
    val flags = StorageController.ClearFlags.ALL
    runtime.storageController.clearData(flags).accept(
      { onComplete() },
      { err ->
        Log.w(tag, "clearData error: ${err?.message}")
        onComplete()
      },
    )
  }

  fun clearSelectedData(options: ClearDataOptions, onComplete: () -> Unit) {
    var flags = 0L
    if (options.cache) {
      flags = flags or StorageController.ClearFlags.ALL_CACHES
    }
    if (options.cookiesAndLogins) {
      flags = flags or StorageController.ClearFlags.COOKIES or
        StorageController.ClearFlags.SITE_DATA or
        StorageController.ClearFlags.AUTH_SESSIONS
    }
    if (flags == 0L) {
      onComplete()
      return
    }
    runtime.storageController.clearData(flags).accept(
      { onComplete() },
      { err ->
        Log.w(tag, "clearSelectedData error: ${err?.message}")
        onComplete()
      },
    )
  }

  private fun configureWebExtensions(rt: GeckoRuntime) {
    val controller = rt.webExtensionController
    controller.enableExtensionProcessSpawning()
    controller.setPromptDelegate(object : WebExtensionController.PromptDelegate {
      override fun onInstallPromptRequest(
        extension: WebExtension,
        permissions: Array<out String>,
        origins: Array<out String>,
        dataCollectionPermissions: Array<out String>,
      ): GeckoResult<WebExtension.PermissionPromptResponse>? {
        val extId = extension.id
        if (defaultInstallAutoApproveIds.remove(extId)) {
          return GeckoResult.fromValue(
            WebExtension.PermissionPromptResponse(
              true,
              true,
              false,
            ),
          )
        }

        val result = GeckoResult<WebExtension.PermissionPromptResponse>()
        val permissionSummary = buildList {
          permissions.filter { it.isNotBlank() }.forEach { add(it) }
          origins.filter { it.isNotBlank() }.forEach { add("Acceso: $it") }
          dataCollectionPermissions.filter { it.isNotBlank() }.forEach { add("Datos: $it") }
        }
        _pendingPrompt.value = PendingExtensionPrompt(
          name = extension.metaData.name ?: extId,
          version = extension.metaData.version ?: "",
          permissions = permissionSummary,
          onDecision = { allow ->
            _pendingPrompt.value = null
            result.complete(
              WebExtension.PermissionPromptResponse(allow, allow, false),
            )
          },
        )
        return result
      }

      override fun onUpdatePrompt(
        extension: WebExtension,
        newPermissions: Array<out String>,
        newOrigins: Array<out String>,
        newDataCollectionPermissions: Array<out String>,
      ): GeckoResult<AllowOrDeny>? {
        val permissionSummary = buildList {
          newPermissions.filter { it.isNotBlank() }.forEach { add("Nuevo permiso: $it") }
          newOrigins.filter { it.isNotBlank() }.forEach { add("Nuevo acceso: $it") }
          newDataCollectionPermissions.filter { it.isNotBlank() }.forEach { add("Nuevos datos: $it") }
        }
        if (permissionSummary.isEmpty()) {
          return GeckoResult.fromValue(AllowOrDeny.ALLOW)
        }
        val result = GeckoResult<AllowOrDeny>()
        _pendingPrompt.value = PendingExtensionPrompt(
          name = "${extension.metaData.name ?: extension.id} (Actualización)",
          version = extension.metaData.version ?: "",
          permissions = permissionSummary,
          onDecision = { allow ->
            _pendingPrompt.value = null
            result.complete(if (allow) AllowOrDeny.ALLOW else AllowOrDeny.DENY)
          },
        )
        return result
      }

      override fun onOptionalPrompt(
        extension: WebExtension,
        permissions: Array<out String>,
        origins: Array<out String>,
        dataCollectionPermissions: Array<out String>,
      ): GeckoResult<AllowOrDeny>? {
        val result = GeckoResult<AllowOrDeny>()
        val permissionSummary = buildList {
          permissions.filter { it.isNotBlank() }.forEach { add(it) }
          origins.filter { it.isNotBlank() }.forEach { add("Acceso: $it") }
          dataCollectionPermissions.filter { it.isNotBlank() }.forEach { add("Datos: $it") }
        }
        _pendingPrompt.value = PendingExtensionPrompt(
          name = extension.metaData.name ?: extension.id,
          version = extension.metaData.version ?: "",
          permissions = permissionSummary,
          onDecision = { allow ->
            _pendingPrompt.value = null
            result.complete(if (allow) AllowOrDeny.ALLOW else AllowOrDeny.DENY)
          },
        )
        return result
      }
    })

    controller.setExtensionProcessDelegate(object : WebExtensionController.ExtensionProcessDelegate {
      override fun onDisabledProcessSpawning() {
        runCatching { controller.enableExtensionProcessSpawning() }
      }
    })

    controller.ensureBuiltIn(
      KomaInspectorBridge.EXTENSION_URI,
      KomaInspectorBridge.EXTENSION_ID,
    ).accept(
      { ext ->
        if (ext != null) {
          if (!ext.metaData.allowedInPrivateBrowsing) {
            controller.setAllowedInPrivateBrowsing(ext, true).accept(
              { updated -> inspectorBridge.onExtensionReady(updated ?: ext) },
              { inspectorBridge.onExtensionReady(ext) },
            )
          } else {
            inspectorBridge.onExtensionReady(ext)
          }
        } else {
          inspectorBridge.onExtensionFailed("La extensión interna devolvió null")
        }
      },
      { err ->
        val msg = err?.message ?: "Error desconocido al cargar inspector"
        Log.w(tag, "Failed loading built-in inspector: $msg")
        inspectorBridge.onExtensionFailed(msg)
      },
    )

    refreshInstalledExtensions(bootstrapDefaultsIfNeeded = true, targetRuntime = rt)
  }

  fun refreshInstalledExtensions(
    bootstrapDefaultsIfNeeded: Boolean = false,
    targetRuntime: GeckoRuntime = runtime,
  ) {
    targetRuntime.webExtensionController.list().accept(
      { installed ->
        val list = installed.orEmpty()
        list.forEach { ext ->
          if (ext.id != KomaInspectorBridge.EXTENSION_ID) {
            installedWebExtensions[ext.id] = ext
            attachExtensionDelegates(ext)
            pendingInstalls.remove(ext.id)
          }
        }
        val states = mergeWithCatalog(list)
        _extensions.value = states

        if (bootstrapDefaultsIfNeeded && !didBootstrapDefaults) {
          didBootstrapDefaults = true
          provisionMissingDefaultExtensions(list.map { it.id }.toSet())
        }
      },
      { err ->
        Log.w(tag, "Failed listing extensions: ${err?.message}")
        _extensions.value = mergeWithCatalog(emptyList())
      },
    )
  }

  private fun provisionMissingDefaultExtensions(installedIds: Set<String>) {
    ExtensionCatalog.defaultExtensions.forEach { item ->
      val alreadyInstalling = pendingInstalls[item.id]?.installStatus == ExtensionInstallStatus.INSTALLING
      if (item.id !in installedIds && !alreadyInstalling) {
        defaultInstallAutoApproveIds.add(item.id)
        installFromUrl(item.xpiUrl, expectedItem = item, silent = true)
      }
    }
  }

  fun retryDefaultExtensions() {
    val currentReady = _extensions.value
      .filter { it.installStatus == ExtensionInstallStatus.READY }
      .map { it.id }
      .toSet()
    provisionMissingDefaultExtensions(currentReady)
  }

  fun findMatchingInstalledExtension(urlOrId: String): InstalledExtensionState? {
    val clean = urlOrId.trim()
    if (clean.isBlank()) return null
    val readyList = _extensions.value.filter { it.installStatus == ExtensionInstallStatus.READY }
    if (readyList.isEmpty()) return null

    readyList.find { it.id.equals(clean, ignoreCase = true) }?.let { return it }

    installedUrlToId[clean]?.let { mappedId ->
      readyList.find { it.id.equals(mappedId, ignoreCase = true) }?.let { return it }
    }

    val detectedXpi = UrlUtils.detectAmoExtension(clean)?.first
    val catalogMatch = ExtensionCatalog.items.find {
      it.id.equals(clean, ignoreCase = true) ||
        it.xpiUrl.equals(clean, ignoreCase = true) ||
        it.amoPageUrl.equals(clean, ignoreCase = true) ||
        (detectedXpi != null && it.xpiUrl.equals(detectedXpi, ignoreCase = true))
    }
    if (catalogMatch != null) {
      readyList.find { it.id.equals(catalogMatch.id, ignoreCase = true) }?.let { return it }
    }

    val slug = UrlUtils.detectAmoExtension(clean)?.second
      ?: clean.substringBefore('?').substringAfterLast('/').removeSuffix(".xpi")
    val normalizedSlug = slug.lowercase().replace("-", " ").replace("_", " ").trim()
    if (normalizedSlug.length >= 3) {
      readyList.find {
        it.name.lowercase().replace("-", " ").replace("_", " ").trim() == normalizedSlug
      }?.let { return it }
    }

    return null
  }

  fun isExtensionInstalled(urlOrId: String): Boolean = findMatchingInstalledExtension(urlOrId) != null

  fun installCatalogItem(item: ExtensionCatalogItem) {
    installFromUrl(item.xpiUrl, expectedItem = item, silent = false)
  }

  fun installFromUrl(
    url: String,
    expectedItem: ExtensionCatalogItem? = null,
    silent: Boolean = false,
    targetRuntime: GeckoRuntime = runtime,
  ) {
    val cleanUrl = url.trim()
    if (cleanUrl.isBlank()) return

    val detectedXpi = UrlUtils.detectAmoExtension(cleanUrl)?.first
    val matchedCatalogItem = expectedItem ?: ExtensionCatalog.items.find {
      it.xpiUrl.equals(cleanUrl, ignoreCase = true) ||
        it.amoPageUrl.equals(cleanUrl, ignoreCase = true) ||
        (detectedXpi != null && it.xpiUrl.equals(detectedXpi, ignoreCase = true))
    }
    val targetId = matchedCatalogItem?.id ?: "pending:$cleanUrl"

    val alreadyInstalled = (matchedCatalogItem?.id?.let { findMatchingInstalledExtension(it) }
      ?: findMatchingInstalledExtension(cleanUrl))
    if (alreadyInstalled != null) {
      pendingInstalls.remove(targetId)
      pendingInstalls.remove("pending:$cleanUrl")
      if (!silent) {
        _extensionMessage.value = "${alreadyInstalled.name} ya está instalada"
      }
      refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
      return
    }
    if (pendingInstalls[targetId]?.installStatus == ExtensionInstallStatus.INSTALLING) {
      return
    }

    targetRuntime.webExtensionController.list().accept(
      { installedNow ->
        val currentList = installedNow.orEmpty()
        val liveMatch = currentList.find { ext ->
          (matchedCatalogItem != null && ext.id.equals(matchedCatalogItem.id, ignoreCase = true)) ||
            installedUrlToId[cleanUrl]?.equals(ext.id, ignoreCase = true) == true
        }
        if (liveMatch != null) {
          pendingInstalls.remove(targetId)
          pendingInstalls.remove("pending:$cleanUrl")
          if (!silent) {
            _extensionMessage.value = "${liveMatch.metaData.name ?: liveMatch.id} ya está instalada"
          }
          refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
        } else {
          performInstallFromUrl(cleanUrl, targetId, matchedCatalogItem, silent, targetRuntime)
        }
      },
      {
        performInstallFromUrl(cleanUrl, targetId, matchedCatalogItem, silent, targetRuntime)
      },
    )
  }

  private fun performInstallFromUrl(
    cleanUrl: String,
    targetId: String,
    matchedCatalogItem: ExtensionCatalogItem?,
    silent: Boolean,
    targetRuntime: GeckoRuntime,
  ) {
    if (pendingInstalls[targetId]?.installStatus == ExtensionInstallStatus.INSTALLING) {
      return
    }

    upsertPlaceholderStatus(
      id = targetId,
      name = matchedCatalogItem?.name ?: cleanUrl.substringAfterLast('/').ifBlank { "Extensión" },
      description = matchedCatalogItem?.summary ?: "Instalando desde $cleanUrl",
      isDefault = matchedCatalogItem?.isDefault == true,
      status = ExtensionInstallStatus.INSTALLING,
      errorMessage = null,
    )

    targetRuntime.webExtensionController.install(cleanUrl).accept(
      { extension ->
        pendingInstalls.remove(targetId)
        pendingInstalls.remove("pending:$cleanUrl")
        if (extension != null) {
          installedWebExtensions[extension.id] = extension
          installedUrlToId[cleanUrl] = extension.id
          matchedCatalogItem?.let { installedUrlToId[it.xpiUrl] = extension.id }
          pendingInstalls.remove(extension.id)
          defaultInstallAutoApproveIds.remove(extension.id)
          if (matchedCatalogItem?.isDefault == true && !extension.metaData.allowedInPrivateBrowsing) {
            attachExtensionDelegates(extension)
            refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
            targetRuntime.webExtensionController.setAllowedInPrivateBrowsing(extension, true).accept(
              { updated ->
                val finalExt = updated ?: extension
                installedWebExtensions[finalExt.id] = finalExt
                attachExtensionDelegates(finalExt)
                _extensionMessage.value = "${finalExt.metaData.name ?: finalExt.id} instalada"
                refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
              },
              {
                _extensionMessage.value = "${extension.metaData.name ?: extension.id} instalada"
                refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
              },
            )
          } else {
            attachExtensionDelegates(extension)
            _extensionMessage.value = "${extension.metaData.name ?: extension.id} instalada"
            refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
          }
        } else {
          refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
        }
      },
      { error ->
        defaultInstallAutoApproveIds.remove(targetId)
        pendingInstalls.remove(targetId)
        val msg = error?.message ?: "No se pudo descargar o validar la extensión"
        Log.w(tag, "Install failed for $cleanUrl: $msg")
        val alreadyReady = matchedCatalogItem != null &&
          _extensions.value.any { it.id == matchedCatalogItem.id && it.installStatus == ExtensionInstallStatus.READY }
        if (!alreadyReady) {
          upsertPlaceholderStatus(
            id = targetId,
            name = matchedCatalogItem?.name ?: cleanUrl.substringAfterLast('/').ifBlank { "Extensión" },
            description = matchedCatalogItem?.summary ?: cleanUrl,
            isDefault = matchedCatalogItem?.isDefault == true,
            status = ExtensionInstallStatus.ERROR,
            errorMessage = msg,
          )
          refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
        } else {
          refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false, targetRuntime = targetRuntime)
        }
        if (!silent) {
          _extensionMessage.value = "Error al instalar: $msg"
        }
      },
    )
  }

  fun installFromContentUri(uri: Uri) {
    runCatching {
      val importDir = File(appContext.cacheDir, "xpi_imports").apply { mkdirs() }
      val tempFile = File(importDir, "ext_${System.currentTimeMillis()}.xpi")
      appContext.contentResolver.openInputStream(uri)?.use { input ->
        tempFile.outputStream().use { output -> input.copyTo(output) }
      } ?: error("No se pudo abrir el archivo .xpi")

      val fileUri = Uri.fromFile(tempFile).toString()
      installFromUrl(fileUri, expectedItem = null, silent = false)
    }.onFailure { err ->
      _extensionMessage.value = err.message ?: "Error al leer archivo .xpi"
    }
  }

  fun setExtensionEnabled(state: InstalledExtensionState, enabled: Boolean) {
    val ext = state.webExtensionRef ?: return
    val result = if (enabled) {
      runtime.webExtensionController.enable(ext, WebExtensionController.EnableSource.USER)
    } else {
      runtime.webExtensionController.disable(ext, WebExtensionController.EnableSource.USER)
    }
    result.accept(
      { refreshInstalledExtensions(false) },
      { _extensionMessage.value = "No se pudo actualizar ${state.name}" },
    )
  }

  fun setAllowedInPrivate(state: InstalledExtensionState, allowed: Boolean) {
    val ext = state.webExtensionRef ?: return
    runtime.webExtensionController.setAllowedInPrivateBrowsing(ext, allowed).accept(
      { refreshInstalledExtensions(false) },
      { _extensionMessage.value = "No se pudo cambiar modo privado en ${state.name}" },
    )
  }

  fun uninstallExtension(state: InstalledExtensionState) {
    val ext = state.webExtensionRef ?: return
    runtime.webExtensionController.uninstall(ext).accept(
      {
        installedWebExtensions.remove(ext.id)
        defaultActions.remove(ext.id)
        sessionActions.values.forEach { it.remove(ext.id) }
        knownPopupUrls.remove(ext.id)
        _extensionIcons.update { it - ext.id }
        _extensionMessage.value = "${state.name} desinstalada"
        refreshInstalledExtensions(false)
      },
      { _extensionMessage.value = "No se pudo desinstalar ${state.name}" },
    )
  }

  fun openExtensionPopupById(extensionId: String, openAsPage: Boolean = false) {
    val state = _extensions.value.find { it.id.equals(extensionId, ignoreCase = true) }
    if (state == null || state.installStatus != ExtensionInstallStatus.READY) {
      _extensionMessage.value = "La extensión aún se está instalando"
      return
    }
    if (!state.enabled) {
      _extensionMessage.value = "${state.name} está desactivada"
      return
    }

    if (openAsPage) {
      val cachedPopup = knownPopupUrls[state.id]
      if (!cachedPopup.isNullOrBlank()) {
        closeActivePopup()
        openUrlCallback?.invoke(cachedPopup, false)
        return
      }
    }

    val action = findBestAction(state.id)
    if (action != null) {
      if (openAsPage) {
        pendingOpenAsTabExtIds.add(state.id)
      } else {
        pendingOpenAsTabExtIds.remove(state.id)
      }
      action.click()
      return
    }

    val optionsUrl = state.optionsPageUrl
    if (!optionsUrl.isNullOrBlank()) {
      openUrlCallback?.invoke(optionsUrl, false)
      return
    }

    refreshInstalledExtensions(bootstrapDefaultsIfNeeded = false)
    _extensionMessage.value = "${state.name} no tiene menú emergente activo todavía"
  }

  fun openExtensionOptionsById(extensionId: String) {
    val state = _extensions.value.find { it.id.equals(extensionId, ignoreCase = true) } ?: return
    val optionsUrl = state.optionsPageUrl ?: state.webExtensionRef?.metaData?.optionsPageUrl
    if (!optionsUrl.isNullOrBlank()) {
      closeActivePopup()
      openUrlCallback?.invoke(optionsUrl, false)
    } else {
      openExtensionPopupById(extensionId, openAsPage = true)
    }
  }

  fun convertActivePopupToTab() {
    val current = _activePopup.value ?: return
    val url = current.popupUrl ?: knownPopupUrls[current.extensionId]
    closeActivePopup()
    if (!url.isNullOrBlank()) {
      openUrlCallback?.invoke(url, false)
    } else {
      openExtensionPopupById(current.extensionId, openAsPage = true)
    }
  }

  fun closeActivePopup() {
    val current = _activePopup.value
    _activePopup.value = null
    runCatching { current?.session?.close() }
    activeTabProvider?.invoke()?.let { active ->
      runCatching { runtime.webExtensionController.setTabActive(active, true) }
    }
  }

  fun consumeMessage() {
    _extensionMessage.value = null
  }

  private fun findBestAction(extensionId: String): WebExtension.Action? {
    val active = activeTabProvider?.invoke()
    if (active != null) {
      sessionActions[active]?.get(extensionId)?.let { return it }
    }
    sessionActions.values.firstNotNullOfOrNull { it[extensionId] }?.let { return it }
    return defaultActions[extensionId]
  }

  private fun attachExtensionDelegates(extension: WebExtension) {
    extractIcon(extension.id, extension.metaData.icon)

    extension.setActionDelegate(object : WebExtension.ActionDelegate {
      override fun onBrowserAction(
        ext: WebExtension,
        session: GeckoSession?,
        action: WebExtension.Action,
      ) {
        val merged = defaultActions[ext.id]?.let { action.withDefault(it) } ?: action
        defaultActions[ext.id] = merged
        extractIcon(ext.id, merged.icon)
        updateBadge(ext.id, merged.badgeText, hasPopup = true)
      }

      override fun onPageAction(
        ext: WebExtension,
        session: GeckoSession?,
        action: WebExtension.Action,
      ) {
        val merged = defaultActions[ext.id]?.let { action.withDefault(it) } ?: action
        defaultActions[ext.id] = merged
        extractIcon(ext.id, merged.icon)
        updateBadge(ext.id, merged.badgeText, hasPopup = true)
      }

      override fun onOpenPopup(
        ext: WebExtension,
        action: WebExtension.Action,
      ): GeckoResult<GeckoSession>? = openPopupSession(ext, toggle = false)

      override fun onTogglePopup(
        ext: WebExtension,
        action: WebExtension.Action,
      ): GeckoResult<GeckoSession>? = openPopupSession(ext, toggle = true)
    })

    extension.tabDelegate = object : WebExtension.TabDelegate {
      override fun onNewTab(
        source: WebExtension,
        createDetails: WebExtension.CreateTabDetails,
      ): GeckoResult<GeckoSession>? {
        val url = createDetails.url ?: "about:blank"
        val makeActive = createDetails.active != false
        val creator = createExtensionTabCallback
        if (creator != null) {
          return creator.invoke(url, makeActive)
        }
        openUrlCallback?.invoke(url, false)
        return null
      }

      override fun onOpenOptionsPage(ext: WebExtension) {
        val optionsUrl = ext.metaData.optionsPageUrl
        if (!optionsUrl.isNullOrBlank()) {
          openUrlCallback?.invoke(optionsUrl, false)
        }
      }
    }

    allSessionsProvider?.invoke().orEmpty().forEach { session ->
      attachExtensionToSession(extension, session)
    }
    activeTabProvider?.invoke()?.let { active ->
      attachExtensionToSession(extension, active)
    }
  }

  fun attachExtensionsToSession(session: GeckoSession) {
    installedWebExtensions.values.forEach { ext ->
      if (ext.id != KomaInspectorBridge.EXTENSION_ID) {
        attachExtensionToSession(ext, session)
      }
    }
  }

  private fun attachExtensionToSession(extension: WebExtension, session: GeckoSession) {
    session.webExtensionController.setActionDelegate(
      extension,
      object : WebExtension.ActionDelegate {
        override fun onBrowserAction(
          ext: WebExtension,
          s: GeckoSession?,
          action: WebExtension.Action,
        ) {
          val base = defaultActions[ext.id]
          val merged = if (base != null) action.withDefault(base) else action
          val map = sessionActions.getOrPut(session) { ConcurrentHashMap() }
          map[ext.id] = merged
          if (base == null) defaultActions[ext.id] = merged
          extractIcon(ext.id, merged.icon)
          if (s == null || s === activeTabProvider?.invoke()) {
            updateBadge(ext.id, merged.badgeText, hasPopup = true)
          }
        }

        override fun onPageAction(
          ext: WebExtension,
          s: GeckoSession?,
          action: WebExtension.Action,
        ) {
          val base = defaultActions[ext.id]
          val merged = if (base != null) action.withDefault(base) else action
          val map = sessionActions.getOrPut(session) { ConcurrentHashMap() }
          map[ext.id] = merged
          extractIcon(ext.id, merged.icon)
          if (s == null || s === activeTabProvider?.invoke()) {
            updateBadge(ext.id, merged.badgeText, hasPopup = true)
          }
        }

        override fun onOpenPopup(
          ext: WebExtension,
          action: WebExtension.Action,
        ): GeckoResult<GeckoSession>? = openPopupSession(ext, toggle = false)

        override fun onTogglePopup(
          ext: WebExtension,
          action: WebExtension.Action,
        ): GeckoResult<GeckoSession>? = openPopupSession(ext, toggle = true)
      },
    )

    session.webExtensionController.setTabDelegate(
      extension,
      object : WebExtension.SessionTabDelegate {
        override fun onCloseTab(ext: WebExtension?, s: GeckoSession): GeckoResult<AllowOrDeny> {
          closeExtensionTabCallback?.invoke(s)
          return GeckoResult.fromValue(AllowOrDeny.ALLOW)
        }

        override fun onUpdateTab(
          ext: WebExtension,
          s: GeckoSession,
          updateDetails: WebExtension.UpdateTabDetails,
        ): GeckoResult<AllowOrDeny> {
          if (updateDetails.active == true) {
            activateExtensionTabCallback?.invoke(s)
          }
          return GeckoResult.fromValue(AllowOrDeny.ALLOW)
        }
      },
    )
  }

  private fun openPopupSession(ext: WebExtension, toggle: Boolean): GeckoResult<GeckoSession>? {
    if (pendingOpenAsTabExtIds.remove(ext.id)) {
      val probeSession = GeckoSession(GeckoSessionSettings.Builder().usePrivateMode(false).build())
      var dispatched = false
      probeSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
        override fun onLocationChange(
          s: GeckoSession,
          url: String?,
          perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
          hasUserGesture: Boolean,
        ) {
          val target = url?.takeIf { it.isNotBlank() && it != "about:blank" } ?: return
          if (!dispatched) {
            dispatched = true
            knownPopupUrls[ext.id] = target
            openUrlCallback?.invoke(target, false)
            runCatching { s.close() }
          }
        }
      }
      probeSession.open(runtime)
      return GeckoResult.fromValue(probeSession)
    }

    val current = _activePopup.value
    if (toggle && current != null && current.extensionId == ext.id) {
      closeActivePopup()
      return null
    }

    closeActivePopup()
    val popupSession = GeckoSession(
      GeckoSessionSettings.Builder()
        .usePrivateMode(false)
        .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_MOBILE)
        .displayMode(GeckoSessionSettings.DISPLAY_MODE_BROWSER)
        .allowJavascript(true)
        .build(),
    )
    popupSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
      override fun onLocationChange(
        s: GeckoSession,
        url: String?,
        perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
        hasUserGesture: Boolean,
      ) {
        val cleanUrl = url?.takeIf { it.isNotBlank() && it != "about:blank" } ?: return
        knownPopupUrls[ext.id] = cleanUrl
        _activePopup.update { cur ->
          if (cur != null && cur.session === s) cur.copy(popupUrl = cleanUrl) else cur
        }
      }

      override fun onNewSession(s: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
        val creator = createExtensionTabCallback
        if (creator != null) {
          return creator.invoke(uri, true)
        }
        openUrlCallback?.invoke(uri, false)
        return null
      }

      override fun onLoadError(
        s: GeckoSession,
        uri: String?,
        error: WebRequestError,
      ): GeckoResult<String>? = null
    }
    popupSession.contentDelegate = object : GeckoSession.ContentDelegate {
      override fun onCloseRequest(s: GeckoSession) {
        if (_activePopup.value?.session === s) {
          closeActivePopup()
        }
      }
    }
    popupPromptDelegateProvider?.invoke()?.let { delegate ->
      popupSession.promptDelegate = delegate
    }
    popupSession.open(runtime)
    _activePopup.value = ActivePopupState(
      extensionId = ext.id,
      extensionName = ext.metaData.name ?: ext.id,
      session = popupSession,
      popupUrl = knownPopupUrls[ext.id],
      optionsPageUrl = ext.metaData.optionsPageUrl?.takeIf { it.isNotBlank() },
      iconBitmap = _extensionIcons.value[ext.id],
    )
    return GeckoResult.fromValue(popupSession)
  }

  private fun extractIcon(extensionId: String, image: Image?) {
    if (image == null) return
    runCatching {
      image.getBitmap(96).accept(
        { bmp ->
          if (bmp != null && bmp.width > 0 && bmp.height > 0) {
            _extensionIcons.update { it + (extensionId to bmp) }
            _activePopup.update { cur ->
              if (cur != null && cur.extensionId == extensionId && cur.iconBitmap == null) {
                cur.copy(iconBitmap = bmp)
              } else {
                cur
              }
            }
          }
        },
        {},
      )
    }
  }

  private fun updateBadge(extensionId: String, badgeText: String?, hasPopup: Boolean) {
    _extensions.update { list ->
      list.map { item ->
        if (item.id == extensionId) {
          item.copy(badgeText = badgeText?.takeIf { it.isNotBlank() }, hasPopup = hasPopup)
        } else {
          item
        }
      }
    }
  }

  private fun mergeWithCatalog(installed: List<WebExtension>): List<InstalledExtensionState> {
    val existingMap = _extensions.value.associateBy { it.id }
    val installedIds = installed.map { it.id }.toSet()

    val installedStates = installed
      .filter { it.id != KomaInspectorBridge.EXTENSION_ID }
      .map { ext ->
        val catalogMatch = ExtensionCatalog.items.find { it.id == ext.id }
        val prev = existingMap[ext.id]
        pendingInstalls.remove(ext.id)
        if (catalogMatch != null) {
          pendingInstalls.remove("pending:${catalogMatch.xpiUrl}")
          pendingInstalls.remove("pending:${catalogMatch.amoPageUrl}")
        }
        InstalledExtensionState(
          id = ext.id,
          name = ext.metaData.name ?: catalogMatch?.name ?: ext.id,
          version = ext.metaData.version ?: "",
          description = ext.metaData.description ?: catalogMatch?.summary ?: "",
          enabled = ext.metaData.enabled,
          allowedInPrivate = ext.metaData.allowedInPrivateBrowsing,
          hasPopup = prev?.hasPopup ?: (findBestAction(ext.id) != null),
          badgeText = prev?.badgeText ?: defaultActions[ext.id]?.badgeText?.takeIf { it.isNotBlank() },
          isDefault = catalogMatch?.isDefault == true,
          installStatus = ExtensionInstallStatus.READY,
          optionsPageUrl = ext.metaData.optionsPageUrl?.takeIf { it.isNotBlank() },
          openOptionsPageInTab = ext.metaData.openOptionsPageInTab,
          baseUrl = ext.metaData.baseUrl?.takeIf { it.isNotBlank() },
          webExtensionRef = ext,
        )
      }

    val pendingStates = pendingInstalls.values.filter {
      it.id !in installedIds && (it.installStatus == ExtensionInstallStatus.INSTALLING ||
        it.installStatus == ExtensionInstallStatus.ERROR)
    }

    return (installedStates + pendingStates).sortedWith(
      compareByDescending<InstalledExtensionState> { it.isDefault }
        .thenBy { it.name.lowercase() },
    )
  }

  private fun upsertPlaceholderStatus(
    id: String,
    name: String,
    description: String,
    isDefault: Boolean,
    status: ExtensionInstallStatus,
    errorMessage: String?,
  ) {
    val entry = InstalledExtensionState(
      id = id,
      name = name,
      version = "",
      description = description,
      enabled = false,
      allowedInPrivate = false,
      hasPopup = false,
      isDefault = isDefault,
      installStatus = status,
      errorMessage = errorMessage,
    )
    pendingInstalls[id] = entry
    _extensions.update { list ->
      val existingIndex = list.indexOfFirst { it.id == id }
      if (existingIndex >= 0) {
        list.toMutableList().apply { set(existingIndex, entry) }
      } else {
        (list + entry).sortedWith(
          compareByDescending<InstalledExtensionState> { it.isDefault }
            .thenBy { it.name.lowercase() },
        )
      }
    }
  }
}
