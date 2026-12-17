package com.cardbond.net

import com.cardbond.engine.Card
import com.cardbond.engine.PublicState
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val ProtocolJson = Json {
    classDiscriminator = "t"
    ignoreUnknownKeys = true
    encodeDefaults = true
}

const val GAME_PATH = "/game"
const val DEFAULT_PORT = 8080

@Serializable
data class CardDto(val id: Int, val name: String?) {   // name == null -> Cross Card
    fun toCard() = Card(id, name)
}

fun Card.toDto() = CardDto(id, name)

@Serializable
data class LobbyPlayer(val id: String, val name: String, val connected: Boolean)

@Serializable
data class PublicStateDto(
    val seating: List<String>,
    val names: Map<String, String>,
    val active: List<String>,
    val current: String?,
    val handSizes: Map<String, Int>,
    val positions: Map<String, Int>,
    val gameOver: Boolean
)

fun PublicState.toDto(names: Map<String, String>) = PublicStateDto(
    seating, names, activePlayers, currentPlayer, handSizes, positions, isGameOver
)

// ---------------- phone -> host ----------------
@Serializable
sealed class ClientMsg {
    /** playerId == null for a new player; send the old id to reconnect after a drop. */
    @Serializable @SerialName("join")
    data class Join(val name: String, val playerId: String? = null) : ClientMsg()

    /** Host only, before the game starts. */
    @Serializable @SerialName("configure")
    data class Configure(val matchingCount: Int, val cardNames: List<String>) : ClientMsg()

    @Serializable @SerialName("start")
    object Start : ClientMsg()

    @Serializable @SerialName("pass")
    data class Pass(val cardId: Int) : ClientMsg()

    @Serializable @SerialName("declare")
    object Declare : ClientMsg()
}

// ---------------- host -> phone ----------------
@Serializable
sealed class ServerMsg {
    @Serializable @SerialName("joined")
    data class Joined(val playerId: String, val isHost: Boolean) : ServerMsg()

    @Serializable @SerialName("lobby")
    data class Lobby(
        val players: List<LobbyPlayer>,
        val matchingCount: Int,
        val cardNames: List<String>
    ) : ServerMsg()

    @Serializable @SerialName("started")
    object Started : ServerMsg()

    /** Private: only this player's own cards. */
    @Serializable @SerialName("hand")
    data class Hand(val cards: List<CardDto>) : ServerMsg()

    @Serializable @SerialName("state")
    data class State(val state: PublicStateDto) : ServerMsg()

    /** Private: sent only to the receiver of a passed card. */
    @Serializable @SerialName("received")
    data class Received(val fromName: String, val card: CardDto) : ServerMsg()

    @Serializable @SerialName("declared")
    data class Declared(val playerName: String, val position: Int) : ServerMsg()

    /** UI shows ✖ with this text. No penalty. */
    @Serializable @SerialName("notice")
    data class Notice(val code: String, val text: String) : ServerMsg()

    @Serializable @SerialName("over")
    data class Over(val positions: Map<String, Int>) : ServerMsg()
}
