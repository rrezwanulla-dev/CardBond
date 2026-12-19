package com.cardbond.app

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardbond.engine.DEFAULT_CARD_NAMES
import com.cardbond.engine.winnersFor
import com.cardbond.net.ClientState
import com.cardbond.net.DiscoveredRoom
import com.cardbond.net.Discovery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

enum class Page { HOME, CREATE, JOIN, HOWTO, SETTINGS }

@Composable
fun CardBondApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("cardbond", Context.MODE_PRIVATE) }
    remember { ThemeState.dark = prefs.getBoolean("dark", true) }
    var lang by remember { mutableStateOf(if (prefs.getString("lang", "bn") == "en") Lang.EN else Lang.BN) }
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var page by remember { mutableStateOf(Page.HOME) }
    var splash by remember { mutableStateOf(true) }
    var showEdit by remember { mutableStateOf(false) }
    val s = remember(lang) { S(lang) }
    val st by AppController.client.state.collectAsState()

    LaunchedEffect(Unit) { delay(1600); splash = false }
    LaunchedEffect(st.playerId) { if (st.playerId == null) page = Page.HOME }
    BackHandler(enabled = !splash && st.playerId == null && page != Page.HOME) { page = Page.HOME }

    fun saveName(n: String) { name = n.trim(); prefs.edit().putString("name", name).apply() }
    fun setLang(l: Lang) { lang = l; prefs.edit().putString("lang", if (l == Lang.EN) "en" else "bn").apply() }
    fun setDark(d: Boolean) { ThemeState.dark = d; prefs.edit().putBoolean("dark", d).apply() }

    MaterialTheme(colorScheme = darkColorScheme(primary = C.Gold, background = C.Blue0, surface = C.Blue1)) {
        GameBackground {
            when {
                splash -> SplashScreen(s)
                st.finalPositions != null && st.table != null -> OverScreen(s, st)
                st.started && st.table != null -> GameScreen(s, st)
                st.playerId != null -> LobbyScreen(s, st)
                name.isBlank() -> WelcomeScreen(s) { saveName(it) }
                else -> when (page) {
                    Page.HOME -> HomeScreen(s, name, onEdit = { showEdit = true }, go = { page = it })
                    Page.CREATE -> CreateScreen(s, name) { page = Page.HOME }
                    Page.JOIN -> JoinScreen(s, name) { page = Page.HOME }
                    Page.HOWTO -> HowToScreen(s) { page = Page.HOME }
                    Page.SETTINGS -> SettingsScreen(
                        s, name, lang, ThemeState.dark,
                        onLang = { setLang(it) }, onDark = { setDark(it) },
                        onEdit = { showEdit = true }, onBack = { page = Page.HOME }
                    )
                }
            }
            if (showEdit) NameDialog(s, name, onDismiss = { showEdit = false }) { saveName(it); showEdit = false }
        }
    }
}

// ------------------------------------------------------------------ Splash

@Composable
fun SplashScreen(s: S) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Logo(1.15f)
        Spacer(Modifier.height(10.dp))
        OutlinedText(s.tagline, 16)
        Spacer(Modifier.height(44.dp))
        CircularProgressIndicator(color = C.Gold)
    }
}

// ------------------------------------------------------------------ Home

@Composable
fun HomeScreen(s: S, name: String, onEdit: () -> Unit, go: (Page) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, 44, ring = true)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.clickable(onClick = onEdit)) {
                OutlinedText(name, 17)
                Text("✎ ${s.edit}", color = C.Sub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            RoundIcon("⚙") { go(Page.SETTINGS) }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            Logo(1f)
            OutlinedText(s.tagline, 14)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeTile(s.createRoom, "🏠", Modifier.weight(1f)) { go(Page.CREATE) }
                ModeTile(s.joinRoom, "📡", Modifier.weight(1f)) { go(Page.JOIN) }
                ModeTile(s.howToPlay, "📖", Modifier.weight(1f)) { go(Page.HOWTO) }
            }
            GoldPanel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🃏", fontSize = 28.sp)
                    Text(s.bannerText, color = C.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        BottomNav(0, listOf("🏠" to s.navHome, "📖" to s.navRules, "⚙" to s.navSettings)) { i ->
            when (i) { 1 -> go(Page.HOWTO); 2 -> go(Page.SETTINGS) }
        }
    }
}

// ------------------------------------------------------------------ Create room

