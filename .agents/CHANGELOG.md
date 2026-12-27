# Changelog — DexBrowser

## 2026-12-26 — README, sitio y acceso directo Dex Store
### Cambios
- `README.md` reescrito en inglés; `docs/index.html` y `docs/styles.css` mejorados para instrucciones, navegación móvil, accesibilidad y estados de foco/tema.
- El acceso inicial «Add-ons» se sustituye por «Dex Store» y migra solo si coincide con el id y URL AMO predeterminados; conserva el lugar en la lista. Abre la sección Extensiones sin cambiar la pantalla Extensiones de Ajustes.

### Diagnóstico y verificación
- El único stack de cierre encontrado es de un build anterior (`Only one GeckoRuntime instance is allowed`); hace falta un logcat de la versión actual para confirmar causa.
- Validación estática del sitio: HTML parseable, IDs únicos, enlaces internos válidos y JavaScript/CSS con sintaxis revisada.
- Las pruebas Android no pudieron iniciar en este entorno por falta de Android SDK (`ANDROID_HOME` o `local.properties` con `sdk.dir`).

## 2026-12-26 — Consolidación v3, Seguridad P0/P1, Rebrand y Flujo Dex
### Documentación y CI/CD
- Creada carpeta `.agents/` con `README.md`, `AUDIT.md`, `SPEC_DEXBROWSER_V3.md`, `ICON_CONCEPTS.md`, `CHANGELOG.md` y `NEXT_STEPS.md`.
- Creados `.github/workflows/android-build.yml` (compilación APK debug + unit tests + artefacto) y `.github/workflows/pages.yml`.
- Creada página web `docs/index.html` para GitHub Pages (en español, diseño sobrio Material You).

### Rebranding a DexBrowser
- Sustituidas todas las cadenas visibles restantes `"Koma"` por `"DexBrowser"` en UI, guard, exportador HTML y manifiesto de la extensión interna.
- Conservados identificadores internos (`koma_browser.db`, `koma_settings`, `applicationId`) para evitar pérdida de datos.

### Arreglos críticos de seguridad y bugs
- `BookmarkHtmlSerializer`: corregido regex de `<DL>...</DL>` y orden de `unescapeHtml` (`&amp;` al final).
- `WorkspaceStore` y `LocalBackupManager`: corregida lectura de `siteRules` usando la clave original del JSON antes de normalizar.
- `UrlUtils`: corregida detección de IP privada para no degradar dominios tipo `10.ejemplo.com` a `http://`.
- `ExternalAppGuard`: restringida acción de `intent://` a `ACTION_VIEW`, eliminados `clipData`/flags de concesión URI, y evitado lanzamiento si no hay actividad externa válida.
- `WebAppActivity`: espera `settingsLoaded` antes de aplicar ajustes al runtime global y delega `launchExternalUri` a `ExternalAppGuard`.
- `GeckoEngineManager`: prompt real en `onUpdatePrompt`, muestra todos los orígenes en permisos de extensiones y actualiza `cookieBehaviorPrivateMode`.
- `BrowserDatabase`: `persistTabs()` y `restoreBackupData()` envueltos en `database.withTransaction`.
- `BrowserHostView`: libera sesión previa antes de asignar una nueva.
- `BrowserViewModel`: limpieza de callbacks en `onCleared()` y `faviconCache` migrado a `LruCache(64)`.
- `MainActivity`: `runExitMaintenance()` ya no se dispara en cada `onStop()`, solo cuando `isFinishing`.

### DexBrowser v3
- Modo Dex (`desktopModeEnabled`) activado por defecto.
- Onboarding opcional y repetible (`DexOnboardingScreen.kt`) para elegir modo Dex/Móvil, tema Material You, fondo de escritorio, buscador y protección contra apps externas.
- Fondos de pantalla para escritorio Dex (5 gradientes curados + foto personalizada vía Android Photo Picker sin permisos).
- Anclaje de apps al escritorio (cuadrícula de íconos detrás de ventanas) y a la barra de tareas.
- Acción "Instalar en Dex" en la barra de cada ventana web para guardar accesos directos estilo app (flujo PWA independiente oculto temporalmente).
- Nueva herramienta **Dex Store** con apps web recomendadas (Antigravity, Photopea, Excalidraw, GitHub, MDN, Wikipedia, Squoosh, Regex101, Desmos, StackEdit).
- Administrador de archivos opcional como herramienta de escritorio (`FILES`) basada en Descargas/SAF sin permisos prohibidos.

### Verificación
- `DesktopWorkspaceView`: envueltas ventanas flotantes en `key(win.id)` (fix de auditoría B4) e integrados fondos Dex, cuadrícula de accesos directos, barra de tareas con apps ancladas, botón «Instalar en Dex» y menú Inicio con Dex Store, Archivos opcional, selector de fondos y repetición de guía.
- Pruebas unitarias añadidas: `BookmarkHtmlSerializerTest`, `UrlUtilsTest` y `DesktopWindowCoordinatorTest`.
- Compilación (`compile_applet`): **OK**.
- Pruebas unitarias (`./gradlew :app:testDebugUnitTest`): **BUILD SUCCESSFUL** (33 tareas, 10 ejecutadas, 0 errores).

### Actualización tablet horizontal y ocultamiento temporal del modo móvil
- `MainActivity`: modo navegador móvil normal ocultado visual y temporalmente; `DexBrowser` entra siempre al entorno de escritorio Dex (tras el onboarding).
- `DesktopWindowCoordinator`: proporciones predeterminadas optimizadas para tablets en horizontal (`widthFraction = 0.65f`, `heightFraction = 0.82f`, cascada compacta) + `minimizeAllWindows` / `restoreAllWindows`.
- `DesktopWorkspaceView`: cuadrícula de accesos directos contenida en columna lateral izquierda en horizontal (`widthIn(max = 280.dp)`), botones independientes de dividir pantalla izquierda/derecha (con ícono izquierdo espejado), barra de tareas más amplia (`60.dp`) con fecha/hora completa, botón **Mostrar escritorio**, `BackHandler` inteligente (navega atrás en la pestaña o minimiza la ventana sin salir de Dex) y menú Inicio más ancho (`660.dp`).
- `DexOnboardingScreen`, `SettingsScreen` y `SettingsSectionsExtra`: eliminadas visualmente las opciones de «Modo Móvil clásico» y «Disposición de barra» móvil, y onboarding ensanchado para tablets (`760.dp`).
