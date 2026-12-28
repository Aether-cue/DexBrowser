package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.komaDataStore: DataStore<Preferences> by preferencesDataStore(name = "koma_settings")

class BrowserSettingsRepository(private val context: Context) {

  private object Keys {
    val TOOLBAR_MODE = stringPreferencesKey("toolbar_mode")
    val SEARCH_ENGINE_ID = stringPreferencesKey("search_engine_id")
    val CUSTOM_SEARCH_TEMPLATE = stringPreferencesKey("custom_search_template")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val MATERIAL_YOU_SEED = stringPreferencesKey("material_you_seed")
    val ACTIVE_CUSTOM_PALETTE_ID = stringPreferencesKey("active_custom_palette_id")
    val CUSTOM_PALETTES_JSON = stringPreferencesKey("custom_palettes_json")
    val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
    val CHAMELEON_MATERIAL_YOU = booleanPreferencesKey("chameleon_material_you")
    val CORNER_STYLE = stringPreferencesKey("corner_style")
    val UI_DENSITY = stringPreferencesKey("ui_density")
    val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
    val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
    val TRACKING_LEVEL = stringPreferencesKey("tracking_level")
    val HTTPS_ONLY = booleanPreferencesKey("https_only")
    val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
    val GLOBAL_PRIVACY_CONTROL = booleanPreferencesKey("global_privacy_control")
    val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
    val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
    val BLOCK_POPUPS = booleanPreferencesKey("block_popups")
    val DEFAULT_DESKTOP_MODE = booleanPreferencesKey("default_desktop_mode")
    val RESTORE_TABS = booleanPreferencesKey("restore_tabs")
    val BITWARDEN_SERVER_URL = stringPreferencesKey("bitwarden_server_url")
    val TEXT_ZOOM_PERCENT = intPreferencesKey("text_zoom_percent")
    val EXPERIMENTAL_MATERIAL_YOU_WEB = booleanPreferencesKey("experimental_material_you_web")
    val WEB_THEME_INTENSITY = stringPreferencesKey("web_theme_intensity")
    val SAFE_BROWSING = booleanPreferencesKey("safe_browsing")
    val BLOCK_PRIVATE_SCREENSHOTS = booleanPreferencesKey("block_private_screenshots")
    val CLOSE_PRIVATE_TABS_ON_EXIT = booleanPreferencesKey("close_private_tabs_on_exit")
    val AUTO_CLEAR_CACHE_ON_EXIT = booleanPreferencesKey("auto_clear_cache_on_exit")
    val AUTO_CLEAR_COOKIES_ON_EXIT = booleanPreferencesKey("auto_clear_cookies_on_exit")
    val AUTO_CLEAR_HISTORY_ON_EXIT = booleanPreferencesKey("auto_clear_history_on_exit")
    val CONFIRM_DOWNLOADS = booleanPreferencesKey("confirm_downloads")
    val WIFI_ONLY_DOWNLOAD_WARNING = booleanPreferencesKey("wifi_only_download_warning")
    val MAX_CONCURRENT_DOWNLOADS = intPreferencesKey("max_concurrent_downloads")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val SAVE_RECENT_SEARCHES = booleanPreferencesKey("save_recent_searches")
    val IMMERSIVE_MODE = booleanPreferencesKey("immersive_mode")
    val HOME_PAGE_URL = stringPreferencesKey("home_page_url")
    val DEFAULT_ZOOM_PERCENT = intPreferencesKey("default_zoom_percent")
    val FORCE_ENABLE_ZOOM = booleanPreferencesKey("force_enable_zoom")
    val PREFERRED_TRANSLATE_LANG = stringPreferencesKey("preferred_translate_lang")
    val EXTERNAL_APP_BEHAVIOR = stringPreferencesKey("external_app_behavior")
    val BLOCK_EXTERNAL_APPS_IN_DESKTOP_MODE = booleanPreferencesKey("block_external_apps_in_desktop_mode")
    val AUTOPLAY_POLICY = stringPreferencesKey("autoplay_policy")
    val AUTO_ENTER_PIP = booleanPreferencesKey("auto_enter_pip")
    val CUSTOM_NEW_TAB_GREETING = stringPreferencesKey("custom_new_tab_greeting")
    val SHOW_NEW_TAB_FAVORITES = booleanPreferencesKey("show_new_tab_favorites")
    val SHOW_NEW_TAB_WEB_APPS = booleanPreferencesKey("show_new_tab_web_apps")
    val SHOW_NEW_TAB_SHORTCUTS = booleanPreferencesKey("show_new_tab_shortcuts")
    val DESKTOP_MODE_ENABLED = booleanPreferencesKey("desktop_mode_enabled")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val DESKTOP_WALLPAPER = stringPreferencesKey("desktop_wallpaper")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val SHOW_DEX_FILES_TOOL = booleanPreferencesKey("show_dex_files_tool")
    val ACTIVE_SPACE_ID = stringPreferencesKey("active_space_id")
  }

