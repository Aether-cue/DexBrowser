# Conceptos de Íconos Adaptativos — DexBrowser

Se diseñaron 4 opciones visuales en `app/src/main/res/drawable/` para elegir antes de configurar el ícono adaptativo final (`ic_launcher`):

1. **Opción 1 — «Ventanas en Órbita»** (`icon_dex_orbit_windows_1798311137222.jpg`):
   Dos ventanas redondeadas superpuestas (azul cobalto `#304FC9` + naranja coral `#FF8A3D`) sobre fondo claro `#EEF2FF`. Representa multitarea y ventanas flotantes.

2. **Opción 2 — «Monograma D+X»** (`icon_dex_monogram_dx_1798311138519.jpg`):
   Monograma geométrico **D** con dos paneles apilados y corte tipo chevron (`>`) en blanco y cian `#22D3EE` sobre fondo oscuro `#0F172A`.

3. **Opción 3 — «Brújula + Ventana»** (`icon_dex_workspace_layers_1798311138650.jpg`):
   Brújula/globo web en índigo `#4338CA` detrás de una ventana flotante con barra verde esmeralda `#10B981` sobre fondo claro `#F3F4FF`.

4. **Opción 4 — «Dock Minimal Oscuro»** (`icon_dex_obsidian_dock_1798311138903.jpg`):
   Ventana azul luminosa `#60A5FA` flotando sobre un dock de 3 puntos sobre fondo grafito `#111827`.

> Pendiente: cuando el usuario elija su opción preferida, aplicar ese diseño como `ic_launcher` / `ic_launcher_round` (adaptativo + mipmap PNGs) y limpiar los 3 archivos descartados.
