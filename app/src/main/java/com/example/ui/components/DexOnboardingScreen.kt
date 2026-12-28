package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BrowserSettings
import com.example.data.DesktopWallpaperPreset
import com.example.data.SearchEnginePreset
import com.example.ui.localizedUiText

@Composable
fun DexOnboardingScreen(
  currentSettings: BrowserSettings,
  onComplete: (
    useDexMode: Boolean,
    dynamicColor: Boolean,
    wallpaper: DesktopWallpaperPreset,
    searchEngineId: String,
    blockExternalInDex: Boolean,
    appLanguage: String,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  var step by remember { mutableIntStateOf(0) }
  var useDexMode by remember { mutableStateOf(currentSettings.desktopModeEnabled) }
  var dynamicColor by remember { mutableStateOf(currentSettings.dynamicColor) }
  var wallpaper by remember { mutableStateOf(currentSettings.desktopWallpaper) }
  var searchEngineId by remember { mutableStateOf(currentSettings.searchEngineId) }
  var blockExternalInDex by remember { mutableStateOf(currentSettings.blockExternalAppsInDesktopMode) }
  var appLanguage by remember { mutableStateOf(currentSettings.appLanguage) }

  val totalSteps = 4

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = modifier.fillMaxSize(),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      DexWallpaperBackground(
        preset = wallpaper,
        customWallpaperUri = currentSettings.customWallpaperUri,
        modifier = Modifier.fillMaxSize(),
      )

      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 16.dp)
          .widthIn(max = 760.dp)
          .align(Alignment.Center),
      ) {
        // Header + Skip
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = com.example.ui.localizedUiText("DexBrowser"),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          TextButton(
            onClick = {
              onComplete(useDexMode, dynamicColor, wallpaper, searchEngineId, blockExternalInDex, appLanguage)
            },
            modifier = Modifier.testTag("onboarding_skip_button"),
          ) {
            Text(com.example.ui.localizedUiText("Omitir"))
          }
        }

        LinearProgressIndicator(
          progress = { (step + 1).toFloat() / totalSteps.toFloat() },
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp)),
        )

        Spacer(Modifier.height(12.dp))

        // Main card
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          tonalElevation = 6.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "dex_onboarding_step",
          ) { currentStep ->
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              when (currentStep) {
                0 -> {
                  Text(
                    text = com.example.ui.localizedUiText("Bienvenido a DexBrowser"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Elige cómo quieres navegar: entorno de escritorio multitarea con ventanas flotantes o modo móvil clásico con acceso rápido a Archivos y Dex Store."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      text = localizedUiText("Idioma de la app"),
                      style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                      modifier = Modifier.horizontalScroll(rememberScrollState()),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      FilterChip(
                        selected = appLanguage == "auto",
                        onClick = { appLanguage = "auto" },
                        label = { Text(com.example.ui.localizedUiText("Auto")) },
                      )
                      FilterChip(
                        selected = appLanguage == "en",
                        onClick = { appLanguage = "en" },
                        label = { Text(com.example.ui.localizedUiText("English")) },
                      )
                      FilterChip(
                        selected = appLanguage == "es",
                        onClick = { appLanguage = "es" },
                        label = { Text(com.example.ui.localizedUiText("Español")) },
                      )
                      FilterChip(
                        selected = false,
                        onClick = {},
                        enabled = false,
                        label = { Text(localizedUiText("Chino · Próximamente")) },
                      )
                    }
                  }
                  OnboardingChoiceCard(
                    title = "Modo Escritorio Dex",
                    subtitle = "Ventanas flotantes, acoplamiento izquierda/derecha, barra de tareas y espacios de trabajo.",
                    icon = Icons.Filled.DesktopWindows,
                    selected = useDexMode,
                    onClick = { useDexMode = true },
                  )
                  OnboardingChoiceCard(
                    title = "Modo Móvil Clásico (Normal)",
                    subtitle = "Navegación tradicional en pantalla completa con grupos de pestañas, barra configurable y selector cómodo de archivos y carpetas.",
                    icon = Icons.Filled.PhoneAndroid,
                    selected = !useDexMode,
                    onClick = { useDexMode = false },
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Puedes cambiar entre Modo Dex y Modo Normal cuando quieras; el ícono de la app se adapta al modo que dejes activo."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                1 -> {
                  Text(
                    text = com.example.ui.localizedUiText("Estilo Material You y fondo"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Mira la vista previa del fondo en tiempo real detrás de esta tarjeta."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                      Column(modifier = Modifier.weight(1f)) {
                        Text(com.example.ui.localizedUiText("Color dinámico del sistema"), style = MaterialTheme.typography.titleSmall)
                        Text(
                          com.example.ui.localizedUiText("Adapta la interfaz al fondo de pantalla de Android."),
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Switch(checked = dynamicColor, onCheckedChange = { dynamicColor = it })
                    }
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(com.example.ui.localizedUiText("Fondo de escritorio Dex"), style = MaterialTheme.typography.labelLarge)
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopWallpaperPreset.entries
                      .filter { it != DesktopWallpaperPreset.CUSTOM_PHOTO }
                      .forEach { preset ->
                        OnboardingChoiceCard(
                          title = preset.label,
                          subtitle = preset.subtitle,
                          icon = Icons.Filled.Wallpaper,
                          selected = wallpaper == preset,
                          onClick = { wallpaper = preset },
                        )
                      }
                  }

                  Text(
                    text = com.example.ui.localizedUiText("Íconos automáticos según el modo"),
                    style = MaterialTheme.typography.labelLarge,
                  )
                  ModeIconOverviewRow(desktopModeEnabled = useDexMode)
                }

                2 -> {
                  Text(
                    text = com.example.ui.localizedUiText("Buscador y privacidad"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Configura tu motor de búsqueda y protege el flujo de escritorio."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(com.example.ui.localizedUiText("Motor de búsqueda"), style = MaterialTheme.typography.labelLarge)
                  }
                  Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    SearchEnginePreset.entries
                      .filter { it != SearchEnginePreset.CUSTOM }
                      .forEach { preset ->
                        FilterChip(
                          selected = searchEngineId == preset.id,
                          onClick = { searchEngineId = preset.id },
                          label = { Text(preset.displayName) },
                        )
                      }
                  }

                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                      Column(modifier = Modifier.weight(1f)) {
                        Text(com.example.ui.localizedUiText("Evitar redirecciones externas en Dex"), style = MaterialTheme.typography.titleSmall)
                        Text(
                          com.example.ui.localizedUiText("Impide que las páginas abran Play Store u otras apps cuando usas el modo escritorio."),
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Switch(checked = blockExternalInDex, onCheckedChange = { blockExternalInDex = it })
                    }
                  }
                }

                else -> {
                  Text(
                    text = com.example.ui.localizedUiText("Todo listo"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Tu espacio de trabajo en DexBrowser queda configurado así:"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  SummaryBullet(
                    "Entorno",
                    if (useDexMode) "Modo Escritorio Dex" else "Modo Móvil Clásico (Normal)",
                  )
                  SummaryBullet(
                    "Ícono al salir",
                    if (useDexMode) "Monitor Dex" else "Planeta Orbital",
                  )
                  SummaryBullet("Fondo", wallpaper.label)
                  SummaryBullet(
                    "Buscador",
                    SearchEnginePreset.entries.find { it.id == searchEngineId }?.displayName ?: "DuckDuckGo",
                  )
                  SummaryBullet(
                    "Apps externas en Dex",
                    if (blockExternalInDex) "Bloqueadas automáticamente" else "Preguntar según regla",
                  )
                  Text(
                    text = com.example.ui.localizedUiText("Tip: en Dex puedes abrir Dex Store para añadir Photopea, Excalidraw, GitHub o Antigravity con un toque."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))

        // Navigation row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (step > 0) {
            TextButton(onClick = { step -= 1 }) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Atrás"))
            }
          } else {
            Spacer(Modifier.width(1.dp))
          }

          if (step < totalSteps - 1) {
            Button(
              onClick = { step += 1 },
              modifier = Modifier.testTag("onboarding_next_button"),
            ) {
              Text(com.example.ui.localizedUiText("Siguiente"))
              Spacer(Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          } else {
            Button(
              onClick = {
                onComplete(useDexMode, dynamicColor, wallpaper, searchEngineId, blockExternalInDex, appLanguage)
              },
              modifier = Modifier.testTag("onboarding_finish_button"),
            ) {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(com.example.ui.localizedUiText("Abrir DexBrowser"))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingChoiceCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          com.example.ui.localizedUiText(title),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
          com.example.ui.localizedUiText(subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (selected) {
        Icon(
          Icons.Filled.Check,
          contentDescription = com.example.ui.localizedUiText("Seleccionado"),
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun SummaryBullet(label: String, value: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        com.example.ui.localizedUiText(label),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        com.example.ui.localizedUiText(value),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
