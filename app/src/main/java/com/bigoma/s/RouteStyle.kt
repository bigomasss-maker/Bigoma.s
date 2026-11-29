package com.bigoma.s

import org.maplibre.android.style.layers.PropertyFactory

// Umurongo w'inzira ugira ishusho n'ibara bitandukanye bijyanye n'uburyo bwo kugenda:
//  Amaguru = utudomo tw'umuhengeri (purple), Igare = icatsi, Ipikipiki = orange, Imodoka = ubururu.

private var styledMode: Mode? = null

internal fun MainActivity.routeStyleSync() {
    if (styledMode == mode) return
    val layer = map?.style?.getLayer("route-layer") ?: return
    when (mode) {
        Mode.WALK -> layer.setProperties(
            PropertyFactory.lineColor("#6A1B9A"),
            PropertyFactory.lineWidth(6f),
            PropertyFactory.lineDasharray(arrayOf(0.1f, 1.8f))
        )
        Mode.BIKE -> layer.setProperties(
            PropertyFactory.lineColor("#2E7D32"),
            PropertyFactory.lineWidth(6f),
            PropertyFactory.lineDasharray(arrayOf(1f, 0f))
        )
        Mode.MOTO -> layer.setProperties(
            PropertyFactory.lineColor("#EF6C00"),
            PropertyFactory.lineWidth(6f),
            PropertyFactory.lineDasharray(arrayOf(1f, 0f))
        )
        Mode.CAR -> layer.setProperties(
            PropertyFactory.lineColor("#1A73E8"),
            PropertyFactory.lineWidth(7f),
            PropertyFactory.lineDasharray(arrayOf(1f, 0f))
        )
    }
    styledMode = mode
}
