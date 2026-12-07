package com.braiso_22.cajondesastre.game

/**
 * Dónde cae una acción: casillas, no crawlers. Qué hay en cada casilla lo decide el [Effect].
 * Lista vacía = no hay ninguna casilla válida. Si devuelve varias, el orden debe ser explícito y determinista.
 */
sealed interface Target {
    fun resolve(turn: Turn): List<Position>
}

/** La casilla del propio actor. */
data object Self : Target {
    override fun resolve(turn: Turn): List<Position> =
        listOfNotNull(turn.floor.positionOf(turn.actor))
}

/** La casilla vecina en [direction], esté ocupada o no. */
data class Adjacent(val direction: Direction) : Target {
    override fun resolve(turn: Turn): List<Position> {
        val from = turn.floor.positionOf(turn.actor) ?: return emptyList()
        return listOfNotNull(turn.floor.neighborOf(from, direction))
    }
}
