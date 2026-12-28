package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CUSTOM_BRAND_ICON_KEYS = setOf(
  "youtube",
  "youtube_music",
  "youtube_studio",
  "google_ai_studio",
  "gemini",
  "notebooklm",
  "google_drive",
  "gmail",
  "google_calendar",
  "google_docs",
  "google_sheets",
  "google_slides",
  "google_forms",
  "google_sites",
  "google_keep",
  "google_meet",
  "google_chat",
  "google_photos",
  "google_maps",
  "google_earth",
  "google_translate",
  "google_news",
  "google_flights",
  "google_contacts",
  "google_tasks",
  "google_scholar",
  "google_books",
  "google_finance",
  "google_arts",
  "google_fonts",
  "google_cloud",
  "firebase",
  "colab",
  "google_analytics",
  "looker_studio",
  "google_ads",
  "google_tag_manager",
  "google_search_console",
  "blogger",
  "google_classroom",
  "google_search",
  "google_play",
  "google_passwords",
  "google_workspace_admin",
)

fun hasCustomBrandIcon(iconKey: String): Boolean = iconKey in CUSTOM_BRAND_ICON_KEYS

/**
 * Renders distinct, recognizable brand icons for Google ecosystem apps & YouTube
 * so they never fall back to the generic Google "G" subdomain favicon.
 */
