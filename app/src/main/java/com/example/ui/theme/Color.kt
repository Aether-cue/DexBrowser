package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.MaterialYouSeed

// Indigo-cobalt default tonal palette (Material You style)
val KomaPrimaryLight = Color(0xFF3649A8)
val KomaOnPrimaryLight = Color(0xFFFFFFFF)
val KomaPrimaryContainerLight = Color(0xFFDDE1FF)
val KomaOnPrimaryContainerLight = Color(0xFF00115A)

val KomaSecondaryLight = Color(0xFF565D78)
val KomaOnSecondaryLight = Color(0xFFFFFFFF)
val KomaSecondaryContainerLight = Color(0xFFDAE1FE)
val KomaOnSecondaryContainerLight = Color(0xFF131B32)

val KomaTertiaryLight = Color(0xFF965921)
val KomaOnTertiaryLight = Color(0xFFFFFFFF)
val KomaTertiaryContainerLight = Color(0xFFFFDCC4)
val KomaOnTertiaryContainerLight = Color(0xFF321600)

val KomaBackgroundLight = Color(0xFFFAF8FF)
val KomaOnBackgroundLight = Color(0xFF191B23)
val KomaSurfaceLight = Color(0xFFFAF8FF)
val KomaOnSurfaceLight = Color(0xFF191B23)
val KomaSurfaceVariantLight = Color(0xFFE3E1EE)
val KomaOnSurfaceVariantLight = Color(0xFF454652)
val KomaOutlineLight = Color(0xFF767683)
val KomaOutlineVariantLight = Color(0xFFC6C5D3)
val KomaSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val KomaSurfaceContainerLowLight = Color(0xFFF3F2FA)
val KomaSurfaceContainerLight = Color(0xFFEDECF4)
val KomaSurfaceContainerHighLight = Color(0xFFE7E7EF)
val KomaSurfaceContainerHighestLight = Color(0xFFE2E1E9)

// Dark palette
val KomaPrimaryDark = Color(0xFFB8C4FF)
val KomaOnPrimaryDark = Color(0xFF0A1D78)
val KomaPrimaryContainerDark = Color(0xFF203390)
val KomaOnPrimaryContainerDark = Color(0xFFDDE1FF)

val KomaSecondaryDark = Color(0xFFBEC6E3)
val KomaOnSecondaryDark = Color(0xFF283048)
val KomaSecondaryContainerDark = Color(0xFF3E4660)
val KomaOnSecondaryContainerDark = Color(0xFFDAE1FE)

val KomaTertiaryDark = Color(0xFFFFB780)
val KomaOnTertiaryDark = Color(0xFF502700)
val KomaTertiaryContainerDark = Color(0xFF743F0B)
val KomaOnTertiaryContainerDark = Color(0xFFFFDCC4)

val KomaBackgroundDark = Color(0xFF11131A)
val KomaOnBackgroundDark = Color(0xFFE2E1E9)
val KomaSurfaceDark = Color(0xFF11131A)
val KomaOnSurfaceDark = Color(0xFFE2E1E9)
val KomaSurfaceVariantDark = Color(0xFF454652)
val KomaOnSurfaceVariantDark = Color(0xFFC6C5D3)
val KomaOutlineDark = Color(0xFF90909D)
val KomaOutlineVariantDark = Color(0xFF454652)
val KomaSurfaceContainerLowestDark = Color(0xFF0C0E15)
val KomaSurfaceContainerLowDark = Color(0xFF191B23)
val KomaSurfaceContainerDark = Color(0xFF1D1F27)
val KomaSurfaceContainerHighDark = Color(0xFF272A32)
val KomaSurfaceContainerHighestDark = Color(0xFF32343D)

// Private browsing subtle plum/slate palette
val PrivatePrimary = Color(0xFFD6B8FF)
val PrivateOnPrimary = Color(0xFF381663)
val PrivatePrimaryContainer = Color(0xFF4E2D7A)
val PrivateOnPrimaryContainer = Color(0xFFECDCFF)
val PrivateSecondary = Color(0xFFC9C0D8)
val PrivateSecondaryContainer = Color(0xFF453D52)
val PrivateOnSecondaryContainer = Color(0xFFE6DCF5)
val PrivateSurface = Color(0xFF16131E)
val PrivateSurfaceLow = Color(0xFF1E1A28)
val PrivateSurfaceContainer = Color(0xFF241F30)
val PrivateSurfaceHigh = Color(0xFF2F293D)
val PrivateSurfaceHighest = Color(0xFF3A334B)
val PrivateOnSurface = Color(0xFFE9E2F1)
val PrivateOnSurfaceVariant = Color(0xFFC9C0D5)
val PrivateOutline = Color(0xFF938B9F)
val PrivateOutlineVariant = Color(0xFF494354)

