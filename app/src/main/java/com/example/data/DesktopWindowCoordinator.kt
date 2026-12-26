package com.example.data

import java.util.UUID

object DesktopWindowCoordinator {

  fun openOrFocusTabWindow(
    current: List<DesktopWindowState>,
    tab: TabState,
    targetDesktopIndex: Int = 0,
    isLandscape: Boolean = true,
  ): Pair<List<DesktopWindowState>, Boolean> {
    val existing = current.find { it.kind == DesktopWindowKind.TAB && it.tabId == tab.id }
    val nextZ = nextZOrder(current)
    if (existing != null) {
      return current.map {
        if (it.id == existing.id) it.copy(
          title = tab.title.ifBlank { "Pestaña" },
          isMinimized = false,
          zOrder = nextZ,
          desktopIndex = if (existing.desktopIndex == -1) -1 else targetDesktopIndex,
        )
        else it
      } to true
    }
    if (current.size >= DesktopWindowState.MAX_OPEN_WINDOWS) {
      return current to false
    }
    val offset = (current.size % 5) * 0.05f
    val win = DesktopWindowState(
      id = "win_tab_${UUID.randomUUID().toString().take(8)}",
      kind = DesktopWindowKind.TAB,
      title = tab.title.ifBlank { "Pestaña" },
      tabId = tab.id,
      xFraction = if (isLandscape) (0.08f + offset).coerceAtMost(0.32f) else (0.04f + offset).coerceAtMost(0.24f),
      yFraction = if (isLandscape) (0.04f + offset).coerceAtMost(0.18f) else (0.04f + offset).coerceAtMost(0.24f),
      widthFraction = if (isLandscape) 0.65f else 0.84f,
      heightFraction = if (isLandscape) 0.82f else 0.74f,
      zOrder = nextZ,
      desktopIndex = targetDesktopIndex,
    )
    return (current + win) to true
  }

  fun openOrFocusWebAppWindow(
    current: List<DesktopWindowState>,
    app: InstalledWebApp,
    targetDesktopIndex: Int = 0,
    isLandscape: Boolean = true,
  ): Pair<List<DesktopWindowState>, Boolean> {
    val existing = current.find { it.kind == DesktopWindowKind.WEB_APP && it.webAppId == app.id }
    val nextZ = nextZOrder(current)
    if (existing != null) {
      return current.map {
        if (it.id == existing.id) it.copy(
          title = app.title,
          isMinimized = false,
          zOrder = nextZ,
          desktopIndex = if (existing.desktopIndex == -1) -1 else targetDesktopIndex,
        )
        else it
      } to true
    }
    if (current.size >= DesktopWindowState.MAX_OPEN_WINDOWS) {
      return current to false
    }
    val offset = (current.size % 5) * 0.05f
    val win = DesktopWindowState(
      id = "win_app_${UUID.randomUUID().toString().take(8)}",
      kind = DesktopWindowKind.WEB_APP,
      title = app.title,
      webAppId = app.id,
      xFraction = if (isLandscape) (0.10f + offset).coerceAtMost(0.32f) else (0.06f + offset).coerceAtMost(0.26f),
      yFraction = if (isLandscape) (0.05f + offset).coerceAtMost(0.18f) else (0.05f + offset).coerceAtMost(0.24f),
      widthFraction = if (isLandscape) 0.65f else 0.80f,
      heightFraction = if (isLandscape) 0.82f else 0.74f,
      zOrder = nextZ,
      desktopIndex = targetDesktopIndex,
    )
    return (current + win) to true
  }

  fun openOrFocusToolWindow(
    current: List<DesktopWindowState>,
    toolType: DesktopToolType,
    targetDesktopIndex: Int = 0,
    isLandscape: Boolean = true,
  ): Pair<List<DesktopWindowState>, Boolean> {
    val existing = current.find { it.kind == DesktopWindowKind.TOOL && it.toolType == toolType }
    val nextZ = nextZOrder(current)
    if (existing != null) {
      return current.map {
        if (it.id == existing.id) it.copy(
          isMinimized = false,
          zOrder = nextZ,
          desktopIndex = if (existing.desktopIndex == -1) -1 else targetDesktopIndex,
        ) else it
      } to true
    }
    if (current.size >= DesktopWindowState.MAX_OPEN_WINDOWS) {
      return current to false
    }
    val offset = (current.size % 5) * 0.05f
    val win = DesktopWindowState(
      id = "win_tool_${UUID.randomUUID().toString().take(8)}",
      kind = DesktopWindowKind.TOOL,
      title = toolType.label,
      toolType = toolType,
      xFraction = if (isLandscape) (0.12f + offset).coerceAtMost(0.32f) else (0.08f + offset).coerceAtMost(0.26f),
      yFraction = if (isLandscape) (0.06f + offset).coerceAtMost(0.18f) else (0.06f + offset).coerceAtMost(0.24f),
      widthFraction = if (isLandscape) 0.64f else 0.78f,
      heightFraction = if (isLandscape) 0.82f else 0.74f,
      zOrder = nextZ,
      desktopIndex = targetDesktopIndex,
    )
    return (current + win) to true
  }

