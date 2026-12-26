# DexBrowser

> Navegador web multitarea para Android con motor Mozilla GeckoView, entorno de ventanas estilo escritorio, soporte para extensiones reales de Firefox y personalización profunda Material You.

---

## ¿Qué es DexBrowser?

**DexBrowser** transforma la experiencia de navegación en Android. A diferencia de los navegadores móviles convencionales que te limitan a una sola página a pantalla completa, DexBrowser incorpora un **entorno de escritorio por ventanas (Modo Dex)** pensado tanto para teléfonos como para tablets, plegables o entornos tipo Samsung DeX / Motorola Ready For.

Cuenta con un motor web de código abierto (**Mozilla GeckoView 144**), soporte nativo de extensiones `.xpi` (uBlock Origin, Bitwarden), múltiples escritorios virtuales, gestor de accesos directos y un sistema de control de privacidad que bloquea redirecciones abusivas a la Play Store y apps externas.

---

## Características destacadas

### 🖥️ Entorno de escritorio multitarea (Modo Dex)
* **Ventanas flotantes libres:** Arrastra, redimensiona y apila ventanas con fluidez.
* **Acoplamiento rápido (Snap):** Divide la pantalla a la mitad (izquierda/derecha) o maximiza con un toque.
* **Hasta 3 escritorios virtuales:** Organiza tus tareas en espacios independientes (`E1`, `E2`, `E3`) con soporte para anclar ventanas en todos los escritorios.
* **Barra de tareas y Menú Inicio:** Acceso rápido a escritorios, pestañas activas, descargas, selector de fondos y buscador.
* **Cuadrícula del escritorio y anclaje:** Fija tus páginas y herramientas favoritas como accesos directos en el escritorio o en la barra de tareas.

### 🛡️ Motor Mozilla GeckoView y Privacidad Estricta
* **GeckoView 144:** Renderizado web real con los estándares abiertos de Mozilla.
* **Protección contra rastreo mejorada (ETP Strict):** Bloqueo de rastreadores conocidos, huellas digitales (*fingerprinting*) y minería de criptomonedas.
* **Extensiones reales de Firefox:** Soporte completo de WebExtensions. Viene con uBlock Origin y permite instalar extensiones adicionales desde AMO o archivos `.xpi` locales.
* **Protección contra redirecciones a Play Store:** Evita que sitios web abran automáticamente la tienda de aplicaciones o aplicaciones externas mientras navegas. Incluye reglas detalladas por sitio (preguntar siempre, permitir temporalmente o bloquear permanente).
* **Navegación privada:** Aislamiento de cookies, Safe Browsing e HTTPS-Only automático.

### 🎨 Personalización Material You (Android 12+)
* **Paleta dinámica del sistema:** Adopta los colores del fondo de pantalla de tu dispositivo.
* **Semillas cromáticas y paletas personalizadas:** Elige tonos predefinidos o crea tus propias combinaciones.
* **Soporte AMOLED:** Fondo negro puro para pantallas OLED con ahorro de energía.
* **Material You Web (experimental):** Inyecta la paleta de color activa en las páginas web compatibles mediante variables CSS calculadas en tiempo real.
* **Fondos de pantalla de escritorio:** 5 temas visuales integrados (*Aurora dinámica, Bruma oceánica, Pizarra bosque, Arcilla cálida, Noche OLED*) o selección de foto propia mediante el Photo Picker seguro de Android.

### 🏪 Dex Store y Accesos Directos estilo App
* **Catálogo de aplicaciones web recomendadas:** Acceso directo e instalación rápida de herramientas web reconocidas:
  * **Antigravity** (Productividad web)
  * **Photopea** (Edición gráfica avanzada)
  * **Excalidraw** (Pizarra colaborativa y diagramas)
  * **GitHub** (Gestión de código y repositorios)
  * **MDN Web Docs** (Referencia de desarrollo web)
  * **Wikipedia** (Consulta enciclopédica)
  * **Squoosh** (Optimización y compresión de imágenes)
  * **Regex101** (Pruebas de expresiones regulares)
  * **Desmos** (Calculadora gráfica matemática)
  * **StackEdit** (Editor Markdown en navegador)
* **«Instalar en Dex»:** Convierte cualquier sitio web en un acceso directo del escritorio que se abre en su propia ventana dedicada.

