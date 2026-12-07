package com.braiso_22.cajondesastre.game

/**
 * Una casilla de la rejilla global. No conoce el tamaño del floor:
 * si una posición existe en un nivel lo decide el [Floor] que la usa.
 */
value class Position(val x: Int, val y: Int) {
    init {
        require(x >= 0 && y >= 0) { "Position must not be negative: ($x, $y)" }
    }

    /** La coordenada vecina en [direction], o null si saldría negativa. Que exista en un floor lo decide el floor. */
    fun step(direction: Direction): Position? {
        val nx = x + direction.dx
        val ny = y + direction.dy
        return if (nx >= 0 && ny >= 0) Position(nx, ny) else null
    }

    override fun toString(): String = "($x, $y)"
}
