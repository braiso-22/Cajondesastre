package com.braiso_22.cajondesastre.music

/**
 * El contexto raíz (decisión 4): tempo, compás y tonalidad fijos para toda la canción, los pasos de limpieza y las
 * pistas. Es inmutable: cada edición devuelve una canción nueva (decisión 12) y deshacer es volver a la anterior
 * ([SongHistory]).
 *
 * Reparte los ids de pistas y notas con un contador propio, así que un id nunca se reutiliza.
 */
class Song private constructor(
    val tempo: Tempo,
    val timeSignature: TimeSignature,
    val key: Key,
    val cleanup: List<Cleanup>,
    val tracks: List<Track>,
    private val nextId: Int,
) {
    constructor(
        tempo: Tempo = Tempo(100),
        timeSignature: TimeSignature = TimeSignature.COMMON,
        key: Key = Key.C_MAJOR,
        cleanup: List<Cleanup> = listOf(Quantize(Ticks.SIXTEENTH)),
    ) : this(tempo, timeSignature, key, cleanup, emptyList(), 0)

    fun track(id: TrackId): Track = tracks.firstOrNull { it.id == id } ?: error("Track ${id.value} is not in the song")

    // Canción

    fun withTempo(tempo: Tempo): Song = copy(tempo = tempo)

    fun withTimeSignature(timeSignature: TimeSignature): Song = copy(timeSignature = timeSignature)

    fun withKey(key: Key): Song = copy(key = key)

    fun withCleanup(cleanup: List<Cleanup>): Song = copy(cleanup = cleanup)

    // Pistas

    /** Añade una pista vacía al final. Su id es el de `tracks.last()`. */
    fun addTrack(name: String, instrument: GmProgram = GmProgram.ACOUSTIC_GRAND_PIANO): Song =
        copy(tracks = tracks + Track(TrackId(nextId), name, instrument), nextId = nextId + 1)

    fun removeTrack(id: TrackId): Song {
        track(id)
        return copy(tracks = tracks.filterNot { it.id == id })
    }

    fun renameTrack(id: TrackId, name: String): Song = updateTrack(id) { it.copy(name = name) }

    fun changeInstrument(id: TrackId, instrument: GmProgram): Song = updateTrack(id) { it.copy(instrument = instrument) }

    // Tomas

    /** Pone [take] en la pista, sustituyendo la que hubiera y sus notas, y transcribe las notas nuevas (decisión 5). */
    fun record(id: TrackId, take: Take): Song = transcribe(id, take)

    /** Vuelve a sacar las notas de la toma con el tempo y la limpieza actuales. Se pierden las ediciones (decisión 6). */
    fun requantize(id: TrackId): Song {
        val take = checkNotNull(track(id).take) { "Track ${id.value} has no take to requantize" }
        return transcribe(id, take)
    }

    private fun transcribe(id: TrackId, take: Take): Song {
        track(id)
        val ids = generateSequence(nextId) { it + 1 }.map(::NoteId).iterator()
        val raw = take.toNotes(tempo, ids)
        val notes = cleanup.fold(raw) { current, step -> step.apply(current, this) }
        return copy(nextId = nextId + raw.size).updateTrack(id) { it.copy(take = take, notes = notes) }
    }

    // Notas

    /** Añade una nota a mano. Su id es el de `track(id).notes.last()`. */
    fun addNote(id: TrackId, pitch: Pitch, start: Ticks, duration: Ticks): Song {
        val note = Note(NoteId(nextId), pitch, start, duration)
        return copy(nextId = nextId + 1).updateTrack(id) { it.copy(notes = it.notes + note) }
    }

    fun moveNote(id: TrackId, note: NoteId, start: Ticks, pitch: Pitch): Song =
        updateTrack(id) { track -> track.updateNote(note) { it.copy(start = start, pitch = pitch) } }

    fun resizeNote(id: TrackId, note: NoteId, duration: Ticks): Song =
        updateTrack(id) { track -> track.updateNote(note) { it.copy(duration = duration) } }

    fun removeNote(id: TrackId, note: NoteId): Song =
        updateTrack(id) { track ->
            track.note(note)
            track.copy(notes = track.notes.filterNot { it.id == note })
        }

    private fun updateTrack(id: TrackId, change: (Track) -> Track): Song {
        val target = track(id)
        return copy(tracks = tracks.map { if (it.id == id) change(target) else it })
    }

    private fun copy(
        tempo: Tempo = this.tempo,
        timeSignature: TimeSignature = this.timeSignature,
        key: Key = this.key,
        cleanup: List<Cleanup> = this.cleanup,
        tracks: List<Track> = this.tracks,
        nextId: Int = this.nextId,
    ): Song = Song(tempo, timeSignature, key, cleanup, tracks, nextId)
}
