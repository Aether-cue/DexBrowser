package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PendingExtensionPrompt
import com.example.data.SecurityInfo
import com.example.engine.ActivePopupState
import com.example.ui.PendingChoicePrompt
import com.example.ui.PendingContextMenu
import com.example.ui.theme.KomaMotion
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoSession

@Composable
fun ExtensionPopupSheet(
  popup: ActivePopupState,
  onOpenAsPage: () -> Unit,
  onOpenOptions: () -> Unit,
  onDismiss: () -> Unit,
) {
  val surfaceBgColor = MaterialTheme.colorScheme.surfaceContainerLow
  val coverColorArgb = remember(surfaceBgColor) {
    android.graphics.Color.argb(
      255,
      (surfaceBgColor.red * 255).toInt(),
      (surfaceBgColor.green * 255).toInt(),
      (surfaceBgColor.blue * 255).toInt(),
    )
  }
  val scrimInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val cardInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val popupScale = remember(popup.extensionId) { Animatable(0.92f) }
  val popupAlpha = remember(popup.extensionId) { Animatable(0f) }

  LaunchedEffect(popup.extensionId) {
    launch { popupScale.animateTo(1f, animationSpec = KomaMotion.ExpressiveSpring) }
    launch { popupAlpha.animateTo(1f, animationSpec = tween(180)) }
  }

  // Render in the Activity window itself (instead of a separate DialogWindow)
  // and back GeckoView with BACKEND_TEXTURE_VIEW + explicit dimensions so
  // rounded clipping, IME resizing, and full popup height render without cutting off.
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.52f * popupAlpha.value))
      .clickable(
        interactionSource = scrimInteraction,
        indication = null,
        onClick = onDismiss,
      )
      .statusBarsPadding()
      .navigationBarsPadding()
      .imePadding()
      .padding(horizontal = 10.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      val headerHeight = 58.dp
      val popupWidth = minOf(maxWidth, 430.dp).coerceAtLeast(280.dp)
      val popupHeight = minOf(maxHeight, 760.dp).coerceAtLeast(320.dp)
      val webHeight = (popupHeight - headerHeight - 1.dp).coerceAtLeast(220.dp)

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = surfaceBgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)),
        tonalElevation = 8.dp,
        shadowElevation = 16.dp,
        modifier = Modifier
          .width(popupWidth)
          .height(popupHeight)
          .graphicsLayer {
            scaleX = popupScale.value
            scaleY = popupScale.value
            alpha = popupAlpha.value
          }
          .clickable(
            interactionSource = cardInteraction,
            indication = null,
            onClick = {},
          )
          .testTag("extension_floating_popup"),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(headerHeight)
              .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (popup.iconBitmap != null) {
              val bmp = remember(popup.iconBitmap) { popup.iconBitmap.asImageBitmap() }
              Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                  .size(24.dp)
                  .clip(CircleShape),
              )
            } else {
              Icon(
                imageVector = Icons.Filled.Extension,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = popup.extensionName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = com.example.ui.localizedUiText("Menú flotante"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { popup.session.reload() },
              modifier = Modifier.testTag("extension_popup_reload"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = com.example.ui.localizedUiText("Recargar extensión"),
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(
              onClick = onOpenAsPage,
              modifier = Modifier.testTag("extension_popup_open_as_page"),
            ) {
              Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = com.example.ui.localizedUiText("Abrir como página de extensión"),
                modifier = Modifier.size(19.dp),
              )
            }
            if (!popup.optionsPageUrl.isNullOrBlank()) {
              IconButton(
                onClick = onOpenOptions,
                modifier = Modifier.testTag("extension_popup_open_options"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Settings,
                  contentDescription = com.example.ui.localizedUiText("Opciones de la extensión"),
                  modifier = Modifier.size(19.dp),
                )
              }
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("extension_popup_close"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = com.example.ui.localizedUiText("Cerrar menú flotante"),
                modifier = Modifier.size(20.dp),
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
          BrowserHostView(
            session = popup.session,
            useTextureView = true,
            coverColor = coverColorArgb,
            modifier = Modifier
              .width(popupWidth)
              .height(webHeight),
          )
        }
      }
    }
  }
}

