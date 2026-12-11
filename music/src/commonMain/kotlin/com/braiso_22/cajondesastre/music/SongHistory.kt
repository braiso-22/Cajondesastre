package com.braiso_22.cajondesastre.music

/**
 * Capa de aplicación: deshacer y rehacer (decisión 3). Como [Song] es inmutable, basta con guardar las canciones
 * anteriores y las deshechas. También es inmutable. El dominio no sabe que existe.
 */
class SongHistory private constructor(
    private val past: List<Song>,
    val current: Song,
    private val future: List<Song>,
) {
    constructor(song: Song) : this(emptyList(), song, emptyList())

    val canUndo: Boolean get() = past.isNotEmpty()

    val canRedo: Boolean get() = future.isNotEmpty()

    /** Una edición nueva: pasa a ser la canción actual y se pierde lo que se podía rehacer. */
    fun commit(song: Song): SongHistory = SongHistory(past + current, song, emptyList())

    fun undo(): SongHistory {
        check(canUndo) { "Nothing to undo" }
        return SongHistory(past.dropLast(1), past.last(), listOf(current) + future)
    }

    fun redo(): SongHistory {
        check(canRedo) { "Nothing to redo" }
        return SongHistory(past + current, future.first(), future.drop(1))
    }
}
