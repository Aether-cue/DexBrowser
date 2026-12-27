package com.example.data

import org.mozilla.geckoview.WebExtension

enum class ToolbarMode(val label: String, val subtitle: String) {
  COMPACT_TOP("Arriba compacto", "Solo barra arriba con contador"),
  LEFT_RAIL("Lateral izquierda", "Controles verticales en el borde"),
  QUICK_ACCESS("Acceso rápido", "Barra inferior con pestañas en carrusel"),
}

enum class ThemeMode(val label: String) {
  SYSTEM("Sistema"),
  LIGHT("Claro"),
  DARK("Oscuro"),
}

enum class AppLanguagePreference(val code: String) {
  AUTO("auto"),
  ENGLISH("en"),
  SPANISH("es"),
}

enum class MaterialYouSeed(val label: String, val previewArgb: Long) {
  SYSTEM("Dinámico", 0xFF5B6CD9),
  INDIGO("Cobalto", 0xFF3649A8),
  TEAL("Menta", 0xFF006D5B),
  SAGE("Salvia", 0xFF356847),
  OCEAN("Océano", 0xFF006780),
  AMETHYST("Amatista", 0xFF70489E),
  ROSE("Rosa", 0xFFB33B6B),
  TERRACOTTA("Terracota", 0xFFB04E38),
  AMBER("Ámbar", 0xFF8C5A00),
}

enum class WebThemeIntensity(val label: String, val wireValue: String) {
  SUBTLE("Sutil", "subtle"),
  BALANCED("Equilibrado", "balanced"),
  FULL("Inmersivo", "full"),
}

enum class CornerStyle(
  val label: String,
  val smallDp: Int,
  val mediumDp: Int,
  val largeDp: Int,
  val extraLargeDp: Int,
) {
  COMPACT("Compacto", 6, 10, 14, 18),
  SOFT("Suave", 10, 16, 22, 28),
  ROUNDED("Redondeado", 14, 22, 28, 34),
  PILL("Cápsula", 18, 26, 32, 40),
}

enum class UiDensity(val label: String, val scale: Float) {
  COMPACT("Compacta", 0.86f),
  STANDARD("Estándar", 1.0f),
  SPACIOUS("Amplia", 1.15f),
}

enum class AnimationSpeed(val label: String, val durationFactor: Float) {
  EXPRESSIVE("Expresivas", 1.0f),
  FAST("Rápidas", 0.65f),
  REDUCED("Reducidas", 0.25f),
}

enum class TrackingLevel(val label: String, val description: String) {
  STANDARD("Estándar", "Equilibrio entre privacidad y compatibilidad"),
  STRICT("Estricta", "Bloqueo agresivo de rastreadores y huellas"),
}

enum class ExternalAppBehavior(val label: String, val description: String) {
  ASK("Preguntar siempre", "Confirmar antes de abrir enlaces externos en otra app"),
  STAY_IN_KOMA("Mantener en DexBrowser", "Evitar redirecciones a aplicaciones externas"),
  ALLOW_APPS("Abrir directo", "Permitir enlaces en su aplicación correspondiente"),
}

enum class ExternalAppRuleMode(val label: String) {
  GLOBAL("Usar ajuste global"),
  ASK_EACH_TIME("Preguntar cada vez"),
  ALLOW_TEMPORARY("Permitir por tiempo"),
  ALLOW_PERMANENT("Permitir siempre"),
  BLOCK_TEMPORARY("Bloquear por tiempo"),
  BLOCK_PERMANENT("Bloquear siempre"),
}

enum class AutoplayPolicy(val label: String, val description: String) {
  ALLOW("Permitir", "Reproducir vídeo y audio automáticamente"),
  MUTED_ONLY("Solo sin audio", "Permitir reproducción automática solo silenciada"),
  BLOCK("Bloquear", "Evitar reproducción automática en sitios web"),
}

enum class PermissionDecision(val label: String) {
  ASK("Preguntar"),
  ALLOW("Permitir"),
  DENY("Bloquear"),
}

enum class SiteRuleTriState(val label: String) {
  DEFAULT("Predeterminado"),
  ALLOW("Forzar activo"),
  DENY("Forzar desactivado"),
}

enum class WebPermissionType(val label: String) {
  CAMERA("Cámara"),
  MICROPHONE("Micrófono"),
  LOCATION("Ubicación"),
  NOTIFICATIONS("Notificaciones"),
}

enum class TranslateLanguageOption(val code: String, val label: String) {
  SPANISH("es", "Español"),
  ENGLISH("en", "Inglés"),
  FRENCH("fr", "Francés"),
  GERMAN("de", "Alemán"),
  PORTUGUESE("pt", "Portugués"),
  ITALIAN("it", "Italiano"),
}

enum class AppIconStyle(
  val id: String,
  val label: String,
  val subtitle: String,
  val aliasClassName: String,
) {
  ORBIT(
    id = "orbit",
    label = "Monitor Dex",
    subtitle = "Monitor blanco sobre degradado violeta",
    aliasClassName = "com.example.LauncherOrbit",
  ),
  COMPASS(
    id = "compass",
    label = "Planeta Orbital",
    subtitle = "Globo con anillo orbital lavanda",
    aliasClassName = "com.example.LauncherCompass",
  ),
}

data class CustomMaterialYouPalette(
  val id: String,
  val name: String,
  val primaryHue: Float = 230f,
  val secondaryHue: Float = 258f,
  val saturation: Float = 0.72f,
  val surfaceTint: Float = 0.35f,
  val vibrancy: Float = 0.65f,
) {
  companion object {
    const val MAX_CUSTOM_PALETTES = 3
  }
}

data class KomaSpace(
  val id: String,
  val name: String,
  val iconKey: String = "home",
  val seed: MaterialYouSeed = MaterialYouSeed.SYSTEM,
  val customPaletteId: String? = null,
) {
  companion object {
    const val DEFAULT_SPACE_ID = "personal"
  }
}

