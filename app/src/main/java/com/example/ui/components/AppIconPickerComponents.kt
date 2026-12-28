package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppIconStyle

@Composable
fun MaterialYouIconBadge(
  style: AppIconStyle,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 16.dp,
) {
  val iconRes = when (style) {
    AppIconStyle.ORBIT -> R.drawable.icon_dex_monitor
    AppIconStyle.COMPASS -> R.drawable.icon_dex_planet
  }

  Surface(
    shape = RoundedCornerShape(cornerRadius),
    border = BorderStroke(1.dp, Color(0xFF9C72FF).copy(alpha = 0.45f)),
    tonalElevation = 2.dp,
    modifier = modifier,
  ) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = style.label,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
fun ModeIconOverviewRow(
  desktopModeEnabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val pairs = listOf(
    Triple(AppIconStyle.ORBIT, "Modo Dex", desktopModeEnabled),
    Triple(AppIconStyle.COMPASS, "Modo Normal", !desktopModeEnabled),
  )

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    pairs.forEach { (style, modeLabel, isActive) ->
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
          width = if (isActive) 2.dp else 1.dp,
          color = if (isActive) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
          },
        ),
        modifier = Modifier.weight(1f),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MaterialYouIconBadge(
            style = style,
            cornerRadius = 16.dp,
            modifier = Modifier.size(56.dp),
          )
          Text(
            text = com.example.ui.localizedUiText(style.label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isActive) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isActive) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            } else {
              MaterialTheme.colorScheme.surfaceContainerHighest
            },
          ) {
            val localizedMode = com.example.ui.localizedUiText(modeLabel)
            Text(
              text = com.example.ui.localizedUiText(if (isActive) "$localizedMode (Activo)" else localizedMode),
              style = MaterialTheme.typography.labelSmall,
              color = if (isActive) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
    }
  }
}
