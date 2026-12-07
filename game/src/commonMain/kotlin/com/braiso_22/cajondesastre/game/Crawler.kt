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

    operator fun minus(amount: Int): Health = Health((points - amount).coerceAtLeast(0), max)

    override fun toString(): String = "$points/$max"

    companion object {
        fun full(max: Int): Health = Health(max, max)
    }
}

/** Héroe o monstruo: solo datos. No sabe dónde está ni decide nada. */
data class Crawler(
    val id: EntityId,
    val faction: Faction,
    val health: Health,
) {
    val isDead = health.isDepleted
    fun damaged(amount: Int): Crawler = copy(health = health - amount)

    fun isHostileTo(other: Crawler): Boolean = faction != other.faction
}
