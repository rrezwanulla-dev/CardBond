package com.cardbond.net

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Everything the UI needs. Collect [GameClient.state] from Compose. */
data class ClientState(
    val connected: Boolean = false,
    val playerId: String? = null,
    val isHost: Boolean = false,
    val lobby: ServerMsg.Lobby? = null,
    val started: Boolean = false,
    val hand: List<CardDto> = emptyList(),
    val table: PublicStateDto? = null,
    /** Last card received from the previous player; UI shows it, then clears with [GameClient.clearReceived]. */
    val received: ServerMsg.Received? = null,
    /** ✖ message, cleared with [GameClient.clearNotice]. */
    val notice: ServerMsg.Notice? = null,
    val lastDeclared: ServerMsg.Declared? = null,
    val finalPositions: Map<String, Int>? = null
)

class GameClient(private val scope: CoroutineScope) {
    private val http = HttpClient(CIO) { install(WebSockets) }
    private val outbox = Channel<ClientMsg>(Channel.UNLIMITED)
    private val _state = MutableStateFlow(ClientState())
    val state: StateFlow<ClientState> = _state

    private var job: Job? = null

    /**
     * Host phone: host = "127.0.0.1". Others: the host's hotspot IP
     * (usually 192.168.43.1 on Android; the lobby screen should show/QR the real one).
     * Reconnects automatically with the same playerId if the link drops.
     */
    fun connect(host: String, name: String, port: Int = DEFAULT_PORT, savedPlayerId: String? = null) {
        job?.cancel()
        _state.update { it.copy(playerId = savedPlayerId ?: it.playerId) }
        job = scope.launch {
            while (isActive) {
                try {
                    http.webSocket(host = host, port = port, path = GAME_PATH) {
                        _state.update { it.copy(connected = true) }
                        send(frame(ClientMsg.Join(name, _state.value.playerId)))
                        val sender = launch { for (m in outbox) send(frame(m)) }
                        try {
                            for (f in incoming) {
                                if (f is Frame.Text) handle(f.readText())
                            }
                        } finally {
                            sender.cancel()
                        }
                    }
                } catch (_: Exception) {
                    // fall through to retry
                }
                _state.update { it.copy(connected = false) }
                delay(1500)
            }
        }
    }

    fun disconnect() {
        job?.cancel()
        _state.value = ClientState()
    }

    // ---- actions from the UI ----
    fun configure(matchingCount: Int, cardNames: List<String>) = post(ClientMsg.Configure(matchingCount, cardNames))
    fun startGame() = post(ClientMsg.Start)
    fun passCard(cardId: Int) = post(ClientMsg.Pass(cardId))
    fun declare() = post(ClientMsg.Declare)
    fun clearNotice() = _state.update { it.copy(notice = null) }
    fun clearReceived() = _state.update { it.copy(received = null) }

    private fun post(m: ClientMsg) { outbox.trySend(m) }

    private fun frame(m: ClientMsg) = Frame.Text(ProtocolJson.encodeToString(ClientMsg.serializer(), m))

    private fun handle(text: String) {
        val msg = runCatching { ProtocolJson.decodeFromString(ServerMsg.serializer(), text) }.getOrNull() ?: return
        _state.update { s ->
            when (msg) {
                is ServerMsg.Joined -> s.copy(playerId = msg.playerId, isHost = msg.isHost)
                is ServerMsg.Lobby -> s.copy(lobby = msg)
                ServerMsg.Started -> s.copy(started = true)
                is ServerMsg.Hand -> s.copy(hand = msg.cards)
                is ServerMsg.State -> s.copy(table = msg.state, started = true)
                is ServerMsg.Received -> s.copy(received = msg)
                is ServerMsg.Declared -> s.copy(lastDeclared = msg)
                is ServerMsg.Notice -> s.copy(notice = msg)
                is ServerMsg.Over -> s.copy(finalPositions = msg.positions)
            }
        }
    }
}
