package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.InstalledWebApp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Deterministic grid geometry for desktop shortcuts so icons snap cleanly
 * and never accidentally stack on top of one another.
 */
@Immutable
internal data class DesktopIconGrid(
  val cols: Int,
  val rows: Int,
  val marginPx: Float,
  val tileWidthPx: Float,
  val tileHeightPx: Float,
  val stepX: Float,
  val stepY: Float,
  val maxX: Float,
  val maxY: Float,
) {
  fun cellToPx(col: Int, row: Int): Pair<Float, Float> {
    val c = col.coerceIn(0, (cols - 1).coerceAtLeast(0))
    val r = row.coerceIn(0, (rows - 1).coerceAtLeast(0))
    val x = (marginPx + c * stepX).coerceIn(0f, maxX)
    val y = (marginPx + r * stepY).coerceIn(0f, maxY)
    return x to y
  }

  fun cellToFraction(col: Int, row: Int): Pair<Float, Float> {
    val (x, y) = cellToPx(col, row)
    return (x / maxX).coerceIn(0f, 1f) to (y / maxY).coerceIn(0f, 1f)
  }

  fun pxToCell(pxX: Float, pxY: Float): Pair<Int, Int> {
    val c = ((pxX - marginPx) / stepX).roundToInt().coerceIn(0, (cols - 1).coerceAtLeast(0))
    val r = ((pxY - marginPx) / stepY).roundToInt().coerceIn(0, (rows - 1).coerceAtLeast(0))
    return c to r
  }

  fun fractionToCell(xFraction: Float, yFraction: Float): Pair<Int, Int> {
    val pxX = (xFraction * maxX).coerceIn(0f, maxX)
    val pxY = (yFraction * maxY).coerceIn(0f, maxY)
    return pxToCell(pxX, pxY)
  }

  /**
   * Finds the nearest unoccupied cell to ([targetCol], [targetRow]) using Manhattan
   * distance so dropped shortcuts snap into a free grid slot without stacking.
   */
  fun findNearestFreeCell(
    targetCol: Int,
    targetRow: Int,
    occupied: Set<Pair<Int, Int>>,
  ): Pair<Int, Int> {
    val clamped = targetCol.coerceIn(0, (cols - 1).coerceAtLeast(0)) to
      targetRow.coerceIn(0, (rows - 1).coerceAtLeast(0))
    if (clamped !in occupied) return clamped

    var bestCell: Pair<Int, Int>? = null
    var bestDist = Int.MAX_VALUE
    var bestSq = Int.MAX_VALUE

    for (c in 0 until cols) {
      for (r in 0 until rows) {
        val candidate = c to r
        if (candidate in occupied) continue
        val dc = abs(c - clamped.first)
        val dr = abs(r - clamped.second)
        val dist = dc + dr
        val sq = dc * dc + dr * dr
        if (dist < bestDist || (dist == bestDist && sq < bestSq) ||
          (dist == bestDist && sq == bestSq && (c < (bestCell?.first ?: Int.MAX_VALUE) ||
            (c == bestCell?.first && r < (bestCell?.second ?: Int.MAX_VALUE))))
        ) {
          bestDist = dist
          bestSq = sq
          bestCell = candidate
        }
      }
    }
    return bestCell ?: clamped
  }

  /**
   * Assigns every shortcut key to a unique grid cell, honoring saved positions
   * when free and shifting collisions to the nearest open slot.
   */
  fun resolveNonOverlappingCells(
    keys: List<String>,
    savedPositions: Map<String, Pair<Float, Float>>,
  ): Map<String, Pair<Int, Int>> {
    val assigned = LinkedHashMap<String, Pair<Int, Int>>(keys.size)
    val occupied = HashSet<Pair<Int, Int>>(keys.size)

    // Pass 1: honor explicitly saved positions first so user-placed icons stay put.
    keys.forEach { key ->
      val saved = savedPositions[key] ?: return@forEach
      val desired = fractionToCell(saved.first, saved.second)
      val free = findNearestFreeCell(desired.first, desired.second, occupied)
      assigned[key] = free
      occupied.add(free)
    }

    // Pass 2: fill default column-major slots for icons without a saved position.
    var nextDefaultIdx = 0
    keys.forEach { key ->
      if (key in assigned) return@forEach
      val safeRows = rows.coerceAtLeast(1)
      var col = nextDefaultIdx / safeRows
      var row = nextDefaultIdx % safeRows
      while (col < cols && (col to row) in occupied) {
        nextDefaultIdx++
        col = nextDefaultIdx / safeRows
        row = nextDefaultIdx % safeRows
      }
      val desired = if (col < cols) (col to row) else (0 to 0)
      val free = findNearestFreeCell(desired.first, desired.second, occupied)
      assigned[key] = free
      occupied.add(free)
      nextDefaultIdx++
    }
    return assigned
  }

  companion object {
    fun compute(
      canvasWidthPx: Float,
      canvasHeightPx: Float,
      tileWidthPx: Float,
      tileHeightPx: Float,
      marginPx: Float,
      gapPx: Float,
    ): DesktopIconGrid {
      val stepX = (tileWidthPx + gapPx).coerceAtLeast(1f)
      val stepY = (tileHeightPx + gapPx).coerceAtLeast(1f)
      val maxX = (canvasWidthPx - tileWidthPx).coerceAtLeast(1f)
      val maxY = (canvasHeightPx - tileHeightPx).coerceAtLeast(1f)
      val cols = (((canvasWidthPx - marginPx * 2f) + gapPx) / stepX).toInt().coerceAtLeast(1)
      val rows = (((canvasHeightPx - marginPx * 2f) + gapPx) / stepY).toInt().coerceAtLeast(1)
      return DesktopIconGrid(
        cols = cols,
        rows = rows,
        marginPx = marginPx,
        tileWidthPx = tileWidthPx,
        tileHeightPx = tileHeightPx,
        stepX = stepX,
        stepY = stepY,
        maxX = maxX,
        maxY = maxY,
      )
    }
  }
}

