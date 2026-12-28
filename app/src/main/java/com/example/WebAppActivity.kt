package com.example

import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.BrowserSettings
import com.example.data.WebAppColor
import com.example.data.WebAppManager
import com.example.ui.theme.KomaTheme
import org.json.JSONObject
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.WebRequestError

private data class WebAppLaunchConfig(
  val id: String,
  val url: String,
  val title: String,
  val colorHex: Long,
  val isFullscreen: Boolean,
)

class WebAppActivity : ComponentActivity() {

  companion object {
    private const val TAG = "KomaWebAppActivity"
  }

  private val configState = mutableStateOf<WebAppLaunchConfig?>(null)
  private var activeSession: GeckoSession? = null
  private var attachedView: GeckoView? = null
  private var isSessionClosed = false

  override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(newBase)
    runCatching {
      applyOverrideConfiguration(AppLocaleManager.buildLocaleOverrideConfiguration(newBase))
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    runCatching { enableEdgeToEdge() }

    val resolved = resolveLaunchConfig(intent)
    configState.value = resolved
    applyTaskDescription(resolved)
    if (resolved?.isFullscreen == true) {
      applyFullscreen(true)
    }

    setContent {
      val container = (application as? KomaApplication)?.container
      val settingsState = remember(container) { container?.settingsRepository?.settingsFlow }
        ?.collectAsState(initial = null)
      val loadedSettings = settingsState?.value
      val settings = loadedSettings ?: BrowserSettings()

      KomaTheme(
        themeMode = settings.themeMode,
        dynamicColor = settings.dynamicColor,
        materialYouSeed = settings.materialYouSeed,
        amoledBlack = settings.amoledBlack,
        isPrivate = false,
      ) {
        val currentConfig = configState.value
        if (currentConfig == null || !WebAppManager.isSafeWebUrl(currentConfig.url)) {
          InvalidWebAppScreen(
            onOpenKoma = { openMainBrowser(currentConfig?.url) },
            onClose = { finish() },
          )
        } else {
          StandaloneWebAppScreen(
            config = currentConfig,
            settings = settings,
            settingsLoaded = loadedSettings != null,
            onAttachSession = { view, session ->
              attachedView = view
              activeSession = session
              isSessionClosed = false
            },
            onOpenInKoma = { liveUrl -> openMainBrowser(liveUrl) },
            onClose = { finish() },
            onUpdateTitle = { newTitle ->
              if (newTitle.isNotBlank()) {
                applyTaskDescription(currentConfig.copy(title = newTitle))
              }
            },
            onToggleFullscreen = { fs -> applyFullscreen(fs) },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val resolved = resolveLaunchConfig(intent)
    if (resolved != null) {
      configState.value = resolved
      applyTaskDescription(resolved)
      applyFullscreen(resolved.isFullscreen)
      if (WebAppManager.isSafeWebUrl(resolved.url)) {
        runCatching { activeSession?.loadUri(resolved.url) }
      }
    }
  }

  override fun onStart() {
    super.onStart()
    if (!isSessionClosed) {
      runCatching { activeSession?.setActive(true) }
    }
  }

  override fun onStop() {
    if (!isSessionClosed) {
      runCatching { activeSession?.setActive(false) }
    }
    super.onStop()
  }

  override fun onDestroy() {
    releaseGeckoResources()
    super.onDestroy()
  }

  private fun releaseGeckoResources() {
    runCatching {
      val view = attachedView
      val session = activeSession
      attachedView = null
      activeSession = null
      isSessionClosed = true
      if (view != null && session != null && view.session === session) {
        view.releaseSession()
      }
      session?.close()
    }.onFailure { err ->
      Log.w(TAG, "Error releasing Gecko resources: ${err.message}")
    }
  }

  private fun resolveLaunchConfig(intent: Intent?): WebAppLaunchConfig? {
    if (intent == null) return null
    val data = intent.data
    val container = (application as? KomaApplication)?.container

    val idFromIntent = intent.getStringExtra(WebAppManager.EXTRA_WEB_APP_ID)
      ?.takeIf { it.isNotBlank() }
      ?: data?.takeIf { it.scheme == "komaapp" }?.getQueryParameter("id").orEmpty()

    val storedApp = if (idFromIntent.isNotBlank()) {
      runCatching { container?.workspaceStore?.findWebAppById(idFromIntent) }.getOrNull()
    } else null

    val rawUrl = intent.getStringExtra(WebAppManager.EXTRA_WEB_APP_URL)
      ?.takeIf { it.isNotBlank() }
      ?: data?.let { uri ->
        when (uri.scheme?.lowercase()) {
          "komaapp" -> uri.getQueryParameter("url")
          "http", "https" -> uri.toString()
          else -> null
        }
      }
      ?: storedApp?.url
      ?: ""

    val normalizedUrl = WebAppManager.normalizeAppUrl(rawUrl)
    if (!WebAppManager.isSafeWebUrl(normalizedUrl)) return null

    val title = intent.getStringExtra(WebAppManager.EXTRA_WEB_APP_TITLE)
      ?.takeIf { it.isNotBlank() }
      ?: data?.takeIf { it.scheme == "komaapp" }?.getQueryParameter("title")?.takeIf { it.isNotBlank() }
      ?: storedApp?.title
      ?: runCatching { Uri.parse(normalizedUrl).host?.removePrefix("www.") }.getOrNull()
      ?: "Web App"

    val colorHex = when {
      intent.hasExtra(WebAppManager.EXTRA_WEB_APP_COLOR) ->
        intent.getLongExtra(WebAppManager.EXTRA_WEB_APP_COLOR, WebAppColor.INDIGO.hex)
      data?.scheme == "komaapp" ->
        data.getQueryParameter("color")?.toLongOrNull() ?: storedApp?.colorHex ?: WebAppColor.INDIGO.hex
      else -> storedApp?.colorHex ?: WebAppColor.INDIGO.hex
    }

    val isFullscreen = when {
      intent.hasExtra(WebAppManager.EXTRA_WEB_APP_FULLSCREEN) ->
        intent.getBooleanExtra(WebAppManager.EXTRA_WEB_APP_FULLSCREEN, false)
      data?.scheme == "komaapp" ->
        data.getQueryParameter("fullscreen") == "1" || storedApp?.isFullscreen == true
      else -> storedApp?.isFullscreen == true
    }

    return WebAppLaunchConfig(
      id = idFromIntent.ifBlank { normalizedUrl.hashCode().toString() },
      url = normalizedUrl,
      title = title,
      colorHex = colorHex,
      isFullscreen = isFullscreen,
    )
  }

  private fun applyTaskDescription(config: WebAppLaunchConfig?) {
    if (config == null) return
    runCatching {
      val color = (config.colorHex or 0xFF000000L).toInt()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        setTaskDescription(
          ActivityManager.TaskDescription.Builder()
            .setLabel(config.title)
            .setPrimaryColor(color)
            .build(),
        )
      } else {
        @Suppress("DEPRECATION")
        setTaskDescription(ActivityManager.TaskDescription(config.title, null, color))
      }
    }
  }

  private fun applyFullscreen(enabled: Boolean) {
    runCatching {
      val controller = WindowCompat.getInsetsController(window, window.decorView)
      if (enabled) {
        controller.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  private fun openMainBrowser(url: String?) {
    runCatching {
      val intent = if (!url.isNullOrBlank() && WebAppManager.isSafeWebUrl(url)) {
        Intent(Intent.ACTION_VIEW, Uri.parse(url))
      } else {
        Intent(Intent.ACTION_MAIN)
      }.apply {
        component = ComponentName(this@WebAppActivity, MainActivity::class.java)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
      }
      startActivity(intent)
      finish()
    }
  }

  @Composable
  private fun StandaloneWebAppScreen(
    config: WebAppLaunchConfig,
    settings: BrowserSettings,
    settingsLoaded: Boolean,
    onAttachSession: (GeckoView, GeckoSession) -> Unit,
    onOpenInKoma: (String) -> Unit,
    onClose: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
  ) {
    val context = LocalContext.current
    val container = (application as? KomaApplication)?.container
    val colorScheme = MaterialTheme.colorScheme

    var pageTitle by remember(config.id) { mutableStateOf(config.title) }
    var currentUrl by remember(config.id) { mutableStateOf(config.url) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var initError by remember { mutableStateOf<String?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var inWebFullscreen by remember { mutableStateOf(false) }
    var sessionHolder by remember { mutableStateOf<GeckoSession?>(null) }

    // Web apps run clean without URL, reload, or back bars; system Back still navigates inside the app.
    val showTopBar = false
    val animatedProgress by animateFloatAsState(
      targetValue = (progress / 100f).coerceIn(0f, 1f),
      animationSpec = spring(stiffness = 380f),
      label = "webapp_progress",
    )

    val latestSettings by rememberUpdatedState(settings)

    DisposableEffect(config.id) {
      val geckoEngine = container?.geckoEngine
      if (geckoEngine == null) {
        initError = "No se pudo iniciar el motor de navegación."
        return@DisposableEffect onDispose {}
      }

      var createdSession: GeckoSession? = null
      runCatching {
        if (settingsLoaded) {
          runCatching { geckoEngine.applySettings(settings) }
        }
        val rt = geckoEngine.runtime
        val sessionSettings = GeckoSessionSettings.Builder()
          .usePrivateMode(false)
          .useTrackingProtection(true)
          .allowJavascript(settings.javaScriptEnabled)
          .displayMode(GeckoSessionSettings.DISPLAY_MODE_STANDALONE)
          .build()

        val session = GeckoSession(sessionSettings)
        createdSession = session

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
          override fun onPageStart(s: GeckoSession, url: String) {
            isLoading = true
            loadError = null
          }

          override fun onProgressChange(s: GeckoSession, value: Int) {
            progress = value
            isLoading = value in 1..99
          }

          override fun onPageStop(s: GeckoSession, success: Boolean) {
            isLoading = false
            progress = if (success) 100 else 0
          }
        }

        fun evaluateWebAppExternal(uri: String, isUserGesture: Boolean): AllowOrDeny {
          val decision = com.example.engine.ExternalAppGuard.evaluateNavigation(
            targetUrl = uri,
            sourceUrl = currentUrl,
            isUserGesture = isUserGesture,
            tabDesktopMode = true,
            settings = latestSettings,
            siteRule = null,
          )
          return when (decision) {
            com.example.engine.ExternalAppGuard.InterceptDecision.AllowInBrowser -> AllowOrDeny.ALLOW
            is com.example.engine.ExternalAppGuard.InterceptDecision.BlockSilently -> {
              Toast.makeText(context, com.example.ui.localizeTextForContext(context, decision.reasonMessage), Toast.LENGTH_SHORT).show()
              AllowOrDeny.DENY
            }
            is com.example.engine.ExternalAppGuard.InterceptDecision.LaunchExternal -> {
              launchExternalUri(context, decision.url)
              AllowOrDeny.DENY
            }
            is com.example.engine.ExternalAppGuard.InterceptDecision.AskUser -> {
              if (latestSettings.desktopModeEnabled && latestSettings.blockExternalAppsInDesktopMode) {
                Toast.makeText(context, com.example.ui.localizeTextForContext(context, "Redirección a app externa bloqueada en modo escritorio"), Toast.LENGTH_SHORT).show()
              } else {
                launchExternalUri(context, decision.url)
              }
              AllowOrDeny.DENY
            }
          }
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
          override fun onLocationChange(
            s: GeckoSession,
            url: String?,
            perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
            hasUserGesture: Boolean,
          ) {
            if (!url.isNullOrBlank() && url != "about:blank") {
              currentUrl = url
            }
          }

          override fun onCanGoBack(s: GeckoSession, value: Boolean) {
            canGoBack = value
          }

          override fun onNewSession(s: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
            if (com.example.engine.ExternalAppGuard.isExternalAppTarget(uri)) {
              evaluateWebAppExternal(uri, isUserGesture = true)
            } else if (WebAppManager.isSafeWebUrl(uri)) {
              runCatching { s.loadUri(uri) }
            }
            return null
          }

          override fun onLoadRequest(
            s: GeckoSession,
            request: GeckoSession.NavigationDelegate.LoadRequest,
          ): GeckoResult<AllowOrDeny>? {
            return GeckoResult.fromValue(evaluateWebAppExternal(request.uri, request.hasUserGesture))
          }

          override fun onLoadError(
            s: GeckoSession,
            uri: String?,
            error: WebRequestError,
          ): GeckoResult<String>? {
            loadError = "No se pudo cargar esta página (${error.code})."
            isLoading = false
            return null
          }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
          override fun onTitleChange(s: GeckoSession, title: String?) {
            val clean = title?.trim().orEmpty()
            if (clean.isNotBlank()) {
              pageTitle = clean
              onUpdateTitle(clean)
            }
          }

          override fun onFullScreen(s: GeckoSession, fullScreen: Boolean) {
            inWebFullscreen = fullScreen
            onToggleFullscreen(fullScreen || config.isFullscreen)
          }

          override fun onCrash(s: GeckoSession) {
            loadError = "La pestaña web se reinició por un fallo inesperado."
            isLoading = false
          }

          override fun onKill(s: GeckoSession) {
            loadError = "El sistema cerró temporalmente esta página para liberar memoria."
            isLoading = false
          }
        }

        session.open(rt)
        runCatching { geckoEngine.inspectorBridge.attachToSession(session) }
        runCatching { geckoEngine.attachExtensionsToSession(session) }
        session.setActive(true)
        session.loadUri(config.url)
        sessionHolder = session
      }.onFailure { err ->
        Log.e(TAG, "Failed creating standalone GeckoSession", err)
        initError = err.message ?: "Error al iniciar la aplicación web."
        runCatching { createdSession?.close() }
      }

      onDispose {
        createdSession?.let { s ->
          runCatching { geckoEngine.inspectorBridge.onSessionClosed(s) }
          runCatching { geckoEngine.onSessionClosed(s) }
        }
      }
    }

    // Sync default zoom and forced Material You once real settings load
    LaunchedEffect(sessionHolder, settingsLoaded, settings.defaultZoomPercent) {
      val s = sessionHolder ?: return@LaunchedEffect
      if (!settingsLoaded) return@LaunchedEffect
      runCatching {
        container?.geckoEngine?.inspectorBridge?.setSessionZoom(s, settings.defaultZoomPercent)
      }
    }

    LaunchedEffect(config.url, config.title) {
      currentUrl = config.url
      pageTitle = config.title
      loadError = null
    }

    LaunchedEffect(
      sessionHolder,
      settingsLoaded,
      settings.experimentalMaterialYouWeb,
      settings.webThemeIntensity,
      colorScheme,
    ) {
      val s = sessionHolder ?: return@LaunchedEffect
      if (!settingsLoaded) return@LaunchedEffect
      val paletteJson = JSONObject()
        .put("intensity", settings.webThemeIntensity.wireValue)
        .put("isDark", colorScheme.surface.luminance() < 0.5f)
        .put("surface", colorScheme.surface.toHexCss())
        .put("surfaceDim", colorScheme.surfaceDim.toHexCss())
        .put("surfaceBright", colorScheme.surfaceBright.toHexCss())
        .put("surfaceContainerLowest", colorScheme.surfaceContainerLowest.toHexCss())
        .put("surfaceContainerLow", colorScheme.surfaceContainerLow.toHexCss())
        .put("surfaceContainer", colorScheme.surfaceContainer.toHexCss())
        .put("surfaceContainerHigh", colorScheme.surfaceContainerHigh.toHexCss())
        .put("surfaceContainerHighest", colorScheme.surfaceContainerHighest.toHexCss())
        .put("onSurface", colorScheme.onSurface.toHexCss())
        .put("onSurfaceVariant", colorScheme.onSurfaceVariant.toHexCss())
        .put("primary", colorScheme.primary.toHexCss())
        .put("onPrimary", colorScheme.onPrimary.toHexCss())
        .put("primaryContainer", colorScheme.primaryContainer.toHexCss())
        .put("onPrimaryContainer", colorScheme.onPrimaryContainer.toHexCss())
        .put("secondary", colorScheme.secondary.toHexCss())
        .put("onSecondary", colorScheme.onSecondary.toHexCss())
        .put("secondaryContainer", colorScheme.secondaryContainer.toHexCss())
        .put("onSecondaryContainer", colorScheme.onSecondaryContainer.toHexCss())
        .put("tertiary", colorScheme.tertiary.toHexCss())
        .put("onTertiary", colorScheme.onTertiary.toHexCss())
        .put("tertiaryContainer", colorScheme.tertiaryContainer.toHexCss())
        .put("onTertiaryContainer", colorScheme.onTertiaryContainer.toHexCss())
        .put("outline", colorScheme.outline.toHexCss())
        .put("outlineVariant", colorScheme.outlineVariant.toHexCss())
        .put("error", colorScheme.error.toHexCss())
        .put("errorContainer", colorScheme.errorContainer.toHexCss())
        .put("onErrorContainer", colorScheme.onErrorContainer.toHexCss())
      runCatching {
        container?.geckoEngine?.inspectorBridge?.setMaterialYouTheme(
          settings.experimentalMaterialYouWeb,
          paletteJson,
        )
        container?.geckoEngine?.inspectorBridge?.applyStoredMaterialYou(s)
      }
    }

    BackHandler {
      val s = sessionHolder
      if (canGoBack && s != null) {
        runCatching { s.goBack() }
      } else {
        onClose()
      }
    }

    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
          visible = showTopBar,
          enter = fadeIn() + slideInVertically { -it },
          exit = fadeOut() + slideOutVertically { -it },
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = {
                    val s = sessionHolder
                    if (canGoBack && s != null) runCatching { s.goBack() } else onClose()
                  },
                ) {
                  Icon(
                    imageVector = if (canGoBack) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Close,
                    contentDescription = com.example.ui.localizedUiText(if (canGoBack) "Atrás" else "Cerrar"),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = runCatching { Uri.parse(currentUrl).host?.removePrefix("www.") }
                      .getOrNull()
                      .orEmpty()
                      .ifBlank { currentUrl },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(onClick = {
                  loadError = null
                  runCatching { sessionHolder?.reload() }
                }) {
                  Icon(Icons.Filled.Refresh, contentDescription = com.example.ui.localizedUiText("Recargar"))
                }
                Box {
                  IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = com.example.ui.localizedUiText("Más opciones"))
                  }
                  DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                  ) {
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Abrir en DexBrowser")) },
                      leadingIcon = { Icon(Icons.Filled.OpenInBrowser, contentDescription = null) },
                      onClick = {
                        menuExpanded = false
                        onOpenInKoma(currentUrl)
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Copiar enlace")) },
                      leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                      onClick = {
                        menuExpanded = false
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("url", currentUrl))
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Compartir")) },
                      leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                      onClick = {
                        menuExpanded = false
                        runCatching {
                          val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, pageTitle)
                            putExtra(Intent.EXTRA_TEXT, currentUrl)
                          }
                          startActivity(Intent.createChooser(share, com.example.ui.localizeTextForContext(context, "Compartir")))
                        }
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(com.example.ui.localizedUiText("Cerrar app")) },
                      leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null) },
                      onClick = {
                        menuExpanded = false
                        onClose()
                      },
                    )
                  }
                }
              }
              AnimatedVisibility(
                visible = isLoading && progress in 1..99,
                enter = fadeIn(),
                exit = fadeOut(),
              ) {
                LinearProgressIndicator(
                  progress = { animatedProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                )
              }
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(
              if (!config.isFullscreen && !inWebFullscreen) {
                Modifier
                  .windowInsetsPadding(WindowInsets.statusBars)
                  .navigationBarsPadding()
              } else {
                Modifier
              },
            ),
        ) {
          androidx.compose.animation.AnimatedVisibility(
            visible = isLoading && progress in 1..99,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
          ) {
            LinearProgressIndicator(
              progress = { animatedProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            )
          }
          val active = sessionHolder
          val fatalError = initError
          when {
            fatalError != null -> {
              WebAppErrorOverlay(
                title = "No se pudo abrir ${config.title}",
                message = fatalError,
                onRetry = { recreate() },
                onOpenKoma = { onOpenInKoma(currentUrl) },
              )
            }
            active != null -> {
              AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                  FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                      ViewGroup.LayoutParams.MATCH_PARENT,
                      ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    val gv = GeckoView(ctx).apply {
                      id = View.generateViewId()
                      layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                      )
                    }
                    addView(gv)
                    runCatching {
                      if (gv.session !== active) {
                        gv.setSession(active)
                      }
                      onAttachSession(gv, active)
                    }.onFailure { err ->
                      Log.e(TAG, "GeckoView setSession failed", err)
                      initError = "Error al conectar la vista web."
                    }
                  }
                },
                update = { wrapper ->
                  val gv = (0 until wrapper.childCount)
                    .mapNotNull { wrapper.getChildAt(it) as? GeckoView }
                    .firstOrNull()
                  if (gv != null && gv.session !== active) {
                    runCatching {
                      gv.setSession(active)
                      onAttachSession(gv, active)
                    }
                  }
                },
              )
            }
          }

          androidx.compose.animation.AnimatedVisibility(
            visible = loadError != null && fatalError == null,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            WebAppErrorOverlay(
              title = "Sin conexión o error de carga",
              message = loadError.orEmpty(),
              onRetry = {
                loadError = null
                runCatching { sessionHolder?.loadUri(currentUrl) }
              },
              onOpenKoma = { onOpenInKoma(currentUrl) },
            )
          }

          androidx.compose.animation.AnimatedVisibility(
            visible = !showTopBar && isLoading && progress in 1..99,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
          ) {
            LinearProgressIndicator(
              progress = { animatedProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp),
            )
          }
        }
      }
    }
  }

  private fun launchExternalUri(context: Context, uri: String) {
    if (!com.example.engine.ExternalAppGuard.launchExternalUri(context, uri)) {
      Log.w(TAG, "Blocked or unhandled external URI: $uri")
    }
  }
}

