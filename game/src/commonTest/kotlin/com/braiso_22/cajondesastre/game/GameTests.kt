package com.braiso_22.cajondesastre.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameTests {

    private val heroId = EntityId(1)
    private val orcId = EntityId(7)

    private val attack = Skill(Adjacent(Direction.North), Damage(3))
    private val stepEast = Walk(Direction.East)

    /** Room de 5×5 con paredes en el borde: el interior va de (1,1) a (3,3). */
    private val room: Map<Position, Tile> = buildMap {
        for (x in 0..4) for (y in 0..4) {
            put(Position(x, y), if (x in 1..3 && y in 1..3) Tile.Ground else Tile.Wall)
        }
    }

    /** Héroe en (2,2) con el orco (5 de vida) pegado al norte. */
    private fun newGame() = Game(
        initial = Floor(
            tiles = room,
            crawlers = mapOf(
                Position(2, 2) to Crawler(
                    heroId, Faction.Adventurers, Health.full(10),
                    repertoire = Repertoire(
                        Ability("Golpe", setOf(Tag.Attack), attack),
                        Ability("Paso al este", setOf(Tag.Movement), stepEast),
                    ),
                ),
                Position(2, 1) to Crawler(orcId, Faction.Monsters, Health.full(5)),
            ),
        ),
        player = heroId,
    )

    @Test
    fun `playing appends the events to the log and evolves the state`() {
        val game = newGame().play(attack).play(attack)

        assertEquals(2, game.version)
        assertFalse(game.current.isAlive(orcId))
        assertEquals(
            listOf(
                Event.Hit(heroId, orcId, requested = 3, dealt = 3),
                Event.Hit(heroId, orcId, requested = 3, dealt = 2),
                Event.Died(orcId),
            ),
            game.history(),
        )
    }

    @Test
    fun `rewinding goes back to an earlier state without deleting anything`() {
        val played = newGame().play(attack).play(attack)

        val rewound = played.rewind(toVersion = 1)

        assertEquals(3, rewound.version)
        assertEquals(played.log, rewound.log.dropLast(1))
        assertEquals(Game.LogEntry.Rewound(toVersion = 1), rewound.log.last())
        assertEquals(played.stateAt(1), rewound.current)
        assertTrue(rewound.current.isAlive(orcId))
        assertEquals(listOf(Event.Hit(heroId, orcId, requested = 3, dealt = 3)), rewound.history())
    }

    @Test
    fun `playing after rewinding opens a new branch in the tree`() {
        val game = newGame()
            .play(attack) // v1
            .play(attack) // v2: el orco muere
            .rewind(toVersion = 1) // v3
            .play(stepEast) // v4: rama nueva que sale de v1

        val tree = game.tree()

        assertEquals(listOf(1), tree.children(0))
        assertEquals(listOf(2, 4), tree.children(1))
        assertEquals(4, tree.current)
        assertEquals(listOf(4, 1, 0), tree.pathToRoot(tree.current))
        assertTrue(game.current.isAlive(orcId))
        assertEquals(Position(3, 2), game.current.positionOf(heroId))
    }

    @Test
    fun `replaying the log rebuilds the same game`() {
        val game = newGame().play(attack).rewind(toVersion = 0).play(stepEast).play(attack)

        val replayed = Game.replay(game.initial, game.player, game.log)

        assertEquals(game.current, replayed.current)
        assertEquals(game.history(), replayed.history())
        assertEquals(game.tree(), replayed.tree())
    }
}
