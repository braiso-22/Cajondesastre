package com.braiso_22.cajondesastre.game

/** Terreno de una casilla. Las casillas que necesitan datos propios son data classes. */
sealed interface Tile {
    val isWalkable: Boolean

    data object Ground : Tile {
        override val isWalkable: Boolean = true
    }

    data object Wall : Tile {
        override val isWalkable: Boolean = false
    }

    /** Se cruza andando si no está cerrada con llave. Es también lo que separa las rooms (decisión 7). */
    data class Door(val locked: Boolean = false) : Tile {
        override val isWalkable: Boolean get() = !locked
    }
}
