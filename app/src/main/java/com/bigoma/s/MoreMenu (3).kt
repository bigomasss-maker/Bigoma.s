package com.bigoma.s

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.geometry.LatLng

// Akabari k'epfo (Explore / Directions / More) n'urutonde rwa "More"

internal object MoreX {
    var bar: View? = null
    var chip: View? = null
    var layers: View? = null
    var camsOn = false
    var clickSet = false
    var lastLat = 999.0
    var lastLon = 999.0
    var lastFetch = 0L
    val labels = ArrayList<Pair<TextView, String>>()
}

internal fun MainActivity.buildMoreUi() {
    if (MoreX.bar != null) return
    val root = mapView.parent as FrameLayout

    // Amabuto y'iburyo turayazamura kugira ngo atwikirwa n'akabari
    val side = findViewById<View>(R.id.btnSatellite).parent as View
    val lpSide = side.layoutParams as FrameLayout.LayoutParams
    lpSide.bottomMargin = dp(100)
    side.layoutParams = lpSide

    // Satellite na "Kuramo agace" biri muri More (Map Layers, Offline Maps): turabihisha.
    // "Aho ndi" iguma, ariko ni akabuto kazengurutse nk'ako muri Google Maps.
    findViewById<View>(R.id.btnSatellite).visibility = View.GONE
    findViewById<View>(R.id.btnDownload).visibility = View.GONE
    val loc = findViewById<Button>(R.id.btnLocate)
    loc.text = ""
    loc.background = roundBg("#FFFFFF", 28)
    loc.elevation = dp(6).toFloat()
    loc.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_mylocation, 0, 0, 0)
    loc.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#1A73E8"))
    loc.layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))

    // Akabari
    val bar = LinearLayout(this)
    bar.orientation = LinearLayout.HORIZONTAL
    bar.background = roundBg("#FFFFFF", 28)
    bar.elevation = dp(10).toFloat()
    bar.setPadding(dp(6), dp(6), dp(6), dp(6))
    bar.addView(barItem("explore", android.R.drawable.ic_menu_search) {
        etSearch.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT)
    })
    bar.addView(barItem("directions", android.R.drawable.ic_menu_directions) {
        if (destination == null) {
            Toast.makeText(
                this,
                tr("dir_toast"),
                Toast.LENGTH_LONG
            ).show()
        } else {
            startRoute()
        }
    })
    bar.addView(barItem("more", android.R.drawable.ic_menu_more) { openMore() })
    val lpBar = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT, dp(64), Gravity.BOTTOM
    )
    lpBar.setMargins(dp(12), 0, dp(12), dp(12))
    root.addView(bar, lpBar)
    MoreX.bar = bar

    // Akabuto "Live Cameras"
    val chip = LinearLayout(this)
    chip.orientation = LinearLayout.HORIZONTAL
    chip.gravity = Gravity.CENTER_VERTICAL
    chip.background = roundBg("#FFFFFF", 22)
    chip.elevation = dp(8).toFloat()
    chip.setPadding(dp(14), dp(8), dp(14), dp(8))
    val ic = ImageView(this)
    ic.setImageResource(android.R.drawable.ic_menu_camera)
    ic.setColorFilter(Color.parseColor("#1A73E8"))
    chip.addView(ic, LinearLayout.LayoutParams(dp(22), dp(22)))
    val tx = TextView(this)
    tx.text = tr("cameras") + "  ›"
    MoreX.labels.add(Pair(tx, "cameras"))
    tx.textSize = 14f
    tx.typeface = android.graphics.Typeface.DEFAULT_BOLD
    tx.setTextColor(Color.parseColor("#1A73E8"))
    tx.setPadding(dp(8), 0, 0, 0)
    chip.addView(tx)
    chip.setOnClickListener { openCameras() }
    val lpChip = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
        Gravity.BOTTOM or Gravity.START
    )
    lpChip.setMargins(dp(12), 0, 0, dp(88))
    root.addView(chip, lpChip)
    MoreX.chip = chip

    // Akabuto k'ibice by'ikarita (Map Layers), kari hejuru y'akabuto "Aho ndi"
    val layersBtn = ImageView(this)
    layersBtn.setImageResource(android.R.drawable.ic_menu_mapmode)
    layersBtn.setColorFilter(Color.parseColor("#1A73E8"))
    layersBtn.background = roundBg("#FFFFFF", 28)
    layersBtn.elevation = dp(6).toFloat()
    layersBtn.scaleType = ImageView.ScaleType.CENTER
    layersBtn.setOnClickListener { openLayers() }
    val lpLayers = FrameLayout.LayoutParams(dp(56), dp(56), Gravity.BOTTOM or Gravity.END)
    lpLayers.setMargins(0, 0, dp(16), dp(172))
    root.addView(layersBtn, lpLayers)
    MoreX.layers = layersBtn

    // Mu gihe cyo kuyobora, akabari n'akabuto birihishwa
    val watcher = object : Runnable {
        override fun run() {
            val v = if (navActive) View.GONE else View.VISIBLE
            bar.visibility = v
            chip.visibility = v
            layersBtn.visibility = v
            musicSync()
            routeStyleSync()
            navServiceSync()
            ui.postDelayed(this, 500)
        }
    }
    musicHook()
    ui.post(watcher)
    refreshLang()
}

