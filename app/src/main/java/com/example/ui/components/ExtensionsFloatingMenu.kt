package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExtensionCatalog
import com.example.data.ExtensionInstallStatus
import com.example.data.InstalledExtensionState
import com.example.ui.theme.komaBouncyScale
import com.example.ui.theme.rememberKomaInteraction

@Composable
fun ExtensionFloatingMenuDialog(
  extensions: List<InstalledExtensionState>,
  icons: Map<String, Bitmap>,
  onOpenPopup: (String) -> Unit,
  onOpenAsPage: (String) -> Unit,
  onOpenOptions: (String) -> Unit,
  onOpenBitwardenVault: () -> Unit,
  onManageExtensions: () -> Unit,
  onDismiss: () -> Unit,
) {
  val readyExtensions = remember(extensions) {
    extensions.filter { it.installStatus == ExtensionInstallStatus.READY && it.enabled }
  }
  val installingExtensions = remember(extensions) {
    extensions.filter { it.installStatus == ExtensionInstallStatus.INSTALLING }
  }
  val bitwarden = remember(readyExtensions) {
    readyExtensions.find { it.id == ExtensionCatalog.BITWARDEN_ID }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
      tonalElevation = 8.dp,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp)
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .animateContentSize()
        .testTag("extensions_floating_menu"),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Extension,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = com.example.ui.localizedUiText("Extensiones"),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = com.example.ui.localizedUiText("${readyExtensions.size} activas · panel flotante o página"),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          TextButton(
            onClick = {
              onDismiss()
              onManageExtensions()
            },
            modifier = Modifier.testTag("floating_menu_manage_extensions"),
          ) {
            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Gestionar"))
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("floating_menu_close")) {
            Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar menú de extensiones"))
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 460.dp),
          contentPadding = PaddingValues(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (bitwarden != null) {
            item(key = "bitwarden_highlight") {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    ExtensionIconBadge(
                      ext = bitwarden,
                      bitmap = icons[bitwarden.id],
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = com.example.ui.localizedUiText("Bitwarden"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                      Text(
                        text = com.example.ui.localizedUiText("Inicia sesión en la extensión y rellena contraseñas"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                      )
                    }
                  }
                  Spacer(Modifier.height(10.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    FilledTonalButton(
                      onClick = { onOpenPopup(bitwarden.id) },
                      modifier = Modifier
                        .weight(1f)
                        .testTag("floating_bitwarden_popup"),
                    ) {
                      Icon(Icons.Filled.WebAsset, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(com.example.ui.localizedUiText("Flotante"))
                    }
                    OutlinedButton(
                      onClick = { onOpenAsPage(bitwarden.id) },
                      modifier = Modifier
                        .weight(1f)
                        .testTag("floating_bitwarden_page"),
                    ) {
                      Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(com.example.ui.localizedUiText("Página"))
                    }
                  }
                  Spacer(Modifier.height(6.dp))
                  TextButton(
                    onClick = onOpenBitwardenVault,
                    modifier = Modifier
                      .align(Alignment.End)
                      .testTag("floating_bitwarden_web_vault"),
                  ) {
                    Icon(Icons.Filled.VpnKey, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(com.example.ui.localizedUiText("Abrir bóveda web (vault.bitwarden)"))
                  }
                }
              }
            }
          }

          if (installingExtensions.isNotEmpty()) {
            item(key = "installing_notice") {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                  Spacer(Modifier.width(10.dp))
                  Text(
                    text = com.example.ui.localizedUiText("Instalando ${installingExtensions.joinToString(", ") { it.name }}…"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          if (readyExtensions.isEmpty() && installingExtensions.isEmpty()) {
            item(key = "empty_extensions") {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = com.example.ui.localizedUiText("No hay extensiones activas"),
                  style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  text = com.example.ui.localizedUiText("Instala o activa Bitwarden, uBlock Origin o cualquier .xpi desde Gestionar."),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(onClick = {
                  onDismiss()
                  onManageExtensions()
                }) {
                  Text(com.example.ui.localizedUiText("Ir a Extensiones"))
                }
              }
            }
          }

          items(readyExtensions, key = { "float_ext_${it.id}" }) { ext ->
            val interaction = rememberKomaInteraction()
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
              modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .komaBouncyScale(interaction, pressedScale = 0.98f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                  interactionSource = interaction,
                  indication = LocalIndication.current,
                ) { onOpenPopup(ext.id) }
                .testTag("floating_ext_row_${ext.name.lowercase().replace(' ', '_')}"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ExtensionIconBadge(ext = ext, bitmap = icons[ext.id])
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = ext.name,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (!ext.badgeText.isNullOrBlank()) {
                      Spacer(Modifier.width(6.dp))
                      Box(
                        modifier = Modifier
                          .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                          .padding(horizontal = 5.dp, vertical = 1.dp),
                      ) {
                        Text(
                          text = ext.badgeText,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.onPrimary,
                        )
                      }
                    }
                  }
                  Text(
                    text = com.example.ui.localizedUiText(
                      if (ext.version.isNotBlank()) "v${ext.version} · Toca para menú flotante" else "Toca para menú flotante",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(
                  onClick = { onOpenPopup(ext.id) },
                  modifier = Modifier.testTag("ext_float_btn_${ext.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.WebAsset,
                    contentDescription = com.example.ui.localizedUiText("Abrir menú flotante de ${ext.name}"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                }
                IconButton(
                  onClick = { onOpenAsPage(ext.id) },
                  modifier = Modifier.testTag("ext_page_btn_${ext.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.OpenInNew,
                    contentDescription = com.example.ui.localizedUiText("Abrir página de ${ext.name}"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                  )
                }
                if (!ext.optionsPageUrl.isNullOrBlank()) {
                  IconButton(
                    onClick = { onOpenOptions(ext.id) },
                    modifier = Modifier.testTag("ext_options_btn_${ext.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Settings,
                      contentDescription = com.example.ui.localizedUiText("Opciones de ${ext.name}"),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(19.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ExtensionIconBadge(
  ext: InstalledExtensionState,
  bitmap: Bitmap?,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
    modifier = modifier.size(38.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (bitmap != null) {
        val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
        Image(
          bitmap = imageBitmap,
          contentDescription = null,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(26.dp)
            .clip(CircleShape),
        )
      } else {
        Icon(
          imageVector = when (ext.id) {
            ExtensionCatalog.UBLOCK_ID -> Icons.Filled.Shield
            ExtensionCatalog.BITWARDEN_ID -> Icons.Filled.VpnKey
            else -> Icons.Filled.Extension
          },
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
