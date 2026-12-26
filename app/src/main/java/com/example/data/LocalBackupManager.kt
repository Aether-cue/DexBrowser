package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class KomaBackupPayload(
  val version: Int = 4,
  val exportedAt: Long = System.currentTimeMillis(),
  val settings: BrowserSettings,
  val bookmarks: List<BookmarkEntity>,
  val history: List<HistoryEntity>,
  val downloads: List<DownloadEntity>,
  val savedTabs: List<SavedTabEntity>,
  val tabGroups: List<TabGroup> = emptyList(),
  val tabGroupAssignments: Map<String, String> = emptyMap(),
  val favorites: List<FavoriteSite> = emptyList(),
  val recentSearches: List<String> = emptyList(),
  val installedWebApps: List<InstalledWebApp> = emptyList(),
  val spaces: List<KomaSpace> = emptyList(),
  val spaceFavorites: Map<String, List<FavoriteSite>> = emptyMap(),
  val siteRules: Map<String, SiteRule> = emptyMap(),
)

data class BackupStatusState(
  val lastBackupMillis: Long? = null,
  val savedToDownloads: Boolean = false,
  val bookmarkCount: Int = 0,
  val tabCount: Int = 0,
)

class LocalBackupManager(private val context: Context) {

  companion object {
    private const val TAG = "KomaBackup"
    const val BACKUP_FILE_NAME = "koma_backup.json"
    private const val DOWNLOADS_SUBDIR = "Koma"
    private const val BACKUP_VERSION = 4
    private const val PREF_NAME = "koma_backup_meta"
    private const val KEY_MEDIASTORE_URI = "downloads_backup_uri"
    private const val KEY_LAST_BACKUP_TS = "last_backup_ts"
    private const val KEY_SAVED_DOWNLOADS = "saved_to_downloads"
  }

  private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
  private val internalBackupFile = File(context.filesDir, BACKUP_FILE_NAME)

  private val _status = MutableStateFlow(
    BackupStatusState(
      lastBackupMillis = prefs.getLong(KEY_LAST_BACKUP_TS, 0L).takeIf { it > 0L },
      savedToDownloads = prefs.getBoolean(KEY_SAVED_DOWNLOADS, false),
    ),
  )
  val status: StateFlow<BackupStatusState> = _status.asStateFlow()