data class SiteRule(
  val host: String,
  val camera: PermissionDecision = PermissionDecision.ASK,
  val microphone: PermissionDecision = PermissionDecision.ASK,
  val location: PermissionDecision = PermissionDecision.ASK,
  val notifications: PermissionDecision = PermissionDecision.ASK,
  val javaScript: SiteRuleTriState = SiteRuleTriState.DEFAULT,
  val desktopMode: SiteRuleTriState = SiteRuleTriState.DEFAULT,
  val materialYouWeb: SiteRuleTriState = SiteRuleTriState.DEFAULT,
  val customZoomPercent: Int? = null,
  val externalAppMode: ExternalAppRuleMode = ExternalAppRuleMode.GLOBAL,
  val externalAppUntilMillis: Long = 0L,
) {
  fun effectiveExternalAppMode(nowMillis: Long = System.currentTimeMillis()): ExternalAppRuleMode {
    return when (externalAppMode) {
      ExternalAppRuleMode.ALLOW_TEMPORARY,
      ExternalAppRuleMode.BLOCK_TEMPORARY,
      -> if (externalAppUntilMillis > nowMillis) externalAppMode else ExternalAppRuleMode.ASK_EACH_TIME
      else -> externalAppMode
    }
  }

  fun hasCustomOverrides(): Boolean =
    camera != PermissionDecision.ASK ||
      microphone != PermissionDecision.ASK ||
      location != PermissionDecision.ASK ||
      notifications != PermissionDecision.ASK ||
      javaScript != SiteRuleTriState.DEFAULT ||
      desktopMode != SiteRuleTriState.DEFAULT ||
      materialYouWeb != SiteRuleTriState.DEFAULT ||
      customZoomPercent != null ||
      externalAppMode != ExternalAppRuleMode.GLOBAL
}

enum class SearchEnginePreset(
  val id: String,
  val displayName: String,
  val searchTemplate: String,
) {
  DUCKDUCKGO("ddg", "DuckDuckGo", "https://duckduckgo.com/?q=%s"),
  GOOGLE("google", "Google", "https://www.google.com/search?q=%s"),
  BRAVE("brave", "Brave Search", "https://search.brave.com/search?q=%s"),
  STARTPAGE("startpage", "Startpage", "https://www.startpage.com/sp/search?query=%s"),
  ECOSIA("ecosia", "Ecosia", "https://www.ecosia.org/search?q=%s"),
  CUSTOM("custom", "Personalizado", "https://duckduckgo.com/?q=%s"),
}

enum class BitwardenRegion(val label: String, val url: String) {
  US("Global (US)", "https://vault.bitwarden.com"),
  EU("Europa (EU)", "https://vault.bitwarden.eu"),
  CUSTOM("Servidor propio", ""),
}

data class BrowserSettings(
  val toolbarMode: ToolbarMode = ToolbarMode.COMPACT_TOP,
  val searchEngineId: String = SearchEnginePreset.DUCKDUCKGO.id,
  val customSearchTemplate: String = "https://duckduckgo.com/?q=%s",
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val appLanguage: String = AppLanguagePreference.AUTO.code,
  val dynamicColor: Boolean = true,
  val materialYouSeed: MaterialYouSeed = MaterialYouSeed.SYSTEM,
  val activeCustomPaletteId: String? = null,
  val customPalettes: List<CustomMaterialYouPalette> = emptyList(),
  val amoledBlack: Boolean = false,
  val chameleonMaterialYou: Boolean = false,
  val cornerStyle: CornerStyle = CornerStyle.SOFT,
  val uiDensity: UiDensity = UiDensity.STANDARD,
  val animationSpeed: AnimationSpeed = AnimationSpeed.EXPRESSIVE,
  val hapticFeedbackEnabled: Boolean = true,
  val trackingLevel: TrackingLevel = TrackingLevel.STRICT,
  val httpsOnly: Boolean = true,
  val doNotTrack: Boolean = true,
  val globalPrivacyControl: Boolean = true,
  val blockThirdPartyCookies: Boolean = true,
  val javaScriptEnabled: Boolean = true,
  val blockPopups: Boolean = true,
  val defaultDesktopMode: Boolean = false,
  val restoreTabs: Boolean = true,
  val bitwardenServerUrl: String = BitwardenRegion.US.url,
  val textZoomPercent: Int = 100,
  val experimentalMaterialYouWeb: Boolean = false,
  val webThemeIntensity: WebThemeIntensity = WebThemeIntensity.BALANCED,
  val safeBrowsing: Boolean = true,
  val blockPrivateScreenshots: Boolean = true,
  val closePrivateTabsOnExit: Boolean = false,
  val autoClearCacheOnExit: Boolean = false,
  val autoClearCookiesOnExit: Boolean = false,
  val autoClearHistoryOnExit: Boolean = false,
  val confirmDownloads: Boolean = true,
  val wifiOnlyDownloadWarning: Boolean = false,
  val maxConcurrentDownloads: Int = 2,
  val keepScreenOn: Boolean = false,
  val saveRecentSearches: Boolean = true,
  val immersiveMode: Boolean = false,
  val homePageUrl: String = "",
  val defaultZoomPercent: Int = 100,
  val forceEnableZoom: Boolean = false,
  val preferredTranslateLang: String = TranslateLanguageOption.SPANISH.code,
  val externalAppBehavior: ExternalAppBehavior = ExternalAppBehavior.ASK,
  val blockExternalAppsInDesktopMode: Boolean = true,
  val autoplayPolicy: AutoplayPolicy = AutoplayPolicy.MUTED_ONLY,
  val autoEnterPip: Boolean = true,
  val customNewTabGreeting: String = "",
  val showNewTabFavorites: Boolean = true,
  val showNewTabWebApps: Boolean = true,
  val showNewTabShortcuts: Boolean = true,
  val desktopModeEnabled: Boolean = true,
  val onboardingCompleted: Boolean = false,
  val desktopWallpaper: DesktopWallpaperPreset = DesktopWallpaperPreset.DYNAMIC_MESH,
  val customWallpaperUri: String? = null,
  val showDexFilesTool: Boolean = true,
  val activeSpaceId: String = KomaSpace.DEFAULT_SPACE_ID,
) {
  fun resolveSearchTemplate(): String {
    val preset = SearchEnginePreset.entries.find { it.id == searchEngineId }
    return if (preset == SearchEnginePreset.CUSTOM && customSearchTemplate.contains("%s")) {
      customSearchTemplate
    } else {
      (preset ?: SearchEnginePreset.DUCKDUCKGO).searchTemplate
    }
  }

  fun activeSearchEngine(): SearchEnginePreset =
    SearchEnginePreset.entries.find { it.id == searchEngineId } ?: SearchEnginePreset.DUCKDUCKGO

  fun resolveActiveCustomPalette(): CustomMaterialYouPalette? =
    activeCustomPaletteId?.let { id -> customPalettes.find { it.id == id } }
}

sealed interface ActiveScreen {
  data object Browser : ActiveScreen
  data object Tabs : ActiveScreen
  data object Extensions : ActiveScreen
  data object Bookmarks : ActiveScreen
  data object History : ActiveScreen
  data object Downloads : ActiveScreen
  data object Files : ActiveScreen
  data object Store : ActiveScreen
  data object Settings : ActiveScreen
}

data class SecurityInfo(
  val isSecure: Boolean = false,
  val host: String = "",
  val issuer: String = "",
  val protocol: String = "",
)

