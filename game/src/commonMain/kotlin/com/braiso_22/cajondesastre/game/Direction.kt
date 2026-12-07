package com.braiso_22.cajondesastre.game

/** Rejilla de 4 direcciones. La `y` crece hacia el sur, como en la pantalla: North es `dy = -1`. */
enum class Direction(val dx: Int, val dy: Int) {
    North(0, -1),
    South(0, 1),
    East(1, 0),
    West(-1, 0),
}
