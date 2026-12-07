package com.braiso_22.cajondesastre.game

/** Un cambio en el floor sobre una casilla. Si en la casilla no hay a quién afectar, no hace nada. */
sealed interface Effect {
    fun apply(turn: Turn, at: Position): Floor
}

/** Quita vida. Un golpe que no hace daño no es un [Damage]: el valor tiene que ser mayor que 0. */
data class Damage(val amount: Amount) : Effect {
    constructor(amount: Int) : this(Fixed(amount))

    init {
        require(amount !is Fixed || amount.value > 0) { "Damage must be positive: ${(amount as Fixed).value}" }
    }

    override fun apply(turn: Turn, at: Position): Floor {
        val requested = amount.evaluate(turn)
        require(requested > 0) { "Damage must be positive: $requested" }
        val crawler = turn.floor.crawlerAt(at) ?: return turn.floor
        val hurt = crawler.damaged(requested)
        val dealt = crawler.health.points - hurt.health.points
        val floorAfterHit = turn.floor.record(Event.Hit(turn.actor, crawler.id, requested, dealt))
        return if (hurt.isDead) {
            floorAfterHit.remove(crawler.id).record(Event.Died(crawler.id))
        } else {
            floorAfterHit.replace(hurt)
        }
    }
}
