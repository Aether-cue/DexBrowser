# Auditoría Técnica — DexBrowser

**Fecha de actualización:** 2026-12-26  
**Stack:** AGP 9.1.1 · Kotlin 2.4.21 · compileSdk/targetSdk 37 · minSdk 24 · GeckoView `144.0.20251009125714` · Compose BOM `2026.06.01` · Room `2.7.0`.

## Estado de hallazgos P0 / P1 (Seguridad y Privacidad)

| # | Hallazgo | Archivo | Estado |
|---|----------|---------|--------|
| S1 | Auto-aprobación silenciosa en `onUpdatePrompt` + `.take(4)` en orígenes de permisos | `engine/GeckoEngineManager.kt` | **Corregido** (prompt real + lista completa de orígenes) |
| S2 | Guard de `intent://` incompleto (sin restringir `ACTION_VIEW`, sin limpiar `clipData`/flags, lanzaba intents sin resolver o al propio paquete) | `engine/ExternalAppGuard.kt` | **Corregido** |
| S3 | `WebAppActivity.launchExternalUri` sin sanitizar `intent://` ni respetar guard | `WebAppActivity.kt` | **Corregido** (delega a `ExternalAppGuard.launchExternalUri`) |
| S4 | `UrlUtils.resolveInput` degradaba dominios como `10.ejemplo.com` a `http://` | `engine/UrlUtils.kt` | **Corregido** (regex estricto de IPv4 privada) |
| S5 | `applySettings` no actualizaba `cookieBehaviorPrivateMode` | `engine/GeckoEngineManager.kt` | **Corregido** |
| S6 | `runExitMaintenance()` se ejecutaba en cada `onStop()` (ej. al abrir selector SAF o cambiar de app) | `MainActivity.kt` | **Corregido** (solo al `isFinishing` en `onDestroy`) |
| S7 | `__koma_m3_state` guardado en `window.sessionStorage` compartido con la web | `assets/koma_inspector/content.js` | **Pendiente** (migrar a `browser.storage` / mensaje al `background.js`) |
| S8 | `eval_js` en mundo aislado privilegiado + `edit_html` sin sanitizar + `clear_storage_key` sin `encodeURIComponent` | `assets/koma_inspector/content.js` | **Pendiente** |
| S9 | Content script activo en páginas `moz-extension://` (incluida Bitwarden) | `assets/koma_inspector/manifest.json` | **Pendiente** (excluir `moz-extension://*/*`) |
| S10 | `WebAppActivity` exportada en `AndroidManifest.xml` permite lanzamiento externo con `fullscreen=true` | `AndroidManifest.xml` | **Pendiente** (evaluar `exported="false"` cuando se reactive PWA; actualmente oculta del flujo principal) |
| S11 | `openPopupSession` y `openUrlCallback(..., false)` no propagan `isPrivate` | `engine/GeckoEngineManager.kt` | **Pendiente** (ver `NEXT_STEPS.md`) |
| S12 | Descargas privadas guardadas en BD y `MediaStore.Downloads` | `engine/DownloadController.kt` | **Pendiente** |
| S13 | `LocalBackupManager` guarda backup JSON en texto plano en `Downloads/Koma/` + `allowBackup="true"` | `data/LocalBackupManager.kt`, `res/xml/*` | **Pendiente** |
| S14 | `PageTranslator.kt` usa endpoint GET no oficial sin codificar `targetLang` | `engine/PageTranslator.kt` | **Pendiente** (codificar `targetLang` + plan de migración) |

## Estado de bugs funcionales, datos y fugas

| # | Severidad | Hallazgo | Archivo | Estado |
|---|-----------|----------|---------|--------|
| B1 | Alta | `BookmarkHtmlSerializer.parseFromHtml` devoraba `<DL>...</DL>` + doble unescape de `&amp;` | `data/BookmarkHtmlSerializer.kt` | **Corregido + test unitario** |
| B2 | Alta | `siteRules` buscaba la clave ya normalizada en `JSONObject` | `data/WorkspaceStore.kt`, `data/LocalBackupManager.kt` | **Corregido** |
| B3 | Alta | Lambdas en `geckoEngine` e `inspectorBridge` no se limpiaban en `onCleared()` + `faviconCache` sin límite | `ui/BrowserViewModel.kt` | **Corregido** (`clearCallbacks()` + `LruCache(64)`) |
| B4 | Alta | `DesktopWorkspaceView` sin `key(win.id)` y `ensureWebAppSession` en composición | `ui/components/DesktopWorkspaceView.kt` | **Corregido** |
| B5 | Alta | `WebAppActivity` aplicaba `BrowserSettings()` por defecto antes de emitir DataStore | `WebAppActivity.kt` | **Corregido** (espera `settingsLoaded`) |
| B6 | Media | `persistTabs()` y `restoreBackupData()` sin transacción atómica | `data/BrowserDatabase.kt` | **Corregido** (`database.withTransaction`) |
| B7 | Media | `BrowserHostView` no liberaba sesión previa antes de adjuntar otra | `ui/components/BrowserHostView.kt` | **Corregido** |
| B8 | Media | `DownloadController` Semaphore, carrera en `resume()`, validación HTTP/HTTPS y `STATUS_COMPLETED` | `engine/DownloadController.kt` | **Pendiente** |
| B9 | Media | `Theme.kt` no consumía `LocalUiDensity` ni `LocalCornerStyle` | `ui/theme/Theme.kt` | **Pendiente** |
| B10 | Media | Cola FIFO para `_pendingPrompt`, `_pendingWebPermission` y `_pendingWebDialog` | `engine/GeckoEngineManager.kt`, `ui/BrowserViewModel.kt` | **Pendiente** |
| B11 | Baja | `content.js` duplica red, no limpia listeners en `pagehide`, reflows en mutaciones | `assets/koma_inspector/content.js` | **Pendiente** |
| B12 | Baja | Refactor God-Object `BrowserViewModel` (3,000+ l.) y firmas grandes en UI | `ui/` | **Pendiente** |
| B13 | Baja | `isMinifyEnabled = false` y reglas ProGuard vacías | `app/build.gradle.kts`, `app/proguard-rules.pro` | **Pendiente** |
| B14 | Baja | Cadenas hardcodeadas sin migrar a `strings.xml` | `ui/components/` | **Pendiente** |

## Cierres intermitentes y redirecciones

- El único registro disponible es histórico y corresponde a un build anterior: `public/assets/aistudio/Paste_December_24__2026_-_5_09PM_9bec5ed1`. Reporta `IllegalStateException: Only one GeckoRuntime instance is allowed` en `FATAL EXCEPTION: main`.
- En el código actual, `GeckoEngineManager.getOrCreateRuntime` sincroniza la creación del runtime y contempla fallback. El registro viejo no demuestra que ese sea el motivo de los cierres de la versión actual.
- `ExternalAppGuard` considera `http` y `https` navegación interna; los cambios normales de dominio se dejan a GeckoView. Los esquemas de apps externas siguen una ruta separada.
- Para determinar la causa actual hace falta un logcat capturado al reproducir el cierre en el APK instalado, con versión de la app, modelo y versión de Android.
