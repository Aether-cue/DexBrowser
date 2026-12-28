package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import com.example.data.AppIconStyle
import com.example.data.BookmarkEntity
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionInstallStatus
import com.example.data.FavoriteSite
import com.example.data.HistoryEntity
import com.example.data.InstalledExtensionState
import com.example.data.InstalledWebApp
import com.example.data.KomaSpace
import com.example.data.WorkspaceStore
import com.example.engine.UrlUtils
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NewTabPage(
  isPrivate: Boolean,
  searchEngineName: String,
  favorites: List<FavoriteSite>,
  bookmarks: List<BookmarkEntity>,
  extensions: List<InstalledExtensionState>,
  installedWebApps: List<InstalledWebApp> = emptyList(),
  webAppIcons: Map<String, Bitmap> = emptyMap(),
  spaces: List<KomaSpace> = emptyList(),
  activeSpaceId: String = KomaSpace.DEFAULT_SPACE_ID,
  customGreeting: String = "",
  showFavorites: Boolean = true,
  showWebApps: Boolean = true,
  showShortcuts: Boolean = true,
  desktopModeEnabled: Boolean = false,
  onSelectSpace: (String) -> Unit = {},
  onOpenOmnibox: () -> Unit,
  onNavigate: (String) -> Unit,
  onOpenBitwarden: () -> Unit,
  onOpenExtensions: () -> Unit,
  onRetryDefaults: () -> Unit,
  onAddFavorite: (title: String, url: String) -> Unit,
  onUpdateFavorite: (id: String, title: String, url: String) -> Unit,
  onRemoveFavorite: (id: String) -> Unit,
  onLaunchWebApp: (InstalledWebApp) -> Unit = {},
  onOpenBookmarks: () -> Unit = {},
  onOpenHistory: () -> Unit = {},
  onOpenDownloads: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  history: List<HistoryEntity> = emptyList(),
  canReopenClosedTab: Boolean = false,
  onReopenClosedTab: () -> Unit = {},
  onOpenDexStore: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var editMode by remember { mutableStateOf(false) }
  var showAddDialog by remember { mutableStateOf(false) }
  var editingFavorite by remember { mutableStateOf<FavoriteSite?>(null) }
  var entered by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) { entered = true }

  val surfaceTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isPrivate) 0.24f else 0.14f)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(surfaceTint, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface),
        ),
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    AnimatedVisibility(
      visible = entered,
      enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
        slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it / 16 },
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp)
          .animateContentSize(
            animationSpec = spring(
              dampingRatio = 0.8f,
              stiffness = Spring.StiffnessMediumLow,
            ),
          )
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(Modifier.height(10.dp))

        if (isPrivate) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.VisibilityOff,
                contentDescription = com.example.ui.localizedUiText("Navegación privada"),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(30.dp),
              )
            }
          }
          Spacer(Modifier.height(14.dp))
          Text(
            text = com.example.ui.localizedUiText("Navegación privada"),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = com.example.ui.localizedUiText("DexBrowser no guarda historial, cookies ni búsquedas al cerrar estas pestañas."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        } else {
          MaterialYouIconBadge(
            style = if (desktopModeEnabled) AppIconStyle.ORBIT else AppIconStyle.COMPASS,
            cornerRadius = 18.dp,
            modifier = Modifier.size(64.dp),
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = customGreeting.trim().ifBlank { "DexBrowser" },
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          val configLocales = androidx.compose.ui.platform.LocalConfiguration.current.locales
          val currentLocale = if (configLocales.isEmpty) Locale.getDefault() else configLocales[0] ?: Locale.getDefault()
          val dateSubtitle = remember(currentLocale) {
            val pattern = if (currentLocale.language == "en") "EEEE, MMMM d" else "EEEE d 'de' MMMM"
            SimpleDateFormat(pattern, currentLocale)
              .format(Date())
              .replaceFirstChar { it.uppercase() }
          }
          Text(
            text = dateSubtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (spaces.size > 1) {
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
              spaces.forEach { sp ->
                FilterChip(
                  selected = sp.id == activeSpaceId,
                  onClick = { onSelectSpace(sp.id) },
                  label = { Text(sp.name, style = MaterialTheme.typography.labelMedium) },
                )
              }
            }
          }
        }

        Spacer(Modifier.height(24.dp))

        // Omnibox trigger pill with subtle border depth & bouncy scale
        val searchInteraction = rememberKomaInteraction()
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          tonalElevation = 3.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
          modifier = Modifier
            .fillMaxWidth()
            .komaBouncyScale(searchInteraction, pressedScale = 0.98f)
            .height(54.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(
              interactionSource = searchInteraction,
              indication = LocalIndication.current,
            ) { onOpenOmnibox() }
            .testTag("ntp_search_bar"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
              text = com.example.ui.localizedUiText("Buscar en $searchEngineName o escribir URL"),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            ) {
              Text(
                text = searchEngineName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }

        if (canReopenClosedTab && !isPrivate) {
          Spacer(Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable(onClick = onReopenClosedTab)
              .testTag("ntp_reopen_closed_tab"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = com.example.ui.localizedUiText("Reabrir última pestaña cerrada"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        if (showFavorites) {
          Spacer(Modifier.height(24.dp))

          // Favorites header (up to 9 quick-access pages)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = com.example.ui.localizedUiText("Favoritos"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = com.example.ui.localizedUiText("${favorites.size}/${WorkspaceStore.MAX_FAVORITES}"),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (favorites.isNotEmpty()) {
                IconButton(
                  onClick = { editMode = !editMode },
                  modifier = Modifier.testTag("ntp_edit_favorites"),
                ) {
                  Icon(
                    imageVector = if (editMode) Icons.Filled.Check else Icons.Filled.Edit,
                    contentDescription = com.example.ui.localizedUiText(if (editMode) "Terminar edición" else "Editar favoritos"),
                    tint = if (editMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          Spacer(Modifier.height(8.dp))

          // 3×3 Favorites Grid (max 9 items, shows "+ Añadir" while slots remain)
          val gridSlots: List<FavoriteSite?> = buildList {
            addAll(favorites.take(WorkspaceStore.MAX_FAVORITES))
            if (size < WorkspaceStore.MAX_FAVORITES) add(null)
          }
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            gridSlots.chunked(3).forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                rowItems.forEach { fav ->
                  if (fav != null) {
                    FavoriteTile(
                      favorite = fav,
                      editMode = editMode,
                      onClick = {
                        if (editMode) {
                          editingFavorite = fav
                        } else if (fav.isBitwarden) {
                          onOpenBitwarden()
                        } else {
                          onNavigate(fav.url)
                        }
                      },
                      onLongClick = { editingFavorite = fav },
                      onRemove = { onRemoveFavorite(fav.id) },
                      modifier = Modifier.weight(1f),
                    )
                  } else {
                    AddFavoriteTile(
                      onClick = { showAddDialog = true },
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
                repeat(3 - rowItems.size) {
                  Spacer(Modifier.weight(1f))
                }
              }
            }
          }
        }

        if (showWebApps && installedWebApps.isNotEmpty() && !isPrivate) {
          Spacer(Modifier.height(22.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Apps web"),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = com.example.ui.localizedUiText("${installedWebApps.size}"),
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            installedWebApps.forEach { app ->
              val icon = webAppIcons[app.id]
              val appInteraction = rememberKomaInteraction()
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier
                  .komaBouncyScale(appInteraction, pressedScale = 0.95f)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable(
                    interactionSource = appInteraction,
                    indication = LocalIndication.current,
                  ) { onLaunchWebApp(app) }
                  .testTag("ntp_webapp_${app.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (icon != null && !icon.isRecycled) {
                    Image(
                      bitmap = icon.asImageBitmap(),
                      contentDescription = app.title,
                      modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    )
                  } else {
                    Box(
                      modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(app.colorHex)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                      )
                    }
                  }
                  Text(
                    text = app.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        if (bookmarks.isNotEmpty() && !isPrivate) {
          Spacer(Modifier.height(22.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Marcadores guardados"),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = com.example.ui.localizedUiText("Ver todo"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenBookmarks)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Spacer(Modifier.height(8.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            bookmarks.take(8).forEach { bm ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onNavigate(bm.url) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = bm.title.ifBlank { UrlUtils.displayHost(bm.url) },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 150.dp),
                  )
                }
              }
            }
          }
        }

        val recentHistory = remember(history) {
          history.distinctBy { it.url }.take(4)
        }
        if (recentHistory.isNotEmpty() && !isPrivate) {
          Spacer(Modifier.height(22.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = com.example.ui.localizedUiText("Continuar donde lo dejaste"),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = com.example.ui.localizedUiText("Historial"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenHistory)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Spacer(Modifier.height(8.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recentHistory.forEach { visit ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onNavigate(visit.url) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = visit.title.ifBlank { UrlUtils.displayHost(visit.url) },
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = UrlUtils.displayHost(visit.url),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }

        if (showShortcuts) {
          Spacer(Modifier.height(22.dp))

          // Quick library & settings pills
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          ) {
            QuickShortcutPill(
              icon = Icons.Filled.Storefront,
              label = "Dex Store",
              onClick = onOpenDexStore,
              testTag = "ntp_quick_store",
            )
            QuickShortcutPill(
              icon = Icons.Filled.Bookmarks,
              label = if (bookmarks.isNotEmpty()) "Marcadores (${bookmarks.size})" else "Marcadores",
              onClick = onOpenBookmarks,
              testTag = "ntp_quick_bookmarks",
            )
            QuickShortcutPill(
              icon = Icons.Filled.History,
              label = "Historial",
              onClick = onOpenHistory,
              testTag = "ntp_quick_history",
            )
            QuickShortcutPill(
              icon = Icons.Filled.Download,
              label = "Descargas",
              onClick = onOpenDownloads,
              testTag = "ntp_quick_downloads",
            )
            QuickShortcutPill(
              icon = Icons.Filled.Settings,
              label = "Ajustes",
              onClick = onOpenSettings,
              testTag = "ntp_quick_settings",
            )
          }
        }
      }
    }
  }

  if (showAddDialog) {
    FavoriteEditorDialog(
      titleText = "Añadir favorito (${favorites.size}/${WorkspaceStore.MAX_FAVORITES})",
      initialTitle = "",
      initialUrl = "",
      bookmarks = bookmarks,
      showDelete = false,
      onSave = { title, url ->
        onAddFavorite(title, url)
        showAddDialog = false
      },
      onDelete = {},
      onDismiss = { showAddDialog = false },
    )
  }

  editingFavorite?.let { fav ->
    FavoriteEditorDialog(
      titleText = "Editar favorito",
      initialTitle = fav.title,
      initialUrl = fav.url,
      bookmarks = bookmarks,
      showDelete = true,
      onSave = { title, url ->
        onUpdateFavorite(fav.id, title, url)
        editingFavorite = null
      },
      onDelete = {
        onRemoveFavorite(fav.id)
        editingFavorite = null
      },
      onDismiss = { editingFavorite = null },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteTile(
  favorite: FavoriteSite,
  editMode: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val iconVec = remember(favorite.url, favorite.isBitwarden) {
    val u = favorite.url.lowercase()
    when {
      favorite.isBitwarden -> Icons.Filled.VpnKey
      u == WorkspaceStore.DEX_STORE_EXTENSIONS_URL -> Icons.Filled.Storefront
      u.contains("addons.mozilla.org") -> Icons.Filled.Extension
      u.contains("wikipedia") -> Icons.Filled.MenuBook
      u.contains("github") -> Icons.Filled.Code
      u.contains("duckduckgo") -> Icons.Filled.Public
      else -> null
    }
  }
  val monogram = remember(favorite.title, favorite.url) {
    val host = UrlUtils.displayHost(favorite.url).removePrefix("www.")
    (favorite.title.ifBlank { host }).trim().take(1).uppercase()
  }
  val scale by animateFloatAsState(
    targetValue = if (editMode) 0.96f else 1f,
    animationSpec = spring(dampingRatio = 0.7f),
    label = "fav_tile_scale",
  )

  val toneIndex = remember(favorite.url, favorite.title) {
    kotlin.math.abs((favorite.url.ifBlank { favorite.title }).hashCode()) % 3
  }
  val tileBg = when {
    favorite.isBitwarden -> MaterialTheme.colorScheme.primaryContainer
    toneIndex == 0 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    toneIndex == 1 -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
    else -> MaterialTheme.colorScheme.surfaceContainerHigh
  }
  val tileFg = when {
    favorite.isBitwarden -> MaterialTheme.colorScheme.onPrimaryContainer
    toneIndex == 0 -> MaterialTheme.colorScheme.onSecondaryContainer
    toneIndex == 1 -> MaterialTheme.colorScheme.onTertiaryContainer
    else -> MaterialTheme.colorScheme.primary
  }

  val tileInteraction = rememberKomaInteraction()
  Column(
    modifier = modifier
      .komaBouncyScale(tileInteraction, pressedScale = 0.93f)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(18.dp))
      .combinedClickable(
        interactionSource = tileInteraction,
        indication = LocalIndication.current,
        onClick = onClick,
        onLongClick = onLongClick,
      )
      .padding(vertical = 6.dp, horizontal = 4.dp)
      .testTag("favorite_tile_${favorite.id}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(contentAlignment = Alignment.TopEnd) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = tileBg,
        border = BorderStroke(
          1.dp,
          if (editMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
        ),
        tonalElevation = if (favorite.isBitwarden) 2.dp else 1.dp,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (iconVec != null) {
            Icon(
              imageVector = iconVec,
              contentDescription = favorite.title,
              tint = tileFg,
              modifier = Modifier.size(24.dp),
            )
          } else {
            Text(
              text = monogram.ifBlank { "•" },
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = tileFg,
            )
          }
        }
      }
      androidx.compose.animation.AnimatedVisibility(
        visible = editMode,
        enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(22.dp)
            .clip(CircleShape)
            .clickable(onClick = onRemove),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.Filled.Delete,
              contentDescription = com.example.ui.localizedUiText("Quitar ${favorite.title}"),
              tint = MaterialTheme.colorScheme.onError,
              modifier = Modifier.size(13.dp),
            )
          }
        }
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = favorite.title,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun AddFavoriteTile(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val addInteraction = rememberKomaInteraction()
  Column(
    modifier = modifier
      .komaBouncyScale(addInteraction, pressedScale = 0.93f)
      .clip(RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = addInteraction,
        indication = LocalIndication.current,
        onClick = onClick,
      )
      .padding(vertical = 6.dp, horizontal = 4.dp)
      .testTag("ntp_add_favorite_tile"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
      modifier = Modifier.size(56.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = com.example.ui.localizedUiText("Añadir favorito"),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = com.example.ui.localizedUiText("Añadir"),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}

@Composable
private fun FavoriteEditorDialog(
  titleText: String,
  initialTitle: String,
  initialUrl: String,
  bookmarks: List<BookmarkEntity>,
  showDelete: Boolean,
  onSave: (title: String, url: String) -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var titleDraft by remember(initialTitle) { mutableStateOf(initialTitle) }
  var urlDraft by remember(initialUrl) { mutableStateOf(initialUrl) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = { Text(com.example.ui.localizedUiText(titleText), style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = titleDraft,
          onValueChange = { titleDraft = it },
          label = { Text(com.example.ui.localizedUiText("Nombre")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("favorite_title_input"),
        )
        OutlinedTextField(
          value = urlDraft,
          onValueChange = { urlDraft = it },
          label = { Text(com.example.ui.localizedUiText("Dirección URL")) },
          placeholder = { Text(com.example.ui.localizedUiText("https://ejemplo.com")) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("favorite_url_input"),
        )
        if (bookmarks.isNotEmpty() && !showDelete) {
          Text(
            text = com.example.ui.localizedUiText("O elige un marcador:"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            bookmarks.take(6).forEach { bm ->
              AssistChip(
                onClick = {
                  titleDraft = bm.title
                  urlDraft = bm.url
                },
                leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text(bm.title, maxLines = 1, fontSize = 11.sp) },
              )
            }
          }
        }
        if (showDelete) {
          TextButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Quitar favorito"), color = MaterialTheme.colorScheme.error)
          }
        }
      }
    },
    confirmButton = {
      Button(
        enabled = urlDraft.isNotBlank(),
        onClick = { onSave(titleDraft, urlDraft) },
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
private fun QuickShortcutPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val pillInteraction = rememberKomaInteraction()
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.62f),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .komaBouncyScale(pillInteraction, pressedScale = 0.94f)
      .clip(RoundedCornerShape(16.dp))
      .clickable(
        interactionSource = pillInteraction,
        indication = LocalIndication.current,
        onClick = onClick,
      )
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = com.example.ui.localizedUiText(label),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        maxLines = 1,
      )
    }
  }
}
