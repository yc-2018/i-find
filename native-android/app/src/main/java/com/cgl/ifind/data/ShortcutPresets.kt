package com.cgl.ifind.data

import androidx.annotation.StringRes
import com.cgl.ifind.R

data class ShortcutPreset(
  @StringRes val nameRes: Int,
  val url: String,
  val packageName: String
)

object ShortcutPresets {
  val items = listOf(
    ShortcutPreset(R.string.shortcut_preset_unionpay_scan, "upwallet://native/scanCode", "com.unionpay"),
    ShortcutPreset(R.string.shortcut_preset_unionpay_payment, "upwallet://pay", "com.unionpay"),
    ShortcutPreset(R.string.shortcut_preset_unionpay_transit, "upwallet://rn/rnhtmlridingcode", "com.unionpay"),
    ShortcutPreset(R.string.shortcut_preset_alipay_member, "alipays://platformapi/startapp?appId=20000160", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_farm, "alipays://platformapi/startapp?saId=68687599", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_manor, "alipays://platformapi/startapp?saId=66666674", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_village, "alipays://platformapi/startapp?saId=68687809", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_forest, "alipays://platformapi/startapp?appId=60000002", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_taobao_farm, "taobao://market.m.taobao.com/app/tmall-wireless/tmallfarm/index.html?disableNav=YES&spm=farm.newfarm.friendlistshare", "com.taobao.taobao"),
    ShortcutPreset(R.string.shortcut_preset_aliyundrive_checkin, "smartdrive://webview?source_type=scheme&url=https://pages.aliyundrive.com/mobile-page/web/dailycheck.html?disableNav=YES", "com.alicloud.databox"),
    ShortcutPreset(R.string.shortcut_preset_alipay_scan, "alipayqr://platformapi/startapp?saId=10000007", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_payment, "alipayqr://platformapi/startapp?appId=20000056", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_alipay_transit, "alipayqr://platformapi/startapp?appId=200011235", "com.eg.android.AlipayGphone"),
    ShortcutPreset(R.string.shortcut_preset_fanqie_drama, "dragon1967://main?tabName=bookmall&tab_type=8", "com.dragon.read")
  )
}
