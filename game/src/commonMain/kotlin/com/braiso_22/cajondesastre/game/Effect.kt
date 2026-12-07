package com.braiso_22.cajondesastre.game

/** Un cambio en el floor sobre un objetivo concreto. */
fun interface Effect {
    fun apply(turn: Turn, target: EntityId): Floor
}

data class Damage(val amount: Int) : Effect {
    init {
        require(amount >= 0) { "Damage must not be negative: $amount" }
    }

    override fun apply(turn: Turn, target: EntityId): Floor {
        val crawler = turn.floor.crawler(target) ?: return turn.floor
        val hurt = crawler.damaged(amount)
        val hit = turn.floor.record(Event.Hit(turn.actor, target, amount))
        return if (hurt.health.isDepleted) {
            hit.remove(target).record(Event.Died(target))
        } else {
            hit.replace(hurt)
        }
    }
}
