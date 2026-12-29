package com.cgl.ifind.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
  @Test
  fun missingOrUnknownPreferenceUsesSystem() {
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue(null))
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue("unknown"))
  }

  @Test
  fun storedValuesRoundTrip() {
    ThemeMode.entries.forEach { mode ->
      assertEquals(mode, ThemeMode.fromStoredValue(mode.storedValue))
    }
  }
}
