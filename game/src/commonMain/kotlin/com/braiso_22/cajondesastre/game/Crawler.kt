package com.braiso_22.cajondesastre.game

value class EntityId(val value: Int)

enum class Faction {
    Adventurers,
    Monsters,
}

value class Health(val points: Int) {
    init {
        require(points >= 0) { "Health must not be negative: $points" }
    }

    val isDepleted: Boolean get() = points == 0

    operator fun minus(amount: Int): Health = Health((points - amount).coerceAtLeast(0))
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