@Composable
fun CreateScreen(s: S, playerName: String, onBack: () -> Unit) {
    var count by remember { mutableStateOf(4) }
    val names = remember { mutableStateListOf<String>().apply { addAll(DEFAULT_CARD_NAMES) } }
    var showAdd by remember { mutableStateOf(false) }
    var starting by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(s.createTitle, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoldPanel {
                Text("🎮 ${s.gameSettings}", color = C.Gold, fontWeight = FontWeight.Black, fontSize = 17.sp)
                Spacer(Modifier.height(10.dp))
                StepperRow(s.matchingCountLabel, count, 2, 8) { count = it }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { OutlinedText(s.cardNamesLabel, 15) }
                Box(Modifier.width(140.dp)) { ChunkyButton("+ ${s.addCard}", C.BlueBtn, height = 42) { showAdd = true } }
            }
            names.forEachIndexed { i, n ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GoldRim).padding(2.dp)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xFFF4F6FF)).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(emojiFor(n), fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(n, Modifier.weight(1f), color = C.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(C.RedBtn)
                            .clickable { if (names.size > 2) names.removeAt(i) },
                        contentAlignment = Alignment.Center
                    ) { Text("−", color = Color.White, fontWeight = FontWeight.Black) }
                }
            }
            GoldPanel {
                Text("ℹ ${s.eachCardInfo(count)}", color = C.White, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(s.namesInfo, color = C.Sub, fontSize = 12.sp)
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(s.hotspotFirst, color = C.Sub, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            ChunkyButton(if (starting) s.starting else s.startServer, C.GreenBtn, icon = "🚀", enabled = !starting) {
                starting = true
                AppController.host(playerName, count, names.toList())
            }
        }
    }

    if (showAdd) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = C.Blue1,
            title = { Text(s.newCardTitle, color = C.White) },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, colors = fieldColors()) },
            confirmButton = {
                TextButton(onClick = {
                    val n = text.trim()
                    if (n.isNotEmpty() && n !in names) names.add(n)
                    showAdd = false
                }) { Text(s.add, color = C.Gold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancel, color = C.Sub) } }
        )
    }
}

// ------------------------------------------------------------------ Join room

