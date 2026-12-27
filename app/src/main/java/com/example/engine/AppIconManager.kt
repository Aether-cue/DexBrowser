package com.example.engine

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.data.AppIconStyle
import com.example.data.BrowserSettings

object AppIconManager {

  private const val DEX_ALIAS = "com.example.LauncherOrbit"
  private const val NORMAL_ALIAS = "com.example.LauncherCompass"

  fun targetStyleFor(settings: BrowserSettings): AppIconStyle {
    return if (settings.desktopModeEnabled) {
      AppIconStyle.ORBIT
    } else {
      AppIconStyle.COMPASS
    }
  }

  fun syncLauncherIcon(context: Context, settings: BrowserSettings) {
    val target = targetStyleFor(settings)
    val pm = context.packageManager
    val pkg = context.packageName
    val targetAlias = if (target == AppIconStyle.ORBIT) DEX_ALIAS else NORMAL_ALIAS
    val otherAlias = if (target == AppIconStyle.ORBIT) NORMAL_ALIAS else DEX_ALIAS
    val targetComp = ComponentName(pkg, targetAlias)
    val otherComp = ComponentName(pkg, otherAlias)

    val targetState = runCatching { pm.getComponentEnabledSetting(targetComp) }.getOrNull()
    val otherState = runCatching { pm.getComponentEnabledSetting(otherComp) }.getOrNull()

    // AndroidManifest tiene LauncherOrbit habilitado por defecto y LauncherCompass deshabilitado.
    val matchesManifestDefault = target == AppIconStyle.ORBIT &&
      (targetState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ||
        targetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) &&
      (otherState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ||
        otherState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED)

    val alreadyMatched = targetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED &&
      otherState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    if (matchesManifestDefault || alreadyMatched) {
      return
    }

    runCatching {
      pm.setComponentEnabledSetting(
        targetComp,
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        PackageManager.DONT_KILL_APP,
      )
      pm.setComponentEnabledSetting(
        otherComp,
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
      )
    }
  }
}
