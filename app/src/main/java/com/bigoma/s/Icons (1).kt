package com.bigoma.s

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import kotlin.math.sqrt

// Ibishushanyo by'amabwiriza (imyambi) bishushanyijwe n'app ubwayo, bitari inyuguti.

internal object IconX {
    var key = ""
}

// Izina rigaragaza ubwoko bw'ishusho (kugira ngo tutayishushanya buri segonda)
internal fun maneuverKey(st: NavStep): String {
    if (st.type == "arrive") return "arrive"
    if (st.type == "roundabout" || st.type == "rotary" || st.type == "roundabout turn") return "round"
    return when (st.modifier) {
        "left", "right", "slight left", "slight right", "sharp left", "sharp right", "uturn" -> st.modifier
        else -> "straight"
    }
}

// Ishushanya umwambi wera ku mwanya w'mucyo, mu kibanza cya 100 x 100
internal fun maneuverBitmap(key: String, px: Int): Bitmap {
    val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    c.scale(px / 100f, px / 100f)

    val line = Paint(Paint.ANTI_ALIAS_FLAG)
    line.style = Paint.Style.STROKE
    line.strokeWidth = 11f
    line.strokeCap = Paint.Cap.ROUND
    line.strokeJoin = Paint.Join.ROUND
    line.color = Color.WHITE
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    fill.style = Paint.Style.FILL
    fill.color = Color.WHITE

    val path = Path()
    var bx = 50f
    var by = 40f
    var dx = 0f
    var dy = -1f
    var head = true

    when (key) {
        "left" -> {
            path.moveTo(62f, 92f); path.lineTo(62f, 64f); path.quadTo(62f, 50f, 48f, 50f); path.lineTo(42f, 50f)
            bx = 42f; by = 50f; dx = -1f; dy = 0f
        }
        "right" -> {
            path.moveTo(38f, 92f); path.lineTo(38f, 64f); path.quadTo(38f, 50f, 52f, 50f); path.lineTo(58f, 50f)
            bx = 58f; by = 50f; dx = 1f; dy = 0f
        }
        "slight left" -> {
            path.moveTo(58f, 92f); path.lineTo(58f, 68f); path.quadTo(58f, 58f, 52f, 50f); path.lineTo(46f, 42f)
            bx = 46f; by = 42f; dx = -0.6f; dy = -0.8f
        }
        "slight right" -> {
            path.moveTo(42f, 92f); path.lineTo(42f, 68f); path.quadTo(42f, 58f, 48f, 50f); path.lineTo(54f, 42f)
            bx = 54f; by = 42f; dx = 0.6f; dy = -0.8f
        }
        "sharp left" -> {
            path.moveTo(66f, 92f); path.lineTo(66f, 32f); path.lineTo(40f, 58f)
            bx = 40f; by = 58f; dx = -0.707f; dy = 0.707f
        }
        "sharp right" -> {
            path.moveTo(34f, 92f); path.lineTo(34f, 32f); path.lineTo(60f, 58f)
            bx = 60f; by = 58f; dx = 0.707f; dy = 0.707f
        }
        "uturn" -> {
            path.moveTo(64f, 92f); path.lineTo(64f, 46f); path.quadTo(64f, 26f, 46f, 26f)
            path.quadTo(28f, 26f, 28f, 46f); path.lineTo(28f, 58f)
            bx = 28f; by = 58f; dx = 0f; dy = 1f
        }
        "round" -> {
            c.drawCircle(50f, 48f, 20f, line)
            path.moveTo(50f, 96f); path.lineTo(50f, 68f)
            c.drawPath(path, line)
            path.reset()
            path.moveTo(50f, 28f); path.lineTo(50f, 22f)
            bx = 50f; by = 22f; dx = 0f; dy = -1f
        }
        "arrive" -> {
            head = false
            path.moveTo(28f, 92f); path.lineTo(28f, 14f)
            val flag = Path()
            flag.moveTo(28f, 14f); flag.lineTo(78f, 28f); flag.lineTo(28f, 44f); flag.close()
            c.drawPath(flag, fill)
        }
        else -> {
            path.moveTo(50f, 92f); path.lineTo(50f, 40f)
            bx = 50f; by = 40f; dx = 0f; dy = -1f
        }
    }
    c.drawPath(path, line)

    if (head) {
        // Umutwe w'umwambi (mpandeshatu)
        val len = sqrt(dx * dx + dy * dy)
        val ux = dx / len
        val uy = dy / len
        val px2 = -uy
        val py2 = ux
        val tip = Path()
        tip.moveTo(bx + ux * 20f, by + uy * 20f)
        tip.lineTo(bx + px2 * 15f, by + py2 * 15f)
        tip.lineTo(bx - px2 * 15f, by - py2 * 15f)
        tip.close()
        c.drawPath(tip, fill)
    }
    return bmp
}

// Erekana ishusho + intera + ico ugiye gukora mu kabaho ko hejuru
internal fun MainActivity.showManeuver(st: NavStep, dNext: Double) {
    val key = maneuverKey(st)
    if (IconX.key != key) {
        IconX.key = key
        val d = BitmapDrawable(resources, maneuverBitmap(key, dp(56)))
        banner.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null)
        banner.compoundDrawablePadding = dp(14)
    }
    banner.text = formatDist(dNext) + "\n" + stepAction(st)
}

internal fun MainActivity.clearManeuverIcon() {
    IconX.key = ""
    banner.setCompoundDrawables(null, null, null, null)
}
