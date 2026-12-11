package com.braiso_22.cajondesastre.music

/**
 * Una posición o una duración en la rejilla musical, en ticks enteros: [PER_QUARTER] por negra, como en MIDI
 * (decisión 1). Nunca es negativa. Que una duración no sea cero lo exige quien la usa ([Note]).
 */
value class Ticks(val value: Int) : Comparable<Ticks> {
    init {
        require(value >= 0) { "Ticks must not be negative: $value" }
    }

    operator fun plus(other: Ticks): Ticks = Ticks(value + other.value)

    operator fun minus(other: Ticks): Ticks = Ticks(value - other.value)

    operator fun times(factor: Int): Ticks = Ticks(value * factor)

    /** División exacta: sirve para figuras como el tresillo (`QUARTER / 3`). */
    operator fun div(divisor: Int): Ticks {
        require(divisor > 0 && value % divisor == 0) { "$value ticks cannot be split exactly into $divisor" }
        return Ticks(value / divisor)
    }

    override fun compareTo(other: Ticks): Int = value.compareTo(other.value)

    /** El múltiplo de [step] más cercano. En un empate, el de después. */
    fun roundedTo(step: Ticks): Ticks {
        require(step.value > 0) { "Cannot round to a step of zero ticks" }
        return Ticks((value + step.value / 2) / step.value * step.value)
    }

    override fun toString(): String = "${value}t"

    companion object {
        const val PER_QUARTER = 480

        val ZERO = Ticks(0)
        val WHOLE = Ticks(PER_QUARTER * 4)
        val HALF = Ticks(PER_QUARTER * 2)
        val QUARTER = Ticks(PER_QUARTER)
        val EIGHTH = Ticks(PER_QUARTER / 2)
        val SIXTEENTH = Ticks(PER_QUARTER / 4)
    }
}
