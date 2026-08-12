package com.cgl.ifind.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.cgl.ifind.R
import com.cgl.ifind.data.IconModes
import com.cgl.ifind.data.SearchTarget
import com.cgl.ifind.data.ShortcutPreset
import com.cgl.ifind.data.ShortcutPresets
import com.cgl.ifind.databinding.ActivityShortcutEditorBinding
import com.cgl.ifind.util.IconFileStore
import com.cgl.ifind.util.IconLoader
import com.cgl.ifind.util.RemoteIconCache
import com.cgl.ifind.util.ShortcutManager
import java.io.File

class ShortcutEditorActivity : AppCompatActivity() {
  private lateinit var binding: ActivityShortcutEditorBinding
  private var selectedIconMode = IconModes.GENERATED
  private var builtinIconValue = IconLoader.DEFAULT_BUILTIN_ICON_VALUE
  private var installedAppIconValue = ""
  private var galleryIconValue = ""
  private var remoteIconUrl = ""
  private var unsavedGalleryPath: String? = null

  private val galleryLauncher = registerForActivityResult(
    ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri == null) return@registerForActivityResult
    runCatching { IconFileStore.copyToPrivateStorage(this, uri) }
      .onSuccess { path ->
        discardUnsavedGallery()
        unsavedGalleryPath = path
        galleryIconValue = path
        selectedIconMode = IconModes.GALLERY
        binding.galleryIconRadio.isChecked = true
        updateIconModeUi()
      }
      .onFailure {
        Toast.makeText(this, R.string.open_failed, Toast.LENGTH_SHORT).show()
      }
  }

  private val installedAppLauncher = registerForActivityResult(
    ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
    val appLabel = result.data?.getStringExtra(InstalledAppPickerActivity.EXTRA_APP_LABEL).orEmpty()
    val packageName = result.data?.getStringExtra(InstalledAppPickerActivity.EXTRA_PACKAGE_NAME).orEmpty()
    if (appLabel.isBlank() || packageName.isBlank()) return@registerForActivityResult

    installedAppIconValue = packageName
    selectedIconMode = IconModes.INSTALLED_APP
    binding.installedAppIconRadio.isChecked = true
    if (binding.nameInput.text.isNullOrBlank()) binding.nameInput.setText(appLabel)
    updateIconModeUi()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivityShortcutEditorBinding.inflate(layoutInflater)
    setContentView(binding.root)
    applySystemBarInsets(binding.root, includeIme = true) { windowInsets ->
      if (windowInsets.isVisible(WindowInsetsCompat.Type.ime())) {
        binding.root.post {
          binding.root.findFocus()?.let { scrollFieldAboveKeyboard(it, smooth = false) }
        }
      }
    }

    binding.generatedIconRadio.isChecked = true
    binding.presetScroll.setOnTouchListener { view, event ->
      view.parent.requestDisallowInterceptTouchEvent(
        event.actionMasked != MotionEvent.ACTION_UP && event.actionMasked != MotionEvent.ACTION_CANCEL
      )
      false
    }
    populatePresets()
    setupActions()
    updateIconModeUi()
  }

  override fun onDestroy() {
    discardUnsavedGallery()
    super.onDestroy()
  }

  private fun setupActions() {
    binding.backButton.setOnClickListener { finish() }
    binding.openAppSettingsButton.setOnClickListener {
      runCatching { startActivity(ShortcutManager.appDetailsIntent(this)) }
        .onFailure { Toast.makeText(this, R.string.open_failed, Toast.LENGTH_SHORT).show() }
    }
    binding.nameInput.doAfterTextChanged {
      if (selectedIconMode == IconModes.GENERATED || selectedIconMode == IconModes.REMOTE) {
        renderIconPreview()
      }
    }
    binding.remoteIconInput.doAfterTextChanged {
      remoteIconUrl = it?.toString()?.trim().orEmpty()
      binding.remoteIconInput.error = null
    }
    binding.iconSourceGroup.setOnCheckedChangeListener { _, checkedId ->
      selectedIconMode = when (checkedId) {
        R.id.builtinIconRadio -> IconModes.BUILTIN
        R.id.installedAppIconRadio -> IconModes.INSTALLED_APP
        R.id.galleryIconRadio -> IconModes.GALLERY
        R.id.remoteIconRadio -> IconModes.REMOTE
        else -> IconModes.GENERATED
      }
      updateIconModeUi()
    }
    binding.iconPreviewButton.setOnClickListener { handleIconPreviewClick() }
    binding.createShortcutButton.setOnClickListener { createShortcut() }

    listOf(binding.nameInput, binding.remoteIconInput, binding.linkInput).forEach { input ->
      input.setOnFocusChangeListener { view, hasFocus ->
        if (hasFocus) requestFieldAboveKeyboard(view)
      }
    }
  }

  private fun populatePresets() {
    val density = resources.displayMetrics.density
    ShortcutPresets.items.forEach { preset ->
      val item = TextView(this).apply {
        layoutParams = android.widget.LinearLayout.LayoutParams(
          android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
          android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        background = androidx.appcompat.content.res.AppCompatResources.getDrawable(
          this@ShortcutEditorActivity,
          R.drawable.bg_surface_strong
        )
        isClickable = true
        isFocusable = true
        minHeight = (52 * density).toInt()
        setPadding(
          (12 * density).toInt(),
          (9 * density).toInt(),
          (12 * density).toInt(),
          (9 * density).toInt()
        )
        text = "${getString(preset.nameRes)}\n${preset.url}"
        setTextColor(getColor(R.color.text_primary))
        textSize = 13f
        setOnClickListener { applyPreset(preset) }
      }
      val params = item.layoutParams as android.widget.LinearLayout.LayoutParams
      params.bottomMargin = (6 * density).toInt()
      binding.presetList.addView(item)
    }
  }

  private fun applyPreset(preset: ShortcutPreset) {
    binding.nameInput.setText(getString(preset.nameRes))
    binding.linkInput.setText(preset.url)
    installedAppIconValue = preset.packageName
    selectedIconMode = IconModes.INSTALLED_APP
    binding.installedAppIconRadio.isChecked = true
    updateIconModeUi()
  }

  private fun handleIconPreviewClick() {
    when (selectedIconMode) {
      IconModes.BUILTIN -> BuiltinIconPickerDialog.show(this, builtinIconValue) { iconValue ->
        builtinIconValue = iconValue
        renderIconPreview()
      }
      IconModes.INSTALLED_APP -> {
        installedAppLauncher.launch(Intent(this, InstalledAppPickerActivity::class.java))
      }
      IconModes.GALLERY -> galleryLauncher.launch("image/*")
      IconModes.REMOTE -> {
        remoteIconUrl = binding.remoteIconInput.text.toString().trim()
        if (!RemoteIconCache.isSupportedUrl(remoteIconUrl)) {
          binding.remoteIconInput.error = getString(R.string.invalid_remote_icon_url)
          binding.remoteIconInput.requestFocus()
          return
        }
        renderIconPreview()
      }
      IconModes.GENERATED -> Unit
    }
  }

  private fun updateIconModeUi() {
    binding.remoteIconSection.isVisible = selectedIconMode == IconModes.REMOTE
    binding.iconActionArrow.isVisible = selectedIconMode != IconModes.GENERATED
    binding.iconPreviewButton.isClickable = selectedIconMode != IconModes.GENERATED
    binding.iconPreviewButton.isFocusable = selectedIconMode != IconModes.GENERATED
    binding.iconActionTitle.setText(
      when (selectedIconMode) {
        IconModes.BUILTIN -> R.string.choose_builtin_icon
        IconModes.INSTALLED_APP -> R.string.choose_installed_app_icon
        IconModes.GALLERY -> R.string.choose_gallery_icon
        IconModes.REMOTE -> R.string.load_remote_icon
        else -> R.string.generated_icon_ready
      }
    )
    binding.iconActionSummary.setText(
      when (selectedIconMode) {
        IconModes.GENERATED -> R.string.generated_icon_summary
        IconModes.REMOTE -> R.string.remote_icon_summary
        else -> R.string.icon_action_summary
      }
    )
    renderIconPreview()
  }

  private fun renderIconPreview() {
    val name = binding.nameInput.text?.toString()?.trim().orEmpty().ifBlank { "I" }
    IconLoader.loadInto(binding.iconPreview, buildTarget(name, "https://example.com"))
  }

  private fun currentIconValue(name: String): String {
    return when (selectedIconMode) {
      IconModes.BUILTIN -> builtinIconValue
      IconModes.INSTALLED_APP -> installedAppIconValue
      IconModes.GALLERY -> galleryIconValue
      IconModes.REMOTE -> remoteIconUrl
      else -> name
    }
  }

  private fun createShortcut() {
    binding.nameInput.error = null
    binding.linkInput.error = null
    binding.remoteIconInput.error = null
    val name = binding.nameInput.text.toString().trim()
    val link = binding.linkInput.text.toString().trim()

    if (name.isEmpty()) {
      binding.nameInput.error = getString(R.string.name_required)
      binding.nameInput.requestFocus()
      return
    }
    if (link.isEmpty()) {
      binding.linkInput.error = getString(R.string.shortcut_link_required)
      binding.linkInput.requestFocus()
      return
    }
    if (!isValidLink(link)) {
      binding.linkInput.error = getString(R.string.invalid_shortcut_link)
      binding.linkInput.requestFocus()
      return
    }
    if (selectedIconMode == IconModes.GALLERY && galleryIconValue.isBlank()) {
      Toast.makeText(this, R.string.icon_selection_required, Toast.LENGTH_SHORT).show()
      return
    }
    if (selectedIconMode == IconModes.INSTALLED_APP && installedAppIconValue.isBlank()) {
      Toast.makeText(this, R.string.icon_selection_required, Toast.LENGTH_SHORT).show()
      return
    }
    remoteIconUrl = binding.remoteIconInput.text.toString().trim()
    if (selectedIconMode == IconModes.REMOTE && !RemoteIconCache.isSupportedUrl(remoteIconUrl)) {
      binding.remoteIconInput.error = getString(R.string.invalid_remote_icon_url)
      binding.remoteIconInput.requestFocus()
      return
    }

    val requested = runCatching {
      ShortcutManager.requestPinShortcut(this, buildTarget(name, link), binding.iconPreview.drawable)
    }.getOrDefault(false)
    Toast.makeText(
      this,
      if (requested) R.string.shortcut_request_sent else R.string.shortcut_not_supported,
      Toast.LENGTH_LONG
    ).show()
    if (requested) {
      finish()
    }
  }

  private fun buildTarget(name: String, link: String): SearchTarget {
    return SearchTarget(
      id = "shortcut-preview",
      name = name,
      primaryTemplate = link,
      iconMode = selectedIconMode,
      iconValue = currentIconValue(name),
      hidden = false,
      sortOrder = 0
    )
  }

  private fun isValidLink(link: String): Boolean {
    if (link.startsWith("intent://", ignoreCase = true)) {
      return runCatching { Intent.parseUri(link, Intent.URI_INTENT_SCHEME) }.isSuccess
    }
    val uri = runCatching { Uri.parse(link) }.getOrNull() ?: return false
    return !uri.scheme.isNullOrBlank()
  }

  private fun requestFieldAboveKeyboard(view: View) {
    view.postDelayed({ scrollFieldAboveKeyboard(view, smooth = true) }, 240L)
  }

  private fun scrollFieldAboveKeyboard(view: View, smooth: Boolean) {
    if (!view.isFocused) return
    val scrollLocation = IntArray(2)
    val fieldLocation = IntArray(2)
    binding.editorScroll.getLocationInWindow(scrollLocation)
    view.getLocationInWindow(fieldLocation)
    val margin = (16 * resources.displayMetrics.density).toInt()
    val visibleBottom = binding.editorScroll.height - binding.editorScroll.paddingBottom - margin
    val fieldBottom = fieldLocation[1] - scrollLocation[1] + view.height
    if (fieldBottom <= visibleBottom) return
    val delta = fieldBottom - visibleBottom
    if (smooth) binding.editorScroll.smoothScrollBy(0, delta) else binding.editorScroll.scrollBy(0, delta)
  }

  private fun discardUnsavedGallery() {
    unsavedGalleryPath?.let { File(it).delete() }
    unsavedGalleryPath = null
  }
}
