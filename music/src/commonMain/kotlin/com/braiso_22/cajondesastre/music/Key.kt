package com.braiso_22.cajondesastre.music

enum class Mode(vararg steps: Int) {
    Major(0, 2, 4, 5, 7, 9, 11),
    Minor(0, 2, 3, 5, 7, 8, 10),
    ;

    /** Los semitonos sobre la tónica que forman la escala. */
    val steps: Set<Int> = steps.toSet()
}

/** La tonalidad de la canción: tónica y modo (decisión 7). Da la escala para [SnapToKey] y la armadura para la partitura. */
data class Key(val tonic: PitchClass, val mode: Mode) {
    operator fun contains(pitchClass: PitchClass): Boolean = (pitchClass.value - tonic.value + 12) % 12 in mode.steps

    /**
     * La nota de la escala más cercana a [pitch]. En un empate, la de abajo.
     * Siempre hay una dentro del rango MIDI: en una escala nunca hay más de dos semitonos seguidos fuera.
     */
    fun nearestInScale(pitch: Pitch): Pitch =
        sequenceOf(0, -1, 1, -2, 2)
            .map { pitch.midi + it }
            .filter { it in Pitch.RANGE }
            .map(::Pitch)
            .first { it.pitchClass in this }

    companion object {
        val C_MAJOR = Key(PitchClass(0), Mode.Major)
    }
}
