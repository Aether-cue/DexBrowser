package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConsoleFilter
import com.example.data.ConsoleLevel
import com.example.data.InspectorTab
import com.example.data.InspectorUiState
import com.example.data.NetworkFilter
import kotlinx.coroutines.delay

@Composable
fun InspectorPanel(
  state: InspectorUiState,
  isSidePane: Boolean,
  onSelectTab: (InspectorTab) -> Unit,
  onTogglePicker: () -> Unit,
  onToggleDesignMode: () -> Unit,
  onRefresh: () -> Unit,
  onReloadPage: () -> Unit,
  onToggleExpand: () -> Unit,
  onClose: () -> Unit,
  onSelectDomNode: (String) -> Unit,
  onClearSelectedElement: () -> Unit,
  onEditStyle: (selector: String, prop: String, value: String, remove: Boolean) -> Unit,
  onEditAttribute: (selector: String, name: String, value: String, remove: Boolean) -> Unit,
  onEditText: (selector: String, text: String) -> Unit,
  onEditHtml: (selector: String, outerHtml: String) -> Unit,
  onToggleHideNode: (String) -> Unit,
  onDuplicateNode: (String) -> Unit,
  onDeleteNode: (String) -> Unit,
  onConsoleFilterChange: (ConsoleFilter) -> Unit,
  onEvalJs: (String) -> Unit,
  onClearConsole: () -> Unit,
  onNetworkFilterChange: (NetworkFilter) -> Unit,
  onClearNetwork: () -> Unit,
  onSetStorageKey: (scope: String, key: String, value: String) -> Unit,
  onDeleteStorageKey: (scope: String, key: String) -> Unit,
  onClearStatusMessage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(state.statusMessage) {
    if (!state.statusMessage.isNullOrBlank()) {
      delay(2400L)
      onClearStatusMessage()
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = if (isSidePane) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)) else null,
    tonalElevation = 6.dp,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header chrome with optional bottom-sheet grab handle
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceContainer),
      ) {
        if (!isSidePane) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onToggleExpand)
              .padding(top = 6.dp, bottom = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.outlineVariant),
            )
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(
                if (state.isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
              ),
          )
          Spacer(Modifier.width(8.dp))
          Icon(
            Icons.Filled.Code,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = com.example.ui.localizedUiText("Inspector"),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
            )
            if (state.pageInfo.viewport.isNotBlank()) {
              Text(
                text = state.pageInfo.viewport,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontFeatureSettings = "tnum",
                  fontSize = 10.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          IconButton(
            onClick = onTogglePicker,
            colors = if (state.isPickerActive) {
              IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            } else {
              IconButtonDefaults.iconButtonColors()
            },
            modifier = Modifier.testTag("inspector_picker_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.GpsFixed,
              contentDescription = com.example.ui.localizedUiText("Seleccionar elemento en la página"),
              modifier = Modifier.size(19.dp),
            )
          }
          IconButton(
            onClick = onToggleDesignMode,
            colors = if (state.designModeEnabled) {
              IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            } else {
              IconButtonDefaults.iconButtonColors()
            },
            modifier = Modifier.testTag("inspector_design_mode_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = com.example.ui.localizedUiText("Activar edición directa del texto en la página"),
              modifier = Modifier.size(21.dp),
            )
          }
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("inspector_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = com.example.ui.localizedUiText("Actualizar inspección"),
              modifier = Modifier.size(19.dp),
            )
          }
          if (!isSidePane) {
            IconButton(
              onClick = onToggleExpand,
              modifier = Modifier.testTag("inspector_expand_button"),
            ) {
              Icon(
                imageVector = if (state.isExpanded) {
                  Icons.Filled.KeyboardArrowDown
                } else {
                  Icons.Filled.KeyboardArrowUp
                },
                contentDescription = com.example.ui.localizedUiText(if (state.isExpanded) "Reducir panel" else "Expandir panel"),
                modifier = Modifier.size(20.dp),
              )
            }
          }
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("inspector_close_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = com.example.ui.localizedUiText("Cerrar inspector"),
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      AnimatedVisibility(visible = state.isPickerActive, enter = fadeIn(), exit = fadeOut()) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = com.example.ui.localizedUiText("Toca cualquier elemento de la página para inspeccionar y editar."),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }

      AnimatedVisibility(visible = state.designModeEnabled && !state.isPickerActive, enter = fadeIn(), exit = fadeOut()) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = com.example.ui.localizedUiText("Edición directa activa: toca cualquier texto de la web para escribir."),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }

      SecondaryTabRow(
        selectedTabIndex = InspectorTab.entries.indexOf(state.activeTab),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
      ) {
        InspectorTab.entries.forEach { tab ->
          val badge = when (tab) {
            InspectorTab.CONSOLE -> state.consoleEntries.count { it.level == ConsoleLevel.ERROR }
            InspectorTab.NETWORK -> state.networkEntries.size
            InspectorTab.STORAGE -> state.localStorage.size + state.sessionStorage.size + state.cookies.size
            InspectorTab.ELEMENTS -> 0
          }
          Tab(
            selected = state.activeTab == tab,
            onClick = { onSelectTab(tab) },
            text = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = com.example.ui.localizedUiText(tab.label),
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (badge > 0) {
                  val badgeBg = if (tab == InspectorTab.CONSOLE) {
                    MaterialTheme.colorScheme.error
                  } else {
                    MaterialTheme.colorScheme.primaryContainer
                  }
                  val badgeFg = if (tab == InspectorTab.CONSOLE) {
                    MaterialTheme.colorScheme.onError
                  } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                  }
                  Surface(
                    shape = CircleShape,
                    color = badgeBg,
                  ) {
                    Text(
                      text = if (badge > 99) "99+" else "$badge",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = badgeFg,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                  }
                }
              }
            },
            modifier = Modifier.testTag("inspector_tab_${tab.name.lowercase()}"),
          )
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        if (!state.isConnected) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.surfaceContainerLowest)
              .padding(20.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = com.example.ui.localizedUiText(
                  if (!state.lastError.isNullOrBlank()) {
                    "Error al conectar el inspector: ${state.lastError}"
                  } else {
                    "Recarga la página para conectar el inspector en vivo."
                  },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (!state.lastError.isNullOrBlank()) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
              Spacer(Modifier.height(12.dp))
              FilledTonalButton(
                onClick = onReloadPage,
                modifier = Modifier.testTag("inspector_reload_page_button"),
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(com.example.ui.localizedUiText("Recargar página"))
              }
            }
          }
        } else {
          when (state.activeTab) {
            InspectorTab.ELEMENTS -> ElementsTabContent(
              state = state,
              onSelectNode = onSelectDomNode,
              onClearSelection = onClearSelectedElement,
              onEditStyle = onEditStyle,
              onEditAttribute = onEditAttribute,
              onEditText = onEditText,
              onEditHtml = onEditHtml,
              onToggleHide = onToggleHideNode,
              onDuplicate = onDuplicateNode,
              onDelete = onDeleteNode,
            )
            InspectorTab.CONSOLE -> ConsoleTabContent(
              state = state,
              onFilterChange = onConsoleFilterChange,
              onEvalJs = onEvalJs,
              onClear = onClearConsole,
            )
            InspectorTab.NETWORK -> NetworkTabContent(
              entries = state.networkEntries,
              filter = state.networkFilter,
              onFilterChange = onNetworkFilterChange,
              onClear = onClearNetwork,
            )
            InspectorTab.STORAGE -> StorageTabContent(
              local = state.localStorage,
              session = state.sessionStorage,
              cookies = state.cookies,
              onSetKey = onSetStorageKey,
              onDeleteKey = onDeleteStorageKey,
            )
          }
        }

        // Inline subtle feedback pill when edits succeed/fail
        this@Column.AnimatedVisibility(
          visible = !state.statusMessage.isNullOrBlank(),
          enter = fadeIn(),
          exit = fadeOut(),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 10.dp, start = 14.dp, end = 14.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            tonalElevation = 4.dp,
          ) {
            Text(
              text = com.example.ui.localizedUiText(state.statusMessage.orEmpty()),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.inverseOnSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ElementsTabContent(
  state: InspectorUiState,
  onSelectNode: (String) -> Unit,
  onClearSelection: () -> Unit,
  onEditStyle: (selector: String, prop: String, value: String, remove: Boolean) -> Unit,
  onEditAttribute: (selector: String, name: String, value: String, remove: Boolean) -> Unit,
  onEditText: (selector: String, text: String) -> Unit,
  onEditHtml: (selector: String, outerHtml: String) -> Unit,
  onToggleHide: (String) -> Unit,
  onDuplicate: (String) -> Unit,
  onDelete: (String) -> Unit,
) {
  val selected = state.selectedElement
  if (selected != null) {
    ElementDetailView(
      element = selected,
      onBackToTree = onClearSelection,
      onHighlightNode = onSelectNode,
      onToggleHide = onToggleHide,
      onDuplicate = onDuplicate,
      onDelete = onDelete,
      onEditStyle = onEditStyle,
      onEditAttribute = onEditAttribute,
      onEditText = onEditText,
      onEditHtml = onEditHtml,
    )
    return
  }

  var query by remember { mutableStateOf("") }
  val filtered = remember(state.domNodes, query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) {
      state.domNodes
    } else {
      state.domNodes.filter {
        it.label.lowercase().contains(q) || it.text.lowercase().contains(q) || it.tag.lowercase().contains(q)
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      InspectorSearchBar(
        query = query,
        placeholder = "Buscar etiquetas, #id, .clase o texto…",
        onQueryChange = { query = it },
      )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

    if (filtered.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(20.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = com.example.ui.localizedUiText(
            if (state.domNodes.isEmpty()) {
              "Sin nodos cargados. Pulsa actualizar o usa el selector táctil."
            } else {
              "No hay nodos que coincidan con \"$query\"."
            },
          ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Column
    }

    val tagColor = MaterialTheme.colorScheme.primary
    val idColor = MaterialTheme.colorScheme.tertiary
    val classColor = MaterialTheme.colorScheme.secondary
    val bracketColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(vertical = 4.dp),
    ) {
      items(filtered.size, key = { idx -> "${idx}_${filtered[idx].selector}" }) { idx ->
        val node = filtered[idx]
        val indent = if (query.isBlank()) (node.depth.coerceAtMost(8) * 12).dp else 0.dp
        val styledTag = remember(node.label, tagColor, idColor, classColor, bracketColor) {
          buildAnnotatedString {
            withStyle(SpanStyle(color = bracketColor)) { append("<") }
            val parts = Regex("(#[^.#\\s>]+|\\.[^.#\\s>]+)").split(node.label)
            val matches = Regex("(#[^.#\\s>]+|\\.[^.#\\s>]+)").findAll(node.label).toList()
            withStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.SemiBold)) {
              append(parts.firstOrNull().orEmpty())
            }
            matches.forEachIndexed { mi, m ->
              val token = m.value
              val c = if (token.startsWith("#")) idColor else classColor
              withStyle(SpanStyle(color = c)) { append(token) }
              parts.getOrNull(mi + 1)?.takeIf { it.isNotEmpty() }?.let { rest ->
                withStyle(SpanStyle(color = bracketColor)) { append(rest) }
              }
            }
            withStyle(SpanStyle(color = bracketColor)) { append(">") }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectNode(node.selector) }
            .padding(start = 10.dp + indent, end = 10.dp, top = 7.dp, bottom = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (indent > 0.dp) {
            Box(
              modifier = Modifier
                .width(1.dp)
                .height(14.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            )
            Spacer(Modifier.width(6.dp))
          }
          Text(
            text = styledTag,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (node.text.isNotBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(
              text = com.example.ui.localizedUiText("\"${node.text}\""),
              fontFamily = FontFamily.Monospace,
              fontSize = 10.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          } else {
            Spacer(Modifier.weight(1f))
          }
          if (node.childCount > 0) {
            Spacer(Modifier.width(4.dp))
            Text(
              text = com.example.ui.localizedUiText("${node.childCount}"),
              fontFamily = FontFamily.Monospace,
              fontSize = 9.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
      }
    }
  }
}
