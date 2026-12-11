package com.braiso_22.cajondesastre.music

value class TrackId(val value: Int)

/**
 * Una pista: un sonido, como mucho una toma (regrabar la sustituye, decisión 5) y sus notas.
 * Volumen, mute y solo no son dominio: son cosa de la UI (decisión 14).
 */
data class Track(
    val id: TrackId,
    val name: String,
    val instrument: GmProgram,
    val take: Take? = null,
    val notes: List<Note> = emptyList(),
) {
    init {
        require(notes.map { it.id }.toSet().size == notes.size) { "Notes of track ${id.value} must have unique ids" }
    }

    fun note(id: NoteId): Note = notes.firstOrNull { it.id == id } ?: error("Note ${id.value} is not in track ${this.id.value}")

    internal fun updateNote(id: NoteId, change: (Note) -> Note): Track {
        val target = note(id)
        return copy(notes = notes.map { if (it.id == id) change(target) else it })
    }
}