enum class TranslationStatus {
  IDLE,
  TRANSLATING,
  TRANSLATED,
  ERROR,
}

data class TabTranslationState(
  val status: TranslationStatus = TranslationStatus.IDLE,
  val targetLang: String = "es",
  val segmentsTranslated: Int = 0,
  val errorMessage: String? = null,
)

data class TabState(
  val id: String,
  val url: String = "",
  val title: String = "Nueva pestaña",
  val isPrivate: Boolean = false,
  val isDesktopMode: Boolean = false,
  val progress: Int = 0,
  val isLoading: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val isSecure: Boolean = false,
  val isBitwardenVault: Boolean = false,
  val zoomPercent: Int = 100,
  val securityInfo: SecurityInfo = SecurityInfo(),
  val trackersBlocked: Int = 0,
  val lastAccessed: Long = System.currentTimeMillis(),
  val detectedAmoXpiUrl: String? = null,
  val detectedAmoTitle: String? = null,
  val loadError: String? = null,
  val groupId: String? = null,
  val isPinned: Boolean = false,
  val spaceId: String = KomaSpace.DEFAULT_SPACE_ID,
  val isMuted: Boolean = false,
  val hasAudioPlaying: Boolean = false,
  val hasVideoPlaying: Boolean = false,
  val isMediaFullscreen: Boolean = false,
  val brandColorArgb: Long? = null,
  val translationState: TabTranslationState = TabTranslationState(),
) {
  val isHomePage: Boolean
    get() = url.isBlank() || url == "about:blank" || url == "koma://newtab"

  val isExtensionPage: Boolean
    get() = url.startsWith("moz-extension://", ignoreCase = true)
}

enum class ExtensionInstallStatus {
  READY,
  INSTALLING,
  NOT_INSTALLED,
  ERROR,
}

data class ExtensionCatalogItem(
  val id: String,
  val name: String,
  val summary: String,
  val xpiUrl: String,
  val amoPageUrl: String,
  val isDefault: Boolean = false,
  val category: String,
)

object ExtensionCatalog {
  const val UBLOCK_ID = "uBlock0@raymondhill.net"
  const val BITWARDEN_ID = "{446900e4-71c2-419f-a6a7-df9c091e268b}"

  val items: List<ExtensionCatalogItem> = listOf(
    ExtensionCatalogItem(
      id = UBLOCK_ID,
      name = "uBlock Origin",
      summary = "Bloqueador eficiente de anuncios, rastreadores y scripts molestos.",
      xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/ublock-origin/latest.xpi",
      amoPageUrl = "https://addons.mozilla.org/es/firefox/addon/ublock-origin/",
      isDefault = true,
      category = "Privacidad",
    ),
    ExtensionCatalogItem(
      id = BITWARDEN_ID,
      name = "Bitwarden",
      summary = "Gestor de contraseñas cifrado de extremo a extremo y autocompletado.",
      xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/bitwarden-password-manager/latest.xpi",
      amoPageUrl = "https://addons.mozilla.org/es/firefox/addon/bitwarden-password-manager/",
      isDefault = true,
      category = "Seguridad",
    ),
    ExtensionCatalogItem(
      id = "addon@darkreader.org",
      name = "Dark Reader",
      summary = "Modo oscuro adaptable para cualquier sitio web con ajuste de contraste.",
      xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/darkreader/latest.xpi",
      amoPageUrl = "https://addons.mozilla.org/es/firefox/addon/darkreader/",
      category = "Lectura",
    ),
    ExtensionCatalogItem(
      id = "jid1-MnnxcxisBPnSXQ@jetpack",
      name = "Privacy Badger",
      summary = "Aprende automáticamente a bloquear rastreadores invisibles de terceros.",
      xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/privacy-badger17/latest.xpi",
      amoPageUrl = "https://addons.mozilla.org/es/firefox/addon/privacy-badger17/",
      category = "Privacidad",
    ),
    ExtensionCatalogItem(
      id = "{aecec67f-0d10-4fa7-b7c7-609a2db280cf}",
      name = "Violentmonkey",
      summary = "Ejecuta scripts de usuario compatibles con Greasemonkey.",
      xpiUrl = "https://addons.mozilla.org/firefox/downloads/latest/violentmonkey/latest.xpi",
      amoPageUrl = "https://addons.mozilla.org/es/firefox/addon/violentmonkey/",
      category = "Utilidades",
    ),
  )

  val defaultExtensions: List<ExtensionCatalogItem>
    get() = items.filter { it.isDefault }
}

data class InstalledExtensionState(
  val id: String,
  val name: String,
  val version: String,
  val description: String,
  val enabled: Boolean,
  val allowedInPrivate: Boolean,
  val hasPopup: Boolean,
  val badgeText: String? = null,
  val isDefault: Boolean = false,
  val installStatus: ExtensionInstallStatus = ExtensionInstallStatus.READY,
  val errorMessage: String? = null,
  val optionsPageUrl: String? = null,
  val openOptionsPageInTab: Boolean = true,
  val baseUrl: String? = null,
  val webExtensionRef: WebExtension? = null,
)

data class PendingExtensionPrompt(
  val name: String,
  val version: String,
  val permissions: List<String>,
  val onDecision: (Boolean) -> Unit,
)

data class PendingWebPermissionPrompt(
  val host: String,
  val permissionType: WebPermissionType,
  val uri: String,
  val onDecision: (allow: Boolean, rememberForSite: Boolean) -> Unit,
)

data class PendingExternalAppPrompt(
  val url: String,
  val sourceHost: String,
  val isPlayStore: Boolean = false,
  val onDecision: (allow: Boolean, ruleMode: ExternalAppRuleMode?, durationMinutes: Int) -> Unit,
)

data class ActiveDownloadProgress(
  val downloadId: Long,
  val downloadedBytes: Long,
  val totalBytes: Long,
  val speedBytesPerSec: Long,
  val status: String,
) {
  val progressFraction: Float?
    get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null
}

enum class DesktopWindowKind {
  TAB,
  WEB_APP,
  TOOL,
}

enum class DesktopToolType(val label: String) {
  STORE("Dex Store"),
  FILES("Archivos"),
  BOOKMARKS("Marcadores"),
  HISTORY("Historial"),
  DOWNLOADS("Descargas"),
  EXTENSIONS("Extensiones"),
  SETTINGS("Ajustes"),
}

enum class DesktopWallpaperPreset(val label: String, val subtitle: String) {
  DYNAMIC_MESH("Aurora dinámica", "Se adapta a tu paleta Material You"),
  OCEAN_DUSK("Bruma oceánica", "Azules y cian profundos"),
  FOREST_SLATE("Pizarra bosque", "Verdes serenos y grafito"),
  WARM_CLAY("Arcilla cálida", "Tonos terracota suaves"),
  MIDNIGHT_OLED("Noche OLED", "Negro puro con acento sutil"),
  CUSTOM_PHOTO("Foto propia", "Imagen elegida desde tu galería"),
}

