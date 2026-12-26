package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.AnimationSpeed
import com.example.data.CornerStyle
import com.example.data.CustomMaterialYouPalette
import com.example.data.MaterialYouSeed
import com.example.data.ThemeMode
import com.example.data.UiDensity

val LocalUiDensity = compositionLocalOf { UiDensity.STANDARD }
val LocalCornerStyle = compositionLocalOf { CornerStyle.SOFT }

private val KomaPrivateColorScheme = darkColorScheme(
  primary = PrivatePrimary,
  onPrimary = PrivateOnPrimary,
  primaryContainer = PrivatePrimaryContainer,
  onPrimaryContainer = PrivateOnPrimaryContainer,
  secondary = PrivateSecondary,
  onSecondary = PrivateOnPrimary,
  secondaryContainer = PrivateSecondaryContainer,
  onSecondaryContainer = PrivateOnSecondaryContainer,
  tertiary = KomaTertiaryDark,
  onTertiary = KomaOnTertiaryDark,
  background = PrivateSurface,
  onBackground = PrivateOnSurface,
  surface = PrivateSurface,
  onSurface = PrivateOnSurface,
  surfaceVariant = PrivateSurfaceHigh,
  onSurfaceVariant = PrivateOnSurfaceVariant,
  outline = PrivateOutline,
  outlineVariant = PrivateOutlineVariant,
  surfaceDim = PrivateSurface,
  surfaceBright = PrivateSurfaceHighest,
  surfaceContainerLowest = PrivateSurface,
  surfaceContainerLow = PrivateSurfaceLow,
  surfaceContainer = PrivateSurfaceContainer,
  surfaceContainerHigh = PrivateSurfaceHigh,
  surfaceContainerHighest = PrivateSurfaceHighest,
)

fun komaShapesFor(cornerStyle: CornerStyle): Shapes = Shapes(
  small = RoundedCornerShape(cornerStyle.smallDp.dp),
  medium = RoundedCornerShape(cornerStyle.mediumDp.dp),
  large = RoundedCornerShape(cornerStyle.largeDp.dp),
  extraLarge = RoundedCornerShape(cornerStyle.extraLargeDp.dp),
)

val KomaShapes = komaShapesFor(CornerStyle.SOFT)

private fun ColorScheme.withAmoledSurfaces(): ColorScheme = copy(
  background = Color.Black,
  surface = Color.Black,
  surfaceDim = Color.Black,
  surfaceBright = Color(0xFF282B33),
  surfaceContainerLowest = Color.Black,
  surfaceContainerLow = Color(0xFF0B0D11),
  surfaceContainer = Color(0xFF12141A),
  surfaceContainerHigh = Color(0xFF1B1D24),
  surfaceContainerHighest = Color(0xFF242730),
  outlineVariant = Color(0xFF333642),
)

@Composable
private fun animColor(target: Color, speed: AnimationSpeed, label: String): Color =
  animateColorAsState(
    targetValue = target,
    animationSpec = KomaMotion.adaptiveSpring(speed),
    label = label,
  ).value

