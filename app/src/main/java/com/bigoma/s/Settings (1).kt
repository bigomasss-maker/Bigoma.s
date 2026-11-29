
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

internal fun MainActivity.sPrefs() =
    getSharedPreferences("settings", Context.MODE_PRIVATE)

// Umuziki uzosomwa n'igice ca Navigation mu nyuma
internal fun MainActivity.isMusicEnabled(): Boolean {
    return sPrefs().getBoolean("music", false)
}

internal fun MainActivity.applySettings() {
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
    val name = (
        getSharedPreferences("profile", Context.MODE_PRIVATE)
            .getString("name", "") ?: ""
        ).trim()

    val letter =
        if (name.isNotEmpty()) name[0].uppercaseChar() else 'B'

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
    v.layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        1
    )
    return v
}

private fun MainActivity.sTexts(
    title: String,
    sub: String
): LinearLayout {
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

private fun MainActivity.sRow(
    title: String,
    sub: String,
    onClick: (() -> Unit)?
): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.VERTICAL
    row.setPadding(dp(4), dp(12), dp(4), dp(12))
    row.addView(sTexts(title, sub))

    if (onClick != null) {
        row.setOnClickListener { onClick() }
    }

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

    // KONTI
    val name = (
        getSharedPreferences("profile", Context.MODE_PRIVATE)
            .getString("name", "") ?: ""
        ).trim()

    root.addView(sHeader("KONTI"))

    root.addView(
        sRow(
            "Izina ryawe",
            if (name.isEmpty())
                "Nta zina ryashizweho. Kanda kugira ngo ushireho."
            else name
        ) {
            val input = EditText(this)
            input.hint = "Izina ryawe"
            input.setText(name)

            AlertDialog.Builder(this)
                .setTitle("Izina ryawe")
                .setMessage("Rizigamwa muri telefone gusa.")
                .setView(input)
                .setPositiveButton("Bika") { _, _ ->
                    getSharedPreferences("profile", Context.MODE_PRIVATE)
                        .edit()
                        .putString("name", input.text.toString().trim())
                        .apply()

                    applyAvatarFromName()
                    reopen()
                }
                .setNegativeButton("Hagarika", null)
                .show()
        }
    )

    root.addView(sDivider())

    // KUYOBORA
    root.addView(sHeader("KUYOBORA"))

    // MUSIC ON / OFF
    val musicRow = LinearLayout(this)
    musicRow.orientation = LinearLayout.HORIZONTAL
    musicRow.gravity = Gravity.CENTER_VERTICAL
    musicRow.setPadding(dp(4), dp(12), dp(4), dp(12))

    val musicText = sTexts(
        "Umuziki",
        "Umuziki uzocurangwa gusa igihe utanguye urugendo."
    )

    musicText.layoutParams = LinearLayout.LayoutParams(
        0,
        LinearLayout.LayoutParams.WRAP_CONTENT,
        1f
    )

    val musicSwitch = SwitchCompat(this)
    musicSwitch.isChecked = isMusicEnabled()

    musicSwitch.setOnCheckedChangeListener { _, checked ->
        sPrefs().edit()
            .putBoolean("music", checked)
            .apply()

        Toast.makeText(
            this,
            if (checked) "Music ON" else "Music OFF",
            Toast.LENGTH_SHORT
        ).show()
    }

    musicRow.addView(musicText)
    musicRow.addView(musicSwitch)
    root.addView(musicRow)
    root.addView(sDivider())

    // IJWI RISANZWE RYA NAVIGATION
    val voiceRow = LinearLayout(this)
    voiceRow.orientation = LinearLayout.HORIZONTAL
    voiceRow.gravity = Gravity.CENTER_VERTICAL
    voiceRow.setPadding(dp(4), dp(12), dp(4), dp(12))

    val vt = sTexts(
        "Ijwi mu kuyobora",
        "Rivuga ico ugiye gukora (bisaba amajwi ya res/raw)"
    )

    vt.layoutParams = LinearLayout.LayoutParams(
        0,
        LinearLayout.LayoutParams.WRAP_CONTENT,
        1f
    )

    val sw = SwitchCompat(this)
    sw.isChecked = sPrefs().getBoolean("sound", true)

    sw.setOnCheckedChangeListener { _, checked ->
        NavX.soundOn = checked

        sPrefs().edit()
            .putBoolean("sound", checked)
            .apply()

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

    root.addView(
        sRow(
            "Gerageza ijwi",
            "Kanda wumve ijwi rya navigation."
        ) {
            val id = resources.getIdentifier(
                "v_left",
                "raw",
                packageName
            )

            if (id == 0) {
                Toast.makeText(
                    this,
                    "Nta jwi ryashizweho muri app (res/raw/v_left).",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val old = NavX.soundOn
                NavX.soundOn = true
                speak("v_left")
                NavX.soundOn = old
            }
        }
    )

    root.addView(sDivider())

    // Uburyo bwo kugenda
    root.addView(
        sRow(
            "Uburyo busanzwe bwo kugenda",
            mode.label
        ) {
            val modes = Mode.values()
            val labels = modes.map { it.label }.toTypedArray()
            var chosen = modes.indexOf(mode)

            AlertDialog.Builder(this)
                .setTitle("Uburyo busanzwe")
                .setSingleChoiceItems(labels, chosen) { _, which ->
                    chosen = which
                }
                .setPositiveButton("Bika") { _, _ ->
                    mode = modes[chosen]

                    sPrefs().edit()
                        .putString("mode", mode.name)
                        .apply()

                    styleModes()
                    reopen()
                }
                .setNegativeButton("Hagarika", null)
                .show()
        }
    )

    root.addView(sDivider())

    // OFFLINE MAPS
    root.addView(sHeader("IKARITA YAKUWE (OFFLINE)"))

    val offRow = sRow(
        "Uduce twakuwe muri telefone",
        "Gusoma...",
        null
    )

    root.addView(offRow)

    val offSub =
        (offRow.getChildAt(0) as LinearLayout)
            .getChildAt(1) as TextView

    val delRow = sRow(
        "Siba uduce twose twakuwe",
        "Bisubiza umwanya muri telefone."
    ) {
        AlertDialog.Builder(this)
            .setTitle("Gusiba uduce twose?")
            .setMessage(
                "Ikarita yakuwe yose izasibwa muri telefone."
            )
            .setPositiveButton("Siba") { _, _ ->
                OfflineManager.getInstance(this)
                    .listOfflineRegions(
                        object : OfflineManager.ListOfflineRegionsCallback {

                            override fun onList(
                                offlineRegions: Array<OfflineRegion>?
                            ) {
                                if (offlineRegions != null) {
                                    for (r in offlineRegions) {
                                        r.delete(
                                            object : OfflineRegion.OfflineRegionDeleteCallback {
                                                override fun onDelete() {}
                                                override fun onError(error: String) {}
                                            }
                                        )
                                    }
                                }

                                runOnUiThread {
                                    Toast.makeText(
                                        this@openSettings,
                                        "Byasibwe.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    reopen()
                                }
                            }

                            override fun onError(error: String) {
                                runOnUiThread {
                                    Toast.makeText(
                                        this@openSettings,
                                        "Ntibishoboye gusibwa: $error",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    )
            }
            .setNegativeButton("Hagarika", null)
            .show()
    }

    root.addView(delRow)
    root.addView(sDivider())

    OfflineManager.getInstance(this)
        .listOfflineRegions(
            object : OfflineManager.ListOfflineRegionsCallback {

                override fun onList(
                    offlineRegions: Array<OfflineRegion>?
                ) {
                    val n = offlineRegions?.size ?: 0

                    runOnUiThread {
                        offSub.text =
                            if (n == 0) "Nta gace gakuwe."
                            else "Uduce twakuwe: $n"
                    }
                }

                override fun onError(error: String) {
                    runOnUiThread {
                        offSub.text = "Ntibishoboye gusomwa."
                    }
                }
            }
        )

    // IBYEREKEYE
    var ver = ""

    try {
        ver = packageManager
            .getPackageInfo(packageName, 0)
            .versionName ?: ""
    } catch (ex: Exception) {
        ver = ""
    }

    root.addView(sHeader("IBYEREKEYE"))

    root.addView(
        sRow(
            "Bigoma Maps",
            "Verisiyo $ver. Kanda urebe amakuru y'aho ikarita ikomoka."
        ) {
            AlertDialog.Builder(this)
                .setTitle("Bigoma Maps")
                .setMessage(
                    "Ikarita ikoreshwa n'abantu bose, ikora offline.\n\n" +
                    "Amakuru y'ikarita: © abagize OpenStreetMap (ODbL).\n" +
                    "Amashusho y'ikarita: OpenFreeMap.\n" +
                    "Satellite: Esri World Imagery.\n" +
                    "Gushakisha ahantu: Nominatim na Photon.\n" +
                    "Inzira: routing.openstreetmap.de (FOSSGIS).\n" +
                    "Porogaramu y'ikarita: MapLibre.\n\n" +
                    "github.com/bigomasss-maker/Bigoma.s"
                )
                .setPositiveButton("Sawa", null)
                .show()
        }
    )

    val scroll = ScrollView(this)
    scroll.addView(root)

    dlg = AlertDialog.Builder(this)
        .setTitle("Settings")
        .setView(scroll)
        .setPositiveButton("Funga", null)
        .create()

    dlg?.show()
}
