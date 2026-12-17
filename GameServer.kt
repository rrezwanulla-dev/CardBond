package com.cardbond.net

import com.cardbond.engine.*
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.routing.routing
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Runs on the Host phone. The host's own app also connects to it via ws://127.0.0.1.
 * All requests go through one mutex, so "who declared first" = order of arrival.
 */
class GameServer(private val port: Int = DEFAULT_PORT) {
    private val lock = Mutex()
    private val sessions = mutableMapOf<String, DefaultWebSocketServerSession>()
    private val names = linkedMapOf<String, String>()       // playerId -> display name
    private var hostId: String? = null
    private var matchingCount = 4
    private var cardNames: List<String> = emptyList()
    private var engine: GameEngine? = null
    private var server: ApplicationEngine? = null

    fun start() {
        server = embeddedServer(CIO, port = port, host = "0.0.0.0") {
            install(WebSockets)
            routing { webSocket(GAME_PATH) { handle(this) } }
        }.also { it.start(wait = false) }
    }

    fun stop() {
        server?.stop(500, 1000)
        server = null
    }

    // ---------------- connection loop ----------------

    private suspend fun handle(s: DefaultWebSocketServerSession) {
        var me: String? = null
        try {
            for (frame in s.incoming) {
                if (frame !is Frame.Text) continue
                val msg = runCatching {
                    ProtocolJson.decodeFromString(ClientMsg.serializer(), frame.readText())
                }.getOrNull() ?: continue
                lock.withLock { me = process(s, me, msg) }
            }
        } finally {
            lock.withLock {
                val id = me
                if (id != null && sessions[id] === s) {
                    sessions.remove(id)
                    if (engine == null) broadcastLobby()
                }
            }
        }
    }

    // ---------------- request handling (always under lock) ----------------

    private suspend fun process(s: DefaultWebSocketServerSession, me: String?, msg: ClientMsg): String? {
        if (msg is ClientMsg.Join) return join(s, me, msg)
        val id = me ?: return null

        when (msg) {
            is ClientMsg.Configure -> {
                if (id == hostId && engine == null) {
                    matchingCount = msg.matchingCount
                    cardNames = msg.cardNames.map { it.trim() }
                    broadcastLobby()
                }
            }
            ClientMsg.Start -> if (id == hostId && engine == null) startGame(id)
            is ClientMsg.Pass -> engine?.let { applyMove(id, it.passCard(id, msg.cardId)) }
            ClientMsg.Declare -> engine?.let { applyMove(id, it.declare(id)) }
            is ClientMsg.Join -> Unit
        }
        return id
    }

    private suspend fun join(s: DefaultWebSocketServerSession, me: String?, msg: ClientMsg.Join): String? {
        if (me != null) return me
        val known = msg.playerId?.takeIf { it in names }
        val id = when {
            known != null -> known                                   // reconnect
            engine != null -> {
                sendRaw(s, ServerMsg.Notice("GAME_STARTED", "খেলা শুরু হয়ে গেছে"))
                return null
            }
            else -> UUID.randomUUID().toString().also {
                names[it] = msg.name.trim().ifBlank { "খেলোয়াড়" }
                if (hostId == null) hostId = it
            }
        }
        sessions[id] = s
        sendRaw(s, ServerMsg.Joined(id, id == hostId))
        if (engine == null) broadcastLobby() else sendViewTo(id)
        return id
    }

    private suspend fun startGame(requester: String) {
        val cfg = GameConfig(names.map { Player(it.key, it.value) }, matchingCount, cardNames)
        val problem = cfg.validate()
        if (problem != null) {
            send(requester, ServerMsg.Notice("BAD_CONFIG", problem))
            return
        }
        engine = GameEngine.create(cfg)
        broadcast(ServerMsg.Started)
        names.keys.forEach { sendViewTo(it) }
    }

    private suspend fun applyMove(player: String, result: MoveResult) {
        when (result) {
            is MoveResult.Rejected -> send(player, ServerMsg.Notice(result.reason.name, reasonText(result.reason)))
            is MoveResult.Ok -> {
                for (ev in result.events) when (ev) {
                    is GameEvent.CardPassed ->
                        send(ev.to, ServerMsg.Received(names[ev.from].orEmpty(), ev.card.toDto()))
                    is GameEvent.Declared ->
                        broadcast(ServerMsg.Declared(names[ev.player].orEmpty(), ev.position))
                    is GameEvent.GameOver -> broadcast(ServerMsg.Over(ev.positions))
                    is GameEvent.TurnChanged -> Unit
                }
                names.keys.forEach { sendViewTo(it) }
            }
        }
    }

    // ---------------- sending ----------------

    /** Each phone gets ONLY its own hand plus the public state (hand sizes, not names of cards). */
    private suspend fun sendViewTo(id: String) {
        val e = engine ?: return
        send(id, ServerMsg.Hand(e.handOf(id).map { it.toDto() }))
        send(id, ServerMsg.State(e.publicState().toDto(names)))
    }

    private suspend fun broadcastLobby() {
        val players = names.map { LobbyPlayer(it.key, it.value, it.key in sessions) }
        broadcast(ServerMsg.Lobby(players, matchingCount, cardNames))
    }

    private suspend fun broadcast(msg: ServerMsg) = names.keys.forEach { send(it, msg) }

    private suspend fun send(id: String, msg: ServerMsg) {
        sessions[id]?.let { sendRaw(it, msg) }
    }

    private suspend fun sendRaw(s: DefaultWebSocketServerSession, msg: ServerMsg) {
        runCatching {
            s.send(Frame.Text(ProtocolJson.encodeToString(ServerMsg.serializer(), msg)))
        }
    }

    private fun reasonText(r: RejectReason) = when (r) {
        RejectReason.NOT_YOUR_TURN -> "এখন আপনার পালা নয়"
        RejectReason.CARD_NOT_IN_HAND -> "এই কার্ড আপনার হাতে নেই"
        RejectReason.INVALID_DECLARE -> "এখনো সব কার্ড মেলেনি"
        RejectReason.ALREADY_FINISHED -> "আপনি ইতিমধ্যে শেষ করেছেন"
        RejectReason.GAME_OVER -> "খেলা শেষ"
        RejectReason.UNKNOWN_PLAYER -> "অজানা খেলোয়াড়"
    }
}
