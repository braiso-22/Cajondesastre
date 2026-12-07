package com.braiso_22.cajondesastre.game

/** Quién recibe un efecto. Lista vacía = no hay nadie. */
fun interface Target {
    fun resolve(turn: Turn): List<EntityId>
}

data object Self : Target {
    override fun resolve(turn: Turn): List<EntityId> =
        listOf(turn.actor).filter(turn.floor::isAlive)
}

data class Adjacent(val direction: Direction) : Target {
    override fun resolve(turn: Turn): List<EntityId> {
        val from = turn.floor.positionOf(turn.actor) ?: return emptyList()
        val neighbor = turn.floor.neighborOf(from, direction) ?: return emptyList()
        return listOfNotNull(turn.floor.crawlerAt(neighbor)?.id)
    }
}
