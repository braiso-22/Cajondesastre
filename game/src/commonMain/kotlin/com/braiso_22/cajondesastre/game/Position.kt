package com.braiso_22.cajondesastre.game

/**
 * Una casilla de la rejilla global. No conoce el tamaño del floor:
 * si una posición existe en un nivel lo decide el [Floor] que la usa.
 */
value class Position(val x: Int, val y: Int) {
    init {
        require(x >= 0 && y >= 0) { "Position must not be negative: ($x, $y)" }
    }

    override fun toString(): String = "($x, $y)"
}
