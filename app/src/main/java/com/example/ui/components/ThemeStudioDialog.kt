package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.CustomMaterialYouPalette
import com.example.data.KomaSpace
import com.example.data.MaterialYouSeed
import com.example.ui.theme.buildCustomPaletteColorScheme
import com.example.ui.theme.hueNameInSpanish
import com.example.ui.theme.previewPrimaryColor
import java.util.UUID

@Composable
fun ThemeStudioDialog(
  initialPalettes: List<CustomMaterialYouPalette>,
  activePaletteId: String?,
  isDarkPreview: Boolean,
  onSavePalettes: (palettes: List<CustomMaterialYouPalette>, activeId: String?) -> Unit,
  onDismiss: () -> Unit,
) {
  var palettes by remember(initialPalettes) {
    mutableStateOf(
      if (initialPalettes.isNotEmpty()) {
        initialPalettes.take(CustomMaterialYouPalette.MAX_CUSTOM_PALETTES)
      } else {
        listOf(
          CustomMaterialYouPalette(
            id = UUID.randomUUID().toString(),
            name = "Mi paleta 1",
          ),
        )
      },
    )
  }
  var selectedId by remember(activePaletteId, palettes) {
    mutableStateOf(activePaletteId?.takeIf { id -> palettes.any { it.id == id } } ?: palettes.first().id)
  }
  val editing = remember(palettes, selectedId) {
    palettes.find { it.id == selectedId } ?: palettes.first()
  }

  var nameInput by remember(editing.id) { mutableStateOf(editing.name) }
  var primaryHue by remember(editing.id) { mutableFloatStateOf(editing.primaryHue) }
  var secondaryHue by remember(editing.id) { mutableFloatStateOf(editing.secondaryHue) }
  var saturation by remember(editing.id) { mutableFloatStateOf(editing.saturation) }
  var surfaceTint by remember(editing.id) { mutableFloatStateOf(editing.surfaceTint) }
  var vibrancy by remember(editing.id) { mutableFloatStateOf(editing.vibrancy) }

  fun syncCurrentEditsIntoList(): List<CustomMaterialYouPalette> {
    val updated = editing.copy(
      name = nameInput.trim().ifBlank { hueNameInSpanish(primaryHue) },
      primaryHue = primaryHue,
      secondaryHue = secondaryHue,
      saturation = saturation,
      surfaceTint = surfaceTint,
      vibrancy = vibrancy,
    )
    return palettes.map { if (it.id == updated.id) updated else it }
  }

  val livePalette = remember(editing.id, nameInput, primaryHue, secondaryHue, saturation, surfaceTint, vibrancy) {
    editing.copy(
      name = nameInput.trim().ifBlank { "Vista previa" },
      primaryHue = primaryHue,
      secondaryHue = secondaryHue,
      saturation = saturation,
      surfaceTint = surfaceTint,
      vibrancy = vibrancy,
    )
  }
  val previewScheme = remember(livePalette, isDarkPreview) {
    buildCustomPaletteColorScheme(livePalette, dark = isDarkPreview)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = { Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = {
      Text(com.example.ui.localizedUiText("Studio Material You (${palettes.size}/${CustomMaterialYouPalette.MAX_CUSTOM_PALETTES})"))
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 460.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Palette slots row (up to 3)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          palettes.forEach { pal ->
            val isSel = pal.id == selectedId
            FilterChip(
              selected = isSel,
              onClick = {
                palettes = syncCurrentEditsIntoList()
                selectedId = pal.id
              },
              leadingIcon = {
                Box(
                  modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(pal.previewPrimaryColor()),
                )
              },
              label = { Text(pal.name, style = MaterialTheme.typography.labelMedium) },
            )
          }
          if (palettes.size < CustomMaterialYouPalette.MAX_CUSTOM_PALETTES) {
            OutlinedButton(
              onClick = {
                val synced = syncCurrentEditsIntoList()
                val newPal = CustomMaterialYouPalette(
                  id = UUID.randomUUID().toString(),
                  name = "Paleta ${synced.size + 1}",
                  primaryHue = ((primaryHue + 90f) % 360f),
                  secondaryHue = ((secondaryHue + 90f) % 360f),
                )
                palettes = synced + newPal
                selectedId = newPal.id
              },
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("Nueva"))
            }
          }
        }

        // Live preview card using previewScheme
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = previewScheme.surface,
          border = BorderStroke(1.dp, previewScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = livePalette.name,
                style = MaterialTheme.typography.titleSmall,
                color = previewScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                  previewScheme.primary,
                  previewScheme.secondary,
                  previewScheme.tertiary,
                  previewScheme.primaryContainer,
                ).forEach { c ->
                  Box(
                    modifier = Modifier
                      .size(14.dp)
                      .clip(CircleShape)
                      .background(c)
                      .border(0.5.dp, previewScheme.outline, CircleShape),
                  )
                }
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = previewScheme.primary,
              ) {
                Text(
                  text = com.example.ui.localizedUiText("Botón principal"),
                  style = MaterialTheme.typography.labelMedium,
                  color = previewScheme.onPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = previewScheme.secondaryContainer,
              ) {
                Text(
                  text = com.example.ui.localizedUiText("Contenedor"),
                  style = MaterialTheme.typography.labelMedium,
                  color = previewScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text(com.example.ui.localizedUiText("Nombre de la paleta")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
          )
          if (palettes.size > 1) {
            IconButton(
              onClick = {
                val filtered = palettes.filterNot { it.id == selectedId }
                palettes = filtered
                selectedId = filtered.first().id
              },
            ) {
              Icon(
                Icons.Filled.Delete,
                contentDescription = com.example.ui.localizedUiText("Eliminar paleta"),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }

        StudioSlider("Tono principal (${com.example.ui.localizedUiText(hueNameInSpanish(primaryHue))})", primaryHue, 0f..360f) {
          primaryHue = it
        }
        StudioSlider("Tono secundario (${com.example.ui.localizedUiText(hueNameInSpanish(secondaryHue))})", secondaryHue, 0f..360f) {
          secondaryHue = it
        }
        StudioSlider("Saturación (${(saturation * 100).toInt()}%)", saturation, 0.20f..0.96f) {
          saturation = it
        }
        StudioSlider("Tinte de superficie (${(surfaceTint * 100).toInt()}%)", surfaceTint, 0f..0.80f) {
          surfaceTint = it
        }
        StudioSlider("Intensidad Material You (${(vibrancy * 100).toInt()}%)", vibrancy, 0.20f..1f) {
          vibrancy = it
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val finalPalettes = syncCurrentEditsIntoList()
          onSavePalettes(finalPalettes, selectedId)
          onDismiss()
        },
      ) {
        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(com.example.ui.localizedUiText("Guardar y usar"))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(
          onClick = {
            val finalPalettes = syncCurrentEditsIntoList()
            onSavePalettes(finalPalettes, null)
            onDismiss()
          },
        ) {
          Text(com.example.ui.localizedUiText("Usar sistema"))
        }
        TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cancelar")) }
      }
    },
  )
}

@Composable
private fun StudioSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Text(
      text = com.example.ui.localizedUiText(label),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpaceEditorDialog(
  initialSpace: KomaSpace?,
  customPalettes: List<CustomMaterialYouPalette>,
  canDelete: Boolean,
  onSave: (name: String, iconKey: String, seed: MaterialYouSeed, customPaletteId: String?) -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember(initialSpace) { mutableStateOf(initialSpace?.name.orEmpty()) }
  var seed by remember(initialSpace) { mutableStateOf(initialSpace?.seed ?: MaterialYouSeed.SYSTEM) }
  var customPaletteId by remember(initialSpace) { mutableStateOf(initialSpace?.customPaletteId) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = { Icon(Icons.Filled.Workspaces, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = { Text(com.example.ui.localizedUiText(if (initialSpace == null) "Nuevo espacio" else "Editar espacio")) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 400.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(com.example.ui.localizedUiText("Nombre del espacio")) },
          placeholder = { Text(com.example.ui.localizedUiText("Trabajo, Estudio, Gaming…")) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Text(com.example.ui.localizedUiText("Paleta propia del espacio"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          MaterialYouSeed.entries.forEach { s ->
            FilterChip(
              selected = customPaletteId == null && seed == s,
              onClick = {
                customPaletteId = null
                seed = s
              },
              label = { Text(com.example.ui.localizedUiText(s.label), style = MaterialTheme.typography.labelSmall) },
            )
          }
          customPalettes.forEach { pal ->
            FilterChip(
              selected = customPaletteId == pal.id,
              onClick = { customPaletteId = pal.id },
              leadingIcon = {
                Box(
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(pal.previewPrimaryColor()),
                )
              },
              label = { Text(pal.name, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(name.trim().ifBlank { "Espacio" }, "workspaces", seed, customPaletteId)
          onDismiss()
        },
        enabled = name.isNotBlank() || initialSpace != null,
      ) {
        Text(com.example.ui.localizedUiText("Guardar"))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (canDelete && initialSpace != null) {
          TextButton(
            onClick = {
              onDelete()
              onDismiss()
            },
          ) {
            Text(com.example.ui.localizedUiText("Eliminar"), color = MaterialTheme.colorScheme.error)
          }
        }
        TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cancelar")) }
      }
    },
  )
}
