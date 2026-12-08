package com.braiso_22.cajondesastre.cenital

import com.braiso_22.cajondesastre.game.Action
import com.braiso_22.cajondesastre.game.Adjacent
import com.braiso_22.cajondesastre.game.Chain
import com.braiso_22.cajondesastre.game.Direction
import com.braiso_22.cajondesastre.game.EntityId
import com.braiso_22.cajondesastre.game.Event
import com.braiso_22.cajondesastre.game.Faction
import com.braiso_22.cajondesastre.game.Game
import com.braiso_22.cajondesastre.game.Position
import com.braiso_22.cajondesastre.game.Skill
import com.braiso_22.cajondesastre.game.Tile
import com.braiso_22.cajondesastre.game.Walk
import kotlin.js.JsExport

/**
 * Servicio de aplicación del juego para la UI: recibe comandos, se los pasa al [Game] y devuelve un [GameView].
 * Es lo único con estado mutable: guarda la partida (inmutable) en curso. La UI no ve tipos del dominio.
 */
@JsExport
class GameSession {
    private var scenario = DemoScenario.create()
    private var game = Game(scenario.floor, scenario.player)
    private var error: String? = null

    fun view(): GameView = render()

    /** Juega la habilidad del jugador que se llama [ability]. */
    fun play(ability: String): GameView = command {
        val chosen = requireNotNull(playerCrawler()?.repertoire?.named(ability)) { "No conoces la habilidad «$ability»" }
        game = game.play(chosen.action)
    }

    /**
     * Ir hacia [direction] (`North`, `South`, `East`, `West`): si hay un enemigo en esa casilla y el jugador tiene un
     * ataque en esa dirección, ataca; si no, intenta moverse. Es el caso de uso de las flechas del teclado.
     */
    fun towards(direction: String): GameView = command {
        val dir = Direction.valueOf(direction)
        val floor = game.current
        val me = requireNotNull(playerCrawler()) { "Has muerto" }
        val target = floor.positionOf(me.id)?.let { floor.neighborOf(it, dir) }?.let(floor::crawlerAt)
        val attack = me.repertoire.attacks.firstOrNull { it.action.direction() == dir }
            ?.takeIf { target != null && me.isHostileTo(target) }
        val ability = attack ?: requireNotNull(me.repertoire.movements.firstOrNull { it.action.direction() == dir }) {
            "No sabes moverte hacia el ${dir.spanish}"
        }
        game = game.play(ability.action)
    }

    /** Vuelve al estado de [version] sin borrar nada: la rama abandonada sigue en el árbol. */
    fun rewind(version: Int): GameView = command {
        if (version != game.tree().current) game = game.rewind(version)
    }

    /** Deshace la última jugada de la historia vigente: rebobina al padre del nodo actual. */
    fun undo(): GameView = command {
        val tree = game.tree()
        tree.parentOf[tree.current]?.let { game = game.rewind(it) }
    }

    fun restart(): GameView = command {
        scenario = DemoScenario.create()
        game = Game(scenario.floor, scenario.player)
    }

    /** Ejecuta un comando: si el dominio lo rechaza, la partida no cambia y el motivo queda en [GameView.error]. */
    private fun command(block: () -> Unit): GameView {
        error = try {
            block()
            null
        } catch (e: IllegalArgumentException) {
            e.message
        } catch (e: IllegalStateException) {
            if (game.isOver()) "La partida ha terminado: rebobina o empieza de nuevo" else e.message
        }
        return render()
    }

    private fun playerCrawler() = game.current.crawler(scenario.player)

    private fun persona(id: EntityId) = scenario.personas[id] ?: Persona("#${id.value}", "unknown")

    // ---- Proyección a la vista ----

