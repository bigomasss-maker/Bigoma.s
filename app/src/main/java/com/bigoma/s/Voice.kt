package com.bigoma.s

import android.media.MediaPlayer

// Ijwi: dukoresha amajwi yafashwe n'abantu (ububiko res/raw). Nta jwi rya Google.
// Niba idosiye y'ijwi itarimo, app ntivuga, ariko akabaho kerekana ico ugiye gukora.

internal fun MainActivity.speak(name: String) {
    if (!NavX.soundOn) return
    val id = resources.getIdentifier(name, "raw", packageName)
    if (id == 0) return
    try {
        NavX.player?.release()
        NavX.player = null
        val mp = MediaPlayer.create(this, id) ?: return
        mp.setOnCompletionListener { p ->
            p.release()
            if (NavX.player === p) NavX.player = null
        }
        NavX.player = mp
        mp.start()
    } catch (ex: Exception) {
        // nta kintu
    }
}

// Izina ry'idosiye y'ijwi ry'ihindukira
internal fun stepClip(st: NavStep): String {
    if (st.type == "arrive") return "v_arrive"
    if (st.type == "roundabout" || st.type == "rotary" || st.type == "roundabout turn") {
        return "v_roundabout"
    }
    return when (st.modifier) {
        "left" -> "v_left"
        "right" -> "v_right"
        "slight left" -> "v_slight_left"
        "slight right" -> "v_slight_right"
        "sharp left" -> "v_sharp_left"
        "sharp right" -> "v_sharp_right"
        "uturn" -> "v_uturn"
        else -> "v_straight"
    }
}

// Tuvuga rimwe gusa kuri buri ntambwe, tugeze ku ntera ya m 150
internal fun MainActivity.announceStep(st: NavStep, dNext: Double) {
    if (nextIdx != NavX.spokenIdx && dNext <= 150.0) {
        NavX.spokenIdx = nextIdx
        speak(stepClip(st))
    }
}