  suspend fun saveAutoBackup(payload: KomaBackupPayload): Boolean = withContext(Dispatchers.IO) {
    runCatching {
      val jsonText = encodeJson(payload).toString(2)
      val tmpFile = File(context.filesDir, "$BACKUP_FILE_NAME.tmp")
      tmpFile.writeText(jsonText, Charsets.UTF_8)
      if (!tmpFile.renameTo(internalBackupFile)) {
        internalBackupFile.writeText(jsonText, Charsets.UTF_8)
        tmpFile.delete()
      }

      val downloadsOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        writeToDownloadsMediaStore(jsonText)
      } else {
        false
      }

      val ts = payload.exportedAt
      prefs.edit()
        .putLong(KEY_LAST_BACKUP_TS, ts)
        .putBoolean(KEY_SAVED_DOWNLOADS, downloadsOk)
        .apply()

      _status.update {
        it.copy(
          lastBackupMillis = ts,
          savedToDownloads = downloadsOk,
          bookmarkCount = payload.bookmarks.size,
          tabCount = payload.savedTabs.size,
        )
      }
      true
    }.onFailure { err ->
      Log.w(TAG, "Auto backup failed: ${err.message}")
    }.getOrDefault(false)
  }

  suspend fun exportToUri(uri: Uri, payload: KomaBackupPayload): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val jsonText = encodeJson(payload).toString(2)
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(jsonText.toByteArray(Charsets.UTF_8))
      } ?: error("No se pudo abrir el destino para guardar la copia")

      val ts = payload.exportedAt
      prefs.edit().putLong(KEY_LAST_BACKUP_TS, ts).apply()
      _status.update {
        it.copy(
          lastBackupMillis = ts,
          bookmarkCount = payload.bookmarks.size,
          tabCount = payload.savedTabs.size,
        )
      }
      Unit
    }
  }

  suspend fun importFromUri(uri: Uri): Result<KomaBackupPayload> = withContext(Dispatchers.IO) {
    runCatching {
      val text = context.contentResolver.openInputStream(uri)?.use { input ->
        input.bufferedReader(Charsets.UTF_8).readText()
      } ?: error("No se pudo leer el archivo de copia")
      decodeJson(JSONObject(text))
    }
  }

  suspend fun loadInternalBackupIfPresent(): KomaBackupPayload? = withContext(Dispatchers.IO) {
    runCatching {
      if (!internalBackupFile.exists() || internalBackupFile.length() == 0L) return@runCatching null
      val text = internalBackupFile.readText(Charsets.UTF_8)
      decodeJson(JSONObject(text))
    }.onFailure { err ->
      Log.w(TAG, "Internal backup read failed: ${err.message}")
    }.getOrNull()
  }

  private fun writeToDownloadsMediaStore(jsonText: String): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val resolver = context.contentResolver
    val savedUriStr = prefs.getString(KEY_MEDIASTORE_URI, null)
    val bytes = jsonText.toByteArray(Charsets.UTF_8)

    if (!savedUriStr.isNullOrBlank()) {
      val existingUri = Uri.parse(savedUriStr)
      val updated = runCatching {
        resolver.openOutputStream(existingUri, "wt")?.use { it.write(bytes) } != null
      }.getOrDefault(false)
      if (updated) return true
    }

    val relPath = "${Environment.DIRECTORY_DOWNLOADS}/$DOWNLOADS_SUBDIR/"
    val values = ContentValues().apply {
      put(MediaStore.Downloads.DISPLAY_NAME, BACKUP_FILE_NAME)
      put(MediaStore.Downloads.MIME_TYPE, "application/json")
      put(MediaStore.Downloads.RELATIVE_PATH, relPath)
      put(MediaStore.Downloads.IS_PENDING, 1)
    }

    val newUri = runCatching {
      resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
    }.getOrNull() ?: return false

    return runCatching {
      resolver.openOutputStream(newUri, "wt")?.use { it.write(bytes) }
        ?: error("OutputStream null")
      val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
      resolver.update(newUri, done, null, null)
      prefs.edit().putString(KEY_MEDIASTORE_URI, newUri.toString()).apply()
      true
    }.onFailure {
      runCatching { resolver.delete(newUri, null, null) }
    }.getOrDefault(false)
  }

  private fun encodeJson(payload: KomaBackupPayload): JSONObject {
    val s = payload.settings
    val settingsObj = JSONObject()
      .put("toolbarMode", s.toolbarMode.name)
      .put("searchEngineId", s.searchEngineId)
      .put("customSearchTemplate", s.customSearchTemplate)
      .put("themeMode", s.themeMode.name)
      .put("dynamicColor", s.dynamicColor)
      .put("materialYouSeed", s.materialYouSeed.name)
      .put("activeCustomPaletteId", s.activeCustomPaletteId ?: "")
      .put("customPalettesJson", BrowserSettingsRepository.encodeCustomPalettes(s.customPalettes))
      .put("amoledBlack", s.amoledBlack)
      .put("chameleonMaterialYou", s.chameleonMaterialYou)
      .put("cornerStyle", s.cornerStyle.name)
      .put("uiDensity", s.uiDensity.name)
      .put("animationSpeed", s.animationSpeed.name)
      .put("hapticFeedbackEnabled", s.hapticFeedbackEnabled)
      .put("trackingLevel", s.trackingLevel.name)
      .put("httpsOnly", s.httpsOnly)
      .put("doNotTrack", s.doNotTrack)
      .put("globalPrivacyControl", s.globalPrivacyControl)
      .put("blockThirdPartyCookies", s.blockThirdPartyCookies)
      .put("javaScriptEnabled", s.javaScriptEnabled)
      .put("blockPopups", s.blockPopups)
      .put("defaultDesktopMode", s.defaultDesktopMode)
      .put("restoreTabs", s.restoreTabs)
      .put("bitwardenServerUrl", s.bitwardenServerUrl)
      .put("textZoomPercent", s.textZoomPercent)
      .put("experimentalMaterialYouWeb", s.experimentalMaterialYouWeb)
      .put("webThemeIntensity", s.webThemeIntensity.name)
      .put("safeBrowsing", s.safeBrowsing)
      .put("blockPrivateScreenshots", s.blockPrivateScreenshots)
      .put("closePrivateTabsOnExit", s.closePrivateTabsOnExit)
      .put("autoClearCacheOnExit", s.autoClearCacheOnExit)
      .put("autoClearCookiesOnExit", s.autoClearCookiesOnExit)
      .put("autoClearHistoryOnExit", s.autoClearHistoryOnExit)
      .put("confirmDownloads", s.confirmDownloads)
      .put("wifiOnlyDownloadWarning", s.wifiOnlyDownloadWarning)
      .put("maxConcurrentDownloads", s.maxConcurrentDownloads)
      .put("keepScreenOn", s.keepScreenOn)
      .put("saveRecentSearches", s.saveRecentSearches)
      .put("immersiveMode", s.immersiveMode)
      .put("homePageUrl", s.homePageUrl)
      .put("defaultZoomPercent", s.defaultZoomPercent)
      .put("forceEnableZoom", s.forceEnableZoom)
      .put("preferredTranslateLang", s.preferredTranslateLang)
      .put("externalAppBehavior", s.externalAppBehavior.name)
      .put("blockExternalAppsInDesktopMode", s.blockExternalAppsInDesktopMode)
      .put("autoplayPolicy", s.autoplayPolicy.name)
      .put("autoEnterPip", s.autoEnterPip)
      .put("customNewTabGreeting", s.customNewTabGreeting)
      .put("showNewTabFavorites", s.showNewTabFavorites)
      .put("showNewTabWebApps", s.showNewTabWebApps)
      .put("showNewTabShortcuts", s.showNewTabShortcuts)
      .put("desktopModeEnabled", s.desktopModeEnabled)
      .put("activeSpaceId", s.activeSpaceId)

    val bookmarksArr = JSONArray().apply {
      payload.bookmarks.forEach { b ->
        put(
          JSONObject()
            .put("title", b.title)
            .put("url", b.url)
            .put("folder", b.folder)
            .put("createdAt", b.createdAt),
        )
      }
    }

    val historyArr = JSONArray().apply {
      payload.history.forEach { h ->
        put(
          JSONObject()
            .put("title", h.title)
            .put("url", h.url)
            .put("visitedAt", h.visitedAt),
        )
      }
    }

    val downloadsArr = JSONArray().apply {
      payload.downloads.forEach { d ->
        put(
          JSONObject()
            .put("systemDownloadId", d.systemDownloadId)
            .put("fileName", d.fileName)
            .put("url", d.url)
            .put("mimeType", d.mimeType)
            .put("contentLength", d.contentLength)
            .put("downloadedBytes", d.downloadedBytes)
            .put("localUri", d.localUri ?: "")
            .put("status", d.status)
            .put("createdAt", d.createdAt),
        )
      }
    }

    val tabsArr = JSONArray().apply {
      payload.savedTabs.forEach { t ->
        put(
          JSONObject()
            .put("id", t.id)
            .put("url", t.url)
            .put("title", t.title)
            .put("isDesktopMode", t.isDesktopMode)
            .put("isActive", t.isActive)
            .put("lastAccessed", t.lastAccessed)
            .put("isPinned", t.isPinned)
            .put("spaceId", t.spaceId)
            .put("isMuted", t.isMuted),
        )
      }
    }

    val groupsArr = JSONArray().apply {
      payload.tabGroups.forEach { g ->
        put(
          JSONObject()
            .put("id", g.id)
            .put("name", g.name)
            .put("colorIndex", g.colorIndex)
            .put("isCollapsed", g.isCollapsed),
        )
      }
    }

    val assignmentsObj = JSONObject().apply {
      payload.tabGroupAssignments.forEach { (tabId, gid) -> put(tabId, gid) }
    }

    val favsArr = JSONArray().apply {
      payload.favorites.take(WorkspaceStore.MAX_FAVORITES).forEach { f ->
        put(
          JSONObject()
            .put("id", f.id)
            .put("title", f.title)
            .put("url", f.url)
            .put("isBitwarden", f.isBitwarden),
        )
      }
    }

    val searchesArr = JSONArray().apply {
      payload.recentSearches.take(WorkspaceStore.MAX_RECENT_SEARCHES).forEach { put(it) }
    }

    val webAppsArr = JSONArray().apply {
      payload.installedWebApps.forEach { app ->
        put(
          JSONObject()
            .put("id", app.id)
            .put("title", app.title)
            .put("url", app.url)
            .put("colorHex", app.colorHex)
            .put("isFullscreen", app.isFullscreen)
            .put("createdAt", app.createdAt),
        )
      }
    }

    val spacesArr = JSONArray().apply {
      payload.spaces.forEach { sp ->
        put(
          JSONObject()
            .put("id", sp.id)
            .put("name", sp.name)
            .put("iconKey", sp.iconKey)
            .put("seed", sp.seed.name)
            .put("customPaletteId", sp.customPaletteId ?: ""),
        )
      }
    }

    val spaceFavsObj = JSONObject().apply {
      payload.spaceFavorites.forEach { (sid, list) ->
        put(
          sid,
          JSONArray().apply {
            list.take(WorkspaceStore.MAX_FAVORITES).forEach { f ->
              put(
                JSONObject()
                  .put("id", f.id)
                  .put("title", f.title)
                  .put("url", f.url)
                  .put("isBitwarden", f.isBitwarden),
              )
            }
          },
        )
      }
    }

    val siteRulesObj = JSONObject().apply {
      payload.siteRules.forEach { (host, r) ->
        put(
          host,
          JSONObject()
            .put("camera", r.camera.name)
            .put("microphone", r.microphone.name)
            .put("location", r.location.name)
            .put("notifications", r.notifications.name)
            .put("javaScript", r.javaScript.name)
            .put("desktopMode", r.desktopMode.name)
            .put("materialYouWeb", r.materialYouWeb.name)
            .put("customZoomPercent", r.customZoomPercent ?: -1)
            .put("externalAppMode", r.externalAppMode.name)
            .put("externalAppUntilMillis", r.externalAppUntilMillis),
        )
      }
    }

    return JSONObject()
      .put("version", BACKUP_VERSION)
      .put("exportedAt", payload.exportedAt)
      .put("settings", settingsObj)
      .put("bookmarks", bookmarksArr)
      .put("history", historyArr)
      .put("downloads", downloadsArr)
      .put("savedTabs", tabsArr)
      .put("tabGroups", groupsArr)
      .put("tabGroupAssignments", assignmentsObj)
      .put("favorites", favsArr)
      .put("recentSearches", searchesArr)
      .put("installedWebApps", webAppsArr)
      .put("spaces", spacesArr)
      .put("spaceFavorites", spaceFavsObj)
      .put("siteRules", siteRulesObj)
  }

  private fun decodeJson(root: JSONObject): KomaBackupPayload {
    val sObj = root.optJSONObject("settings") ?: JSONObject()
    val customPalettes = BrowserSettingsRepository.decodeCustomPalettes(sObj.optString("customPalettesJson"))
    val activeCustomId = sObj.optString("activeCustomPaletteId").takeIf { id ->
      id.isNotBlank() && customPalettes.any { it.id == id }
    }
    val settings = BrowserSettings(
      toolbarMode = ToolbarMode.entries.find { it.name == sObj.optString("toolbarMode") }
        ?: ToolbarMode.COMPACT_TOP,
      searchEngineId = sObj.optString("searchEngineId").ifBlank { SearchEnginePreset.DUCKDUCKGO.id },
      customSearchTemplate = sObj.optString("customSearchTemplate").ifBlank { "https://duckduckgo.com/?q=%s" },
      themeMode = ThemeMode.entries.find { it.name == sObj.optString("themeMode") }
        ?: ThemeMode.SYSTEM,
      dynamicColor = sObj.optBoolean("dynamicColor", true),
      materialYouSeed = MaterialYouSeed.entries.find { it.name == sObj.optString("materialYouSeed") }
        ?: MaterialYouSeed.SYSTEM,
      activeCustomPaletteId = activeCustomId,
      customPalettes = customPalettes,
      amoledBlack = sObj.optBoolean("amoledBlack", false),
      chameleonMaterialYou = sObj.optBoolean("chameleonMaterialYou", false),
      cornerStyle = CornerStyle.entries.find { it.name == sObj.optString("cornerStyle") }
        ?: CornerStyle.SOFT,
      uiDensity = UiDensity.entries.find { it.name == sObj.optString("uiDensity") }
        ?: UiDensity.STANDARD,
      animationSpeed = AnimationSpeed.entries.find { it.name == sObj.optString("animationSpeed") }
        ?: AnimationSpeed.EXPRESSIVE,
      hapticFeedbackEnabled = sObj.optBoolean("hapticFeedbackEnabled", true),
      trackingLevel = TrackingLevel.entries.find { it.name == sObj.optString("trackingLevel") }
        ?: TrackingLevel.STRICT,
      httpsOnly = sObj.optBoolean("httpsOnly", true),
      doNotTrack = sObj.optBoolean("doNotTrack", true),
      globalPrivacyControl = sObj.optBoolean("globalPrivacyControl", true),
      blockThirdPartyCookies = sObj.optBoolean("blockThirdPartyCookies", true),
      javaScriptEnabled = sObj.optBoolean("javaScriptEnabled", true),
      blockPopups = sObj.optBoolean("blockPopups", true),
      defaultDesktopMode = sObj.optBoolean("defaultDesktopMode", false),
      restoreTabs = sObj.optBoolean("restoreTabs", true),
      bitwardenServerUrl = sObj.optString("bitwardenServerUrl").ifBlank { BitwardenRegion.US.url },
      textZoomPercent = sObj.optInt("textZoomPercent", 100).coerceIn(75, 175),
      experimentalMaterialYouWeb = sObj.optBoolean("experimentalMaterialYouWeb", false),
      webThemeIntensity = WebThemeIntensity.entries.find { it.name == sObj.optString("webThemeIntensity") }
        ?: WebThemeIntensity.BALANCED,
      safeBrowsing = sObj.optBoolean("safeBrowsing", true),
      blockPrivateScreenshots = sObj.optBoolean("blockPrivateScreenshots", true),
      closePrivateTabsOnExit = sObj.optBoolean("closePrivateTabsOnExit", false),
      autoClearCacheOnExit = sObj.optBoolean("autoClearCacheOnExit", false),
      autoClearCookiesOnExit = sObj.optBoolean("autoClearCookiesOnExit", false),
      autoClearHistoryOnExit = sObj.optBoolean("autoClearHistoryOnExit", false),
      confirmDownloads = sObj.optBoolean("confirmDownloads", true),
      wifiOnlyDownloadWarning = sObj.optBoolean("wifiOnlyDownloadWarning", false),
      maxConcurrentDownloads = sObj.optInt("maxConcurrentDownloads", 2).coerceIn(1, 4),
      keepScreenOn = sObj.optBoolean("keepScreenOn", false),
      saveRecentSearches = sObj.optBoolean("saveRecentSearches", true),
      immersiveMode = sObj.optBoolean("immersiveMode", false),
      homePageUrl = sObj.optString("homePageUrl", ""),
      defaultZoomPercent = sObj.optInt("defaultZoomPercent", 100).coerceIn(50, 200),
      forceEnableZoom = sObj.optBoolean("forceEnableZoom", false),
      preferredTranslateLang = sObj.optString("preferredTranslateLang")
        .ifBlank { TranslateLanguageOption.SPANISH.code },
      externalAppBehavior = ExternalAppBehavior.entries.find { it.name == sObj.optString("externalAppBehavior") }
        ?: ExternalAppBehavior.ASK,
      blockExternalAppsInDesktopMode = sObj.optBoolean("blockExternalAppsInDesktopMode", true),
      autoplayPolicy = AutoplayPolicy.entries.find { it.name == sObj.optString("autoplayPolicy") }
        ?: AutoplayPolicy.MUTED_ONLY,
      autoEnterPip = sObj.optBoolean("autoEnterPip", true),
      customNewTabGreeting = sObj.optString("customNewTabGreeting", ""),
      showNewTabFavorites = sObj.optBoolean("showNewTabFavorites", true),
      showNewTabWebApps = sObj.optBoolean("showNewTabWebApps", true),
      showNewTabShortcuts = sObj.optBoolean("showNewTabShortcuts", true),
      desktopModeEnabled = sObj.optBoolean("desktopModeEnabled", false),
      activeSpaceId = sObj.optString("activeSpaceId").ifBlank { KomaSpace.DEFAULT_SPACE_ID },
    )

    val bookmarks = buildList {
      val arr = root.optJSONArray("bookmarks") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val url = o.optString("url")
        if (url.isNotBlank()) {
          add(
            BookmarkEntity(
              title = o.optString("title").ifBlank { url },
              url = url,
              folder = o.optString("folder").ifBlank { "General" },
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            ),
          )
        }
      }
    }

    val history = buildList {
      val arr = root.optJSONArray("history") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val url = o.optString("url")
        if (url.isNotBlank()) {
          add(
            HistoryEntity(
              title = o.optString("title").ifBlank { url },
              url = url,
              visitedAt = o.optLong("visitedAt", System.currentTimeMillis()),
            ),
          )
        }
      }
    }

    val downloads = buildList {
      val arr = root.optJSONArray("downloads") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val url = o.optString("url")
        val fileName = o.optString("fileName")
        if (url.isNotBlank() && fileName.isNotBlank()) {
          add(
            DownloadEntity(
              systemDownloadId = o.optLong("systemDownloadId", -1L),
              fileName = fileName,
              url = url,
              mimeType = o.optString("mimeType").ifBlank { "application/octet-stream" },
              contentLength = o.optLong("contentLength", -1L),
              downloadedBytes = o.optLong("downloadedBytes", 0L),
              localUri = o.optString("localUri").takeIf { it.isNotBlank() },
              status = o.optString("status").ifBlank { "COMPLETADO" },
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            ),
          )
        }
      }
    }

    val savedTabs = buildList {
      val arr = root.optJSONArray("savedTabs") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id")
        if (id.isNotBlank()) {
          add(
            SavedTabEntity(
              id = id,
              url = o.optString("url"),
              title = o.optString("title").ifBlank { "Nueva pestaña" },
              isDesktopMode = o.optBoolean("isDesktopMode", false),
              isActive = o.optBoolean("isActive", false),
              lastAccessed = o.optLong("lastAccessed", System.currentTimeMillis()),
              isPinned = o.optBoolean("isPinned", false),
              spaceId = o.optString("spaceId").ifBlank { KomaSpace.DEFAULT_SPACE_ID },
              isMuted = o.optBoolean("isMuted", false),
            ),
          )
        }
      }
    }

    val tabGroups = buildList {
      val arr = root.optJSONArray("tabGroups") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id")
        val name = o.optString("name")
        if (id.isNotBlank() && name.isNotBlank()) {
          add(
            TabGroup(
              id = id,
              name = name,
              colorIndex = o.optInt("colorIndex", 0).coerceIn(0, TabGroupColor.entries.lastIndex),
              isCollapsed = o.optBoolean("isCollapsed", false),
            ),
          )
        }
      }
    }

    val tabGroupAssignments = linkedMapOf<String, String>()
    root.optJSONObject("tabGroupAssignments")?.let { obj ->
      val validGroupIds = tabGroups.map { it.id }.toSet()
      val iter = obj.keys()
      while (iter.hasNext()) {
        val tabId = iter.next()
        val gid = obj.optString(tabId)
        if (gid in validGroupIds) tabGroupAssignments[tabId] = gid
      }
    }

    val favorites = buildList {
      val arr = root.optJSONArray("favorites") ?: JSONArray()
      for (i in 0 until arr.length()) {
        if (size >= WorkspaceStore.MAX_FAVORITES) break
        val o = arr.optJSONObject(i) ?: continue
        val url = o.optString("url")
        if (url.isNotBlank()) {
          add(
            FavoriteSite(
              id = o.optString("id").ifBlank { "fav_$i" },
              title = o.optString("title").ifBlank { url },
              url = url,
              isBitwarden = o.optBoolean("isBitwarden", url == "koma://bitwarden"),
            ),
          )
        }
      }
    }

    val recentSearches = buildList {
      val arr = root.optJSONArray("recentSearches") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val q = arr.optString(i).trim()
        if (q.isNotBlank() && q !in this) add(q)
      }
    }

    val webApps = buildList {
      val arr = root.optJSONArray("installedWebApps") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id")
        val url = o.optString("url")
        if (id.isNotBlank() && url.isNotBlank()) {
          add(
            InstalledWebApp(
              id = id,
              title = o.optString("title").ifBlank { url },
              url = url,
              colorHex = o.optLong("colorHex", WebAppColor.INDIGO.hex),
              isFullscreen = o.optBoolean("isFullscreen", false),
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            ),
          )
        }
      }
    }

    val spaces = buildList {
      val arr = root.optJSONArray("spaces") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id")
        val name = o.optString("name")
        if (id.isNotBlank() && name.isNotBlank()) {
          add(
            KomaSpace(
              id = id,
              name = name,
              iconKey = o.optString("iconKey").ifBlank { "home" },
              seed = MaterialYouSeed.entries.find { it.name == o.optString("seed") }
                ?: MaterialYouSeed.SYSTEM,
              customPaletteId = o.optString("customPaletteId").takeIf { it.isNotBlank() },
            ),
          )
        }
      }
    }

    val spaceFavs = linkedMapOf<String, List<FavoriteSite>>()
    root.optJSONObject("spaceFavorites")?.let { obj ->
      val iter = obj.keys()
      while (iter.hasNext()) {
        val sid = iter.next()
        val arr = obj.optJSONArray(sid) ?: continue
        val list = buildList {
          for (i in 0 until arr.length()) {
            if (size >= WorkspaceStore.MAX_FAVORITES) break
            val o = arr.optJSONObject(i) ?: continue
            val url = o.optString("url")
            if (url.isNotBlank()) {
              add(
                FavoriteSite(
                  id = o.optString("id").ifBlank { "sfav_${sid}_$i" },
                  title = o.optString("title").ifBlank { url },
                  url = url,
                  isBitwarden = o.optBoolean("isBitwarden", url == "koma://bitwarden"),
                ),
              )
            }
          }
        }
        spaceFavs[sid] = list
      }
    }

    val siteRules = linkedMapOf<String, SiteRule>()
    root.optJSONObject("siteRules")?.let { rulesObj ->
      val iter = rulesObj.keys()
      while (iter.hasNext()) {
        val rawKey = iter.next()
        val host = rawKey.lowercase().trim()
        val o = rulesObj.optJSONObject(rawKey) ?: continue
        if (host.isNotBlank()) {
          siteRules[host] = SiteRule(
            host = host,
            camera = PermissionDecision.entries.find { it.name == o.optString("camera") }
              ?: PermissionDecision.ASK,
            microphone = PermissionDecision.entries.find { it.name == o.optString("microphone") }
              ?: PermissionDecision.ASK,
            location = PermissionDecision.entries.find { it.name == o.optString("location") }
              ?: PermissionDecision.ASK,
            notifications = PermissionDecision.entries.find { it.name == o.optString("notifications") }
              ?: PermissionDecision.ASK,
            javaScript = SiteRuleTriState.entries.find { it.name == o.optString("javaScript") }
              ?: SiteRuleTriState.DEFAULT,
            desktopMode = SiteRuleTriState.entries.find { it.name == o.optString("desktopMode") }
              ?: SiteRuleTriState.DEFAULT,
            materialYouWeb = SiteRuleTriState.entries.find { it.name == o.optString("materialYouWeb") }
              ?: SiteRuleTriState.DEFAULT,
            customZoomPercent = o.optInt("customZoomPercent", -1).takeIf { it in 50..200 },
            externalAppMode = ExternalAppRuleMode.entries.find { it.name == o.optString("externalAppMode") }
              ?: ExternalAppRuleMode.GLOBAL,
            externalAppUntilMillis = o.optLong("externalAppUntilMillis", 0L),
          )
        }
      }
    }

    return KomaBackupPayload(
      version = root.optInt("version", 1),
      exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
      settings = settings,
      bookmarks = bookmarks,
      history = history,
      downloads = downloads,
      savedTabs = savedTabs,
      tabGroups = tabGroups,
      tabGroupAssignments = tabGroupAssignments,
      favorites = favorites,
      recentSearches = recentSearches,
      installedWebApps = webApps,
      spaces = spaces,
      spaceFavorites = spaceFavs,
      siteRules = siteRules,
    )
  }
}
