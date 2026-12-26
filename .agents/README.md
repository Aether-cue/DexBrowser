# `.agents/` — Continuidad y Contexto de DexBrowser

Esta carpeta concentra la auditoría técnica, la especificación **DexBrowser v3** (análisis *Elephant–Goldfish*), los conceptos de íconos Material You, el registro de cambios y el backlog exacto para que cualquier agente o cuenta nueva pueda continuar sin perder contexto.

## Índice
- `AUDIT.md` — Radiografía del proyecto y estado de hallazgos P0/P1/P2/P3 (corregidos vs. pendientes).
- `SPEC_DEXBROWSER_V3.md` — Análisis **Elephant** (contexto completo) + revisión en frío **Goldfish** + arquitectura v3 (Dex por defecto, onboarding repetible, fondos, anclaje escritorio/barra, tienda de apps recomendadas, archivos opcionales vía SAF, ocultar temporalmente PWA independientes, GitHub CI & Pages).
- `ICON_CONCEPTS.md` — 4 propuestas de ícono adaptativo Material You para DexBrowser.
- `CHANGELOG.md` — Cambios implementados y verificados en cada sesión.
- `NEXT_STEPS.md` — Siguientes tareas concretas por archivo y prioridad.

## Reglas obligatorias para futuros agentes
1. **Idioma 100% español** en toda la interfaz, mensajes y documentación.
2. **No romper migraciones ni datos existentes**: conservar nombres internos de Room (`koma_browser.db`), DataStore (`koma_settings`), `namespace = "com.example"` y `applicationId = "com.aistudio.koma.browsr"` salvo migración explícita solicitada por el usuario.
3. **Políticas Google Play Creator Program**:
   - No añadir `MANAGE_EXTERNAL_STORAGE`, `REQUEST_INSTALL_PACKAGES` ni permisos prohibidos.
   - Usar siempre Android Photo Picker (`PickVisualMedia`) y SAF (`OpenDocumentTree`) para imágenes y archivos.
4. **Antes de cerrar una sesión**, actualizar `CHANGELOG.md`, `AUDIT.md` y `NEXT_STEPS.md`.
5. **Verificación mínima**: ejecutar `compile_applet` y `./gradlew :app:testDebugUnitTest`.