// Iyo ururimi ruhindutse, twongera kwandika ibiri ku kabari no mu gushakisha
internal fun MainActivity.refreshLang() {
    for ((tv, k) in MoreX.labels) {
        tv.text = if (k == "cameras") tr(k) + "  ›" else tr(k)
    }
    etSearch.hint = tr("search_hint")
}

private fun MainActivity.barItem(label: String, icon: Int, onClick: () -> Unit): LinearLayout {
    val col = LinearLayout(this)
    col.orientation = LinearLayout.VERTICAL
    col.gravity = Gravity.CENTER
    col.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
    val iv = ImageView(this)
    iv.setImageResource(icon)
    iv.setColorFilter(Color.parseColor("#1A73E8"))
    col.addView(iv, LinearLayout.LayoutParams(dp(24), dp(24)))
    val t = TextView(this)
    t.text = tr(label)
    MoreX.labels.add(Pair(t, label))
    t.textSize = 12f
    t.typeface = android.graphics.Typeface.DEFAULT_BOLD
    t.setTextColor(Color.parseColor("#1A73E8"))
    t.gravity = Gravity.CENTER
    col.addView(t)
    col.setOnClickListener { onClick() }
    return col
}

private fun MainActivity.moreRow(title: String, sub: String, icon: Int, onClick: () -> Unit): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(dp(8), dp(12), dp(8), dp(12))
    val iv = ImageView(this)
    iv.setImageResource(icon)
    iv.setColorFilter(Color.parseColor("#5F6368"))
    row.addView(iv, LinearLayout.LayoutParams(dp(26), dp(26)))
    val col = LinearLayout(this)
    col.orientation = LinearLayout.VERTICAL
    col.setPadding(dp(16), 0, 0, 0)
    val t = TextView(this)
    t.text = title
    t.textSize = 16f
    t.setTextColor(Color.parseColor("#202124"))
    col.addView(t)
    if (sub.isNotEmpty()) {
        val s = TextView(this)
        s.text = sub
        s.textSize = 12f
        s.setTextColor(Color.parseColor("#5F6368"))
        col.addView(s)
    }
    row.addView(col)
    row.setOnClickListener { onClick() }
    return row
}

