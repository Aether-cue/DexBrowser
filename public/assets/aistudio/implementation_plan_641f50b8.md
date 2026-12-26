# Navegador Koma — Compatible con Extensiones de Firefox

Un navegador móvil Android basado en el motor real de Firefox (**GeckoView**) que prioriza privacidad, compatibilidad real con extensiones `.xpi` (con **uBlock Origin** y **Bitwarden** listos por defecto), acceso directo a la bóveda web oficial de Bitwarden (`vault.bitwarden.com`), estética **Material You** con animaciones expresivas y tres disposiciones de barra configurables.

## User Review & Critical Decisions

> [!IMPORTANT]
> Estas decisiones quedaron confirmadas con tus respuestas y guiarán todo el diseño e implementación.

- **Motor y extensiones (confirmado)**: Se usará **Mozilla GeckoView** para ofrecer compatibilidad real con extensiones de Firefox (`.xpi`), instalación sencilla en un toque desde un catálogo integrado, soporte para instalar desde enlaces de `addons.mozilla.org` y selector de archivos `.xpi` locales sin permisos invasivos de almacenamiento.
- **Página de contraseñas (confirmado)**: Al abrir *Contraseñas*, el navegador abre directamente la **bóveda web oficial de Bitwarden** (`https://vault.bitwarden.com`), sin crear ninguna base de datos local duplicada de contraseñas. En ajustes podrás cambiar el servidor (US, EU o instancia *self-hosted*).
- **Estética y movimiento (confirmado)**: Diseño **Material You (Material 3)** con soporte de color dinámico del fondo de pantalla (Android 12+), paleta tonal de respaldo coherente y animaciones con físicas de resorte (`spring`) y curvas *emphasized* para cambios de pestaña, barras, hojas inferiores y apertura de menús.
- **3 modos de barra (confirmado)**: Selector instantáneo en ajustes y menú rápido entre:
  1. **Arriba clásico**: Tira de pestañas superior + barra de direcciones y controles debajo.
  2. **Arriba compacto**: Solo barra de direcciones arriba + botón contador de pestañas para ganar espacio vertical.
  3. **Lateral izquierda**: Barra vertical estrecha en el borde izquierdo con navegación, botón de pestañas, acceso a dirección/búsqueda, uBlock Origin, Bitwarden y menú.

> [!WARNING]
> **Consideración técnica de GeckoView y extensiones por defecto**: Integrar GeckoView real incrementa notablemente el tamaño de la app y la primera descarga de dependencias respecto a un WebView ligero. Además, **uBlock Origin** y **Bitwarden** se instalan automáticamente como extensiones reales desde Mozilla Add-ons (`addons.mozilla.org`) en el primer arranque con conexión; la app mostrará el estado en tiempo real, permitirá reintentar si no hay red y activará la protección contra rastreo nativa de GeckoView desde el primer segundo.

## 1. Overview & Core Concept

- **Qué hace**: Navegador Android completo con motor Gecko, extensiones WebExtension reales, bloqueo de anuncios y rastreadores integrado (uBlock Origin + Enhanced Tracking Protection), gestor de contraseñas delegado a Bitwarden, pestañas normales y privadas, marcadores, historial, descargas, búsqueda en página, modo escritorio y ajustes granulares.
- **Público objetivo**: Usuarios de Android que valoran su privacidad, ya usan Bitwarden y uBlock Origin, y buscan una experiencia Firefox flexible con diseño moderno Material You y control sobre la ergonomía de la interfaz.
- **Valor principal**: Une en una sola app la potencia real de extensiones de escritorio/móvil de Firefox, tres layouts de barra intercambiables al instante y una interfaz fluida con animaciones táctiles Material 3.

## 2. User Experience & Visual Design

### Flujos clave de usuario

1. **Primer arranque y configuración automática**: Pantalla principal de nueva pestaña con barra de búsqueda y accesos directos. En segundo plano, GeckoView descarga e instala automáticamente **uBlock Origin** y **Bitwarden**, mostrando un indicador sutil en la vista de extensiones (y permitiendo abrir sus paneles en cuanto finalizan).
2. **Navegación diaria y cambio de modo de barra**:
   - Escribir URL o término de búsqueda en el *omnibox* desplegable con sugerencias del historial y marcadores.
   - Cambiar en cualquier momento entre **Arriba clásico**, **Arriba compacto** y **Lateral izquierda** con transición animada de layout sin recargar la página web.
   - Botones de atrás, adelante, recargar/detener, escudo uBlock (muestra popup real de la extensión), acceso a Bitwarden, contador de pestañas y menú de acciones.
