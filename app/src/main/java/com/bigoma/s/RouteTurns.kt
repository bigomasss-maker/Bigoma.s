package com.bigoma.s

import org.maplibre.android.geometry.LatLng
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos

// OSRM rimwe na rimwe ntitubwira ihindukira rikaze (nka "hairpin" y'umuhanda uzamuka/umanuka).
// Hano turasuzuma umurongo w'inzira ubwawo, tukongeramo ntambwe ya "Hindukira ... cane"
// aho umurongo uhindukira ≥ 100° kandi nta ntambwe yari ihari.

private fun brg(a: LatLng, b: LatLng): Double {
    val dy = b.latitude - a.latitude
    val dx = (b.longitude - a.longitude) * cos(Math.toRadians(a.latitude))
    return Math.toDegrees(atan2(dx, dy))
}

private fun angDiff(a: Double, b: Double): Double {
    var d = (b - a) % 360.0
    if (d > 180.0) d -= 360.0
    if (d <= -180.0) d += 360.0
    return d
}

private class Entry(val pos: Double, val step: NavStep, val added: Boolean)

internal fun withHairpins(steps: List<NavStep>, pts: List<LatLng>): List<NavStep> {
    val n = pts.size
    if (n < 5 || steps.size < 2) return steps

    // Intera yose kuva ku ntangiriro y'inzira
    val cum = DoubleArray(n)
    for (i in 1 until n) cum[i] = cum[i - 1] + pts[i - 1].distanceTo(pts[i])
    val total = cum[n - 1]

    // Aho buri ntambwe iri ku nzira
    val pos = DoubleArray(steps.size)
    var from = 0
    for (k in steps.indices) {
        val p = LatLng(steps[k].lat, steps[k].lon)
        var best = Double.MAX_VALUE
        var bi = from
        for (i in from until n) {
            val d = pts[i].distanceTo(p)
            if (d < best) {
                best = d
                bi = i
            }
        }
        pos[k] = cum[bi]
        from = bi
    }

    // Aho umurongo uhindukira cane (idirishya rya m 20 imbere n'inyuma)
    val w = 20.0
    val candIdx = ArrayList<Int>()
    val candDelta = ArrayList<Double>()
    for (i in 1 until n - 1) {
        var a = i
        while (a > 0 && cum[i] - cum[a] < w) a--
        var b = i
        while (b < n - 1 && cum[b] - cum[i] < w) b++
        if (cum[i] - cum[a] < w * 0.6 || cum[b] - cum[i] < w * 0.6) continue
        val d = angDiff(brg(pts[a], pts[i]), brg(pts[i], pts[b]))
        if (abs(d) >= 100.0) {
            candIdx.add(i)
            candDelta.add(d)
        }
    }
    if (candIdx.isEmpty()) return steps

    // Duhuza ibiri hafi (ihindukira rimwe), dufata iryo hejuru cane
    val picked = ArrayList<Int>()
    var runBest = 0
    for (c in candIdx.indices) {
        if (c == 0) {
            runBest = 0
        } else if (cum[candIdx[c]] - cum[candIdx[c - 1]] > 40.0) {
            picked.add(runBest)
            runBest = c
        } else if (abs(candDelta[c]) > abs(candDelta[runBest])) {
            runBest = c
        }
    }
    picked.add(runBest)

    val entries = ArrayList<Entry>()
    for (k in steps.indices) entries.add(Entry(pos[k], steps[k], false))

    for (c in picked) {
        val at = cum[candIdx[c]]
        if (at < 30.0 || at > total - 30.0) continue
        var near = false
        for (k in steps.indices) {
            if (abs(pos[k] - at) < 60.0) near = true
            // Imbere mu kizunguruka (roundabout) ntitwongeramo
            val t = steps[k].type
            if ((t == "roundabout" || t == "rotary") && k + 1 < steps.size &&
                at >= pos[k] - 10.0 && at <= pos[k + 1] + 10.0
            ) near = true
        }
        if (near) continue
        val mod = if (candDelta[c] > 0) "sharp right" else "sharp left"
        val p = pts[candIdx[c]]
        entries.add(Entry(at, NavStep("turn", mod, "", p.latitude, p.longitude, 0.0), true))
    }
    if (entries.size == steps.size) return steps

    entries.sortBy { it.pos }
    val out = ArrayList<NavStep>()
    for (j in entries.indices) {
        val e = entries[j]
        val nextPos = if (j + 1 < entries.size) entries[j + 1].pos else e.pos
        val touchesAdded = e.added || (j + 1 < entries.size && entries[j + 1].added)
        val dist = if (touchesAdded) maxOf(0.0, nextPos - e.pos) else e.step.dist
        out.add(NavStep(e.step.type, e.step.modifier, e.step.name, e.step.lat, e.step.lon, dist))
    }
    return out
}