fun seedColorScheme(seed: MaterialYouSeed, dark: Boolean): ColorScheme = when (seed) {
  MaterialYouSeed.SYSTEM,
  MaterialYouSeed.INDIGO,
  -> if (dark) {
    darkColorScheme(
      primary = KomaPrimaryDark,
      onPrimary = KomaOnPrimaryDark,
      primaryContainer = KomaPrimaryContainerDark,
      onPrimaryContainer = KomaOnPrimaryContainerDark,
      secondary = KomaSecondaryDark,
      onSecondary = KomaOnSecondaryDark,
      secondaryContainer = KomaSecondaryContainerDark,
      onSecondaryContainer = KomaOnSecondaryContainerDark,
      tertiary = KomaTertiaryDark,
      onTertiary = KomaOnTertiaryDark,
      tertiaryContainer = KomaTertiaryContainerDark,
      onTertiaryContainer = KomaOnTertiaryContainerDark,
      background = KomaBackgroundDark,
      onBackground = KomaOnBackgroundDark,
      surface = KomaSurfaceDark,
      onSurface = KomaOnSurfaceDark,
      surfaceVariant = KomaSurfaceVariantDark,
      onSurfaceVariant = KomaOnSurfaceVariantDark,
      outline = KomaOutlineDark,
      outlineVariant = KomaOutlineVariantDark,
      surfaceDim = KomaSurfaceContainerLowestDark,
      surfaceBright = Color(0xFF363842),
      surfaceContainerLowest = KomaSurfaceContainerLowestDark,
      surfaceContainerLow = KomaSurfaceContainerLowDark,
      surfaceContainer = KomaSurfaceContainerDark,
      surfaceContainerHigh = KomaSurfaceContainerHighDark,
      surfaceContainerHighest = KomaSurfaceContainerHighestDark,
    )
  } else {
    lightColorScheme(
      primary = KomaPrimaryLight,
      onPrimary = KomaOnPrimaryLight,
      primaryContainer = KomaPrimaryContainerLight,
      onPrimaryContainer = KomaOnPrimaryContainerLight,
      secondary = KomaSecondaryLight,
      onSecondary = KomaOnSecondaryLight,
      secondaryContainer = KomaSecondaryContainerLight,
      onSecondaryContainer = KomaOnSecondaryContainerLight,
      tertiary = KomaTertiaryLight,
      onTertiary = KomaOnTertiaryLight,
      tertiaryContainer = KomaTertiaryContainerLight,
      onTertiaryContainer = KomaOnTertiaryContainerLight,
      background = KomaBackgroundLight,
      onBackground = KomaOnBackgroundLight,
      surface = KomaSurfaceLight,
      onSurface = KomaOnSurfaceLight,
      surfaceVariant = KomaSurfaceVariantLight,
      onSurfaceVariant = KomaOnSurfaceVariantLight,
      outline = KomaOutlineLight,
      outlineVariant = KomaOutlineVariantLight,
      surfaceDim = Color(0xFFDAD9E3),
      surfaceBright = KomaSurfaceLight,
      surfaceContainerLowest = KomaSurfaceContainerLowestLight,
      surfaceContainerLow = KomaSurfaceContainerLowLight,
      surfaceContainer = KomaSurfaceContainerLight,
      surfaceContainerHigh = KomaSurfaceContainerHighLight,
      surfaceContainerHighest = KomaSurfaceContainerHighestLight,
    )
  }

  MaterialYouSeed.SAGE -> if (dark) {
    darkColorScheme(
      primary = Color(0xFF9CD5AF),
      onPrimary = Color(0xFF00391F),
      primaryContainer = Color(0xFF1D5134),
      onPrimaryContainer = Color(0xFFB7F1CA),
      secondary = Color(0xFFB8CCB9),
      onSecondary = Color(0xFF243427),
      secondaryContainer = Color(0xFF3A4B3D),
      onSecondaryContainer = Color(0xFFD4E8D5),
      tertiary = Color(0xFFA2CEDC),
      onTertiary = Color(0xFF013641),
      tertiaryContainer = Color(0xFF204D58),
      onTertiaryContainer = Color(0xFFBEEAF8),
      background = Color(0xFF101411),
      onBackground = Color(0xFFE0E4DE),
      surface = Color(0xFF101411),
      onSurface = Color(0xFFE0E4DE),
      surfaceVariant = Color(0xFF414942),
      onSurfaceVariant = Color(0xFFC1C9C0),
      outline = Color(0xFF8B938B),
      outlineVariant = Color(0xFF414942),
      surfaceDim = Color(0xFF0B0F0C),
      surfaceBright = Color(0xFF353A36),
      surfaceContainerLowest = Color(0xFF0B0F0C),
      surfaceContainerLow = Color(0xFF181D19),
      surfaceContainer = Color(0xFF1C211D),
      surfaceContainerHigh = Color(0xFF262B27),
      surfaceContainerHighest = Color(0xFF313632),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF356847),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFB7F1CA),
      onPrimaryContainer = Color(0xFF002110),
      secondary = Color(0xFF516354),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFD4E8D5),
      onSecondaryContainer = Color(0xFF0F1F13),
      tertiary = Color(0xFF396571),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFBEEAF8),
      onTertiaryContainer = Color(0xFF001F27),
      background = Color(0xFFF6FBF4),
      onBackground = Color(0xFF181D19),
      surface = Color(0xFFF6FBF4),
      onSurface = Color(0xFF181D19),
      surfaceVariant = Color(0xFFDDE5DC),
      onSurfaceVariant = Color(0xFF414942),
      outline = Color(0xFF717971),
      outlineVariant = Color(0xFFC1C9C0),
      surfaceDim = Color(0xFFD7DCD5),
      surfaceBright = Color(0xFFF6FBF4),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFF0F5EE),
      surfaceContainer = Color(0xFFEAEFE8),
      surfaceContainerHigh = Color(0xFFE5EAE3),
      surfaceContainerHighest = Color(0xFFDFE4DD),
    )
  }

  MaterialYouSeed.TERRACOTTA -> if (dark) {
    darkColorScheme(
      primary = Color(0xFFFFB4A1),
      onPrimary = Color(0xFF5C190B),
      primaryContainer = Color(0xFF7B301F),
      onPrimaryContainer = Color(0xFFFFDAD2),
      secondary = Color(0xFFE7BDB4),
      onSecondary = Color(0xFF442A24),
      secondaryContainer = Color(0xFF5D3F39),
      onSecondaryContainer = Color(0xFFFFDAD2),
      tertiary = Color(0xFFDCC48C),
      onTertiary = Color(0xFF3D2E04),
      tertiaryContainer = Color(0xFF554519),
      onTertiaryContainer = Color(0xFFF9E0A6),
      background = Color(0xFF1A110F),
      onBackground = Color(0xFFF1DFDB),
      surface = Color(0xFF1A110F),
      onSurface = Color(0xFFF1DFDB),
      surfaceVariant = Color(0xFF534340),
      onSurfaceVariant = Color(0xFFD8C2BD),
      outline = Color(0xFFA08C88),
      outlineVariant = Color(0xFF534340),
      surfaceDim = Color(0xFF140C0B),
      surfaceBright = Color(0xFF423735),
      surfaceContainerLowest = Color(0xFF140C0B),
      surfaceContainerLow = Color(0xFF231917),
      surfaceContainer = Color(0xFF271D1B),
      surfaceContainerHigh = Color(0xFF322825),
      surfaceContainerHighest = Color(0xFF3D3230),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF9E422E),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFFFDAD2),
      onPrimaryContainer = Color(0xFF3D0700),
      secondary = Color(0xFF77564F),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFFFDAD2),
      onSecondaryContainer = Color(0xFF2C1510),
      tertiary = Color(0xFF6E5C2E),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFF9E0A6),
      onTertiaryContainer = Color(0xFF251A00),
      background = Color(0xFFFFF8F6),
      onBackground = Color(0xFF231917),
      surface = Color(0xFFFFF8F6),
      onSurface = Color(0xFF231917),
      surfaceVariant = Color(0xFFF5DDD8),
      onSurfaceVariant = Color(0xFF534340),
      outline = Color(0xFF85736F),
      outlineVariant = Color(0xFFD8C2BD),
      surfaceDim = Color(0xFFE8D6D2),
      surfaceBright = Color(0xFFFFF8F6),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFFFF0ED),
      surfaceContainer = Color(0xFFFCEAE6),
      surfaceContainerHigh = Color(0xFFF7E4E0),
      surfaceContainerHighest = Color(0xFFF1DFDB),
    )
  }

  MaterialYouSeed.OCEAN -> if (dark) {
    darkColorScheme(
      primary = Color(0xFF7BD2EE),
      onPrimary = Color(0xFF003544),
      primaryContainer = Color(0xFF004E62),
      onPrimaryContainer = Color(0xFFB7EAFF),
      secondary = Color(0xFFB3CAD5),
      onSecondary = Color(0xFF1D333C),
      secondaryContainer = Color(0xFF344A53),
      onSecondaryContainer = Color(0xFFCFE6F1),
      tertiary = Color(0xFFC4C3EA),
      onTertiary = Color(0xFF2C2D4D),
      tertiaryContainer = Color(0xFF434465),
      onTertiaryContainer = Color(0xFFE1E0FF),
      background = Color(0xFF0E1417),
      onBackground = Color(0xFFDDE3E7),
      surface = Color(0xFF0E1417),
      onSurface = Color(0xFFDDE3E7),
      surfaceVariant = Color(0xFF3F484D),
      onSurfaceVariant = Color(0xFFBFC8CD),
      outline = Color(0xFF899297),
      outlineVariant = Color(0xFF3F484D),
      surfaceDim = Color(0xFF090F12),
      surfaceBright = Color(0xFF343A3D),
      surfaceContainerLowest = Color(0xFF090F12),
      surfaceContainerLow = Color(0xFF171D20),
      surfaceContainer = Color(0xFF1B2124),
      surfaceContainerHigh = Color(0xFF252B2E),
      surfaceContainerHighest = Color(0xFF303639),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF006780),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFB7EAFF),
      onPrimaryContainer = Color(0xFF001F29),
      secondary = Color(0xFF4C626C),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFCFE6F1),
      onSecondaryContainer = Color(0xFF071E27),
      tertiary = Color(0xFF5A5B7E),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFE1E0FF),
      onTertiaryContainer = Color(0xFF171837),
      background = Color(0xFFF5FAFD),
      onBackground = Color(0xFF171D20),
      surface = Color(0xFFF5FAFD),
      onSurface = Color(0xFF171D20),
      surfaceVariant = Color(0xFFDCE4E8),
      onSurfaceVariant = Color(0xFF40484C),
      outline = Color(0xFF70787D),
      outlineVariant = Color(0xFFBFC8CD),
      surfaceDim = Color(0xFFD6DBE0),
      surfaceBright = Color(0xFFF5FAFD),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEFF4F7),
      surfaceContainer = Color(0xFFEAEFF2),
      surfaceContainerHigh = Color(0xFFE4E9EC),
      surfaceContainerHighest = Color(0xFFDDE3E7),
    )
  }

  MaterialYouSeed.AMETHYST -> if (dark) {
    darkColorScheme(
      primary = Color(0xFFD6BAFF),
      onPrimary = Color(0xFF3E1C6D),
      primaryContainer = Color(0xFF563486),
      onPrimaryContainer = Color(0xFFECDCFF),
      secondary = Color(0xFFCEC2DB),
      onSecondary = Color(0xFF352D40),
      secondaryContainer = Color(0xFF4C4358),
      onSecondaryContainer = Color(0xFFEADEF8),
      tertiary = Color(0xFFF1B8C9),
      onTertiary = Color(0xFF4B2533),
      tertiaryContainer = Color(0xFF643B49),
      onTertiaryContainer = Color(0xFFFFD9E3),
      background = Color(0xFF151218),
      onBackground = Color(0xFFE7E0E8),
      surface = Color(0xFF151218),
      onSurface = Color(0xFFE7E0E8),
      surfaceVariant = Color(0xFF49454E),
      onSurfaceVariant = Color(0xFFCBC4CF),
      outline = Color(0xFF948E99),
      outlineVariant = Color(0xFF49454E),
      surfaceDim = Color(0xFF100D13),
      surfaceBright = Color(0xFF3B383F),
      surfaceContainerLowest = Color(0xFF100D13),
      surfaceContainerLow = Color(0xFF1D1A21),
      surfaceContainer = Color(0xFF211E25),
      surfaceContainerHigh = Color(0xFF2C2930),
      surfaceContainerHighest = Color(0xFF37333B),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF6E4B9F),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFECDCFF),
      onPrimaryContainer = Color(0xFF270057),
      secondary = Color(0xFF645B70),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFEADEF8),
      onSecondaryContainer = Color(0xFF1F182A),
      tertiary = Color(0xFF7F5261),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFFFD9E3),
      onTertiaryContainer = Color(0xFF32101E),
      background = Color(0xFFFEF7FF),
      onBackground = Color(0xFF1D1A21),
      surface = Color(0xFFFEF7FF),
      onSurface = Color(0xFF1D1A21),
      surfaceVariant = Color(0xFFE7E0EB),
      onSurfaceVariant = Color(0xFF49454E),
      outline = Color(0xFF7A757F),
      outlineVariant = Color(0xFFCBC4CF),
      surfaceDim = Color(0xFFDED8E0),
      surfaceBright = Color(0xFFFEF7FF),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFF8F1FA),
      surfaceContainer = Color(0xFFF2ECF4),
      surfaceContainerHigh = Color(0xFFECE6EE),
      surfaceContainerHighest = Color(0xFFE7E0E8),
    )
  }

  MaterialYouSeed.AMBER -> if (dark) {
    darkColorScheme(
      primary = Color(0xFFF7BC48),
      onPrimary = Color(0xFF432C00),
      primaryContainer = Color(0xFF604100),
      onPrimaryContainer = Color(0xFFFFDEA4),
      secondary = Color(0xFFDBC3A0),
      onSecondary = Color(0xFF3C2E16),
      secondaryContainer = Color(0xFF54442A),
      onSecondaryContainer = Color(0xFFF8DFBB),
      tertiary = Color(0xFFB3CE9E),
      onTertiary = Color(0xFF203613),
      tertiaryContainer = Color(0xFF364D27),
      onTertiaryContainer = Color(0xFFCFEBB9),
      background = Color(0xFF17130B),
      onBackground = Color(0xFFEBE1D4),
      surface = Color(0xFF17130B),
      onSurface = Color(0xFFEBE1D4),
      surfaceVariant = Color(0xFF4D4639),
      onSurfaceVariant = Color(0xFFD0C5B4),
      outline = Color(0xFF999080),
      outlineVariant = Color(0xFF4D4639),
      surfaceDim = Color(0xFF120E07),
      surfaceBright = Color(0xFF3E382F),
      surfaceContainerLowest = Color(0xFF120E07),
      surfaceContainerLow = Color(0xFF1F1B13),
      surfaceContainer = Color(0xFF241F17),
      surfaceContainerHigh = Color(0xFF2F2920),
      surfaceContainerHighest = Color(0xFF3A342B),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF7E5700),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFFFDEA4),
      onPrimaryContainer = Color(0xFF281900),
      secondary = Color(0xFF6E5C40),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFF8DFBB),
      onSecondaryContainer = Color(0xFF261904),
      tertiary = Color(0xFF4D653D),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFCFEBB9),
      onTertiaryContainer = Color(0xFF0C2002),
      background = Color(0xFFFFF8F2),
      onBackground = Color(0xFF1F1B13),
      surface = Color(0xFFFFF8F2),
      onSurface = Color(0xFF1F1B13),
      surfaceVariant = Color(0xFFEDE1CF),
      onSurfaceVariant = Color(0xFF4D4639),
      outline = Color(0xFF7F7667),
      outlineVariant = Color(0xFFD0C5B4),
      surfaceDim = Color(0xFFE3D8CA),
      surfaceBright = Color(0xFFFFF8F2),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFFAF2E7),
      surfaceContainer = Color(0xFFF5ECE1),
      surfaceContainerHigh = Color(0xFFEFE6DC),
      surfaceContainerHighest = Color(0xFFEBE1D4),
    )
  }

  MaterialYouSeed.TEAL -> if (dark) {
    darkColorScheme(
      primary = Color(0xFF82D6C2),
      onPrimary = Color(0xFF00382E),
      primaryContainer = Color(0xFF005144),
      onPrimaryContainer = Color(0xFF9EF2DE),
      secondary = Color(0xFFB1CCC4),
      onSecondary = Color(0xFF1C352F),
      secondaryContainer = Color(0xFF334B45),
      onSecondaryContainer = Color(0xFFCDE8E0),
      tertiary = Color(0xFFACC9E6),
      onTertiary = Color(0xFF123249),
      tertiaryContainer = Color(0xFF2B4961),
      onTertiaryContainer = Color(0xFFCBE6FF),
      background = Color(0xFF0E1513),
      onBackground = Color(0xFFDDE4E1),
      surface = Color(0xFF0E1513),
      onSurface = Color(0xFFDDE4E1),
      surfaceVariant = Color(0xFF3F4946),
      onSurfaceVariant = Color(0xFFBFC9C4),
      outline = Color(0xFF89938F),
      outlineVariant = Color(0xFF3F4946),
      surfaceDim = Color(0xFF0A100E),
      surfaceBright = Color(0xFF343B38),
      surfaceContainerLowest = Color(0xFF0A100E),
      surfaceContainerLow = Color(0xFF161D1B),
      surfaceContainer = Color(0xFF1A211F),
      surfaceContainerHigh = Color(0xFF252B29),
      surfaceContainerHighest = Color(0xFF303634),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFF006D5B),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFF9EF2DE),
      onPrimaryContainer = Color(0xFF00201A),
      secondary = Color(0xFF4A635C),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFCDE8E0),
      onSecondaryContainer = Color(0xFF06201A),
      tertiary = Color(0xFF43617A),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFCBE6FF),
      onTertiaryContainer = Color(0xFF001D32),
      background = Color(0xFFF4FBF8),
      onBackground = Color(0xFF161D1B),
      surface = Color(0xFFF4FBF8),
      onSurface = Color(0xFF161D1B),
      surfaceVariant = Color(0xFFDBE5E0),
      onSurfaceVariant = Color(0xFF3F4946),
      outline = Color(0xFF6F7976),
      outlineVariant = Color(0xFFBFC9C4),
      surfaceDim = Color(0xFFD5DCD9),
      surfaceBright = Color(0xFFF4FBF8),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEEF5F2),
      surfaceContainer = Color(0xFFE9EFEC),
      surfaceContainerHigh = Color(0xFFE3EAE7),
      surfaceContainerHighest = Color(0xFFDDE4E1),
    )
  }

  MaterialYouSeed.ROSE -> if (dark) {
    darkColorScheme(
      primary = Color(0xFFFFB0C9),
      onPrimary = Color(0xFF630A35),
      primaryContainer = Color(0xFF81244C),
      onPrimaryContainer = Color(0xFFFFD9E3),
      secondary = Color(0xFFE4BDC8),
      onSecondary = Color(0xFF432932),
      secondaryContainer = Color(0xFF5B3F48),
      onSecondaryContainer = Color(0xFFFFD9E3),
      tertiary = Color(0xFFEFBD94),
      onTertiary = Color(0xFF472A0C),
      tertiaryContainer = Color(0xFF613F20),
      onTertiaryContainer = Color(0xFFFFDCC1),
      background = Color(0xFF191114),
      onBackground = Color(0xFFEFDFE3),
      surface = Color(0xFF191114),
      onSurface = Color(0xFFEFDFE3),
      surfaceVariant = Color(0xFF514347),
      onSurfaceVariant = Color(0xFFD6C2C7),
      outline = Color(0xFF9E8C91),
      outlineVariant = Color(0xFF514347),
      surfaceDim = Color(0xFF130C0E),
      surfaceBright = Color(0xFF403639),
      surfaceContainerLowest = Color(0xFF130C0E),
      surfaceContainerLow = Color(0xFF22191C),
      surfaceContainer = Color(0xFF261D20),
      surfaceContainerHigh = Color(0xFF31272A),
      surfaceContainerHighest = Color(0xFF3C3235),
    )
  } else {
    lightColorScheme(
      primary = Color(0xFFB33B6B),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFFFD9E3),
      onPrimaryContainer = Color(0xFF3E001E),
      secondary = Color(0xFF74565F),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFFFD9E3),
      onSecondaryContainer = Color(0xFF2B151C),
      tertiary = Color(0xFF7B5736),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFFFDCC1),
      onTertiaryContainer = Color(0xFF2D1600),
      background = Color(0xFFFFF8F8),
      onBackground = Color(0xFF22191C),
      surface = Color(0xFFFFF8F8),
      onSurface = Color(0xFF22191C),
      surfaceVariant = Color(0xFFF3DDE2),
      onSurfaceVariant = Color(0xFF514347),
      outline = Color(0xFF837377),
      outlineVariant = Color(0xFFD6C2C7),
      surfaceDim = Color(0xFFE7D6DA),
      surfaceBright = Color(0xFFFFF8F8),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFFFF0F3),
      surfaceContainer = Color(0xFFFAEAEF),
      surfaceContainerHigh = Color(0xFFF5E4E8),
      surfaceContainerHighest = Color(0xFFEFDFE3),
    )
  }
}
