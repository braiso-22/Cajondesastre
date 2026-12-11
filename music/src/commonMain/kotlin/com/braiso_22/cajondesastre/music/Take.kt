package com.braiso_22.cajondesastre.music

/**
 * Una nota tal como la detecta el transcriptor (Basic Pitch): en segundos desde que empezó la grabación,
 * sin cuantizar ni limpiar. [amplitude] va de 0 a 1.
 */
data class RawNote(val pitch: Pitch, val startSeconds: Double, val durationSeconds: Double, val amplitude: Double) {
    init {
        require(startSeconds >= 0) { "A raw note cannot start before the recording: $startSeconds" }
        require(durationSeconds > 0) { "A raw note must last something: $durationSeconds" }
        require(amplitude in 0.0..1.0) { "Amplitude must be in 0..1: $amplitude" }
    }

    val endSeconds: Double get() = startSeconds + durationSeconds
}

/** Referencia al audio grabado. El audio lo guarda la infraestructura (IndexedDB); el dominio no lo toca. */
value class AudioId(val value: String)

/**
 * Lo que se grabó en una pista: el audio y su transcripción en crudo (decisión 6). Es la fuente de la que se derivan
 * las notas, y permite volver a cuantizar. [latencySeconds] es el retraso de la grabación, que se descuenta al
 * pasar a la rejilla (decisión 10).
 */
data class Take(val audio: AudioId, val transcription: List<RawNote>, val latencySeconds: Double = 0.0) {
    init {
        require(latencySeconds >= 0) { "Latency must not be negative: $latencySeconds" }
    }

    /**
     * Las notas en la rejilla de [tempo], sin limpiar, con el retraso descontado. Las que acaban antes del cero
     * (sonaron durante el retraso) se descartan. Recibe los ids que tiene que usar, en orden.
     */
    internal fun toNotes(tempo: Tempo, ids: Iterator<NoteId>): List<Note> =
        transcription
            .filter { it.endSeconds > latencySeconds }
            .map { raw ->
                val start = tempo.ticksIn((raw.startSeconds - latencySeconds).coerceAtLeast(0.0))
                val end = tempo.ticksIn(raw.endSeconds - latencySeconds)
                val duration = if (end > start) end - start else Ticks(1)
                Note(ids.next(), raw.pitch, start, duration)
            }
}
