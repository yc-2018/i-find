package com.cgl.ifind.ui

import androidx.appcompat.app.AppCompatDelegate
import com.cgl.ifind.R
import com.cgl.ifind.data.ThemeMode

internal val ThemeMode.labelResId: Int
  get() = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_mode_system
    ThemeMode.LIGHT -> R.string.theme_mode_light
    ThemeMode.DARK -> R.string.theme_mode_dark
  }

internal fun ThemeMode.applyToApp() {
  AppCompatDelegate.setDefaultNightMode(
    when (this) {
      ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
      ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
      ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
    }
  )
}
