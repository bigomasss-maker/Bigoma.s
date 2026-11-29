
package com.bigoma.maps

class BigomaVoiceController(
    private val voice: BigomaVoice
) {

    fun welcome() {
        voice.speak("Murakaza neza muri BIGOMA MAPS. Tugende!")
    }

    fun straight(distance: Int) {
        voice.speak("Bandanya ugororotse mu metero $distance.")
    }

    fun turnRight(distance: Int) {
        voice.speak(
            "Mu metero $distance, hindukira iburyo."
        )
    }

    fun turnLeft(distance: Int) {
        voice.speak(
            "Mu metero $distance, hindukira ibubamfu."
        )
    }

    fun slightLeft(distance: Int) {
        voice.speak(
            "Mu metero $distance, fata inzira yoroshe ibubamfu."
        )
    }

    fun slightRight(distance: Int) {
        voice.speak(
            "Mu metero $distance, fata inzira yoroshe iburyo."
        )
    }

    fun sharpLeft(distance: Int) {
        voice.speak(
            "Mu metero $distance, fata inzira ikaze ibubamfu."
        )
    }

    fun sharpRight(distance: Int) {
        voice.speak(
            "Mu metero $distance, fata inzira ikaze iburyo."
        )
    }

    fun roundabout(exit: Int) {
        voice.speak(
            "Injira muri rond-point, ufate inzira ya $exit."
        )
    }

    fun uTurn() {
        voice.speak("Hindukira usubire inyuma.")
    }

    fun rerouting() {
        voice.speak(
            "Inzira yahindutse. Reka turondere iyindi."
        )
    }

    fun arrived() {
        voice.speak(
            "Urashitse aho wariko uraja. Urugendo rurangiye!"
        )
    }

    fun gpsSearching() {
        voice.speak("BIGOMA iriko irarondera aho uri.")
    }

    fun gpsLost() {
        voice.speak(
            "Ntituriko turakira amakuru ya GPS."
        )
    }

    fun stop() {
        voice.stop()
    }
}
