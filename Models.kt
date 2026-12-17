package com.cardbond.engine

typealias PlayerId = String

/** name == null means the special Cross Card (✖). */
data class Card(val id: Int, val name: String?) {
    val isCross: Boolean get() = name == null
}

data class Player(val id: PlayerId, val displayName: String)

/**
 * Host settings.
 * Rule: number of card names must equal number of players, so that every player
 * is dealt exactly [matchingCount] cards and one extra (Cross) card exists.
 */
data class GameConfig(
    val players: List<Player>,       // seating order = turn order
    val matchingCount: Int,          // N: same-name cards needed to declare
    val cardNames: List<String>      // custom names chosen by host
) {
    fun validate(): String? = when {
        players.size < 2 -> "কমপক্ষে ২ জন খেলোয়াড় দরকার"
        players.map { it.id }.toSet().size != players.size -> "খেলোয়াড়ের আইডি অনন্য হতে হবে"
        matchingCount < 2 -> "Matching Count কমপক্ষে ২ হতে হবে"
        cardNames.any { it.isBlank() } -> "কার্ডের নাম ফাঁকা হতে পারবে না"
        cardNames.toSet().size != cardNames.size -> "কার্ডের নাম অনন্য হতে হবে"
        cardNames.size != players.size -> "কার্ডের নামের সংখ্যা ও খেলোয়াড়ের সংখ্যা সমান হতে হবে"
        else -> null
    }
}

enum class RejectReason {
    UNKNOWN_PLAYER, GAME_OVER, ALREADY_FINISHED, NOT_YOUR_TURN, CARD_NOT_IN_HAND, INVALID_DECLARE
}

/** What every phone may know (no card names of other players). */
data class PublicState(
    val seating: List<PlayerId>,
    val activePlayers: List<PlayerId>,
    val currentPlayer: PlayerId?,
    val handSizes: Map<PlayerId, Int>,
    val positions: Map<PlayerId, Int>,   // finished players only
    val isGameOver: Boolean
)

sealed class GameEvent {
    /** The [card] must be revealed ONLY to [to] (and [from]); broadcast the rest without it. */
    data class CardPassed(val from: PlayerId, val to: PlayerId, val card: Card) : GameEvent()
    data class Declared(val player: PlayerId, val position: Int, val matchedName: String) : GameEvent()
    data class TurnChanged(val player: PlayerId) : GameEvent()
    data class GameOver(val positions: Map<PlayerId, Int>) : GameEvent()
}

sealed class MoveResult {
    data class Ok(val events: List<GameEvent>) : MoveResult()
    /** UI shows a ✖ message; no penalty, game continues. */
    data class Rejected(val reason: RejectReason) : MoveResult()
}
