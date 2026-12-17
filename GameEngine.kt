package com.cardbond.engine

import kotlin.random.Random

/**
 * Authoritative CardBond engine. Runs only on the host (or the online server).
 * Not thread-safe: the server must call it from one coroutine/queue, so
 * "who declared first" is simply the order requests are processed.
 */
class GameEngine private constructor(
    private val config: GameConfig,
    private val hands: MutableMap<PlayerId, MutableList<Card>>,
    startPlayer: PlayerId
) {
    private val n = config.matchingCount
    private val seating: List<PlayerId> = config.players.map { it.id }
    private val finishOrder = mutableListOf<PlayerId>()
    private var current: PlayerId? = startPlayer
    private var gameOver = false

    // ---------- queries ----------

    fun handOf(player: PlayerId): List<Card> = hands[player]?.toList() ?: emptyList()

    fun publicState(): PublicState = PublicState(
        seating = seating,
        activePlayers = activePlayers(),
        currentPlayer = if (gameOver) null else current,
        handSizes = hands.mapValues { it.value.size },
        positions = finishOrder.mapIndexed { i, p -> p to i + 1 }.toMap(),
        isGameOver = gameOver
    )

    // ---------- moves ----------

    /** Current player passes one card face-down to the next active player. */
    fun passCard(player: PlayerId, cardId: Int): MoveResult {
        checkBasic(player, requireTurn = true)?.let { return MoveResult.Rejected(it) }
        val hand = hands.getValue(player)
        val card = hand.firstOrNull { it.id == cardId }
            ?: return MoveResult.Rejected(RejectReason.CARD_NOT_IN_HAND)

        val receiver = nextActiveAfter(player)
            ?: return MoveResult.Rejected(RejectReason.GAME_OVER)

        hand.remove(card)
        hands.getValue(receiver).add(card)
        current = receiver
        return MoveResult.Ok(listOf(GameEvent.CardPassed(player, receiver, card), GameEvent.TurnChanged(receiver)))
    }

    /**
     * Player claims a complete set (N cards of the same name). Allowed any time
     * while still active; a wrong claim is only rejected (UI shows ✖), no penalty.
     * If the declarer was holding the extra card, it moves on to the next active
     * player so the game keeps circulating.
     */
    fun declare(player: PlayerId): MoveResult {
        checkBasic(player, requireTurn = false)?.let { return MoveResult.Rejected(it) }
        val hand = hands.getValue(player)
        val matchedName = hand.filter { !it.isCross }
            .groupBy { it.name }
            .entries.firstOrNull { it.value.size >= n }?.key
            ?: return MoveResult.Rejected(RejectReason.INVALID_DECLARE)

        val wasCurrent = current == player
        val events = mutableListOf<GameEvent>()

        // keep the matched set aside, the rest (0 or 1 card) is leftover
        val matched = hand.filter { it.name == matchedName }.take(n)
        val leftover = hand.filter { it !in matched }

        finishOrder.add(player)
        hand.clear()
        hand.addAll(matched)               // declared cards stay with the declarer, out of play
        events += GameEvent.Declared(player, finishOrder.size, matchedName!!)

        val remaining = activePlayers()
        if (remaining.size <= 1) {
            remaining.firstOrNull()?.let { finishOrder.add(it) }
            gameOver = true
            current = null
            events += GameEvent.GameOver(finishOrder.mapIndexed { i, p -> p to i + 1 }.toMap())
            return MoveResult.Ok(events)
        }

        if (wasCurrent) {
            val next = nextActiveAfter(player)!!
            hands.getValue(next).addAll(leftover)
            current = next
            events += GameEvent.TurnChanged(next)
        }
        return MoveResult.Ok(events)
    }

    // ---------- helpers ----------

    private fun activePlayers(): List<PlayerId> = seating.filter { it !in finishOrder }

    private fun nextActiveAfter(player: PlayerId): PlayerId? {
        val start = seating.indexOf(player)
        for (step in 1..seating.size) {
            val candidate = seating[(start + step) % seating.size]
            if (candidate != player && candidate !in finishOrder) return candidate
        }
        return null
    }

    private fun checkBasic(player: PlayerId, requireTurn: Boolean): RejectReason? = when {
        player !in hands -> RejectReason.UNKNOWN_PLAYER
        gameOver -> RejectReason.GAME_OVER
        player in finishOrder -> RejectReason.ALREADY_FINISHED
        requireTurn && current != player -> RejectReason.NOT_YOUR_TURN
        else -> null
    }

    companion object {
        /** Returns the engine, or throws IllegalArgumentException with a Bangla message. */
        fun create(config: GameConfig, random: Random = Random.Default): GameEngine {
            config.validate()?.let { throw IllegalArgumentException(it) }
            var nextId = 0
            val normal = config.cardNames.flatMap { name -> List(config.matchingCount) { Card(nextId++, name) } }
                .shuffled(random)
            val cross = Card(nextId, null)

            val hands = config.players.associate { it.id to mutableListOf<Card>() }.toMutableMap()
            val ids = config.players.map { it.id }
            normal.forEachIndexed { i, card -> hands.getValue(ids[i % ids.size]).add(card) }

            // Cross Card lands on a random player: that player holds N+1 cards and starts.
            val holder = ids[random.nextInt(ids.size)]
            hands.getValue(holder).add(cross)
            hands.values.forEach { it.shuffle(random) }
            return GameEngine(config, hands, holder)
        }
    }
}
