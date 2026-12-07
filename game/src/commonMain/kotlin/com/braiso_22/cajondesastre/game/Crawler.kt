package com.braiso_22.cajondesastre.game

value class EntityId(val value: Int)

enum class Faction {
    Adventurers,
    Monsters,
}

/** Vida actual y máxima. Nunca es negativa ni supera el máximo. */
value class Health(val points: Int, val max: Int) {
    init {
        require(max > 0) { "Max health must be positive: $max" }
        require(points in 0..max) { "Health must be in 0..$max: $points" }
    }

    val isDepleted: Boolean get() = points == 0

    operator fun minus(amount: Int): Health {
        require(amount >= 0) { "Cannot subtract a negative amount: $amount" }
        return Health((points - amount).coerceAtLeast(0), max)
    }

    /** Cura sin pasar del máximo. */
    operator fun plus(amount: Int): Health {
        require(amount >= 0) { "Cannot add a negative amount: $amount" }
        return Health((points + amount).coerceAtMost(max), max)
    }

    override fun toString(): String = "$points/$max"

    companion object {
        fun full(max: Int): Health = Health(max, max)
    }
}

/**
 * Héroe o monstruo: solo datos. No sabe dónde está ni decide nada.
 * [actions] es su repertorio: lo que puede hacer (un cactus no anda, un gusano no ataca).
 */
data class Crawler(
    val id: EntityId,
    val faction: Faction,
    val health: Health,
    val actions: List<Action> = emptyList(),
) {
    val isDead = health.isDepleted
    fun damaged(amount: Int): Crawler = copy(health = health - amount)

    fun isHostileTo(other: Crawler): Boolean = faction != other.faction
}
