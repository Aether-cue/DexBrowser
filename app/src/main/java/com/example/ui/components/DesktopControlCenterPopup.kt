package com.example.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Tonality
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActiveDownloadProgress
import com.example.data.BrowserSettings
import com.example.data.DesktopMediaType
import com.example.data.DownloadEntity
import com.example.data.ThemeMode
import com.example.data.TrackingLevel
import com.example.ui.localizedUiText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
internal data class DeviceTelemetryState(
  val batteryPercent: Int = -1,
  val isCharging: Boolean = false,
  val networkLabel: String = "Sin red",
  val isWifi: Boolean = false,
  val isConnected: Boolean = false,
)

@Composable
internal fun rememberDeviceTelemetryState(): DeviceTelemetryState {
  val context = LocalContext.current
  var state by remember { mutableStateOf(readCurrentTelemetry(context)) }

  DisposableEffect(context) {
    val batteryReceiver = object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        state = readCurrentTelemetry(context, intent)
      }
    }
    val batteryIntent = runCatching {
      context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }.getOrNull()
    if (batteryIntent != null) {
      state = readCurrentTelemetry(context, batteryIntent)
    }

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val netCallback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        state = readCurrentTelemetry(context)
      }

      override fun onLost(network: Network) {
        state = readCurrentTelemetry(context)
      }

      override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
        state = readCurrentTelemetry(context)
      }
    }
    runCatching { cm?.registerDefaultNetworkCallback(netCallback) }

    onDispose {
      runCatching { context.unregisterReceiver(batteryReceiver) }
      runCatching { cm?.unregisterNetworkCallback(netCallback) }
    }
  }

  return state
}

private fun readCurrentTelemetry(context: Context, batteryIntent: Intent? = null): DeviceTelemetryState {
  val intent = batteryIntent ?: runCatching {
    context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  }.getOrNull()
  val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
  val pctFromIntent = if (intent != null) {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else -1
  } else -1
  val batteryPct = if (pctFromIntent >= 0) {
    pctFromIntent
  } else {
    bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: -1
  }
  val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
  val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
    status == BatteryManager.BATTERY_STATUS_FULL ||
    (bm?.isCharging == true)

  val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
  val caps = cm?.activeNetwork?.let { runCatching { cm.getNetworkCapabilities(it) }.getOrNull() }
  val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
  val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
  val isEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
  val isConnected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
  val netLabel = when {
    isWifi -> "Wi-Fi"
    isEthernet -> "Ethernet"
    isCellular -> "Datos móviles"
    isConnected -> "En línea"
    else -> "Sin conexión"
  }

  return DeviceTelemetryState(
    batteryPercent = batteryPct,
    isCharging = isCharging,
    networkLabel = netLabel,
    isWifi = isWifi,
    isConnected = isConnected,
  )
}

