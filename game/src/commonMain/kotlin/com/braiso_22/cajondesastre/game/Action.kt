package com.braiso_22.cajondesastre.game

/**
 * Lo que hace un crawler en su turno. Devuelve el floor resultante.
 * Se ejecuta desde fuera con `turn.execute(action)`, que aplica las reglas del turno;
 * [execute] es interno para que no haya otra puerta de entrada.
 */
sealed class Action {
    internal abstract fun execute(turn: Turn): Floor
}

/** Aplica [effect] a cada casilla que resuelve [target], en orden. */
data class Skill(val target: Target, val effect: Effect) : Action() {
    override fun execute(turn: Turn): Floor =
        target.resolve(turn).fold(turn.floor) { floor, position -> effect.apply(turn.copy(floor = floor), position) }
}

/** Un paso a la casilla vecina. Un actor que ya no está en el floor no hace nada. */
data class Walk(val direction: Direction) : Action() {
    override fun execute(turn: Turn): Floor =
        if (turn.floor.isAlive(turn.actor)) turn.floor.move(turn.actor, direction) else turn.floor
}

/**
 * Varias acciones en el mismo turno, en orden, cada una sobre el floor que deja la anterior.
 * Se detiene si el actor muere a mitad. Por ejemplo, una diagonal es `Chain(Walk(North), Walk(East))`.
 */
data class Chain(val steps: List<Action>) : Action() {
    constructor(vararg steps: Action) : this(steps.toList())

    override fun execute(turn: Turn): Floor =
        steps.fold(turn.floor) { floor, step ->
            if (floor.isAlive(turn.actor)) step.execute(turn.copy(floor = floor)) else floor
        }
}
