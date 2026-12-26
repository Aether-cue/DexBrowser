# Conceptos de Íconos Adaptativos — DexBrowser (Material You)

Todas las propuestas siguen el formato **Android Adaptive Icon** (capa `foreground` centrada en zona segura de 66×66 dp dentro de 108×108 dp + `background` tonal + versión `monochrome` para *Themed Icons* en Android 13+).

## Opción 1 — «Ventanas en Órbita» *(Recomendada)*
- **Concepto:** Dos rectángulos de esquinas suaves superpuestos en perspectiva ligera (simbolizando ventanas multitarea de modo Dex) con un corte limpio en diagonal que insinúa movimiento/velocidad.
- **Paleta:** Primario azul-índigo tonal (`#3B5BDB` / dinámico Material You) sobre fondo tonal suave (`#E8EDFF` claro, `#161B2E` oscuro).
- **Monochrome:** Silueta pura de dos ventanas escalonadas — ultra reconocible a 24 dp.

## Opción 2 — «Monograma D+X»
- **Concepto:** Letra **D** geométrica de trazo grueso cuya apertura interior forma dos paneles de escritorio o un chevron sutil hacia adelante (`>`).
- **Paleta:** Verde salvia o cian profundo (`#0E7490`) sobre superficie grafito oscuro (`#0F172A`).
- **Ventaja:** Identidad de marca muy directa para el nombre **DexBrowser**.

## Opción 3 — «Brújula de Escritorios»
- **Concepto:** Tres láminas apiladas (por los 3 escritorios virtuales `E1 / E2 / E3`) con un punto central tipo cursor o nodo de enfoque.
- **Paleta:** Terracota/arcilla o índigo cálido con alto contraste para destacar en launchers Material You.
- **Ventaja:** Comunica la característica única de DexBrowser (múltiples escritorios).

## Opción 4 — «Dock Minimal»
- **Concepto:** Marco redondeado tipo pantalla con tres pequeños puntos/pills en la base representando el dock y una barra superior minimal.
- **Paleta:** Dual-tone Material You clásico (fondo `primaryContainer`, elemento `primary`).
- **Ventaja:** Aspecto limpio de app del sistema / Pixel.

> **Estado:** A la espera de que el usuario elija una opción para generarla con `generate_image` e integrarla como ícono adaptativo + `monochrome`.