@Composable
internal fun DesktopControlCenterPopup(
  telemetry: DeviceTelemetryState,
  settings: BrowserSettings,
  activeDownloads: Map<Long, ActiveDownloadProgress>,
  recentDownloads: List<DownloadEntity>,
  canReopenClosedTab: Boolean,
  onCycleThemeMode: () -> Unit,
  onToggleImmersiveMode: () -> Unit,
  onToggleTrackingLevel: () -> Unit,
  onReopenClosedTab: () -> Unit,
  onNewPrivateTab: () -> Unit,
  onOpenDownloadsTool: () -> Unit,
  onOpenFilesTool: () -> Unit,
  onOpenMediaInDesktop: (filePath: String, title: String, mediaType: DesktopMediaType) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val configLocales = androidx.compose.ui.platform.LocalConfiguration.current.locales
  val currentLocale = if (configLocales.isEmpty) Locale.getDefault() else configLocales[0] ?: Locale.getDefault()
  val dateSummary = remember(currentLocale) {
    val pattern = if (currentLocale.language == "en") "EEEE, MMMM d · HH:mm" else "EEEE d 'de' MMMM · HH:mm"
    SimpleDateFormat(pattern, currentLocale)
      .format(Date())
      .replaceFirstChar { it.uppercase() }
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 10.dp,
    shadowElevation = 14.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    modifier = modifier
      .widthIn(min = 300.dp, max = 380.dp)
      .heightIn(max = 520.dp)
      .testTag("desktop_control_center_popup"),
  ) {
    Column(
      modifier = Modifier
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header: Device Status + Close
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = localizedUiText("Centro rápido de Dex"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = dateSummary,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        DesktopTitleButton(
          icon = Icons.Filled.Close,
          contentDescription = localizedUiText("Cerrar"),
          onClick = onClose,
        )
      }

      // Real Device Telemetry Row (Wi-Fi / Cellular + Battery)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (telemetry.isConnected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
          } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
          },
          modifier = Modifier.weight(1f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = when {
                !telemetry.isConnected -> Icons.Filled.WifiOff
                telemetry.isWifi -> Icons.Filled.Wifi
                else -> Icons.Filled.SignalCellularAlt
              },
              contentDescription = null,
              tint = if (telemetry.isConnected) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.onErrorContainer
              },
              modifier = Modifier.size(18.dp),
            )
            Column {
              Text(
                text = localizedUiText(telemetry.networkLabel),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (telemetry.isConnected) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onErrorContainer
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = localizedUiText(if (telemetry.isConnected) "Red activa" else "Sin internet"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.weight(1f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (telemetry.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Column {
              Text(
                text = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "—",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = localizedUiText(if (telemetry.isCharging) "Cargando" else "Batería"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }

      // 2x2 Quick Action Tiles
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuickCenterActionTile(
            icon = when (settings.themeMode) {
              ThemeMode.DARK -> Icons.Filled.DarkMode
              ThemeMode.LIGHT -> Icons.Filled.LightMode
              ThemeMode.SYSTEM -> Icons.Filled.Tonality
            },
            title = localizedUiText("Tema"),
            subtitle = localizedUiText(
              when (settings.themeMode) {
                ThemeMode.DARK -> "Oscuro"
                ThemeMode.LIGHT -> "Claro"
                ThemeMode.SYSTEM -> "Sistema"
              },
            ),
            active = settings.themeMode == ThemeMode.DARK,
            onClick = onCycleThemeMode,
            modifier = Modifier.weight(1f),
          )
          QuickCenterActionTile(
            icon = if (settings.immersiveMode) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
            title = localizedUiText("Pantalla completa"),
            subtitle = localizedUiText(if (settings.immersiveMode) "Barras ocultas" else "Mostrar todo"),
            active = settings.immersiveMode,
            onClick = onToggleImmersiveMode,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuickCenterActionTile(
            icon = Icons.Filled.Shield,
            title = localizedUiText("Antirrastreo"),
            subtitle = localizedUiText(
              if (settings.trackingLevel == TrackingLevel.STRICT) "Estricto" else "Estándar",
            ),
            active = settings.trackingLevel == TrackingLevel.STRICT,
            onClick = onToggleTrackingLevel,
            modifier = Modifier.weight(1f),
          )
          QuickCenterActionTile(
            icon = Icons.Filled.History,
            title = localizedUiText("Reabrir pestaña"),
            subtitle = localizedUiText(if (canReopenClosedTab) "Última cerrada" else "Sin recientes"),
            active = canReopenClosedTab,
            enabled = canReopenClosedTab,
            onClick = {
              onClose()
              onReopenClosedTab()
            },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Quick Private Window shortcut
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable {
            onClose()
            onNewPrivateTab()
          },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = localizedUiText("Abrir ventana privada"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

      // Active & Recent Downloads with direct playback in Dex Windows
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = localizedUiText("Descargas recientes"),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.primary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          TextButton(
            onClick = {
              onClose()
              onOpenFilesTool()
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          ) {
            Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(localizedUiText("Archivos"), style = MaterialTheme.typography.labelSmall)
          }
          TextButton(
            onClick = {
              onClose()
              onOpenDownloadsTool()
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          ) {
            Text(localizedUiText("Ver todas"), style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      val completedList = remember(recentDownloads) {
        recentDownloads.take(4)
      }

      if (activeDownloads.isEmpty() && completedList.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Download,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = localizedUiText("No hay descargas recientes."),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          activeDownloads.values.take(3).forEach { prog ->
            val matchedName = remember(prog.downloadId, recentDownloads) {
              recentDownloads.find { it.systemDownloadId == prog.downloadId }?.fileName
            } ?: localizedUiText("Descargando")
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = matchedName,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  val pct = if (prog.totalBytes > 0L) ((prog.downloadedBytes * 100L) / prog.totalBytes).toInt() else -1
                  Text(
                    text = if (pct >= 0) "$pct%" else localizedUiText("Descargando"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                if (prog.totalBytes > 0L) {
                  LinearProgressIndicator(
                    progress = { (prog.downloadedBytes.toFloat() / prog.totalBytes.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                  )
                } else {
                  LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(3.dp))
                }
              }
            }
          }

          completedList.forEach { item ->
            val localFile = remember(item.localUri) { resolveLocalDownloadFile(item.localUri) }
            val mediaType = remember(localFile, item.fileName) {
              MediaFileTypes.classify(localFile?.name ?: item.fileName)
            }
            val fileIcon = when (mediaType) {
              DesktopMediaType.VIDEO -> Icons.Filled.Movie
              DesktopMediaType.AUDIO -> Icons.Filled.MusicNote
              DesktopMediaType.IMAGE -> Icons.Filled.Image
              null -> Icons.Filled.InsertDriveFile
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onClose()
                  if (localFile != null && localFile.exists() && mediaType != null) {
                    onOpenMediaInDesktop(localFile.absolutePath, localFile.name, mediaType)
                  } else if (localFile != null && localFile.exists()) {
                    openLocalFileExternal(context, localFile)
                  } else {
                    onOpenDownloadsTool()
                  }
                },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  modifier = Modifier.size(30.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = fileIcon,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.fileName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (mediaType != null && localFile?.exists() == true) {
                      localizedUiText("Abrir en reproductor integrado")
                    } else {
                      item.status
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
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

private fun resolveLocalDownloadFile(localUri: String?): File? {
  if (localUri.isNullOrBlank()) return null
  return runCatching {
    val parsed = Uri.parse(localUri)
    when (parsed.scheme?.lowercase(Locale.ROOT)) {
      "file" -> parsed.path?.let(::File)
      null, "" -> File(localUri)
      else -> null
    }
  }.getOrNull()
}

@Composable
private fun QuickCenterActionTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  active: Boolean,
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (active) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceContainer
    },
    border = BorderStroke(
      width = 1.dp,
      color = if (active) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
      },
    ),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .clickable(enabled = enabled, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (!enabled) {
          MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        } else if (active) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(18.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = if (!enabled) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
          } else if (active) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = if (!enabled) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