enum class DexStorePreviewLayout {
  WORKSPACE,
  LIST,
  SPLIT,
  CANVAS,
  EDITOR,
  CODE,
  DOCS,
  ARTICLE,
  COMPARE,
  GRAPH,
}

data class DexStoreScreenshot(
  val title: String,
  val caption: String,
  val layout: DexStorePreviewLayout,
)

data class DexStoreItem(
  val id: String,
  val title: String,
  val developer: String,
  val description: String,
  val longDescription: String,
  val url: String,
  val category: String,
  val colorHex: Long,
  val secondaryColorHex: Long,
  val iconKey: String,
  val highlights: List<String>,
  val screenshots: List<DexStoreScreenshot>,
  val featured: Boolean = false,
)

object DexStoreCatalog {
  val categories: List<String> = listOf("Todas", "Productividad", "Diseño", "Desarrollo", "Utilidades", "Entretenimiento")

  val items: List<DexStoreItem> = listOf(
    DexStoreItem(
      id = "store_antigravity",
      title = "Antigravity",
      developer = "Google",
      description = "Entorno web de productividad y creación asistida.",
      longDescription = "Trabaja en proyectos, notas y tareas desde un espacio web limpio adaptado a pantallas horizontales. Se ejecuta como una ventana independiente dentro de tu escritorio Dex.",
      url = "https://antigravity.google",
      category = "Productividad",
      colorHex = 0xFF2563EB,
      secondaryColorHex = 0xFF4F46E5,
      iconKey = "antigravity",
      featured = true,
      highlights = listOf(
        "Interfaz pensada para tablet horizontal y multitarea.",
        "Panel de trabajo en paralelo con tus ventanas web.",
        "Acceso directo en el escritorio y la barra de tareas.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Espacio principal", "Panel organizado con vista de proyectos y herramientas.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Vista dividida", "Revisa referencias y contenido al mismo tiempo.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Seguimiento ágil", "Lista limpia de tareas y flujos activos.", DexStorePreviewLayout.LIST),
      ),
    ),
    DexStoreItem(
      id = "store_photopea",
      title = "Photopea",
      developer = "Ivan Kutskir",
      description = "Editor de imágenes avanzado compatible con PSD en el navegador.",
      longDescription = "Edita fotografías, gráficos vectoriales y maquetas PSD, XCF, Sketch o XD directamente desde DexBrowser sin instalar paquetes pesados.",
      url = "https://www.photopea.com",
      category = "Diseño",
      colorHex = 0xFF0E7490,
      secondaryColorHex = 0xFF0891B2,
      iconKey = "photopea",
      featured = true,
      highlights = listOf(
        "Compatible con capas, máscaras, filtros y texto.",
        "Abre y exporta archivos PSD, PNG, JPG y SVG.",
        "Ideal en pantalla horizontal con teclado y ratón.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Lienzo con capas", "Barra lateral de herramientas y panel de capas.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Ajustes de color", "Control rápido de exposición, curvas y filtros.", DexStorePreviewLayout.COMPARE),
        DexStoreScreenshot("Espacio de diseño", "Mesa de trabajo amplia en ventana maximizada.", DexStorePreviewLayout.CANVAS),
      ),
    ),
    DexStoreItem(
      id = "store_excalidraw",
      title = "Excalidraw",
      developer = "Excalidraw Team",
      description = "Pizarra colaborativa para bocetos y diagramas rápidos.",
      longDescription = "Dibuja esquemas, arquitecturas, mapas mentales y bocetos con estética de trazo a mano alzada. Funciona de forma fluida con dedo, lápiz óptico o ratón.",
      url = "https://excalidraw.com",
      category = "Diseño",
      colorHex = 0xFF6D28D9,
      secondaryColorHex = 0xFF7C3AED,
      iconKey = "excalidraw",
      featured = true,
      highlights = listOf(
        "Pizarra infinita con formas, flechas y notas.",
        "Exporta a PNG, SVG o enlace compartible.",
        "Modo oscuro automático y atajos de teclado.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Diagramas claros", "Conecta bloques y flujos en segundos.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Notas y bocetos", "Organiza ideas junto a tus pestañas abiertas.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Vista lado a lado", "Ideal junto a documentación o diseño.", DexStorePreviewLayout.SPLIT),
      ),
    ),
    DexStoreItem(
      id = "store_github",
      title = "GitHub",
      developer = "GitHub Inc.",
      description = "Repositorios, código, acciones y lanzamientos.",
      longDescription = "Consulta código fuente, revisa pull requests, gestiona issues y sigue compilaciones de tus repositorios desde una ventana dedicada en DexBrowser.",
      url = "https://github.com",
      category = "Desarrollo",
      colorHex = 0xFF1E293B,
      secondaryColorHex = 0xFF334155,
      iconKey = "github",
      featured = true,
      highlights = listOf(
        "Explora árboles de archivos y diferencias de código.",
        "Revisión rápida de issues, releases y Actions.",
        "Aprovecha las sesiones guardadas del navegador.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Código y diffs", "Lectura cómoda en modo horizontal.", DexStorePreviewLayout.CODE),
        DexStoreScreenshot("Repositorios", "Acceso directo a ramas y estado de CI.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Documentación", "Vista de README y guías del proyecto.", DexStorePreviewLayout.DOCS),
      ),
    ),
    DexStoreItem(
      id = "store_mdn",
      title = "MDN Web Docs",
      developer = "Mozilla",
      description = "Documentación de referencia de HTML, CSS y JavaScript.",
      longDescription = "La guía técnica más completa para estándares web modernos, con ejemplos interactivos, compatibilidad por navegador y artículos en español.",
      url = "https://developer.mozilla.org/es/",
      category = "Desarrollo",
      colorHex = 0xFF1D4ED8,
      secondaryColorHex = 0xFF0284C7,
      iconKey = "mdn",
      highlights = listOf(
        "Referencia actualizada de APIs web y CSS.",
        "Tablas de compatibilidad y ejemplos editables.",
        "Perfecta en pantalla dividida mientras programas.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Índice y guía", "Navegación lateral con temas organizados.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Ejemplos de código", "Bloques claros listos para copiar y probar.", DexStorePreviewLayout.CODE),
        DexStoreScreenshot("Lectura editorial", "Tipografía limpia pensada para tablet.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
    DexStoreItem(
      id = "store_wikipedia",
      title = "Wikipedia",
      developer = "Wikimedia",
      description = "Enciclopedia libre en español sin anuncios.",
      longDescription = "Accede a millones de artículos en español con una lectura limpia, sin rastreadores y con índices rápidos para saltar entre secciones.",
      url = "https://es.wikipedia.org",
      category = "Productividad",
      colorHex = 0xFF475569,
      secondaryColorHex = 0xFF64748B,
      iconKey = "wikipedia",
      highlights = listOf(
        "Sin anuncios ni rastreadores intrusivos.",
        "Índice de contenidos y recuadros de resumen.",
        "Compatible con traducción rápida integrada.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Artículo limpio", "Lectura confortable con índice lateral.", DexStorePreviewLayout.ARTICLE),
        DexStoreScreenshot("Consulta rápida", "Encuentra referencias y temas relacionados.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Multitarea", "Úsala en paralelo junto a tus apuntes.", DexStorePreviewLayout.SPLIT),
      ),
    ),
    DexStoreItem(
      id = "store_squoosh",
      title = "Squoosh",
      developer = "Google Chrome Labs",
      description = "Comprime y convierte imágenes en local desde la web.",
      longDescription = "Reduce el peso de fotografías y recursos gráficos comparando antes y después en tiempo real. El procesamiento ocurre directamente en tu dispositivo.",
      url = "https://squoosh.app",
      category = "Utilidades",
      colorHex = 0xFFD97706,
      secondaryColorHex = 0xFFB45309,
      iconKey = "squoosh",
      highlights = listOf(
        "Comparación visual lado a lado antes y después.",
        "Convierte entre WebP, AVIF, PNG y JPEG.",
        "Tus imágenes se procesan sin subirlas a servidores.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Comparativa", "Deslizador antes y después con métricas de tamaño.", DexStorePreviewLayout.COMPARE),
        DexStoreScreenshot("Ajustes finos", "Control de calidad, paleta y resolución.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Vista rápida", "Arrastra cualquier imagen para optimizarla.", DexStorePreviewLayout.CANVAS),
      ),
    ),
    DexStoreItem(
      id = "store_regex101",
      title = "Regex101",
      developer = "Firas Dib",
      description = "Prueba y depura expresiones regulares con explicación.",
      longDescription = "Escribe y valida expresiones regulares en tiempo real con resaltado de coincidencias, grupos de captura y explicación paso a paso.",
      url = "https://regex101.com",
      category = "Desarrollo",
      colorHex = 0xFF0F766E,
      secondaryColorHex = 0xFF0D9488,
      iconKey = "regex101",
      highlights = listOf(
        "Resaltado en vivo de coincidencias y grupos.",
        "Explicación detallada de cada token.",
        "Soporte para PCRE, JavaScript, Python y Go.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Patrón en vivo", "Resaltado instantáneo sobre el texto de prueba.", DexStorePreviewLayout.CODE),
        DexStoreScreenshot("Desglose", "Lista clara de tokens y grupos capturados.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Referencia", "Guía rápida de sintaxis integrada.", DexStorePreviewLayout.DOCS),
      ),
    ),
    DexStoreItem(
      id = "store_desmos",
      title = "Desmos",
      developer = "Desmos Studio",
      description = "Calculadora gráfica interactiva para matemáticas.",
      longDescription = "Representa funciones, desigualdades, tablas de datos y deslizadores interactivos en un plano cartesiano de alta precisión.",
      url = "https://www.desmos.com/calculator?lang=es",
      category = "Utilidades",
      colorHex = 0xFF15803D,
      secondaryColorHex = 0xFF0D9488,
      iconKey = "desmos",
      highlights = listOf(
        "Gráficas en tiempo real con múltiples curvas.",
        "Deslizadores interactivos y tablas de valores.",
        "Muy cómoda en tablet horizontal para estudiar.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Plano cartesiano", "Curvas suaves y puntos de intersección claros.", DexStorePreviewLayout.GRAPH),
        DexStoreScreenshot("Expresiones", "Lista de ecuaciones y parámetros en paralelo.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Estudio", "Combínala con tus PDFs o Wikipedia.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_stackedit",
      title = "StackEdit",
      developer = "Benoit Schweblin",
      description = "Editor Markdown completo con vista previa en vivo.",
      longDescription = "Redacta documentación, artículos o notas técnicas en Markdown con desplazamiento sincronizado, fórmulas matemáticas y exportación rápida.",
      url = "https://stackedit.io/app",
      category = "Productividad",
      colorHex = 0xFFB91C1C,
      secondaryColorHex = 0xFFE11D48,
      iconKey = "stackedit",
      highlights = listOf(
        "Editor y vista previa sincronizados lado a lado.",
        "Soporte para diagramas Mermaid y LaTeX.",
        "Exporta fácilmente a Markdown, HTML o PDF.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Edición dividida", "Markdown a la izquierda y resultado en vivo.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Documentos", "Organiza notas y archivos por carpetas.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Lectura final", "Previsualización limpia antes de exportar.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
    DexStoreItem(
      id = "store_canva",
      title = "Canva",
      developer = "Canva",
      description = "Diseño web para presentaciones, imágenes y contenido visual.",
      longDescription = "Crea presentaciones, publicaciones, gráficos y otros diseños desde el navegador con plantillas y herramientas visuales.",
      url = "https://www.canva.com/",
      category = "Diseño",
      colorHex = 0xFF7C3AED,
      secondaryColorHex = 0xFFDB2777,
      iconKey = "canva",
      highlights = listOf(
        "Plantillas para presentaciones y contenido social.",
        "Editor visual accesible desde una ventana web.",
        "Útil con teclado, ratón o pantalla táctil.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Plantillas", "Explora formatos y diseños para distintos proyectos.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Edición visual", "Ajusta texto, imágenes y elementos del diseño.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Presentaciones", "Prepara diapositivas en un espacio de trabajo amplio.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_notion",
      title = "Notion",
      developer = "Notion Labs",
      description = "Espacio web para notas, documentos, proyectos y bases de conocimiento.",
      longDescription = "Organiza notas y documentos, registra proyectos y reúne información en un espacio de trabajo accesible desde el navegador.",
      url = "https://www.notion.so/",
      category = "Productividad",
      colorHex = 0xFF171717,
      secondaryColorHex = 0xFF525252,
      iconKey = "notion",
      highlights = listOf(
        "Reúne documentos, notas y proyectos.",
        "Organiza páginas y bases de conocimiento.",
        "Accede a tu espacio de trabajo desde DexBrowser.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Espacio de trabajo", "Páginas y recursos reunidos en un solo lugar.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Documentos", "Redacta y organiza notas para tus proyectos.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Proyectos", "Consulta listas y seguimiento desde una ventana web.", DexStorePreviewLayout.LIST),
      ),
    ),
    DexStoreItem(
      id = "store_figma",
      title = "Figma",
      developer = "Figma, Inc.",
      description = "Herramientas web para diseño de interfaces y colaboración visual.",
      longDescription = "Diseña interfaces, prototipos y recursos visuales en un espacio colaborativo que puedes abrir como aplicación web en DexBrowser.",
      url = "https://www.figma.com/",
      category = "Diseño",
      colorHex = 0xFF7C3AED,
      secondaryColorHex = 0xFFF97316,
      iconKey = "figma",
      highlights = listOf(
        "Diseño de interfaces y prototipos.",
        "Lienzo visual para colaborar en proyectos.",
        "Acceso a recursos y plantillas de la comunidad.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Lienzo de diseño", "Organiza pantallas, componentes y recursos.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Prototipos", "Conecta vistas para revisar flujos de interfaz.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Recursos", "Explora plantillas y materiales de la comunidad.", DexStorePreviewLayout.LIST),
      ),
    ),
    DexStoreItem(
      id = "store_google_docs",
      title = "Google Docs",
      developer = "Google",
      description = "Editor web para crear y editar documentos de texto.",
      longDescription = "Abre documentos, redacta contenido y colabora en línea con el editor de documentos de Google desde DexBrowser.",
      url = "https://docs.google.com/document/",
      category = "Productividad",
      colorHex = 0xFF2563EB,
      secondaryColorHex = 0xFF0EA5E9,
      iconKey = "google_docs",
      highlights = listOf(
        "Crea y edita documentos en el navegador.",
        "Colabora y comparte documentos en línea.",
        "Accede a tus archivos de Google Docs.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Documentos", "Abre y organiza documentos desde la web.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Edición", "Redacta y da formato a tus textos.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Colaboración", "Trabaja con documentos compartidos.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_microsoft_365",
      title = "Microsoft 365",
      developer = "Microsoft",
      description = "Espacio web para documentos, hojas de cálculo, presentaciones, correo y archivos.",
      longDescription = "Abre las versiones web de Word, Excel, PowerPoint, Outlook y OneDrive desde el portal de aplicaciones Microsoft 365 en DexBrowser.",
      url = "https://m365.cloud.microsoft/apps",
      category = "Productividad",
      colorHex = 0xFF2563EB,
      secondaryColorHex = 0xFF7FBA00,
      iconKey = "microsoft_365",
      highlights = listOf(
        "Usa Word, Excel y PowerPoint desde el navegador.",
        "Abre Outlook para correo, calendario y contactos.",
        "Guarda y comparte archivos con OneDrive.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Aplicaciones de Office", "Accede a las versiones web de las aplicaciones de Microsoft 365.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Documentos y hojas", "Trabaja con documentos y hojas de cálculo en línea.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Archivos en la nube", "Abre y organiza archivos desde OneDrive.", DexStorePreviewLayout.LIST),
      ),
    ),
    DexStoreItem(
      id = "store_slack",
      title = "Slack",
      developer = "Slack Technologies",
      description = "Comunicación de equipos mediante canales, colaboración y gestión de trabajo.",
      longDescription = "Reúne conversaciones, canales de equipo, reuniones, flujos de trabajo y tareas de proyecto en el espacio de trabajo de Slack.",
      url = "https://slack.com/",
      category = "Productividad",
      colorHex = 0xFF4A154B,
      secondaryColorHex = 0xFF36C5F0,
      iconKey = "slack",
      highlights = listOf(
        "Organiza conversaciones en canales de equipo.",
        "Da seguimiento a proyectos y tareas junto a las conversaciones.",
        "Conecta herramientas y automatiza flujos de trabajo.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Canales de equipo", "Organiza conversaciones por equipos y proyectos.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Proyectos y tareas", "Da seguimiento al trabajo desde un solo espacio.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Flujos de trabajo", "Conecta herramientas y automatiza tareas repetitivas.", DexStorePreviewLayout.SPLIT),
      ),
    ),
    DexStoreItem(
      id = "store_trello",
      title = "Trello",
      developer = "Atlassian",
      description = "Tableros de proyectos y tareas con bandeja de entrada y planificación.",
      longDescription = "Captura tareas en la bandeja de entrada, organiza el trabajo en tableros y programa tus prioridades con Planner.",
      url = "https://trello.com/home",
      category = "Productividad",
      colorHex = 0xFF0052CC,
      secondaryColorHex = 0xFF00C7E5,
      iconKey = "trello",
      highlights = listOf(
        "Guarda pendientes e ideas en una bandeja de entrada.",
        "Organiza proyectos con tableros, listas y tarjetas.",
        "Planifica tareas alrededor de tu calendario.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Tableros de proyectos", "Organiza tareas e ideas en tableros visuales.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Planificación", "Ordena prioridades y agenda tareas.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Bandeja de entrada", "Reúne pendientes para organizarlos después.", DexStorePreviewLayout.DOCS),
      ),
    ),
    DexStoreItem(
      id = "store_miro",
      title = "Miro",
      developer = "Miro",
      description = "Espacio visual compartido para planificación, diagramas y talleres.",
      longDescription = "Colabora en un lienzo compartido para investigar, planificar, crear diagramas y organizar talleres con tu equipo.",
      url = "https://miro.com/",
      category = "Diseño",
      colorHex = 0xFFFFD02F,
      secondaryColorHex = 0xFF1A1A1A,
      iconKey = "miro",
      highlights = listOf(
        "Colabora en un lienzo compartido.",
        "Crea diagramas, planes y tableros para talleres.",
        "Conecta flujos de trabajo con integraciones.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Lienzo compartido", "Piensa, planifica y crea con tu equipo.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Diagramas y planes", "Convierte ideas en flujos y planes visuales.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Talleres", "Reúne ideas y actividades en un espacio colaborativo.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_google_drive",
      title = "Google Drive",
      developer = "Google",
      description = "Almacenamiento en la nube para guardar, buscar, editar y compartir archivos.",
      longDescription = "Sube, organiza, busca y abre archivos desde la web. Comparte documentos con permisos y colabora con otras personas; los archivos compatibles pueden editarse con las apps de Google Workspace.",
      url = "https://drive.google.com/",
      category = "Productividad",
      colorHex = 0xFF1FA463,
      secondaryColorHex = 0xFF0F9D58,
      iconKey = "google_drive",
      highlights = listOf(
        "Sube y organiza archivos en la nube.",
        "Comparte archivos y ajusta permisos de acceso.",
        "Abre y busca documentos desde el navegador.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Archivos en Drive", "Organiza documentos y carpetas desde la web.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Compartir y colaborar", "Define permisos para compartir archivos con otras personas.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Búsqueda de archivos", "Encuentra documentos y recursos en tu unidad.", DexStorePreviewLayout.DOCS),
      ),
    ),
    DexStoreItem(
      id = "store_gmail",
      title = "Gmail",
      developer = "Google",
      description = "Correo web con búsqueda, organización y funciones asistidas por Gemini.",
      longDescription = "Administra mensajes y contactos desde Gmail en la web. Según la cuenta y el plan disponibles, usa Gemini, Smart Reply y Smart Compose para resumir o redactar con mayor rapidez.",
      url = "https://mail.google.com/",
      category = "Productividad",
      colorHex = 0xFFEA4335,
      secondaryColorHex = 0xFFFBBC04,
      iconKey = "gmail",
      highlights = listOf(
        "Organiza y busca mensajes en el correo web.",
        "Usa respuestas y redacción asistidas por IA según tu plan.",
        "Accede a Gmail desde una ventana dedicada.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Bandeja de Gmail", "Revisa mensajes y organiza conversaciones.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Redacción de correo", "Escribe y da formato a un mensaje desde la web.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Resumen de mensajes", "Consulta información de tus conversaciones.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
    DexStoreItem(
      id = "store_google_calendar",
      title = "Google Calendar",
      developer = "Google",
      description = "Calendario web para eventos, tareas y horarios compartidos.",
      longDescription = "Crea eventos y calendarios compartidos, programa citas y organiza tareas o bloques de concentración. Google Calendar también se integra con Google Meet.",
      url = "https://calendar.google.com/",
      category = "Productividad",
      colorHex = 0xFF4285F4,
      secondaryColorHex = 0xFF1A73E8,
      iconKey = "google_calendar",
      highlights = listOf(
        "Crea eventos y comparte calendarios.",
        "Programa citas y gestiona tareas.",
        "Integra reuniones de Google Meet y bloques de concentración.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Agenda del calendario", "Consulta eventos y horarios desde la web.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Calendarios compartidos", "Coordina horarios con otras personas.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Citas y reuniones", "Programa eventos y abre reuniones de Google Meet.", DexStorePreviewLayout.SPLIT),
      ),
    ),
    DexStoreItem(
      id = "store_google_sheets",
      title = "Google Sheets",
      developer = "Google",
      description = "Hojas de cálculo en línea para organizar datos y colaborar.",
      longDescription = "Crea y comparte hojas, importa archivos de Excel, trabaja con fórmulas, tablas dinámicas y gráficos, y conecta datos con Connected Sheets. Las funciones de Gemini dependen de la cuenta y el plan.",
      url = "https://sheets.google.com/",
      category = "Productividad",
      colorHex = 0xFF34A853,
      secondaryColorHex = 0xFF188038,
      iconKey = "google_sheets",
      highlights = listOf(
        "Usa fórmulas, tablas dinámicas y gráficos.",
        "Importa archivos de Excel y colabora en línea.",
        "Conecta datos y explora funciones de Gemini según tu plan.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Tabla de datos", "Organiza valores y resultados en una hoja.", DexStorePreviewLayout.GRAPH),
        DexStoreScreenshot("Fórmulas y edición", "Edita celdas y aplica fórmulas en línea.", DexStorePreviewLayout.EDITOR),
        DexStoreScreenshot("Hojas compartidas", "Trabaja con otras personas en los mismos datos.", DexStorePreviewLayout.LIST),
      ),
    ),
    DexStoreItem(
      id = "store_google_slides",
      title = "Google Slides",
      developer = "Google",
      description = "Editor web para crear y presentar diapositivas en equipo.",
      longDescription = "Crea presentaciones con plantillas, colabora en línea, importa archivos de PowerPoint o Canva y, donde esté disponible, trabaja sin conexión.",
      url = "https://slides.google.com/",
      category = "Productividad",
      colorHex = 0xFFFBBC04,
      secondaryColorHex = 0xFFF9AB00,
      iconKey = "google_slides",
      highlights = listOf(
        "Crea y presenta diapositivas en línea.",
        "Colabora con otras personas y usa plantillas.",
        "Importa archivos de PowerPoint o Canva.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Presentación visual", "Organiza diapositivas en un lienzo amplio.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Edición compartida", "Prepara una presentación junto a tu equipo.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Plantillas y diseño", "Ajusta texto e imágenes en tus diapositivas.", DexStorePreviewLayout.EDITOR),
      ),
    ),
    DexStoreItem(
      id = "store_google_keep",
      title = "Google Keep",
      developer = "Google",
      description = "Notas y listas web con recordatorios y contenido multimedia.",
      longDescription = "Guarda notas, listas, fotos, dibujos y grabaciones de audio; añade recordatorios y colabora con otras personas. Envía notas a Google Docs para seguir editándolas.",
      url = "https://keep.google.com/",
      category = "Productividad",
      colorHex = 0xFFFFC107,
      secondaryColorHex = 0xFFF9AB00,
      iconKey = "google_keep",
      highlights = listOf(
        "Guarda notas, listas, dibujos, fotos y audio.",
        "Añade recordatorios y comparte notas.",
        "Envía notas a Google Docs.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Notas y listas", "Reúne ideas y pendientes en tarjetas.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Contenido multimedia", "Añade dibujos, fotos y grabaciones a tus notas.", DexStorePreviewLayout.DOCS),
        DexStoreScreenshot("Recordatorios", "Organiza notas y tareas para consultarlas después.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_google_meet",
      title = "Google Meet",
      developer = "Google",
      description = "Reuniones de video en la web con códigos y subtítulos.",
      longDescription = "Inicia o únete a reuniones desde el navegador con un código. Google Meet se integra con Workspace e incluye subtítulos y herramientas interactivas; algunas funciones dependen de la cuenta y el plan.",
      url = "https://meet.google.com/",
      category = "Productividad",
      colorHex = 0xFF34A853,
      secondaryColorHex = 0xFF00897B,
      iconKey = "google_meet",
      highlights = listOf(
        "Inicia o únete con un código de reunión.",
        "Usa subtítulos y herramientas interactivas disponibles.",
        "Conecta reuniones con Google Workspace.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Reunión de Google Meet", "Abre una reunión desde el navegador.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Controles de reunión", "Consulta opciones interactivas durante una llamada.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Subtítulos", "Sigue el diálogo con subtítulos disponibles.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
    DexStoreItem(
      id = "store_google_photos",
      title = "Google Photos",
      developer = "Google",
      description = "Galería web para organizar, editar y compartir fotos y videos.",
      longDescription = "Administra copias de seguridad, encuentra y organiza contenido con búsqueda asistida, edita fotos y comparte álbumes. El almacenamiento disponible se comparte entre los servicios de Google y depende de la cuenta.",
      url = "https://photos.google.com/",
      category = "Utilidades",
      colorHex = 0xFFEA4335,
      secondaryColorHex = 0xFF4285F4,
      iconKey = "google_photos",
      highlights = listOf(
        "Administra copias de seguridad de fotos y videos.",
        "Busca, organiza y edita contenido.",
        "Comparte álbumes con otras personas.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Biblioteca de fotos", "Explora y organiza imágenes y videos.", DexStorePreviewLayout.CANVAS),
        DexStoreScreenshot("Álbumes compartidos", "Reúne recuerdos para compartirlos.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Edición de imágenes", "Ajusta tus fotos desde la web.", DexStorePreviewLayout.COMPARE),
      ),
    ),
    DexStoreItem(
      id = "store_dropbox",
      title = "Dropbox",
      developer = "Dropbox",
      description = "Almacenamiento en la nube y sincronización de archivos.",
      longDescription = "Accede a tus archivos desde distintos dispositivos, sincroniza cambios y comparte enlaces. Dropbox también ofrece herramientas de transferencia de archivos grandes y colaboración.",
      url = "https://www.dropbox.com/",
      category = "Productividad",
      colorHex = 0xFF0061FF,
      secondaryColorHex = 0xFF3984FF,
      iconKey = "dropbox",
      highlights = listOf(
        "Sincroniza archivos entre dispositivos.",
        "Comparte contenido mediante enlaces.",
        "Transfiere archivos grandes y colabora en línea.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Archivos sincronizados", "Accede a tus archivos desde el espacio web.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Compartir enlaces", "Envía archivos y carpetas a otras personas.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Transferencia de archivos", "Comparte contenido de gran tamaño en línea.", DexStorePreviewLayout.WORKSPACE),
      ),
    ),
    DexStoreItem(
      id = "store_zoom",
      title = "Zoom",
      developer = "Zoom Communications",
      description = "Reuniones de video con chat y herramientas de colaboración.",
      longDescription = "Únete a reuniones desde el portal de Zoom y usa chat, pizarras, documentos y notas. Los subtítulos y las funciones de IA pueden variar según el plan.",
      url = "https://zoom.us/",
      category = "Productividad",
      colorHex = 0xFF2D8CFF,
      secondaryColorHex = 0xFF0B5CFF,
      iconKey = "zoom",
      highlights = listOf(
        "Únete a reuniones de video desde la web.",
        "Usa chat, pizarras, documentos y notas.",
        "Funciones como IA y subtítulos dependen del plan.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Reuniones de Zoom", "Accede a reuniones desde el portal web.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Chat y pizarras", "Colabora con herramientas compartidas.", DexStorePreviewLayout.SPLIT),
        DexStoreScreenshot("Notas de reunión", "Consulta notas y subtítulos disponibles.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
    DexStoreItem(
      id = "store_spotify",
      title = "Spotify",
      developer = "Spotify",
      description = "Reproductor web de música, podcasts y audiolibros.",
      longDescription = "Busca y reproduce música, podcasts y audiolibros desde el Web Player. Explora tu biblioteca y recomendaciones; el contenido y las funciones disponibles pueden variar por región y cuenta.",
      url = "https://open.spotify.com/",
      category = "Entretenimiento",
      colorHex = 0xFF1DB954,
      secondaryColorHex = 0xFF169C46,
      iconKey = "spotify",
      highlights = listOf(
        "Busca música, podcasts y audiolibros.",
        "Accede a tu biblioteca y recomendaciones.",
        "Reproduce desde el Web Player.",
      ),
      screenshots = listOf(
        DexStoreScreenshot("Música y podcasts", "Explora contenido desde el reproductor web.", DexStorePreviewLayout.WORKSPACE),
        DexStoreScreenshot("Biblioteca de Spotify", "Consulta tu colección y recomendaciones.", DexStorePreviewLayout.LIST),
        DexStoreScreenshot("Audiolibros y más", "Busca contenido disponible para tu cuenta.", DexStorePreviewLayout.ARTICLE),
      ),
    ),
  )
}

enum class DesktopSnapMode {
  FLOATING,
  LEFT_HALF,
  RIGHT_HALF,
  MAXIMIZED,
}

data class DesktopWindowState(
  val id: String,
  val kind: DesktopWindowKind,
  val title: String,
  val tabId: String? = null,
  val webAppId: String? = null,
  val toolType: DesktopToolType? = null,
  val snapMode: DesktopSnapMode = DesktopSnapMode.FLOATING,
  val isMinimized: Boolean = false,
  val xFraction: Float = 0.04f,
  val yFraction: Float = 0.04f,
  val widthFraction: Float = 0.84f,
  val heightFraction: Float = 0.72f,
  val zOrder: Long = System.currentTimeMillis(),
  val desktopIndex: Int = 0,
) {
  companion object {
    const val MAX_VIRTUAL_DESKTOPS = 3
    const val MAX_OPEN_WINDOWS = 24
  }
}

data class FindInPageState(
  val isVisible: Boolean = false,
  val query: String = "",
  val currentMatch: Int = 0,
  val totalMatches: Int = 0,
)

data class QuickShortcut(
  val label: String,
  val url: String,
  val isBitwarden: Boolean = false,
  val isExtensions: Boolean = false,
)

enum class TabGroupColor(val label: String, val hex: Long) {
  INDIGO("Índigo", 0xFF4F5BD5),
  SAGE("Salvia", 0xFF2E7D6B),
  AMBER("Ámbar", 0xFFC5821A),
  CORAL("Coral", 0xFFC75252),
  CYAN("Cian", 0xFF1F7FA3),
  SLATE("Pizarra", 0xFF5D6A7E),
}

data class TabGroup(
  val id: String,
  val name: String,
  val colorIndex: Int = 0,
  val isCollapsed: Boolean = false,
) {
  fun color(): TabGroupColor = TabGroupColor.entries.getOrElse(colorIndex) { TabGroupColor.INDIGO }
}

data class FavoriteSite(
  val id: String,
  val title: String,
  val url: String,
  val isBitwarden: Boolean = false,
)

data class ClearDataOptions(
  val cache: Boolean = true,
  val cookiesAndLogins: Boolean = false,
  val history: Boolean = true,
  val recentSearches: Boolean = true,
  val downloads: Boolean = false,
)

enum class WebAppColor(val label: String, val hex: Long) {
  INDIGO("Índigo", 0xFF4F5BD5),
  TEAL("Turquesa", 0xFF00796B),
  CRIMSON("Carmesí", 0xFFC62828),
  AMBER("Ámbar", 0xFFC5821A),
  VIOLET("Violeta", 0xFF6D28D9),
  SLATE("Pizarra", 0xFF334155),
}

data class InstalledWebApp(
  val id: String,
  val title: String,
  val url: String,
  val colorHex: Long = WebAppColor.INDIGO.hex,
  val isFullscreen: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
