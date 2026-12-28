package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DexStoreItem
import com.example.data.DexStorePreviewLayout
import com.example.data.DexStoreScreenshot
import kotlin.math.PI
import kotlin.math.sin

fun dexStoreIconForKey(iconKey: String): ImageVector = when (iconKey) {
  "antigravity" -> Icons.Filled.AutoAwesome
  "photopea" -> Icons.Filled.Brush
  "excalidraw" -> Icons.Filled.Draw
  "github" -> Icons.Filled.Code
  "mdn" -> Icons.AutoMirrored.Filled.MenuBook
  "wikipedia" -> Icons.Filled.Public
  "squoosh" -> Icons.Filled.Compress
  "regex101" -> Icons.Filled.Terminal
  "desmos" -> Icons.Filled.Functions
  "stackedit" -> Icons.Filled.EditNote
  "canva" -> Icons.Filled.Brush
  "notion" -> Icons.Filled.EditNote
  "figma" -> Icons.Filled.Draw
  "google_docs" -> Icons.AutoMirrored.Filled.MenuBook
  "google_drive" -> Icons.Filled.FolderOpen
  "gmail" -> Icons.Filled.Email
  "google_calendar" -> Icons.Filled.CalendarMonth
  "google_sheets" -> Icons.Filled.GridOn
  "google_slides" -> Icons.Filled.Slideshow
  "google_keep" -> Icons.Filled.Lightbulb
  "google_meet" -> Icons.Filled.VideoCall
  "google_photos" -> Icons.Filled.PhotoLibrary
  "dropbox" -> Icons.Filled.Cloud
  "zoom" -> Icons.Filled.VideoCall
  "spotify" -> Icons.Filled.Headphones
  "microsoft_365" -> Icons.AutoMirrored.Filled.MenuBook
  "slack" -> Icons.Filled.Chat
  "trello" -> Icons.Filled.CheckCircle
  "miro" -> Icons.Filled.Draw
  else -> Icons.Filled.Public
}

@Composable
fun DexStoreAppIcon(
  item: DexStoreItem,
  iconBitmap: Bitmap?,
  size: Dp = 52.dp,
  cornerRadius: Dp = 14.dp,
  modifier: Modifier = Modifier,
) {
  val primary = Color(item.colorHex)
  val secondary = Color(item.secondaryColorHex)
  val isOpaqueLogo = remember(iconBitmap) {
    if (iconBitmap == null || iconBitmap.isRecycled || iconBitmap.width < 48 || iconBitmap.height < 48) {
      false
    } else {
      val w = iconBitmap.width - 1
      val h = iconBitmap.height - 1
      val inset = (minOf(iconBitmap.width, iconBitmap.height) / 16).coerceAtLeast(1)
      listOf(
        iconBitmap.getPixel(inset, inset),
        iconBitmap.getPixel(w - inset, inset),
        iconBitmap.getPixel(inset, h - inset),
        iconBitmap.getPixel(w - inset, h - inset),
      ).all { android.graphics.Color.alpha(it) > 220 }
    }
  }

  Surface(
    shape = RoundedCornerShape(cornerRadius),
    tonalElevation = 2.dp,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
    modifier = modifier.size(size),
  ) {
    if (hasCustomBrandIcon(item.iconKey)) {
      CustomBrandIconBadge(iconKey = item.iconKey, size = size)
    } else if (iconBitmap != null && !iconBitmap.isRecycled) {
      if (isOpaqueLogo) {
        Image(
          bitmap = iconBitmap.asImageBitmap(),
          contentDescription = item.title,
          contentScale = androidx.compose.ui.layout.ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(size * 0.14f),
        ) {
          Image(
            bitmap = iconBitmap.asImageBitmap(),
            contentDescription = item.title,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    } else {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              colors = listOf(primary, secondary),
              start = Offset.Zero,
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
            ),
          ),
      ) {
        // Subtle radial sheen in top-left corner for crafted icon depth
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(24f, 18f),
                radius = 120f,
              ),
            ),
        )
        Icon(
          imageVector = dexStoreIconForKey(item.iconKey),
          contentDescription = item.title,
          tint = Color.White,
          modifier = Modifier.size(size * 0.52f),
        )
      }
    }
  }
}

