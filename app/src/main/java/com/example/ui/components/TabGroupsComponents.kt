package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TabGroup
import com.example.data.TabGroupColor
import com.example.data.TabState

@Composable
fun TabGroupFilterStrip(
  groups: List<TabGroup>,
  laneTabs: List<TabState>,
  selectedGroupId: String?,
  onSelectGroup: (String?) -> Unit,
  onCreateGroupClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    item(key = "grp_all") {
      FilterChip(
        selected = selectedGroupId == null,
        onClick = { onSelectGroup(null) },
        label = { Text(com.example.ui.localizedUiText("Todas (${laneTabs.size})"), style = MaterialTheme.typography.labelMedium) },
        modifier = Modifier.testTag("tab_group_chip_all"),
      )
    }
    items(groups, key = { it.id }) { group ->
      val count = laneTabs.count { it.groupId == group.id }
      val dotColor = Color(group.color().hex)
      FilterChip(
        selected = selectedGroupId == group.id,
        onClick = { onSelectGroup(if (selectedGroupId == group.id) null else group.id) },
        leadingIcon = {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(dotColor),
          )
        },
        label = {
          Text(
            text = com.example.ui.localizedUiText("${group.name} ($count)"),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        modifier = Modifier.testTag("tab_group_chip_${group.id}"),
      )
    }
    item(key = "grp_add") {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .height(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onCreateGroupClick)
          .testTag("tab_group_create_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Filled.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = com.example.ui.localizedUiText("Grupo"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
fun TabGroupEditorDialog(
  title: String,
  initialName: String,
  initialColorIndex: Int,
  showDelete: Boolean,
  onSave: (name: String, colorIndex: Int) -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var nameDraft by remember(initialName) { mutableStateOf(initialName) }
  var selectedColor by remember(initialColorIndex) { mutableIntStateOf(initialColorIndex) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = { Text(com.example.ui.localizedUiText(title), style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = nameDraft,
          onValueChange = { nameDraft = it },
          label = { Text(com.example.ui.localizedUiText("Nombre del grupo")) },
          placeholder = { Text(com.example.ui.localizedUiText("Ej: Trabajo, Estudio, Compras")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("tab_group_name_input"),
        )
        Text(
          text = com.example.ui.localizedUiText("Color"),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          TabGroupColor.entries.forEachIndexed { idx, preset ->
            val isSelected = idx == selectedColor
            Box(
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(preset.hex))
                .border(
                  width = if (isSelected) 3.dp else 0.dp,
                  color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                  shape = CircleShape,
                )
                .clickable { selectedColor = idx },
              contentAlignment = Alignment.Center,
            ) {
              if (isSelected) {
                Icon(
                  Icons.Filled.Check,
                  contentDescription = com.example.ui.localizedUiText(preset.label),
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
        if (showDelete) {
          TextButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Eliminar grupo (conserva pestañas)"), color = MaterialTheme.colorScheme.error)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(nameDraft.trim().ifBlank { "Grupo" }, selectedColor) },
      ) {
        Text(com.example.ui.localizedUiText("Guardar"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cancelar")) }
    },
  )
}

@Composable
fun AssignTabGroupDialog(
  tab: TabState,
  groups: List<TabGroup>,
  onAssign: (String?) -> Unit,
  onCreateNewGroup: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = {
      Text(
        text = com.example.ui.localizedUiText("Mover a grupo"),
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = tab.title.ifBlank { com.example.ui.localizedUiText("Nueva pestaña") },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        // Ungrouped option
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (tab.groupId == null) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
          },
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              onAssign(null)
              onDismiss()
            },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(com.example.ui.localizedUiText("Sin grupo"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (tab.groupId == null) {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }
        }
        groups.forEach { group ->
          val selected = tab.groupId == group.id
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (selected) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onAssign(group.id)
                onDismiss()
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(Color(group.color().hex)),
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = group.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                modifier = Modifier.weight(1f),
              )
              if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
        Spacer(Modifier.height(4.dp))
        TextButton(
          onClick = {
            onDismiss()
            onCreateNewGroup()
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(com.example.ui.localizedUiText("Crear nuevo grupo"))
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cerrar")) }
    },
  )
}