@Composable
private fun WebAppErrorOverlay(
  title: String,
  message: String,
  onRetry: () -> Unit,
  onOpenKoma: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(32.dp),
          )
        }
      }
      Spacer(Modifier.height(16.dp))
      Text(
        text = com.example.ui.localizedUiText(title),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        text = com.example.ui.localizedUiText(message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(22.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = onOpenKoma) {
          Text(com.example.ui.localizedUiText("Abrir en DexBrowser"))
        }
        Button(onClick = onRetry) {
          Text(com.example.ui.localizedUiText("Reintentar"))
        }
      }
    }
  }
}

@Composable
private fun InvalidWebAppScreen(
  onOpenKoma: () -> Unit,
  onClose: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        Icons.Filled.ErrorOutline,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(48.dp),
      )
      Spacer(Modifier.height(14.dp))
      Text(com.example.ui.localizedUiText("Enlace no válido"), style = MaterialTheme.typography.titleLarge)
      Spacer(Modifier.height(6.dp))
      Text(
        text = com.example.ui.localizedUiText("No se encontró una dirección web válida para esta app."),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(20.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = onClose) { Text(com.example.ui.localizedUiText("Cerrar")) }
        Button(onClick = onOpenKoma) { Text(com.example.ui.localizedUiText("Abrir DexBrowser")) }
      }
    }
  }
}

private fun Color.toHexCss(): String {
  val r = (red * 255f).toInt().coerceIn(0, 255)
  val g = (green * 255f).toInt().coerceIn(0, 255)
  val b = (blue * 255f).toInt().coerceIn(0, 255)
  return String.format("#%02X%02X%02X", r, g, b)
}