@Composable
fun DexStoreScreenshotCard(
  item: DexStoreItem,
  screenshot: DexStoreScreenshot,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
      tonalElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 10f)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        DexStoreMiniaturePreview(
          item = item,
          layout = screenshot.layout,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          shape = CircleShape,
          color = Color.Black.copy(alpha = 0.42f),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
            .size(28.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.ZoomIn,
              contentDescription = com.example.ui.localizedUiText("Ampliar captura"),
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
      Text(
        text = com.example.ui.localizedUiText(screenshot.title),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = com.example.ui.localizedUiText(screenshot.caption),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun DexStoreMiniaturePreview(
  item: DexStoreItem,
  layout: DexStorePreviewLayout,
  modifier: Modifier = Modifier,
) {
  val accent = Color(item.colorHex)
  val accent2 = Color(item.secondaryColorHex)
  val isDarkPreview = layout == DexStorePreviewLayout.EDITOR || layout == DexStorePreviewLayout.CODE
  val frameBg = if (isDarkPreview) Color(0xFF141821) else Color(0xFFF6F7FB)
  val surfaceBg = if (isDarkPreview) Color(0xFF1E2430) else Color.White
  val lineMuted = if (isDarkPreview) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.10f)
  val lineStrong = if (isDarkPreview) Color.White.copy(alpha = 0.28f) else Color(0xFF0F172A).copy(alpha = 0.22f)

  Column(
    modifier = modifier.background(frameBg),
  ) {
    // Miniature desktop window chrome bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(if (isDarkPreview) Color(0xFF0F131A) else Color(0xFFE9EDF5))
        .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFE57373)))
      Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFFD54F)))
      Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF81C784)))
      Spacer(Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .weight(1f)
          .height(9.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(if (isDarkPreview) Color.White.copy(alpha = 0.10f) else Color.White),
      )
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(accent),
      )
    }

    // App-specific layout preview
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(10.dp),
    ) {
      when (layout) {
        DexStorePreviewLayout.WORKSPACE -> {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxHeight()
                .weight(0.24f)
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(7.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(Modifier.fillMaxWidth(0.75f).height(7.dp).clip(RoundedCornerShape(4.dp)).background(accent))
              repeat(4) {
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(lineMuted))
              }
            }
            Column(
              modifier = Modifier.weight(0.76f).fillMaxHeight(),
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .weight(0.42f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), accent2.copy(alpha = 0.85f)))),
              ) {
                Column(
                  modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(Modifier.width(72.dp).height(7.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.9f)))
                  Box(Modifier.width(104.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.6f)))
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth().weight(0.58f),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                repeat(2) { idx ->
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight()
                      .clip(RoundedCornerShape(8.dp))
                      .background(surfaceBg)
                      .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Box(Modifier.size(16.dp).clip(RoundedCornerShape(5.dp)).background((if (idx == 0) accent else accent2).copy(alpha = 0.2f)))
                    Box(Modifier.fillMaxWidth(0.7f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(lineStrong))
                    Box(Modifier.fillMaxWidth(0.9f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                    Box(Modifier.fillMaxWidth(0.55f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                  }
                }
              }
            }
          }
        }

        DexStorePreviewLayout.EDITOR -> {
          Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Column(
              modifier = Modifier
                .width(18.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .background(surfaceBg)
                .padding(vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              repeat(5) { idx ->
                Box(
                  Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (idx == 1) accent else lineStrong),
                )
              }
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0E1117)),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(0.76f)
                  .fillMaxHeight(0.78f)
                  .clip(RoundedCornerShape(6.dp))
                  .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), accent2.copy(alpha = 0.6f)))),
              ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.26f,
                    center = Offset(size.width * 0.34f, size.height * 0.4f),
                  )
                  drawRoundRect(
                    color = Color.White.copy(alpha = 0.32f),
                    topLeft = Offset(size.width * 0.45f, size.height * 0.46f),
                    size = Size(size.width * 0.4f, size.height * 0.32f),
                    cornerRadius = CornerRadius(12f, 12f),
                  )
                }
              }
            }
            Column(
              modifier = Modifier
                .width(56.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .background(surfaceBg)
                .padding(6.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(Modifier.fillMaxWidth(0.65f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineStrong))
              repeat(4) { idx ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(
                    Modifier
                      .size(9.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(if (idx == 0) accent else lineMuted),
                  )
                  Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                }
              }
            }
          }
        }

        DexStorePreviewLayout.CANVAS -> {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(10.dp))
              .background(surfaceBg),
          ) {
            val step = 22f
            var x = step
            while (x < size.width) {
              drawLine(lineMuted, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
              x += step
            }
            var y = step
            while (y < size.height) {
              drawLine(lineMuted, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
              y += step
            }
            val b1 = Offset(size.width * 0.14f, size.height * 0.24f)
            val b2 = Offset(size.width * 0.54f, size.height * 0.18f)
            val b3 = Offset(size.width * 0.36f, size.height * 0.62f)
            val boxW = size.width * 0.28f
            val boxH = size.height * 0.24f
            drawLine(accent.copy(alpha = 0.7f), Offset(b1.x + boxW, b1.y + boxH / 2), Offset(b2.x, b2.y + boxH / 2), strokeWidth = 3f)
            drawLine(accent2.copy(alpha = 0.7f), Offset(b1.x + boxW / 2, b1.y + boxH), Offset(b3.x + boxW * 0.3f, b3.y), strokeWidth = 3f)
            drawLine(accent.copy(alpha = 0.7f), Offset(b2.x + boxW / 2, b2.y + boxH), Offset(b3.x + boxW * 0.8f, b3.y), strokeWidth = 3f)
            drawRoundRect(accent.copy(alpha = 0.18f), b1, Size(boxW, boxH), CornerRadius(12f, 12f))
            drawRoundRect(accent, b1, Size(boxW, boxH), CornerRadius(12f, 12f), style = Stroke(2.5f))
            drawRoundRect(accent2.copy(alpha = 0.18f), b2, Size(boxW, boxH), CornerRadius(12f, 12f))
            drawRoundRect(accent2, b2, Size(boxW, boxH), CornerRadius(12f, 12f), style = Stroke(2.5f))
            drawRoundRect(accent.copy(alpha = 0.12f), b3, Size(boxW * 1.1f, boxH), CornerRadius(12f, 12f))
            drawRoundRect(accent.copy(alpha = 0.85f), b3, Size(boxW * 1.1f, boxH), CornerRadius(12f, 12f), style = Stroke(2.5f))
          }
        }

        DexStorePreviewLayout.CODE -> {
          Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
              modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(7.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              repeat(6) { idx ->
                Box(
                  Modifier
                    .fillMaxWidth(if (idx % 2 == 0) 0.85f else 0.6f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (idx == 2) accent else lineMuted),
                )
              }
            }
            Column(
              modifier = Modifier
                .weight(0.72f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(9.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val widths = listOf(0.5f, 0.82f, 0.64f, 0.9f, 0.45f, 0.72f)
              widths.forEachIndexed { idx, frac ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    Modifier
                      .width(8.dp)
                      .height(5.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(lineMuted),
                  )
                  Box(
                    Modifier
                      .fillMaxWidth(frac)
                      .height(5.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(
                        when (idx) {
                          1 -> accent.copy(alpha = 0.85f)
                          3 -> Color(0xFF4ADE80).copy(alpha = 0.65f)
                          else -> lineStrong
                        },
                      ),
                  )
                }
              }
            }
          }
        }

        DexStorePreviewLayout.SPLIT -> {
          Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(9.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(Modifier.fillMaxWidth(0.5f).height(7.dp).clip(RoundedCornerShape(3.dp)).background(accent))
              repeat(5) { idx ->
                Box(
                  Modifier
                    .fillMaxWidth(if (idx == 4) 0.5f else 0.9f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(lineMuted),
                )
              }
            }
            Column(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(9.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                Modifier
                  .fillMaxWidth()
                  .weight(0.52f)
                  .clip(RoundedCornerShape(6.dp))
                  .background(accent.copy(alpha = 0.14f)),
              )
              Box(Modifier.fillMaxWidth(0.8f).height(5.dp).clip(RoundedCornerShape(2.dp)).background(lineStrong))
              Box(Modifier.fillMaxWidth(0.62f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
            }
          }
        }

        DexStorePreviewLayout.COMPARE -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(10.dp)),
          ) {
            Row(modifier = Modifier.fillMaxSize()) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.35f), accent2.copy(alpha = 0.45f)))),
              )
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .background(Brush.linearGradient(listOf(accent, accent2))),
              )
            }
            Box(
              modifier = Modifier
                .align(Alignment.Center)
                .width(3.dp)
                .fillMaxHeight()
                .background(Color.White),
            )
            Surface(
              shape = CircleShape,
              color = Color.White,
              shadowElevation = 3.dp,
              modifier = Modifier.align(Alignment.Center).size(22.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
              }
            }
          }
        }

        DexStorePreviewLayout.GRAPH -> {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(10.dp))
              .background(surfaceBg),
          ) {
            val cols = 8
            val rows = 5
            for (i in 1 until cols) {
              val x = size.width * i / cols
              drawLine(lineMuted, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            }
            for (j in 1 until rows) {
              val y = size.height * j / rows
              drawLine(lineMuted, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }
            val midY = size.height / 2f
            val midX = size.width / 2f
            drawLine(lineStrong, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 2f)
            drawLine(lineStrong, Offset(midX, 0f), Offset(midX, size.height), strokeWidth = 2f)

            val sinPath = Path()
            val quadPath = Path()
            val steps = 60
            for (i in 0..steps) {
              val t = i / steps.toFloat()
              val x = t * size.width
              val sy = midY - sin(t * 2.5f * PI).toFloat() * (size.height * 0.34f)
              val qNorm = (t - 0.5f) * 2f
              val qy = size.height * 0.8f - qNorm * qNorm * (size.height * 0.62f)
              if (i == 0) {
                sinPath.moveTo(x, sy)
                quadPath.moveTo(x, qy)
              } else {
                sinPath.lineTo(x, sy)
                quadPath.lineTo(x, qy)
              }
            }
            drawPath(sinPath, color = accent, style = Stroke(width = 4f, cap = StrokeCap.Round))
            drawPath(quadPath, color = accent2, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
          }
        }

        DexStorePreviewLayout.DOCS,
        DexStorePreviewLayout.ARTICLE,
        DexStorePreviewLayout.LIST,
        -> {
          Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (layout != DexStorePreviewLayout.LIST) {
              Column(
                modifier = Modifier
                  .weight(0.26f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(8.dp))
                  .background(surfaceBg)
                  .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Box(Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                repeat(4) {
                  Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                }
              }
            }
            Column(
              modifier = Modifier
                .weight(if (layout == DexStorePreviewLayout.LIST) 1f else 0.74f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(surfaceBg)
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              if (layout == DexStorePreviewLayout.LIST) {
                repeat(4) { idx ->
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Box(
                      Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background((if (idx % 2 == 0) accent else accent2).copy(alpha = 0.2f)),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      Box(Modifier.fillMaxWidth(0.62f).height(5.dp).clip(RoundedCornerShape(2.dp)).background(lineStrong))
                      Box(Modifier.fillMaxWidth(0.38f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                    }
                  }
                }
              } else {
                Box(Modifier.fillMaxWidth(0.6f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(lineStrong))
                Box(Modifier.fillMaxWidth(0.95f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                Box(Modifier.fillMaxWidth(0.88f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(lineMuted))
                Spacer(Modifier.height(2.dp))
                Box(
                  Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.12f)),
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
fun DexStoreScreenshotLightbox(
  item: DexStoreItem,
  initialIndex: Int,
  onDismiss: () -> Unit,
) {
  var currentIndex by remember(item.id, initialIndex) {
    mutableIntStateOf(initialIndex.coerceIn(0, (item.screenshots.size - 1).coerceAtLeast(0)))
  }
  val shot = item.screenshots.getOrNull(currentIndex) ?: return

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 8.dp,
      modifier = Modifier
        .padding(24.dp)
        .widthIn(max = 820.dp)
        .fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${item.title} · ${com.example.ui.localizedUiText(shot.title)}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = com.example.ui.localizedUiText(shot.caption),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("store_lightbox_close")) {
            Icon(Icons.Filled.Close, contentDescription = com.example.ui.localizedUiText("Cerrar captura"))
          }
        }

        Surface(
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        ) {
          DexStoreMiniaturePreview(
            item = item,
            layout = shot.layout,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = { if (currentIndex > 0) currentIndex -= 1 },
            enabled = currentIndex > 0,
            modifier = Modifier.testTag("store_lightbox_prev"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.example.ui.localizedUiText("Captura anterior"))
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item.screenshots.indices.forEach { idx ->
              Box(
                modifier = Modifier
                  .size(width = if (idx == currentIndex) 20.dp else 8.dp, height = 8.dp)
                  .clip(CircleShape)
                  .background(
                    if (idx == currentIndex) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                  ),
              )
            }
          }

          IconButton(
            onClick = { if (currentIndex < item.screenshots.lastIndex) currentIndex += 1 },
            enabled = currentIndex < item.screenshots.lastIndex,
            modifier = Modifier.testTag("store_lightbox_next"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = com.example.ui.localizedUiText("Siguiente captura"))
          }
        }
      }
    }
  }
}
