# Siguientes Pasos Priorizados — DexBrowser

## Diagnóstico pendiente
- Reproducir el cierre en el APK instalado y anotar su versión, el modelo del dispositivo y la versión/API de Android.
- Anotar la URL inicial, los pasos de reproducción y la cadena de redirecciones observada.
- Guardar el logcat completo desde antes del fallo, con `FATAL EXCEPTION` y los registros relacionados de Gecko, ActivityTaskManager y libc; el stack disponible corresponde a un build anterior y no confirma la causa vigente.

## Prioridad Alta (Seguridad / Privacidad restante)
1. **`assets/koma_inspector/content.js` & `manifest.json`**:
   - Migrar `__koma_m3_state` fuera de `window.sessionStorage` (evitar fingerprinting e inyección de CSS desde la página).
   - Excluir `moz-extension://*/*` del `content_scripts.matches` para no correr en Bitwarden u otras extensiones.
   - Sanitizar `edit_html` y usar `encodeURIComponent(msg.key)` en `clear_storage_key`.
   - Eliminar duplicado de entradas de red y limpiar listeners en `pagehide`.
2. **`engine/GeckoEngineManager.kt` + `ui/BrowserViewModel.kt`**:
   - Propagar `isPrivate` en `openPopupSession` y todos los `openUrlCallback`.
   - Implementar cola FIFO para `_pendingPrompt`, `_pendingWebPermission` y `_pendingWebDialog` (evitar `GeckoResult` colgados).
3. **`engine/DownloadController.kt`**:
   - No reemplazar `Semaphore` en caliente; validar esquema HTTP/HTTPS; comprobar `saveCompletedFile != null` antes de `STATUS_COMPLETED`; impedir persistir descargas privadas en BD/MediaStore público.
4. **`data/LocalBackupManager.kt` y `res/xml/*`**:
   - Revisar `allowBackup` y añadir cifrado opcional o confirmación antes de exportar backup en texto plano a `Downloads/`.

## Prioridad Media (Identidad visual y calidad)
5. **Ícono adaptativo**: una vez el usuario elija una opción de `ICON_CONCEPTS.md`, generar `foreground`, `background` y `monochrome` con `generate_image` e instalar en `res/mipmap-*`.
6. **`ui/theme/Theme.kt`**: conectar `LocalUiDensity` y `LocalCornerStyle` a los tokens de componentes y verificar pesos de fuente.
7. **`ui/components/`**: desacoplar el envío JSON de paleta Material You del `animateColorAsState` frame a frame (enviar solo cuando cambie la paleta destino o con debounce).
8. **Reactivar/Endurecer `WebAppActivity`** (si el usuario vuelve a pedir PWAs independientes): cambiar `exported="false"` para el intent interno o validar estrictamente origen e impedimento de `fullscreen=true` arbitrario.

## Prioridad Baja (Refactor y Release)
9. Dividir `BrowserViewModel.kt` en delegados (`TabsController`, `FaviconLoader`, `DesktopController`, `BackupCoordinator`).
10. Migrar textos hardcodeados en Compose a `res/values/strings.xml`.
11. Activar `isMinifyEnabled = true` y reglas ProGuard/R8 para GeckoView, Room y Kotlinx Serialization.
12. Añadir tests para `WorkspaceStore`, `LocalBackupManager` y `ExternalAppGuard`.
