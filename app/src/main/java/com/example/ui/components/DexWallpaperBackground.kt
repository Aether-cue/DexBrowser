package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.data.DesktopWallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DexWallpaperBackground(
  preset: DesktopWallpaperPreset,
  customWallpaperUri: String?,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

  val customBitmap = produceState<Bitmap?>(initialValue = null, preset, customWallpaperUri) {
    if (preset != DesktopWallpaperPreset.CUSTOM_PHOTO || customWallpaperUri.isNullOrBlank()) {
      value = null
      return@produceState
    }
    value = withContext(Dispatchers.IO) {
      runCatching {
        val uri = Uri.parse(customWallpaperUri)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while ((bounds.outWidth / sample) > 1280 || (bounds.outHeight / sample) > 1280) {
          sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
      }.getOrNull()
    }
  }.value

  val scheme = MaterialTheme.colorScheme
  val brush = when (preset) {
    DesktopWallpaperPreset.DYNAMIC_MESH -> Brush.linearGradient(
      colors = listOf(
        scheme.primaryContainer.copy(alpha = if (isDark) 0.52f else 0.72f),
        scheme.surfaceContainerLowest,
        scheme.tertiaryContainer.copy(alpha = if (isDark) 0.42f else 0.58f),
      ),
    )
    DesktopWallpaperPreset.OCEAN_DUSK -> Brush.verticalGradient(
      colors = if (isDark) {
        listOf(Color(0xFF0A1628), Color(0xFF102A43), Color(0xFF14364B))
      } else {
        listOf(Color(0xFFD7E8FF), Color(0xFFEAF4FF), Color(0xFFCDE9F2))
      },
    )
    DesktopWallpaperPreset.FOREST_SLATE -> Brush.verticalGradient(
      colors = if (isDark) {
        listOf(Color(0xFF0D1B17), Color(0xFF163029), Color(0xFF1E292E))
      } else {
        listOf(Color(0xFFD9EFE6), Color(0xFFEBF6F1), Color(0xFFDDE7EA))
      },
    )
    DesktopWallpaperPreset.WARM_CLAY -> Brush.linearGradient(
      colors = if (isDark) {
        listOf(Color(0xFF231715), Color(0xFF34211C), Color(0xFF1C191F))
      } else {
        listOf(Color(0xFFFBE6DA), Color(0xFFFDF3EC), Color(0xFFF2DFDB))
      },
    )
    DesktopWallpaperPreset.MIDNIGHT_OLED -> Brush.verticalGradient(
      colors = listOf(
        Color(0xFF000000),
        Color(0xFF050608),
        scheme.primary.copy(alpha = 0.14f),
      ),
    )
    DesktopWallpaperPreset.CUSTOM_PHOTO -> Brush.verticalGradient(
      colors = listOf(scheme.surfaceContainerLowest, scheme.surfaceContainerLow),
    )
  }

  Box(modifier = modifier.fillMaxSize().background(brush)) {
    if (customBitmap != null && !customBitmap.isRecycled) {
      Image(
        bitmap = customBitmap.asImageBitmap(),
        contentDescription = com.example.ui.localizedUiText("Fondo de pantalla del escritorio Dex"),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      // Subtle scrim keeps desktop shortcut labels legible over any photo
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            if (isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f),
          ),
      )
    }
  }
}
