package com.cgl.ifind.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class LauncherIcon(
  val componentClassName: String
) {
  DEFAULT("com.cgl.ifind.LauncherDefault"),
  ALTERNATE_1("com.cgl.ifind.LauncherAlternate1"),
  ALTERNATE_2("com.cgl.ifind.LauncherAlternate2"),
  ALTERNATE_3("com.cgl.ifind.LauncherAlternate3"),
  ALTERNATE_4("com.cgl.ifind.LauncherAlternate4")
}

class LauncherIconManager(
  private val context: Context
) {
  private val packageManager = context.packageManager

  fun getCurrent(): LauncherIcon {
    return LauncherIcon.entries.firstOrNull { icon ->
      packageManager.getComponentEnabledSetting(componentName(icon)) ==
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    } ?: LauncherIcon.DEFAULT
  }

  fun select(icon: LauncherIcon) {
    packageManager.setComponentEnabledSetting(
      componentName(icon),
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      PackageManager.DONT_KILL_APP
    )
    LauncherIcon.entries
      .filterNot { it == icon }
      .forEach { otherIcon ->
        packageManager.setComponentEnabledSetting(
          componentName(otherIcon),
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          PackageManager.DONT_KILL_APP
        )
      }
  }

  private fun componentName(icon: LauncherIcon): ComponentName {
    return ComponentName(context.packageName, icon.componentClassName)
  }
}
