package com.braiso_22.cajondesastre.game

/**
 * Qué le pasa a una casilla: decide los hechos, no cambia el mundo. Si en la casilla no hay a quién afectar,
 * no decide nada. Es una `sealed class` para que [decide] sea interno (entrada única: `turn.decide`).
 */
sealed class Effect {
    internal abstract fun decide(turn: Turn, at: Position): List<Event>
}

/** Quita vida. Un golpe que no hace daño no es un [Damage]: el valor tiene que ser mayor que 0. */
data class Damage(val amount: Amount) : Effect() {
    constructor(amount: Int) : this(Fixed(amount))

    init {
        require(amount !is Fixed || amount.value > 0) { "Damage must be positive: ${(amount as Fixed).value}" }
    }

    override fun decide(turn: Turn, at: Position): List<Event> {
        val requested = amount.evaluate(turn)
        require(requested > 0) { "Damage must be positive: $requested" }
        val crawler = turn.floor.crawlerAt(at) ?: return emptyList()
        val hurt = crawler.damaged(requested)
        val dealt = crawler.health.points - hurt.health.points
        val hit = Event.Hit(turn.actor, crawler.id, requested, dealt)
        return if (hurt.isDead) listOf(hit, Event.Died(crawler.id)) else listOf(hit)
    }
}