@Composable
internal fun DesktopGridSnapOverlay(
  grid: DesktopIconGrid,
  tileWidthDp: Dp,
  tileHeightDp: Dp,
  targetCell: Pair<Int, Int>?,
  occupiedCells: Set<Pair<Int, Int>>,
  modifier: Modifier = Modifier,
) {
  if (targetCell == null) return
  Box(modifier = modifier.fillMaxSize()) {
    for (c in 0 until grid.cols) {
      for (r in 0 until grid.rows) {
        val cell = c to r
        val isTarget = cell == targetCell
        val isOccupied = cell in occupiedCells
        if (!isTarget && isOccupied) continue
        val (px, py) = grid.cellToPx(c, r)
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isTarget) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
          } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.08f)
          },
          border = BorderStroke(
            width = if (isTarget) 2.dp else 1.dp,
            color = if (isTarget) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            },
          ),
          modifier = Modifier
            .offset { IntOffset(px.roundToInt(), py.roundToInt()) }
            .size(width = tileWidthDp, height = tileHeightDp),
        ) {}
      }
    }
  }
}

@Composable
internal fun DraggableDesktopShortcutHost(
  shortcutKey: String,
  assignedCell: Pair<Int, Int>,
  grid: DesktopIconGrid,
  occupiedCells: Set<Pair<Int, Int>>,
  onTap: () -> Unit,
  onDragPreviewChange: (Pair<Int, Int>?) -> Unit,
  onCommitCell: (Int, Int, Float, Float) -> Unit,
  menuContent: @Composable (dismiss: () -> Unit) -> Unit,
  content: @Composable (isDragging: Boolean) -> Unit,
) {
  var isDragging by remember { mutableStateOf(false) }
  var dragDeltaX by remember { mutableFloatStateOf(0f) }
  var dragDeltaY by remember { mutableFloatStateOf(0f) }
  var showMenu by remember { mutableStateOf(false) }

  val (baseX, baseY) = grid.cellToPx(assignedCell.first, assignedCell.second)
  val animatedBaseOffset by animateIntOffsetAsState(
    targetValue = IntOffset(baseX.roundToInt(), baseY.roundToInt()),
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "shortcut_snap_$shortcutKey",
  )

  val latestBaseX by rememberUpdatedState(baseX)
  val latestBaseY by rememberUpdatedState(baseY)
  val latestGrid by rememberUpdatedState(grid)
  val latestOccupied by rememberUpdatedState(occupiedCells)
  val latestOnTap by rememberUpdatedState(onTap)
  val latestOnPreview by rememberUpdatedState(onDragPreviewChange)
  val latestOnCommit by rememberUpdatedState(onCommitCell)

  Box(
    modifier = Modifier
      .offset { if (isDragging) IntOffset(baseX.roundToInt(), baseY.roundToInt()) else animatedBaseOffset }
      .zIndex(if (isDragging) 12f else 0f)
      .pointerInput(shortcutKey) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val startPos = down.position
          val slop = viewConfiguration.touchSlop
          val longPressTimeout = viewConfiguration.longPressTimeoutMillis
          var dragging = false

          fun computeTargetCell(dx: Float, dy: Float): Pair<Int, Int> {
            val rawX = (latestBaseX + dx).coerceIn(0f, latestGrid.maxX)
            val rawY = (latestBaseY + dy).coerceIn(0f, latestGrid.maxY)
            val desired = latestGrid.pxToCell(rawX, rawY)
            return latestGrid.findNearestFreeCell(desired.first, desired.second, latestOccupied)
          }

          val outcome = withTimeoutOrNull(longPressTimeout) {
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull "CANCEL"
              if (!change.pressed) {
                return@withTimeoutOrNull "UP"
              }
              val displacement = change.position - startPos
              if (displacement.getDistance() > slop) {
                dragging = true
                change.consume()
                isDragging = true
                dragDeltaX = (latestBaseX + displacement.x).coerceIn(0f, latestGrid.maxX) - latestBaseX
                dragDeltaY = (latestBaseY + displacement.y).coerceIn(0f, latestGrid.maxY) - latestBaseY
                latestOnPreview(computeTargetCell(dragDeltaX, dragDeltaY))
                return@withTimeoutOrNull "DRAG"
              }
            }
            @Suppress("UNREACHABLE_CODE")
            "CANCEL"
          }

          when (outcome) {
            null -> {
              showMenu = true
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                change.consume()
              }
            }
            "UP" -> if (!dragging) latestOnTap()
            "DRAG" -> {
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val displacement = change.position - startPos
                change.consume()
                dragDeltaX = (latestBaseX + displacement.x).coerceIn(0f, latestGrid.maxX) - latestBaseX
                dragDeltaY = (latestBaseY + displacement.y).coerceIn(0f, latestGrid.maxY) - latestBaseY
                latestOnPreview(computeTargetCell(dragDeltaX, dragDeltaY))
              }
              val targetCell = computeTargetCell(dragDeltaX, dragDeltaY)
              val (snappedXFrac, snappedYFrac) = latestGrid.cellToFraction(targetCell.first, targetCell.second)
              isDragging = false
              dragDeltaX = 0f
              dragDeltaY = 0f
              latestOnPreview(null)
              latestOnCommit(targetCell.first, targetCell.second, snappedXFrac, snappedYFrac)
            }
          }
        }
      },
  ) {
    Box(
      modifier = Modifier.graphicsLayer {
        translationX = dragDeltaX
        translationY = dragDeltaY
        val s = if (isDragging) 1.07f else 1f
        scaleX = s
        scaleY = s
      },
    ) {
      content(isDragging)
    }

    DropdownMenu(
      expanded = showMenu,
      onDismissRequest = { showMenu = false },
    ) {
      menuContent { showMenu = false }
    }
  }
}

