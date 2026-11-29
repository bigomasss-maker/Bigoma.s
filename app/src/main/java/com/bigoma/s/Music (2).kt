package com.bigoma.s

import android.media.MediaPlayer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

// Umuziki mu kuyobora: iyo Music ari ON kandi urugendo rwatanguye, indirimbo zicurangwa
// zikurikirana (imwe ikarangira indi ikavuga). Iyo ari OFF cangwa urugendo rurangiye, ruraceceka.
// Indirimbo ziri muri app/src/main/res/raw/ (amazina mato, nta bwoba bw'ibyuho).

private val TRACKS = listOf("kaa_nami", "shake_every_bone")
private const val MUSIC_VOLUME = 0.4f
private const val MUSIC_DUCKED = 0.1f

internal object MusicX {
    var mp: MediaPlayer? = null
    var idx = 0
    var hooked = false
    var ducked = false
}

// Ihamagarwa buri 500 ms n'akabari ka More (reba buildMoreUi)
internal fun MainActivity.musicSync() {
    val want = navActive && isMusicEnabled()
    if (want && MusicX.mp == null) {
        musicPlayNext()
    } else if (!want && MusicX.mp != null) {
        musicStop()
    }
}

internal fun MainActivity.musicHook() {
    if (MusicX.hooked) return
    MusicX.hooked = true
    lifecycle.addObserver(LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_DESTROY) {
            musicStop()
            voiceShutdown()
            navServiceStop(this)
            MusicX.hooked = false
        }
    })
}

private fun MainActivity.musicPlayNext() {
    val ids = ArrayList<Int>()
    for (n in TRACKS) {
        val id = resources.getIdentifier(n, "raw", packageName)
        if (id != 0) ids.add(id)
    }
    if (ids.isEmpty()) return
    val k = MusicX.idx % ids.size
    MusicX.idx = k + 1
    try {
        val m = MediaPlayer.create(this, ids[k]) ?: return
        val vol = if (MusicX.ducked) MUSIC_DUCKED else MUSIC_VOLUME
        m.setVolume(vol, vol)
        m.setOnCompletionListener { done ->
            try {
                done.release()
            } catch (ex: Exception) {
                // nta kintu
            }
            if (MusicX.mp === done) MusicX.mp = null
        }
        m.setOnErrorListener { bad, _, _ ->
            try {
                bad.release()
            } catch (ex: Exception) {
                // nta kintu
            }
            if (MusicX.mp === bad) MusicX.mp = null
            true
        }
        MusicX.mp = m
        m.start()
    } catch (ex: Exception) {
        MusicX.mp = null
    }
}

internal fun musicStop() {
    val m = MusicX.mp
    MusicX.mp = null
    if (m != null) {
        try {
            m.stop()
        } catch (ex: Exception) {
            // nta kintu
        }
        try {
            m.release()
        } catch (ex: Exception) {
            // nta kintu
        }
    }
}

// Iyo ijwi rya Bigoma rivuga, umuziki uramanuka (ducking), hanyuma ugaruka
internal fun musicDuck(on: Boolean) {
    MusicX.ducked = on
    val m = MusicX.mp ?: return
    try {
        val v = if (on) MUSIC_DUCKED else MUSIC_VOLUME
        m.setVolume(v, v)
    } catch (ex: Exception) {
        // nta kintu
    }
}
