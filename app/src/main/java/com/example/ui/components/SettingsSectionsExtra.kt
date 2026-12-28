package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnimationSpeed
import com.example.data.AutoplayPolicy
import com.example.data.BrowserSettings
import com.example.data.CornerStyle
import com.example.data.CustomMaterialYouPalette
import com.example.data.DesktopWallpaperPreset
import com.example.data.ExternalAppBehavior
import com.example.data.KomaSpace
import com.example.data.MaterialYouSeed
import com.example.data.TranslateLanguageOption
import com.example.data.UiDensity
import com.example.data.WorkspaceStore
import com.example.ui.theme.previewPrimaryColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpacesSettingsCard(
  spaces: List<KomaSpace>,
  activeSpaceId: String,
  customPalettes: List<CustomMaterialYouPalette>,
  onSwitchSpace: (String) -> Unit,
  onCreateSpace: (name: String, iconKey: String, seed: MaterialYouSeed, customPaletteId: String?) -> Unit,
  onUpdateSpace: (id: String, name: String, iconKey: String, seed: MaterialYouSeed, customPaletteId: String?) -> Unit,
  onDeleteSpace: (String) -> Unit,
) {
  var showCreate by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<KomaSpace?>(null) }

  ExtraSectionCard(title = "Espacios de trabajo (${spaces.size}/${WorkspaceStore.MAX_SPACES})", icon = Icons.Filled.Workspaces) {
    Text(
      text = com.example.ui.localizedUiText("Separa pestañas, favoritos y paleta de color por contexto (Personal o los que crees)."),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      spaces.forEach { sp ->
        val selected = sp.id == activeSpaceId
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSwitchSpace(sp.id) },
        ) {
          Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = sp.name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
              )
              val palLabel = sp.customPaletteId?.let { id -> customPalettes.find { it.id == id }?.name } ?: com.example.ui.localizedUiText(sp.seed.label)
              Text(
                text = com.example.ui.localizedUiText("Paleta: $palLabel"),
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) {
                  MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }
            IconButton(onClick = { editing = sp }) {
              Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar ${sp.name}"), modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
    if (spaces.size < WorkspaceStore.MAX_SPACES) {
      Spacer(Modifier.height(10.dp))
      FilledTonalButton(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(com.example.ui.localizedUiText("Crear nuevo espacio"))
      }
    }
  }

  if (showCreate) {
    SpaceEditorDialog(
      initialSpace = null,
      customPalettes = customPalettes,
      canDelete = false,
      onSave = onCreateSpace,
      onDelete = {},
      onDismiss = { showCreate = false },
    )
  }
  editing?.let { sp ->
    SpaceEditorDialog(
      initialSpace = sp,
      customPalettes = customPalettes,
      canDelete = sp.id != KomaSpace.DEFAULT_SPACE_ID,
      onSave = { n, ik, s, cp -> onUpdateSpace(sp.id, n, ik, s, cp) },
      onDelete = { onDeleteSpace(sp.id) },
      onDismiss = { editing = null },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedCustomizationSettingsCard(
  settings: BrowserSettings,
  onOpenThemeStudio: () -> Unit,
  onSelectCustomPalette: (String?) -> Unit,
  onChameleonChange: (Boolean) -> Unit,
  onCornerStyleChange: (CornerStyle) -> Unit,
  onUiDensityChange: (UiDensity) -> Unit,
  onAnimationSpeedChange: (AnimationSpeed) -> Unit,
  onHapticChange: (Boolean) -> Unit,
  onCustomGreetingChange: (String) -> Unit,
  onShowFavoritesChange: (Boolean) -> Unit,
  onShowWebAppsChange: (Boolean) -> Unit,
  onShowShortcutsChange: (Boolean) -> Unit,
) {
  var greetingInput by remember(settings.customNewTabGreeting) { mutableStateOf(settings.customNewTabGreeting) }

  ExtraSectionCard(title = "Personalización avanzada y Studio", icon = Icons.Filled.Palette) {
    Text(
      text = com.example.ui.localizedUiText("Tus paletas personalizadas (${settings.customPalettes.size}/${CustomMaterialYouPalette.MAX_CUSTOM_PALETTES})"),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(6.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      settings.customPalettes.forEach { pal ->
        val active = settings.activeCustomPaletteId == pal.id
        FilterChip(
          selected = active,
          onClick = { onSelectCustomPalette(if (active) null else pal.id) },
          leadingIcon = {
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(pal.previewPrimaryColor()))
          },
          label = { Text(pal.name) },
        )
      }
      OutlinedButton(onClick = onOpenThemeStudio) {
        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(com.example.ui.localizedUiText("Abrir Studio (hasta 3)"))
      }
    }

    ExtraDivider()
    ExtraToggleRow(
      title = "Modo Camaleón Material You",
      subtitle = "Armoniza el navegador con el color de marca del sitio que visitas",
      checked = settings.chameleonMaterialYou,
      onCheckedChange = onChameleonChange,
    )
    ExtraToggleRow(
      title = "Respuesta háptica en gestos",
      subtitle = "Vibración sutil al cambiar pestañas, botones y acciones",
      checked = settings.hapticFeedbackEnabled,
      onCheckedChange = onHapticChange,
    )

    ExtraDivider()
    Text(com.example.ui.localizedUiText("Estilo de esquinas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      CornerStyle.entries.forEach { style ->
        FilterChip(
          selected = settings.cornerStyle == style,
          onClick = { onCornerStyleChange(style) },
          label = { Text(com.example.ui.localizedUiText(style.label)) },
        )
      }
    }

    Spacer(Modifier.height(8.dp))
    Text(com.example.ui.localizedUiText("Densidad de interfaz"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      UiDensity.entries.forEach { density ->
        FilterChip(
          selected = settings.uiDensity == density,
          onClick = { onUiDensityChange(density) },
          label = { Text(com.example.ui.localizedUiText(density.label)) },
        )
      }
    }

    Spacer(Modifier.height(8.dp))
    Text(com.example.ui.localizedUiText("Velocidad de animaciones"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AnimationSpeed.entries.forEach { speed ->
        FilterChip(
          selected = settings.animationSpeed == speed,
          onClick = { onAnimationSpeedChange(speed) },
          label = { Text(com.example.ui.localizedUiText(speed.label)) },
        )
      }
    }

    ExtraDivider()
    Row(verticalAlignment = Alignment.CenterVertically) {
      OutlinedTextField(
        value = greetingInput,
        onValueChange = { greetingInput = it },
        label = { Text(com.example.ui.localizedUiText("Título en Nueva pestaña (vacío = DexBrowser)")) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(6.dp))
      TextButton(onClick = { onCustomGreetingChange(greetingInput) }) {
        Text(com.example.ui.localizedUiText("Aplicar"))
      }
    }
    ExtraToggleRow(
      title = "Mostrar favoritos en inicio",
      subtitle = "Cuadrícula de accesos rápidos en Nueva pestaña",
      checked = settings.showNewTabFavorites,
      onCheckedChange = onShowFavoritesChange,
    )
    ExtraToggleRow(
      title = "Mostrar apps web en inicio",
      subtitle = "Tira de aplicaciones web instaladas",
      checked = settings.showNewTabWebApps,
      onCheckedChange = onShowWebAppsChange,
    )
    ExtraToggleRow(
      title = "Mostrar botones de biblioteca",
      subtitle = "Accesos a Marcadores, Historial, Descargas y Ajustes",
      checked = settings.showNewTabShortcuts,
      onCheckedChange = onShowShortcutsChange,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslationAndMediaSettingsCard(
  settings: BrowserSettings,
  onPreferredTranslateLangChange: (String) -> Unit,
  onAutoplayPolicyChange: (AutoplayPolicy) -> Unit,
  onAutoEnterPipChange: (Boolean) -> Unit,
) {
  ExtraSectionCard(title = "Traducción y multimedia", icon = Icons.Filled.Translate) {
    Text(com.example.ui.localizedUiText("Idioma destino de traducción"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TranslateLanguageOption.entries.forEach { lang ->
        FilterChip(
          selected = settings.preferredTranslateLang == lang.code,
          onClick = { onPreferredTranslateLangChange(lang.code) },
          label = { Text(com.example.ui.localizedUiText(lang.label)) },
        )
      }
    }

    ExtraDivider()
    Text(com.example.ui.localizedUiText("Reproducción automática (Autoplay)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AutoplayPolicy.entries.forEach { policy ->
        FilterChip(
          selected = settings.autoplayPolicy == policy,
          onClick = { onAutoplayPolicyChange(policy) },
          label = { Text(com.example.ui.localizedUiText(policy.label)) },
        )
      }
    }
    ExtraToggleRow(
      title = "Picture-in-Picture automático",
      subtitle = "Activa ventana flotante al salir si hay vídeo reproduciéndose",
      checked = settings.autoEnterPip,
      onCheckedChange = onAutoEnterPipChange,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExternalAppsAndRulesSettingsCard(
  settings: BrowserSettings,
  siteRuleCount: Int,
  onGlobalPrivacyControlChange: (Boolean) -> Unit,
  onBlockThirdPartyCookiesChange: (Boolean) -> Unit,
  onAutoClearCacheOnExitChange: (Boolean) -> Unit,
  onAutoClearCookiesOnExitChange: (Boolean) -> Unit,
  onAutoClearHistoryOnExitChange: (Boolean) -> Unit,
  onExternalAppBehaviorChange: (ExternalAppBehavior) -> Unit,
  onBlockExternalInDesktopChange: (Boolean) -> Unit,
  onOpenSiteRulesManager: () -> Unit,
) {
  ExtraSectionCard(title = "Privacidad avanzada, Play Store y reglas", icon = Icons.Filled.Security) {
    ExtraToggleRow(
      title = "Global Privacy Control (GPC)",
      subtitle = "Solicita legalmente a las webs no vender ni compartir tus datos",
      checked = settings.globalPrivacyControl,
      onCheckedChange = onGlobalPrivacyControlChange,
    )
    ExtraToggleRow(
      title = "Bloquear cookies de terceros",
      subtitle = "Aísla rastreadores entre sitios mediante particionamiento",
      checked = settings.blockThirdPartyCookies,
      onCheckedChange = onBlockThirdPartyCookiesChange,
    )
    ExtraToggleRow(
      title = "Limpiar caché al salir",
      subtitle = "Libera archivos temporales al cerrar o salir de DexBrowser",
      checked = settings.autoClearCacheOnExit,
      onCheckedChange = onAutoClearCacheOnExitChange,
    )
    ExtraToggleRow(
      title = "Limpiar cookies al salir",
      subtitle = "Cierra sesiones automáticamente al salir de la app",
      checked = settings.autoClearCookiesOnExit,
      onCheckedChange = onAutoClearCookiesOnExitChange,
    )
    ExtraToggleRow(
      title = "Limpiar historial al salir",
      subtitle = "Borra el historial visitado al salir de la aplicación",
      checked = settings.autoClearHistoryOnExit,
      onCheckedChange = onAutoClearHistoryOnExitChange,
    )

    ExtraDivider()
    Text(com.example.ui.localizedUiText("Apertura de Play Store y apps externas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ExternalAppBehavior.entries.forEach { behavior ->
        FilterChip(
          selected = settings.externalAppBehavior == behavior,
          onClick = { onExternalAppBehaviorChange(behavior) },
          label = { Text(com.example.ui.localizedUiText(behavior.label)) },
        )
      }
    }
    ExtraToggleRow(
      title = "Bloquear Play Store y apps en modo escritorio",
      subtitle = "Evita que enlaces de páginas abran la Play Store o apps externas cuando trabajas en ventanas",
      checked = settings.blockExternalAppsInDesktopMode,
      onCheckedChange = onBlockExternalInDesktopChange,
    )

    Spacer(Modifier.height(8.dp))
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onOpenSiteRulesManager),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(com.example.ui.localizedUiText("Permisos y reglas por sitio ($siteRuleCount)"), style = MaterialTheme.typography.bodyLarge)
          Text(
            text = com.example.ui.localizedUiText("Exclusiones de Play Store (preguntar, por tiempo o permanente), cámara, JS y zoom"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopAndDownloadsSettingsCard(
  settings: BrowserSettings,
  onDesktopModeEnabledChange: (Boolean) -> Unit,
  onBlockExternalInDesktopChange: (Boolean) -> Unit = {},
  onWallpaperChange: (DesktopWallpaperPreset) -> Unit = {},
  onCustomWallpaperSelected: (String?) -> Unit = {},
  onShowDexFilesToolChange: (Boolean) -> Unit = {},
  onRepeatOnboarding: () -> Unit = {},
  onWifiWarningChange: (Boolean) -> Unit,
  onMaxConcurrentDownloadsChange: (Int) -> Unit,
  onForceEnableZoomChange: (Boolean) -> Unit,
) {
  val context = LocalContext.current
  val wallpaperPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      onCustomWallpaperSelected(uri.toString())
    }
  }

  ExtraSectionCard(title = "Modo escritorio Dex, descargas y accesibilidad", icon = Icons.Filled.WebAsset) {
    ExtraToggleRow(
      title = "Modo escritorio Dex",
      subtitle = "Ventanas flotantes, pantalla dividida y espacios de trabajo. Desactívalo para volver al navegador móvil normal.",
      checked = settings.desktopModeEnabled,
      onCheckedChange = onDesktopModeEnabledChange,
    )
    ExtraToggleRow(
      title = "No abrir apps externas ni Play Store en Dex",
      subtitle = "Mantiene enlaces externos, intent:// y Play Store dentro de DexBrowser mientras trabajas en modo escritorio.",
      checked = settings.blockExternalAppsInDesktopMode,
      onCheckedChange = onBlockExternalInDesktopChange,
    )
    ExtraDivider()
    Text(
      text = com.example.ui.localizedUiText("Ícono de la app según el modo"),
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    )
    Text(
      text = com.example.ui.localizedUiText("Al salir o cerrar DexBrowser, el ícono del lanzador cambia automáticamente a Monitor Dex (si dejaste Modo Dex activo) o a Planeta Orbital (si estás en Modo Normal)."),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(10.dp))
    ModeIconOverviewRow(desktopModeEnabled = settings.desktopModeEnabled)
    ExtraDivider()
    ExtraToggleRow(
      title = "Mostrar gestor Archivos en Dex",
      subtitle = "Explorador completo de almacenamiento interno, Descargas y carpetas con operaciones de archivo",
      checked = settings.showDexFilesTool,
      onCheckedChange = onShowDexFilesToolChange,
    )
    Spacer(Modifier.height(6.dp))
    Text(com.example.ui.localizedUiText("Fondo de escritorio Dex"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      DesktopWallpaperPreset.entries
        .filter { it != DesktopWallpaperPreset.CUSTOM_PHOTO }
        .forEach { preset ->
          FilterChip(
            selected = settings.desktopWallpaper == preset,
            onClick = { onWallpaperChange(preset) },
            label = { Text(com.example.ui.localizedUiText(preset.label)) },
          )
        }
      FilterChip(
        selected = settings.desktopWallpaper == DesktopWallpaperPreset.CUSTOM_PHOTO,
        onClick = {
          wallpaperPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
          )
        },
        label = { Text(com.example.ui.localizedUiText("Foto propia")) },
        leadingIcon = { Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp)) },
      )
    }
    Spacer(Modifier.height(6.dp))
    OutlinedButton(
      onClick = onRepeatOnboarding,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text(com.example.ui.localizedUiText("Repetir guía de inicio"))
    }
    ExtraDivider()
    ExtraToggleRow(
      title = "Avisar al descargar sin Wi-Fi",
      subtitle = "Pide confirmación antes de iniciar descargas con datos móviles",
      checked = settings.wifiOnlyDownloadWarning,
      onCheckedChange = onWifiWarningChange,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Text(com.example.ui.localizedUiText("Descargas simultáneas (${settings.maxConcurrentDownloads})"), style = MaterialTheme.typography.bodyLarge)
      }
    }
    Slider(
      value = settings.maxConcurrentDownloads.toFloat(),
      onValueChange = { onMaxConcurrentDownloadsChange(it.toInt().coerceIn(1, 4)) },
      valueRange = 1f..4f,
      steps = 2,
    )
    ExtraDivider()
    ExtraToggleRow(
      title = "Forzar zoom en todos los sitios",
      subtitle = "Permite pellizcar para ampliar incluso en webs que bloquean el escalado",
      checked = settings.forceEnableZoom,
      onCheckedChange = onForceEnableZoomChange,
    )
  }
}

@Composable
private fun ExtraSectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(
        animationSpec = spring(
          dampingRatio = 0.82f,
          stiffness = Spring.StiffnessMediumLow,
        ),
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = com.example.ui.localizedUiText(title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun ExtraDivider() {
  HorizontalDivider(
    modifier = Modifier.padding(vertical = 6.dp),
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
  )
}

@Composable
private fun ExtraToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(com.example.ui.localizedUiText(title), style = MaterialTheme.typography.bodyLarge)
      Text(
        com.example.ui.localizedUiText(subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.width(12.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
