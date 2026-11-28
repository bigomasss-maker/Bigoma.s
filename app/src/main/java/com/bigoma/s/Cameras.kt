package com.bigoma.s

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.Gravity
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import java.io.IOException
import java.util.Locale

// Live Cameras: amakamera ya rubanda yo kw'isi (Windy Webcams). OFF = nta data ikoreshwa.

private fun MainActivity.camPrefs() = getSharedPreferences("cams", Context.MODE_PRIVATE)

internal fun MainActivity.openCameras() {
    val box = LinearLayout(this)
    box.orientation = LinearLayout.VERTICAL
    box.setPadding(dp(22), dp(10), dp(22), dp(4))

    val row = LinearLayout(this)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    val tt = TextView(this)
    tt.text = "Erekana amakamera ku ikarita"
    tt.textSize = 16f
    tt.setTextColor(Color.parseColor("#202124"))
    tt.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    val sw = SwitchCompat(this)
    sw.isChecked = MoreX.camsOn
    row.addView(tt)
    row.addView(sw)
    box.addView(row)

    val info = TextView(this)
    info.text = "ON: urabona amakamera ku ikarita, ukande kamwe ukabona ishusho. " +
        "Itwara data nyinshi.\n\nOFF: ikarita isanzwe, itwara data nke cane."
    info.textSize = 13f
    info.setTextColor(Color.parseColor("#5F6368"))
    info.setPadding(0, dp(12), 0, dp(8))
    box.addView(info)

    val keyView = TextView(this)
    val hasKey = (camPrefs().getString("key", "") ?: "").isNotEmpty()
    keyView.text = if (hasKey) "Urufunguzo rwa Windy: rwashizweho (kanda ngo uruhindure)" else "Urufunguzo rwa Windy: nta rwashizweho (kanda ngo urushireho)"
    keyView.textSize = 13f
    keyView.setTextColor(Color.parseColor("#1A73E8"))
    keyView.setPadding(0, dp(6), 0, dp(6))
    keyView.setOnClickListener { askCamKey(null) }
    box.addView(keyView)

    sw.setOnCheckedChangeListener { _, checked ->
        if (checked && (camPrefs().getString("key", "") ?: "").isEmpty()) {
            sw.isChecked = false
            askCamKey { camsApply(true); sw.isChecked = true }
        } else {
            camsApply(checked)
        }
    }

    AlertDialog.Builder(this)
        .setTitle("Live Cameras")
        .setView(box)
        .setPositiveButton("Funga", null)
        .show()
}

private fun MainActivity.askCamKey(after: (() -> Unit)?) {
    val input = EditText(this)
    input.hint = "Urufunguzo rwa Windy (API key)"
    input.setText(camPrefs().getString("key", ""))
    AlertDialog.Builder(this)
        .setTitle("Urufunguzo rwa Windy")
        .setMessage("Rufate ku api.windy.com/webcams (ubuntu), hanyuma urwandike hano.")
        .setView(input)
        .setPositiveButton("Bika") { _, _ ->
            camPrefs().edit().putString("key", input.text.toString().trim()).apply()
            if (after != null && input.text.toString().trim().isNotEmpty()) after()
        }
        .setNegativeButton("Hagarika", null)
        .show()
}

internal fun MainActivity.camsApply(on: Boolean) {
    MoreX.camsOn = on
    val style = map?.style
    if (style == null) {
        Toast.makeText(this, "Ikarita ntiraboneka.", Toast.LENGTH_SHORT).show()
        return
    }
    ensureCamLayers()
    style.getLayer("cam-layer")?.setProperties(
        PropertyFactory.visibility(if (on) Property.VISIBLE else Property.NONE)
    )
    if (on) {
        MoreX.lastLat = 999.0
        fetchCams(true)
    } else {
        setGeo("cam-src", EMPTY_FC)
    }
}

private fun MainActivity.ensureCamLayers() {
    val m = map ?: return
    val style = m.style ?: return
    if (style.getSource("cam-src") == null) {
        style.addSource(GeoJsonSource("cam-src", EMPTY_FC))
        val l = CircleLayer("cam-layer", "cam-src")
        l.setProperties(
            PropertyFactory.circleRadius(9f),
            PropertyFactory.circleColor("#1A73E8"),
            PropertyFactory.circleStrokeColor("#FFFFFF"),
            PropertyFactory.circleStrokeWidth(3f)
        )
        style.addLayer(l)
    }
    if (!MoreX.clickSet) {
        MoreX.clickSet = true
        m.addOnMapClickListener { p ->
            if (!MoreX.camsOn) return@addOnMapClickListener false
            val pt = m.projection.toScreenLocation(p)
            val fs = m.queryRenderedFeatures(pt, "cam-layer")
            if (fs.isEmpty()) {
                false
            } else {
                val f = fs[0]
                showCam(f.getStringProperty("title") ?: "Kamera", f.getStringProperty("preview") ?: "")
                true
            }
        }
        m.addOnCameraIdleListener {
            if (MoreX.camsOn) fetchCams(false)
        }
    }
}

