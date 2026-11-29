
package com.bigoma.maps

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Bundle
import java.util.Locale

class BigomaVoice(context: Context) {

    private val prefs = context.getSharedPreferences(
        "bigoma_voice_settings",
        Context.MODE_PRIVATE
    )

    private var tts: TextToSpeech? = null
    private var ready = false
    private var kirundiAvailable = false

    val voiceGender = "male"
    val language = "rn-BI"

    var speed: Float
        get() = prefs.getFloat("speed", 1.5f)
        set(value) {
            prefs.edit().putFloat(
                "speed",
                value.coerceIn(0.7f, 2.0f)
            ).apply()
            if (ready) tts?.setSpeechRate(speed)
        }

    var volume: Float
        get() = prefs.getFloat("volume", 0.68f)
        set(value) {
            prefs.edit().putFloat(
                "volume",
                value.coerceIn(0f, 1f)
            ).apply()
        }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->

            if (status == TextToSpeech.SUCCESS) {

                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(
                            AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE
                        )
                        .setContentType(
                            AudioAttributes.CONTENT_TYPE_SPEECH
                        )
                        .build()
                )

                val result = tts?.setLanguage(
                    Locale("rn", "BI")
                ) ?: TextToSpeech.LANG_NOT_SUPPORTED

                kirundiAvailable = result >=
                    TextToSpeech.LANG_AVAILABLE

                if (kirundiAvailable) {
                    tts?.setSpeechRate(speed)
                    tts?.setPitch(1.0f)
                    ready = true
                }
            }
        }
    }

    fun speak(message: String) {
        if (!ready || !kirundiAvailable) return

        val parameters = Bundle().apply {
            putFloat(
                TextToSpeech.Engine.KEY_PARAM_VOLUME,
                volume
            )
        }

        tts?.speak(
            message,
            TextToSpeech.QUEUE_ADD,
            parameters,
            "BIGOMA_NAVIGATION"
        )
    }

    fun stop() {
        tts?.stop()
    }

    fun isReady(): Boolean {
        return ready
    }

    fun supportsKirundi(): Boolean {
        return kirundiAvailable
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