  fun minimizeAllWindows(
    current: List<DesktopWindowState>,
    desktopIndex: Int = -1,
  ): List<DesktopWindowState> =
    current.map { win ->
      if (desktopIndex == -1 || win.desktopIndex == desktopIndex || win.desktopIndex == -1) {
        win.copy(isMinimized = true)
      } else {
        win
      }
    }

  fun restoreAllWindows(
    current: List<DesktopWindowState>,
    desktopIndex: Int = -1,
  ): List<DesktopWindowState> =
    current.map { win ->
      if (desktopIndex == -1 || win.desktopIndex == desktopIndex || win.desktopIndex == -1) {
        win.copy(isMinimized = false)
      } else {
        win
      }
    }

  fun focusWindow(current: List<DesktopWindowState>, windowId: String): List<DesktopWindowState> {
    val nextZ = nextZOrder(current)
    return current.map {
      if (it.id == windowId) it.copy(isMinimized = false, zOrder = nextZ) else it
    }
  }

  fun minimizeWindow(current: List<DesktopWindowState>, windowId: String): List<DesktopWindowState> =
    current.map { if (it.id == windowId) it.copy(isMinimized = true) else it }

  fun closeWindow(current: List<DesktopWindowState>, windowId: String): List<DesktopWindowState> =
    current.filterNot { it.id == windowId }

  fun snapWindow(
    current: List<DesktopWindowState>,
    windowId: String,
    snapMode: DesktopSnapMode,
  ): List<DesktopWindowState> {
    val nextZ = nextZOrder(current)
    return current.map { win ->
      if (win.id != windowId) {
        win
      } else {
        when (snapMode) {
          DesktopSnapMode.FLOATING -> win.copy(
            snapMode = DesktopSnapMode.FLOATING,
            isMinimized = false,
            xFraction = 0.05f,
            yFraction = 0.05f,
            widthFraction = 0.84f,
            heightFraction = 0.74f,
            zOrder = nextZ,
          )
          DesktopSnapMode.LEFT_HALF -> win.copy(
            snapMode = DesktopSnapMode.LEFT_HALF,
            isMinimized = false,
            xFraction = 0f,
            yFraction = 0f,
            widthFraction = 0.50f,
            heightFraction = 1f,
            zOrder = nextZ,
          )
          DesktopSnapMode.RIGHT_HALF -> win.copy(
            snapMode = DesktopSnapMode.RIGHT_HALF,
            isMinimized = false,
            xFraction = 0.50f,
            yFraction = 0f,
            widthFraction = 0.50f,
            heightFraction = 1f,
            zOrder = nextZ,
          )
          DesktopSnapMode.MAXIMIZED -> win.copy(
            snapMode = DesktopSnapMode.MAXIMIZED,
            isMinimized = false,
            xFraction = 0f,
            yFraction = 0f,
            widthFraction = 1f,
            heightFraction = 1f,
            zOrder = nextZ,
          )
        }
      }
    }
  }

  fun moveOrResizeWindow(
    current: List<DesktopWindowState>,
    windowId: String,
    xFraction: Float,
    yFraction: Float,
    widthFraction: Float,
    heightFraction: Float,
  ): List<DesktopWindowState> {
    val boundedW = widthFraction.coerceIn(0.32f, 1f)
    val boundedH = heightFraction.coerceIn(0.30f, 1f)
    val boundedX = xFraction.coerceIn(0f, (1f - boundedW).coerceAtLeast(0f))
    val boundedY = yFraction.coerceIn(0f, (1f - boundedH).coerceAtLeast(0f))
    return current.map { win ->
      if (win.id == windowId) {
        win.copy(
          snapMode = DesktopSnapMode.FLOATING,
          xFraction = boundedX,
          yFraction = boundedY,
          widthFraction = boundedW,
          heightFraction = boundedH,
        )
      } else {
        win
      }
    }
  }

  fun moveWindowToDesktop(
    current: List<DesktopWindowState>,
    windowId: String,
    desktopIndex: Int,
  ): List<DesktopWindowState> {
    return current.map { win ->
      if (win.id == windowId) win.copy(desktopIndex = desktopIndex) else win
    }
  }

  fun reassignWindowsFromRemovedDesktop(
    current: List<DesktopWindowState>,
    removedIndex: Int,
    fallbackIndex: Int = 0,
  ): List<DesktopWindowState> {
    return current.map { win ->
      when {
        win.desktopIndex == removedIndex -> win.copy(desktopIndex = fallbackIndex)
        win.desktopIndex > removedIndex -> win.copy(desktopIndex = win.desktopIndex - 1)
        else -> win
      }
    }
  }

  private fun nextZOrder(current: List<DesktopWindowState>): Long =
    (current.maxOfOrNull { it.zOrder } ?: 0L) + 1L
}