@Composable
fun BitwardenAutofillBar(
  host: String,
  onFillClick: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interaction = rememberKomaInteraction()
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    tonalElevation = 6.dp,
    shadowElevation = 8.dp,
    modifier = modifier
      .komaBouncyScale(interaction, pressedScale = 0.97f)
      .clip(RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
      ) { onFillClick() }
      .testTag("bitwarden_autofill_bar"),
  ) {
    Row(
      modifier = Modifier
        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.VpnKey,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f, fill = false)) {
        Text(
          text = com.example.ui.localizedUiText("Rellenar con Bitwarden"),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (host.isNotBlank()) {
          Text(
            text = host,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(Modifier.width(6.dp))
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("bitwarden_autofill_dismiss"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = com.example.ui.localizedUiText("Ocultar sugerencia de Bitwarden"),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun ChoicePromptDialog(prompt: PendingChoicePrompt) {
  val selectedSet = remember(prompt) {
    mutableStateListOf<GeckoSession.PromptDelegate.ChoicePrompt.Choice>().apply {
      prompt.items.filter { it.selected && it.choiceRef != null }.forEach { item ->
        item.choiceRef?.let { add(it) }
      }
    }
  }

  AlertDialog(
    onDismissRequest = prompt.onCancel,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = {
      Text(
        text = prompt.title,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    },
    text = {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 360.dp),
      ) {
        items(prompt.items, key = { "${it.id}_${it.label}_${it.isGroupHeader}" }) { item ->
          if (item.isGroupHeader) {
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp),
            )
          } else {
            val choice = item.choiceRef
            val isChecked = choice != null && selectedSet.any { it.id == choice.id }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !item.disabled && choice != null) {
                  if (choice != null) {
                    if (prompt.isMultiple) {
                      if (selectedSet.any { it.id == choice.id }) {
                        selectedSet.removeAll { it.id == choice.id }
                      } else {
                        selectedSet.add(choice)
                      }
                    } else {
                      prompt.onSelectSingle(choice)
                    }
                  }
                }
                .padding(horizontal = 6.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (prompt.isMultiple) {
                Checkbox(
                  checked = isChecked,
                  onCheckedChange = null,
                  enabled = !item.disabled,
                )
              } else {
                RadioButton(
                  selected = item.selected,
                  onClick = null,
                  enabled = !item.disabled,
                )
              }
              Spacer(Modifier.width(10.dp))
              Text(
                text = item.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (item.disabled) {
                  MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f),
              )
              if (!prompt.isMultiple && item.selected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      if (prompt.isMultiple) {
        Button(onClick = { prompt.onSelectMultiple(selectedSet.toList()) }) {
          Text(com.example.ui.localizedUiText("Aceptar"))
        }
      } else {
        TextButton(onClick = prompt.onCancel) {
          Text(com.example.ui.localizedUiText("Cerrar"))
        }
      }
    },
    dismissButton = if (prompt.isMultiple) {
      {
        TextButton(onClick = prompt.onCancel) {
          Text(com.example.ui.localizedUiText("Cancelar"))
        }
      }
    } else null,
  )
}

@Composable
fun WebContextMenuDialog(
  menu: PendingContextMenu,
  onCopyUrl: (String) -> Unit,
) {
  AlertDialog(
    onDismissRequest = menu.onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = {
      Text(
        text = menu.title,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.titleMedium,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val targetUrl = menu.linkUrl ?: menu.srcUrl
        if (!targetUrl.isNullOrBlank()) {
          Text(
            text = targetUrl,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 6.dp),
          )
          ContextActionRow(
            icon = Icons.Filled.Add,
            label = "Abrir en nueva pestaña",
            onClick = menu.onOpenInNewTab,
          )
          ContextActionRow(
            icon = Icons.Filled.VisibilityOff,
            label = "Abrir en pestaña privada",
            onClick = menu.onOpenPrivateTab,
          )
          ContextActionRow(
            icon = Icons.Filled.ContentCopy,
            label = "Copiar enlace",
            onClick = {
              onCopyUrl(targetUrl)
              menu.onDismiss()
            },
          )
        }
        if (menu.showBitwardenAction) {
          ContextActionRow(
            icon = Icons.Filled.VpnKey,
            label = "Rellenar con Bitwarden",
            highlight = true,
            onClick = menu.onOpenBitwardenPopup,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = menu.onDismiss) {
        Text(com.example.ui.localizedUiText("Cerrar"))
      }
    },
  )
}

@Composable
private fun ContextActionRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  highlight: Boolean = false,
  onClick: () -> Unit,
) {
  val interaction = rememberKomaInteraction()
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .komaBouncyScale(interaction, pressedScale = 0.98f)
      .clip(RoundedCornerShape(12.dp))
      .clickable(
        interactionSource = interaction,
        indication = LocalIndication.current,
      ) { onClick() }
      .padding(horizontal = 10.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
    Spacer(Modifier.width(12.dp))
    Text(
      text = com.example.ui.localizedUiText(label),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun ExtensionInstallPromptDialog(prompt: PendingExtensionPrompt) {
  AlertDialog(
    onDismissRequest = { prompt.onDecision(false) },
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = {
      Icon(Icons.Filled.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    },
    title = { Text(com.example.ui.localizedUiText("¿Instalar ${prompt.name}?")) },
    text = {
      Column {
        if (prompt.version.isNotBlank()) {
          Text(
            text = com.example.ui.localizedUiText("Versión ${prompt.version}"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
        }
        if (prompt.permissions.isEmpty()) {
          Text(com.example.ui.localizedUiText("Esta extensión no solicita permisos especiales."))
        } else {
          Text(
            text = com.example.ui.localizedUiText("Permisos solicitados:"),
            style = MaterialTheme.typography.labelLarge,
          )
          Spacer(Modifier.height(6.dp))
          prompt.permissions.take(6).forEach { perm ->
            Text(
              text = com.example.ui.localizedUiText("• $perm"),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { prompt.onDecision(true) },
        modifier = Modifier.testTag("extension_prompt_allow"),
      ) {
        Text(com.example.ui.localizedUiText("Instalar"))
      }
    },
    dismissButton = {
      TextButton(
        onClick = { prompt.onDecision(false) },
        modifier = Modifier.testTag("extension_prompt_deny"),
      ) {
        Text(com.example.ui.localizedUiText("Cancelar"))
      }
    },
  )
}

@Composable
fun SiteSecurityDialog(
  url: String,
  securityInfo: SecurityInfo,
  trackersBlocked: Int,
  siteRule: com.example.data.SiteRule? = null,
  onEditSiteRules: (() -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = {
      Icon(
        imageVector = if (securityInfo.isSecure) Icons.Filled.Lock else Icons.Filled.LockOpen,
        contentDescription = null,
        tint = if (securityInfo.isSecure) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
      )
    },
    title = {
      Text(com.example.ui.localizedUiText(if (securityInfo.isSecure) "Conexión segura (HTTPS)" else "Conexión no cifrada"))
    },
    text = {
      Column {
        if (securityInfo.host.isNotBlank()) {
          Text(
            text = securityInfo.host,
            style = MaterialTheme.typography.titleSmall,
          )
          Spacer(Modifier.height(6.dp))
        }
        Text(
          text = url,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (securityInfo.issuer.isNotBlank()) {
          Spacer(Modifier.height(10.dp))
          Text(
            text = com.example.ui.localizedUiText("Certificado emitido por:"),
            style = MaterialTheme.typography.labelMedium,
          )
          Text(
            text = securityInfo.issuer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Filled.Shield,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = com.example.ui.localizedUiText("Rastreadores bloqueados en esta página: $trackersBlocked"),
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
        if (siteRule != null && siteRule.hasCustomOverrides()) {
          Spacer(Modifier.height(8.dp))
          Text(
            text = com.example.ui.localizedUiText("Este dominio tiene reglas personalizadas activas."),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    },
    confirmButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onEditSiteRules != null && securityInfo.host.isNotBlank()) {
          androidx.compose.material3.FilledTonalButton(
            onClick = {
              onDismiss()
              onEditSiteRules()
            },
          ) {
            Text(com.example.ui.localizedUiText("Permisos y reglas"))
          }
        }
        TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cerrar")) }
      }
    },
  )
}