@Composable
private fun animateColorScheme(target: ColorScheme, speed: AnimationSpeed): ColorScheme =
  if (speed == AnimationSpeed.REDUCED) {
    target
  } else {
    target.copy(
      primary = animColor(target.primary, speed, "m3_primary"),
      onPrimary = animColor(target.onPrimary, speed, "m3_on_primary"),
      primaryContainer = animColor(target.primaryContainer, speed, "m3_primary_c"),
      onPrimaryContainer = animColor(target.onPrimaryContainer, speed, "m3_on_primary_c"),
      secondary = animColor(target.secondary, speed, "m3_secondary"),
      onSecondary = animColor(target.onSecondary, speed, "m3_on_secondary"),
      secondaryContainer = animColor(target.secondaryContainer, speed, "m3_secondary_c"),
      onSecondaryContainer = animColor(target.onSecondaryContainer, speed, "m3_on_secondary_c"),
      tertiary = animColor(target.tertiary, speed, "m3_tertiary"),
      onTertiary = animColor(target.onTertiary, speed, "m3_on_tertiary"),
      tertiaryContainer = animColor(target.tertiaryContainer, speed, "m3_tertiary_c"),
      onTertiaryContainer = animColor(target.onTertiaryContainer, speed, "m3_on_tertiary_c"),
      background = animColor(target.background, speed, "m3_bg"),
      onBackground = animColor(target.onBackground, speed, "m3_on_bg"),
      surface = animColor(target.surface, speed, "m3_surface"),
      onSurface = animColor(target.onSurface, speed, "m3_on_surface"),
      surfaceVariant = animColor(target.surfaceVariant, speed, "m3_surface_var"),
      onSurfaceVariant = animColor(target.onSurfaceVariant, speed, "m3_on_surface_var"),
      outline = animColor(target.outline, speed, "m3_outline"),
      outlineVariant = animColor(target.outlineVariant, speed, "m3_outline_var"),
      surfaceDim = animColor(target.surfaceDim, speed, "m3_surface_dim"),
      surfaceBright = animColor(target.surfaceBright, speed, "m3_surface_bright"),
      surfaceContainerLowest = animColor(target.surfaceContainerLowest, speed, "m3_sc_lowest"),
      surfaceContainerLow = animColor(target.surfaceContainerLow, speed, "m3_sc_low"),
      surfaceContainer = animColor(target.surfaceContainer, speed, "m3_sc"),
      surfaceContainerHigh = animColor(target.surfaceContainerHigh, speed, "m3_sc_high"),
      surfaceContainerHighest = animColor(target.surfaceContainerHighest, speed, "m3_sc_highest"),
    )
  }

@Composable
fun KomaTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  dynamicColor: Boolean = true,
  materialYouSeed: MaterialYouSeed = MaterialYouSeed.SYSTEM,
  customPalette: CustomMaterialYouPalette? = null,
  chameleonBrandArgb: Long? = null,
  amoledBlack: Boolean = false,
  cornerStyle: CornerStyle = CornerStyle.SOFT,
  uiDensity: UiDensity = UiDensity.STANDARD,
  animationSpeed: AnimationSpeed = AnimationSpeed.EXPRESSIVE,
  isPrivate: Boolean = false,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val useDark = when (themeMode) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }

  val baseScheme = when {
    isPrivate -> KomaPrivateColorScheme
    customPalette != null -> buildCustomPaletteColorScheme(customPalette, dark = useDark)
    materialYouSeed == MaterialYouSeed.SYSTEM &&
      dynamicColor &&
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    else -> seedColorScheme(materialYouSeed, dark = useDark)
  }

  val chameleonScheme = if (!isPrivate && chameleonBrandArgb != null) {
    baseScheme.harmonizedWithBrand(chameleonBrandArgb, dark = useDark)
  } else {
    baseScheme
  }

  val targetScheme = if (!isPrivate && useDark && amoledBlack) {
    chameleonScheme.withAmoledSurfaces()
  } else {
    chameleonScheme
  }

  val view = LocalView.current
  val animatedScheme = if (view.isInEditMode) targetScheme else animateColorScheme(targetScheme, animationSpeed)

  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val isLightSurface = targetScheme.surface.luminance() > 0.5f
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = isLightSurface
      controller.isAppearanceLightNavigationBars = isLightSurface
    }
  }

  CompositionLocalProvider(
    LocalUiDensity provides uiDensity,
    LocalCornerStyle provides cornerStyle,
    LocalAnimationSpeed provides animationSpeed,
  ) {
    MaterialTheme(
      colorScheme = animatedScheme,
      typography = KomaTypography,
      shapes = komaShapesFor(cornerStyle),
      content = content,
    )
  }
}
