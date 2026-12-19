package com.cardbond.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** App-wide light/dark switch (saved in settings). */
object ThemeState {
    var dark by mutableStateOf(true)
}

object C {
    // dark = deep navy, light = bright sky blue (text stays white on both)
    val Blue0 get() = if (ThemeState.dark) Color(0xFF0B2578) else Color(0xFF2A67E0)
    val Blue1 get() = if (ThemeState.dark) Color(0xFF123BAA) else Color(0xFF4C97FF)
    val Blue2 get() = if (ThemeState.dark) Color(0xFF2B63F0) else Color(0xFF8CC4FF)
    val PanelBg get() = if (ThemeState.dark) Color(0xEE0B2070) else Color(0xEE1F55C8)
    val RowBg get() = if (ThemeState.dark) Color(0xCC0B2070) else Color(0xCC1F55C8)
    val NavBg get() = if (ThemeState.dark) Color(0xFF0A1C66) else Color(0xFF1B4DBF)
    val Gold = Color(0xFFFFC107)
    val Ink = Color(0xFF1B2250)
    val White = Color.White
    val Sub = Color(0xFFCFDBFF)
    val Red = Color(0xFFFF5252)
    val Green = Color(0xFF3DDC57)
    val RedBtn = Color(0xFFE53935)
    val GreenBtn = Color(0xFF2EB04A)
    val BlueBtn = Color(0xFF2F7BFF)
    val OrangeBtn = Color(0xFFFF9800)
    val PurpleBtn = Color(0xFF7E57F0)
}

val GoldRim = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFFFB300), Color(0xFFE08A00)))

// ---------------------------------------------------------------- background

@Composable
fun GameBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.Blue2, C.Blue1, C.Blue0)))) {
        Canvas(Modifier.fillMaxSize()) {
            rotate(-18f) {
                val step = 130f
                var y = -size.height
                while (y < size.height * 2) {
                    var x = -size.width
                    while (x < size.width * 2) {
                        drawRoundRect(
                            Color.White.copy(alpha = 0.05f), Offset(x, y), Size(88f, 88f),
                            CornerRadius(18f), style = Stroke(3f)
                        )
                        x += step
                    }
                    y += step
                }
            }
        }
        content()
    }
}

// ---------------------------------------------------------------- text

/** White text with a thick dark outline, like on real mobile games. */
@Composable
fun OutlinedText(
    text: String, size: Int, color: Color = Color.White,
    outline: Color = Color(0xFF0B2578), modifier: Modifier = Modifier, textAlign: TextAlign? = null
) {
    Box(modifier) {
        Text(
            text, color = outline, fontSize = size.sp, fontWeight = FontWeight.Black, textAlign = textAlign,
            style = TextStyle(drawStyle = Stroke(width = size * 0.6f, join = StrokeJoin.Round))
        )
        Text(text, color = color, fontSize = size.sp, fontWeight = FontWeight.Black, textAlign = textAlign)
    }
}

// ---------------------------------------------------------------- buttons and panels

/** Chunky 3D button: lighter face on top of a darker lip. */
@Composable
fun ChunkyButton(
    text: String, base: Color, modifier: Modifier = Modifier, icon: String? = null,
    enabled: Boolean = true, height: Int = 56, onClick: () -> Unit
) {
    val lip = lerp(base, Color.Black, 0.45f)
    val light = lerp(base, Color.White, 0.30f)
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier.fillMaxWidth().height((height + 6).dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height.dp).clip(shape).background(lip))
        Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().height(height.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(light, base)))
                .border(2.dp, lip, shape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().height((height / 2).dp)
                    .background(Color.White.copy(alpha = 0.16f))
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (icon != null) Text(icon, fontSize = 22.sp)
                OutlinedText(text, 19, outline = lip)
            }
        }
    }
}

