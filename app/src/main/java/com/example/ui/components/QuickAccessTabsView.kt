package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.data.KomaSpace
import com.example.data.TabGroup
import com.example.data.TabState
import com.example.ui.theme.KomaMotion
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction
import kotlin.math.absoluteValue

@Composable
fun QuickAccessCarouselTabs(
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
  onAssignTabToGroup: (tabId: String, groupId: String?) -> Unit,
  onTogglePinTab: (String) -> Unit = {},
  onToggleMuteTab: (String) -> Unit = {},
  onCloseDuplicates: (isPrivate: Boolean, spaceId: String?) -> Unit = { _, _ -> },
  canReopenClosedTab: Boolean = false,
  onReopenClosedTab: () -> Unit = {},
  onReturnToCurrentTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onReturnToCurrentTab() }

  var showPrivate by remember { mutableStateOf(initialPrivateLane) }
  var selectedGroupId by remember { mutableStateOf<String?>(null) }
  var selectedSpaceFilter by remember(activeSpaceId) { mutableStateOf<String?>(null) }
  var searchQuery by remember { mutableStateOf("") }
  var showCreateGroupDialog by remember { mutableStateOf(false) }
  var pendingAssignForNewGroup by remember { mutableStateOf<String?>(null) }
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
    effectiveSpaceTabs
      .filter { tab ->
        val groupOk = selectedGroupId == null || tab.groupId == selectedGroupId
        val queryOk = q.isEmpty() ||
          tab.title.lowercase().contains(q) ||
          tab.url.lowercase().contains(q)
        groupOk && queryOk
      }
      .sortedByDescending { it.isPinned }
  }
  val groupMap = remember(groups) { groups.associateBy { it.id } }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = !showPrivate,
            onClick = { showPrivate = false },
            label = { Text(com.example.ui.localizedUiText("Normales (${normalTabs.size})")) },
            leadingIcon = {
              Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
            },
            modifier = Modifier.testTag("carousel_lane_normal"),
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
            modifier = Modifier.testTag("carousel_lane_private"),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          AnimatedVisibility(
            visible = canReopenClosedTab,
            enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            IconButton(
              onClick = onReopenClosedTab,
              modifier = Modifier.testTag("carousel_reopen_closed_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = com.example.ui.localizedUiText("Reabrir pestaña cerrada"))
            }
          }
          if (laneTabs.isNotEmpty()) {
            IconButton(
              onClick = { onCloseAllInLane(showPrivate) },
              modifier = Modifier.testTag("carousel_close_all_button"),
            ) {
              Icon(Icons.Filled.DeleteSweep, contentDescription = com.example.ui.localizedUiText("Cerrar todas"))
            }
          }
        }
      }

      if (laneTabs.size > 1 || searchQuery.isNotBlank()) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(com.example.ui.localizedUiText("Buscar pestañas…")) },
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
            .padding(horizontal = 16.dp, vertical = 2.dp),
        )
      }

      if (duplicateCount > 0) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCloseDuplicates(showPrivate, if (!showPrivate) selectedSpaceFilter else null) },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              Icons.Filled.ContentCopy,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = com.example.ui.localizedUiText("Limpiar $duplicateCount duplicada(s)"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }

      if (!showPrivate && spaces.size > 1) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item(key = "q_space_all") {
            FilterChip(
              selected = selectedSpaceFilter == null,
              onClick = { selectedSpaceFilter = null },
              label = { Text(com.example.ui.localizedUiText("Todos"), style = MaterialTheme.typography.labelSmall) },
            )
          }
          items(spaces, key = { it.id }) { sp ->
            FilterChip(
              selected = selectedSpaceFilter == sp.id,
              onClick = {
                selectedSpaceFilter = if (selectedSpaceFilter == sp.id) null else sp.id
                onSelectSpace(sp.id)
              },
              label = { Text(sp.name, style = MaterialTheme.typography.labelSmall) },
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

      if (displayed.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = if (showPrivate) Icons.Filled.VisibilityOff else Icons.Filled.Public,
              contentDescription = null,
              modifier = Modifier.size(48.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
              text = com.example.ui.localizedUiText(
                when {
                  showPrivate -> "No hay pestañas privadas"
                  selectedGroupId != null -> "No hay pestañas en este grupo"
                  else -> "No hay pestañas abiertas"
                },
              ),
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = com.example.ui.localizedUiText("Crea una pestaña o pulsa el botón central para volver."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        val initialIndex = remember(displayed, activeTabId, showPrivate, selectedGroupId) {
          displayed.indexOfFirst { it.id == activeTabId }.takeIf { it >= 0 } ?: 0
        }
        val pagerState = rememberPagerState(
          initialPage = initialIndex,
          pageCount = { displayed.size },
        )

        LaunchedEffect(showPrivate, selectedGroupId, displayed.size) {
          val safeTarget = displayed.indexOfFirst { it.id == activeTabId }
            .takeIf { it >= 0 }
            ?: pagerState.currentPage.coerceIn(0, (displayed.size - 1).coerceAtLeast(0))
          if (displayed.isNotEmpty() && safeTarget != pagerState.currentPage) {
            pagerState.scrollToPage(safeTarget)
          }
        }

        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          val sidePeek = if (maxWidth > 600.dp) (maxWidth - 360.dp) / 2 else 40.dp
          val cardHeight = (maxHeight * 0.78f).coerceIn(240.dp, 460.dp)

          HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = sidePeek),
            pageSpacing = 14.dp,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("quick_tabs_pager"),
          ) { page ->
            val tab = displayed[page]
            val isActive = tab.id == activeTabId
            val group = tab.groupId?.let { groupMap[it] }
            val gColor = group?.color()?.hex?.let { Color(it) }
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
              .absoluteValue.coerceIn(0f, 1f)
            val cardInteraction = rememberKomaInteraction()
            val cardContainerColor by animateColorAsState(
              targetValue = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
              },
              animationSpec = KomaMotion.ColorSpring,
              label = "carousel_card_bg",
            )
            val borderColor by animateColorAsState(
              targetValue = when {
                isActive -> MaterialTheme.colorScheme.primary
                gColor != null -> gColor.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
              },
              animationSpec = KomaMotion.ColorSpring,
              label = "carousel_card_border",
            )

            Surface(
              shape = RoundedCornerShape(28.dp),
              color = cardContainerColor,
              border = when {
                isActive -> BorderStroke(2.5.dp, borderColor)
                gColor != null -> BorderStroke(2.dp, borderColor)
                else -> BorderStroke(1.dp, borderColor)
              },
              tonalElevation = if (isActive) 6.dp else 2.dp,
              modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .komaBouncyScale(cardInteraction, pressedScale = 0.97f)
                .graphicsLayer {
                  val scale = lerp(0.9f, 1f, 1f - pageOffset)
                  scaleX = scale
                  scaleY = scale
                  alpha = lerp(0.65f, 1f, 1f - pageOffset)
                }
                .clip(RoundedCornerShape(28.dp))
                .clickable(
                  interactionSource = cardInteraction,
                  indication = LocalIndication.current,
                ) { onSelectTab(tab.id) }
                .testTag("carousel_tab_card"),
            ) {
              Column(modifier = Modifier.fillMaxSize()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  TabFaviconBadge(
                    tab = tab,
                    favicon = favicons[tab.id],
                    size = 18,
                  )
                  Spacer(Modifier.width(8.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = tab.title.ifBlank { com.example.ui.localizedUiText("Nueva pestaña") },
                      style = MaterialTheme.typography.titleMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (group != null && gColor != null) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                          modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(gColor),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                          text = group.name,
                          style = MaterialTheme.typography.labelSmall,
                          color = gColor,
                          maxLines = 1,
                        )
                      }
                    }
                  }
                  IconButton(onClick = { onTogglePinTab(tab.id) }) {
                    Icon(
                      imageVector = if (tab.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                      contentDescription = com.example.ui.localizedUiText(if (tab.isPinned) "Desfijar pestaña" else "Fijar pestaña"),
                      tint = if (tab.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  if (tab.hasAudioPlaying || tab.isMuted) {
                    IconButton(onClick = { onToggleMuteTab(tab.id) }) {
                      Icon(
                        imageVector = if (tab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = com.example.ui.localizedUiText(if (tab.isMuted) "Activar audio" else "Silenciar audio"),
                        tint = if (tab.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  if (!showPrivate) {
                    IconButton(onClick = { assigningTab = tab }) {
                      Icon(
                        Icons.Filled.FolderOpen,
                        contentDescription = com.example.ui.localizedUiText("Asignar a grupo"),
                        tint = gColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  IconButton(
                    onClick = { onCloseTab(tab.id) },
                    modifier = Modifier.testTag("carousel_tab_close"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Close,
                      contentDescription = com.example.ui.localizedUiText("Cerrar pestaña"),
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(22.dp),
                  color = MaterialTheme.colorScheme.surface,
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                ) {
                  TabThumbnailVisual(
                    tab = tab,
                    thumbnail = thumbnails[tab.id],
                    favicon = favicons[tab.id],
                    compact = false,
                    isActive = isActive,
                  )
                }
              }
            }
          }
        }

        AnimatedContent(
          targetState = (pagerState.currentPage + 1).coerceAtMost(displayed.size) to displayed.size,
          transitionSpec = {
            (slideInVertically { it / 2 } + fadeIn()) togetherWith
              (slideOutVertically { -it / 2 } + fadeOut())
          },
          label = "carousel_page_indicator",
        ) { (current, total) ->
          Text(
            text = com.example.ui.localizedUiText("$current / $total"),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
          )
        }
      }

      val newTabInteraction = rememberKomaInteraction()
      FilledTonalButton(
        onClick = { onNewTab(showPrivate, if (!showPrivate) selectedGroupId else null) },
        interactionSource = newTabInteraction,
        modifier = Modifier
          .padding(bottom = 12.dp)
          .komaBouncyScale(newTabInteraction)
          .testTag("carousel_new_tab_button"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          com.example.ui.localizedUiText(
            when {
              showPrivate -> "Nueva privada"
              selectedGroupId != null -> "Nueva en grupo"
              else -> "Nueva pestaña"
            },
          ),
        )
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