internal fun MainActivity.fetchCams(force: Boolean) {
    val key = camPrefs().getString("key", "") ?: ""
    if (key.isEmpty()) return
    val m = map ?: return
    val c = m.cameraPosition.target ?: return
    val now = System.currentTimeMillis()
    if (!force) {
        if (now - MoreX.lastFetch < 3000) return
        if (MoreX.lastLat < 900.0) {
            val moved = c.distanceTo(LatLng(MoreX.lastLat, MoreX.lastLon))
            if (moved < 40000.0) return
        }
    }
    MoreX.lastFetch = now
    MoreX.lastLat = c.latitude
    MoreX.lastLon = c.longitude
    val url = String.format(
        Locale.US,
        "https://api.windy.com/webcams/api/v3/webcams?nearby=%.4f,%.4f,250&limit=50&include=location,images",
        c.latitude, c.longitude
    )
    val req = Request.Builder().url(url).header("x-windy-api-key", key).build()
    http.newCall(req).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            runOnUiThread { show("Amakamera ntiyaboneka (internet?).") }
        }

        override fun onResponse(call: Call, response: Response) {
            response.use { r ->
                val body = r.body?.string() ?: ""
                if (!r.isSuccessful) {
                    runOnUiThread {
                        show(
                            if (r.code == 401 || r.code == 403) "Urufunguzo rwa Windy ntirukora."
                            else "Amakamera ntiyaboneka (${r.code})."
                        )
                    }
                    return
                }
                try {
                    val arr = JSONObject(body).optJSONArray("webcams") ?: JSONArray()
                    val feats = JSONArray()
                    for (i in 0 until arr.length()) {
                        val w = arr.getJSONObject(i)
                        val loc = w.optJSONObject("location") ?: continue
                        val preview = w.optJSONObject("images")
                            ?.optJSONObject("current")?.optString("preview", "") ?: ""
                        val geom = JSONObject()
                        geom.put("type", "Point")
                        geom.put("coordinates", JSONArray().put(loc.optDouble("longitude")).put(loc.optDouble("latitude")))
                        val props = JSONObject()
                        props.put("title", w.optString("title", "Kamera"))
                        props.put("preview", preview)
                        val f = JSONObject()
                        f.put("type", "Feature")
                        f.put("geometry", geom)
                        f.put("properties", props)
                        feats.put(f)
                    }
                    val fc = JSONObject()
                    fc.put("type", "FeatureCollection")
                    fc.put("features", feats)
                    val out = fc.toString()
                    runOnUiThread { if (MoreX.camsOn) setGeo("cam-src", out) }
                } catch (ex: Exception) {
                    runOnUiThread { show("Amakamera ntiyasomwe neza.") }
                }
            }
        }
    })
}

private fun MainActivity.showCam(title: String, url: String) {
    val box = LinearLayout(this)
    box.orientation = LinearLayout.VERTICAL
    box.setPadding(dp(16), dp(8), dp(16), dp(4))
    val iv = ImageView(this)
    iv.adjustViewBounds = true
    iv.scaleType = ImageView.ScaleType.FIT_CENTER
    box.addView(iv, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(220)))
    val st = TextView(this)
    st.text = if (url.isEmpty()) "Nta shusho iraboneka." else "Gukuramo ishusho..."
    st.textSize = 12f
    st.setTextColor(Color.parseColor("#5F6368"))
    st.setPadding(0, dp(6), 0, 0)
    box.addView(st)

    AlertDialog.Builder(this)
        .setTitle(title)
        .setView(box)
        .setPositiveButton("Funga", null)
        .show()

    if (url.isEmpty()) return
    http.newCall(Request.Builder().url(url).build()).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            runOnUiThread { st.text = "Ishusho ntiyakuwe." }
        }

        override fun onResponse(call: Call, response: Response) {
            response.use { r ->
                val bmp = try {
                    BitmapFactory.decodeStream(r.body?.byteStream())
                } catch (ex: Exception) {
                    null
                }
                runOnUiThread {
                    if (bmp != null) {
                        iv.setImageBitmap(bmp)
                        st.text = "Ishusho: Windy.com"
                    } else {
                        st.text = "Ishusho ntiyakuwe."
                    }
                }
            }
        }
    })
}
