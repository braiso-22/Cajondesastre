package com.braiso_22.cajondesastre.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class TurnTests {

    private val heroId = EntityId(1)
    private val orcId = EntityId(7)

    /** Room de 5×5 con paredes en el borde: el interior va de (1,1) a (3,3). */
    private val room: Map<Position, Tile> = buildMap {
        for (x in 0..4) for (y in 0..4) {
            put(
                Position(x, y),
                if (x in 1..3 && y in 1..3)
                    Tile.Ground
                else
                    Tile.Wall
            )
        }
    }

    @Test
    fun `a crawler kills the adjacent crawler with one hit`() {
        val attack = Skill(Adjacent(Direction.North), Damage(8))
        val hero = Crawler(
            heroId, Faction.Adventurers, Health.full(10),
            repertoire = Repertoire(Ability("Golpe", setOf(Tag.Attack), attack)),
        )
        val orc = Crawler(orcId, Faction.Monsters, Health.full(5))
        val floor = Floor(
            tiles = room,
            crawlers = mapOf(
                Position(2, 2) to hero,
                Position(2, 1) to orc, // pegado al héroe, al norte
            ),
        )

        val turn = Turn(floor, actor = heroId)

        val events = turn.decide(action = attack)
        val result = floor.apply(events)

        assertEquals(
            listOf(
                Event.Hit(attacker = heroId, target = orcId, requested = 8, dealt = 5),
                Event.Died(orcId),
            ),
            events,
        )
        assertFalse(result.isAlive(orcId))
        assertNull(result.crawlerAt(Position(2, 1)))
        assertEquals(hero, result.crawlerAt(Position(2, 2)))
    }

    @Test
    fun `a crawler cannot use an action outside its repertoire`() {
        val worm = Crawler(
            heroId, Faction.Monsters, Health.full(3),
            repertoire = Repertoire(Ability("Reptar", setOf(Tag.Movement), Walk(Direction.North))),
        )
        val orc = Crawler(orcId, Faction.Adventurers, Health.full(5))
        val floor = Floor(
            tiles = room,
            crawlers = mapOf(
                Position(2, 2) to worm,
                Position(2, 1) to orc,
            ),
        )
        val turn = Turn(floor, actor = heroId)

        assertFailsWith<IllegalArgumentException> {
            turn.decide(action = Skill(Adjacent(Direction.North), Damage(1)))
        }
    }
}
