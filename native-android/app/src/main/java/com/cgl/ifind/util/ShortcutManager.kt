package com.cgl.ifind.util

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.ImageView
import com.cgl.ifind.data.SearchTarget
import java.util.UUID

object ShortcutManager {
  fun requestPinShortcut(context: Context, target: SearchTarget, iconDrawable: Drawable?): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val manager = context.getSystemService(android.content.pm.ShortcutManager::class.java)
      ?: return false
    if (!manager.isRequestPinShortcutSupported) return false

    val shortcut = ShortcutInfo.Builder(context, "shortcut-${UUID.randomUUID()}")
      .setShortLabel(target.name.take(MAX_SHORT_LABEL_LENGTH))
      .setIntent(createLaunchIntent(target.primaryTemplate))
      .setIcon(createIcon(context, target, iconDrawable))
      .build()
    return manager.requestPinShortcut(shortcut, null)
  }

  fun appDetailsIntent(context: Context): Intent {
    return Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.fromParts("package", context.packageName, null)
    )
  }

  private fun createLaunchIntent(rawUrl: String): Intent {
    val url = rawUrl.trim()
    val intent = if (url.startsWith("intent://", ignoreCase = true)) {
      Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
    } else {
      Intent(Intent.ACTION_VIEW, Uri.parse(url))
    }
    return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }

  private fun createIcon(context: Context, target: SearchTarget, iconDrawable: Drawable?): Icon {
    val preview = ImageView(context)
    IconLoader.loadInto(preview, target)
    val drawable = iconDrawable ?: preview.drawable ?: GeneratedIconDrawable(target.name, target.name)
    return Icon.createWithBitmap(drawableToBitmap(drawable))
  }

  private fun drawableToBitmap(drawable: Drawable): Bitmap {
    val size = SHORTCUT_ICON_SIZE_PX
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, size, size)
    drawable.draw(canvas)
    return bitmap
  }

  private const val MAX_SHORT_LABEL_LENGTH = 25
  private const val SHORTCUT_ICON_SIZE_PX = 192
}
