package com.braiso_22.cajondesastre.cenital

import com.braiso_22.cajondesastre.game.Ability
import com.braiso_22.cajondesastre.game.Adjacent
import com.braiso_22.cajondesastre.game.Crawler
import com.braiso_22.cajondesastre.game.Damage
import com.braiso_22.cajondesastre.game.Direction
import com.braiso_22.cajondesastre.game.EntityId
import com.braiso_22.cajondesastre.game.Faction
import com.braiso_22.cajondesastre.game.Floor
import com.braiso_22.cajondesastre.game.Health
import com.braiso_22.cajondesastre.game.Position
import com.braiso_22.cajondesastre.game.Repertoire
import com.braiso_22.cajondesastre.game.Skill
import com.braiso_22.cajondesastre.game.Tag
import com.braiso_22.cajondesastre.game.Tile
import com.braiso_22.cajondesastre.game.Walk

/** Cómo se presenta un crawler: no es del dominio (el dominio no tiene nombres), es del escenario y de la UI. */
internal data class Persona(val name: String, val kind: String)

/** Un escenario: el floor inicial, quién es el jugador y cómo se presenta cada crawler. */
internal class Scenario(val floor: Floor, val player: EntityId, val personas: Map<EntityId, Persona>)

/**
 * Nivel de demostración, escrito a mano mientras no exista el generador (pendiente de decidir).
 * Leyenda: `#` muro, `.` suelo, `+` puerta, `L` puerta cerrada con llave, letras = crawlers.
 */
internal object DemoScenario {
    private val map = listOf(
        "###############",
        "#.....#.......#",
        "#.@...#...s...#",
        "#.....+.......#",
        "#.....#.......#",
        "###L######+####",
        "#.......#.....#",
        "#..c....#..s..#",
        "#.......+.....#",
        "###############",
    )

    private val walks = Direction.entries.map { Ability("Paso ${it.spanish}", setOf(Tag.Movement), Walk(it)) }

    private fun slashes(damage: Int, verb: String) = Direction.entries.map {
        Ability("$verb ${it.spanish}", setOf(Tag.Attack), Skill(Adjacent(it), Damage(damage)))
    }

    private val hero = Repertoire(walks + slashes(3, "Tajo"))
    private val slime = Repertoire(walks + slashes(1, "Mordisco"))
    private val cactus = Repertoire(slashes(2, "Pincho")) // no anda (decisión 29)

    fun create(): Scenario {
        val tiles = mutableMapOf<Position, Tile>()
        val crawlers = mutableMapOf<Position, Crawler>()
        val personas = mutableMapOf<EntityId, Persona>()
        var nextId = 1
        var player: EntityId? = null

        fun spawn(at: Position, faction: Faction, health: Int, repertoire: Repertoire, persona: Persona): EntityId {
            val id = EntityId(nextId++)
            crawlers[at] = Crawler(id, faction, Health.full(health), repertoire)
            personas[id] = persona
            return id
        }

        map.forEachIndexed { y, row ->
            row.forEachIndexed { x, char ->
                val at = Position(x, y)
                tiles[at] = when (char) {
                    '#' -> Tile.Wall
                    '+' -> Tile.Door()
                    'L' -> Tile.Door(locked = true)
                    else -> Tile.Ground
                }
                when (char) {
                    '@' -> player = spawn(at, Faction.Adventurers, 10, hero, Persona("Heroína", "hero"))
                    's' -> spawn(at, Faction.Monsters, 4, slime, Persona("Limo", "slime"))
                    'c' -> spawn(at, Faction.Monsters, 6, cactus, Persona("Cactus", "cactus"))
                }
            }
        }
        return Scenario(Floor(tiles, crawlers), requireNotNull(player) { "The map needs a player (@)" }, personas)
    }
}