@Composable
fun CustomBrandIconBadge(
  iconKey: String,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  val iconSize = size * 0.62f
  when (iconKey) {
    "youtube" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color.White),
      ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
          val w = this.size.width
          val h = w * 0.70f
          val top = (this.size.height - h) / 2f
          drawRoundRect(
            color = Color(0xFFFF0000),
            topLeft = Offset(0f, top),
            size = Size(w, h),
            cornerRadius = CornerRadius(h * 0.28f, h * 0.28f),
          )
          val path = Path().apply {
            moveTo(w * 0.40f, top + h * 0.26f)
            lineTo(w * 0.40f, top + h * 0.74f)
            lineTo(w * 0.68f, top + h * 0.50f)
            close()
          }
          drawPath(path, Color.White)
        }
      }
    }

    "youtube_music" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color(0xFF141414)),
      ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
          drawCircle(color = Color(0xFFFF0033))
          drawCircle(
            color = Color.White,
            radius = this.size.minDimension * 0.30f,
            style = Stroke(width = this.size.minDimension * 0.06f),
          )
          val w = this.size.width
          val h = this.size.height
          val path = Path().apply {
            moveTo(w * 0.43f, h * 0.36f)
            lineTo(w * 0.43f, h * 0.64f)
            lineTo(w * 0.64f, h * 0.50f)
            close()
          }
          drawPath(path, Color.White)
        }
      }
    }

    "youtube_studio" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color(0xFFCC0000)),
      ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
          val w = this.size.width
          val h = this.size.height
          val hex = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.90f, h * 0.28f)
            lineTo(w * 0.90f, h * 0.72f)
            lineTo(w * 0.5f, h * 0.94f)
            lineTo(w * 0.10f, h * 0.72f)
            lineTo(w * 0.10f, h * 0.28f)
            close()
          }
          drawPath(hex, Color.White, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))
          val play = Path().apply {
            moveTo(w * 0.41f, h * 0.34f)
            lineTo(w * 0.41f, h * 0.66f)
            lineTo(w * 0.67f, h * 0.50f)
            close()
          }
          drawPath(play, Color.White)
        }
      }
    }

    "google_drive" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color.White),
      ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
          val w = this.size.width
          val h = this.size.height
          // Left green bar
          val green = Path().apply {
            moveTo(w * 0.34f, h * 0.14f)
            lineTo(w * 0.50f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.88f)
            lineTo(w * 0.06f, h * 0.64f)
            close()
          }
          drawPath(green, Color(0xFF0F9D58))
          // Right yellow bar
          val yellow = Path().apply {
            moveTo(w * 0.34f, h * 0.14f)
            lineTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.94f, h * 0.64f)
            lineTo(w * 0.62f, h * 0.64f)
            close()
          }
          drawPath(yellow, Color(0xFFFBBC04))
          // Bottom blue bar
          val blue = Path().apply {
            moveTo(w * 0.22f, h * 0.88f)
            lineTo(w * 0.34f, h * 0.64f)
            lineTo(w * 0.94f, h * 0.64f)
            lineTo(w * 0.78f, h * 0.88f)
            close()
          }
          drawPath(blue, Color(0xFF4285F4))
        }
      }
    }

    "gmail" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color.White),
      ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
          val w = this.size.width
          val h = this.size.height
          val stroke = w * 0.17f
          // Left blue stem
          drawLine(Color(0xFF4285F4), Offset(w * 0.14f, h * 0.78f), Offset(w * 0.14f, h * 0.28f), strokeWidth = stroke, cap = StrokeCap.Round)
          // Right green stem
          drawLine(Color(0xFF34A853), Offset(w * 0.86f, h * 0.78f), Offset(w * 0.86f, h * 0.28f), strokeWidth = stroke, cap = StrokeCap.Round)
          // Left red diagonal
          drawLine(Color(0xFFEA4335), Offset(w * 0.14f, h * 0.28f), Offset(w * 0.50f, h * 0.56f), strokeWidth = stroke, cap = StrokeCap.Round)
          // Right yellow/red diagonal
          drawLine(Color(0xFFFBBC04), Offset(w * 0.86f, h * 0.28f), Offset(w * 0.50f, h * 0.56f), strokeWidth = stroke, cap = StrokeCap.Round)
          drawLine(Color(0xFFC5221F), Offset(w * 0.14f, h * 0.28f), Offset(w * 0.30f, h * 0.40f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
      }
    }

    "google_calendar" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color.White),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(size * 0.68f)
            .clip(RoundedCornerShape(size * 0.14f))
            .background(Color(0xFF1A73E8)),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .fillMaxSize()
              .padding(top = size * 0.12f, start = 2.dp, end = 2.dp, bottom = 2.dp)
              .clip(RoundedCornerShape(size * 0.10f))
              .background(Color.White),
          ) {
            Text(
              text = "31",
              color = Color(0xFF1A73E8),
              fontSize = (size.value * 0.28f).sp,
              fontWeight = FontWeight.ExtraBold,
            )
          }
        }
      }
    }

    "google_docs" -> DocSheetSlideBadge(Color(0xFF4285F4), modifier) {
      val w = this.size.width
      val h = this.size.height
      drawLine(Color.White, Offset(w * 0.24f, h * 0.40f), Offset(w * 0.76f, h * 0.40f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
      drawLine(Color.White, Offset(w * 0.24f, h * 0.56f), Offset(w * 0.76f, h * 0.56f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
      drawLine(Color.White, Offset(w * 0.24f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
    }

    "google_sheets" -> DocSheetSlideBadge(Color(0xFF0F9D58), modifier) {
      val w = this.size.width
      val h = this.size.height
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.22f, h * 0.36f),
        size = Size(w * 0.56f, h * 0.42f),
        cornerRadius = CornerRadius(3f, 3f),
        style = Stroke(width = w * 0.07f),
      )
      drawLine(Color.White, Offset(w * 0.50f, h * 0.36f), Offset(w * 0.50f, h * 0.78f), strokeWidth = w * 0.06f)
      drawLine(Color.White, Offset(w * 0.22f, h * 0.57f), Offset(w * 0.78f, h * 0.57f), strokeWidth = w * 0.06f)
    }

    "google_slides" -> DocSheetSlideBadge(Color(0xFFF4B400), modifier) {
      val w = this.size.width
      val h = this.size.height
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.20f, h * 0.38f),
        size = Size(w * 0.60f, h * 0.40f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = Color(0xFFF4B400),
        topLeft = Offset(w * 0.30f, h * 0.48f),
        size = Size(w * 0.40f, h * 0.20f),
        cornerRadius = CornerRadius(2f, 2f),
      )
    }

    "google_forms" -> DocSheetSlideBadge(Color(0xFF673AB7), modifier) {
      val w = this.size.width
      val h = this.size.height
      listOf(0.42f, 0.57f, 0.72f).forEach { y ->
        drawCircle(Color.White, radius = w * 0.055f, center = Offset(w * 0.26f, h * y))
        drawLine(Color.White, Offset(w * 0.38f, h * y), Offset(w * 0.76f, h * y), strokeWidth = h * 0.07f, cap = StrokeCap.Round)
      }
    }

    "google_sites" -> DocSheetSlideBadge(Color(0xFF4758B8), modifier) {
      val w = this.size.width
      val h = this.size.height
      drawRoundRect(Color.White, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.14f), CornerRadius(3f, 3f))
      drawRoundRect(Color.White, Offset(w * 0.20f, h * 0.56f), Size(w * 0.24f, h * 0.24f), CornerRadius(3f, 3f))
      drawRoundRect(Color.White, Offset(w * 0.50f, h * 0.56f), Size(w * 0.30f, h * 0.24f), CornerRadius(3f, 3f))
    }

    "google_keep" -> SolidIconBadge(Color(0xFFFBBC04), Color.White, Icons.Filled.Lightbulb, iconSize, modifier)
    "google_meet" -> SolidIconBadge(Color(0xFF00897B), Color.White, Icons.Filled.VideoCall, iconSize, modifier)
    "google_chat" -> SolidIconBadge(Color(0xFF00AC47), Color.White, Icons.Filled.ChatBubble, iconSize, modifier)
    "google_contacts" -> SolidIconBadge(Color(0xFF1A73E8), Color.White, Icons.Filled.Contacts, iconSize, modifier)
    "google_tasks" -> SolidIconBadge(Color(0xFF4285F4), Color.White, Icons.Filled.TaskAlt, iconSize, modifier)
    "google_maps" -> SolidIconBadge(Color(0xFF34A853), Color.White, Icons.Filled.LocationOn, iconSize, modifier)
    "google_earth" -> SolidIconBadge(Color(0xFF1D4ED8), Color(0xFF93C5FD), Icons.Filled.Public, iconSize, modifier)
    "google_translate" -> SolidIconBadge(Color(0xFF1A73E8), Color.White, Icons.Filled.Translate, iconSize, modifier)
    "google_news" -> SolidIconBadge(Color(0xFF1967D2), Color.White, Icons.Filled.Newspaper, iconSize, modifier)
    "google_flights" -> SolidIconBadge(Color(0xFF0284C7), Color.White, Icons.Filled.Flight, iconSize, modifier)
    "google_scholar" -> SolidIconBadge(Color(0xFF3B82F6), Color.White, Icons.Filled.School, iconSize, modifier)
    "google_books" -> SolidIconBadge(Color(0xFF0EA5E9), Color.White, Icons.Filled.AutoStories, iconSize, modifier)
    "google_finance" -> SolidIconBadge(Color(0xFF137333), Color.White, Icons.Filled.TrendingUp, iconSize, modifier)
    "google_arts" -> SolidIconBadge(Color(0xFF374151), Color.White, Icons.Filled.Museum, iconSize, modifier)
    "google_fonts" -> SolidIconBadge(Color(0xFFEA4335), Color.White, Icons.Filled.FontDownload, iconSize, modifier)
    "google_cloud" -> SolidIconBadge(Color(0xFF4285F4), Color.White, Icons.Filled.Cloud, iconSize, modifier)
    "firebase" -> SolidIconBadge(Color(0xFFFFA000), Color.White, Icons.Filled.LocalFireDepartment, iconSize, modifier)
    "google_analytics" -> SolidIconBadge(Color(0xFFE37400), Color.White, Icons.Filled.BarChart, iconSize, modifier)
    "looker_studio" -> SolidIconBadge(Color(0xFF4285F4), Color.White, Icons.Filled.Assessment, iconSize, modifier)
    "google_ads" -> SolidIconBadge(Color(0xFF34A853), Color(0xFFFBBC04), Icons.Filled.Campaign, iconSize, modifier)
    "google_tag_manager" -> SolidIconBadge(Color(0xFF246FDB), Color.White, Icons.Filled.Tag, iconSize, modifier)
    "google_search_console" -> SolidIconBadge(Color(0xFF1E8E3E), Color.White, Icons.Filled.QueryStats, iconSize, modifier)
    "blogger" -> SolidIconBadge(Color(0xFFFF5722), Color.White, Icons.Filled.RssFeed, iconSize, modifier)
    "google_classroom" -> SolidIconBadge(Color(0xFF0F9D58), Color(0xFFFBBC04), Icons.Filled.School, iconSize, modifier)
    "google_search" -> SolidIconBadge(Color(0xFF4285F4), Color.White, Icons.Filled.Search, iconSize, modifier)
    "google_play" -> SolidIconBadge(Color(0xFF01875F), Color.White, Icons.Filled.ShoppingBag, iconSize, modifier)
    "google_passwords" -> SolidIconBadge(Color(0xFF1A73E8), Color.White, Icons.Filled.Key, iconSize, modifier)
    "google_workspace_admin" -> SolidIconBadge(Color(0xFF3C4043), Color(0xFF8AB4F8), Icons.Filled.AdminPanelSettings, iconSize, modifier)

    "google_photos" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color.White),
      ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
          val w = this.size.width
          val h = this.size.height
          val r = w * 0.24f
          drawCircle(Color(0xFFEA4335), radius = r, center = Offset(w * 0.50f, h * 0.26f))
          drawCircle(Color(0xFFFBBC04), radius = r, center = Offset(w * 0.26f, h * 0.50f))
          drawCircle(Color(0xFF4285F4), radius = r, center = Offset(w * 0.74f, h * 0.50f))
          drawCircle(Color(0xFF34A853), radius = r, center = Offset(w * 0.50f, h * 0.74f))
          drawCircle(Color.White, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.50f))
        }
      }
    }

    "gemini" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF4285F4), Color(0xFF9B72CB), Color(0xFFD96570)),
            ),
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(iconSize),
        )
      }
    }

    "google_ai_studio" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF7C3AED)),
            ),
          ),
      ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
          val w = this.size.width
          val h = this.size.height
          val star = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            quadraticTo(w * 0.54f, h * 0.46f, w * 0.96f, h * 0.5f)
            quadraticTo(w * 0.54f, h * 0.54f, w * 0.5f, h * 0.96f)
            quadraticTo(w * 0.46f, h * 0.54f, w * 0.04f, h * 0.5f)
            quadraticTo(w * 0.46f, h * 0.46f, w * 0.5f, h * 0.04f)
            close()
          }
          drawPath(
            star,
            Brush.linearGradient(listOf(Color(0xFF93C5FD), Color.White, Color(0xFFC4B5FD))),
          )
        }
      }
    }

    "notebooklm" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color(0xFF111827)),
      ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
          val w = this.size.width
          val h = this.size.height
          val sw = w * 0.09f
          drawArc(Color.White, 180f, 180f, false, Offset(w * 0.08f, h * 0.25f), Size(w * 0.84f, h * 0.84f), style = Stroke(sw, cap = StrokeCap.Round))
          drawArc(Color(0xFF60A5FA), 180f, 180f, false, Offset(w * 0.24f, h * 0.40f), Size(w * 0.52f, h * 0.52f), style = Stroke(sw, cap = StrokeCap.Round))
          drawArc(Color(0xFF34D399), 180f, 180f, false, Offset(w * 0.38f, h * 0.54f), Size(w * 0.24f, h * 0.24f), style = Stroke(sw, cap = StrokeCap.Round))
        }
      }
    }

    "colab" -> {
      Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
          .fillMaxSize()
          .background(Color(0xFF1F1F24)),
      ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
          val w = this.size.width
          val h = this.size.height
          val r = w * 0.21f
          val sw = w * 0.12f
          drawCircle(Color(0xFFF9AB00), radius = r, center = Offset(w * 0.32f, h * 0.50f), style = Stroke(sw))
          drawCircle(Color(0xFFEA4335), radius = r, center = Offset(w * 0.68f, h * 0.50f), style = Stroke(sw))
        }
      }
    }

    else -> {
      SolidIconBadge(Color(0xFF4285F4), Color.White, Icons.Filled.Public, iconSize, modifier)
    }
  }
}

@Composable
private fun DocSheetSlideBadge(
  accentColor: Color,
  modifier: Modifier = Modifier,
  drawGlyph: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .fillMaxSize()
      .background(Color.White),
  ) {
    Canvas(modifier = Modifier.fillMaxSize(0.72f)) {
      val w = size.width
      val h = size.height
      val fold = w * 0.24f
      val doc = Path().apply {
        moveTo(w * 0.12f, h * 0.06f)
        lineTo(w * 0.88f - fold, h * 0.06f)
        lineTo(w * 0.88f, h * 0.06f + fold)
        lineTo(w * 0.88f, h * 0.94f)
        lineTo(w * 0.12f, h * 0.94f)
        close()
      }
      drawPath(doc, accentColor)
      val corner = Path().apply {
        moveTo(w * 0.88f - fold, h * 0.06f)
        lineTo(w * 0.88f, h * 0.06f + fold)
        lineTo(w * 0.88f - fold, h * 0.06f + fold)
        close()
      }
      drawPath(corner, Color.Black.copy(alpha = 0.22f))
      drawGlyph()
    }
  }
}

@Composable
private fun SolidIconBadge(
  bg: Color,
  tint: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconSize: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .fillMaxSize()
      .background(bg),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(iconSize),
    )
  }
}
