package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.example.data.CustomMaterialYouPalette
import kotlin.math.roundToInt

private fun hslColor(hue: Float, saturation: Float, lightness: Float): Color {
  val h = ((hue % 360f) + 360f) % 360f
  val argb = ColorUtils.HSLToColor(
    floatArrayOf(h, saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f)),
  )
  return Color(argb)
}

private fun contrastTextColor(bg: Color, preferredLight: Color, preferredDark: Color): Color {
  val bgInt = bg.toArgb()
  val lightContrast = ColorUtils.calculateContrast(preferredLight.toArgb(), bgInt)
  val darkContrast = ColorUtils.calculateContrast(preferredDark.toArgb(), bgInt)
  return if (lightContrast >= darkContrast) preferredLight else preferredDark
}

fun buildCustomPaletteColorScheme(
  palette: CustomMaterialYouPalette,
  dark: Boolean,
): ColorScheme {
  val h1 = ((palette.primaryHue % 360f) + 360f) % 360f
  val h2 = ((palette.secondaryHue % 360f) + 360f) % 360f
  val h3 = (h2 + 48f) % 360f
  val sat = palette.saturation.coerceIn(0.18f, 0.98f)
  val vib = palette.vibrancy.coerceIn(0.15f, 1.0f)
  val tint = palette.surfaceTint.coerceIn(0f, 0.85f)
  val surfaceSat = (sat * (0.08f + tint * 0.24f)).coerceIn(0.02f, 0.30f)

  return if (dark) {
    val primary = hslColor(h1, (sat * (0.72f + vib * 0.24f)), 0.78f - vib * 0.05f)
    val onPrimary = hslColor(h1, (sat * 0.85f), 0.16f)
    val primaryContainer = hslColor(h1, (sat * (0.65f + vib * 0.25f)), 0.28f + vib * 0.04f)
    val onPrimaryContainer = hslColor(h1, (sat * 0.88f), 0.90f)

    val secondary = hslColor(h2, (sat * 0.42f), 0.76f)
    val onSecondary = hslColor(h2, (sat * 0.50f), 0.18f)
    val secondaryContainer = hslColor(h2, (sat * 0.38f), 0.27f)
    val onSecondaryContainer = hslColor(h2, (sat * 0.65f), 0.89f)

    val tertiary = hslColor(h3, (sat * 0.65f), 0.78f)
    val onTertiary = hslColor(h3, (sat * 0.75f), 0.16f)
    val tertiaryContainer = hslColor(h3, (sat * 0.55f), 0.29f)
    val onTertiaryContainer = hslColor(h3, (sat * 0.80f), 0.91f)

    val bg = hslColor(h1, surfaceSat, 0.07f + tint * 0.02f)
    val surface = bg
    val onSurface = hslColor(h1, (surfaceSat * 0.35f), 0.90f)
    val onSurfaceVar = hslColor(h1, (surfaceSat * 0.45f), 0.75f)
    val surfaceVar = hslColor(h1, (surfaceSat * 0.65f), 0.25f)
    val outline = hslColor(h1, (surfaceSat * 0.40f), 0.56f)
    val outlineVar = hslColor(h1, (surfaceSat * 0.55f), 0.26f)

    darkColorScheme(
      primary = primary,
      onPrimary = contrastTextColor(primary, Color.White, onPrimary),
      primaryContainer = primaryContainer,
      onPrimaryContainer = onPrimaryContainer,
      secondary = secondary,
      onSecondary = onSecondary,
      secondaryContainer = secondaryContainer,
      onSecondaryContainer = onSecondaryContainer,
      tertiary = tertiary,
      onTertiary = onTertiary,
      tertiaryContainer = tertiaryContainer,
      onTertiaryContainer = onTertiaryContainer,
      background = bg,
      onBackground = onSurface,
      surface = surface,
      onSurface = onSurface,
      surfaceVariant = surfaceVar,
      onSurfaceVariant = onSurfaceVar,
      outline = outline,
      outlineVariant = outlineVar,
      surfaceDim = hslColor(h1, surfaceSat, 0.05f),
      surfaceBright = hslColor(h1, surfaceSat, 0.22f + tint * 0.03f),
      surfaceContainerLowest = hslColor(h1, surfaceSat, 0.045f),
      surfaceContainerLow = hslColor(h1, surfaceSat, 0.105f + tint * 0.02f),
      surfaceContainer = hslColor(h1, surfaceSat, 0.135f + tint * 0.025f),
      surfaceContainerHigh = hslColor(h1, surfaceSat, 0.17f + tint * 0.03f),
      surfaceContainerHighest = hslColor(h1, surfaceSat, 0.21f + tint * 0.035f),
    )
  } else {
    val primary = hslColor(h1, (sat * (0.72f + vib * 0.25f)), 0.39f + vib * 0.05f)
    val primaryContainer = hslColor(h1, (sat * (0.75f + vib * 0.20f)), 0.90f - vib * 0.04f)
    val onPrimaryContainer = hslColor(h1, (sat * 0.92f), 0.13f)

    val secondary = hslColor(h2, (sat * 0.38f), 0.42f)
    val secondaryContainer = hslColor(h2, (sat * 0.48f), 0.90f)
    val onSecondaryContainer = hslColor(h2, (sat * 0.60f), 0.14f)

    val tertiary = hslColor(h3, (sat * 0.58f), 0.42f)
    val tertiaryContainer = hslColor(h3, (sat * 0.68f), 0.90f)
    val onTertiaryContainer = hslColor(h3, (sat * 0.78f), 0.14f)

    val bg = hslColor(h1, surfaceSat, 0.985f - tint * 0.02f)
    val onSurface = hslColor(h1, (surfaceSat * 0.55f), 0.11f)
    val onSurfaceVar = hslColor(h1, (surfaceSat * 0.45f), 0.30f)
    val surfaceVar = hslColor(h1, (surfaceSat * 0.70f), 0.89f - tint * 0.03f)
    val outline = hslColor(h1, (surfaceSat * 0.45f), 0.48f)
    val outlineVar = hslColor(h1, (surfaceSat * 0.60f), 0.78f)

    lightColorScheme(
      primary = primary,
      onPrimary = contrastTextColor(primary, Color.White, Color(0xFF101218)),
      primaryContainer = primaryContainer,
      onPrimaryContainer = onPrimaryContainer,
      secondary = secondary,
      onSecondary = contrastTextColor(secondary, Color.White, Color(0xFF101218)),
      secondaryContainer = secondaryContainer,
      onSecondaryContainer = onSecondaryContainer,
      tertiary = tertiary,
      onTertiary = contrastTextColor(tertiary, Color.White, Color(0xFF101218)),
      tertiaryContainer = tertiaryContainer,
      onTertiaryContainer = onTertiaryContainer,
      background = bg,
      onBackground = onSurface,
      surface = bg,
      onSurface = onSurface,
      surfaceVariant = surfaceVar,
      onSurfaceVariant = onSurfaceVar,
      outline = outline,
      outlineVariant = outlineVar,
      surfaceDim = hslColor(h1, surfaceSat, 0.87f - tint * 0.03f),
      surfaceBright = bg,
      surfaceContainerLowest = Color.White,
      surfaceContainerLow = hslColor(h1, surfaceSat, 0.96f - tint * 0.025f),
      surfaceContainer = hslColor(h1, surfaceSat, 0.94f - tint * 0.03f),
      surfaceContainerHigh = hslColor(h1, surfaceSat, 0.915f - tint * 0.035f),
      surfaceContainerHighest = hslColor(h1, surfaceSat, 0.89f - tint * 0.04f),
    )
  }
}