@Composable
internal fun DesktopSystemShortcutTile(
  label: String,
  icon: ImageVector,
  isDragging: Boolean = false,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(84.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(
        if (isDragging) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f) else Color.Transparent,
      )
      .padding(vertical = 7.dp, horizontal = 4.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
      tonalElevation = if (isDragging) 8.dp else 3.dp,
      shadowElevation = if (isDragging) 8.dp else 3.dp,
      border = BorderStroke(
        width = if (isDragging) 1.5.dp else 1.dp,
        color = if (isDragging) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
        },
      ),
      modifier = Modifier.size(48.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = com.example.ui.localizedUiText(label),
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(Modifier.height(5.dp))
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
      border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
      Text(
        text = com.example.ui.localizedUiText(label),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      )
    }
  }
}

@Composable
internal fun DesktopAppShortcutTile(
  app: InstalledWebApp,
  iconBitmap: Bitmap?,
  isDragging: Boolean = false,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(84.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(
        if (isDragging) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f) else Color.Transparent,
      )
      .padding(vertical = 7.dp, horizontal = 4.dp),
  ) {
    if (iconBitmap != null && !iconBitmap.isRecycled) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
          width = if (isDragging) 1.5.dp else 1.dp,
          color = if (isDragging) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
          },
        ),
        tonalElevation = if (isDragging) 8.dp else 2.dp,
        shadowElevation = if (isDragging) 8.dp else 3.dp,
        modifier = Modifier.size(48.dp),
      ) {
        Image(
          bitmap = iconBitmap.asImageBitmap(),
          contentDescription = app.title,
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(app.colorHex),
        tonalElevation = if (isDragging) 8.dp else 3.dp,
        shadowElevation = if (isDragging) 8.dp else 3.dp,
        border = BorderStroke(
          width = if (isDragging) 1.5.dp else 1.dp,
          color = if (isDragging) {
            MaterialTheme.colorScheme.primary
          } else {
            Color.White.copy(alpha = 0.22f)
          },
        ),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = app.title.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
    }
    Spacer(Modifier.height(5.dp))
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
      border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
      Text(
        text = app.title,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      )
    }
  }
}
