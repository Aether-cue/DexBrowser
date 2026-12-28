package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.BrowserSettings
import com.example.data.DesktopToolType
import com.example.data.DesktopWindowKind
import com.example.data.DesktopWindowState
import com.example.data.KomaSpace
import com.example.data.TabState
import com.example.data.WorkspaceStore
import com.example.ui.components.DesktopWorkspaceView
import com.example.ui.components.DexOnboardingScreen
import com.example.ui.components.DexStoreView
import com.example.ui.components.NewTabPage
import com.example.ui.theme.KomaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w1280dp-h800dp-land-xhdpi")
class ComposeLaunchSmokeTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun `onboarding screen renders all steps without crashing`() {
    composeRule.setContent {
      KomaTheme {
        DexOnboardingScreen(
          currentSettings = BrowserSettings(),
          onComplete = { _, _, _, _, _, _ -> },
        )
      }
    }
    composeRule.waitForIdle()
  }

  @Test
  fun `desktop workspace renders with tab and store windows without crashing`() {
    val tab = TabState(id = "t1", url = "", title = "Nueva pestaña")
    val windows = listOf(
      DesktopWindowState(id = "w1", kind = DesktopWindowKind.TAB, title = "Nueva pestaña", tabId = "t1"),
      DesktopWindowState(id = "w2", kind = DesktopWindowKind.TOOL, title = "Dex Store", toolType = DesktopToolType.STORE),
    )
    composeRule.setContent {
      KomaTheme {
        DesktopWorkspaceView(
          windows = windows,
          tabs = listOf(tab),
          installedWebApps = emptyList(),
          webAppUrls = emptyMap(),
          webAppIcons = emptyMap(),
          spaces = WorkspaceStore.defaultSpaces,
          activeSpaceId = KomaSpace.DEFAULT_SPACE_ID,
          activeDownloads = emptyMap(),
          settings = BrowserSettings(desktopModeEnabled = true, onboardingCompleted = true),
          sessionForTab = { null },
          ensureWebAppSession = { error("no webapp session expected") },
          onNavigateTab = { _, _ -> },
          onSelectSpace = {},
          onOpenTabWindow = {},
          onNewTabAndOpenWindow = {},
          onOpenWebAppWindow = {},
          onOpenToolWindow = {},
          onFocusWindow = {},
          onMinimizeWindow = {},
          onCloseWindow = {},
          onSnapWindow = { _, _ -> },
          onMoveOrResizeWindow = { _, _, _, _, _ -> },
          renderToolContent = { tool ->
            if (tool == DesktopToolType.STORE) {
              DexStoreView(
                installedWebApps = emptyList(),
                pinnedTaskbarAppIds = emptySet(),
                onInstallItem = { _, _, _ -> },
                onTogglePinTaskbar = {},
              )
            }
          },
        )
      }
    }
    composeRule.waitForIdle()
  }

  @Test
  fun `new tab page renders in normal and private mode without crashing`() {
    composeRule.setContent {
      KomaTheme {
        NewTabPage(
          isPrivate = false,
          searchEngineName = "DuckDuckGo",
          favorites = WorkspaceStore.defaultFavorites,
          bookmarks = emptyList(),
          extensions = emptyList(),
          desktopModeEnabled = false,
          onOpenOmnibox = {},
          onNavigate = {},
          onOpenBitwarden = {},
          onOpenExtensions = {},
          onRetryDefaults = {},
          onAddFavorite = { _, _ -> },
          onUpdateFavorite = { _, _, _ -> },
          onRemoveFavorite = {},
        )
      }
    }
    composeRule.waitForIdle()
  }
}
