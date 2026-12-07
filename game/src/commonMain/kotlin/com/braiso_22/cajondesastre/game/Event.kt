package com.braiso_22.cajondesastre.game

/** Lo que ocurre y no se deduce del estado queda en el historial del [Floor]. */
sealed interface Event {
    data class Moved(val id: EntityId, val from: Position, val to: Position) : Event
    data class Blocked(val id: EntityId, val direction: Direction) : Event
    data class Hit(val attacker: EntityId, val target: EntityId, val amount: Int) : Event
    data class Died(val id: EntityId) : Event
}
