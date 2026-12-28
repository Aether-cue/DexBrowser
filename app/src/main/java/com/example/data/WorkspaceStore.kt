package com.example.data

import android.content.Context
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class WorkspaceStore(context: Context) {

  companion object {
    const val MAX_FAVORITES = 9
    const val MAX_RECENT_SEARCHES = 25
    const val MAX_SPACES = 6
    const val WORKSPACE_FILE_NAME = "koma_workspace.json"
    const val DEX_STORE_EXTENSIONS_URL = "koma://dex-store/extensions"
    private const val LEGACY_ADDONS_FAVORITE_ID = "fav_amo"
    private const val LEGACY_ADDONS_FAVORITE_URL = "https://addons.mozilla.org/es/firefox/"

    val defaultSpaces: List<KomaSpace> = listOf(
      KomaSpace(id = KomaSpace.DEFAULT_SPACE_ID, name = "Personal", iconKey = "home", seed = MaterialYouSeed.SYSTEM),
    )

    val defaultFavorites: List<FavoriteSite> = listOf(
      FavoriteSite(id = "fav_bitwarden", title = "Bitwarden", url = "koma://bitwarden", isBitwarden = true),
      FavoriteSite(id = "fav_dex_store", title = "Dex Store", url = DEX_STORE_EXTENSIONS_URL),
      FavoriteSite(id = "fav_wiki", title = "Wikipedia", url = "https://es.wikipedia.org"),
      FavoriteSite(id = "fav_ddg", title = "DuckDuckGo", url = "https://duckduckgo.com"),
      FavoriteSite(id = "fav_github", title = "GitHub", url = "https://github.com"),
    )

    fun defaultFavoritesForSpace(spaceId: String): List<FavoriteSite> = defaultFavorites

    private fun migrateLegacyAddonsFavorite(favorites: List<FavoriteSite>): List<FavoriteSite> =
      favorites.map { favorite ->
        if (favorite.id == LEGACY_ADDONS_FAVORITE_ID && favorite.url == LEGACY_ADDONS_FAVORITE_URL) {
          favorite.copy(
            id = "fav_dex_store",
            title = "Dex Store",
            url = DEX_STORE_EXTENSIONS_URL,
            isBitwarden = false,
          )
        } else {
          favorite
        }
      }
  }

  private val file = File(context.filesDir, WORKSPACE_FILE_NAME)

  private val _tabGroups = MutableStateFlow<List<TabGroup>>(emptyList())
  val tabGroups: StateFlow<List<TabGroup>> = _tabGroups.asStateFlow()

  private val _spaces = MutableStateFlow<List<KomaSpace>>(defaultSpaces)
  val spaces: StateFlow<List<KomaSpace>> = _spaces.asStateFlow()

  private var activeSpaceId: String = KomaSpace.DEFAULT_SPACE_ID
  private val _spaceFavorites = MutableStateFlow<Map<String, List<FavoriteSite>>>(
    defaultSpaces.associate { it.id to defaultFavoritesForSpace(it.id) },
  )
  val spaceFavorites: StateFlow<Map<String, List<FavoriteSite>>> = _spaceFavorites.asStateFlow()

  private val _favorites = MutableStateFlow<List<FavoriteSite>>(defaultFavorites)
  val favorites: StateFlow<List<FavoriteSite>> = _favorites.asStateFlow()

  private val _tabGroupAssignments = MutableStateFlow<Map<String, String>>(emptyMap())
  val tabGroupAssignments: StateFlow<Map<String, String>> = _tabGroupAssignments.asStateFlow()

  private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
  val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

  private val _installedWebApps = MutableStateFlow<List<InstalledWebApp>>(emptyList())
  val installedWebApps: StateFlow<List<InstalledWebApp>> = _installedWebApps.asStateFlow()

  private val _siteRules = MutableStateFlow<Map<String, SiteRule>>(emptyMap())
  val siteRules: StateFlow<Map<String, SiteRule>> = _siteRules.asStateFlow()

  private val _desktopWindows = MutableStateFlow<List<DesktopWindowState>>(emptyList())
  val desktopWindows: StateFlow<List<DesktopWindowState>> = _desktopWindows.asStateFlow()

  private val _desktopCount = MutableStateFlow(1)
  val desktopCount: StateFlow<Int> = _desktopCount.asStateFlow()

  private var singleDefaultSpaceMigrated: Boolean = true

  private val _activeDesktopIndex = MutableStateFlow(0)
  val activeDesktopIndex: StateFlow<Int> = _activeDesktopIndex.asStateFlow()

  private val _pinnedDesktopAppIds = MutableStateFlow<Set<String>>(emptySet())
  val pinnedDesktopAppIds: StateFlow<Set<String>> = _pinnedDesktopAppIds.asStateFlow()

  private val _pinnedTaskbarAppIds = MutableStateFlow<Set<String>>(emptySet())
  val pinnedTaskbarAppIds: StateFlow<Set<String>> = _pinnedTaskbarAppIds.asStateFlow()

  private val _desktopShortcutPositions = MutableStateFlow<Map<String, Pair<Float, Float>>>(emptyMap())
  val desktopShortcutPositions: StateFlow<Map<String, Pair<Float, Float>>> = _desktopShortcutPositions.asStateFlow()

  init {
    loadFromDisk()
  }

  private fun loadFromDisk() {
    if (!file.exists()) return
    runCatching {
      val root = JSONObject(file.readText(Charsets.UTF_8))
      val groups = buildList {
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

      val assignments = linkedMapOf<String, String>()
      root.optJSONObject("tabGroupAssignments")?.let { obj ->
        val validIds = groups.map { it.id }.toSet()
        val iter = obj.keys()
        while (iter.hasNext()) {
          val tabId = iter.next()
          val gid = obj.optString(tabId)
          if (gid in validIds) assignments[tabId] = gid
        }
      }

      val loadedSpaces = if (root.has("spaces")) {
        buildList {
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
        }.ifEmpty { defaultSpaces }
      } else {
        defaultSpaces
      }

      val decodedLegacyFavs = if (root.has("favorites")) {
        decodeFavList(root.optJSONArray("favorites"))
      } else {
        defaultFavorites
      }
      val legacyFavs = migrateLegacyAddonsFavorite(decodedLegacyFavs)
      var defaultFavoriteMigrated = legacyFavs != decodedLegacyFavs

      val perSpaceFavs = linkedMapOf<String, List<FavoriteSite>>()
      root.optJSONObject("spaceFavorites")?.let { sfObj ->
        val iter = sfObj.keys()
        while (iter.hasNext()) {
          val sid = iter.next()
          val decodedFavorites = decodeFavList(sfObj.optJSONArray(sid))
          val migratedFavorites = migrateLegacyAddonsFavorite(decodedFavorites)
          if (migratedFavorites != decodedFavorites) defaultFavoriteMigrated = true
          perSpaceFavs[sid] = migratedFavorites
        }
      }
      if (perSpaceFavs.isEmpty()) {
        perSpaceFavs[KomaSpace.DEFAULT_SPACE_ID] = legacyFavs
        loadedSpaces.forEach { sp ->
          if (sp.id !in perSpaceFavs) {
            perSpaceFavs[sp.id] = defaultFavoritesForSpace(sp.id)
          }
        }
      }

      val searches = buildList {
        val arr = root.optJSONArray("recentSearches") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val q = arr.optString(i).trim()
          if (q.isNotBlank() && q !in this) add(q)
          if (size >= MAX_RECENT_SEARCHES) break
        }
      }

      val webApps = buildList {
        val arr = root.optJSONArray("installedWebApps") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val o = arr.optJSONObject(i) ?: continue
          val id = o.optString("id")
          val url = o.optString("url")
          val title = o.optString("title")
          if (id.isNotBlank() && url.isNotBlank()) {
            add(
              InstalledWebApp(
                id = id,
                title = title.ifBlank { url },
                url = url,
                colorHex = o.optLong("colorHex", WebAppColor.INDIGO.hex),
                isFullscreen = o.optBoolean("isFullscreen", false),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
              ),
            )
          }
        }
      }

      val rules = linkedMapOf<String, SiteRule>()
      root.optJSONObject("siteRules")?.let { rulesObj ->
        val iter = rulesObj.keys()
        while (iter.hasNext()) {
          val rawKey = iter.next()
          val host = rawKey.lowercase().trim()
          val o = rulesObj.optJSONObject(rawKey) ?: continue
          if (host.isNotBlank()) {
            val rule = SiteRule(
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
            if (rule.hasCustomOverrides()) {
              rules[host] = rule
            }
          }
        }
      }

      val savedDesktopWindows = buildList {
        val arr = root.optJSONArray("desktopWindows") ?: JSONArray()
        for (i in 0 until arr.length()) {
          if (size >= DesktopWindowState.MAX_OPEN_WINDOWS) break
          val o = arr.optJSONObject(i) ?: continue
          val id = o.optString("id")
          val kind = DesktopWindowKind.entries.find { it.name == o.optString("kind") } ?: continue
          if (id.isNotBlank()) {
            add(
              DesktopWindowState(
                id = id,
                kind = kind,
                title = o.optString("title").ifBlank { "Ventana" },
                tabId = o.optString("tabId").takeIf { it.isNotBlank() },
                webAppId = o.optString("webAppId").takeIf { it.isNotBlank() },
                toolType = DesktopToolType.entries.find { it.name == o.optString("toolType") },
                mediaPath = o.optString("mediaPath").takeIf { it.isNotBlank() },
                mediaType = DesktopMediaType.entries.find { it.name == o.optString("mediaType") },
                snapMode = DesktopSnapMode.entries.find { it.name == o.optString("snapMode") }
                  ?: DesktopSnapMode.FLOATING,
                isMinimized = o.optBoolean("isMinimized", false),
                xFraction = o.optDouble("xFraction", 0.04).toFloat().coerceIn(0f, 0.7f),
                yFraction = o.optDouble("yFraction", 0.04).toFloat().coerceIn(0f, 0.7f),
                widthFraction = o.optDouble("widthFraction", 0.84).toFloat().coerceIn(0.35f, 1f),
                heightFraction = o.optDouble("heightFraction", 0.72).toFloat().coerceIn(0.32f, 1f),
                zOrder = o.optLong("zOrder", i.toLong() + 1L),
                desktopIndex = o.optInt("desktopIndex", 0),
              ),
            )
          }
        }
      }

      val loadedDesktopCount = root.optInt("desktopCount", 1).coerceIn(1, DesktopWindowState.MAX_VIRTUAL_DESKTOPS)
      val loadedActiveDesktopIndex = root.optInt("activeDesktopIndex", 0).coerceIn(0, loadedDesktopCount - 1)

      val loadedPinnedDesktop = buildSet {
        val arr = root.optJSONArray("pinnedDesktopAppIds") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val id = arr.optString(i)
          if (id.isNotBlank()) add(id)
        }
      }
      val loadedPinnedTaskbar = buildSet {
        val arr = root.optJSONArray("pinnedTaskbarAppIds") ?: JSONArray()
        for (i in 0 until arr.length()) {
          val id = arr.optString(i)
          if (id.isNotBlank()) add(id)
        }
      }

      val loadedShortcutPositions = linkedMapOf<String, Pair<Float, Float>>()
      root.optJSONObject("desktopShortcutPositions")?.let { obj ->
        val iter = obj.keys()
        while (iter.hasNext()) {
          val key = iter.next()
          val pos = obj.optJSONObject(key) ?: continue
          val x = pos.optDouble("x", Double.NaN)
          val y = pos.optDouble("y", Double.NaN)
          if (!x.isNaN() && !y.isNaN()) {
            loadedShortcutPositions[key] =
              x.toFloat().coerceIn(0f, 1f) to y.toFloat().coerceIn(0f, 1f)
          }
        }
      }

      val alreadyMigrated = root.optBoolean("singleDefaultSpaceMigrated", false)
      var finalSpaces = loadedSpaces
      var finalWindows = savedDesktopWindows
      var finalDesktopCount = loadedDesktopCount
      var finalActiveDesktopIndex = loadedActiveDesktopIndex
      var finalSpaceFavorites = perSpaceFavs.toMap()

      if (!alreadyMigrated) {
        val factoryRemoveIds = setOf("work", "study")
        val keptSpaces = mutableListOf<KomaSpace>()
        val indexRemap = mutableMapOf<Int, Int>()
        loadedSpaces.forEachIndexed { oldIdx, sp ->
          if (sp.id in factoryRemoveIds) {
            indexRemap[oldIdx] = 0
          } else {
            indexRemap[oldIdx] = keptSpaces.size
            keptSpaces.add(sp)
          }
        }
        finalSpaces = keptSpaces.ifEmpty { defaultSpaces }
        finalWindows = savedDesktopWindows.map { win ->
          if (win.desktopIndex < 0) win
          else win.copy(desktopIndex = indexRemap[win.desktopIndex] ?: 0)
        }
        finalDesktopCount = finalSpaces.size.coerceAtLeast(1)
        finalActiveDesktopIndex = (indexRemap[loadedActiveDesktopIndex] ?: 0).coerceIn(0, finalDesktopCount - 1)
        finalSpaceFavorites = perSpaceFavs.filterKeys { it !in factoryRemoveIds }
        if (activeSpaceId in factoryRemoveIds) activeSpaceId = KomaSpace.DEFAULT_SPACE_ID
      }

      singleDefaultSpaceMigrated = true
      _desktopCount.value = finalDesktopCount
      _activeDesktopIndex.value = finalActiveDesktopIndex
      _pinnedDesktopAppIds.value = loadedPinnedDesktop
      _pinnedTaskbarAppIds.value = loadedPinnedTaskbar
      _desktopShortcutPositions.value = loadedShortcutPositions
      _tabGroups.value = groups
      _tabGroupAssignments.value = assignments
      _spaces.value = finalSpaces
      _spaceFavorites.value = finalSpaceFavorites
      _favorites.value = finalSpaceFavorites[activeSpaceId] ?: legacyFavs
      _recentSearches.value = searches
      _installedWebApps.value = webApps
      _siteRules.value = rules
      _desktopWindows.value = finalWindows
      if (!alreadyMigrated || defaultFavoriteMigrated) saveToDisk()
    }
  }

  private fun decodeFavList(arr: JSONArray?): List<FavoriteSite> {
    if (arr == null) return emptyList()
    return buildList {
      for (i in 0 until arr.length()) {
        if (size >= MAX_FAVORITES) break
        val o = arr.optJSONObject(i) ?: continue
        val url = o.optString("url")
        val title = o.optString("title")
        if (url.isNotBlank()) {
          add(
            FavoriteSite(
              id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
              title = title.ifBlank { url },
              url = url,
              isBitwarden = o.optBoolean("isBitwarden", url == "koma://bitwarden"),
            ),
          )
        }
      }
    }
  }

  private fun encodeFavList(list: List<FavoriteSite>): JSONArray = JSONArray().apply {
    list.take(MAX_FAVORITES).forEach { f ->
      put(
        JSONObject()
          .put("id", f.id)
          .put("title", f.title)
          .put("url", f.url)
          .put("isBitwarden", f.isBitwarden),
      )
    }
  }

  private fun saveToDisk() {
    runCatching {
      val groupsArr = JSONArray().apply {
        _tabGroups.value.forEach { g ->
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
        _tabGroupAssignments.value.forEach { (tabId, gid) -> put(tabId, gid) }
      }
      val spacesArr = JSONArray().apply {
        _spaces.value.forEach { sp ->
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
        _spaceFavorites.value.forEach { (sid, favList) ->
          put(sid, encodeFavList(favList))
        }
      }
      val searchesArr = JSONArray().apply {
        _recentSearches.value.take(MAX_RECENT_SEARCHES).forEach { put(it) }
      }
      val webAppsArr = JSONArray().apply {
        _installedWebApps.value.forEach { app ->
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
      val siteRulesObj = JSONObject().apply {
        _siteRules.value.forEach { (host, r) ->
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
      val desktopArr = JSONArray().apply {
        _desktopWindows.value.take(DesktopWindowState.MAX_OPEN_WINDOWS).forEach { w ->
          put(
            JSONObject()
              .put("id", w.id)
              .put("kind", w.kind.name)
              .put("title", w.title)
              .put("tabId", w.tabId ?: "")
              .put("webAppId", w.webAppId ?: "")
              .put("toolType", w.toolType?.name ?: "")
              .put("mediaPath", w.mediaPath ?: "")
              .put("mediaType", w.mediaType?.name ?: "")
              .put("snapMode", w.snapMode.name)
              .put("isMinimized", w.isMinimized)
              .put("xFraction", w.xFraction.toDouble())
              .put("yFraction", w.yFraction.toDouble())
              .put("widthFraction", w.widthFraction.toDouble())
              .put("heightFraction", w.heightFraction.toDouble())
              .put("zOrder", w.zOrder)
              .put("desktopIndex", w.desktopIndex),
          )
        }
      }

      val pinnedDesktopArr = JSONArray().apply { _pinnedDesktopAppIds.value.forEach { put(it) } }
      val pinnedTaskbarArr = JSONArray().apply { _pinnedTaskbarAppIds.value.forEach { put(it) } }
      val shortcutPositionsObj = JSONObject().apply {
        _desktopShortcutPositions.value.forEach { (key, pos) ->
          put(
            key,
            JSONObject()
              .put("x", pos.first.toDouble())
              .put("y", pos.second.toDouble()),
          )
        }
      }

      val root = JSONObject()
        .put("version", 4)
        .put("tabGroups", groupsArr)
        .put("tabGroupAssignments", assignmentsObj)
        .put("spaces", spacesArr)
        .put("spaceFavorites", spaceFavsObj)
        .put("favorites", encodeFavList(_favorites.value))
        .put("recentSearches", searchesArr)
        .put("installedWebApps", webAppsArr)
        .put("siteRules", siteRulesObj)
        .put("desktopWindows", desktopArr)
        .put("desktopCount", _desktopCount.value)
        .put("activeDesktopIndex", _activeDesktopIndex.value)
        .put("pinnedDesktopAppIds", pinnedDesktopArr)
        .put("pinnedTaskbarAppIds", pinnedTaskbarArr)
        .put("desktopShortcutPositions", shortcutPositionsObj)
        .put("singleDefaultSpaceMigrated", singleDefaultSpaceMigrated)

      val tmp = File(file.parentFile, "$WORKSPACE_FILE_NAME.tmp")
      tmp.writeText(root.toString(2), Charsets.UTF_8)
      if (!tmp.renameTo(file)) {
        file.writeText(root.toString(2), Charsets.UTF_8)
        tmp.delete()
      }
    }
  }

  fun setActiveSpace(spaceId: String) {
    val valid = if (_spaces.value.any { it.id == spaceId }) spaceId else KomaSpace.DEFAULT_SPACE_ID
    activeSpaceId = valid
    val current = _spaceFavorites.value[valid] ?: defaultFavoritesForSpace(valid)
    if (valid !in _spaceFavorites.value) {
      _spaceFavorites.value = _spaceFavorites.value + (valid to current)
    }
    _favorites.value = current
  }

  fun createSpace(
    name: String,
    iconKey: String,
    seed: MaterialYouSeed,
    customPaletteId: String? = null,
  ): KomaSpace? {
    if (_spaces.value.size >= MAX_SPACES) return null
    val space = KomaSpace(
      id = "space_${UUID.randomUUID().toString().take(8)}",
      name = name.trim().ifBlank { "Espacio ${_spaces.value.size + 1}" },
      iconKey = iconKey,
      seed = seed,
      customPaletteId = customPaletteId,
    )
    _spaces.value = _spaces.value + space
    _spaceFavorites.value = _spaceFavorites.value + (space.id to defaultFavoritesForSpace(space.id))
    _desktopCount.value = _spaces.value.size
    saveToDisk()
    return space
  }

  fun updateSpace(
    spaceId: String,
    name: String,
    iconKey: String,
    seed: MaterialYouSeed,
    customPaletteId: String? = null,
  ) {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return
    _spaces.value = _spaces.value.map { sp ->
      if (sp.id == spaceId) {
        sp.copy(name = trimmed, iconKey = iconKey, seed = seed, customPaletteId = customPaletteId)
      } else {
        sp
      }
    }
    saveToDisk()
  }

  fun deleteSpace(spaceId: String) {
    if (spaceId == KomaSpace.DEFAULT_SPACE_ID || _spaces.value.size <= 1) return
    val removedIdx = _spaces.value.indexOfFirst { it.id == spaceId }
    _spaces.value = _spaces.value.filterNot { it.id == spaceId }
    _spaceFavorites.value = _spaceFavorites.value - spaceId
    if (removedIdx >= 0) {
      _desktopWindows.value = DesktopWindowCoordinator.reassignWindowsFromRemovedDesktop(
        current = _desktopWindows.value,
        removedIndex = removedIdx,
        fallbackIndex = 0,
      )
    }
    _desktopCount.value = _spaces.value.size.coerceAtLeast(1)
    if (activeSpaceId == spaceId) {
      setActiveSpace(KomaSpace.DEFAULT_SPACE_ID)
      _activeDesktopIndex.value = 0
    } else {
      val newIdx = _spaces.value.indexOfFirst { it.id == activeSpaceId }.coerceAtLeast(0)
      _activeDesktopIndex.value = newIdx
    }
    saveToDisk()
  }

  fun ruleForHost(host: String): SiteRule? =
    _siteRules.value[host.lowercase().trim()]

  fun upsertSiteRule(rule: SiteRule) {
    val cleanHost = rule.host.lowercase().trim()
    if (cleanHost.isBlank()) return
    val next = _siteRules.value.toMutableMap()
    val normalized = rule.copy(host = cleanHost)
    if (normalized.hasCustomOverrides()) {
      next[cleanHost] = normalized
    } else {
      next.remove(cleanHost)
    }
    _siteRules.value = next
    saveToDisk()
  }

  fun removeSiteRule(host: String) {
    val cleanHost = host.lowercase().trim()
    if (cleanHost in _siteRules.value) {
      _siteRules.value = _siteRules.value - cleanHost
      saveToDisk()
    }
  }

  fun updateDesktopWindows(windows: List<DesktopWindowState>) {
    _desktopWindows.value = windows.take(DesktopWindowState.MAX_OPEN_WINDOWS)
    saveToDisk()
  }

  fun setActiveDesktopIndex(index: Int) {
    val maxSlots = maxOf(_desktopCount.value, _spaces.value.size).coerceAtLeast(1)
    val bounded = index.coerceIn(0, maxSlots - 1)
    _activeDesktopIndex.value = bounded
    saveToDisk()
  }

  fun addVirtualDesktop(): Boolean {
    if (_desktopCount.value >= DesktopWindowState.MAX_VIRTUAL_DESKTOPS) return false
    _desktopCount.value += 1
    _activeDesktopIndex.value = _desktopCount.value - 1
    saveToDisk()
    return true
  }

  fun removeVirtualDesktop(index: Int) {
    if (_desktopCount.value <= 1) return
    val targetIndex = index.coerceIn(0, _desktopCount.value - 1)
    _desktopWindows.value = DesktopWindowCoordinator.reassignWindowsFromRemovedDesktop(
      current = _desktopWindows.value,
      removedIndex = targetIndex,
      fallbackIndex = 0,
    )
    _desktopCount.value -= 1
    _activeDesktopIndex.value = _activeDesktopIndex.value.coerceIn(0, _desktopCount.value - 1)
    saveToDisk()
  }

  fun moveWindowToDesktop(windowId: String, targetDesktopIndex: Int) {
    _desktopWindows.value = DesktopWindowCoordinator.moveWindowToDesktop(
      current = _desktopWindows.value,
      windowId = windowId,
      desktopIndex = targetDesktopIndex,
    )
    saveToDisk()
  }

  fun pinAppToDesktop(appId: String) {
    if (appId.isBlank()) return
    _pinnedDesktopAppIds.value = _pinnedDesktopAppIds.value + appId
    saveToDisk()
  }

  fun togglePinAppToDesktop(appId: String): Boolean {
    if (appId.isBlank()) return false
    val current = _pinnedDesktopAppIds.value
    val nowPinned = appId !in current
    _pinnedDesktopAppIds.value = if (nowPinned) current + appId else current - appId
    if (!nowPinned && appId in _desktopShortcutPositions.value) {
      _desktopShortcutPositions.value = _desktopShortcutPositions.value - appId
    }
    saveToDisk()
    return nowPinned
  }

  fun togglePinAppToTaskbar(appId: String): Boolean {
    if (appId.isBlank()) return false
    val current = _pinnedTaskbarAppIds.value
    val nowPinned = appId !in current
    _pinnedTaskbarAppIds.value = if (nowPinned) current + appId else current - appId
    saveToDisk()
    return nowPinned
  }

  fun updateDesktopShortcutPosition(key: String, xFraction: Float, yFraction: Float) {
    if (key.isBlank()) return
    val clamped = xFraction.coerceIn(0f, 1f) to yFraction.coerceIn(0f, 1f)
    _desktopShortcutPositions.value = _desktopShortcutPositions.value + (key to clamped)
    saveToDisk()
  }

  fun resetDesktopShortcutPositions() {
    _desktopShortcutPositions.value = emptyMap()
    saveToDisk()
  }

  fun createGroup(name: String, colorIndex: Int): TabGroup {
    val group = TabGroup(
      id = UUID.randomUUID().toString(),
      name = name.trim().ifBlank { "Grupo ${_tabGroups.value.size + 1}" },
      colorIndex = colorIndex.coerceIn(0, TabGroupColor.entries.lastIndex),
    )
    _tabGroups.value = _tabGroups.value + group
    saveToDisk()
    return group
  }

  fun updateGroup(groupId: String, name: String, colorIndex: Int) {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return
    _tabGroups.value = _tabGroups.value.map { g ->
      if (g.id == groupId) {
        g.copy(name = trimmed, colorIndex = colorIndex.coerceIn(0, TabGroupColor.entries.lastIndex))
      } else g
    }
    saveToDisk()
  }

  fun toggleGroupCollapsed(groupId: String) {
    _tabGroups.value = _tabGroups.value.map { g ->
      if (g.id == groupId) g.copy(isCollapsed = !g.isCollapsed) else g
    }
    saveToDisk()
  }

  fun deleteGroup(groupId: String) {
    _tabGroups.value = _tabGroups.value.filterNot { it.id == groupId }
    _tabGroupAssignments.value = _tabGroupAssignments.value.filterValues { it != groupId }
    saveToDisk()
  }

  fun assignTab(tabId: String, groupId: String?) {
    val next = _tabGroupAssignments.value.toMutableMap()
    if (groupId == null) {
      next.remove(tabId)
    } else if (_tabGroups.value.any { it.id == groupId }) {
      next[tabId] = groupId
    }
    _tabGroupAssignments.value = next
    saveToDisk()
  }

  fun pruneAssignments(validTabIds: Set<String>) {
    val pruned = _tabGroupAssignments.value.filterKeys { it in validTabIds }
    if (pruned.size != _tabGroupAssignments.value.size) {
      _tabGroupAssignments.value = pruned
      saveToDisk()
    }
  }

  fun groupIdForTab(tabId: String): String? = _tabGroupAssignments.value[tabId]

  fun addFavorite(title: String, url: String): Boolean {
    val current = _favorites.value
    if (current.size >= MAX_FAVORITES) return false
    val normalized = url.trim()
    if (normalized.isBlank()) return false
    val existing = current.find { it.url.equals(normalized, ignoreCase = true) }
    if (existing != null) {
      updateFavorite(existing.id, title.ifBlank { existing.title }, normalized)
      return true
    }
    val item = FavoriteSite(
      id = UUID.randomUUID().toString(),
      title = title.trim().ifBlank { normalized },
      url = normalized,
      isBitwarden = normalized == "koma://bitwarden",
    )
    val updated = current + item
    _favorites.value = updated
    _spaceFavorites.value = _spaceFavorites.value + (activeSpaceId to updated)
    saveToDisk()
    return true
  }

  fun updateFavorite(id: String, title: String, url: String) {
    val normalized = url.trim()
    if (normalized.isBlank()) return
    val updated = _favorites.value.map { fav ->
      if (fav.id == id) {
        fav.copy(
          title = title.trim().ifBlank { normalized },
          url = normalized,
          isBitwarden = normalized == "koma://bitwarden",
        )
      } else fav
    }
    _favorites.value = updated
    _spaceFavorites.value = _spaceFavorites.value + (activeSpaceId to updated)
    saveToDisk()
  }

  fun removeFavorite(id: String) {
    val updated = _favorites.value.filterNot { it.id == id }
    _favorites.value = updated
    _spaceFavorites.value = _spaceFavorites.value + (activeSpaceId to updated)
    saveToDisk()
  }

  fun recordSearch(query: String) {
    val trimmed = query.trim()
    if (trimmed.isBlank()) return
    val next = listOf(trimmed) + _recentSearches.value.filterNot { it.equals(trimmed, ignoreCase = true) }
    _recentSearches.value = next.take(MAX_RECENT_SEARCHES)
    saveToDisk()
  }

  fun removeSearch(query: String) {
    _recentSearches.value = _recentSearches.value.filterNot { it == query }
    saveToDisk()
  }

  fun clearSearches() {
    _recentSearches.value = emptyList()
    saveToDisk()
  }

  fun upsertWebApp(app: InstalledWebApp) {
    val current = _installedWebApps.value
    val idx = current.indexOfFirst { it.id == app.id }
    _installedWebApps.value = if (idx >= 0) {
      current.toMutableList().apply { set(idx, app) }
    } else {
      listOf(app) + current
    }
    saveToDisk()
  }

  fun removeWebApp(id: String) {
    _installedWebApps.value = _installedWebApps.value.filterNot { it.id == id }
    _pinnedDesktopAppIds.value = _pinnedDesktopAppIds.value - id
    _pinnedTaskbarAppIds.value = _pinnedTaskbarAppIds.value - id
    _desktopShortcutPositions.value = _desktopShortcutPositions.value - id
    saveToDisk()
  }

  fun findWebAppById(id: String): InstalledWebApp? =
    _installedWebApps.value.find { it.id == id }

  fun findWebAppByUrl(url: String): InstalledWebApp? =
    _installedWebApps.value.find { it.url.equals(url.trim(), ignoreCase = true) }

  fun restoreWorkspace(
    groups: List<TabGroup>,
    assignments: Map<String, String>,
    favorites: List<FavoriteSite>,
    recentSearches: List<String> = emptyList(),
    installedWebApps: List<InstalledWebApp> = emptyList(),
    spaces: List<KomaSpace> = emptyList(),
    spaceFavorites: Map<String, List<FavoriteSite>> = emptyMap(),
    siteRules: Map<String, SiteRule> = emptyMap(),
  ) {
    _tabGroups.value = groups
    val validIds = groups.map { it.id }.toSet()
    _tabGroupAssignments.value = assignments.filterValues { it in validIds }
    if (spaces.isNotEmpty()) {
      _spaces.value = spaces
    }
    if (spaceFavorites.isNotEmpty()) {
      _spaceFavorites.value = spaceFavorites
      _favorites.value = spaceFavorites[activeSpaceId] ?: favorites.take(MAX_FAVORITES)
    } else if (favorites.isNotEmpty()) {
      val trimmed = favorites.take(MAX_FAVORITES)
      _favorites.value = trimmed
      _spaceFavorites.value = _spaceFavorites.value + (activeSpaceId to trimmed)
    }
    if (recentSearches.isNotEmpty()) {
      _recentSearches.value = recentSearches.distinct().take(MAX_RECENT_SEARCHES)
    }
    if (installedWebApps.isNotEmpty()) {
      _installedWebApps.value = installedWebApps
    }
    if (siteRules.isNotEmpty()) {
      _siteRules.value = siteRules
    }
    saveToDisk()
  }
}