  val settingsFlow: Flow<BrowserSettings> = context.komaDataStore.data
    .catch { error ->
      if (error is IOException) {
        emit(emptyPreferences())
      } else {
        throw error
      }
    }
    .map { prefs ->
    val customPalettes = decodeCustomPalettes(prefs[Keys.CUSTOM_PALETTES_JSON])
    val activeCustomId = prefs[Keys.ACTIVE_CUSTOM_PALETTE_ID]?.takeIf { id ->
      id.isNotBlank() && customPalettes.any { it.id == id }
    }
    BrowserSettings(
      toolbarMode = prefs[Keys.TOOLBAR_MODE]?.let { name ->
        ToolbarMode.entries.find { it.name == name }
      } ?: ToolbarMode.COMPACT_TOP,
      searchEngineId = prefs[Keys.SEARCH_ENGINE_ID] ?: SearchEnginePreset.DUCKDUCKGO.id,
      customSearchTemplate = prefs[Keys.CUSTOM_SEARCH_TEMPLATE] ?: "https://duckduckgo.com/?q=%s",
      themeMode = prefs[Keys.THEME_MODE]?.let { name ->
        ThemeMode.entries.find { it.name == name }
      } ?: ThemeMode.SYSTEM,
      appLanguage = prefs[Keys.APP_LANGUAGE]?.takeIf { it in setOf("auto", "en", "es") } ?: "auto",
      dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
      materialYouSeed = prefs[Keys.MATERIAL_YOU_SEED]?.let { name ->
        MaterialYouSeed.entries.find { it.name == name }
      } ?: MaterialYouSeed.SYSTEM,
      activeCustomPaletteId = activeCustomId,
      customPalettes = customPalettes,
      amoledBlack = prefs[Keys.AMOLED_BLACK] ?: false,
      chameleonMaterialYou = prefs[Keys.CHAMELEON_MATERIAL_YOU] ?: false,
      cornerStyle = prefs[Keys.CORNER_STYLE]?.let { name ->
        CornerStyle.entries.find { it.name == name }
      } ?: CornerStyle.SOFT,
      uiDensity = prefs[Keys.UI_DENSITY]?.let { name ->
        UiDensity.entries.find { it.name == name }
      } ?: UiDensity.STANDARD,
      animationSpeed = prefs[Keys.ANIMATION_SPEED]?.let { name ->
        AnimationSpeed.entries.find { it.name == name }
      } ?: AnimationSpeed.EXPRESSIVE,
      hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK_ENABLED] ?: true,
      trackingLevel = prefs[Keys.TRACKING_LEVEL]?.let { name ->
        TrackingLevel.entries.find { it.name == name }
      } ?: TrackingLevel.STRICT,
      httpsOnly = prefs[Keys.HTTPS_ONLY] ?: true,
      doNotTrack = prefs[Keys.DO_NOT_TRACK] ?: true,
      globalPrivacyControl = prefs[Keys.GLOBAL_PRIVACY_CONTROL] ?: true,
      blockThirdPartyCookies = prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] ?: true,
      javaScriptEnabled = prefs[Keys.JAVASCRIPT_ENABLED] ?: true,
      blockPopups = prefs[Keys.BLOCK_POPUPS] ?: true,
      defaultDesktopMode = prefs[Keys.DEFAULT_DESKTOP_MODE] ?: false,
      restoreTabs = prefs[Keys.RESTORE_TABS] ?: true,
      bitwardenServerUrl = prefs[Keys.BITWARDEN_SERVER_URL] ?: BitwardenRegion.US.url,
      textZoomPercent = (prefs[Keys.TEXT_ZOOM_PERCENT] ?: 100).coerceIn(75, 175),
      experimentalMaterialYouWeb = prefs[Keys.EXPERIMENTAL_MATERIAL_YOU_WEB] ?: false,
      webThemeIntensity = prefs[Keys.WEB_THEME_INTENSITY]?.let { name ->
        WebThemeIntensity.entries.find { it.name == name }
      } ?: WebThemeIntensity.BALANCED,
      safeBrowsing = prefs[Keys.SAFE_BROWSING] ?: true,
      blockPrivateScreenshots = prefs[Keys.BLOCK_PRIVATE_SCREENSHOTS] ?: true,
      closePrivateTabsOnExit = prefs[Keys.CLOSE_PRIVATE_TABS_ON_EXIT] ?: false,
      autoClearCacheOnExit = prefs[Keys.AUTO_CLEAR_CACHE_ON_EXIT] ?: false,
      autoClearCookiesOnExit = prefs[Keys.AUTO_CLEAR_COOKIES_ON_EXIT] ?: false,
      autoClearHistoryOnExit = prefs[Keys.AUTO_CLEAR_HISTORY_ON_EXIT] ?: false,
      confirmDownloads = prefs[Keys.CONFIRM_DOWNLOADS] ?: true,
      wifiOnlyDownloadWarning = prefs[Keys.WIFI_ONLY_DOWNLOAD_WARNING] ?: false,
      maxConcurrentDownloads = (prefs[Keys.MAX_CONCURRENT_DOWNLOADS] ?: 2).coerceIn(1, 4),
      keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
      saveRecentSearches = prefs[Keys.SAVE_RECENT_SEARCHES] ?: true,
      immersiveMode = prefs[Keys.IMMERSIVE_MODE] ?: false,
      homePageUrl = prefs[Keys.HOME_PAGE_URL] ?: "",
      defaultZoomPercent = (prefs[Keys.DEFAULT_ZOOM_PERCENT] ?: 100).coerceIn(50, 200),
      forceEnableZoom = prefs[Keys.FORCE_ENABLE_ZOOM] ?: false,
      preferredTranslateLang = prefs[Keys.PREFERRED_TRANSLATE_LANG] ?: TranslateLanguageOption.SPANISH.code,
      externalAppBehavior = prefs[Keys.EXTERNAL_APP_BEHAVIOR]?.let { name ->
        ExternalAppBehavior.entries.find { it.name == name }
      } ?: ExternalAppBehavior.ASK,
      blockExternalAppsInDesktopMode = prefs[Keys.BLOCK_EXTERNAL_APPS_IN_DESKTOP_MODE] ?: true,
      autoplayPolicy = prefs[Keys.AUTOPLAY_POLICY]?.let { name ->
        AutoplayPolicy.entries.find { it.name == name }
      } ?: AutoplayPolicy.MUTED_ONLY,
      autoEnterPip = prefs[Keys.AUTO_ENTER_PIP] ?: true,
      customNewTabGreeting = prefs[Keys.CUSTOM_NEW_TAB_GREETING] ?: "",
      showNewTabFavorites = prefs[Keys.SHOW_NEW_TAB_FAVORITES] ?: true,
      showNewTabWebApps = prefs[Keys.SHOW_NEW_TAB_WEB_APPS] ?: true,
      showNewTabShortcuts = prefs[Keys.SHOW_NEW_TAB_SHORTCUTS] ?: true,
      desktopModeEnabled = prefs[Keys.DESKTOP_MODE_ENABLED] ?: true,
      onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
      desktopWallpaper = prefs[Keys.DESKTOP_WALLPAPER]?.let { name ->
        DesktopWallpaperPreset.entries.find { it.name == name }
      } ?: DesktopWallpaperPreset.DYNAMIC_MESH,
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
      showDexFilesTool = prefs[Keys.SHOW_DEX_FILES_TOOL] ?: true,
      activeSpaceId = prefs[Keys.ACTIVE_SPACE_ID]?.ifBlank { KomaSpace.DEFAULT_SPACE_ID }
        ?: KomaSpace.DEFAULT_SPACE_ID,
    )
  }

  suspend fun updateToolbarMode(mode: ToolbarMode) {
    context.komaDataStore.edit { it[Keys.TOOLBAR_MODE] = mode.name }
  }

  suspend fun updateSearchEngine(engineId: String, customTemplate: String? = null) {
    context.komaDataStore.edit {
      it[Keys.SEARCH_ENGINE_ID] = engineId
      if (customTemplate != null) {
        it[Keys.CUSTOM_SEARCH_TEMPLATE] = customTemplate
      }
    }
  }

  suspend fun updateThemeMode(mode: ThemeMode) {
    context.komaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun updateAppLanguage(preference: String) {
    val supported = preference.takeIf { it in setOf("auto", "en", "es") } ?: "auto"
    context.komaDataStore.edit { it[Keys.APP_LANGUAGE] = supported }
  }

  suspend fun updateDynamicColor(enabled: Boolean) {
    context.komaDataStore.edit {
      it[Keys.DYNAMIC_COLOR] = enabled
      if (enabled) it.remove(Keys.ACTIVE_CUSTOM_PALETTE_ID)
    }
  }

  suspend fun updateMaterialYouSeed(seed: MaterialYouSeed) {
    context.komaDataStore.edit {
      it[Keys.MATERIAL_YOU_SEED] = seed.name
      it[Keys.DYNAMIC_COLOR] = (seed == MaterialYouSeed.SYSTEM)
      it.remove(Keys.ACTIVE_CUSTOM_PALETTE_ID)
    }
  }

  suspend fun saveCustomPalettes(palettes: List<CustomMaterialYouPalette>, activeId: String? = null) {
    val limited = palettes.take(CustomMaterialYouPalette.MAX_CUSTOM_PALETTES)
    context.komaDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_PALETTES_JSON] = encodeCustomPalettes(limited)
      if (activeId != null && limited.any { it.id == activeId }) {
        prefs[Keys.ACTIVE_CUSTOM_PALETTE_ID] = activeId
        prefs[Keys.DYNAMIC_COLOR] = false
      } else if (activeId == null) {
        val currentActive = prefs[Keys.ACTIVE_CUSTOM_PALETTE_ID]
        if (currentActive != null && limited.none { it.id == currentActive }) {
          prefs.remove(Keys.ACTIVE_CUSTOM_PALETTE_ID)
        }
      }
    }
  }

  suspend fun selectCustomPalette(paletteId: String?) {
    context.komaDataStore.edit { prefs ->
      if (paletteId.isNullOrBlank()) {
        prefs.remove(Keys.ACTIVE_CUSTOM_PALETTE_ID)
      } else {
        prefs[Keys.ACTIVE_CUSTOM_PALETTE_ID] = paletteId
        prefs[Keys.DYNAMIC_COLOR] = false
      }
    }
  }

  suspend fun updateAmoledBlack(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.AMOLED_BLACK] = enabled }
  }

  suspend fun updateChameleonMaterialYou(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.CHAMELEON_MATERIAL_YOU] = enabled }
  }

  suspend fun updateCornerStyle(style: CornerStyle) {
    context.komaDataStore.edit { it[Keys.CORNER_STYLE] = style.name }
  }

  suspend fun updateUiDensity(density: UiDensity) {
    context.komaDataStore.edit { it[Keys.UI_DENSITY] = density.name }
  }

  suspend fun updateAnimationSpeed(speed: AnimationSpeed) {
    context.komaDataStore.edit { it[Keys.ANIMATION_SPEED] = speed.name }
  }

  suspend fun updateHapticFeedbackEnabled(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.HAPTIC_FEEDBACK_ENABLED] = enabled }
  }

  suspend fun updateTrackingLevel(level: TrackingLevel) {
    context.komaDataStore.edit { it[Keys.TRACKING_LEVEL] = level.name }
  }

  suspend fun updateHttpsOnly(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.HTTPS_ONLY] = enabled }
  }

  suspend fun updateDoNotTrack(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.DO_NOT_TRACK] = enabled }
  }

  suspend fun updateGlobalPrivacyControl(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.GLOBAL_PRIVACY_CONTROL] = enabled }
  }

  suspend fun updateBlockThirdPartyCookies(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.BLOCK_THIRD_PARTY_COOKIES] = enabled }
  }

  suspend fun updateJavaScriptEnabled(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.JAVASCRIPT_ENABLED] = enabled }
  }

  suspend fun updateBlockPopups(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.BLOCK_POPUPS] = enabled }
  }

  suspend fun updateDefaultDesktopMode(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.DEFAULT_DESKTOP_MODE] = enabled }
  }

  suspend fun updateRestoreTabs(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.RESTORE_TABS] = enabled }
  }

  suspend fun updateBitwardenServer(url: String) {
    val clean = url.trim().trimEnd('/').ifBlank { BitwardenRegion.US.url }
    context.komaDataStore.edit { it[Keys.BITWARDEN_SERVER_URL] = clean }
  }

  suspend fun updateTextZoom(percent: Int) {
    context.komaDataStore.edit { it[Keys.TEXT_ZOOM_PERCENT] = percent.coerceIn(75, 175) }
  }

  suspend fun updateExperimentalMaterialYouWeb(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.EXPERIMENTAL_MATERIAL_YOU_WEB] = enabled }
  }

  suspend fun updateWebThemeIntensity(intensity: WebThemeIntensity) {
    context.komaDataStore.edit { it[Keys.WEB_THEME_INTENSITY] = intensity.name }
  }

  suspend fun updateSafeBrowsing(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.SAFE_BROWSING] = enabled }
  }

  suspend fun updateBlockPrivateScreenshots(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.BLOCK_PRIVATE_SCREENSHOTS] = enabled }
  }

  suspend fun updateClosePrivateTabsOnExit(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.CLOSE_PRIVATE_TABS_ON_EXIT] = enabled }
  }

  suspend fun updateAutoClearCacheOnExit(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.AUTO_CLEAR_CACHE_ON_EXIT] = enabled }
  }

  suspend fun updateAutoClearCookiesOnExit(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.AUTO_CLEAR_COOKIES_ON_EXIT] = enabled }
  }

  suspend fun updateAutoClearHistoryOnExit(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.AUTO_CLEAR_HISTORY_ON_EXIT] = enabled }
  }

  suspend fun updateConfirmDownloads(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.CONFIRM_DOWNLOADS] = enabled }
  }

  suspend fun updateWifiOnlyDownloadWarning(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.WIFI_ONLY_DOWNLOAD_WARNING] = enabled }
  }

  suspend fun updateMaxConcurrentDownloads(count: Int) {
    context.komaDataStore.edit { it[Keys.MAX_CONCURRENT_DOWNLOADS] = count.coerceIn(1, 4) }
  }

  suspend fun updateKeepScreenOn(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun updateSaveRecentSearches(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.SAVE_RECENT_SEARCHES] = enabled }
  }

  suspend fun updateImmersiveMode(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.IMMERSIVE_MODE] = enabled }
  }

  suspend fun updateHomePageUrl(url: String) {
    context.komaDataStore.edit { it[Keys.HOME_PAGE_URL] = url.trim() }
  }

  suspend fun updateDefaultZoomPercent(percent: Int) {
    context.komaDataStore.edit { it[Keys.DEFAULT_ZOOM_PERCENT] = percent.coerceIn(50, 200) }
  }

  suspend fun updateForceEnableZoom(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.FORCE_ENABLE_ZOOM] = enabled }
  }

  suspend fun updatePreferredTranslateLang(langCode: String) {
    context.komaDataStore.edit { it[Keys.PREFERRED_TRANSLATE_LANG] = langCode }
  }

  suspend fun updateExternalAppBehavior(behavior: ExternalAppBehavior) {
    context.komaDataStore.edit { it[Keys.EXTERNAL_APP_BEHAVIOR] = behavior.name }
  }

  suspend fun updateBlockExternalAppsInDesktopMode(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.BLOCK_EXTERNAL_APPS_IN_DESKTOP_MODE] = enabled }
  }

  suspend fun updateAutoplayPolicy(policy: AutoplayPolicy) {
    context.komaDataStore.edit { it[Keys.AUTOPLAY_POLICY] = policy.name }
  }

  suspend fun updateAutoEnterPip(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.AUTO_ENTER_PIP] = enabled }
  }

  suspend fun updateCustomNewTabGreeting(text: String) {
    context.komaDataStore.edit { it[Keys.CUSTOM_NEW_TAB_GREETING] = text.take(40) }
  }

  suspend fun updateShowNewTabFavorites(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.SHOW_NEW_TAB_FAVORITES] = enabled }
  }

  suspend fun updateShowNewTabWebApps(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.SHOW_NEW_TAB_WEB_APPS] = enabled }
  }

  suspend fun updateShowNewTabShortcuts(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.SHOW_NEW_TAB_SHORTCUTS] = enabled }
  }

  suspend fun updateDesktopModeEnabled(enabled: Boolean) {
    context.komaDataStore.edit { it[Keys.DESKTOP_MODE_ENABLED] = enabled }
  }

  suspend fun updateOnboardingCompleted(completed: Boolean) {
    context.komaDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun updateDesktopWallpaper(preset: DesktopWallpaperPreset) {
    context.komaDataStore.edit { it[Keys.DESKTOP_WALLPAPER] = preset.name }
  }

  suspend fun updateCustomWallpaperUri(uri: String?) {
    context.komaDataStore.edit { prefs ->
      if (uri.isNullOrBlank()) {
        prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
      } else {
        prefs[Keys.CUSTOM_WALLPAPER_URI] = uri
        prefs[Keys.DESKTOP_WALLPAPER] = DesktopWallpaperPreset.CUSTOM_PHOTO.name
      }
    }
  }

  suspend fun updateShowDexFilesTool(show: Boolean) {
    context.komaDataStore.edit { it[Keys.SHOW_DEX_FILES_TOOL] = show }
  }

  suspend fun updateActiveSpaceId(spaceId: String) {
    context.komaDataStore.edit { it[Keys.ACTIVE_SPACE_ID] = spaceId }
  }

  suspend fun restoreAllSettings(settings: BrowserSettings) {
    context.komaDataStore.edit { prefs ->
      prefs[Keys.TOOLBAR_MODE] = settings.toolbarMode.name
      prefs[Keys.SEARCH_ENGINE_ID] = settings.searchEngineId
      prefs[Keys.CUSTOM_SEARCH_TEMPLATE] = settings.customSearchTemplate
      prefs[Keys.THEME_MODE] = settings.themeMode.name
      prefs[Keys.APP_LANGUAGE] = settings.appLanguage.takeIf { it in setOf("auto", "en", "es") } ?: "auto"
      prefs[Keys.DYNAMIC_COLOR] = settings.dynamicColor
      prefs[Keys.MATERIAL_YOU_SEED] = settings.materialYouSeed.name
      if (settings.activeCustomPaletteId != null) {
        prefs[Keys.ACTIVE_CUSTOM_PALETTE_ID] = settings.activeCustomPaletteId
      } else {
        prefs.remove(Keys.ACTIVE_CUSTOM_PALETTE_ID)
      }
      prefs[Keys.CUSTOM_PALETTES_JSON] = encodeCustomPalettes(settings.customPalettes)
      prefs[Keys.AMOLED_BLACK] = settings.amoledBlack
      prefs[Keys.CHAMELEON_MATERIAL_YOU] = settings.chameleonMaterialYou
      prefs[Keys.CORNER_STYLE] = settings.cornerStyle.name
      prefs[Keys.UI_DENSITY] = settings.uiDensity.name
      prefs[Keys.ANIMATION_SPEED] = settings.animationSpeed.name
      prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = settings.hapticFeedbackEnabled
      prefs[Keys.TRACKING_LEVEL] = settings.trackingLevel.name
      prefs[Keys.HTTPS_ONLY] = settings.httpsOnly
      prefs[Keys.DO_NOT_TRACK] = settings.doNotTrack
      prefs[Keys.GLOBAL_PRIVACY_CONTROL] = settings.globalPrivacyControl
      prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] = settings.blockThirdPartyCookies
      prefs[Keys.JAVASCRIPT_ENABLED] = settings.javaScriptEnabled
      prefs[Keys.BLOCK_POPUPS] = settings.blockPopups
      prefs[Keys.DEFAULT_DESKTOP_MODE] = settings.defaultDesktopMode
      prefs[Keys.RESTORE_TABS] = settings.restoreTabs
      prefs[Keys.BITWARDEN_SERVER_URL] = settings.bitwardenServerUrl
      prefs[Keys.TEXT_ZOOM_PERCENT] = settings.textZoomPercent.coerceIn(75, 175)
      prefs[Keys.EXPERIMENTAL_MATERIAL_YOU_WEB] = settings.experimentalMaterialYouWeb
      prefs[Keys.WEB_THEME_INTENSITY] = settings.webThemeIntensity.name
      prefs[Keys.SAFE_BROWSING] = settings.safeBrowsing
      prefs[Keys.BLOCK_PRIVATE_SCREENSHOTS] = settings.blockPrivateScreenshots
      prefs[Keys.CLOSE_PRIVATE_TABS_ON_EXIT] = settings.closePrivateTabsOnExit
      prefs[Keys.AUTO_CLEAR_CACHE_ON_EXIT] = settings.autoClearCacheOnExit
      prefs[Keys.AUTO_CLEAR_COOKIES_ON_EXIT] = settings.autoClearCookiesOnExit
      prefs[Keys.AUTO_CLEAR_HISTORY_ON_EXIT] = settings.autoClearHistoryOnExit
      prefs[Keys.CONFIRM_DOWNLOADS] = settings.confirmDownloads
      prefs[Keys.WIFI_ONLY_DOWNLOAD_WARNING] = settings.wifiOnlyDownloadWarning
      prefs[Keys.MAX_CONCURRENT_DOWNLOADS] = settings.maxConcurrentDownloads.coerceIn(1, 4)
      prefs[Keys.KEEP_SCREEN_ON] = settings.keepScreenOn
      prefs[Keys.SAVE_RECENT_SEARCHES] = settings.saveRecentSearches
      prefs[Keys.IMMERSIVE_MODE] = settings.immersiveMode
      prefs[Keys.HOME_PAGE_URL] = settings.homePageUrl
      prefs[Keys.DEFAULT_ZOOM_PERCENT] = settings.defaultZoomPercent.coerceIn(50, 200)
      prefs[Keys.FORCE_ENABLE_ZOOM] = settings.forceEnableZoom
      prefs[Keys.PREFERRED_TRANSLATE_LANG] = settings.preferredTranslateLang
      prefs[Keys.EXTERNAL_APP_BEHAVIOR] = settings.externalAppBehavior.name
      prefs[Keys.BLOCK_EXTERNAL_APPS_IN_DESKTOP_MODE] = settings.blockExternalAppsInDesktopMode
      prefs[Keys.AUTOPLAY_POLICY] = settings.autoplayPolicy.name
      prefs[Keys.AUTO_ENTER_PIP] = settings.autoEnterPip
      prefs[Keys.CUSTOM_NEW_TAB_GREETING] = settings.customNewTabGreeting
      prefs[Keys.SHOW_NEW_TAB_FAVORITES] = settings.showNewTabFavorites
      prefs[Keys.SHOW_NEW_TAB_WEB_APPS] = settings.showNewTabWebApps
      prefs[Keys.SHOW_NEW_TAB_SHORTCUTS] = settings.showNewTabShortcuts
      prefs[Keys.DESKTOP_MODE_ENABLED] = settings.desktopModeEnabled
      prefs[Keys.ONBOARDING_COMPLETED] = settings.onboardingCompleted
      prefs[Keys.DESKTOP_WALLPAPER] = settings.desktopWallpaper.name
      if (settings.customWallpaperUri.isNullOrBlank()) {
        prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
      } else {
        prefs[Keys.CUSTOM_WALLPAPER_URI] = settings.customWallpaperUri
      }
      prefs[Keys.SHOW_DEX_FILES_TOOL] = settings.showDexFilesTool
      prefs[Keys.ACTIVE_SPACE_ID] = settings.activeSpaceId
    }
  }

  companion object {
    fun encodeCustomPalettes(palettes: List<CustomMaterialYouPalette>): String {
      val arr = JSONArray()
      palettes.take(CustomMaterialYouPalette.MAX_CUSTOM_PALETTES).forEach { p ->
        arr.put(
          JSONObject()
            .put("id", p.id)
            .put("name", p.name)
            .put("primaryHue", p.primaryHue.toDouble())
            .put("secondaryHue", p.secondaryHue.toDouble())
            .put("saturation", p.saturation.toDouble())
            .put("surfaceTint", p.surfaceTint.toDouble())
            .put("vibrancy", p.vibrancy.toDouble()),
        )
      }
      return arr.toString()
    }

    fun decodeCustomPalettes(raw: String?): List<CustomMaterialYouPalette> {
      if (raw.isNullOrBlank()) return emptyList()
      return runCatching {
        val arr = JSONArray(raw)
        buildList {
          for (i in 0 until arr.length()) {
            if (size >= CustomMaterialYouPalette.MAX_CUSTOM_PALETTES) break
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id")
            val name = o.optString("name")
            if (id.isNotBlank()) {
              add(
                CustomMaterialYouPalette(
                  id = id,
                  name = name.ifBlank { "Paleta ${size + 1}" },
                  primaryHue = o.optDouble("primaryHue", 230.0).toFloat().coerceIn(0f, 360f),
                  secondaryHue = o.optDouble("secondaryHue", 258.0).toFloat().coerceIn(0f, 360f),
                  saturation = o.optDouble("saturation", 0.72).toFloat().coerceIn(0.18f, 0.98f),
                  surfaceTint = o.optDouble("surfaceTint", 0.35).toFloat().coerceIn(0f, 0.85f),
                  vibrancy = o.optDouble("vibrancy", 0.65).toFloat().coerceIn(0.15f, 1.0f),
                ),
              )
            }
          }
        }
      }.getOrDefault(emptyList())
    }
  }
}
