# Especificación DexBrowser v3 (Análisis Elephant–Goldfish)

## 1. Fase Elephant (contexto completo y oportunidades)
DexBrowser ya cuenta con una base técnica potente:
- Motor **Mozilla GeckoView 144** con ETP Strict, Safe Browsing, HTTPS-Only privado y WebExtensions `.xpi` reales (uBlock Origin, Bitwarden, Inspector integrado).
- Modo **Escritorio Dex** con hasta **3 escritorios virtuales** (`E1..E3`), ventanas arrastrables/redimensionables, snap izquierda/derecha/maximizado, minimizado y anclaje en todos los escritorios.
- Sistema **Material You** avanzado con semillas cromáticas, paletas personalizadas, AMOLED, camaleón y modo oscuro/claro.

### Qué frenaba la experiencia
1. El usuario llegaba a un navegador móvil tradicional y tenía que descubrir el modo escritorio en el menú.
2. No existía un **onboarding guiado** (y repetible) para dejar DexBrowser a su gusto al instante.
3. El fondo del escritorio era un plano vacío: no se sentía como un escritorio real con **fondos de pantalla**, **accesos directos anclados** ni **apps fijadas en la barra de tareas**.
4. La convivencia con el flujo de PWA independiente (`WebAppActivity`) generaba confusión y riesgo de seguridad; el usuario pidió ocultarlo temporalmente y priorizar **"instalar acceso directo estilo app dentro de Dex"**.
5. Faltaba una **Tienda Dex** con apps web útiles de un solo toque (Antigravity, Photopea, Excalidraw, GitHub, etc.).
6. Faltaba exposición clara de un **administrador de archivos opcional** (descargas y carpetas vía SAF sin permisos invasivos).
7. Faltaba infraestructura para **compilar APK en GitHub Actions** y publicar la **página en GitHub Pages**.

## 2. Fase Goldfish (revisión en frío y crítica objetiva)
Mirando el proyecto sin sesgos:
- **Riesgo de alcance:** Intentar reescribir toda la arquitectura MVVM (`BrowserViewModel` de 3,000 líneas) en paralelo con nuevas features de escritorio rompería la estabilidad. Solución: mantener la refactorización en un bloque posterior y hacer cambios quirúrgicos, puros y testeados.
- **Riesgo Play Policy / Creator Program:** Un "administrador de archivos" completo con `MANAGE_EXTERNAL_STORAGE` bloquearía o pondría en riesgo la elegibilidad. Por eso se implementa como **herramienta opcional de escritorio** respaldada en **MediaStore Downloads + SAF (`OpenDocumentTree`)**, cero permisos peligrosos.
- **Riesgo de seguridad en `WebAppActivity`:** Mantenerla visible/exportada como PWA aumenta superficie de phishing. Solución: **ocultar temporalmente** la creación/lanzamiento de PWAs independientes desde la UI y que "Instalar en Dex" cree un acceso directo que se abre como **ventana de app dentro del escritorio Dex**.
- **Riesgo de rendimiento en fondos de pantalla:** Cargar imágenes enormes en memoria puede causar OOM. Solución: usar fondos **gradientes Material You nativos** por defecto + soporte opcional de imagen elegida con **Android Photo Picker** (URI persistida y renderizado eficiente con `BitmapFactory` reescalado / `inSampleSize`).
- **Riesgo de accesibilidad y Compose:** Botones de escritorio pequeños (`< 48.dp`) y falta de `key(win.id)` causaban saltos de estado. Solución: aplicar `key(win.id)` en las ventanas y cuidar targets táctiles.
- **Deuda residual de branding:** Quedaban cadenas `"Koma"` visibles en `NewTabPage`, `ToolbarChrome`, `ExtensionsScreen`, `SettingsSectionsExtra`, `InAppFilePickerSheet`, `ExternalAppGuard`, `BookmarkHtmlSerializer`, `BrowserModels` y `manifest.json` de la extensión interna. Todo texto visible al usuario debe decir **DexBrowser**.

## 3. Arquitectura DexBrowser v3

### A. Modo Dex por defecto
- `BrowserSettings.desktopModeEnabled` pasa a `true` por defecto (en instalaciones nuevas).
- El usuario puede cambiar libremente entre **Modo Dex (Escritorio)** y **Modo Móvil clásico** desde el onboarding o Ajustes.

