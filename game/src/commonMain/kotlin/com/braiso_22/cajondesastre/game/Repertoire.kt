package com.braiso_22.cajondesastre.game

/** Qué es una habilidad. Una habilidad puede tener varias etiquetas (una embestida es movimiento y ataque). */
enum class Tag {
    Attack,
    Movement,
}

/** Una acción con datos sobre ella, como el `Move` del vídeo: cómo se llama y qué es (decisión 32). */
data class Ability(val name: String, val tags: Set<Tag>, val action: Action) {
    init {
        require(name.isNotBlank()) { "An ability needs a name" }
        require(tags.isNotEmpty()) { "Ability '$name' needs at least one tag" }
    }
}

/**
 * Lo que sabe hacer un crawler: colección de primera clase sobre sus habilidades (decisión 32).
 * Responde preguntas del dominio para que nadie tenga que recorrer la lista a mano.
 */
data class Repertoire(val abilities: List<Ability>) {
    constructor(vararg abilities: Ability) : this(abilities.toList())

    init {
        val repeated = abilities.groupingBy { it.name }.eachCount().filterValues { it > 1 }.keys
        require(repeated.isEmpty()) { "Ability names must be unique in a repertoire: $repeated" }
    }

    fun withTag(tag: Tag): List<Ability> = abilities.filter { tag in it.tags }

    val attacks: List<Ability> get() = withTag(Tag.Attack)

    val movements: List<Ability> get() = withTag(Tag.Movement)

    fun named(name: String): Ability? = abilities.firstOrNull { it.name == name }

    operator fun contains(action: Action): Boolean = abilities.any { it.action == action }

    companion object {
        val empty: Repertoire = Repertoire(emptyList())
    }
}
