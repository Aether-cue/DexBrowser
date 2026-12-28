package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.data.KomaSpace
import com.example.data.TabGroup
import com.example.data.TabState
import com.example.engine.UrlUtils
import com.example.ui.theme.KomaMotion
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabsSwitcherScreen(
  tabs: List<TabState>,
  groups: List<TabGroup>,
  activeTabId: String,
  initialPrivateLane: Boolean,
  thumbnails: Map<String, Bitmap> = emptyMap(),
  favicons: Map<String, Bitmap> = emptyMap(),
  spaces: List<KomaSpace> = emptyList(),
  activeSpaceId: String = KomaSpace.DEFAULT_SPACE_ID,
  onSelectSpace: (String) -> Unit = {},
  onSelectTab: (String) -> Unit,
  onCloseTab: (String) -> Unit,
  onCloseAllInLane: (Boolean) -> Unit,
  onNewTab: (isPrivate: Boolean, groupId: String?) -> Unit,
  onCreateGroup: (name: String, colorIndex: Int, initialTabId: String?) -> Unit,
  onUpdateGroup: (groupId: String, name: String, colorIndex: Int) -> Unit,
  onToggleGroupCollapsed: (groupId: String) -> Unit,
  onDeleteGroup: (groupId: String) -> Unit,
  onAssignTabToGroup: (tabId: String, groupId: String?) -> Unit,
  onTogglePinTab: (String) -> Unit = {},
  onToggleMuteTab: (String) -> Unit = {},
  onCloseDuplicates: (isPrivate: Boolean, spaceId: String?) -> Unit = { _, _ -> },
  onOpenInDesktopWindow: ((String) -> Unit)? = null,
  canReopenClosedTab: Boolean = false,
  onReopenClosedTab: () -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  var showPrivate by remember { mutableStateOf(initialPrivateLane) }
  var selectedGroupId by remember { mutableStateOf<String?>(null) }
  var selectedSpaceFilter by remember(activeSpaceId) { mutableStateOf<String?>(null) }
  var searchQuery by remember { mutableStateOf("") }
  var showCreateGroupDialog by remember { mutableStateOf(false) }
  var pendingAssignForNewGroup by remember { mutableStateOf<String?>(null) }
  var editingGroup by remember { mutableStateOf<TabGroup?>(null) }
  var assigningTab by remember { mutableStateOf<TabState?>(null) }

  val normalTabs = remember(tabs) { tabs.filter { !it.isPrivate } }
  val privateTabs = remember(tabs) { tabs.filter { it.isPrivate } }
  val laneTabs = if (showPrivate) privateTabs else normalTabs
  val effectiveSpaceTabs = remember(laneTabs, showPrivate, selectedSpaceFilter) {
    if (!showPrivate && selectedSpaceFilter != null) {
      laneTabs.filter { it.spaceId == selectedSpaceFilter }
    } else {
      laneTabs
    }
  }
  val duplicateCount = remember(effectiveSpaceTabs) {
    val nonHome = effectiveSpaceTabs.filter { !it.isHomePage && it.url.isNotBlank() }
    val distinctCount = nonHome.map { it.url.trim().trimEnd('/').lowercase() }.toSet().size
    (nonHome.size - distinctCount).coerceAtLeast(0)
  }
  val displayed = remember(effectiveSpaceTabs, selectedGroupId, searchQuery) {
    val q = searchQuery.trim().lowercase()
    effectiveSpaceTabs.filter { tab ->
      val groupOk = selectedGroupId == null || tab.groupId == selectedGroupId
      val queryOk = q.isEmpty() ||
        tab.title.lowercase().contains(q) ||
        tab.url.lowercase().contains(q)
      groupOk && queryOk
    }
  }
  val groupMap = remember(groups) { groups.associateBy { it.id } }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = com.example.ui.localizedUiText("Pestañas"),
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = com.example.ui.localizedUiText(
                if (groups.isNotEmpty()) "${tabs.size} abiertas · ${groups.size} grupos" else "${tabs.size} abiertas",
              ),
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("tabs_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Volver"))
          }
        },
        actions = {
          AnimatedVisibility(
            visible = canReopenClosedTab,
            enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            IconButton(
              onClick = onReopenClosedTab,
              modifier = Modifier.testTag("tabs_reopen_closed_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = com.example.ui.localizedUiText("Reabrir pestaña cerrada"))
            }
          }
          if (laneTabs.isNotEmpty()) {
            IconButton(
              onClick = { onCloseAllInLane(showPrivate) },
              modifier = Modifier.testTag("tabs_close_all_button"),
            ) {
              Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Cerrar todas las pestañas"))
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { onNewTab(showPrivate, if (!showPrivate) selectedGroupId else null) },
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = {
          Text(
            com.example.ui.localizedUiText(
              when {
                showPrivate -> "Privada"
                selectedGroupId != null -> "En grupo"
                else -> "Nueva pestaña"
              },
            ),
          )
        },
        modifier = Modifier.testTag("tabs_fab_new"),
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilterChip(
          selected = !showPrivate,
          onClick = { showPrivate = false },
          label = { Text(com.example.ui.localizedUiText("Normales (${normalTabs.size})")) },
          leadingIcon = {
            Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("tabs_lane_normal"),
        )
        FilterChip(
          selected = showPrivate,
          onClick = {
            showPrivate = true
            selectedGroupId = null
          },
          label = { Text(com.example.ui.localizedUiText("Privadas (${privateTabs.size})")) },
          leadingIcon = {
            Icon(Icons.Filled.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("tabs_lane_private"),
        )
      }

      if (laneTabs.size > 1 || searchQuery.isNotBlank()) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(com.example.ui.localizedUiText("Buscar pestañas por título o URL…")) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          trailingIcon = if (searchQuery.isNotBlank()) {
            {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Limpiar búsqueda"))
              }
            }
          } else null,
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("tabs_search_input"),
        )
      }

      AnimatedVisibility(
        visible = duplicateCount > 0,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCloseDuplicates(showPrivate, if (!showPrivate) selectedSpaceFilter else null) }
            .testTag("tabs_close_duplicates"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              Icons.Filled.ContentCopy,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = com.example.ui.localizedUiText("$duplicateCount pestaña(s) duplicada(s) · Toca para limpiar"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      if (!showPrivate && spaces.size > 1) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item(key = "space_all") {
            FilterChip(
              selected = selectedSpaceFilter == null,
              onClick = { selectedSpaceFilter = null },
              label = { Text(com.example.ui.localizedUiText("Todos los espacios"), style = MaterialTheme.typography.labelSmall) },
            )
          }
          items(spaces, key = { it.id }) { space ->
            val count = normalTabs.count { it.spaceId == space.id }
            FilterChip(
              selected = selectedSpaceFilter == space.id,
              onClick = {
                selectedSpaceFilter = if (selectedSpaceFilter == space.id) null else space.id
                onSelectSpace(space.id)
              },
              label = { Text(com.example.ui.localizedUiText("${space.name} ($count)"), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }

      if (!showPrivate) {
        TabGroupFilterStrip(
          groups = groups,
          laneTabs = effectiveSpaceTabs,
          selectedGroupId = selectedGroupId,
          onSelectGroup = { selectedGroupId = it },
          onCreateGroupClick = {
            pendingAssignForNewGroup = null
            showCreateGroupDialog = true
          },
        )
      }

      AnimatedContent(
        targetState = Triple(displayed, showPrivate, selectedGroupId),
        transitionSpec = {
          fadeIn(spring(stiffness = 420f)) togetherWith fadeOut(spring(stiffness = 480f))
        },
        label = "tabs_lane_content",
        modifier = Modifier.fillMaxSize(),
      ) { (visibleTabs, privateMode, activeGroupFilter) ->
        if (visibleTabs.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(32.dp),
            ) {
              Icon(
                imageVector = if (privateMode) Icons.Filled.VisibilityOff else Icons.Filled.Public,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(12.dp))
              Text(
                text = com.example.ui.localizedUiText(
                  when {
                    privateMode -> "No hay pestañas privadas abiertas"
                    activeGroupFilter != null -> "No hay pestañas en este grupo"
                    else -> "No hay pestañas abiertas"
                  },
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = com.example.ui.localizedUiText("Pulsa el botón para abrir una nueva."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          val pinnedTabs = visibleTabs.filter { it.isPinned }
          val unpinnedTabs = visibleTabs.filterNot { it.isPinned }
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            if (pinnedTabs.isNotEmpty()) {
              item(key = "grp_hdr_pinned", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                  text = com.example.ui.localizedUiText("Fijadas (${pinnedTabs.size})"),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                )
              }
              items(pinnedTabs, key = { "pin_${it.id}" }) { tab ->
                val gColor = tab.groupId?.let { groupMap[it]?.color()?.hex }?.let { Color(it) }
                TabGridCard(
                  tab = tab,
                  isActive = tab.id == activeTabId,
                  groupColor = gColor,
                  favicon = favicons[tab.id],
                  thumbnail = thumbnails[tab.id],
                  showGroupAction = !privateMode,
                  onSelect = { onSelectTab(tab.id) },
                  onClose = { onCloseTab(tab.id) },
                  onAssignGroup = { assigningTab = tab },
                  onTogglePin = { onTogglePinTab(tab.id) },
                  onToggleMute = { onToggleMuteTab(tab.id) },
                  onOpenInWindow = onOpenInDesktopWindow?.let { cb -> { cb(tab.id) } },
                  modifier = Modifier.animateItem(),
                )
              }
            }

            if (!privateMode && activeGroupFilter == null && groups.isNotEmpty()) {
              groups.forEach { group ->
                val groupTabs = unpinnedTabs.filter { it.groupId == group.id }
                if (groupTabs.isNotEmpty()) {
                  item(key = "grp_hdr_${group.id}", span = { GridItemSpan(maxLineSpan) }) {
                    GroupSectionHeader(
                      group = group,
                      count = groupTabs.size,
                      onToggleCollapse = { onToggleGroupCollapsed(group.id) },
                      onEdit = { editingGroup = group },
                      onAddTab = { onNewTab(false, group.id) },
                    )
                  }
                  if (!group.isCollapsed) {
                    items(groupTabs, key = { it.id }) { tab ->
                      TabGridCard(
                        tab = tab,
                        isActive = tab.id == activeTabId,
                        groupColor = Color(group.color().hex),
                        favicon = favicons[tab.id],
                        thumbnail = thumbnails[tab.id],
                        showGroupAction = true,
                        onSelect = { onSelectTab(tab.id) },
                        onClose = { onCloseTab(tab.id) },
                        onAssignGroup = { assigningTab = tab },
                        onTogglePin = { onTogglePinTab(tab.id) },
                        onToggleMute = { onToggleMuteTab(tab.id) },
                        onOpenInWindow = onOpenInDesktopWindow?.let { cb -> { cb(tab.id) } },
                        modifier = Modifier.animateItem(),
                      )
                    }
                  }
                }
              }

              val ungrouped = unpinnedTabs.filter { it.groupId == null || groupMap[it.groupId] == null }
              if (ungrouped.isNotEmpty()) {
                item(key = "grp_hdr_ungrouped", span = { GridItemSpan(maxLineSpan) }) {
                  Text(
                    text = com.example.ui.localizedUiText("Sin grupo (${ungrouped.size})"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                  )
                }
                items(ungrouped, key = { it.id }) { tab ->
                  TabGridCard(
                    tab = tab,
                    isActive = tab.id == activeTabId,
                    groupColor = null,
                    favicon = favicons[tab.id],
                    thumbnail = thumbnails[tab.id],
                    showGroupAction = true,
                    onSelect = { onSelectTab(tab.id) },
                    onClose = { onCloseTab(tab.id) },
                    onAssignGroup = { assigningTab = tab },
                    onTogglePin = { onTogglePinTab(tab.id) },
                    onToggleMute = { onToggleMuteTab(tab.id) },
                    onOpenInWindow = onOpenInDesktopWindow?.let { cb -> { cb(tab.id) } },
                    modifier = Modifier.animateItem(),
                  )
                }
              }
            } else {
              items(unpinnedTabs, key = { it.id }) { tab ->
                val gColor = tab.groupId?.let { groupMap[it]?.color()?.hex }?.let { Color(it) }
                TabGridCard(
                  tab = tab,
                  isActive = tab.id == activeTabId,
                  groupColor = gColor,
                  favicon = favicons[tab.id],
                  thumbnail = thumbnails[tab.id],
                  showGroupAction = !privateMode,
                  onSelect = { onSelectTab(tab.id) },
                  onClose = { onCloseTab(tab.id) },
                  onAssignGroup = { assigningTab = tab },
                  onTogglePin = { onTogglePinTab(tab.id) },
                  onToggleMute = { onToggleMuteTab(tab.id) },
                  onOpenInWindow = onOpenInDesktopWindow?.let { cb -> { cb(tab.id) } },
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showCreateGroupDialog) {
    TabGroupEditorDialog(
      title = "Nuevo grupo de pestañas",
      initialName = "",
      initialColorIndex = groups.size % 6,
      showDelete = false,
      onSave = { name, colorIdx ->
        onCreateGroup(name, colorIdx, pendingAssignForNewGroup)
        pendingAssignForNewGroup = null
        showCreateGroupDialog = false
      },
      onDelete = {},
      onDismiss = {
        pendingAssignForNewGroup = null
        showCreateGroupDialog = false
      },
    )
  }

  editingGroup?.let { group ->
    TabGroupEditorDialog(
      title = "Editar grupo",
      initialName = group.name,
      initialColorIndex = group.colorIndex,
      showDelete = true,
      onSave = { name, colorIdx ->
        onUpdateGroup(group.id, name, colorIdx)
        editingGroup = null
      },
      onDelete = {
        if (selectedGroupId == group.id) selectedGroupId = null
        onDeleteGroup(group.id)
        editingGroup = null
      },
      onDismiss = { editingGroup = null },
    )
  }

  assigningTab?.let { tab ->
    AssignTabGroupDialog(
      tab = tab,
      groups = groups,
      onAssign = { gid -> onAssignTabToGroup(tab.id, gid) },
      onCreateNewGroup = {
        pendingAssignForNewGroup = tab.id
        showCreateGroupDialog = true
      },
      onDismiss = { assigningTab = null },
    )
  }
}

@Composable
private fun GroupSectionHeader(
  group: TabGroup,
  count: Int,
  onToggleCollapse: () -> Unit,
  onEdit: () -> Unit,
  onAddTab: () -> Unit,
) {
  val accent = Color(group.color().hex)
  val interaction = rememberKomaInteraction()
  val chevronRotation by animateFloatAsState(
    targetValue = if (group.isCollapsed) 0f else 90f,
    animationSpec = KomaMotion.SnappySpring,
    label = "group_chevron_rotation",
  )
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = accent.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = Modifier
      .fillMaxWidth()
      .komaBouncyScale(interaction, pressedScale = 0.985f)
      .clip(RoundedCornerShape(14.dp))
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
        onClick = onToggleCollapse,
      ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.KeyboardArrowRight,
        contentDescription = com.example.ui.localizedUiText(if (group.isCollapsed) "Expandir grupo" else "Contraer grupo"),
        tint = accent,
        modifier = Modifier
          .size(20.dp)
          .graphicsLayer { rotationZ = chevronRotation },
      )
      Spacer(Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(CircleShape)
          .background(accent),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = group.name,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        modifier = Modifier.padding(end = 2.dp),
      ) {
        Text(
          text = com.example.ui.localizedUiText("$count"),
          style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
          color = accent,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
      }
      IconButton(onClick = onAddTab) {
        Icon(Icons.Filled.Add, contentDescription = com.example.ui.localizedUiText("Nueva pestaña en ${group.name}"), tint = accent, modifier = Modifier.size(18.dp))
      }
      IconButton(onClick = onEdit) {
        Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar grupo ${group.name}"), modifier = Modifier.size(17.dp))
      }
    }
  }
}

@Composable
private fun TabGridCard(
  tab: TabState,
  isActive: Boolean,
  groupColor: Color?,
  favicon: Bitmap?,
  thumbnail: Bitmap?,
  showGroupAction: Boolean,
  onSelect: () -> Unit,
  onClose: () -> Unit,
  onAssignGroup: () -> Unit,
  onTogglePin: () -> Unit,
  onToggleMute: () -> Unit,
  onOpenInWindow: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val interaction = rememberKomaInteraction()
  val cardContainerColor by animateColorAsState(
    targetValue = if (isActive) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceContainerHigh
    },
    animationSpec = KomaMotion.ColorSpring,
    label = "tab_grid_card_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = when {
      isActive -> MaterialTheme.colorScheme.primary
      tab.isPinned -> MaterialTheme.colorScheme.tertiary
      groupColor != null -> groupColor.copy(alpha = 0.6f)
      else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    },
    animationSpec = KomaMotion.ColorSpring,
    label = "tab_grid_card_border",
  )
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardContainerColor,
    border = when {
      isActive -> BorderStroke(2.dp, borderColor)
      tab.isPinned -> BorderStroke(1.5.dp, borderColor)
      groupColor != null -> BorderStroke(1.5.dp, borderColor)
      else -> BorderStroke(1.dp, borderColor)
    },
    modifier = modifier
      .fillMaxWidth()
      .height(190.dp)
      .komaBouncyScale(interaction, pressedScale = 0.965f)
      .clip(RoundedCornerShape(20.dp))
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
        onClick = onSelect,
      )
      .testTag("tab_card"),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TabFaviconBadge(tab = tab, favicon = favicon, size = 16)
        Spacer(Modifier.width(6.dp))
        Text(
          text = tab.title.ifBlank { com.example.ui.localizedUiText("Nueva pestaña") },
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onClose, modifier = Modifier.testTag("tab_card_close")) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = com.example.ui.localizedUiText("Cerrar pestaña"),
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Box(modifier = Modifier.weight(1f)) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp),
        ) {
          TabThumbnailVisual(
            tab = tab,
            thumbnail = thumbnail,
            favicon = favicon,
            compact = true,
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onTogglePin) {
            Icon(
              imageVector = if (tab.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
              contentDescription = com.example.ui.localizedUiText(if (tab.isPinned) "Desfijar pestaña" else "Fijar pestaña"),
              tint = if (tab.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
          }
          if (tab.hasAudioPlaying || tab.isMuted) {
            IconButton(onClick = onToggleMute) {
              Icon(
                imageVector = if (tab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = com.example.ui.localizedUiText(if (tab.isMuted) "Activar sonido" else "Silenciar pestaña"),
                tint = if (tab.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          if (showGroupAction) {
            IconButton(onClick = onAssignGroup) {
              Icon(
                imageVector = Icons.Filled.FolderOpen,
                contentDescription = com.example.ui.localizedUiText("Asignar a grupo"),
                tint = groupColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
        if (onOpenInWindow != null) {
          IconButton(onClick = onOpenInWindow) {
            Icon(
              imageVector = Icons.Filled.OpenInNew,
              contentDescription = com.example.ui.localizedUiText("Abrir en ventana de escritorio"),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun TabFaviconBadge(
  tab: TabState,
  favicon: Bitmap?,
  size: Int,
) {
  if (favicon != null && !tab.isHomePage) {
    val bmp = remember(favicon) { favicon.asImageBitmap() }
    Image(
      bitmap = bmp,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(size.dp)
        .clip(RoundedCornerShape(4.dp)),
    )
  } else {
    Icon(
      imageVector = when {
        tab.isBitwardenVault -> Icons.Filled.VpnKey
        tab.isPrivate -> Icons.Filled.VisibilityOff
        else -> Icons.Filled.Public
      },
      contentDescription = null,
      modifier = Modifier.size(size.dp),
      tint = MaterialTheme.colorScheme.primary,
    )
  }
}

@Composable
internal fun TabThumbnailVisual(
  tab: TabState,
  thumbnail: Bitmap?,
  favicon: Bitmap?,
  compact: Boolean,
  isActive: Boolean = false,
) {
  when {
    !tab.isHomePage && thumbnail != null -> {
      val bmp = remember(thumbnail) { thumbnail.asImageBitmap() }
      Box(modifier = Modifier.fillMaxSize()) {
        Image(
          bitmap = bmp,
          contentDescription = com.example.ui.localizedUiText("Vista previa de ${tab.title}"),
          contentScale = ContentScale.Crop,
          alignment = Alignment.TopCenter,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
              ),
            )
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 6.dp else 10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = UrlUtils.displayHost(tab.url).ifBlank { tab.url },
              style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            if (isActive && !compact) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary,
              ) {
                Text(
                  text = com.example.ui.localizedUiText("Actual"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            } else if (tab.trackersBlocked > 0) {
              Spacer(Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.45f),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                  )
                  Spacer(Modifier.width(3.dp))
                  Text(
                    text = com.example.ui.localizedUiText("${tab.trackersBlocked}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                  )
                }
              }
            }
          }
        }
      }
    }

    tab.isHomePage -> {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.surface)
          .padding(if (compact) 10.dp else 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(if (compact) 24.dp else 40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (tab.isPrivate) Icons.Filled.VisibilityOff else Icons.Filled.Public,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(if (compact) 14.dp else 22.dp),
            )
          }
        }
        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          modifier = Modifier
            .fillMaxWidth(if (compact) 0.9f else 0.84f)
            .height(if (compact) 18.dp else 28.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(if (compact) 10.dp else 14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(if (compact) 4.dp else 6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)),
            )
          }
        }
        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
        ) {
          repeat(3) { idx ->
            Surface(
              shape = RoundedCornerShape(if (compact) 6.dp else 10.dp),
              color = if (idx == 0) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
              } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
              },
              modifier = Modifier.size(if (compact) 20.dp else 32.dp),
            ) {}
          }
        }
        if (!compact) {
          Spacer(Modifier.height(14.dp))
          Text(
            text = com.example.ui.localizedUiText(if (tab.isPrivate) "Navegación privada" else "Inicio de DexBrowser"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    else -> {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(if (compact) 12.dp else 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(if (compact) 12.dp else 20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHighest,
          modifier = Modifier.size(if (compact) 38.dp else 60.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            TabFaviconBadge(
              tab = tab,
              favicon = favicon,
              size = if (compact) 22 else 34,
            )
          }
        }
        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
        Text(
          text = UrlUtils.displayHost(tab.url).ifBlank { tab.url },
          style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!compact && tab.url.isNotBlank()) {
          Spacer(Modifier.height(4.dp))
          Text(
            text = tab.url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (tab.trackersBlocked > 0) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = com.example.ui.localizedUiText("${tab.trackersBlocked} bloqueados"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}
