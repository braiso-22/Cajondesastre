package com.braiso_22.cajondesastre.music

/** El compás, fijo para toda la canción: [beats] figuras de [beatUnit] (4 = negra, 8 = corchea). */
data class TimeSignature(val beats: Int, val beatUnit: Int) {
    init {
        require(beats > 0) { "A measure needs at least one beat: $beats" }
        require(beatUnit in setOf(1, 2, 4, 8, 16)) { "Beat unit must be 1, 2, 4, 8 or 16: $beatUnit" }
    }

    val beat: Ticks get() = Ticks.WHOLE / beatUnit

    val measure: Ticks get() = beat * beats

    override fun toString(): String = "$beats/$beatUnit"

    companion object {
        val COMMON = TimeSignature(4, 4)
    }
}

/** Negras por minuto, fijo para toda la canción. Es el puente entre los segundos de una grabación y los [Ticks]. */
value class Tempo(val bpm: Int) {
    init {
        require(bpm in RANGE) { "Tempo must be in $RANGE bpm: $bpm" }
    }

    /** Los ticks que caben en [seconds], redondeados al más cercano. */
    fun ticksIn(seconds: Double): Ticks {
        require(seconds >= 0) { "Seconds must not be negative: $seconds" }
        return Ticks(kotlin.math.round(seconds * bpm / 60 * Ticks.PER_QUARTER).toInt())
    }

    override fun toString(): String = "$bpm bpm"

    companion object {
        val RANGE = 20..300
    }
}
