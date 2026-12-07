package com.braiso_22.cajondesastre.game

/**
 * Un hecho del mundo. Los eventos son la fuente de verdad: el estado se deriva de ellos (decisión 11).
 * Hasta la migración, todavía se guardan en `Floor.history`.
 */
sealed interface Event {
    data class Moved(val id: EntityId, val from: Position, val to: Position) : Event
    data class Blocked(val id: EntityId, val direction: Direction) : Event
    /** [requested] es el daño del golpe; [dealt], la vida que se ha perdido de verdad (menor si sobrepasa la vida). */
    data class Hit(val attacker: EntityId, val target: EntityId, val requested: Int, val dealt: Int) : Event
    data class Died(val id: EntityId) : Event
}