/** Big square tile with a gold rim: picture on top, gold label at the bottom. */
@Composable
fun ModeTile(title: String, emoji: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(GoldRim).clickable(onClick = onClick).padding(3.dp)
    ) {
        Box(
            Modifier.fillMaxWidth().height(92.dp)
                .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4A86FF), Color(0xFF1B49C4)))),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 46.sp) }
        Box(
            Modifier.fillMaxWidth().height(40.dp)
                .clip(RoundedCornerShape(bottomStart = 13.dp, bottomEnd = 13.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFFFA000)))),
            contentAlignment = Alignment.Center
        ) { OutlinedText(title, 14, outline = Color(0xFF8A4B00), textAlign = TextAlign.Center) }
    }
}

@Composable
fun GoldPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GoldRim).padding(2.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.PanelBg).padding(14.dp),
            content = content
        )
    }
}

@Composable
fun RoundIcon(emoji: String, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(GoldRim).padding(2.5.dp).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFF3F7BFF), Color(0xFF1B49C4))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(emoji, fontSize = 20.sp) }
}

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) RoundIcon("←", onBack) else Spacer(Modifier.width(44.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { OutlinedText(title, 22) }
        Spacer(Modifier.width(44.dp))
    }
}

@Composable
fun BottomNav(selected: Int, items: List<Pair<String, String>>, onClick: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().background(C.NavBg).padding(top = 3.dp)) {
        items.forEachIndexed { i, (emoji, label) ->
            Column(
                Modifier.weight(1f).background(if (i == selected) Color(0xFF2B63F0) else Color.Transparent)
                    .clickable { onClick(i) }.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(emoji, fontSize = 22.sp)
                Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = C.White,
    unfocusedTextColor = C.White,
    focusedBorderColor = C.Gold,
    unfocusedBorderColor = Color(0xFFFFB300),
    cursorColor = C.Gold,
    focusedLabelColor = C.Gold,
    unfocusedLabelColor = C.Sub,
    focusedContainerColor = Color(0x66000000),
    unfocusedContainerColor = Color(0x44000000)
)

// ---------------------------------------------------------------- logo

@Composable
fun Logo(scale: Float = 1f) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("👑", fontSize = (30 * scale).sp)
        Box(Modifier.height((78 * scale).dp).width((220 * scale).dp), contentAlignment = Alignment.Center) {
            val suits = listOf("♠", "♥", "♣", "♦")
            val rots = listOf(-24f, -8f, 8f, 24f)
            suits.forEachIndexed { i, suit ->
                Box(
                    Modifier.offset(x = ((i - 1.5f) * 40 * scale).dp, y = (if (i == 1 || i == 2) -4 else 4).dp)
                        .rotate(rots[i])
                        .size(width = (46 * scale).dp, height = (64 * scale).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(suit, fontSize = (28 * scale).sp,
                        color = if (i == 1 || i == 3) Color(0xFFE53935) else Color(0xFF212121))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        val ringColors = listOf(Color(0xFFE53935), Color(0xFF43A047), Color(0xFFFFB300), Color(0xFF1E88E5))
        Row {
            "CARDBOND".forEachIndexed { i, ch ->
                val col = ringColors[i % 4]
                Box(
                    Modifier.padding(horizontal = 1.5.dp).size((34 * scale).dp).clip(CircleShape)
                        .background(Color.White).border((3 * scale).dp, col, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ch.toString(), color = col, fontWeight = FontWeight.Black, fontSize = (18 * scale).sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- cards and avatars

private val EMOJI = mapOf(
    "আম" to "🥭", "mango" to "🥭", "জাম" to "🍇", "কাঁঠাল" to "🍈", "লিচু" to "🍒",
    "পেয়ারা" to "🍐", "guava" to "🍐", "কলা" to "🍌", "banana" to "🍌", "আপেল" to "🍎", "apple" to "🍎",
    "আঙ্গুর" to "🍇", "আঙুর" to "🍇", "grape" to "🍇", "grapes" to "🍇", "তরমুজ" to "🍉", "watermelon" to "🍉",
    "কমলা" to "🍊", "orange" to "🍊", "আনারস" to "🍍", "pineapple" to "🍍", "নারকেল" to "🥥", "coconut" to "🥥",
    "স্ট্রবেরি" to "🍓", "strawberry" to "🍓", "লেবু" to "🍋", "lemon" to "🍋", "cherry" to "🍒", "peach" to "🍑",
    "pear" to "🍐", "খেজুর" to "🌴", "ডালিম" to "🔴", "পেঁপে" to "🧡"
)
private val FALLBACK = listOf("🌟", "🎈", "🔔", "🌙", "🔥", "💎", "🎯", "🍀", "⚡", "🎲", "🚀", "🌈")

fun emojiFor(name: String): String {
    val key = name.trim().lowercase()
    return EMOJI[key] ?: FALLBACK[(key.hashCode() and 0x7fffffff) % FALLBACK.size]
}

@Composable
fun CardFace(
    name: String?,
    width: Int = 76,
    selected: Boolean = false,
    locked: Boolean = false,
    fresh: Boolean = false,
    tilt: Float = 0f,
    onClick: (() -> Unit)? = null
) {
    val height = (width * 1.42f).toInt()
    val shape = RoundedCornerShape(12.dp)
    val bg = if (name == null) Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFD32F2F)))
    else Brush.verticalGradient(listOf(Color.White, Color(0xFFE6EBFF)))
    val borderColor = when {
        selected -> C.Gold
        fresh -> C.Green
        else -> Color(0x55000000)
    }
    var m = Modifier
        .rotate(tilt)
        .offset(y = if (selected) (-16).dp else 0.dp)
        .size(width.dp, height.dp)
        .clip(shape)
        .background(bg)
        .border(if (selected || fresh) 3.dp else 1.dp, borderColor, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)

    Box(m.alpha(if (locked) 0.55f else 1f), contentAlignment = Alignment.Center) {
        if (name == null) {
            Text("✖", fontSize = (width * 0.5f).sp, color = Color.White, fontWeight = FontWeight.Bold)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emojiFor(name), fontSize = (width * 0.42f).sp)
                Text(name, fontSize = (width * 0.17f).sp, color = C.Ink,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2,
                    modifier = Modifier.padding(horizontal = 3.dp))
            }
        }
        if (locked) Text("🔒", fontSize = 14.sp, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp))
    }
}

@Composable
fun CardBack(width: Int = 70) {
    val height = (width * 1.42f).toInt()
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.size(width.dp, height.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF3558E0), Color(0xFF1A2A8C))))
            .border(3.dp, Color.White, shape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("♠♥♣", fontSize = (width * 0.16f).sp, color = Color.White)
            Text("Card", fontSize = (width * 0.18f).sp, color = Color.White, fontWeight = FontWeight.Black)
            Text("Bond", fontSize = (width * 0.18f).sp, color = C.Gold, fontWeight = FontWeight.Black)
        }
    }
}

private val AVATAR_COLORS = listOf(
    0xFF7C4DFFL, 0xFF00B8D4L, 0xFFFF6D00L, 0xFFE91E63L, 0xFF43A047L, 0xFF5C6BC0L, 0xFFFFB300L, 0xFF26A69AL
)

@Composable
fun Avatar(name: String, size: Int = 44, ring: Boolean = false) {
    val col = Color(AVATAR_COLORS[(name.hashCode() and 0x7fffffff) % AVATAR_COLORS.size])
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(lerp(col, Color.White, 0.25f), col)))
            .border(if (ring) 3.dp else 0.dp, if (ring) C.Gold else Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = (size * 0.42f).sp)
    }
}

@Composable
fun StepperRow(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, Modifier.weight(1f), color = C.White, fontSize = 14.sp)
        RoundIcon("−") { if (value > min) onChange(value - 1) }
        OutlinedText("$value", 26, color = C.Gold, outline = Color(0xFF4A2B00))
        RoundIcon("+") { if (value < max) onChange(value + 1) }
    }
}

@Composable
fun OptionChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) GoldRim else Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color(0x22FFFFFF))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Color(0xFF4A2B00) else C.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
    }
}
