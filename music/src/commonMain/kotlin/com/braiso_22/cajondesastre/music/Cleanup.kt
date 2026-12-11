package com.braiso_22.cajondesastre.music

/**
 * Un paso de limpieza de las notas recién transcritas (decisión 9). La canción guarda la lista de pasos y los
 * aplica en orden (decisión 15). Añadir otra limpieza, como quitar notas cortas, es añadir otro paso.
 * Recibe la canción como contexto (tempo, compás, tonalidad), como `Turn` en game.
 */
sealed interface Cleanup {
    fun apply(notes: List<Note>, song: Song): List<Note>
}

/**
 * Lleva el principio y el final de cada nota al múltiplo más cercano de [grid]. Una nota que se quedaría sin
 * duración dura una casilla de la rejilla.
 */
data class Quantize(val grid: Ticks) : Cleanup {
    init {
        require(grid > Ticks.ZERO) { "The grid must be at least one tick" }
    }

    override fun apply(notes: List<Note>, song: Song): List<Note> =
        notes.map { note ->
            val start = note.start.roundedTo(grid)
            val end = note.end.roundedTo(grid)
            note.copy(start = start, duration = if (end > start) end - start else grid)
        }
}

/** Mueve las notas que no están en la escala de la tonalidad a la nota de la escala más cercana. */
data object SnapToKey : Cleanup {
    override fun apply(notes: List<Note>, song: Song): List<Note> =
        notes.map { it.copy(pitch = song.key.nearestInScale(it.pitch)) }
}
