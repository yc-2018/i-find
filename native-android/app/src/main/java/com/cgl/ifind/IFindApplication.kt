package com.cgl.ifind

import android.app.Application
import com.cgl.ifind.data.AppStore
import com.cgl.ifind.ui.applyToApp

class IFindApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    AppStore(this).getThemeMode().applyToApp()
  }
}
