# DexBrowser Architecture & File Map

Quick classification guide so future edits jump straight to the right module.

## Entrypoints & Lifecycle (`com.example`)
- `KomaApplication.kt` — Installs `CrashReporter` first, then builds `AppContainer` (database, repositories, GeckoEngine).
- `MainActivity.kt` — Activity shell, locale override (`applyOverrideConfiguration`), PiP, launcher icon sync on stop/destroy, `CrashRecoveryScreen` gate before ViewModel init, and root overlay orchestration.
- `WebAppActivity.kt` — Standalone pinned Web App activity using its own GeckoView host.
- `AppLocaleManager.kt` — Auto EN/ES locale resolution and safe `Configuration` override builder.

## Diagnostics (`com.example.diagnostics`)
- `CrashReporter.kt` — Captures uncaught exceptions into `filesDir/last_crash.txt` (device, SDK, version, thread, stack trace) and exposes read/clear helpers for `CrashRecoveryScreen`.

## Data & Persistence (`com.example.data`)
- `BrowserDatabase.kt` — Room database (`KomaDatabase`, v2, destructive fallback on schema mismatch/downgrade), DAOs, and `BrowserLocalRepository`.
- `BrowserSettingsRepository.kt` — DataStore Preferences repository (`koma_settings`) with `IOException` fallback to `emptyPreferences()`.
- `BrowserModels.kt` — Core models, enums, catalog definitions, and UI state types.
- `WorkspaceStore.kt` — Spaces, favorites, tab groups, site rules, installed web apps, desktop shortcut positions.
- `DesktopWindowCoordinator.kt` — Window z-order, virtual desktops, snap states, focus/minimize/close transitions.
- `LocalBackupManager.kt` — JSON backup export/import + internal auto-backup snapshot.
- `WebAppManager.kt` — Web App icon generation, caching, and remote logo fetching.
- `LocalStorageDocumentsProvider.kt` — SAF documents provider for local files.

## Browser Engine (`com.example.engine`)
- `GeckoEngineManager.kt` — Singleton `GeckoRuntime`, session creation, WebExtensions install/management, popup/action handling.
- `KomaInspectorBridge.kt` — Native messaging bridge for `assets/koma_inspector/` (DOM/CSS/console/network/storage/Material You web).
- `ExternalAppGuard.kt` — External app / deep link policy engine (including Dex mode blocking).
- `DownloadController.kt` — Concurrent download manager wired to Room.
- `AppIconManager.kt` — Automatic launcher icon pairing: Monitor Dex (`LauncherOrbit`) for Dex mode, Planeta Orbital (`LauncherCompass`) for normal mode.
- `AmoCatalogClient.kt`, `PageTranslator.kt`, `UrlUtils.kt` — AMO lookup, page translation, URL normalization.

## UI State & Localization (`com.example.ui`)
- `BrowserViewModel.kt` — Central state holder for tabs, Gecko sessions, delegates, downloads, extensions, desktop windows, and persistence flows (all flows guarded with `.catch`).
- `AppUiLocalization.kt`, `EnglishUiTranslations.kt`, `EnglishUiTranslationLookup.kt` — Runtime ES/EN UI string localization.

## UI Components (`com.example.ui.components`)
- **Shell & Recovery**: `BrowserMainLayout.kt` (extracted from `MainActivity`), `CrashRecoveryDialog.kt` (`CrashRecoveryScreen`), `BrowserHostView.kt`, `ToolbarChrome.kt`, `NewTabPage.kt`, `DexOnboardingScreen.kt`.
- **Dex Desktop**: `DesktopWorkspaceView.kt` (canvas, windows, taskbar, start menu), `DesktopWindowChrome.kt` (`DesktopTabWindowBody`, `DesktopTitleButton`), `DesktopShortcuts.kt` (`DraggableDesktopShortcutHost`, shortcut tiles), `DexWallpaperBackground.kt`.
- **Dex Store & Files**: `DexStoreView.kt`, `DexStoreExtensionsSection.kt`, `DexStorePreviews.kt`, `DexFilesView.kt`, `InAppFilePickerSheet.kt`.
- **Extensions & Inspector**: `ExtensionsScreen.kt`, `ExtensionsFloatingMenu.kt`, `ExtensionPopupSheet.kt`, `InspectorPanel.kt`, `InspectorElementEditor.kt`, `InspectorSubTabs.kt`.
- **Tabs, Library & Settings**: `TabsSwitcherScreen.kt`, `TabGroupsComponents.kt`, `QuickAccessTabsView.kt`, `LibraryScreens.kt`, `SettingsScreen.kt`, `SettingsSectionsExtra.kt`, `SiteSettingsDialogs.kt`, `ThemeStudioDialog.kt`, `BrowserMenuSheet.kt`, `WebAppDialogs.kt`, `AppIconPickerComponents.kt`.

## Assets & Tests
- `app/src/main/assets/koma_inspector/` — Built-in WebExtension (`manifest.json` excludes `moz-extension://*/*`).
- `app/src/test/java/com/example/` — Robolectric/JVM tests (`StartupRegressionTest`, `ComposeLaunchSmokeTest`, `CrashReporterTest`).