3. **Gestión de pestañas**: Vista de cuadrícula animada con pestañas **Normales** y **Privadas** en carriles separados, botón flotante para nueva pestaña, cierre rápido con opción *Deshacer*, cierre masivo y selector de pestañas activas.
4. **Extensiones fáciles de instalar**:
   - Catálogo integrado de un toque con **uBlock Origin**, **Bitwarden**, **Dark Reader**, **Privacy Badger** y **Violentmonkey** (instalación directa desde sus `.xpi` oficiales en Mozilla Add-ons).
   - Instalación desde cualquier URL `.xpi` o página de `addons.mozilla.org` detectada automáticamente (banner interactivo de "Instalar extensión").
   - Importación de archivo `.xpi` local mediante el selector nativo de documentos de Android (sin permisos amplios de almacenamiento).
   - Lista de extensiones instaladas con interruptores de activación, acceso al *popup* propio de la extensión, permiso en modo privado, configuración y desinstalación.
5. **Contraseñas (Bitwarden)**: Acceso directo desde el menú principal, la barra y la biblioteca que abre `https://vault.bitwarden.com` (o el servidor EU/self-hosted configurado) en una pestaña dedicada marcada con icono de bóveda Bitwarden, además de mantener disponible el *popup* de la extensión Bitwarden para autocompletado.
6. **Biblioteca y utilidades de navegador**:
   - **Marcadores**: Guardar/editar/borrar favoritos, carpetas rápidas y estrella activa en la barra.
   - **Historial**: Agrupado por fecha (*Hoy*, *Ayer*, *Esta semana*, *Anteriores*), buscador instantáneo, borrado individual o limpieza por intervalo.
   - **Descargas**: Registro de descargas gestionadas con el `DownloadManager` del sistema, barra de estado, abrir archivo, compartir o eliminar entrada.
   - **Herramientas de página**: Buscar en página, modo escritorio por pestaña, ajuste de tamaño de texto, compartir enlace, información de seguridad HTTPS/certificado y acceso directo en pantalla de inicio.
7. **Configuración completa**:
   - Disposición de barra (selector visual con vista previa de los 3 modos).
   - Motor de búsqueda (DuckDuckGo, Google, Brave Search, Startpage, Ecosia o URL personalizada).
   - Tema Material You (sistema, claro u oscuro; color dinámico activable).
   - Privacidad (protección contra rastreo ETP estricta/estándar, modo solo HTTPS, política de cookies, *Do Not Track*, borrar datos de navegación).
   - Bitwarden (selector rápido US / EU / URL personalizada).
   - Navegación (JavaScript, ventanas emergentes, modo escritorio por defecto, restaurar pestañas al abrir).

### Identidad visual y tema (Material You)

