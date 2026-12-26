package com.example

import com.example.data.DesktopToolType
import com.example.data.DesktopWindowCoordinator
import com.example.data.DesktopWindowState
import com.example.data.TabState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopWindowCoordinatorTest {

  @Test
  fun enforcesMaxOpenWindowsLimit() {
    var windows = emptyList<DesktopWindowState>()
    for (i in 1..DesktopWindowState.MAX_OPEN_WINDOWS) {
      val (updated, ok) = DesktopWindowCoordinator.openOrFocusTabWindow(
        current = windows,
        tab = TabState(id = "tab_$i", title = "Tab $i"),
        targetDesktopIndex = 0,
      )
      assertTrue("Window $i should open", ok)
      windows = updated
    }
    assertEquals(DesktopWindowState.MAX_OPEN_WINDOWS, windows.size)

    val (afterOverflow, okOverflow) = DesktopWindowCoordinator.openOrFocusTabWindow(
      current = windows,
      tab = TabState(id = "tab_overflow", title = "Overflow"),
      targetDesktopIndex = 0,
    )
    assertFalse(okOverflow)
    assertEquals(DesktopWindowState.MAX_OPEN_WINDOWS, afterOverflow.size)
  }

  @Test
  fun moveAndReassignVirtualDesktopsPreservesPinnedWindows() {
    var windows = emptyList<DesktopWindowState>()
    windows = DesktopWindowCoordinator.openOrFocusToolWindow(windows, DesktopToolType.STORE, targetDesktopIndex = 0).first
    windows = DesktopWindowCoordinator.openOrFocusToolWindow(windows, DesktopToolType.FILES, targetDesktopIndex = 1).first
    windows = DesktopWindowCoordinator.openOrFocusToolWindow(windows, DesktopToolType.SETTINGS, targetDesktopIndex = 2).first

    val storeId = windows.first { it.toolType == DesktopToolType.STORE }.id
    val filesId = windows.first { it.toolType == DesktopToolType.FILES }.id
    val settingsId = windows.first { it.toolType == DesktopToolType.SETTINGS }.id

    windows = DesktopWindowCoordinator.moveWindowToDesktop(windows, storeId, -1)
    assertEquals(-1, windows.first { it.id == storeId }.desktopIndex)

    val reassigned = DesktopWindowCoordinator.reassignWindowsFromRemovedDesktop(
      current = windows,
      removedIndex = 1,
      fallbackIndex = 0,
    )
    assertEquals(-1, reassigned.first { it.id == storeId }.desktopIndex)
    assertEquals(0, reassigned.first { it.id == filesId }.desktopIndex)
    assertEquals(1, reassigned.first { it.id == settingsId }.desktopIndex)
  }

  @Test
  fun landscapeWindowSizingAndShowDesktopToggle() {
    var windows = DesktopWindowCoordinator.openOrFocusTabWindow(
      current = emptyList(),
      tab = TabState(id = "tab_land", title = "Tablet"),
      targetDesktopIndex = 0,
      isLandscape = true,
    ).first
    val win = windows.first()
    assertEquals(0.65f, win.widthFraction, 0.001f)
    assertEquals(0.82f, win.heightFraction, 0.001f)

    windows = DesktopWindowCoordinator.minimizeAllWindows(windows, desktopIndex = 0)
    assertTrue(windows.all { it.isMinimized })

    windows = DesktopWindowCoordinator.restoreAllWindows(windows, desktopIndex = 0)
    assertFalse(windows.any { it.isMinimized })
  }
}
