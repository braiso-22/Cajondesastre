package com.braiso_22.cajondesastre.music

/** Identidad de una nota dentro de la canción: el piano roll mueve «la nota 7» aunque cambie todo lo demás (decisión 8). */
value class NoteId(val value: Int)

/**
 * Una nota de una pista, en la rejilla. Empieza en 0 o después y dura algo (decisión 11).
 * Puede solaparse con otras: no se fuerza una sola voz.
 */
data class Note(val id: NoteId, val pitch: Pitch, val start: Ticks, val duration: Ticks) {
    init {
        require(duration > Ticks.ZERO) { "A note must last at least one tick" }
    }

    val end: Ticks get() = start + duration
}