- **Dirección estética**: *Material You / Material 3 Expressive* — superficies limpias con elevación tonal (sin sombras artificiales ni brillos neón), esquinas generosas bien jerarquizadas, contornos sutiles y alto contraste en modos claro y oscuro.
- **Paleta de colores y atmósfera**:
  - Prioriza el **color dinámico del sistema** (`dynamicLightColorScheme` / `dynamicDarkColorScheme` en Android 12+).
  - Paleta tonal de respaldo equilibrada en **índigo-cobalto sereno (`primary`)**, **azul pizarra suave (`secondary`)**, **ámbar cálido / terracota (`tertiary` para alertas e incógnito sutil)** y superficies tonales neutras (`surface`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`, `surfaceContainerHighest`).
  - El modo **Privado** aplica un cambio tonal discreto hacia tonos ciruela/pizarra oscuros de Material 3 para distinguir de un vistazo qué pestañas son privadas.
- **Tipografía y jerarquía**: Emparejamiento local (empaquetado en `res/font/` con `font-util`): **Plus Jakarta Sans** para títulos, etiquetas de barra y cabeceras con carácter limpio y **Inter** para URLs, listas, historial y ajustes; cifras tabulares en contadores de pestañas y estadísticas.
- **Componentes y espaciado**: Cuadrícula estricta de `8.dp`, objetivos táctiles mínimos de `48.dp × 48.dp` en todos los botones e iconos (incluidos controles de la barra lateral izquierda y cierre de pestañas), respetando áreas seguras (`enableEdgeToEdge` e *insets* de barras del sistema y teclado).
- **Movimiento y animaciones Material 3**:
  - Curvas *emphasized decelerate/accelerate* y resortes amortiguados (`spring`) para transiciones entre pantallas, apertura/cierre de pestañas y expansión de la barra de búsqueda.
  - `AnimatedContent` y `animateContentSize` al alternar entre los 3 modos de barra, mostrar/ocultar la barra de búsqueda en página o expandir paneles tonales.
  - Micro-interacciones: indicador lineal de progreso con animación suave, pulso de estado al instalar extensiones, *ripples* nativos, efecto de elevación tonal al enfocar el omnibox y `Snackbar` animado para *Deshacer* al cerrar pestañas o borrar marcadores.

## 3. Key Product Decisions & Trade-Offs

- **GeckoView frente a WebView**:
  - *Enfoque elegido*: **Mozilla GeckoView** con `WebExtensionController`.
  - *Por qué*: Es la única forma real en Android de ejecutar extensiones de Firefox (`.xpi`) como uBlock Origin y Bitwarden sin simulaciones ni filtros improvisados.
  - *Alternativas descartadas*: Android WebView es más ligero, pero no soporta WebExtensions `.xpi` reales ni popups de extensión.
- **Bóveda web oficial de Bitwarden frente a bóveda local propia**:
  - *Enfoque elegido*: Abrir `https://vault.bitwarden.com` (o servidor EU/self-hosted) + soporte de la extensión oficial de Bitwarden.
  - *Por qué*: Cumple exactamente tu decisión, evita duplicar credenciales sensibles fuera de Bitwarden y garantiza compatibilidad total con 2FA, passkeys y cifrado de extremo a extremo oficial.
- **Persistencia local (Room + DataStore)**:
  - *Enfoque elegido*: **Room** para marcadores, historial, registros de descargas y metadatos de pestañas restaurables; **DataStore Preferences** para ajustes (modo de barra, motor de búsqueda, tema, servidor Bitwarden, privacidad).
  - *Por qué*: Los datos de navegación permanecen privados en el dispositivo, sin exigir cuentas adicionales ni servidores externos.
- **Instalación de extensiones `.xpi`**:
  - *Enfoque elegido*: Descarga/instalación real via `WebExtensionController.install(...)` para URLs de Mozilla Add-ons y `content://` mediante *Storage Access Framework* para archivos `.xpi` locales.
  - *Por qué*: Cumple con políticas de Google Play (sin pedir permisos de lectura de almacenamiento amplio) y hace la instalación rápida y segura con diálogo de confirmación nativo Material 3.

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

```text
┌────────────────────────────────────────────────────────────────────────┐
│                      UI Layer (Jetpack Compose / M3)                   │
│                                                                        │
│  ┌─────────────────────┐  ┌────────────────────┐  ┌─────────────────┐  │
│  │  BrowserScreen      │  │ TabsSwitcherSheet  │  │ Library & Tools │  │
│  │  • Classic Top Bar  │  │ • Normal / Private │  │ • Bookmarks     │  │
│  │  • Compact Top Bar  │  │ • Preview Cards    │  │ • History       │  │
│  │  • Left Rail Bar    │  │ • Undo Snackbar    │  │ • Downloads     │  │
│  │  • GeckoView Host   │  │                    │  │ • Find in Page  │  │
│  └──────────┬──────────┘  └─────────┬──────────┘  └────────┬────────┘  │
│             │                       │                      │           │
│  ┌──────────┴──────────┐  ┌─────────┴──────────┐  ┌────────┴────────┐  │
│  │  ExtensionsScreen   │  │ BitwardenShortcut  │  │ SettingsScreen  │  │
│  │  • Default Add-ons  │  │ • Opens official   │  │ • 3 Bar Modes   │  │
│  │  • AMO / Local .xpi │  │   vault.bitwarden  │  │ • Search/Theme  │  │
│  │  • Action Popups    │  │ • EU / Self-hosted │  │ • Privacy/ETP   │  │
│  └──────────┬──────────┘  └─────────┬──────────┘  └────────┬────────┘  │
└─────────────┼───────────────────────┼──────────────────────┼───────────┘
              │                       │                      │
              ▼                       ▼                      ▼
┌────────────────────────────────────────────────────────────────────────┐
│                  ViewModel & State Layer (StateFlow)                   │
│      BrowserViewModel  •  TabsManager  •  ExtensionManagerState        │
└─────────────┬───────────────────────────────────┬──────────────────────┘
              │                                   │
              ▼                                   ▼
┌─────────────────────────────────┐  ┌───────────────────────────────────┐
│     Mozilla GeckoView Engine    │  │   Local Persistence & System      │
│ • GeckoRuntime (singleton)      │  │ • Room DB: Bookmarks, History,    │
│ • GeckoSession per Tab          │  │   Downloads, SavedTabs            │
│ • WebExtensionController        │  │ • DataStore: User Preferences     │
│   (install, toggle, popups)     │  │ • Android DownloadManager         │
│ • ETP / HTTPS-Only / Finder     │  │ • SAF OpenDocument (.xpi)         │
└─────────────────────────────────┘  └───────────────────────────────────┘
```

### Modelo de datos y estado

- **BrowserSettings (DataStore)**: `toolbarMode` (`CLASSIC_TOP`, `COMPACT_TOP`, `LEFT_RAIL`), `searchEngine`, `themeMode` (`SYSTEM`, `LIGHT`, `DARK`), `dynamicColor`, `trackingProtection` (`STANDARD`, `STRICT`), `httpsOnly`, `doNotTrack`, `javaScriptEnabled`, `blockPopups`, `defaultDesktopMode`, `restoreTabs`, `bitwardenServerUrl`, `textZoomPercent`.
- **TabState (memoria + instantánea Room)**: identificador único, `url`, `title`, `isPrivate`, `isDesktopMode`, `progress`, `isLoading`, `canGoBack`, `canGoForward`, `isSecure`, `isBitwardenVault`, `lastAccessed`, y vinculación directa con su `GeckoSession`.
- **BookmarkEntity / HistoryEntity / DownloadEntity (Room)**: entidades locales observables con `Flow` y operaciones `suspend` encapsuladas en repositorios.
- **InstalledExtensionState (estado vivo desde GeckoView)**: `id`, `name`, `version`, `description`, `enabled`, `allowedInPrivate`, `hasPopup`, `badgeText`, `isDefault`, `installStatus` (`READY`, `INSTALLING`, `ERROR`).

### Mapeo de interacciones y recuperación ante errores

- **Cambiar modo de barra**: Actualiza `DataStore` → el `StateFlow` del ViewModel emite el nuevo `ToolbarMode` → `AnimatedContent` reubica el contenedor de navegación manteniendo viva la misma `GeckoSession` sin recargar el sitio web.
- **Instalar extensión**: Desde el catálogo, URL `.xpi`, página de `addons.mozilla.org` o selector SAF → `WebExtensionController.install(...)` → `PromptDelegate` muestra diálogo de confirmación Material 3 con permisos solicitados → al confirmar se instala, se enlaza `ActionDelegate` para icono/badge/popup y se refleja al instante en la barra y la lista. Si falla por red o incompatibilidad, muestra mensaje claro y botón *Reintentar*.
- **Abrir popup de uBlock Origin / Bitwarden**: Crea una `GeckoSession` efímera conectada a `Action.click()` dentro de un `ModalBottomSheet` Material 3 para ver los controles reales de la extensión.
- **Abrir Contraseñas (Bitwarden)**: Si ya existe una pestaña con la URL del servidor Bitwarden configurado, enfoca esa pestaña con animación; si no, crea una nueva pestaña marcada como bóveda Bitwarden cargando `vault.bitwarden.com` (o servidor configurado).
- **Gestión de permisos y privacidad**: Solo solicita `INTERNET`, `ACCESS_NETWORK_STATE` y (opcional) `POST_NOTIFICATIONS` al descargar archivos; el importador `.xpi` utiliza el selector nativo sin permisos de almacenamiento.

### Secuencias clave e integraciones

1. **Inicialización única de GeckoRuntime**: Se crea una única instancia por proceso en el contenedor de la app, aplica ajustes de privacidad (ETP, HTTPS-Only, cookies) desde `DataStore` y arranca la comprobación de extensiones instaladas.
2. **Aprovisionamiento inicial de uBlock Origin y Bitwarden**: Al listar extensiones instaladas, si falta `uBlock0@raymondhill.net` o `{446900e4-71c2-419f-a6a7-df9c091e268b}`, dispara la instalación silenciosa desde sus paquetes oficiales firmados en `addons.mozilla.org`, con registro de estado visible y botón de reintento manual.
3. **Interceptación de descargas**: `ContentDelegate.onExternalResponse` detecta archivos descargables, los envía al `DownloadManager` de Android y persiste el registro en Room para consultarlo en *Descargas*.
4. **Cierre de pestañas y navegación atrás**: `BackHandler` respeta primero el historial interno de la `GeckoSession` activa, luego el buscador en página/omnibox, las hojas inferiores y finalmente las pantallas secundarias antes de salir de la app.
