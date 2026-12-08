package com.braiso_22.cajondesastre.game

/**
 * Capa de aplicación: la partida. Guarda el log de eventos (fuente de verdad, decisión 12), sabe quién es el jugador
 * y permite rebobinar sin borrar nada (decisión 14). El dominio no sabe que existe.
 *
 * Versiones: la 0 es el estado inicial y cada entrada del log crea la siguiente (la entrada `log[i]` es la versión `i + 1`).
 */
class Game private constructor(
    val initial: Floor,
    val player: EntityId,
    val log: List<LogEntry>,
    /** Caché: el estado de cada versión (`states[v]`). No es fuente de verdad; se podría recalcular desde el log. */
    private val states: List<Floor>,
) {
    constructor(initial: Floor, player: EntityId) : this(initial, player, emptyList(), listOf(initial))

    /** Una entrada del log de la partida. No son eventos del dominio (decisión 13). */
    sealed interface LogEntry {
        /** El lote de eventos de una jugada, etiquetado con el comando que lo causó. El comando es solo metadato. */
        data class Played(val actor: EntityId, val action: Action, val events: List<Event>) : LogEntry

        /** Volver al estado de [toVersion]. No borra nada: la rama abandonada sigue en el log. */
        data class Rewound(val toVersion: Int) : LogEntry
    }

    val version: Int get() = log.size

    val current: Floor get() = states.last()

    fun isOver(): Boolean = !current.isAlive(player)

    /** El jugador juega [action]. Los turnos de los monstruos están pendientes de diseñar (orden de turnos e IA). */
    fun play(action: Action): Game {
        check(!isOver()) { "The game is over" }
        val events = Turn(current, player).decide(action)
        return append(LogEntry.Played(player, action, events), current.apply(events))
    }

    fun rewind(toVersion: Int): Game {
        require(toVersion in 0..version) { "Version $toVersion does not exist (0..$version)" }
        return append(LogEntry.Rewound(toVersion), states[toVersion])
    }

    fun stateAt(version: Int): Floor {
        require(version in 0..this.version) { "Version $version does not exist (0..${this.version})" }
        return states[version]
    }

    /** Los eventos del dominio de la rama activa, en orden: la historia del mundo hasta el presente (decisión 13). */
    fun history(): List<Event> {
        val batches = ArrayDeque<List<Event>>()
        var v = version
        while (v > 0) {
            when (val entry = log[v - 1]) {
                is LogEntry.Played -> {
                    batches.addFirst(entry.events)
                    v -= 1
                }
                is LogEntry.Rewound -> v = entry.toVersion
            }
        }
        return batches.flatten()
    }

    /** Proyección del log en un árbol de estados para la UI (read model, decisión 14). */
    fun tree(): StateTree {
        val parentOf = mutableMapOf<Int, Int>()
        val nodeOf = IntArray(version + 1) // nodeOf[v]: el nodo del árbol cuyo estado es el de la versión v
        log.forEachIndexed { i, entry ->
            val v = i + 1
            nodeOf[v] = when (entry) {
                is LogEntry.Played -> v.also { parentOf[it] = nodeOf[v - 1] }
                is LogEntry.Rewound -> nodeOf[entry.toVersion]
            }
        }
        return StateTree(parentOf, current = nodeOf[version])
    }

    private fun append(entry: LogEntry, state: Floor): Game = Game(initial, player, log + entry, states + state)

    companion object {
        /** Reconstruye una partida desde su log, recalculando la caché de estados: sirve para cargar una partida guardada. */
        fun replay(initial: Floor, player: EntityId, log: List<LogEntry>): Game {
            val states = log.fold(listOf(initial)) { states, entry ->
                states + when (entry) {
                    is LogEntry.Played -> states.last().apply(entry.events)
                    is LogEntry.Rewound -> states[entry.toVersion]
                }
            }
            return Game(initial, player, log, states)
        }
    }
}

/**
 * Árbol de estados de una partida. Cada nodo es una versión jugada (la 0 es la raíz, el estado inicial);
 * [parentOf] dice de qué nodo sale cada uno. Los `Rewound` no crean nodos: solo mueven [current].
 * Para volver a un nodo, `game.rewind(toVersion = nodo)`.
 */
data class StateTree(val parentOf: Map<Int, Int>, val current: Int) {
    val root: Int get() = 0

    val nodes: Set<Int> get() = parentOf.keys + root

    fun children(node: Int): List<Int> = parentOf.filterValues { it == node }.keys.sorted()

    /** Del nodo a la raíz, ambos incluidos. */
    fun pathToRoot(node: Int): List<Int> = generateSequence(node) { parentOf[it] }.toList()
}
