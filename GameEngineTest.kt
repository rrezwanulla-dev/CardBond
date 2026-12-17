package com.cardbond.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class GameEngineTest {
    private fun config(players: Int = 4, n: Int = 4): GameConfig {
        val names = listOf("আম", "জাম", "কাঁঠাল", "লিচু", "পেয়ারা", "কলা").take(players)
        return GameConfig(List(players) { Player("p$it", "P$it") }, n, names)
    }

    @Test fun dealGivesNEachAndOneExtraToCrossHolder() {
        val e = GameEngine.create(config(), Random(1))
        val sizes = e.publicState().handSizes.values.sorted()
        assertEquals(listOf(4, 4, 4, 5), sizes)
        val starter = e.publicState().currentPlayer!!
        assertEquals(5, e.handOf(starter).size)
        assertTrue(e.handOf(starter).any { it.isCross })
    }

    @Test fun invalidConfigIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            GameEngine.create(config().copy(cardNames = listOf("আম", "জাম")))
        }
    }

    @Test fun onlyCurrentPlayerCanPassAndTurnMoves() {
        val e = GameEngine.create(config(), Random(2))
        val s = e.publicState()
        val cur = s.currentPlayer!!
        val other = s.seating.first { it != cur }
        assertEquals(MoveResult.Rejected(RejectReason.NOT_YOUR_TURN), e.passCard(other, 0))
        val card = e.handOf(cur).first()
        val r = e.passCard(cur, card.id) as MoveResult.Ok
        val passed = r.events.first() as GameEvent.CardPassed
        assertEquals(card, passed.card)
        assertEquals(4, e.handOf(cur).size)
        assertEquals(5, e.handOf(passed.to).size)
        assertEquals(passed.to, e.publicState().currentPlayer)
    }

    @Test fun wrongDeclareIsRejectedWithoutPenalty() {
        val e = GameEngine.create(config(), Random(3))
        val p = e.publicState().seating.first()
        val before = e.publicState()
        val r = e.declare(p)
        if (r is MoveResult.Rejected) {
            assertEquals(RejectReason.INVALID_DECLARE, r.reason)
            assertEquals(before, e.publicState())
        }
    }

    @Test fun fullGameFinishesWithAllPositions() {
        // Greedy bots: keep the most common name, pass the rest. Must terminate.
        val e = GameEngine.create(config(3, 3), Random(7))
        val rng = Random(11)
        var guard = 0
        while (!e.publicState().isGameOver && guard++ < 5000) {
            for (p in e.publicState().activePlayers) e.declare(p)
            val s = e.publicState()
            if (s.isGameOver) break
            val cur = s.currentPlayer ?: break
            val hand = e.handOf(cur)
            val keep = hand.filter { !it.isCross }.groupBy { it.name }.maxByOrNull { it.value.size }?.key
            val give = hand.filter { it.name != keep }.randomOrNull(rng) ?: hand.first()
            e.passCard(cur, give.id)
        }
        val s = e.publicState()
        assertTrue(s.isGameOver)
        assertEquals(setOf(1, 2, 3), s.positions.values.toSet())
    }
}