@Composable
fun JoinScreen(s: S, playerName: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val rooms = remember { mutableStateMapOf<String, DiscoveredRoom>() }
    var pending by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    var ip by remember { mutableStateOf(Discovery.gatewayIp(ctx) ?: "192.168.43.1") }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            Discovery.listen(ctx) { r -> rooms[r.ip] = r.copy(seen = System.currentTimeMillis()) }
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            val now = System.currentTimeMillis()
            rooms.filter { now - it.value.seen > 4500 }.keys.toList().forEach { rooms.remove(it) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(s.joinTitle, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoldPanel {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📡", fontSize = 46.sp)
                    OutlinedText(s.connectToHost, 18)
                    Spacer(Modifier.height(4.dp))
                    Text(s.connectHint, color = C.Sub, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            OutlinedText(s.availableRooms, 16)
            if (rooms.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = C.Gold, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text(s.searching, color = C.Sub)
                }
            }
            rooms.values.sortedBy { it.info.hostName }.forEach { r ->
                val joinable = !r.info.started && r.info.players < r.info.max && !pending
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GoldRim).padding(2.5.dp)
                        .clip(RoundedCornerShape(14.dp)).background(Color(0xFFF4F6FF))
                        .clickable(enabled = joinable) {
                            pending = true
                            AppController.join(r.ip, playerName, r.info.port)
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("👑", fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.roomOf(r.info.hostName), color = C.Ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text(if (r.info.started) s.roomRunning else r.ip, color = Color(0xFF5A6390), fontSize = 12.sp)
                    }
                    Text("👥 ${r.info.players}/${r.info.max}", color = C.Ink, fontWeight = FontWeight.Bold)
                }
            }
            if (pending) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = C.Gold, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text(s.connecting, color = C.White)
                    TextButton(onClick = { pending = false; AppController.leave() }) { Text(s.cancel, color = C.Gold) }
                }
            }
            TextButton(onClick = { showManual = !showManual }) { Text(s.manualIp, color = C.Gold, fontWeight = FontWeight.Bold) }
            if (showManual) {
                OutlinedTextField(
                    value = ip, onValueChange = { ip = it }, label = { Text(s.hostIpLabel) },
                    singleLine = true, colors = fieldColors(), shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ChunkyButton(s.connect, C.GreenBtn, icon = "🔗", enabled = !pending) {
                    pending = true
                    AppController.join(ip, playerName)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

// ------------------------------------------------------------------ How to play

@Composable
fun HowToScreen(s: S, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(s.howTitle, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            s.rules.forEachIndexed { i, r ->
                GoldPanel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(GoldRim),
                            contentAlignment = Alignment.Center
                        ) { Text("${i + 1}", color = Color(0xFF4A2B00), fontWeight = FontWeight.Black, fontSize = 17.sp) }
                        Spacer(Modifier.width(12.dp))
                        Text(r, color = C.White, fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

// ------------------------------------------------------------------ Lobby

@Composable
fun LobbyScreen(s: S, st: ClientState) {
    val client = AppController.client
    val lobby = st.lobby
    val players = lobby?.players.orEmpty()
    val count = lobby?.matchingCount ?: 4
    val me = st.playerId

    BackHandler(enabled = true) { AppController.leave() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(s.lobbyTitle) { AppController.leave() }
        if (!st.connected) {
            Text(
                s.disconnectedRetry, color = Color.White, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().background(C.RedBtn).padding(8.dp)
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val hostName = players.firstOrNull()?.name.orEmpty()
            GoldPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑", fontSize = 34.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        OutlinedText(s.roomOf(hostName), 18, color = C.Gold, outline = Color(0xFF3B2400))
                        if (st.isHost) Text("${s.yourIp}: ${LocalIp.find() ?: "-"}", color = C.Sub, fontSize = 12.sp)
                    }
                }
            }
            GoldPanel {
                Text("👥 ${s.playersJoined(players.size)}", color = C.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("🃏 ${s.matchingInfo(count)}", color = C.White)
                Spacer(Modifier.height(4.dp))
                Text("🏆 ${s.winnersInfo(winnersFor(players.size))}", color = C.White)
            }
            players.forEachIndexed { i, p ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.RowBg).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(p.name, 40, ring = p.id == me)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        p.name + if (p.id == me) " ★" else "",
                        Modifier.weight(1f), color = C.White, fontWeight = FontWeight.Bold, fontSize = 16.sp
                    )
                    if (i == 0) Text("👑", fontSize = 18.sp)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(12.dp).clip(CircleShape).background(if (p.connected) C.Green else Color.Gray))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (st.isHost) {
                if (players.size < 2) Text(s.needTwo, color = C.Sub, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                ChunkyButton(s.startGame, C.GreenBtn, icon = "🚀", enabled = players.size >= 2) { client.startGame() }
            } else {
                Text(s.waitHost, color = C.Sub, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            TextButton(onClick = { AppController.leave() }, modifier = Modifier.fillMaxWidth()) {
                Text(s.leaveRoom, color = C.Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ------------------------------------------------------------------ First start, name, settings

@Composable
fun WelcomeScreen(s: S, onDone: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Logo(1f)
        Spacer(Modifier.height(26.dp))
        OutlinedText(s.welcomeTitle, 28)
        Spacer(Modifier.height(6.dp))
        Text(s.welcomeSub, color = C.Sub, textAlign = TextAlign.Center, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it }, label = { Text(s.yourName) }, singleLine = true,
            colors = fieldColors(), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))
        ChunkyButton(s.continueBtn, C.GreenBtn, enabled = text.isNotBlank()) { onDone(text) }
    }
}

@Composable
fun NameDialog(s: S, current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = C.Blue1,
        title = { OutlinedText(s.editNameTitle, 18) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it }, label = { Text(s.yourName) },
                singleLine = true, colors = fieldColors()
            )
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onSave(text) }) {
                Text(s.save, color = C.Gold, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel, color = C.Sub) } }
    )
}

@Composable
fun SettingsScreen(
    s: S, name: String, lang: Lang, dark: Boolean,
    onLang: (Lang) -> Unit, onDark: (Boolean) -> Unit, onEdit: () -> Unit, onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(s.settings, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GoldPanel {
                OutlinedText(s.profile, 16)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(name, 48, ring = true)
                    Spacer(Modifier.width(12.dp))
                    Text(name, Modifier.weight(1f), color = C.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Box(Modifier.width(110.dp)) { ChunkyButton(s.edit, C.BlueBtn, height = 40, onClick = onEdit) }
                }
            }
            GoldPanel {
                OutlinedText(s.themeTitle, 16)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OptionChip("🌙 ${s.darkMode}", dark, Modifier.weight(1f)) { onDark(true) }
                    OptionChip("☀ ${s.lightMode}", !dark, Modifier.weight(1f)) { onDark(false) }
                }
            }
            GoldPanel {
                OutlinedText(s.languageTitle, 16)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OptionChip("বাংলা", lang == Lang.BN, Modifier.weight(1f)) { onLang(Lang.BN) }
                    OptionChip("English", lang == Lang.EN, Modifier.weight(1f)) { onLang(Lang.EN) }
                }
            }
        }
    }
}
