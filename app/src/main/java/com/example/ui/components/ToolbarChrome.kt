package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Translate
import com.example.data.BookmarkEntity
import com.example.data.FindInPageState
import com.example.data.HistoryEntity
import com.example.data.KomaSpace
import com.example.data.SearchEnginePreset
import com.example.data.TabState
import com.example.data.TranslationStatus
import com.example.engine.UrlUtils
import com.example.ui.theme.KomaMotion
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction

@Composable
fun CompactTopChrome(
  tabCount: Int,
  activeTab: TabState,
  uBlockBadge: String?,
  activeExtensionsCount: Int,
  activeSpace: KomaSpace? = null,
  onToggleTabMute: (() -> Unit)? = null,
  onOpenTranslationRestore: (() -> Unit)? = null,
  onOpenOmnibox: () -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReloadOrStop: () -> Unit,
  onOpenUBlock: () -> Unit,
  onOpenBitwarden: () -> Unit,
  onOpenExtensionsMenu: () -> Unit,
  onOpenTabs: () -> Unit,
  onOpenMenu: () -> Unit,
  onOpenSecurity: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      val isWide = maxWidth >= 640.dp
      Column(modifier = Modifier.fillMaxWidth()) {
        if (isWide) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onBack,
              enabled = activeTab.canGoBack && !activeTab.isHomePage,
              modifier = Modifier.testTag("compact_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = com.example.ui.localizedUiText("Atrás"),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onForward,
              enabled = activeTab.canGoForward && !activeTab.isHomePage,
              modifier = Modifier.testTag("compact_forward_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = com.example.ui.localizedUiText("Adelante"),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onReloadOrStop,
              enabled = !activeTab.isHomePage,
              modifier = Modifier.testTag("compact_reload_button"),
            ) {
              Icon(
                imageVector = if (activeTab.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                contentDescription = com.example.ui.localizedUiText(if (activeTab.isLoading) "Detener" else "Recargar"),
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(Modifier.width(4.dp))
            AddressBarPill(
              tab = activeTab,
              activeSpace = activeSpace,
              onToggleMute = onToggleTabMute,
              onRestoreTranslation = onOpenTranslationRestore,
              onClick = onOpenOmnibox,
              onSecurityClick = onOpenSecurity,
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            ShieldActionButton(
              badgeText = uBlockBadge,
              onClick = onOpenUBlock,
            )
            IconButton(
              onClick = onOpenBitwarden,
              modifier = Modifier.testTag("compact_bitwarden_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.VpnKey,
                contentDescription = com.example.ui.localizedUiText("Extensión Bitwarden"),
                modifier = Modifier.size(20.dp),
                tint = if (activeTab.isBitwardenVault) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }
            ExtensionsActionButton(
              count = activeExtensionsCount,
              onClick = onOpenExtensionsMenu,
              testTag = "compact_extensions_menu_button",
            )
            TabCounterButton(
              count = tabCount,
              isPrivate = activeTab.isPrivate,
              onClick = onOpenTabs,
            )
            IconButton(
              onClick = onOpenMenu,
              modifier = Modifier.testTag("toolbar_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = com.example.ui.localizedUiText("Menú"),
                modifier = Modifier.size(21.dp),
              )
            }
          }
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AddressBarPill(
              tab = activeTab,
              activeSpace = activeSpace,
              onToggleMute = onToggleTabMute,
              onRestoreTranslation = onOpenTranslationRestore,
              onClick = onOpenOmnibox,
              onSecurityClick = onOpenSecurity,
              modifier = Modifier.weight(1f),
            )
            TabCounterButton(
              count = tabCount,
              isPrivate = activeTab.isPrivate,
              onClick = onOpenTabs,
            )
            IconButton(
              onClick = onOpenMenu,
              modifier = Modifier.testTag("toolbar_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = com.example.ui.localizedUiText("Menú"),
                modifier = Modifier.size(21.dp),
              )
            }
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onBack,
                enabled = activeTab.canGoBack && !activeTab.isHomePage,
                modifier = Modifier.testTag("compact_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = com.example.ui.localizedUiText("Atrás"),
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = onForward,
                enabled = activeTab.canGoForward && !activeTab.isHomePage,
                modifier = Modifier.testTag("compact_forward_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = com.example.ui.localizedUiText("Adelante"),
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = onReloadOrStop,
                enabled = !activeTab.isHomePage,
                modifier = Modifier.testTag("compact_reload_button"),
              ) {
                Icon(
                  imageVector = if (activeTab.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                  contentDescription = com.example.ui.localizedUiText(if (activeTab.isLoading) "Detener" else "Recargar"),
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              ShieldActionButton(
                badgeText = uBlockBadge,
                onClick = onOpenUBlock,
              )
              IconButton(
                onClick = onOpenBitwarden,
                modifier = Modifier.testTag("compact_bitwarden_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.VpnKey,
                  contentDescription = com.example.ui.localizedUiText("Extensión Bitwarden"),
                  modifier = Modifier.size(20.dp),
                  tint = if (activeTab.isBitwardenVault) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }
              ExtensionsActionButton(
                count = activeExtensionsCount,
                onClick = onOpenExtensionsMenu,
                testTag = "compact_extensions_menu_button",
              )
            }
          }
        }
        LoadingProgressBar(tab = activeTab)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
      }
    }
  }
}

@Composable
fun LeftRailChrome(
  tabCount: Int,
  activeTab: TabState,
  uBlockBadge: String?,
  activeExtensionsCount: Int,
  onOpenOmnibox: () -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReloadOrStop: () -> Unit,
  onOpenUBlock: () -> Unit,
  onOpenBitwarden: () -> Unit,
  onOpenExtensionsMenu: () -> Unit,
  onOpenTabs: () -> Unit,
  onOpenMenu: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 2.dp,
    modifier = Modifier
      .width(60.dp)
      .fillMaxHeight(),
  ) {
    Row(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val railAddrInteraction = rememberKomaInteraction()
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .komaBouncyScale(railAddrInteraction, pressedScale = 0.90f)
            .size(44.dp)
            .clip(CircleShape)
            .clickable(
              interactionSource = railAddrInteraction,
              indication = LocalIndication.current,
            ) { onOpenOmnibox() }
            .testTag("rail_address_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (activeTab.isHomePage) Icons.Filled.Search else Icons.Outlined.Lock,
              contentDescription = com.example.ui.localizedUiText("Buscar o escribir dirección"),
              modifier = Modifier.size(20.dp),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
        Spacer(Modifier.height(6.dp))
        IconButton(
          onClick = onBack,
          enabled = activeTab.canGoBack && !activeTab.isHomePage,
          modifier = Modifier.testTag("rail_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = com.example.ui.localizedUiText("Atrás"),
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = onForward,
          enabled = activeTab.canGoForward && !activeTab.isHomePage,
          modifier = Modifier.testTag("rail_forward_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = com.example.ui.localizedUiText("Adelante"),
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = onReloadOrStop,
          enabled = !activeTab.isHomePage,
          modifier = Modifier.testTag("rail_reload_button"),
        ) {
          Icon(
            imageVector = if (activeTab.isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
            contentDescription = com.example.ui.localizedUiText(if (activeTab.isLoading) "Detener" else "Recargar"),
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ShieldActionButton(badgeText = uBlockBadge, onClick = onOpenUBlock)
        IconButton(
          onClick = onOpenBitwarden,
          modifier = Modifier.testTag("rail_bitwarden_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.VpnKey,
            contentDescription = com.example.ui.localizedUiText("Extensión Bitwarden"),
            modifier = Modifier.size(20.dp),
            tint = if (activeTab.isBitwardenVault) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
        ExtensionsActionButton(
          count = activeExtensionsCount,
          onClick = onOpenExtensionsMenu,
          testTag = "rail_extensions_menu_button",
        )
        TabCounterButton(
          count = tabCount,
          isPrivate = activeTab.isPrivate,
          onClick = onOpenTabs,
        )
        IconButton(
          onClick = onOpenMenu,
          modifier = Modifier.testTag("rail_menu_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = com.example.ui.localizedUiText("Menú"),
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
    Box(
      modifier = Modifier
        .width(1.dp)
        .fillMaxHeight()
        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
    )
    }
  }
}

@Composable
fun QuickAccessBottomChrome(
  tabCount: Int,
  activeTab: TabState,
  uBlockBadge: String?,
  activeExtensionsCount: Int,
  isTabsViewOpen: Boolean,
  onOpenOmnibox: () -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onOpenUBlock: () -> Unit,
  onOpenBitwarden: () -> Unit,
  onOpenExtensionsMenu: () -> Unit,
  onToggleTabs: () -> Unit,
  onOpenMenu: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 4.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding(),
    ) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
      if (!isTabsViewOpen) {
        LoadingProgressBar(tab = activeTab)
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val quickAddrInteraction = rememberKomaInteraction()
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .komaBouncyScale(quickAddrInteraction, pressedScale = 0.90f)
              .size(40.dp)
              .clip(CircleShape)
              .clickable(
                interactionSource = quickAddrInteraction,
                indication = LocalIndication.current,
              ) { onOpenOmnibox() }
              .testTag("quick_address_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (activeTab.isHomePage) Icons.Filled.Search else Icons.Outlined.Lock,
                contentDescription = com.example.ui.localizedUiText("Buscar o escribir dirección"),
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          IconButton(
            onClick = onBack,
            enabled = !isTabsViewOpen && activeTab.canGoBack && !activeTab.isHomePage,
            modifier = Modifier.testTag("quick_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = com.example.ui.localizedUiText("Atrás"),
              modifier = Modifier.size(20.dp),
            )
          }

          IconButton(
            onClick = onForward,
            enabled = !isTabsViewOpen && activeTab.canGoForward && !activeTab.isHomePage,
            modifier = Modifier.testTag("quick_forward_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = com.example.ui.localizedUiText("Adelante"),
              modifier = Modifier.size(20.dp),
            )
          }
        }

        // Centered prominent Tabs toggle button
        val centerBg by animateColorAsState(
          targetValue = if (isTabsViewOpen) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.primaryContainer
          },
          animationSpec = KomaMotion.ColorSpring,
          label = "quick_center_bg",
        )
        val centerFg by animateColorAsState(
          targetValue = if (isTabsViewOpen) {
            MaterialTheme.colorScheme.onPrimary
          } else {
            MaterialTheme.colorScheme.onPrimaryContainer
          },
          animationSpec = KomaMotion.ColorSpring,
          label = "quick_center_fg",
        )
        val centerTabsInteraction = rememberKomaInteraction()
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = centerBg,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .komaBouncyScale(centerTabsInteraction, pressedScale = 0.90f)
            .width(58.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
              interactionSource = centerTabsInteraction,
              indication = LocalIndication.current,
            ) { onToggleTabs() }
            .testTag("quick_center_tabs_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Box(
              modifier = Modifier
                .size(23.dp)
                .border(
                  width = 2.dp,
                  color = centerFg,
                  shape = RoundedCornerShape(7.dp),
                ),
              contentAlignment = Alignment.Center,
            ) {
              AnimatedContent(
                targetState = if (tabCount > 99) "∞" else tabCount.toString(),
                transitionSpec = {
                  (fadeIn() + slideInVertically { -it / 2 }) togetherWith
                    (fadeOut() + slideOutVertically { it / 2 })
                },
                label = "quick_tab_count",
              ) { label ->
                Text(
                  text = label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = centerFg,
                  style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ShieldActionButton(
            badgeText = uBlockBadge,
            onClick = onOpenUBlock,
          )

          IconButton(
            onClick = onOpenBitwarden,
            modifier = Modifier.testTag("quick_bitwarden_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.VpnKey,
              contentDescription = com.example.ui.localizedUiText("Extensión Bitwarden"),
              modifier = Modifier.size(20.dp),
              tint = if (activeTab.isBitwardenVault) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }

          ExtensionsActionButton(
            count = activeExtensionsCount,
            onClick = onOpenExtensionsMenu,
            testTag = "quick_extensions_menu_button",
          )

          IconButton(
            onClick = onOpenMenu,
            modifier = Modifier.testTag("quick_menu_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.MoreVert,
              contentDescription = com.example.ui.localizedUiText("Menú"),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AddressBarPill(
  tab: TabState,
  onClick: () -> Unit,
  onSecurityClick: () -> Unit,
  activeSpace: KomaSpace? = null,
  onToggleMute: (() -> Unit)? = null,
  onRestoreTranslation: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val label = when {
    tab.isHomePage -> com.example.ui.localizedUiText("Buscar o escribir dirección")
    tab.isExtensionPage -> com.example.ui.localizedUiText("Extensión") + " • " + com.example.ui.localizedUiText(tab.title)
    tab.isBitwardenVault -> "Bitwarden • ${UrlUtils.displayHost(tab.url)}"
    else -> UrlUtils.displayHost(tab.url).ifBlank { tab.url }
  }
  val pillInteraction = rememberKomaInteraction()
  val pillBg by animateColorAsState(
    targetValue = MaterialTheme.colorScheme.surfaceContainerHighest,
    animationSpec = KomaMotion.ColorSpring,
    label = "address_pill_bg",
  )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = pillBg,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .komaBouncyScale(pillInteraction, pressedScale = 0.985f)
      .height(44.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable(
        interactionSource = pillInteraction,
        indication = LocalIndication.current,
      ) { onClick() }
      .testTag("omnibox_pill"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(start = 2.dp, end = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = { if (!tab.isHomePage) onSecurityClick() else onClick() },
        modifier = Modifier.testTag("security_icon_button"),
      ) {
        val iconState = when {
          tab.isHomePage -> 0
          tab.isExtensionPage -> 1
          tab.isBitwardenVault -> 2
          tab.isSecure -> 3
          else -> 4
        }
        AnimatedContent(
          targetState = iconState,
          transitionSpec = {
            (scaleIn(spring(dampingRatio = 0.65f)) + fadeIn()) togetherWith
              (scaleOut() + fadeOut())
          },
          label = "address_security_icon",
        ) { state ->
          Icon(
            imageVector = when (state) {
              0 -> Icons.Filled.Search
              1 -> Icons.Filled.Extension
              2 -> Icons.Filled.VpnKey
              3 -> Icons.Filled.Lock
              else -> Icons.Filled.LockOpen
            },
            contentDescription = com.example.ui.localizedUiText(
              when (state) {
                0 -> "Buscar"
                1 -> "Página de extensión"
                3 -> "Conexión segura HTTPS"
                else -> "Conexión no cifrada"
              },
            ),
            modifier = Modifier.size(18.dp),
            tint = when (state) {
              1, 2, 3 -> MaterialTheme.colorScheme.primary
              0 -> MaterialTheme.colorScheme.onSurfaceVariant
              else -> MaterialTheme.colorScheme.tertiary
            },
          )
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = if (tab.isHomePage) {
          MaterialTheme.colorScheme.onSurfaceVariant
        } else {
          MaterialTheme.colorScheme.onSurface
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (!tab.isPrivate && activeSpace != null && activeSpace.id != KomaSpace.DEFAULT_SPACE_ID) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
          modifier = Modifier.padding(start = 4.dp),
        ) {
          Text(
            text = activeSpace.name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }
      if (tab.translationState.status == TranslationStatus.TRANSLATED && onRestoreTranslation != null) {
        IconButton(onClick = onRestoreTranslation) {
          Icon(
            imageVector = Icons.Filled.Translate,
            contentDescription = com.example.ui.localizedUiText("Página traducida · Toca para restaurar original"),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp),
          )
        }
      }
      if ((tab.hasAudioPlaying || tab.isMuted) && onToggleMute != null) {
        IconButton(onClick = onToggleMute) {
          Icon(
            imageVector = if (tab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = com.example.ui.localizedUiText(if (tab.isMuted) "Activar sonido" else "Silenciar pestaña"),
            tint = if (tab.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ExtensionsActionButton(
  count: Int,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(contentAlignment = Alignment.Center) {
    IconButton(
      onClick = onClick,
      modifier = Modifier.testTag(testTag),
    ) {
      Icon(
        imageVector = Icons.Filled.Extension,
        contentDescription = com.example.ui.localizedUiText("Menú flotante de extensiones"),
        modifier = Modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    androidx.compose.animation.AnimatedVisibility(
      visible = count > 0,
      enter = scaleIn(spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
      exit = scaleOut() + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 6.dp, end = 6.dp),
    ) {
      Box(
        modifier = Modifier
          .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(6.dp))
          .padding(horizontal = 3.dp, vertical = 1.dp),
      ) {
        Text(
          text = count.coerceAtMost(99).toString(),
          fontSize = 8.sp,
          lineHeight = 9.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
    }
  }
}

@Composable
private fun ShieldActionButton(
  badgeText: String?,
  onClick: () -> Unit,
) {
  Box(contentAlignment = Alignment.Center) {
    IconButton(
      onClick = onClick,
      modifier = Modifier.testTag("toolbar_ublock_button"),
    ) {
      Icon(
        imageVector = if (badgeText != null) Icons.Filled.Shield else Icons.Outlined.Shield,
        contentDescription = com.example.ui.localizedUiText("Bloqueador de contenido"),
        modifier = Modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    androidx.compose.animation.AnimatedVisibility(
      visible = !badgeText.isNullOrBlank(),
      enter = scaleIn(spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
      exit = scaleOut() + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 6.dp, end = 6.dp),
    ) {
      Box(
        modifier = Modifier
          .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
          .padding(horizontal = 3.dp, vertical = 1.dp),
      ) {
        AnimatedContent(
          targetState = badgeText.orEmpty().take(3),
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "ublock_badge_text",
        ) { badge ->
          Text(
            text = badge,
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun TabCounterButton(
  count: Int,
  isPrivate: Boolean,
  onClick: () -> Unit,
) {
  val frameColor by animateColorAsState(
    targetValue = if (isPrivate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = KomaMotion.ColorSpring,
    label = "tab_counter_border",
  )
  val textColor by animateColorAsState(
    targetValue = if (isPrivate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    animationSpec = KomaMotion.ColorSpring,
    label = "tab_counter_text",
  )
  IconButton(
    onClick = onClick,
    modifier = Modifier.testTag("toolbar_tabs_button"),
  ) {
    Box(
      modifier = Modifier
        .size(22.dp)
        .border(
          width = 1.8.dp,
          color = frameColor,
          shape = RoundedCornerShape(6.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = if (count > 99) "∞" else count.toString(),
        transitionSpec = {
          (fadeIn() + slideInVertically { -it / 2 }) togetherWith
            (fadeOut() + slideOutVertically { it / 2 })
        },
        label = "tab_counter_value",
      ) { valueText ->
        Text(
          text = valueText,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = textColor,
          style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
        )
      }
    }
  }
}

@Composable
fun LoadingProgressBar(tab: TabState) {
  val animatedProgress by animateFloatAsState(
    targetValue = (tab.progress / 100f).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = 380f),
    label = "page_progress",
  )
  AnimatedVisibility(
    visible = tab.isLoading,
    enter = fadeIn(),
    exit = fadeOut(),
  ) {
    LinearProgressIndicator(
      progress = { animatedProgress },
      modifier = Modifier
        .fillMaxWidth()
        .height(2.5.dp),
      color = MaterialTheme.colorScheme.primary,
      trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
  }
}

@Composable
fun AmoInstallBanner(
  extensionName: String,
  isAlreadyInstalled: Boolean = false,
  onInstall: () -> Unit,
  onOpenExtensions: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  Surface(
    color = if (isAlreadyInstalled) {
      MaterialTheme.colorScheme.secondaryContainer
    } else {
      MaterialTheme.colorScheme.primaryContainer
    },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Extension,
        contentDescription = null,
        tint = if (isAlreadyInstalled) {
          MaterialTheme.colorScheme.onSecondaryContainer
        } else {
          MaterialTheme.colorScheme.onPrimaryContainer
        },
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = com.example.ui.localizedUiText(
            if (isAlreadyInstalled) {
              "Ya instalada: $extensionName"
            } else {
              "Extensión detectada: $extensionName"
            },
          ),
          style = MaterialTheme.typography.labelLarge,
          color = if (isAlreadyInstalled) {
            MaterialTheme.colorScheme.onSecondaryContainer
          } else {
            MaterialTheme.colorScheme.onPrimaryContainer
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = com.example.ui.localizedUiText(
            if (isAlreadyInstalled) {
              "Esta extensión ya está activa en DexBrowser"
            } else {
              "Compatible con DexBrowser (Firefox)"
            },
          ),
          style = MaterialTheme.typography.bodySmall,
          color = if (isAlreadyInstalled) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
          } else {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
          },
        )
      }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isAlreadyInstalled) {
          MaterialTheme.colorScheme.surface
        } else {
          MaterialTheme.colorScheme.primary
        },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .clickable { if (isAlreadyInstalled) onOpenExtensions() else onInstall() }
          .testTag("amo_banner_install_button"),
      ) {
        Text(
          text = com.example.ui.localizedUiText(if (isAlreadyInstalled) "Gestionar" else "Instalar"),
          style = MaterialTheme.typography.labelLarge,
          color = if (isAlreadyInstalled) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onPrimary
          },
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("amo_banner_dismiss_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = com.example.ui.localizedUiText("Descartar"),
          modifier = Modifier.size(18.dp),
          tint = if (isAlreadyInstalled) {
            MaterialTheme.colorScheme.onSecondaryContainer
          } else {
            MaterialTheme.colorScheme.onPrimaryContainer
          },
        )
      }
    }
  }
}

@Composable
fun FindInPageBar(
  state: FindInPageState,
  onQueryChange: (String) -> Unit,
  onPrev: () -> Unit,
  onNext: () -> Unit,
  onClose: () -> Unit,
) {
  AnimatedVisibility(
    visible = state.isVisible,
    enter = expandVertically(spring(dampingRatio = 0.82f)) + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 4.dp,
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        BasicTextField(
          value = state.query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { onNext() }),
          modifier = Modifier
            .weight(1f)
            .focusRequester(focusRequester)
            .testTag("find_in_page_input"),
          decorationBox = { inner ->
            if (state.query.isEmpty()) {
              Text(
                text = com.example.ui.localizedUiText("Buscar en esta página…"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            inner()
          },
        )
        if (state.query.isNotEmpty()) {
          Text(
            text = com.example.ui.localizedUiText("${state.currentMatch}/${state.totalMatches}"),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp),
          )
        }
        IconButton(onClick = onPrev, modifier = Modifier.testTag("find_prev_button")) {
          Icon(Icons.Filled.KeyboardArrowUp, contentDescription = com.example.ui.localizedUiText("Anterior"))
        }
        IconButton(onClick = onNext, modifier = Modifier.testTag("find_next_button")) {
          Icon(Icons.Filled.KeyboardArrowDown, contentDescription = com.example.ui.localizedUiText("Siguiente"))
        }
        IconButton(onClick = onClose, modifier = Modifier.testTag("find_close_button")) {
          Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar búsqueda"))
        }
      }
    }
  }
}

@Composable
fun OmniboxOverlay(
  initialUrl: String,
  activeEngineId: String,
  searchEngineName: String,
  bookmarks: List<BookmarkEntity>,
  recentSearches: List<String>,
  history: List<HistoryEntity> = emptyList(),
  onCopyCurrentUrl: (() -> Unit)? = null,
  onSelectSearchEngine: (String) -> Unit,
  onSearchWithEngine: (String, String) -> Unit,
  onRemoveSearch: (String) -> Unit,
  onClearSearches: () -> Unit,
  onSubmit: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var fieldValue by remember {
    mutableStateOf(TextFieldValue(text = initialUrl, selection = TextRange(0, initialUrl.length)))
  }
  val focusRequester = remember { FocusRequester() }
  val activePreset = remember(activeEngineId) {
    SearchEnginePreset.entries.find { it.id == activeEngineId } ?: SearchEnginePreset.DUCKDUCKGO
  }

  val clipboardSnippet = remember {
    runCatching {
      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotBlank() && it != initialUrl }
    }.getOrNull()
  }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  val query = fieldValue.text.trim().lowercase()
  val bookmarkMatches = remember(query, bookmarks) {
    if (query.isEmpty()) bookmarks.take(4)
    else bookmarks.filter {
      it.title.lowercase().contains(query) || it.url.lowercase().contains(query)
    }.take(5)
  }
  val historyMatches = remember(query, history, bookmarkMatches) {
    val bmUrls = bookmarkMatches.map { it.url.lowercase() }.toSet()
    val pool = history.distinctBy { it.url.lowercase() }.filter { it.url.lowercase() !in bmUrls }
    if (query.isEmpty()) pool.take(4)
    else pool.filter {
      it.title.lowercase().contains(query) || it.url.lowercase().contains(query)
    }.take(5)
  }
  val searchMatches = remember(query, recentSearches) {
    if (query.isEmpty()) recentSearches.take(10)
    else recentSearches.filter { it.lowercase().contains(query) }.take(8)
  }
  val isLikelyQuery = remember(fieldValue.text) {
    val t = fieldValue.text.trim()
    t.isNotBlank() && (!t.contains('.') || t.contains(' '))
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxSize()
      .imePadding(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("omnibox_close_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Cerrar"))
        }
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          tonalElevation = 2.dp,
          modifier = Modifier
            .weight(1f)
            .height(48.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
              value = fieldValue,
              onValueChange = { fieldValue = it },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
              ),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
              keyboardActions = KeyboardActions(
                onGo = {
                  if (fieldValue.text.isNotBlank()) onSubmit(fieldValue.text)
                },
              ),
              modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .testTag("omnibox_text_input"),
              decorationBox = { inner ->
                if (fieldValue.text.isEmpty()) {
                  Text(
                    text = com.example.ui.localizedUiText("Buscar en ${activePreset.displayName} o URL"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                inner()
              },
            )
            if (fieldValue.text.isNotEmpty()) {
              IconButton(
                onClick = { fieldValue = TextFieldValue("") },
                modifier = Modifier.testTag("omnibox_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = com.example.ui.localizedUiText("Limpiar"),
                  modifier = Modifier.size(18.dp),
                )
              }
              if (fieldValue.text.isNotBlank()) {
                IconButton(
                  onClick = { onSubmit(fieldValue.text) },
                  modifier = Modifier.testTag("omnibox_go_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = com.example.ui.localizedUiText("Ir"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Quick search engine switcher strip
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(SearchEnginePreset.entries, key = { it.id }) { preset ->
          val isSelected = preset.id == activeEngineId
          FilterChip(
            selected = isSelected,
            onClick = {
              if (isLikelyQuery && fieldValue.text.isNotBlank()) {
                onSearchWithEngine(fieldValue.text.trim(), preset.id)
              } else {
                onSelectSearchEngine(preset.id)
              }
            },
            label = {
              Text(
                text = if (isLikelyQuery && !isSelected) {
                  com.example.ui.localizedUiText("En ${preset.displayName}")
                } else {
                  preset.displayName
                },
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            },
            leadingIcon = if (isSelected) {
              {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                )
              }
            } else null,
            modifier = Modifier.testTag("omnibox_engine_${preset.id}"),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
      ) {
        if (fieldValue.text.isNotBlank()) {
          item(key = "direct_go") {
            SuggestionRow(
              icon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
              title = fieldValue.text.trim(),
              subtitle = com.example.ui.localizedUiText("Ir o buscar en $searchEngineName"),
              onClick = { onSubmit(fieldValue.text) },
            )
          }
        }

        if (initialUrl.isNotBlank() && onCopyCurrentUrl != null && fieldValue.text == initialUrl) {
          item(key = "copy_current_url") {
            SuggestionRow(
              icon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
              title = com.example.ui.localizedUiText("Copiar dirección actual"),
              subtitle = UrlUtils.displayHost(initialUrl).ifBlank { initialUrl },
              onClick = {
                onCopyCurrentUrl()
                onDismiss()
              },
            )
          }
        }

        if (clipboardSnippet != null && fieldValue.text.isBlank()) {
          item(key = "clipboard_go") {
            val isUrl = clipboardSnippet.startsWith("http://") || clipboardSnippet.startsWith("https://") ||
              (clipboardSnippet.contains('.') && !clipboardSnippet.contains(' '))
            SuggestionRow(
              icon = { Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
              title = com.example.ui.localizedUiText(if (isUrl) "Abrir enlace copiado" else "Buscar texto copiado"),
              subtitle = clipboardSnippet.take(100),
              onClick = { onSubmit(clipboardSnippet) },
            )
          }
        }

        if (bookmarkMatches.isNotEmpty()) {
          item(key = "hdr_bookmarks") {
            Text(
              text = com.example.ui.localizedUiText("Marcadores"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
          }
          items(bookmarkMatches, key = { "bm_${it.id}" }) { bm ->
            SuggestionRow(
              icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
              title = bm.title,
              subtitle = bm.url,
              onClick = { onSubmit(bm.url) },
            )
          }
        }

        if (historyMatches.isNotEmpty()) {
          item(key = "hdr_history") {
            Text(
              text = com.example.ui.localizedUiText(if (query.isEmpty()) "Visitados recientemente" else "Historial"),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
          }
          items(historyMatches, key = { "hist_${it.id}" }) { entry ->
            SuggestionRow(
              icon = { Icon(Icons.Outlined.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
              title = entry.title.ifBlank { UrlUtils.displayHost(entry.url) },
              subtitle = UrlUtils.displayHost(entry.url).ifBlank { entry.url },
              onClick = { onSubmit(entry.url) },
            )
          }
        }

        if (searchMatches.isNotEmpty()) {
          item(key = "hdr_searches") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = com.example.ui.localizedUiText("Búsquedas recientes"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = com.example.ui.localizedUiText("Limpiar"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onClearSearches() }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("omnibox_clear_searches"),
              )
            }
          }
          items(searchMatches, key = { "sq_$it" }) { sq ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSubmit(sq) }
                .padding(start = 20.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
              Spacer(Modifier.width(16.dp))
              Text(
                text = sq,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = {
                  fieldValue = TextFieldValue(sq, TextRange(sq.length))
                },
              ) {
                Icon(
                  imageVector = Icons.Filled.NorthWest,
                  contentDescription = com.example.ui.localizedUiText("Rellenar búsqueda"),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(
                onClick = { onRemoveSearch(sq) },
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = com.example.ui.localizedUiText("Quitar búsqueda"),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SuggestionRow(
  icon: @Composable () -> Unit,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  val interaction = rememberKomaInteraction()
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .komaBouncyScale(interaction, pressedScale = 0.985f)
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
      ) { onClick() }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.size(38.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        icon()
      }
    }
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
