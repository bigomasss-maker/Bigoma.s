package com.bigoma.s

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

// Ijwi ry'amabwiriza.
// 1) Niba hari idosiye y'ijwi muri res/raw (nka v_left.m4a), ni yo ikoreshwa.
// 2) Niba itari ho, telefone ivuga amagambo ukoresheje ijwi rya Android (TTS)
//    mu rurimi wahisemo (English, Français, Kiswahili).
//    Kirundi nta jwi rya TTS rifite: dukoresha Kiswahili/English dusoma amagambo y'Ikirundi.

internal object VoiceX {
    var tts: TextToSpeech? = null
    var ready = false
    var lang = ""
    var warnedFor = ""
    var pending: String? = null
}

private fun candidates(code: String): List<Locale> {
    return when (code) {
        "en" -> listOf(Locale.US, Locale.UK)
        "fr" -> listOf(Locale.FRANCE, Locale.FRENCH)
        "sw" -> listOf(Locale("sw", "KE"), Locale("sw"), Locale("sw", "TZ"))
        else -> listOf(Locale("rn"), Locale("sw", "KE"), Locale("sw"), Locale.US)
    }
}

private fun MainActivity.applyTtsLanguage(): Boolean {
    val t = VoiceX.tts ?: return false
    for (loc in candidates(LangX.code)) {
        val r = try {
            t.setLanguage(loc)
        } catch (ex: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }
        if (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED) {
            VoiceX.lang = LangX.code
            return true
        }
    }
    if (VoiceX.warnedFor != LangX.code) {
        VoiceX.warnedFor = LangX.code
        Toast.makeText(this, tr("tts_missing"), Toast.LENGTH_LONG).show()
    }
    return false
}

private fun MainActivity.speakTts(text: String) {
    if (VoiceX.tts == null) {
        VoiceX.pending = text
        VoiceX.tts = TextToSpeech(applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                try {
                    VoiceX.tts?.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                } catch (ex: Exception) {
                    // nta kintu
                }
                VoiceX.ready = true
                val p = VoiceX.pending
                VoiceX.pending = null
                if (p != null) speakTts(p)
            }
        }
        return
    }
    if (!VoiceX.ready) {
        VoiceX.pending = text
        return
    }
    if (VoiceX.lang != LangX.code) {
        if (!applyTtsLanguage()) return
    }
    try {
        VoiceX.tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bigoma_nav")
    } catch (ex: Exception) {
        // nta kintu
    }
}

internal fun voiceShutdown() {
    try {
        VoiceX.tts?.stop()
        VoiceX.tts?.shutdown()
    } catch (ex: Exception) {
        // nta kintu
    }
    VoiceX.tts = null
    VoiceX.ready = false
    VoiceX.lang = ""
    VoiceX.pending = null
}

private fun lcFirst(s: String): String {
    if (s.isEmpty()) return s
    return s.substring(0, 1).lowercase() + s.substring(1)
}

// name: nka "v_left". dist: intera mu metero (0 = nta ntera ivugwa)
internal fun MainActivity.speak(name: String, dist: Int = 0) {
    if (!NavX.soundOn) return

    // 1) Idosiye y'ijwi muri res/raw, niba iriho
    val id = resources.getIdentifier(name, "raw", packageName)
    if (id != 0) {
        try {
            NavX.player?.release()
            NavX.player = null
            val mp = MediaPlayer.create(this, id)
            if (mp != null) {
                mp.setOnCompletionListener { p ->
                    p.release()
                    if (NavX.player === p) NavX.player = null
                }
                NavX.player = mp
                mp.start()
                return
            }
        } catch (ex: Exception) {
            // tugerageza TTS
        }
    }

    // 2) Ijwi rya telefone (TTS)
    val phrase = tr(name)
    if (phrase == name) return
    val text = if (dist >= 30 && name != "v_depart" && name != "v_arrive" && name != "v_reroute") {
        tr("v_in").replace("{d}", dist.toString()) + lcFirst(phrase)
    } else {
        phrase
    }
    speakTts(text)
}

// Izina ry'ijwi ry'ihindukira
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
        val rounded = ((dNext / 10.0).toInt()) * 10
        speak(stepClip(st), rounded)
    }
}
