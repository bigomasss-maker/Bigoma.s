package com.bigoma.s

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion

// Igice ca Settings: konti, ijwi, uburyo busanzwe, ikarita yakuwe (offline), ibyerekeye

internal fun MainActivity.sPrefs() = getSharedPreferences("settings", Context.MODE_PRIVATE)

// Bikorwa igihe app itangiye: dusubiza ibyo wahisemo
// Umuziki uzosomwa n'igice ca Navigation mu nyuma
internal fun MainActivity.isMusicEnabled(): Boolean {
    return sPrefs().getBoolean("music", false)
}

internal fun MainActivity.applySettings() {
    LangX.code = sPrefs().getString("lang", "rn") ?: "rn"
    NavX.soundOn = sPrefs().getBoolean("sound", true)
    NavX.sound?.text = if (NavX.soundOn) "🔊" else "🔇"
    val saved = sPrefs().getString("mode", "CAR") ?: "CAR"
    mode = try {
        Mode.valueOf(saved)
    } catch (ex: Exception) {
        Mode.CAR
    }
    styleModes()
    applyAvatarFromName()
    buildMoreUi()
}

internal fun MainActivity.applyAvatarFromName() {
    val name = (getSharedPreferences("profile", Context.MODE_PRIVATE).getString("name", "") ?: "").trim()
    val letter = if (name.isNotEmpty()) name[0].uppercaseChar() else 'B'
    btnAccount.text = letter.toString()
}

private fun MainActivity.sHeader(text: String): TextView {
    val t = TextView(this)
    t.text = text
    t.textSize = 13f
    t.typeface = android.graphics.Typeface.DEFAULT_BOLD
    t.setTextColor(Color.parseColor("#1A73E8"))
    t.setPadding(dp(4), dp(18), dp(4), dp(2))
    return t
}

private fun MainActivity.sDivider(): View {
    val v = View(this)
    v.setBackgroundColor(Color.parseColor("#E0E0E0"))
    v.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
    return v
}

private fun MainActivity.sTexts(title: String, sub: String): LinearLayout {
    val col = LinearLayout(this)
    col.orientation = LinearLayout.VERTICAL
    val t = TextView(this)
    t.text = title
    t.textSize = 16f
    t.setTextColor(Color.parseColor("#202124"))
    val s = TextView(this)
    s.text = sub
    s.textSize = 13f
    s.setTextColor(Color.parseColor("#5F6368"))
    col.addView(t)
    col.addView(s)
    return col
}

private fun MainActivity.sRow(title: String, sub: String, onClick: (() -> Unit)?): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.VERTICAL
    row.setPadding(dp(4), dp(12), dp(4), dp(12))
    row.addView(sTexts(title, sub))
    if (onClick != null) row.setOnClickListener { onClick() }
    return row
}

