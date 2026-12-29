package com.cgl.ifind.data

enum class ThemeMode(val storedValue: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromStoredValue(value: String?): ThemeMode =
      entries.firstOrNull { it.storedValue == value } ?: SYSTEM
  }
}