internal fun MainActivity.openMore() {
    val dlg = Dialog(this)
    dlg.requestWindowFeature(Window.FEATURE_NO_TITLE)
    val box = LinearLayout(this)
    box.orientation = LinearLayout.VERTICAL
    box.setPadding(dp(16), dp(16), dp(16), dp(16))

    val grab = TextView(this)
    grab.text = "BIGOMA MAPS"
    grab.textSize = 13f
    grab.typeface = android.graphics.Typeface.DEFAULT_BOLD
    grab.setTextColor(Color.parseColor("#1A73E8"))
    grab.setPadding(dp(8), 0, 0, dp(6))
    box.addView(grab)

    val camSub = if (MoreX.camsOn) tr("cam_on_sub") else tr("cam_off_sub")
    box.addView(moreRow(tr("cameras"), camSub, android.R.drawable.ic_menu_camera) {
        dlg.dismiss(); openCameras()
    })
    box.addView(moreRow(tr("saved"), tr("sub_saved"), android.R.drawable.ic_menu_myplaces) {
        dlg.dismiss(); openSaved()
    })
    box.addView(moreRow(tr("layers"), tr("sub_layers"), android.R.drawable.ic_menu_mapmode) {
        dlg.dismiss(); openLayers()
    })
    box.addView(moreRow(tr("offline"), tr("sub_offline"), android.R.drawable.ic_menu_save) {
        dlg.dismiss(); openOffline()
    })
    box.addView(moreRow(tr("settings"), tr("sub_settings"), android.R.drawable.ic_menu_preferences) {
        dlg.dismiss(); openSettings()
    })
    box.addView(moreRow(tr("about"), tr("sub_about"), android.R.drawable.ic_menu_info_details) {
        dlg.dismiss(); openAbout()
    })
    box.addView(moreRow(tr("feedback"), tr("sub_feedback"), android.R.drawable.ic_menu_send) {
        dlg.dismiss(); openFeedback()
    })

    val scroll = ScrollView(this)
    scroll.background = roundBg("#FFFFFF", 24)
    scroll.addView(box)
    dlg.setContentView(scroll)
    dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    dlg.window?.setGravity(Gravity.BOTTOM)
    dlg.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    dlg.show()
}

// ---------- Saved Places ----------

private fun MainActivity.savedList(): JSONArray {
    return try {
        JSONArray(getSharedPreferences("saved", Context.MODE_PRIVATE).getString("list", "[]"))
    } catch (ex: Exception) {
        JSONArray()
    }
}

private fun MainActivity.saveSaved(arr: JSONArray) {
    getSharedPreferences("saved", Context.MODE_PRIVATE).edit().putString("list", arr.toString()).apply()
}