internal fun MainActivity.openSettings() {
    val root = LinearLayout(this)
    root.orientation = LinearLayout.VERTICAL
    root.setPadding(dp(20), dp(4), dp(20), dp(8))

    var dlg: AlertDialog? = null
    fun reopen() {
        dlg?.dismiss()
        openSettings()
    }

    // ---- Konti ----
    val name = (getSharedPreferences("profile", Context.MODE_PRIVATE).getString("name", "") ?: "").trim()
    root.addView(sHeader(tr("s_account_h")))
    root.addView(sRow(tr("s_name"), if (name.isEmpty()) tr("s_name_none") else name) {
        val input = EditText(this)
        input.hint = tr("s_name")
        input.setText(name)
        AlertDialog.Builder(this)
            .setTitle(tr("s_name"))
            .setMessage(tr("s_name_msg"))
            .setView(input)
            .setPositiveButton(tr("save")) { _, _ ->
                getSharedPreferences("profile", Context.MODE_PRIVATE)
                    .edit().putString("name", input.text.toString().trim()).apply()
                applyAvatarFromName()
                reopen()
            }
            .setNegativeButton(tr("cancel"), null)
            .show()
    })
    root.addView(sDivider())

    // ---- Ururimi ----
    root.addView(sHeader(tr("s_lang_h")))
    root.addView(sRow(tr("s_lang"), LANGS[LangX.code] ?: "") {
        val codes = LANGS.keys.toList()
        val labels = LANGS.values.toTypedArray()
        var chosen = codes.indexOf(LangX.code)
        if (chosen < 0) chosen = 0
        AlertDialog.Builder(this)
            .setTitle(tr("s_lang"))
            .setSingleChoiceItems(labels, chosen) { _, which -> chosen = which }
            .setPositiveButton(tr("save")) { _, _ ->
                LangX.code = codes[chosen]
                sPrefs().edit().putString("lang", LangX.code).apply()
                refreshLang()
                reopen()
            }
            .setNegativeButton(tr("cancel"), null)
            .show()
    })
    root.addView(sDivider())

    // ---- Kuyobora ----
    root.addView(sHeader(tr("s_nav_h")))

    // Umuziki ON / OFF
    val musicRow = LinearLayout(this)
    musicRow.orientation = LinearLayout.HORIZONTAL
    musicRow.gravity = Gravity.CENTER_VERTICAL
    musicRow.setPadding(dp(4), dp(12), dp(4), dp(12))
    val musicText = sTexts(tr("s_music"), tr("s_music_sub"))
    musicText.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    val musicSwitch = SwitchCompat(this)
    musicSwitch.isChecked = isMusicEnabled()
    musicSwitch.setOnCheckedChangeListener { _, checked ->
        sPrefs().edit().putBoolean("music", checked).apply()
        Toast.makeText(this, if (checked) tr("music_on") else tr("music_off"), Toast.LENGTH_SHORT).show()
    }
    musicRow.addView(musicText)
    musicRow.addView(musicSwitch)
    root.addView(musicRow)
    root.addView(sDivider())

    val voiceRow = LinearLayout(this)
    voiceRow.orientation = LinearLayout.HORIZONTAL
    voiceRow.gravity = Gravity.CENTER_VERTICAL
    voiceRow.setPadding(dp(4), dp(12), dp(4), dp(12))
    val vt = sTexts(tr("s_voice"), tr("s_voice_sub"))
    vt.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    val sw = SwitchCompat(this)
    sw.isChecked = sPrefs().getBoolean("sound", true)
    sw.setOnCheckedChangeListener { _, checked ->
        NavX.soundOn = checked
        sPrefs().edit().putBoolean("sound", checked).apply()
        NavX.sound?.text = if (checked) "🔊" else "🔇"
        if (!checked) {
            NavX.player?.release()
            NavX.player = null
        }
    }
    voiceRow.addView(vt)
    voiceRow.addView(sw)
    root.addView(voiceRow)
    root.addView(sDivider())

    root.addView(sRow(tr("s_voice_test"), tr("s_voice_test_sub")) {
        val id = resources.getIdentifier("v_left", "raw", packageName)
        if (id == 0) {
            Toast.makeText(this, tr("s_voice_none"), Toast.LENGTH_LONG).show()
        } else {
            val old = NavX.soundOn
            NavX.soundOn = true
            speak("v_left")
            NavX.soundOn = old
        }
    })
    root.addView(sDivider())

    root.addView(sRow(tr("s_mode"), mode.label) {
        val modes = Mode.values()
        val labels = modes.map { it.label }.toTypedArray()
        var chosen = modes.indexOf(mode)
        AlertDialog.Builder(this)
            .setTitle(tr("s_mode"))
            .setSingleChoiceItems(labels, chosen) { _, which -> chosen = which }
            .setPositiveButton(tr("save")) { _, _ ->
                mode = modes[chosen]
                sPrefs().edit().putString("mode", mode.name).apply()
                styleModes()
                reopen()
            }
            .setNegativeButton(tr("cancel"), null)
            .show()
    })
    root.addView(sDivider())

    // ---- Ikarita yakuwe (offline) ----
    root.addView(sHeader(tr("s_off_h")))
    val offRow = sRow(tr("s_off_regions"), tr("s_reading"), null)
    root.addView(offRow)
    val offSub = (offRow.getChildAt(0) as LinearLayout).getChildAt(1) as TextView
    val delRow = sRow(tr("s_off_del"), tr("s_off_del_sub")) {
        AlertDialog.Builder(this)
            .setTitle(tr("s_off_del_t"))
            .setMessage(tr("s_off_del_m"))
            .setPositiveButton(tr("delete")) { _, _ ->
                OfflineManager.getInstance(this).listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
                    override fun onList(offlineRegions: Array<OfflineRegion>?) {
                        if (offlineRegions != null) {
                            for (r in offlineRegions) {
                                r.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
                                    override fun onDelete() {}
                                    override fun onError(error: String) {}
                                })
                            }
                        }
                        runOnUiThread {
                            Toast.makeText(this@openSettings, tr("s_deleted_all"), Toast.LENGTH_SHORT).show()
                            reopen()
                        }
                    }

                    override fun onError(error: String) {
                        runOnUiThread {
                            Toast.makeText(this@openSettings, tr("s_del_fail") + ": " + error, Toast.LENGTH_LONG).show()
                        }
                    }
                })
            }
            .setNegativeButton(tr("cancel"), null)
            .show()
    }
    root.addView(delRow)
    root.addView(sDivider())

    OfflineManager.getInstance(this).listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
        override fun onList(offlineRegions: Array<OfflineRegion>?) {
            val n = offlineRegions?.size ?: 0
            runOnUiThread {
                offSub.text = if (n == 0) tr("s_none") else tr("s_count") + ": " + n
            }
        }

        override fun onError(error: String) {
            runOnUiThread { offSub.text = tr("s_read_fail") }
        }
    })

    // ---- Ibyerekeye ----
    var ver = ""
    try {
        ver = packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    } catch (ex: Exception) {
        ver = ""
    }
    root.addView(sHeader(tr("s_about_h")))
    root.addView(sRow("Bigoma Maps", tr("s_about_sub").replace("{v}", ver)) {
        openAbout()
    })

    val scroll = ScrollView(this)
    scroll.addView(root)
    dlg = AlertDialog.Builder(this)
        .setTitle(tr("settings"))
        .setView(scroll)
        .setPositiveButton(tr("close"), null)
        .create()
    dlg?.show()
}
