package com.braiso_22.cajondesastre.music

/**
 * La altura de una nota como número MIDI (60 = Do4). No sabe si se escribe Do# o Reb: eso lo decide la tonalidad
 * al pintar la partitura (decisión 2).
 */
value class Pitch(val midi: Int) : Comparable<Pitch> {
    init {
        require(midi in RANGE) { "Pitch must be in $RANGE: $midi" }
    }

    val pitchClass: PitchClass get() = PitchClass(midi % 12)

    override fun compareTo(other: Pitch): Int = midi.compareTo(other.midi)

    override fun toString(): String = "midi $midi"

    companion object {
        val RANGE = 0..127
    }
}

/** Una de las 12 notas sin octava: 0 = Do, 1 = Do#/Reb… 11 = Si. */
value class PitchClass(val value: Int) {
    init {
        require(value in 0..11) { "Pitch class must be in 0..11: $value" }
    }

    /** Sube [semitones] dando la vuelta a la octava. */
    operator fun plus(semitones: Int): PitchClass = PitchClass(((value + semitones) % 12 + 12) % 12)

    override fun toString(): String = "pc $value"
}
