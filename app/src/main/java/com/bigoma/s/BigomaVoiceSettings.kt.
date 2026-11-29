
package com.bigoma.s

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.bigoma.maps.BigomaVoice

class BigomaVoiceSettings(
    private val context: Context,
    private val voice: BigomaVoice
) {

    fun open() {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }

        val speedLabel = TextView(context)
        val speedBar = SeekBar(context).apply {
            max = 130
            progress = ((voice.speed - 0.7f) * 100).toInt()
        }

        val volumeLabel = TextView(context)
        val volumeBar = SeekBar(context).apply {
            max = 100
            progress = (voice.volume * 100).toInt()
        }

        fun updateLabels() {
            val speed = 0.7f + speedBar.progress / 100f
            speedLabel.text = "Speed: %.1fx".format(speed)
            volumeLabel.text = "Volume: ${volumeBar.progress}%"
        }

        speedBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    value: Int,
                    fromUser: Boolean
                ) {
                    voice.speed = 0.7f + value / 100f
                    updateLabels()
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            }
        )

        volumeBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    value: Int,
                    fromUser: Boolean
                ) {
                    voice.volume = value / 100f
                    updateLabels()
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            }
        )

        layout.addView(speedLabel)
        layout.addView(speedBar)
        layout.addView(volumeLabel)
        layout.addView(volumeBar)

        updateLabels()

        AlertDialog.Builder(context)
            .setTitle("BIGOMA VOICE SETTINGS")
            .setView(layout)
            .setNeutralButton("TEST VOICE") { _, _ ->
                voice.speak(
                    "Murakaza neza muri BIGOMA MAPS. Tugende!"
                )
            }
            .setPositiveButton("SAVE", null)
            .setNegativeButton("CLOSE", null)
            .show()
    }
}
