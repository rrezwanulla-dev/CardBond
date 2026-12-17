package com.cardbond.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardbond.net.CardDto
import kotlinx.coroutines.delay

@Composable
fun CardBondApp() {
    var lang by remember { mutableStateOf(Lang.BN) }
    var darkChoice by remember { mutableStateOf<Boolean?>(null) }
    val dark = darkChoice ?: isSystemInDarkTheme()
    val s = remember(lang) { S(lang) }
    val client = AppController.client
    val st by client.state.collectAsState()

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CardBond", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Row {
                        TextButton(onClick = { lang = if (lang == Lang.BN) Lang.EN else Lang.BN }) {
                            Text(if (lang == Lang.BN) "EN" else "বাংলা")
                        }
                        TextButton(onClick = { darkChoice = !dark }) { Text(if (dark) "☀" else "🌙") }
                    }
                }
                Box(Modifier.fillMaxSize()) {
                    when {
                        st.finalPositions != null -> OverScreen(s, st)
                        st.started && st.table != null -> GameScreen(s, st)
                        st.playerId != null -> LobbyScreen(s, st)
                        else -> HomeScreen(s)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Home

@Composable
fun HomeScreen(s: S) {
    var name by remember { mutableStateOf("") }
    var ip by remember { mutableStateOf("192.168.43.1") }
    var pending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name, onValueChange = { name = it; error = false },
            label = { Text(s.yourName) }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        if (error) Text(s.needName, color = MaterialTheme.colorScheme.error)

        Text(s.hostHint, fontSize = 13.sp)
        Button(
            onClick = {
                if (name.isBlank()) error = true else { pending = true; AppController.host(name) }
            },
            enabled = !pending, modifier = Modifier.fillMaxWidth()
        ) { Text(s.createRoom) }

        OutlinedTextField(
            value = ip, onValueChange = { ip = it },
            label = { Text(s.hostIpLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = {
                if (name.isBlank()) error = true else { pending = true; AppController.join(ip, name) }
            },
            enabled = !pending, modifier = Modifier.fillMaxWidth()
        ) { Text(s.joinRoom) }

        if (pending) {
            Text(s.connecting)
            TextButton(onClick = { pending = false; AppController.leave() }) { Text(s.cancel) }
        }
    }
}

// ------------------------------------------------------------------ Lobby

@Composable
fun LobbyScreen(s: S, st: com.cardbond.net.ClientState) {
    val client = AppController.client
    val lobby = st.lobby
    var count by remember { mutableStateOf(4) }
    var namesText by remember { mutableStateOf("আম, জাম, কাঁঠাল, লিচু") }
    val names = namesText.split(",", "،", "\n").map { it.trim() }.filter { it.isNotEmpty() }
    val playerCount = lobby?.players?.size ?: 0

    if (st.isHost) {
        // push host settings to the server whenever they change
        LaunchedEffect(count, namesText) { client.configure(count, names) }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(s.lobby, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (!st.connected) Text(s.disconnected, color = MaterialTheme.colorScheme.error)
        if (st.isHost) Text("${s.yourIp}: ${LocalIp.find() ?: "-"}", fontWeight = FontWeight.Medium)

        Text(s.players, fontWeight = FontWeight.Medium)
        lobby?.players?.forEachIndexed { i, p ->
            Text("${i + 1}. ${p.name} ${if (p.connected) "●" else "○"}")
        }

        if (st.isHost) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.matchingCount, Modifier.weight(1f))
                OutlinedButton(onClick = { if (count > 2) count-- }) { Text("−") }
                Text("$count", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { if (count < 8) count++ }) { Text("+") }
            }
            OutlinedTextField(
                value = namesText, onValueChange = { namesText = it },
                label = { Text(s.cardNamesLabel) }, modifier = Modifier.fillMaxWidth()
            )
            val ok = playerCount >= 2 && names.size == playerCount
            if (names.size != playerCount) {
                Text(s.namesNeeded(names.size, playerCount), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
            Button(onClick = { client.startGame() }, enabled = ok, modifier = Modifier.fillMaxWidth()) {
                Text(s.start)
            }
        } else {
            lobby?.let {
                Text("${s.matchingCount}: ${it.matchingCount}")
                Text(it.cardNames.joinToString(", "))
            }
            Text(s.waitHost)
        }
        TextButton(onClick = { AppController.leave() }) { Text(s.cancel) }
    }
}

// ------------------------------------------------------------------ Game

@Composable
fun GameScreen(s: S, st: com.cardbond.net.ClientState) {
    val client = AppController.client
    val table = st.table!!
    val me = st.playerId
    val myTurn = table.current == me
    val myPosition = table.positions[me]
    var selected by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(st.hand) { if (st.hand.none { it.id == selected }) selected = null }
    LaunchedEffect(st.notice) { if (st.notice != null) { delay(2500); client.clearNotice() } }

    Column(
        Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // status line
        val status = when {
            myPosition != null -> s.finished(myPosition)
            myTurn -> s.yourTurn
            else -> s.turnOf(table.names[table.current].orEmpty())
        }
        Text(status, fontSize = 18.sp, fontWeight = FontWeight.Bold)

        st.notice?.let {
            Text(
                "✖ ${s.notice(it.code, it.text)}",
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.errorContainer).padding(10.dp)
            )
        }
        st.lastDeclared?.let { Text(s.declaredBanner(it.playerName, it.position), fontSize = 13.sp) }

        // seating order: who passes to whom
        Text(s.table, fontWeight = FontWeight.Medium)
        table.seating.forEach { id ->
            val isCurrent = id == table.current
            val pos = table.positions[id]
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val label = (if (isCurrent) "▶ " else "") + table.names[id].orEmpty() + if (id == me) " ★" else ""
                    Text(label, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal)
                    Text(if (pos != null) s.position(pos) else s.cards(table.handSizes[id] ?: 0))
                }
            }
        }

        // my cards (only on this phone)
        Text(s.yourCards, fontWeight = FontWeight.Medium)
        val freshId = st.received?.card?.id
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 12.dp)) {
            st.hand.sortedBy { it.name ?: "~" }.forEach { c ->
                CardTile(c, selected == c.id, c.id == freshId) { selected = if (selected == c.id) null else c.id }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { selected?.let { client.passCard(it) } },
                enabled = myTurn && selected != null && myPosition == null,
                modifier = Modifier.weight(1f)
            ) { Text(s.pass) }
            OutlinedButton(
                onClick = { client.declare() },
                enabled = myPosition == null,
                modifier = Modifier.weight(1f)
            ) { Text(s.declare) }
        }
        Spacer(Modifier.height(24.dp))
    }

    st.received?.let { r ->
        AlertDialog(
            onDismissRequest = { client.clearReceived() },
            title = { Text(s.receivedTitle(r.fromName)) },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CardTile(r.card, selected = false, fresh = true) {}
                }
            },
            confirmButton = { TextButton(onClick = { client.clearReceived() }) { Text(s.ok) } }
        )
    }
}

@Composable
fun CardTile(card: CardDto, selected: Boolean, fresh: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val bg = when {
        card.name == null -> MaterialTheme.colorScheme.errorContainer
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = if (fresh) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
    Box(
        Modifier
            .padding(4.dp)
            .offset(y = if (selected) (-10).dp else 0.dp)
            .size(width = 76.dp, height = 108.dp)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(if (fresh) 3.dp else 1.dp, borderColor), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            card.name ?: "✖",
            fontSize = if (card.name == null) 32.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(4.dp)
        )
    }
}

// ------------------------------------------------------------------ Results

@Composable
fun OverScreen(s: S, st: com.cardbond.net.ClientState) {
    val names = st.table?.names.orEmpty()
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(s.gameOver, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        st.finalPositions.orEmpty().entries.sortedBy { it.value }.forEach { (id, pos) ->
            Text("${s.position(pos)}  —  ${names[id].orEmpty()}", fontSize = 18.sp)
        }
        Button(onClick = { AppController.leave() }, modifier = Modifier.fillMaxWidth()) { Text(s.backHome) }
    }
}
