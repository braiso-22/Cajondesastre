package com.braiso_22.cajondesastre.game

/** Un cambio en el floor sobre una casilla. Si en la casilla no hay a quién afectar, no hace nada. */
sealed interface Effect {
    fun apply(turn: Turn, at: Position): Floor
}

data class Damage(val amount: Int) : Effect {
    init {
        require(amount >= 0) { "Damage must not be negative: $amount" }
    }

    override fun apply(turn: Turn, at: Position): Floor {
        val crawler = turn.floor.crawlerAt(at) ?: return turn.floor
        val hurt = crawler.damaged(amount)
        val floorAfterHit = turn.floor.record(Event.Hit(turn.actor, crawler.id, amount))
        return if (hurt.isDead) {
            floorAfterHit.remove(crawler.id).record(Event.Died(crawler.id))
        } else {
            floorAfterHit.replace(hurt)
        }
    }
}
