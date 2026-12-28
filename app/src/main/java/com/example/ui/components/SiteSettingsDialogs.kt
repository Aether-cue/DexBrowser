package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExternalAppRuleMode
import com.example.data.PendingExternalAppPrompt
import com.example.data.PendingWebPermissionPrompt
import com.example.data.PermissionDecision
import com.example.data.SiteRule
import com.example.data.SiteRuleTriState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SitePermissionsRuleDialog(
  host: String,
  initialRule: SiteRule?,
  onSave: (SiteRule) -> Unit,
  onReset: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val cleanHost = host.lowercase().trim()
  var camera by remember(initialRule) { mutableStateOf(initialRule?.camera ?: PermissionDecision.ASK) }
  var mic by remember(initialRule) { mutableStateOf(initialRule?.microphone ?: PermissionDecision.ASK) }
  var location by remember(initialRule) { mutableStateOf(initialRule?.location ?: PermissionDecision.ASK) }
  var notifications by remember(initialRule) { mutableStateOf(initialRule?.notifications ?: PermissionDecision.ASK) }
  var jsOverride by remember(initialRule) { mutableStateOf(initialRule?.javaScript ?: SiteRuleTriState.DEFAULT) }
  var desktopOverride by remember(initialRule) { mutableStateOf(initialRule?.desktopMode ?: SiteRuleTriState.DEFAULT) }
  var myWebOverride by remember(initialRule) { mutableStateOf(initialRule?.materialYouWeb ?: SiteRuleTriState.DEFAULT) }
  var extAppMode by remember(initialRule) {
    mutableStateOf(initialRule?.effectiveExternalAppMode() ?: ExternalAppRuleMode.GLOBAL)
  }
  var tempDurationMinutes by remember(initialRule) { mutableIntStateOf(60) }
  var customZoomEnabled by remember(initialRule) { mutableStateOf(initialRule?.customZoomPercent != null) }
  var zoomValue by remember(initialRule) { mutableStateOf((initialRule?.customZoomPercent ?: 100).toFloat()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = { Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = {
      Column {
        Text(com.example.ui.localizedUiText("Permisos y reglas del sitio"))
        Text(
          text = cleanHost,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(com.example.ui.localizedUiText("Permisos sensibles"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        PermissionDecisionSelector("Cámara", camera) { camera = it }
        PermissionDecisionSelector("Micrófono", mic) { mic = it }
        PermissionDecisionSelector("Ubicación", location) { location = it }
        PermissionDecisionSelector("Notificaciones", notifications) { notifications = it }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        Text(com.example.ui.localizedUiText("Play Store y apps externas"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ExternalAppRuleMode.entries.forEach { mode ->
            FilterChip(
              selected = extAppMode == mode,
              onClick = { extAppMode = mode },
              label = { Text(com.example.ui.localizedUiText(mode.label), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        if (extAppMode == ExternalAppRuleMode.ALLOW_TEMPORARY || extAppMode == ExternalAppRuleMode.BLOCK_TEMPORARY) {
          Text(
            text = com.example.ui.localizedUiText("Duración de la regla temporal"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(15 to "15 min", 60 to "1 hora", 240 to "4 horas", 1440 to "24 horas").forEach { (mins, label) ->
              FilterChip(
                selected = tempDurationMinutes == mins,
                onClick = { tempDurationMinutes = mins },
                label = { Text(com.example.ui.localizedUiText(label), style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        Text(com.example.ui.localizedUiText("Comportamiento en este dominio"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        SiteTriStateSelector("JavaScript", jsOverride) { jsOverride = it }
        SiteTriStateSelector("Modo escritorio", desktopOverride) { desktopOverride = it }
        SiteTriStateSelector("Material You Web", myWebOverride) { myWebOverride = it }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
              Text(
                text = com.example.ui.localizedUiText(if (customZoomEnabled) "Zoom fijo: ${zoomValue.roundToInt()}%" else "Zoom del sitio: Global"),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
              )
              FilterChip(
                selected = customZoomEnabled,
                onClick = { customZoomEnabled = !customZoomEnabled },
                label = { Text(com.example.ui.localizedUiText(if (customZoomEnabled) "Personalizado" else "Global")) },
              )
            }
            if (customZoomEnabled) {
              Slider(
                value = zoomValue,
                onValueChange = { zoomValue = it },
                valueRange = 50f..200f,
                steps = 14,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val until = if (
            extAppMode == ExternalAppRuleMode.ALLOW_TEMPORARY ||
            extAppMode == ExternalAppRuleMode.BLOCK_TEMPORARY
          ) {
            System.currentTimeMillis() + tempDurationMinutes * 60_000L
          } else {
            0L
          }
          onSave(
            SiteRule(
              host = cleanHost,
              camera = camera,
              microphone = mic,
              location = location,
              notifications = notifications,
              javaScript = jsOverride,
              desktopMode = desktopOverride,
              materialYouWeb = myWebOverride,
              customZoomPercent = if (customZoomEnabled) zoomValue.roundToInt().coerceIn(50, 200) else null,
              externalAppMode = extAppMode,
              externalAppUntilMillis = until,
            ),
          )
          onDismiss()
        },
      ) {
        Text(com.example.ui.localizedUiText("Aplicar"))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (initialRule != null) {
          TextButton(
            onClick = {
              onReset(cleanHost)
              onDismiss()
            },
          ) { Text(com.example.ui.localizedUiText("Restablecer")) }
        }
        TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cancelar")) }
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermissionDecisionSelector(
  label: String,
  current: PermissionDecision,
  onSelect: (PermissionDecision) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(com.example.ui.localizedUiText(label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      PermissionDecision.entries.forEach { decision ->
        FilterChip(
          selected = current == decision,
          onClick = { onSelect(decision) },
          label = { Text(com.example.ui.localizedUiText(decision.label), style = MaterialTheme.typography.labelSmall) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteTriStateSelector(
  label: String,
  current: SiteRuleTriState,
  onSelect: (SiteRuleTriState) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(com.example.ui.localizedUiText(label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      SiteRuleTriState.entries.forEach { state ->
        FilterChip(
          selected = current == state,
          onClick = { onSelect(state) },
          label = { Text(com.example.ui.localizedUiText(state.label), style = MaterialTheme.typography.labelSmall) },
        )
      }
    }
  }
}

@Composable
fun WebPermissionRuntimeDialog(
  prompt: PendingWebPermissionPrompt,
) {
  var rememberForSite by remember(prompt) { mutableStateOf(true) }
  val permLabel = com.example.ui.localizedUiText(prompt.permissionType.label)

  AlertDialog(
    onDismissRequest = { prompt.onDecision(false, false) },
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = { Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = { Text(com.example.ui.localizedUiText("Permiso de ${permLabel.lowercase()}")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = com.example.ui.localizedUiText("El sitio ${prompt.host.ifBlank { prompt.uri }} solicita acceso a: $permLabel."),
          style = MaterialTheme.typography.bodyMedium,
        )
        FilterChip(
          selected = rememberForSite,
          onClick = { rememberForSite = !rememberForSite },
          label = { Text(com.example.ui.localizedUiText("Recordar decisión para este dominio")) },
        )
      }
    },
    confirmButton = {
      Button(onClick = { prompt.onDecision(true, rememberForSite) }) {
        Text(com.example.ui.localizedUiText("Permitir"))
      }
    },
    dismissButton = {
      TextButton(onClick = { prompt.onDecision(false, rememberForSite) }) {
        Text(com.example.ui.localizedUiText("Bloquear"))
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExternalAppConfirmDialog(
  prompt: PendingExternalAppPrompt,
) {
  var scopeSelection by remember(prompt) { mutableStateOf("once") }
  var timedMinutes by remember(prompt) { mutableIntStateOf(60) }

  AlertDialog(
    onDismissRequest = { prompt.onDecision(false, null, 0) },
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    icon = { Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = {
      Text(com.example.ui.localizedUiText(if (prompt.isPlayStore) "Redirección a Play Store" else "Abrir aplicación externa"))
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = com.example.ui.localizedUiText(
            if (prompt.sourceHost.isNotBlank()) {
              "Desde ${prompt.sourceHost} se intenta abrir:"
            } else {
              "Este enlace intenta abrir otra aplicación instalada:"
            },
          ),
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = prompt.url,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (prompt.sourceHost.isNotBlank()) {
          Text(
            text = com.example.ui.localizedUiText("Exclusión para ${prompt.sourceHost}"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = scopeSelection == "once",
              onClick = { scopeSelection = "once" },
              label = { Text(com.example.ui.localizedUiText("Preguntar cada vez"), style = MaterialTheme.typography.labelSmall) },
            )
            FilterChip(
              selected = scopeSelection == "timed",
              onClick = { scopeSelection = "timed" },
              label = { Text(com.example.ui.localizedUiText("Por tiempo"), style = MaterialTheme.typography.labelSmall) },
            )
            FilterChip(
              selected = scopeSelection == "permanent",
              onClick = { scopeSelection = "permanent" },
              label = { Text(com.example.ui.localizedUiText("Permanente"), style = MaterialTheme.typography.labelSmall) },
            )
          }
          if (scopeSelection == "timed") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(15 to "15 min", 60 to "1 hora", 240 to "4 h", 1440 to "24 h").forEach { (mins, label) ->
                FilterChip(
                  selected = timedMinutes == mins,
                  onClick = { timedMinutes = mins },
                  label = { Text(com.example.ui.localizedUiText(label), style = MaterialTheme.typography.labelSmall) },
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val mode = when (scopeSelection) {
            "timed" -> ExternalAppRuleMode.ALLOW_TEMPORARY
            "permanent" -> ExternalAppRuleMode.ALLOW_PERMANENT
            else -> ExternalAppRuleMode.ASK_EACH_TIME
          }
          prompt.onDecision(true, mode, timedMinutes)
        },
      ) {
        Text(com.example.ui.localizedUiText("Permitir"))
      }
    },
    dismissButton = {
      TextButton(
        onClick = {
          val mode = when (scopeSelection) {
            "timed" -> ExternalAppRuleMode.BLOCK_TEMPORARY
            "permanent" -> ExternalAppRuleMode.BLOCK_PERMANENT
            else -> ExternalAppRuleMode.ASK_EACH_TIME
          }
          prompt.onDecision(false, mode, timedMinutes)
        },
      ) {
        Text(com.example.ui.localizedUiText(if (scopeSelection == "once") "No abrir" else "Bloquear regla"))
      }
    },
  )
}

@Composable
fun SiteRulesManagerDialog(
  rules: Map<String, SiteRule>,
  currentHost: String?,
  onEditRule: (String) -> Unit,
  onDeleteRule: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var newHostInput by remember { mutableStateOf(currentHost.orEmpty()) }
  val sortedRules = remember(rules) { rules.values.sortedBy { it.host } }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    title = { Text(com.example.ui.localizedUiText("Permisos y reglas por sitio")) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = newHostInput,
            onValueChange = { newHostInput = it },
            placeholder = { Text(com.example.ui.localizedUiText("ejemplo.com")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(
            onClick = {
              val clean = newHostInput.trim().lowercase()
                .removePrefix("https://")
                .removePrefix("http://")
                .substringBefore("/")
              if (clean.isNotBlank()) {
                onEditRule(clean)
              }
            },
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(com.example.ui.localizedUiText("Editar"))
          }
        }

        if (sortedRules.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = com.example.ui.localizedUiText("No hay reglas personalizadas todavía. Escribe un dominio arriba o abre el candado en la barra de direcciones."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(sortedRules, key = { it.host }) { rule ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(rule.host, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val effExt = rule.effectiveExternalAppMode()
                    val summary = buildList {
                      if (effExt != ExternalAppRuleMode.GLOBAL) add(com.example.ui.localizedUiText("Apps: ${com.example.ui.localizedUiText(effExt.label)}"))
                      if (rule.javaScript != SiteRuleTriState.DEFAULT) add(com.example.ui.localizedUiText("JS: ${com.example.ui.localizedUiText(rule.javaScript.label)}"))
                      if (rule.desktopMode != SiteRuleTriState.DEFAULT) add(com.example.ui.localizedUiText("Escritorio: ${com.example.ui.localizedUiText(rule.desktopMode.label)}"))
                      if (rule.materialYouWeb != SiteRuleTriState.DEFAULT) add(com.example.ui.localizedUiText("MY Web: ${com.example.ui.localizedUiText(rule.materialYouWeb.label)}"))
                      if (rule.customZoomPercent != null) add("Zoom ${rule.customZoomPercent}%")
                      if (rule.camera != PermissionDecision.ASK) add(com.example.ui.localizedUiText("Cámara: ${com.example.ui.localizedUiText(rule.camera.label)}"))
                      if (rule.microphone != PermissionDecision.ASK) add(com.example.ui.localizedUiText("Mic: ${com.example.ui.localizedUiText(rule.microphone.label)}"))
                      if (rule.location != PermissionDecision.ASK) add(com.example.ui.localizedUiText("Ubicación: ${com.example.ui.localizedUiText(rule.location.label)}"))
                      if (rule.notifications != PermissionDecision.ASK) add(com.example.ui.localizedUiText("Notif: ${com.example.ui.localizedUiText(rule.notifications.label)}"))
                    }.joinToString(" · ").ifBlank { com.example.ui.localizedUiText("Regla activa") }
                    Text(
                      text = summary,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(onClick = { onEditRule(rule.host) }) {
                    Icon(Icons.Filled.Edit, contentDescription = com.example.ui.localizedUiText("Editar reglas de ${rule.host}"))
                  }
                  IconButton(onClick = { onDeleteRule(rule.host) }) {
                    Icon(Icons.Filled.Delete, contentDescription = com.example.ui.localizedUiText("Eliminar reglas de ${rule.host}"))
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(com.example.ui.localizedUiText("Cerrar")) }
    },
  )
}
