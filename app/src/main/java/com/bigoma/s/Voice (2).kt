package com.bigoma.s

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import java.util.Locale
import kotlin.math.roundToInt

// Ijwi ry'amabwiriza.
// 1) Niba hari idosiye y'ijwi muri res/raw (nka v_left.m4a), ni yo ikoreshwa.
// 2) Niba itari ho, telefone ivuga amagambo ukoresheje ijwi rya Android (TTS)
//    mu rurimi wahisemo (English, Francais, Kiswahili).
//    Kirundi nta jwi rya TTS rifite: dukoresha Kiswahili/English dusoma amagambo y'Ikirundi.
// Iyo rivuga, umuziki (wacu cangwa uwa izindi app) uramanuka kugira ngo ryumvikane.

internal object VoiceX {
    var tts: TextToSpeech? = null
    var ready = false
    var lang = ""
    var warnedFor = ""
    var pending: String? = null
    var appCtx: Context? = null
    var nearIdx = -1
    var farAt = 0L
    var focusReq: AudioFocusRequest? = null
    val h = Handler(Looper.getMainLooper())
    val endDuck = Runnable { duckEnd() }
}

private fun duckStart(ctx: Context) {
    try {
        VoiceX.appCtx = ctx.applicationContext
        musicDuck(true)
        val am = ctx.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= 26) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val r = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .build()
            VoiceX.focusReq = r
            am.requestAudioFocus(r)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        }
        VoiceX.h.removeCallbacks(VoiceX.endDuck)
        VoiceX.h.postDelayed(VoiceX.endDuck, 15000L)
    } catch (ex: Exception) {
        // nta kintu
    }
}

internal fun duckEnd() {
    try {
        VoiceX.h.removeCallbacks(VoiceX.endDuck)
        musicDuck(false)
        val ctx = VoiceX.appCtx ?: return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= 26) {
            val r = VoiceX.focusReq
            if (r != null) am.abandonAudioFocusRequest(r)
            VoiceX.focusReq = null
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
    } catch (ex: Exception) {
        // nta kintu
    }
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
                    VoiceX.tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}

                        override fun onDone(utteranceId: String?) {
                            VoiceX.h.post { duckEnd() }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            VoiceX.h.post { duckEnd() }
                        }
                    })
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
        duckStart(this)
        VoiceX.tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bigoma_nav")
    } catch (ex: Exception) {
        duckEnd()
    }
}

internal fun voiceShutdown() {
    try {
        VoiceX.tts?.stop()
        VoiceX.tts?.shutdown()
    } catch (ex: Exception) {
        // nta kintu
    }
    duckEnd()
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
                    duckEnd()
                }
                NavX.player = mp
                duckStart(this)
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

// Tuvuga kabiri kuri buri ntambwe y'ihindukira:
//  1) kare, hakurikijwe umuvuduko (urugero "Mu metero 250, hindukira ibubamfu")
//  2) hafi cane, tutavuze intera ("Hindukira ibubamfu")
internal fun MainActivity.announceStep(st: NavStep, dNext: Double) {
    val l = bestLocation()
    val sp = if (l != null && l.hasSpeed()) l.speed.toDouble() else -1.0
    val minD: Double
    val maxD: Double
    val defSp: Double
    val nearD: Double
    when (mode) {
        Mode.WALK -> { minD = 30.0; maxD = 60.0; defSp = 1.4; nearD = 15.0 }
        Mode.BIKE -> { minD = 60.0; maxD = 120.0; defSp = 5.0; nearD = 25.0 }
        else -> { minD = 100.0; maxD = 350.0; defSp = 14.0; nearD = 40.0 }
    }
    val speed = if (sp >= 0.0) sp else defSp
    val trig = (speed * 12.0).coerceIn(minD, maxD)
    val now = System.currentTimeMillis()

    if (nextIdx != NavX.spokenIdx && dNext <= trig) {
        NavX.spokenIdx = nextIdx
        VoiceX.farAt = now
        VoiceX.nearIdx = if (dNext <= nearD) nextIdx else -1
        val rounded = if (dNext >= 100.0) {
            (dNext / 50.0).roundToInt() * 50
        } else {
            (dNext / 10.0).roundToInt() * 10
        }
        speak(stepClip(st), rounded)
        return
    }

    val clip = stepClip(st)
    val isTurn = st.type != "arrive" && clip != "v_straight"
    if (isTurn && NavX.spokenIdx == nextIdx && VoiceX.nearIdx != nextIdx &&
        dNext <= nearD && now - VoiceX.farAt > 4000L
    ) {
        VoiceX.nearIdx = nextIdx
        speak(clip, 0)
    }
}