### 📁 Gestor de archivos opcional (SAF)
* Herramienta de escritorio opcional para consultar descargas y vincular carpetas locales mediante el **Storage Access Framework (SAF)** de Android.
* Cumple las políticas del Google Play Creator Program: **no requiere ni solicita permisos invasivos** como `MANAGE_EXTERNAL_STORAGE`.

### 🔄 Espacios de navegación y respaldo local
* **Espacios independientes:** Separa tu navegación por contextos (por ejemplo: Personal, Trabajo, Estudio), cada uno con sus pestañas y paleta asociada.
* **Copia de seguridad atómica:** Exporta e importa marcadores en formato estándar HTML (Netscape) y copias completas en JSON local sin subir información a servidores externos.

---

## Capturas y diseño

La interfaz está construida con **Jetpack Compose** y componentes **Material Design 3**, respetando áreas interactivas mínimas de 48 dp, navegación adaptativa y modo oscuro/claro nativo.

Puedes consultar la página web del proyecto en la carpeta `docs/` (preparada para su despliegue en **GitHub Pages**).

---

## Requisitos y compilación

### Requisitos del entorno
* **Android SDK:** `compileSdk 37`, `targetSdk 37`, `minSdk 24` (Android 7.0 o superior).
* **Java:** JDK 17 o JDK 21.
* **Gradle:** Gradle Wrapper incluido en el repositorio.

### Comandos de construcción

Para compilar el APK de depuración:
```bash
./gradlew :app:assembleDebug
```
El archivo generado se ubicará en:
`app/build/outputs/apk/debug/app-debug.apk`

Para ejecutar las pruebas unitarias locales en JVM:
```bash
./gradlew :app:testDebugUnitTest
```

### Integración Continua (GitHub Actions)
El repositorio cuenta con dos flujos automáticos:
* `.github/workflows/android-build.yml`: Compila el proyecto en cada `push` o `pull_request`, ejecuta las pruebas unitarias y genera el APK de depuración descargable como artefacto.
* `.github/workflows/pages.yml`: Publica automáticamente la documentación de la carpeta `docs/` en GitHub Pages.

---

## Estructura del repositorio

```text
├── .agents/                    # Documentación de continuidad, auditorías y backlog técnico
│   ├── AUDIT.md                # Estado de seguridad y análisis técnico del código
│   ├── CHANGELOG.md            # Registro cronológico de cambios verificados
│   ├── ICON_CONCEPTS.md        # Propuestas de ícono adaptativo Material You
│   ├── NEXT_STEPS.md           # Tareas pendientes organizadas por prioridad
│   ├── README.md               # Guía de continuidad para desarrolladores y agentes
│   └── SPEC_DEXBROWSER_V3.md   # Especificación arquitectónica de DexBrowser v3
├── .github/workflows/          # Automatización de compilación APK y GitHub Pages
├── app/                        # Módulo principal Android (Kotlin + Jetpack Compose)
│   ├── src/main/assets/        # WebExtension integrada (koma_inspector)
│   ├── src/main/java/          # Código fuente (engine, data, ui, componentes)
│   ├── src/main/res/           # Recursos XML, temas y strings en español
│   └── src/test/java/          # Pruebas unitarias locales (Robolectric / JUnit)
├── docs/                       # Página web de presentación para GitHub Pages
├── build.gradle.kts            # Configuración raíz de Gradle
├── gradle/libs.versions.toml   # Catálogo de versiones y dependencias
└── metadata.json               # Metadatos del proyecto para AI Studio
```

---

## Continuidad técnica para agentes y desarrolladores

Si vas a contribuir al proyecto o retomar el desarrollo en una sesión nueva, revisa primero la carpeta **`.agents/`**:
1. Consulta `.agents/AUDIT.md` para conocer los arreglos de seguridad aplicados y las áreas bajo observación.
2. Consulta `.agents/NEXT_STEPS.md` para ver el orden de prioridades de desarrollo.
3. Conserva siempre el idioma español en toda la interfaz visible y respeta los identificadores internos existentes para no alterar migraciones de base de datos ni configuraciones de usuario.

---

## Licencia

Desarrollado como proyecto de navegador web avanzado para Android con Mozilla GeckoView y Jetpack Compose.