fun ColorScheme.harmonizedWithBrand(brandArgb: Long, dark: Boolean): ColorScheme {
  val hsl = FloatArray(3)
  ColorUtils.colorToHSL((brandArgb or 0xFF000000L).toInt(), hsl)
  // Avoid near-achromatic colors overriding primary accents completely
  if (hsl[1] < 0.08f) return this
  val brandPalette = CustomMaterialYouPalette(
    id = "chameleon",
    name = "Camaleón",
    primaryHue = hsl[0],
    secondaryHue = (hsl[0] + 28f) % 360f,
    saturation = hsl[1].coerceIn(0.32f, 0.86f),
    surfaceTint = 0.25f,
    vibrancy = 0.62f,
  )
  val brandScheme = buildCustomPaletteColorScheme(brandPalette, dark = dark)
  val blendedPrimary = lerp(primary, brandScheme.primary, 0.72f)
  val blendedPrimaryContainer = lerp(primaryContainer, brandScheme.primaryContainer, 0.70f)
  val blendedSecondaryContainer = lerp(secondaryContainer, brandScheme.secondaryContainer, 0.50f)
  return copy(
    primary = blendedPrimary,
    onPrimary = contrastTextColor(blendedPrimary, Color.White, Color(0xFF101218)),
    primaryContainer = blendedPrimaryContainer,
    onPrimaryContainer = contrastTextColor(
      blendedPrimaryContainer,
      Color(0xFFF6F6FC),
      Color(0xFF10131C),
    ),
    secondary = lerp(secondary, brandScheme.secondary, 0.55f),
    secondaryContainer = blendedSecondaryContainer,
    onSecondaryContainer = contrastTextColor(
      blendedSecondaryContainer,
      Color(0xFFF5F6FA),
      Color(0xFF12141C),
    ),
    surfaceContainerLow = lerp(surfaceContainerLow, brandScheme.surfaceContainerLow, 0.45f),
    surfaceContainer = lerp(surfaceContainer, brandScheme.surfaceContainer, 0.45f),
    surfaceContainerHigh = lerp(surfaceContainerHigh, brandScheme.surfaceContainerHigh, 0.45f),
    surfaceContainerHighest = lerp(surfaceContainerHighest, brandScheme.surfaceContainerHighest, 0.40f),
  )
}

fun CustomMaterialYouPalette.previewPrimaryColor(): Color =
  hslColor(primaryHue, saturation.coerceIn(0.35f, 0.95f), 0.52f)

fun CustomMaterialYouPalette.previewContainerColor(): Color =
  hslColor(primaryHue, saturation.coerceIn(0.25f, 0.90f), 0.88f)

fun hueNameInSpanish(hue: Float): String {
  val normalized = ((hue % 360f) + 360f) % 360f
  return when (normalized.roundToInt()) {
    in 0..17, in 345..360 -> "Carmesí"
    in 18..42 -> "Terracota"
    in 43..65 -> "Ámbar"
    in 66..95 -> "Lima"
    in 96..152 -> "Esmeralda"
    in 153..188 -> "Menta"
    in 189..218 -> "Cian"
    in 219..252 -> "Cobalto"
    in 253..288 -> "Amatista"
    in 289..344 -> "Magenta"
    else -> "Tonal"
  }
}
