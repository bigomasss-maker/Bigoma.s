package com.bigoma.s

import android.graphics.Color
import android.media.MediaPlayer
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.location.OnCameraTrackingChangedListener
import org.maplibre.android.location.modes.CameraMode

// Ibintu byiyongera igihe urimo kuyobora: kugarura ikarita kuri wowe, ijwi, panel hasi

internal object NavX {
    var soundOn = true
    var spokenIdx = -1
    var player: MediaPlayer? = null
    var recenter: TextView? = null
    var sound: TextView? = null
    var side: View? = null
    var listener: OnCameraTrackingChangedListener? = null
}

internal fun MainActivity.buildExtraNavUi() {
    val root = mapView.parent as FrameLayout

    // Buto yo kugarura ikarita kuri wowe
    val rc = TextView(this)
    rc.text = "◎"
    rc.textSize = 26f
    rc.gravity = Gravity.CENTER
    rc.setTextColor(Color.parseColor("#1A73E8"))
    rc.background = roundBg("#FFFFFF", 28)
    rc.elevation = dp(8).toFloat()
    rc.visibility = View.GONE
    val lp1 = FrameLayout.LayoutParams(dp(56), dp(56), Gravity.BOTTOM or Gravity.END)
    lp1.setMargins(0, 0, dp(16), dp(150))
    root.addView(rc, lp1)
    rc.setOnClickListener { recenterNow() }
    NavX.recenter = rc

    // Buto yo kuzimya/gufungura ijwi
    val sd = TextView(this)
    sd.text = "🔊"
    sd.textSize = 22f
    sd.gravity = Gravity.CENTER
    sd.background = roundBg("#FFFFFF", 28)
    sd.elevation = dp(8).toFloat()
    sd.visibility = View.GONE
    val lp2 = FrameLayout.LayoutParams(dp(56), dp(56), Gravity.BOTTOM or Gravity.END)
    lp2.setMargins(0, 0, dp(16), dp(214))
    root.addView(sd, lp2)
    sd.setOnClickListener {
        NavX.soundOn = !NavX.soundOn
        sd.text = if (NavX.soundOn) "🔊" else "🔇"
        if (!NavX.soundOn) {
            NavX.player?.release()
            NavX.player = null
        }
    }
    NavX.sound = sd

    // Amabuto y'iburyo (Satellite, Kuramo agace, Aho ndi): turayahisha igihe turi mu kuyobora
    NavX.side = findViewById<View>(R.id.btnSatellite).parent as View

    // Iyo ukoze ku ikarita ukayiheza, butto yo kugaruka irerekanwa
    NavX.listener = object : OnCameraTrackingChangedListener {
        override fun onCameraTrackingDismissed() {
            if (navActive) NavX.recenter?.visibility = View.VISIBLE
        }

        override fun onCameraTrackingChanged(currentMode: Int) {}
    }
}

internal fun MainActivity.onNavStartExtras() {
    NavX.spokenIdx = -1
    NavX.recenter?.visibility = View.GONE
    NavX.sound?.visibility = View.VISIBLE
    NavX.side?.visibility = View.GONE
    // Panel imanuka hasi
    val lpP = navPanel.layoutParams as FrameLayout.LayoutParams
    lpP.bottomMargin = dp(12)
    navPanel.layoutParams = lpP
    try {
        val lc = map?.locationComponent
        val l = NavX.listener
        if (lc != null && l != null) {
            lc.addOnCameraTrackingChangedListener(l)
            if (mode == Mode.CAR || mode == Mode.MOTO) lc.tiltWhileTracking(45.0)
        }
    } catch (ex: Exception) {
        // nta kintu
    }
    speak("v_depart")
}

internal fun MainActivity.onNavStopExtras() {
    NavX.recenter?.visibility = View.GONE
    NavX.sound?.visibility = View.GONE
    NavX.side?.visibility = View.VISIBLE
    NavX.player?.release()
    NavX.player = null
    val lpP = navPanel.layoutParams as FrameLayout.LayoutParams
    lpP.bottomMargin = dp(150)
    navPanel.layoutParams = lpP
    try {
        val lc = map?.locationComponent
        val l = NavX.listener
        if (lc != null && l != null) {
            lc.removeOnCameraTrackingChangedListener(l)
            lc.tiltWhileTracking(0.0)
        }
        map?.animateCamera(CameraUpdateFactory.tiltTo(0.0))
    } catch (ex: Exception) {
        // nta kintu
    }
}

// Subiza ikarita kuri wowe (ukurikirwe n'ikarita)
internal fun MainActivity.recenterNow() {
    val lc = map?.locationComponent ?: return
    try {
        lc.cameraMode = CameraMode.TRACKING_GPS
        lc.zoomWhileTracking(17.0)
    } catch (ex: Exception) {
        // nta kintu
    }
    NavX.recenter?.visibility = View.GONE
}