### B. Onboarding repetible y opcional (`DexOnboardingScreen.kt`)
- Se controla con `onboardingCompleted: Boolean = false` en `BrowserSettings` / `BrowserSettingsRepository`.
- Si es `false` al abrir la app, aparece un asistente Material You limpio de 4 pasos (con botón **Omitir** en todo momento):
  1. **Modo de inicio:** DexBrowser Escritorio (recomendado) o Navegador Móvil.
  2. **Estilo Material You y fondo:** Dinámico del sistema o paleta fija + elección de fondo Dex.
  3. **Buscador y privacidad:** DuckDuckGo, Google, Brave, Startpage, Ecosia + bloqueo automático de Play Store/apps externas en Dex.
  4. **Listo para empezar:** Resumen y botón *Abrir DexBrowser*.
- Repetible en cualquier momento desde **Ajustes → Repetir guía de inicio**.

### C. Fondos de pantalla y accesos anclados en el Escritorio Dex
- Fondos integrados (curados, armónicos con Material You):
  - `DYNAMIC_MESH` (Aurora dinámica según el tema activo)
  - `OCEAN_DUSK` (Bruma oceánica)
  - `FOREST_SLATE` (Pizarra bosque)
  - `WARM_CLAY` (Arcilla cálida)
  - `MIDNIGHT_OLED` (Noche OLED)
  - `CUSTOM_PHOTO` (Imagen elegida vía zero-permission `ActivityResultContracts.PickVisualMedia`)
- **Cuadrícula de íconos en el escritorio** (detrás de las ventanas): muestra apps y herramientas ancladas (`pinnedDesktopAppIds`), más accesos rápidos por defecto a **Dex Store**, **Archivos** y **Navegador**.
- **Apps ancladas en la barra de tareas** (`pinnedTaskbarAppIds`): íconos compactos persistidos entre sesiones junto al botón Inicio y los escritorios virtuales `E1..E3`.

### D. "Instalar en Dex" (acceso directo estilo app) — PWA independiente oculta temporalmente
- En la barra de cualquier ventana de navegador (`DesktopTabWindowBody`), un botón de **Instalar app** (icono `InstallDesktop` / `AddToHomeScreen`) añade la página actual como acceso directo en `installedWebApps`, la **ancla automáticamente al escritorio Dex**, y permite abrirla como ventana dedicada de app.
- Las acciones de lanzar `WebAppActivity` independiente y los avisos de PWA quedan ocultos temporalmente del flujo principal hasta que se endurezca `WebAppActivity` en una fase futura.

### E. Dex Store (`DesktopToolType.STORE`)
- Herramienta/ventana nativa de escritorio con catálogo curado de apps web recomendadas (sin descargas de APK, 100% web):
  - **Antigravity** (Productividad / IA web)
  - **Photopea** (Editor de imágenes estilo Photoshop)
  - **Excalidraw** (Pizarra y diagramas)
  - **GitHub** (Código y repositorios)
  - **MDN Web Docs** (Documentación web)
  - **Wikipedia** (Enciclopedia)
  - **Squoosh** (Compresor de imágenes)
  - **Regex101** (Expresiones regulares)
  - **Desmos** (Calculadora gráfica)
  - **StackEdit** (Editor Markdown)
- Desde cada tarjeta: **Abrir**, **Instalar en escritorio** o **Anclar en barra**.

### F. Administrador de archivos opcional (`DesktopToolType.FILES`)
- ¿Por qué opcional? Para mantener el cumplimiento estricto con **Google Play Creator Program** (evitar `MANAGE_EXTERNAL_STORAGE`) y permitir que usuarios que solo navegan no vean complejidad extra.
- Implementado como ventana de escritorio que reutiliza el explorador interno seguro basado en **MediaStore Downloads + SAF (`OpenDocumentTree`)**, con toggle en Ajustes si el usuario quiere mostrarlo/ocultarlo.

### G. GitHub CI & GitHub Pages
- `.github/workflows/android-build.yml`: compila APK debug y ejecuta tests unitarios en cada push/PR, publicando el artefacto `DexBrowser-debug-apk`.
- `.github/workflows/pages.yml`: publica automáticamente la carpeta `docs/` en GitHub Pages.
- `docs/index.html`: página de presentación sobria, directa y en español con estilo Material You.
