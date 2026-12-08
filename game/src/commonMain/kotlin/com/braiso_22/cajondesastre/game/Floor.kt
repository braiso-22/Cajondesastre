package com.braiso_22.cajondesastre.game

/**
 * Estado del mundo: el terreno y quién está dónde. No guarda historia: el estado se deriva de los eventos
 * (decisión 11) y la historia vive en el log de [Game].
 * No hay rooms en el dominio: una room es un concepto del generador de niveles.
 *
 * El constructor (y con él `copy`) es interno: desde fuera del módulo el floor se crea con [Floor.invoke]
 * y solo cambia aplicando eventos. Un crawler a 0 de vida es válido a propósito (decisión 10).
 */
@ConsistentCopyVisibility
data class Floor internal constructor(
    val tiles: Map<Position, Tile>,
    val crawlers: Map<Position, Crawler>,
) {
    companion object {
        operator fun invoke(tiles: Map<Position, Tile>, crawlers: Map<Position, Crawler> = emptyMap()): Floor =
            Floor(tiles, crawlers) // dentro del módulo se resuelve al constructor, no a sí misma
    }

    init {
        crawlers.forEach { [position, crawler] ->
            require(tiles[position]?.isWalkable == true) {
                "Crawler ${crawler.id} must stand on a walkable tile, but $position is ${tiles[position]}"
            }
        }
        require(crawlers.values.map { it.id }.toSet().size == crawlers.size) { "Crawler ids must be unique" }
    }

    fun contains(position: Position): Boolean = position in tiles

    fun tileAt(position: Position): Tile? = tiles[position]

    /** La casilla vecina, o null si cae fuera del floor. */
    fun neighborOf(position: Position, direction: Direction): Position? =
        position.step(direction)?.takeIf(::contains)

    fun crawlerAt(position: Position): Crawler? = crawlers[position]

    fun positionOf(id: EntityId): Position? = crawlers.entries.firstOrNull { it.value.id == id }?.key

    fun crawler(id: EntityId): Crawler? = crawlers.values.firstOrNull { it.id == id }

    fun isAlive(id: EntityId): Boolean = positionOf(id) != null

    /** Si un crawler podría entrar en [position]: existe, es transitable y está libre. */
    fun canEnter(position: Position): Boolean =
        tiles[position]?.isWalkable == true && position !in crawlers

    /** Evoluciona el estado con un hecho. Es la única forma de cambiar un floor. */
    fun apply(event: Event): Floor = event.applyTo(this)

    fun apply(events: List<Event>): Floor = events.fold(this) { floor, event -> floor.apply(event) }

    /** Primitiva de [Event.Moved]: lleva al crawler [id] de [from] a [to]. */
    internal fun relocate(id: EntityId, from: Position, to: Position): Floor {
        val crawler = requireNotNull(crawlers[from]?.takeIf { it.id == id }) { "Crawler $id is not at $from" }
        require(to !in crawlers) { "Cannot move $id to $to: it is occupied" }
        return copy(crawlers = crawlers - from + (to to crawler))
    }

    /** Sustituye un crawler que ya está en el floor por su nueva versión, en la misma casilla. */
    internal fun replace(crawler: Crawler): Floor {
        val position = requireNotNull(positionOf(crawler.id)) { "Crawler ${crawler.id} is not on this floor" }
        return copy(crawlers = crawlers + (position to crawler))
    }

    internal fun remove(id: EntityId): Floor {
        val position = positionOf(id) ?: return this
        return copy(crawlers = crawlers - position)
    }
}