    private fun render(): GameView {
        val floor = game.current
        val width = floor.tiles.keys.maxOf { it.x } + 1
        val height = floor.tiles.keys.maxOf { it.y } + 1
        val tiles = Array(width * height) { i ->
            val x = i % width
            val y = i / width
            val kind = when (val tile = floor.tileAt(Position(x, y))) {
                Tile.Ground -> "ground"
                Tile.Wall, null -> "wall"
                is Tile.Door -> if (tile.locked) "locked" else "door"
            }
            TileView(x, y, kind)
        }
        val hitNow = lastPlayedEvents().filterIsInstance<Event.Hit>().map { it.target }.toSet()
        val crawlers = floor.crawlers.map { (position, crawler) ->
            val persona = persona(crawler.id)
            CrawlerView(
                id = crawler.id.value,
                name = persona.name,
                kind = persona.kind,
                faction = crawler.faction.name,
                x = position.x,
                y = position.y,
                health = crawler.health.points,
                maxHealth = crawler.health.max,
                isPlayer = crawler.id == scenario.player,
                wasHit = crawler.id in hitNow,
            )
        }.sortedBy { it.id }
        val abilities = (playerCrawler() ?: scenario.floor.crawler(scenario.player))?.repertoire?.abilities.orEmpty()
            .map { ability -> AbilityView(ability.name, ability.tags.map { it.name }.toTypedArray(), ability.action.direction()?.name) }
        return GameView(
            width = width,
            height = height,
            tiles = tiles,
            crawlers = crawlers.toTypedArray(),
            player = crawlers.firstOrNull { it.isPlayer },
            abilities = abilities.toTypedArray(),
            log = logLines(),
            tree = treeNodes(),
            version = game.version,
            isOver = game.isOver(),
            isWon = floor.crawlers.values.none { it.faction == Faction.Monsters },
            error = error,
        )
    }

    /** Los eventos de la última entrada del log, si fue una jugada: para resaltar quién acaba de recibir un golpe. */
    private fun lastPlayedEvents(): List<Event> =
        (game.log.lastOrNull() as? Game.LogEntry.Played)?.events.orEmpty()

    private fun logLines(): Array<LogLineView> = game.log.mapIndexed { i, entry ->
        val version = i + 1
        when (entry) {
            is Game.LogEntry.Played -> LogLineView(
                version,
                "${persona(entry.actor).name}: ${abilityName(entry.action)}",
                entry.events.map(::describe).ifEmpty { listOf("No pasa nada") }.toTypedArray(),
            )
            is Game.LogEntry.Rewound -> LogLineView(version, "Rebobina a v${entry.toVersion}", emptyArray())
        }
    }.asReversed().toTypedArray()

    private fun treeNodes(): Array<TreeNodeView> {
        val tree = game.tree()
        val active = tree.pathToRoot(tree.current).toSet()
        val nodes = mutableListOf<TreeNodeView>()
        fun visit(node: Int, depth: Int) {
            val label = if (node == tree.root) "Inicio" else {
                val entry = game.log[node - 1] as Game.LogEntry.Played // los nodos son siempre jugadas
                abilityName(entry.action)
            }
            nodes += TreeNodeView(node, depth, label, node == tree.current, node in active)
            val children = tree.children(node)
            // El primer hijo sigue en la misma columna (una línea de juego); las ramas nuevas se sangran.
            children.forEachIndexed { index, child -> visit(child, if (index == 0) depth else depth + 1) }
        }
        visit(tree.root, 0)
        return nodes.toTypedArray()
    }

    private fun abilityName(action: Action): String =
        scenario.floor.crawler(scenario.player)?.repertoire?.abilities?.firstOrNull { it.action == action }?.name
            ?: action.toString()

    private fun describe(event: Event): String = when (event) {
        is Event.Moved -> "${persona(event.id).name} avanza a (${event.to.x}, ${event.to.y})"
        is Event.Blocked -> "${persona(event.id).name} choca: no puede ir al ${event.direction.spanish}"
        is Event.Hit -> buildString {
            append("${persona(event.attacker).name} golpea a ${persona(event.target).name}: −${event.dealt} de vida")
            if (event.dealt < event.requested) append(" (de ${event.requested})")
        }
        is Event.Died -> "${persona(event.id).name} muere"
    }
}

/** La dirección de una acción, si tiene una sola: sirve para colocar las habilidades en la UI y para las flechas. */
private fun Action.direction(): Direction? = when (this) {
    is Walk -> direction
    is Skill -> (target as? Adjacent)?.direction
    is Chain -> null
}

internal val Direction.spanish: String
    get() = when (this) {
        Direction.North -> "norte"
        Direction.South -> "sur"
        Direction.East -> "este"
        Direction.West -> "oeste"
    }
