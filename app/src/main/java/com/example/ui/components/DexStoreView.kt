package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DexStoreCatalog
import com.example.data.DexStoreItem
import com.example.data.InstalledWebApp

@Composable
fun DexStoreView(
  installedWebApps: List<InstalledWebApp>,
  pinnedTaskbarAppIds: Set<String>,
  onInstallItem: (DexStoreItem, openNow: Boolean, pinTaskbar: Boolean) -> Unit,
  onTogglePinTaskbar: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf("Todas") }
  var query by remember { mutableStateOf("") }

  val installedByUrl = remember(installedWebApps) {
    installedWebApps.associateBy { it.url.trimEnd('/').lowercase() }
  }

  val filteredItems = remember(selectedCategory, query) {
    val q = query.trim().lowercase()
    DexStoreCatalog.items.filter { item ->
      val catOk = selectedCategory == "Todas" || item.category == selectedCategory
      val qOk = q.isEmpty() ||
        item.title.lowercase().contains(q) ||
        item.description.lowercase().contains(q) ||
        item.category.lowercase().contains(q)
      catOk && qOk
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Dex Store",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
    )
    Text(
      text = "Aplicaciones web recomendadas listas para instalar como accesos directos en tu escritorio Dex.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      placeholder = { Text("Buscar en Dex Store…") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      DexStoreCatalog.categories.forEach { cat ->
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { selectedCategory = cat },
          label = { Text(cat) },
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 12.dp),
    ) {
      items(filteredItems, key = { it.id }) { item ->
        val installedApp = installedByUrl[item.url.trimEnd('/').lowercase()]
        val isPinnedBar = installedApp != null && installedApp.id in pinnedTaskbarAppIds

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color(item.colorHex)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = item.title.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = item.category,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = item.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (installedApp == null) {
                Button(
                  onClick = { onInstallItem(item, false, false) },
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Instalar en Dex", maxLines = 1)
                }
              } else {
                FilledTonalButton(
                  onClick = { onTogglePinTaskbar(installedApp.id) },
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = if (isPinnedBar) Icons.Filled.Check else Icons.Filled.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(if (isPinnedBar) "En barra" else "Fijar barra", maxLines = 1)
                }
              }
              FilledTonalButton(
                onClick = { onInstallItem(item, true, false) },
              ) {
                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Abrir", maxLines = 1)
              }
            }
          }
        }
      }
      if (filteredItems.isEmpty()) {
        item {
          Spacer(Modifier.height(24.dp))
          Text(
            text = "No se encontraron apps para «$query».",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