internal fun MainActivity.openSaved() {
    val arr = savedList()
    val names = ArrayList<String>()
    for (i in 0 until arr.length()) names.add(arr.getJSONObject(i).optString("name", "?"))
    val b = AlertDialog.Builder(this).setTitle(tr("saved"))
    if (names.isEmpty()) {
        b.setMessage(tr("sv_empty"))
    } else {
        b.setItems(names.toTypedArray()) { _, which ->
            val o = arr.getJSONObject(which)
            goTo(Place(o.optString("name", "?"), o.optDouble("lat"), o.optDouble("lon"), null, null))
        }
        b.setNeutralButton(tr("sv_del_one")) { _, _ ->
            AlertDialog.Builder(this)
                .setTitle(tr("sv_del_title"))
                .setItems(names.toTypedArray()) { _, which ->
                    val n = JSONArray()
                    for (i in 0 until arr.length()) if (i != which) n.put(arr.getJSONObject(i))
                    saveSaved(n)
                    Toast.makeText(this, tr("sv_deleted"), Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(tr("cancel"), null)
                .show()
        }
    }
    b.setPositiveButton(tr("sv_add")) { _, _ -> saveHere() }
    b.setNegativeButton(tr("close"), null)
    b.show()
}

private fun MainActivity.saveHere() {
    val c = map?.cameraPosition?.target
    if (c == null) {
        Toast.makeText(this, tr("sv_map_nf"), Toast.LENGTH_SHORT).show()
        return
    }
    val input = EditText(this)
    input.hint = tr("sv_name_hint")
    AlertDialog.Builder(this)
        .setTitle(tr("sv_here_title"))
        .setMessage(tr("sv_here_msg"))
        .setView(input)
        .setPositiveButton(tr("save")) { _, _ ->
            val nm = input.text.toString().trim().ifEmpty { tr("sv_default") }
            val arr = savedList()
            val o = JSONObject()
            o.put("name", nm)
            o.put("lat", c.latitude)
            o.put("lon", c.longitude)
            arr.put(o)
            saveSaved(arr)
            Toast.makeText(this, tr("sv_saved"), Toast.LENGTH_SHORT).show()
        }
        .setNegativeButton(tr("cancel"), null)
        .show()
}

// ---------- Map Layers, Offline, About, Feedback ----------

internal fun MainActivity.openLayers() {
    val dlg = Dialog(this)
    dlg.requestWindowFeature(Window.FEATURE_NO_TITLE)
    val box = LinearLayout(this)
    box.orientation = LinearLayout.VERTICAL
    box.setPadding(dp(16), dp(16), dp(16), dp(16))

    val head = TextView(this)
    head.text = tr("layers")
    head.textSize = 13f
    head.typeface = android.graphics.Typeface.DEFAULT_BOLD
    head.setTextColor(Color.parseColor("#1A73E8"))
    head.setPadding(dp(8), 0, 0, dp(8))
    box.addView(head)

    // Ubwoko bw'ikarita: isanzwe / satellite
    val choices = LinearLayout(this)
    choices.orientation = LinearLayout.HORIZONTAL
    val names = arrayOf(tr("ly_plain"), tr("ly_sat"))
    for (i in 0..1) {
        val selected = (i == 1) == satelliteOn
        val tile = TextView(this)
        tile.text = names[i]
        tile.textSize = 14f
        tile.gravity = Gravity.CENTER
        tile.setPadding(dp(8), dp(22), dp(8), dp(22))
        tile.typeface = android.graphics.Typeface.DEFAULT_BOLD
        tile.setTextColor(Color.parseColor(if (selected) "#FFFFFF" else "#202124"))
        tile.background = roundBg(if (selected) "#1A73E8" else "#F1F3F4", 14)
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.setMargins(dp(4), 0, dp(4), 0)
        tile.layoutParams = lp
        tile.setOnClickListener {
            if ((i == 1) != satelliteOn) toggleSatellite()
            dlg.dismiss()
        }
        choices.addView(tile)
    }
    box.addView(choices)

    // Ibindi byari amabuto ku ikarita, ubu biri hano
    val sep = View(this)
    sep.setBackgroundColor(Color.parseColor("#E0E0E0"))
    val lpSep = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1)
    lpSep.setMargins(0, dp(14), 0, dp(6))
    box.addView(sep, lpSep)
    box.addView(moreRow(tr("of_download"), "", android.R.drawable.ic_menu_save) {
        dlg.dismiss(); startDownload()
    })
    box.addView(moreRow(tr("of_list"), "", android.R.drawable.ic_menu_manage) {
        dlg.dismiss(); openSettings()
    })

    val scroll = ScrollView(this)
    scroll.background = roundBg("#FFFFFF", 24)
    scroll.addView(box)
    dlg.setContentView(scroll)
    dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    dlg.window?.setGravity(Gravity.BOTTOM)
    dlg.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    dlg.show()
}

internal fun MainActivity.openOffline() {
    val items = arrayOf(tr("of_download"), tr("of_list"))
    AlertDialog.Builder(this)
        .setTitle(tr("offline"))
        .setItems(items) { _, which ->
            if (which == 0) startDownload() else openSettings()
        }
        .setNegativeButton(tr("close"), null)
        .show()
}

internal fun MainActivity.openAbout() {
    var ver = ""
    try {
        ver = packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    } catch (ex: Exception) {
        ver = ""
    }
    AlertDialog.Builder(this)
        .setTitle(tr("about"))
        .setMessage(tr("ab_body").replace("{v}", ver))
        .setPositiveButton(tr("ok"), null)
        .show()
}

internal fun MainActivity.openFeedback() {
    val input = EditText(this)
    input.hint = tr("fb_hint")
    input.minLines = 4
    input.gravity = Gravity.TOP
    AlertDialog.Builder(this)
        .setTitle(tr("feedback"))
        .setMessage(tr("fb_msg"))
        .setView(input)
        .setPositiveButton(tr("fb_send")) { _, _ ->
            val msg = input.text.toString().trim()
            if (msg.isNotEmpty()) {
                val i = Intent(Intent.ACTION_SEND)
                i.type = "text/plain"
                i.putExtra(Intent.EXTRA_SUBJECT, "Bigoma Maps - Feedback")
                i.putExtra(Intent.EXTRA_TEXT, "Bigoma Maps feedback:\n\n" + msg)
                startActivity(Intent.createChooser(i, tr("fb_via")))
            }
        }
        .setNegativeButton(tr("cancel"), null)
        .show()
}
