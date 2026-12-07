package com.braiso_22.cajondesastre.game

/** Lo que hace un crawler en su turno. Devuelve el floor resultante. */
fun interface Action {
    fun execute(turn: Turn): Floor
}

/** Aplica [effect] a cada objetivo que resuelve [target], en orden. */
data class Skill(val target: Target, val effect: Effect) : Action {
    override fun execute(turn: Turn): Floor =
        target.resolve(turn).fold(turn.floor) { floor, id -> effect.apply(turn.copy(floor = floor), id) }
}

data class Walk(val direction: Direction) : Action {
    override fun execute(turn: Turn): Floor = turn.floor.move(turn.actor, direction)
}
