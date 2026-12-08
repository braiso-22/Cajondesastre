package com.braiso_22.cajondesastre.cenital

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameSessionTest {
    private fun GameSession.go(vararg directions: String): GameView =
        directions.fold(view()) { _, direction -> towards(direction) }

    private fun GameView.slime() = crawlers.first { it.kind == "slime" && it.y == 2 }

    @Test
    fun walkingIntoAWallIsBlockedAndKeepsThePlayerInPlace() {
        val view = GameSession().go("West", "West")
        assertEquals(1, view.player!!.x)
        assertTrue(view.log.first().lines.single().contains("choca"))
    }

    @Test
    fun walkingTowardsAnEnemyAttacksIt() {
        val session = GameSession()
        session.go("East", "East", "East", "South", "East", "East", "East", "North", "East")
        val hit = session.towards("East")
        assertEquals(1, hit.slime().health)
        assertTrue(hit.slime().wasHit)
        assertEquals(9, hit.player!!.x) // atacar no mueve

        val killed = session.towards("East")
        assertTrue(killed.crawlers.none { it.kind == "slime" && it.y == 2 })
        assertEquals(10, session.towards("East").player!!.x)
    }

    @Test
    fun undoGoesBackAndTheAbandonedBranchStaysInTheTree() {
        val session = GameSession()
        session.go("East", "East")
        val undone = session.undo()
        assertEquals(3, undone.player!!.x)
        val branched = session.towards("South")
        assertEquals(3, branched.player!!.y)
        // Inicio → Paso este → Paso este (abandonada) y Paso sur (rama nueva)
        assertEquals(listOf("Inicio", "Paso este", "Paso este", "Paso sur"), branched.tree.map { it.label })
        assertEquals(1, branched.tree.count { it.isCurrent })

        val back = session.rewind(2)
        assertEquals(4, back.player!!.x)
    }

    @Test
    fun anUnknownAbilityIsRejectedWithoutChangingTheGame() {
        val session = GameSession()
        val view = session.play("Volar")
        assertNotNull(view.error)
        assertEquals(0, view.version)
        assertNull(session.towards("East").error)
    }
}
