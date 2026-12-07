package com.braiso_22.cajondesastre.game

/**
 * Contexto raíz: el terreno, quién está dónde y lo que ha pasado.
 * No hay rooms en el dominio: una room es un concepto del generador de niveles.
 */
data class Floor(
    val tiles: Map<Position, Tile>,
    val crawlers: Map<Position, Crawler> = emptyMap(),
    val history: List<Event> = emptyList(),
) {
    init {
        crawlers.forEach { (position, crawler) ->
            require(tiles[position]?.isWalkable == true) {
                "Crawler ${crawler.id} must stand on a walkable tile, but $position is ${tiles[position]}"
            }
        }
        require(crawlers.values.map { it.id }.toSet().size == crawlers.size) { "Crawler ids must be unique" }
    }

    fun contains(position: Position): Boolean = position in tiles

    fun tileAt(position: Position): Tile? = tiles[position]

    /** La casilla vecina, o null si cae fuera del floor. */
    fun neighborOf(position: Position, direction: Direction): Position? {
        val x = position.x + direction.dx
        val y = position.y + direction.dy
        if (x < 0 || y < 0) return null
        return Position(x, y).takeIf(::contains)
    }

    fun crawlerAt(position: Position): Crawler? = crawlers[position]

    fun positionOf(id: EntityId): Position? = crawlers.entries.firstOrNull { it.value.id == id }?.key

    fun crawler(id: EntityId): Crawler? = crawlers.values.firstOrNull { it.id == id }

    fun isAlive(id: EntityId): Boolean = positionOf(id) != null

    /** Un paso hacia [direction]. Si la casilla no existe, es una pared o está ocupada, se registra Blocked. */
    fun move(id: EntityId, direction: Direction): Floor {
        val from = requireNotNull(positionOf(id)) { "Crawler $id is not on this floor" }
        val to = neighborOf(from, direction)
        if (to == null || tiles.getValue(to).isWalkable.not() || to in crawlers) {
            return record(Event.Blocked(id, direction))
        }
        val crawler = crawlers.getValue(from)
        return copy(crawlers = crawlers - from + (to to crawler)).record(Event.Moved(id, from, to))
    }

    /** Sustituye un crawler que ya está en el floor por su nueva versión, en la misma casilla. */
    fun replace(crawler: Crawler): Floor {
        val position = requireNotNull(positionOf(crawler.id)) { "Crawler ${crawler.id} is not on this floor" }
        return copy(crawlers = crawlers + (position to crawler))
    }

    fun remove(id: EntityId): Floor {
        val position = positionOf(id) ?: return this
        return copy(crawlers = crawlers - position)
    }

    fun record(event: Event): Floor = copy(history = history + event)
}
