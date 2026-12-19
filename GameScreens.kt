package com.cardbond.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardbond.net.ClientState
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

// ------------------------------------------------------------------ Game

@Composable
fun GameScreen(s: S, st: ClientState) {
    val client = AppController.client
    val table = st.table!!
    val me = st.playerId
    val myTurn = table.current == me
    val myPos = table.positions[me]
    var selected by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(st.hand) { if (st.hand.none { it.id == selected }) selected = null }
    LaunchedEffect(st.notice) {
        if (st.notice != null) { delay(2500); client.clearNotice() }
    }

    val hand = st.hand.sortedBy { it.name ?: "~" }
    val counts = hand.filter { it.name != null }.groupingBy { it.name }.eachCount()
    val selectedCard = hand.firstOrNull { it.id == selected }
    val lockedSelected = selectedCard != null && selectedCard.id == st.lockedCardId
    val currentName = table.names[table.current].orEmpty()

    Column(Modifier.fillMaxSize()) {
        // status strip
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                val title = when {
                    myPos != null -> s.youWon(myPos)
                    myTurn -> s.yourTurn
                    else -> s.turnOf(currentName)
                }
                OutlinedText(title, 18, color = if (myTurn) C.Gold else C.White)
            }
            Text(
                "🏆 ${s.winnersLeft(table.winnerCount)}", color = C.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0x99000000)).padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // the table: everybody sits around a green felt oval, cards travel clockwise
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp)) {
            val w = maxWidth.value
            val h = maxHeight.value
            val n = table.seating.size
            val mi = table.seating.indexOf(me).coerceAtLeast(0)
            val av = if (n > 12) 30 else if (n > 8) 36 else 44
            val rx = w / 2f - (av / 2f + 14f)
            val ry = h / 2f - (av / 2f + 22f)

            Canvas(Modifier.fillMaxSize().padding(horizontal = av.dp / 2, vertical = (av / 2 + 10).dp)) {
                drawOval(brush = GoldRim, size = size)
                drawOval(
                    brush = Brush.radialGradient(listOf(Color(0xFF34A862), Color(0xFF0F5C33))),
                    topLeft = Offset(14f, 14f), size = Size(size.width - 28f, size.height - 28f)
                )
            }

            val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
                initialValue = 0.25f, targetValue = 0.9f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "glow"
            )

            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                CardBack(58)
                Spacer(Modifier.height(4.dp))
                Text(s.clockwise, color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp, textAlign = TextAlign.Center)
            }

            table.seating.forEachIndexed { i, id ->
                val k = (i - mi + n) % n
                val theta = Math.toRadians(90.0 + k * 360.0 / n)
                val dx = (rx * cos(theta)).toFloat()
                val dy = (ry * sin(theta)).toFloat()
                val nm = table.names[id].orEmpty()
                val pos = table.positions[id]
                val isCurrent = id == table.current

                Column(
                    Modifier.align(Alignment.Center).offset(x = dx.dp, y = dy.dp).width((av + 22).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCurrent) {
                            Box(Modifier.size((av + 14).dp).clip(CircleShape).background(C.Gold.copy(alpha = pulse)))
                        }
                        Avatar(nm, av, ring = isCurrent)
                        Box(
                            Modifier.align(Alignment.BottomEnd).clip(CircleShape)
                                .background(if (pos != null) C.Gold else Color(0xFF1B49C4))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                if (pos != null) "#$pos" else "${table.handSizes[id] ?: 0}",
                                color = if (pos != null) Color(0xFF4A2B00) else Color.White,
                                fontSize = 10.sp, fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Text(
                        nm + if (id == me) " ★" else "", color = Color.White, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center
                    )
                }
            }
        }

        // notices
        Box(Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
            val n = st.notice
            when {
                n != null -> Text(
                    "✖ ${s.notice(n.code, n.text)}", color = Color.White, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(C.RedBtn).padding(horizontal = 14.dp, vertical = 6.dp)
                )
                lockedSelected -> Text(s.lockedHint, color = C.Gold, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                st.lastDeclared != null -> Text(
                    s.declaredBanner(st.lastDeclared.playerName, st.lastDeclared.position),
                    color = C.Sub, fontSize = 12.sp, textAlign = TextAlign.Center
                )
            }
        }

        // my cards (private to this phone), fanned out a little
        val freshId = st.received?.card?.id
        Box(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp)) {
                hand.forEachIndexed { i, c ->
                    val tilt = (i - (hand.size - 1) / 2f) * 3f
                    Box(Modifier.padding(horizontal = 3.dp)) {
                        CardFace(
                            c.name, 72, selected = selected == c.id,
                            locked = c.id == st.lockedCardId, fresh = c.id == freshId, tilt = tilt
                        ) { selected = if (selected == c.id) null else c.id }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) {
                ChunkyButton(
                    s.sendCard, C.BlueBtn, icon = "📤", height = 52,
                    enabled = myTurn && selectedCard != null && !lockedSelected && myPos == null
                ) { selected?.let { client.passCard(it) } }
            }
            Box(Modifier.weight(1f)) {
                ChunkyButton(s.declare, C.OrangeBtn, icon = "✋", height = 52, enabled = myPos == null) { client.declare() }
            }
        }
    }

    st.received?.let { r ->
        val matches = counts[r.card.name] ?: 0
        val canDeclare = r.card.name != null && matches >= table.matchingCount
        AlertDialog(
            onDismissRequest = { client.clearReceived() },
            containerColor = C.Blue1,
            title = { OutlinedText(s.receivedTitle(r.fromName), 18, textAlign = TextAlign.Center) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CardFace(r.card.name, 110)
                    if (canDeclare) {
                        Spacer(Modifier.height(10.dp))
                        Text(s.haveMatching(matches), color = C.Gold, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    }
                }
            },
            confirmButton = {
                if (canDeclare) {
                    TextButton(onClick = { client.clearReceived(); client.declare() }) {
                        Text(s.declare, color = C.Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                } else {
                    TextButton(onClick = { client.clearReceived() }) { Text(s.ok, color = C.Gold, fontWeight = FontWeight.Bold) }
                }
            },
            dismissButton = {
                if (canDeclare) {
                    TextButton(onClick = { client.clearReceived() }) { Text(s.ok, color = C.Sub) }
                }
            }
        )
    }
}

// ------------------------------------------------------------------ Results

private data class Confetti(val x: Float, val y: Float, val color: Color, val size: Float)

@Composable
fun OverScreen(s: S, st: ClientState) {
    val table = st.table!!
    val winners = st.finalPositions.orEmpty().entries.sortedBy { it.value }
    val losers = table.seating.filter { it !in st.finalPositions.orEmpty().keys }
    val medals = listOf("🥇", "🥈", "🥉")
    val confetti = remember {
        val r = kotlin.random.Random(7)
        val palette = listOf(Color(0xFFFFC107), Color(0xFFFF5252), Color(0xFF3DDC57), Color(0xFF40C4FF), Color(0xFFE040FB))
        List(70) { Confetti(r.nextFloat(), r.nextFloat(), palette[r.nextInt(palette.size)], 6f + r.nextFloat() * 10f) }
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            confetti.forEach {
                drawRect(it.color, Offset(it.x * size.width, it.y * size.height * 0.75f), Size(it.size, it.size * 1.7f))
            }
        }
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(150.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0x99FFC107), Color.Transparent)))
                    )
                    Text("🏆", fontSize = 90.sp)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(GoldRim).padding(horizontal = 30.dp, vertical = 6.dp)
                ) { OutlinedText(s.congrats, 28, outline = Color(0xFF8A4B00)) }
                Spacer(Modifier.height(6.dp))
                winners.forEach { (id, pos) ->
                    val nm = table.names[id].orEmpty()
                    val mine = id == st.playerId
                    GoldPanel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(medals.getOrNull(pos - 1) ?: "#$pos", fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Avatar(nm, 38, ring = mine)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                nm + if (mine) " ★" else "", Modifier.weight(1f),
                                color = if (mine) C.Gold else C.White, fontWeight = FontWeight.Black, fontSize = 18.sp
                            )
                        }
                    }
                }
                if (losers.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(s.losersTitle, color = C.Sub, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    losers.forEach { id ->
                        val nm = table.names[id].orEmpty()
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.RowBg).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Avatar(nm, 30)
                            Spacer(Modifier.width(10.dp))
                            Text(nm + if (id == st.playerId) " ★" else "", color = C.Sub, fontSize = 15.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (st.isHost) {
                    ChunkyButton(s.playAgain, C.PurpleBtn, icon = "🔁") { AppController.client.playAgain() }
                } else {
                    Text(s.waitHostAgain, color = C.Sub, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                TextButton(onClick = { AppController.leave() }, modifier = Modifier.fillMaxWidth()) {
                    Text(s.backHome, color = C.Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
