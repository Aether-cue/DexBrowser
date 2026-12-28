package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BoxModel
import com.example.data.InspectedElement

private val QUICK_CSS_PROPS = listOf(
  "color",
  "background-color",
  "font-size",
  "padding",
  "margin",
  "border-radius",
  "display",
  "opacity",
)

private val QUICK_COLOR_PRESETS = listOf(
  "#FFFFFF",
  "#111827",
  "#2563EB",
  "#16A34A",
  "#DC2626",
  "#F59E0B",
  "transparent",
)

@Composable
fun ElementDetailView(
  element: InspectedElement,
  onBackToTree: () -> Unit,
  onHighlightNode: (String) -> Unit,
  onToggleHide: (String) -> Unit,
  onDuplicate: (String) -> Unit,
  onDelete: (String) -> Unit,
  onEditStyle: (selector: String, prop: String, value: String, remove: Boolean) -> Unit,
  onEditAttribute: (selector: String, name: String, value: String, remove: Boolean) -> Unit,
  onEditText: (selector: String, text: String) -> Unit,
  onEditHtml: (selector: String, outerHtml: String) -> Unit,
) {
  val context = LocalContext.current
  var editingStyleProp by remember(element.selector) { mutableStateOf<Pair<String, String>?>(null) }
  var showAddStyleDialog by remember(element.selector) { mutableStateOf(false) }
  var editingAttr by remember(element.selector) { mutableStateOf<Pair<String, String>?>(null) }
  var showAddAttrDialog by remember(element.selector) { mutableStateOf(false) }
  var showBoxModel by remember { mutableStateOf(true) }
  var textDraft by remember(element.selector, element.textContent) { mutableStateOf(element.textContent) }
  var htmlEditing by remember(element.selector) { mutableStateOf(false) }
  var htmlDraft by remember(element.selector, element.outerHtml) { mutableStateOf(element.outerHtml) }

  val mergedStyles = remember(element.inlineStyles, element.styles) {
    val map = linkedMapOf<String, Pair<String, Boolean>>()
    element.inlineStyles.forEach { (k, v) -> map[k] = v to true }
    element.styles.forEach { (k, v) ->
      if (!map.containsKey(k)) map[k] = v to false
    }
    map.entries.toList()
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Top element header & selector breadcrumb
    item(key = "hdr") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBackToTree,
            modifier = Modifier.testTag("inspector_back_to_dom"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = com.example.ui.localizedUiText("Volver al árbol DOM"),
              modifier = Modifier.size(19.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = com.example.ui.localizedUiText("<${element.displayLabel}>"),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (element.isHidden) {
                Spacer(Modifier.width(6.dp))
                Text(
                  text = com.example.ui.localizedUiText("OCULTO"),
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
          IconButton(
            onClick = { copyToClipboard(context, "selector", element.selector) },
          ) {
            Icon(
              Icons.Filled.ContentCopy,
              contentDescription = com.example.ui.localizedUiText("Copiar selector CSS"),
              modifier = Modifier.size(18.dp),
            )
          }
        }

        // Selector path pill
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = element.selector,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 10.dp, vertical = 7.dp),
          )
        }

        // Quick action toolbar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ElementActionChip(
            icon = Icons.Filled.GpsFixed,
            label = "Resaltar",
            onClick = { onHighlightNode(element.selector) },
            testTag = "inspector_el_highlight",
          )
          ElementActionChip(
            icon = if (element.isHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            label = if (element.isHidden) "Mostrar" else "Ocultar",
            highlighted = element.isHidden,
            onClick = { onToggleHide(element.selector) },
            testTag = "inspector_el_hide",
          )
          ElementActionChip(
            icon = Icons.Filled.FileCopy,
            label = "Duplicar",
            onClick = { onDuplicate(element.selector) },
            testTag = "inspector_el_duplicate",
          )
          ElementActionChip(
            icon = Icons.Filled.Delete,
            label = "Eliminar",
            destructive = true,
            onClick = { onDelete(element.selector) },
            testTag = "inspector_el_delete",
          )
        }
      }
    }

    // Box Model visualizer
    item(key = "box_model") {
      InspectorSectionCard(
        title = "Modelo de caja",
        trailing = {
          TextButton(onClick = { showBoxModel = !showBoxModel }) {
            Text(com.example.ui.localizedUiText(if (showBoxModel) "Ocultar" else "Mostrar"), fontSize = 11.sp)
          }
        },
      ) {
        AnimatedVisibility(visible = showBoxModel) {
          BoxModelDiagram(
            box = element.boxModel,
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp, bottom = 4.dp),
          )
        }
      }
    }

    // Editable direct text content
    if (element.textContent.isNotEmpty() || element.tag in listOf("p", "h1", "h2", "h3", "h4", "h5", "h6", "a", "button", "span", "label", "li", "td", "th")) {
      item(key = "text_editor") {
        InspectorSectionCard(title = "Texto del elemento") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = textDraft,
              onValueChange = { textDraft = it },
              singleLine = false,
              maxLines = 3,
              placeholder = { Text(com.example.ui.localizedUiText("Escribe texto…"), fontSize = 12.sp) },
              textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              modifier = Modifier
                .weight(1f)
                .testTag("inspector_text_input"),
            )
            FilledTonalButton(
              onClick = { onEditText(element.selector, textDraft) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.testTag("inspector_text_apply"),
            ) {
              Icon(Icons.Filled.Check, contentDescription = com.example.ui.localizedUiText("Aplicar texto"), modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }

    // Editable CSS styles section
    item(key = "styles_card") {
      InspectorSectionCard(
        title = "Estilos CSS (${mergedStyles.size})",
        trailing = {
          TextButton(
            onClick = { showAddStyleDialog = true },
            modifier = Modifier.testTag("inspector_add_style"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Añadir"), fontSize = 12.sp)
          }
        },
      ) {
        // Quick CSS property pills
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          QUICK_CSS_PROPS.forEach { prop ->
            val currentVal = element.inlineStyles[prop] ?: element.styles[prop].orEmpty()
            AssistChip(
              onClick = { editingStyleProp = prop to currentVal },
              label = {
                Text(
                  text = prop,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 10.5.sp,
                )
              },
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          mergedStyles.forEachIndexed { idx, (prop, valueAndInline) ->
            val (value, isInline) = valueAndInline
            val swatchColor = remember(value) { parseCssColorForSwatch(value) }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                  if (isInline) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                  } else {
                    Color.Transparent
                  },
                )
                .clickable { editingStyleProp = prop to value }
                .padding(horizontal = 8.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = prop,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                fontWeight = if (isInline) FontWeight.Bold else FontWeight.Medium,
                color = if (isInline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (swatchColor != null) {
                Box(
                  modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(swatchColor)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
                )
                Spacer(Modifier.width(6.dp))
              }
              Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isInline) {
                Spacer(Modifier.width(4.dp))
                Box(
                  modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                )
              } else {
                Icon(
                  Icons.Filled.Edit,
                  contentDescription = com.example.ui.localizedUiText("Editar $prop"),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                  modifier = Modifier.size(13.dp),
                )
              }
            }
            if (idx < mergedStyles.lastIndex) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
            }
          }
        }
      }
    }

    // Editable attributes section
    item(key = "attrs_card") {
      InspectorSectionCard(
        title = "Atributos (${element.attributes.size})",
        trailing = {
          TextButton(
            onClick = { showAddAttrDialog = true },
            modifier = Modifier.testTag("inspector_add_attr"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Añadir"), fontSize = 12.sp)
          }
        },
      ) {
        if (element.attributes.isEmpty()) {
          Text(
            text = com.example.ui.localizedUiText("Sin atributos definidos. Pulsa Añadir para crear uno."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            element.attributes.entries.toList().forEach { (k, v) ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { editingAttr = k to v },
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = k,
                      fontFamily = FontFamily.Monospace,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                      text = v.ifEmpty { com.example.ui.localizedUiText("(vacío)") },
                      fontFamily = FontFamily.Monospace,
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    Icons.Filled.Edit,
                    contentDescription = com.example.ui.localizedUiText("Editar atributo $k"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Editable outerHTML
    if (element.outerHtml.isNotBlank()) {
      item(key = "html_card") {
        InspectorSectionCard(
          title = "Código HTML",
          trailing = {
            Row {
              IconButton(
                onClick = { copyToClipboard(context, "html", element.outerHtml) },
              ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = com.example.ui.localizedUiText("Copiar HTML"), modifier = Modifier.size(16.dp))
              }
              TextButton(
                onClick = {
                  htmlDraft = element.outerHtml
                  htmlEditing = !htmlEditing
                },
                modifier = Modifier.testTag("inspector_toggle_html_edit"),
              ) {
                Text(com.example.ui.localizedUiText(if (htmlEditing) "Cancelar" else "Editar"), fontSize = 12.sp)
              }
            }
          },
        ) {
          if (htmlEditing) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = htmlDraft,
                onValueChange = { htmlDraft = it },
                minLines = 4,
                maxLines = 10,
                textStyle = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("inspector_html_input"),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                FilledTonalButton(
                  onClick = {
                    onEditHtml(element.selector, htmlDraft)
                    htmlEditing = false
                  },
                  modifier = Modifier.testTag("inspector_html_apply"),
                ) {
                  Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(com.example.ui.localizedUiText("Aplicar HTML"))
                }
              }
            }
          } else {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = element.outerHtml,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                  .horizontalScroll(rememberScrollState())
                  .padding(10.dp),
              )
            }
          }
        }
      }
    }
  }

  // Edit existing CSS property dialog
  editingStyleProp?.let { (prop, initialVal) ->
    var valueDraft by remember(prop, initialVal) { mutableStateOf(initialVal) }
    val isInline = element.inlineStyles.containsKey(prop)
    val isColorProp = prop.contains("color") || prop == "background" || prop == "fill" || prop == "stroke"
    AlertDialog(
      onDismissRequest = { editingStyleProp = null },
      title = {
        Text(
          text = prop,
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.titleMedium,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = valueDraft,
            onValueChange = { valueDraft = it },
            label = { Text(com.example.ui.localizedUiText("Valor CSS")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
              onDone = {
                onEditStyle(element.selector, prop, valueDraft, false)
                editingStyleProp = null
              },
            ),
            modifier = Modifier.fillMaxWidth(),
          )
          if (isColorProp) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              QUICK_COLOR_PRESETS.forEach { preset ->
                val c = parseCssColorForSwatch(preset)
                Surface(
                  shape = CircleShape,
                  color = c ?: MaterialTheme.colorScheme.surfaceContainerHighest,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier
                    .size(32.dp)
                    .clickable { valueDraft = preset },
                ) {
                  if (preset == "transparent") {
                    Box(contentAlignment = Alignment.Center) {
                      Text(com.example.ui.localizedUiText("Ø"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                  }
                }
              }
            }
          }
          if (isInline) {
            TextButton(
              onClick = {
                onEditStyle(element.selector, prop, "", true)
                editingStyleProp = null
              },
            ) {
              Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(com.example.ui.localizedUiText("Quitar estilo en línea"))
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onEditStyle(element.selector, prop, valueDraft, false)
            editingStyleProp = null
          },
        ) {
          Text(com.example.ui.localizedUiText("Aplicar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { editingStyleProp = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Add new CSS rule dialog
  if (showAddStyleDialog) {
    var propName by remember { mutableStateOf("") }
    var propVal by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddStyleDialog = false },
      title = { Text(com.example.ui.localizedUiText("Añadir propiedad CSS")) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = propName,
            onValueChange = { propName = it },
            label = { Text(com.example.ui.localizedUiText("Propiedad (ej: background-color)")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = propVal,
            onValueChange = { propVal = it },
            label = { Text(com.example.ui.localizedUiText("Valor (ej: #ff0055)")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          enabled = propName.isNotBlank(),
          onClick = {
            onEditStyle(element.selector, propName.trim(), propVal.trim(), false)
            showAddStyleDialog = false
          },
        ) {
          Text(com.example.ui.localizedUiText("Aplicar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddStyleDialog = false }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Edit existing attribute dialog
  editingAttr?.let { (name, initialVal) ->
    var valueDraft by remember(name, initialVal) { mutableStateOf(initialVal) }
    AlertDialog(
      onDismissRequest = { editingAttr = null },
      title = {
        Text(
          text = com.example.ui.localizedUiText("Atributo: $name"),
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.titleMedium,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = valueDraft,
            onValueChange = { valueDraft = it },
            label = { Text(com.example.ui.localizedUiText("Valor")) },
            maxLines = 4,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
          TextButton(
            onClick = {
              onEditAttribute(element.selector, name, "", true)
              editingAttr = null
            },
          ) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Eliminar atributo"), color = MaterialTheme.colorScheme.error)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onEditAttribute(element.selector, name, valueDraft, false)
            editingAttr = null
          },
        ) {
          Text(com.example.ui.localizedUiText("Guardar"))
        }
      },
      dismissButton = {
        TextButton(onClick = { editingAttr = null }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }

  // Add new attribute dialog
  if (showAddAttrDialog) {
    var attrName by remember { mutableStateOf("") }
    var attrVal by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddAttrDialog = false },
      title = { Text(com.example.ui.localizedUiText("Añadir atributo HTML")) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = attrName,
            onValueChange = { attrName = it },
            label = { Text(com.example.ui.localizedUiText("Nombre (ej: class, data-test)")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = attrVal,
            onValueChange = { attrVal = it },
            label = { Text(com.example.ui.localizedUiText("Valor")) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          enabled = attrName.isNotBlank(),
          onClick = {
            onEditAttribute(element.selector, attrName.trim(), attrVal, false)
            showAddAttrDialog = false
          },
        ) {
          Text(com.example.ui.localizedUiText("Añadir"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddAttrDialog = false }) { Text(com.example.ui.localizedUiText("Cancelar")) }
      },
    )
  }
}

@Composable
private fun ElementActionChip(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  highlighted: Boolean = false,
  destructive: Boolean = false,
) {
  val bg = when {
    destructive -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    highlighted -> MaterialTheme.colorScheme.primaryContainer
    else -> MaterialTheme.colorScheme.surfaceContainerHigh
  }
  val fg = when {
    destructive -> MaterialTheme.colorScheme.onErrorContainer
    highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
    else -> MaterialTheme.colorScheme.onSurface
  }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(5.dp))
      Text(com.example.ui.localizedUiText(label), style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Medium)
    }
  }
}

@Composable
fun InspectorSectionCard(
  title: String,
  trailing: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = com.example.ui.localizedUiText(title),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
        if (trailing != null) trailing()
      }
      Spacer(Modifier.height(6.dp))
      content()
    }
  }
}

@Composable
private fun BoxModelDiagram(
  box: BoxModel,
  modifier: Modifier = Modifier,
) {
  val marginColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
  val borderColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
  val paddingColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
  val contentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
  val labelStyle = MaterialTheme.typography.labelSmall.copy(
    fontFamily = FontFamily.Monospace,
    fontSize = 9.5.sp,
    fontFeatureSettings = "tnum",
  )

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(marginColor)
      .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(com.example.ui.localizedUiText("margin"), style = labelStyle, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f))
        Text(com.example.ui.localizedUiText("${box.marginTop}"), style = labelStyle, color = MaterialTheme.colorScheme.onTertiaryContainer)
        Spacer(Modifier.width(28.dp))
      }
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(com.example.ui.localizedUiText("${box.marginLeft}"), style = labelStyle, modifier = Modifier.width(26.dp), color = MaterialTheme.colorScheme.onTertiaryContainer)
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(borderColor)
            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(com.example.ui.localizedUiText("border ${box.borderTop}"), style = labelStyle, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(paddingColor)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(com.example.ui.localizedUiText("padding ${box.paddingTop}"), style = labelStyle, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(contentColor)
                    .padding(vertical = 6.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = com.example.ui.localizedUiText("${box.width} × ${box.height}"),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(com.example.ui.localizedUiText("${box.paddingBottom}"), style = labelStyle, color = MaterialTheme.colorScheme.onPrimaryContainer)
              }
            }
            Text(com.example.ui.localizedUiText("${box.borderBottom}"), style = labelStyle, color = MaterialTheme.colorScheme.onSecondaryContainer)
          }
        }
        Text(com.example.ui.localizedUiText("${box.marginRight}"), style = labelStyle, modifier = Modifier.width(26.dp), color = MaterialTheme.colorScheme.onTertiaryContainer)
      }
      Text(com.example.ui.localizedUiText("${box.marginBottom}"), style = labelStyle, color = MaterialTheme.colorScheme.onTertiaryContainer)
    }
  }
}

internal fun copyToClipboard(context: Context, label: String, text: String) {
  runCatching {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
  }
}

private fun parseCssColorForSwatch(value: String): Color? {
  val trimmed = value.trim().lowercase()
  if (trimmed.isEmpty() || trimmed == "none" || trimmed == "transparent") return null
  if (trimmed.startsWith("#")) {
    val hex = trimmed.removePrefix("#")
    return runCatching {
      val argb = when (hex.length) {
        3 -> {
          val r = hex[0].toString().repeat(2)
          val g = hex[1].toString().repeat(2)
          val b = hex[2].toString().repeat(2)
          android.graphics.Color.parseColor("#$r$g$b")
        }
        6, 8 -> android.graphics.Color.parseColor("#$hex")
        else -> return null
      }
      Color(argb)
    }.getOrNull()
  }
  val match = Regex("""rgba?\(\s*([\d.]+)[,\s]+([\d.]+)[,\s]+([\d.]+)(?:[,\s/]+([\d.]+))?\s*\)""").find(trimmed)
  if (match != null) {
    val r = match.groupValues[1].toFloatOrNull()?.div(255f)?.coerceIn(0f, 1f) ?: return null
    val g = match.groupValues[2].toFloatOrNull()?.div(255f)?.coerceIn(0f, 1f) ?: return null
    val b = match.groupValues[3].toFloatOrNull()?.div(255f)?.coerceIn(0f, 1f) ?: return null
    val a = match.groupValues[4].takeIf { it.isNotBlank() }?.toFloatOrNull()?.coerceIn(0f, 1f) ?: 1f
    if (a <= 0.01f) return null
    return Color(red = r, green = g, blue = b, alpha = a)
  }
  return null
}
