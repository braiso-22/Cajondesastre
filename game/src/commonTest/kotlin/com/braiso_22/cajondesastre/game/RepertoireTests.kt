package com.braiso_22.cajondesastre.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RepertoireTests {

    private val bite = Ability("Mordisco", setOf(Tag.Attack), Skill(Adjacent(Direction.North), Damage(2)))
    private val crawl = Ability("Reptar", setOf(Tag.Movement), Walk(Direction.North))
    private val charge = Ability(
        "Embestida",
        setOf(Tag.Movement, Tag.Attack),
        Chain(Walk(Direction.North), Skill(Adjacent(Direction.North), Damage(4))),
    )

    private val repertoire = Repertoire(bite, crawl, charge)

    @Test
    fun `abilities are found by tag and a hybrid one appears in every tag it has`() {
        assertEquals(listOf(bite, charge), repertoire.attacks)
        assertEquals(listOf(crawl, charge), repertoire.movements)
    }

    @Test
    fun `an ability is found by its name`() {
        assertEquals(charge, repertoire.named("Embestida"))
        assertNull(repertoire.named("Volar"))
    }

    @Test
    fun `a repertoire knows whether it contains an action`() {
        assertTrue(Walk(Direction.North) in repertoire)
        assertFalse(Walk(Direction.South) in repertoire)
        assertFalse(Walk(Direction.North) in Repertoire.empty)
    }

    @Test
    fun `ability names cannot repeat in a repertoire`() {
        assertFailsWith<IllegalArgumentException> {
            Repertoire(crawl, Ability("Reptar", setOf(Tag.Movement), Walk(Direction.South)))
        }
    }

    @Test
    fun `an ability needs at least one tag`() {
        assertFailsWith<IllegalArgumentException> {
            Ability("Nada", emptySet(), Walk(Direction.North))
        }
    }
}
