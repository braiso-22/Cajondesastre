package com.braiso_22.cajondesastre.game

/**
 * Un hecho del mundo. Los eventos son la fuente de verdad: el estado se obtiene aplicándolos en orden
 * (decisión 11). Son hechos completos: aplicarlos nunca vuelve a ejecutar reglas.
 * Es una `sealed class` para que [applyTo] sea interno: desde fuera se aplica con `floor.apply(event)`.
 */
sealed class Event {
    internal abstract fun applyTo(floor: Floor): Floor

    data class Moved(val id: EntityId, val from: Position, val to: Position) : Event() {
        override fun applyTo(floor: Floor): Floor = floor.relocate(id, from, to)
    }

    /** Un intento de moverse que no ha llegado a ninguna parte. No cambia el estado. */
    data class Blocked(val id: EntityId, val direction: Direction) : Event() {
        override fun applyTo(floor: Floor): Floor = floor
    }

    /**
     * [requested] es el daño del golpe; [dealt], la vida que se ha perdido de verdad (menor si sobrepasa la vida).
     * Aplicarlo resta [dealt] y puede dejar al crawler a 0: lo quita [Died] (decisión 10).
     */
    data class Hit(val attacker: EntityId, val target: EntityId, val requested: Int, val dealt: Int) : Event() {
        override fun applyTo(floor: Floor): Floor {
            val crawler = requireNotNull(floor.crawler(target)) { "Hit on $target, who is not on this floor" }
            return floor.replace(crawler.damaged(dealt))
        }
    }

    data class Died(val id: EntityId) : Event() {
        override fun applyTo(floor: Floor): Floor = floor.remove(id)
    }
}
