package com.bigoma.s

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.InputMethodManager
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
    var camsOn = false
    var clickSet = false
    var lastLat = 999.0
    var lastLon = 999.0
    var lastFetch = 0L
}

internal fun MainActivity.buildMoreUi() {
    if (MoreX.bar != null) return
    val root = mapView.parent as FrameLayout

    // Amabuto y'iburyo turayazamura kugira ngo atwikirwa n'akabari
    val side = findViewById<View>(R.id.btnSatellite).parent as View
    val lpSide = side.layoutParams as FrameLayout.LayoutParams
    lpSide.bottomMargin = dp(100)
    side.layoutParams = lpSide

    // Akabari
    val bar = LinearLayout(this)
    bar.orientation = LinearLayout.HORIZONTAL
    bar.background = roundBg("#FFFFFF", 28)
    bar.elevation = dp(10).toFloat()
    bar.setPadding(dp(6), dp(6), dp(6), dp(6))
    bar.addView(barItem("Explore", android.R.drawable.ic_menu_search) {
        etSearch.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT)
    })
    bar.addView(barItem("Directions", android.R.drawable.ic_menu_directions) {
        if (destination == null) {
            Toast.makeText(
                this,
                "Shakisha ahantu, cangwa ukande igihe kirekire ku ikarita ugire aho ugiye.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            startRoute()
        }
    })
    bar.addView(barItem("More", android.R.drawable.ic_menu_more) { openMore() })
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
    tx.text = "Live Cameras  ›"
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

    // Mu gihe cyo kuyobora, akabari n'akabuto birihishwa
    val watcher = object : Runnable {
        override fun run() {
            val v = if (navActive) View.GONE else View.VISIBLE
            bar.visibility = v
            chip.visibility = v
            ui.postDelayed(this, 500)
        }
    }
    ui.post(watcher)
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
    t.text = label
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

    val camSub = if (MoreX.camsOn) "ON (itwara data nyinshi)" else "OFF"
    box.addView(moreRow("Live Cameras", camSub, android.R.drawable.ic_menu_camera) {
        dlg.dismiss(); openCameras()
    })
    box.addView(moreRow("Saved Places", "Ahantu wabitse", android.R.drawable.ic_menu_myplaces) {
        dlg.dismiss(); openSaved()
    })
    box.addView(moreRow("Map Layers", "Ikarita isanzwe cangwa Satellite", android.R.drawable.ic_menu_mapmode) {
        dlg.dismiss(); openLayers()
    })
    box.addView(moreRow("Offline Maps", "Kuramo agace / uduce twakuwe", android.R.drawable.ic_menu_save) {
        dlg.dismiss(); openOffline()
    })
    box.addView(moreRow("Settings", "Konti, ijwi, uburyo busanzwe", android.R.drawable.ic_menu_preferences) {
        dlg.dismiss(); openSettings()
    })
    box.addView(moreRow("About BIGOMA", "Verisiyo n'abatanze amakuru", android.R.drawable.ic_menu_info_details) {
        dlg.dismiss(); openAbout()
    })
    box.addView(moreRow("Feedback", "Tubwire ivyo wumva", android.R.drawable.ic_menu_send) {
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
    val b = AlertDialog.Builder(this).setTitle("Saved Places")
    if (names.isEmpty()) {
        b.setMessage("Nta hantu urabika. Egera ikarita ahantu ushaka, hanyuma ukande \"Bika aha\".")
    } else {
        b.setItems(names.toTypedArray()) { _, which ->
            val o = arr.getJSONObject(which)
            goTo(Place(o.optString("name", "?"), o.optDouble("lat"), o.optDouble("lon"), null, null))
        }
        b.setNeutralButton("Siba kimwe") { _, _ ->
            AlertDialog.Builder(this)
                .setTitle("Siba ahahe?")
                .setItems(names.toTypedArray()) { _, which ->
                    val n = JSONArray()
                    for (i in 0 until arr.length()) if (i != which) n.put(arr.getJSONObject(i))
                    saveSaved(n)
                    Toast.makeText(this, "Hasibwe.", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hagarika", null)
                .show()
        }
    }
    b.setPositiveButton("Bika aha") { _, _ -> saveHere() }
    b.setNegativeButton("Funga", null)
    b.show()
}

private fun MainActivity.saveHere() {
    val c = map?.cameraPosition?.target
    if (c == null) {
        Toast.makeText(this, "Ikarita ntiraboneka.", Toast.LENGTH_SHORT).show()
        return
    }
    val input = EditText(this)
    input.hint = "Izina ry'ahantu (nk'Iwanje)"
    AlertDialog.Builder(this)
        .setTitle("Bika aha hantu")
        .setMessage("Ahantu hagati y'ikarita ubu.")
        .setView(input)
        .setPositiveButton("Bika") { _, _ ->
            val nm = input.text.toString().trim().ifEmpty { "Ahantu" }
            val arr = savedList()
            val o = JSONObject()
            o.put("name", nm)
            o.put("lat", c.latitude)
            o.put("lon", c.longitude)
            arr.put(o)
            saveSaved(arr)
            Toast.makeText(this, "Vyabitswe.", Toast.LENGTH_SHORT).show()
        }
        .setNegativeButton("Hagarika", null)
        .show()
}

// ---------- Map Layers, Offline, About, Feedback ----------

internal fun MainActivity.openLayers() {
    val items = arrayOf("Ikarita isanzwe", "Satellite (amashusho yo mu kirere)")
    AlertDialog.Builder(this)
        .setTitle("Map Layers")
        .setSingleChoiceItems(items, if (satelliteOn) 1 else 0) { d, which ->
            if ((which == 1) != satelliteOn) toggleSatellite()
            d.dismiss()
        }
        .setNegativeButton("Funga", null)
        .show()
}

internal fun MainActivity.openOffline() {
    val items = arrayOf("Kuramo agace kagaragara ubu", "Uduce twakuwe (reba / siba)")
    AlertDialog.Builder(this)
        .setTitle("Offline Maps")
        .setItems(items) { _, which ->
            if (which == 0) startDownload() else openSettings()
        }
        .setNegativeButton("Funga", null)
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
        .setTitle("About BIGOMA")
        .setMessage(
            "Bigoma Maps — verisiyo $ver\n\n" +
                "Ikarita ikoreshwa n'abantu bose, ikora offline.\n\n" +
                "Amakuru y'ikarita: © abagize OpenStreetMap (ODbL).\n" +
                "Amashusho y'ikarita: OpenFreeMap.\n" +
                "Satellite: Esri World Imagery.\n" +
                "Gushakisha ahantu: Nominatim na Photon.\n" +
                "Inzira: routing.openstreetmap.de (FOSSGIS).\n" +
                "Amakamera: Windy.com Webcams.\n" +
                "Porogaramu y'ikarita: MapLibre.\n\n" +
                "github.com/bigomasss-maker/Bigoma.s"
        )
        .setPositiveButton("Sawa", null)
        .show()
}

internal fun MainActivity.openFeedback() {
    val input = EditText(this)
    input.hint = "Andika ivyo wumva, ikosa ubona, cangwa icifuzo..."
    input.minLines = 4
    input.gravity = Gravity.TOP
    AlertDialog.Builder(this)
        .setTitle("Feedback")
        .setMessage("Uzohitamwo uburyo bwo kubitwoherereza (WhatsApp, email...).")
        .setView(input)
        .setPositiveButton("Ohereza") { _, _ ->
            val msg = input.text.toString().trim()
            if (msg.isNotEmpty()) {
                val i = Intent(Intent.ACTION_SEND)
                i.type = "text/plain"
                i.putExtra(Intent.EXTRA_SUBJECT, "Bigoma Maps - Feedback")
                i.putExtra(Intent.EXTRA_TEXT, "Bigoma Maps feedback:\n\n" + msg)
                startActivity(Intent.createChooser(i, "Ohereza ukoresheje"))
            }
        }
        .setNegativeButton("Hagarika", null)
        .show()
}
