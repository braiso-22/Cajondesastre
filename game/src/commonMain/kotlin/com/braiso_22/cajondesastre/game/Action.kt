package com.braiso_22.cajondesastre.game

/**
 * Lo que hace un crawler en su turno: decide los hechos que ocurren, no cambia el mundo.
 * Se decide desde fuera con `turn.decide(action)`, que aplica las reglas del turno;
 * [decide] es interno para que no haya otra puerta de entrada.
 */
sealed class Action {
    internal abstract fun decide(turn: Turn): List<Event>
}

/** Aplica [effect] a cada casilla que resuelve [target], en orden. Las casillas se resuelven una vez, al principio. */
data class Skill(val target: Target, val effect: Effect) : Action() {
    override fun decide(turn: Turn): List<Event> =
        turn.inSequence(target.resolve(turn)) { step, position -> effect.decide(step, position) }
}

/** Un paso a la casilla vecina: [Event.Moved] si se puede entrar y [Event.Blocked] si no. */
data class Walk(val direction: Direction) : Action() {
    override fun decide(turn: Turn): List<Event> {
        val from = turn.floor.positionOf(turn.actor) ?: return emptyList()
        val to = turn.floor.neighborOf(from, direction)
        return if (to != null && turn.floor.canEnter(to)) {
            listOf(Event.Moved(turn.actor, from, to))
        } else {
            listOf(Event.Blocked(turn.actor, direction))
        }
    }
}

/**
 * Varias acciones en el mismo turno, en orden, cada una sobre el estado que dejan las anteriores.
 * Se detiene si el actor muere a mitad. Por ejemplo, una diagonal es `Chain(Walk(North), Walk(East))`.
 */
data class Chain(val steps: List<Action>) : Action() {
    constructor(vararg steps: Action) : this(steps.toList())

    override fun decide(turn: Turn): List<Event> =
        turn.inSequence(steps) { step, action ->
            if (step.floor.isAlive(step.actor)) action.decide(step) else emptyList()
        }
}

/**
 * Decide cada elemento sobre el estado que dejan los anteriores: aplica los eventos de un paso antes de decidir el
 * siguiente y devuelve todos los eventos en orden (decisión 11).
 */
private fun <T> Turn.inSequence(items: List<T>, decide: (Turn, T) -> List<Event>): List<Event> =
    items.fold(this to emptyList<Event>()) { (turn, events), item ->
        val decided = decide(turn, item)
        turn.copy(floor = turn.floor.apply(decided)) to events + decided
    }.second
