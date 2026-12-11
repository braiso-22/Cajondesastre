package com.braiso_22.cajondesastre.music

/**
 * El sonido de una pista: un programa General MIDI, 0..127 (decisión 13). La lista corta que se ofrece la decide
 * la UI; el dominio acepta cualquiera. Se escribe tal cual al exportar a MIDI.
 */
value class GmProgram(val value: Int) {
    init {
        require(value in 0..127) { "General MIDI program must be in 0..127: $value" }
    }

    override fun toString(): String = "GM $value"

    companion object {
        val ACOUSTIC_GRAND_PIANO = GmProgram(0)
    }
}
