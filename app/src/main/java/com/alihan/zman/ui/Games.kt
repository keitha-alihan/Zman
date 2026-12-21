package com.alihan.zman.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alihan.zman.data.Content
import com.alihan.zman.data.Progress
import com.alihan.zman.data.Word
import com.alihan.zman.engine.Roast
import com.alihan.zman.engine.Sfx
import com.alihan.zman.engine.TextMatch
import com.alihan.zman.engine.Voice
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Game(val id: String, val emoji: String, val title: String, val desc: String, val c1: Long, val c2: Long) {
    SPEAK_OR_DIE("speak", "💀", "Speak or Die", "Süre bitmeden İngilizcesini söyle. 3 canın var.", 0xFFEF4444, 0xFF7F1D1D),
    WORD_RUSH("rush", "⚡", "Kelime Koşusu", "60 saniyede en çok kelimeyi bil. Kombo yap!", 0xFF3B82F6, 0xFF1E3A8A),
    TRUE_FALSE("tf", "⚖️", "Doğru mu Yanlış mı", "Eşleşme doğru mu? 45 saniye, hızlı ol.", 0xFF10B981, 0xFF064E3B),
}

fun gamePool(progress: Progress): List<Word> {
    val units = Content.mainUnits.filter { progress.isUnitUnlocked(it) }
    val words = units.flatMap { it.words }
    return if (words.size >= 12) words else Content.mainUnits.take(2).flatMap { it.words }
}

@Composable
fun GameCard(g: Game, best: Int, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(g.c1), Color(g.c2))))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
            .clickable { onClick() }
    ) {
        Text(g.emoji, fontSize = 78.sp, modifier = Modifier.align(Alignment.CenterEnd).offset(x = 10.dp).padding(end = 8.dp))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 18.dp, end = 100.dp)) {
            Text(g.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(g.desc, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text("🏆 Rekor: $best", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun GameScreen(game: Game, progress: Progress, onBack: () -> Unit) {
    var phase by remember { mutableIntStateOf(0) } // 0 intro, 1 playing, 2 over
    var score by remember { mutableIntStateOf(0) }
    var record by remember { mutableStateOf(false) }
    var overLine by remember { mutableStateOf("") }
    var round by remember { mutableIntStateOf(0) }

    BackHandler { Voice.stop(); onBack() }

    fun finish(s: Int) {
        score = s
        record = progress.submitScore(game.id, s)
        val xp = when (game) {
            Game.SPEAK_OR_DIE -> s * 3
            Game.WORD_RUSH -> s / 10
            Game.TRUE_FALSE -> s
        }.coerceIn(1, 40)
        progress.addXp(xp)
        overLine = Roast.say(if (record && s > 0) Roast.Ev.RECORD else Roast.Ev.GAME_OVER)
        Sfx.complete()
        phase = 2
    }

    Box(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding()) {
        when (phase) {
            0 -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth()) {
                    Text("✕", color = Z.Sub, fontSize = 26.sp, modifier = Modifier.clickable { onBack() }.padding(6.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(game.emoji, fontSize = 80.sp)
                Text(game.title, color = Color(game.c1), fontWeight = FontWeight.Black, fontSize = 34.sp)
                Text(game.desc, color = Z.Sub, textAlign = TextAlign.Center, fontSize = 16.sp)
                Spacer(Modifier.height(24.dp))
                MascotSays(remember { Roast.line(Roast.Ev.IDLE) }, Mood.SMUG, 96.dp)
                Spacer(Modifier.height(16.dp))
                Text("🏆 Rekorun: ${progress.bests[game.id] ?: 0}", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                ChunkyButton("BAŞLA", Modifier.fillMaxWidth(), color = Color(game.c1), dark = Color(game.c2), textColor = Color.White) {
                    score = 0; round += 1; phase = 1
                }
            }
            1 -> key(round) {
                when (game) {
                    Game.SPEAK_OR_DIE -> SpeakOrDie(progress, onQuit = { phase = 0 }) { finish(it) }
                    Game.WORD_RUSH -> WordRush(progress, onQuit = { phase = 0 }) { finish(it) }
                    Game.TRUE_FALSE -> TrueFalse(progress, onQuit = { phase = 0 }) { finish(it) }
                }
            }
            else -> Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.weight(1f))
                    Mascot(190.dp, if (record && score > 0) Mood.CHEER else Mood.ANGRY)
                    SpeechBubble(overLine)
                    Spacer(Modifier.height(18.dp))
                    Text(if (record && score > 0) "YENİ REKOR!" else "OYUN BİTTİ", color = if (record) Z.Gold else Z.Coral,
                        fontWeight = FontWeight.Black, fontSize = 30.sp, letterSpacing = 2.sp)
                    Text("$score", color = Z.Text, fontWeight = FontWeight.Black, fontSize = 72.sp)
                    Text("Rekor: ${progress.bests[game.id] ?: 0}", color = Z.Sub, fontSize = 16.sp)
                    Spacer(Modifier.weight(1f))
                    ChunkyButton("TEKRAR OYNA", Modifier.fillMaxWidth(), color = Color(game.c1), dark = Color(game.c2), textColor = Color.White) {
                        score = 0; round += 1; phase = 1
                    }
                    Spacer(Modifier.height(10.dp))
                    ChunkyButton("ÇIK", Modifier.fillMaxWidth(), color = Z.Card2, dark = Z.Line, textColor = Z.Text) { onBack() }
                }
                if (record && score > 0) Confetti(Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun GameHeader(left: String, right: String, timeFrac: Float, color: Color, onQuit: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✕", color = Z.Sub, fontSize = 24.sp, modifier = Modifier.clickable { Voice.stop(); onQuit() }.padding(end = 12.dp))
            Text(left, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Text(right, color = Z.Gold, fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
        Spacer(Modifier.height(10.dp))
        GradientBar(timeFrac, Modifier.fillMaxWidth(),
            if (timeFrac < 0.25f) listOf(Z.Coral, Z.CoralDark) else listOf(color, color.copy(alpha = 0.7f)))
    }
}

@Composable
private fun RoastStrip(text: String, mood: Mood) {
    AnimatedContent(text, label = "roast", transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() }) { t ->
        if (t.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Mascot(64.dp, mood)
                Spacer(Modifier.width(6.dp))
                SpeechBubble(t)
            }
        } else Spacer(Modifier.height(64.dp))
    }
}

// ------------------------------------------------------------------ Speak or Die

@Composable
private fun SpeakOrDie(progress: Progress, onQuit: () -> Unit, onOver: (Int) -> Unit) {
    val pool = remember { gamePool(progress).shuffled() }
    var idx by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var limit by remember { mutableFloatStateOf(10f) }
    var left by remember { mutableFloatStateOf(10f) }
    var listening by remember { mutableStateOf(false) }
    var roast by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf(Mood.SMUG) }
    var heard by remember { mutableStateOf("") }
    var over by remember { mutableStateOf(false) }
    val word = pool[idx % pool.size]

    fun nextWord(success: Boolean) {
        if (success) {
            score += 1; Sfx.correct(); mood = Mood.CHEER
            limit = (limit - 0.5f).coerceAtLeast(5f)
            roast = if (score % 3 == 0) Roast.say(Roast.Ev.COMBO) else Roast.line(Roast.Ev.CORRECT)
        } else {
            lives -= 1; Sfx.wrong(); mood = Mood.ANGRY
            roast = Roast.say(Roast.Ev.WRONG) + "  (${word.en})"
            if (lives <= 0) { over = true; return }
        }
        idx += 1; left = limit; heard = ""
    }

    LaunchedEffect(over) {
        if (over) { delay(1600); onOver(score) }
    }
    LaunchedEffect(idx, over) {
        while (!over) {
            delay(100)
            if (!listening) {
                left -= 0.1f
                if (left <= 0f) { nextWord(false); break }
            }
        }
    }

    val listen = rememberSpeechInput { results ->
        listening = false
        if (results.isEmpty()) return@rememberSpeechInput
        val best = results.maxByOrNull { TextMatch.speechScore(it, word.en) } ?: return@rememberSpeechInput
        heard = best
        nextWord(TextMatch.speechScore(best, word.en) >= 0.75)
    }

    Column(Modifier.fillMaxSize()) {
        GameHeader("❤️".repeat(lives.coerceAtLeast(0)) + "🖤".repeat((3 - lives).coerceAtLeast(0)), "$score", left / limit, Color(0xFFEF4444), onQuit)
        RoastStrip(roast, mood)
        Spacer(Modifier.weight(1f))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("İngilizcesini söyle:", color = Z.Sub, fontSize = 15.sp)
            AnimatedContent(idx, label = "w", transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) }) { _ ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(word.emoji, fontSize = 84.sp)
                    Text(word.tr, color = Z.Text, fontWeight = FontWeight.Black, fontSize = 38.sp, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("%.1f sn".format(left.coerceAtLeast(0f)), color = if (left < 3f) Z.Coral else Z.Sub, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            if (heard.isNotEmpty()) Text("Duyduğum: \"$heard\"", color = Z.Sub, fontSize = 14.sp)
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.fillMaxWidth().padding(bottom = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MicButton(120.dp, active = !over) { if (!over) { listening = true; listen() } }
            Text("Dokun ve söyle!", color = Z.Sub, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Pas geç (can gider)", color = Z.Coral.copy(alpha = 0.8f), fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(enabled = !over) { nextWord(false) }.padding(8.dp))
        }
    }
}

// ------------------------------------------------------------------ Word Rush

@Composable
private fun WordRush(progress: Progress, onQuit: () -> Unit, onOver: (Int) -> Unit) {
    val pool = remember { gamePool(progress) }
    val total = 60f
    var left by remember { mutableFloatStateOf(total) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var wrongs by remember { mutableIntStateOf(0) }
    var roast by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf(Mood.SMUG) }
    var flash by remember { mutableStateOf<Int?>(null) }
    var q by remember { mutableIntStateOf(0) }
    val question = remember(q) {
        val r = Random(System.nanoTime())
        val w = pool.random(r)
        val opts = (pool.filter { it.id != w.id }.shuffled(r).take(3) + w).shuffled(r)
        w to opts
    }

    LaunchedEffect(Unit) {
        while (left > 0f) { delay(100); left -= 0.1f }
        onOver(score)
    }

    Column(Modifier.fillMaxSize()) {
        val mult = combo / 3 + 1
        GameHeader(if (mult > 1) "🔥 x$mult" else "⚡ Kombo: $combo", "$score", left / total, Z.Blue, onQuit)
        RoastStrip(roast, mood)
        Spacer(Modifier.weight(1f))
        val (w, opts) = question
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(w.emoji, fontSize = 70.sp)
            Text(w.en, color = Z.Text, fontWeight = FontWeight.Black, fontSize = 40.sp)
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            opts.chunked(2).forEachIndexed { ri, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEachIndexed { ci, o ->
                        val i = ri * 2 + ci
                        val fl = flash == i
                        Box(
                            Modifier.weight(1f).height(84.dp).clip(RoundedCornerShape(20.dp))
                                .background(if (fl) Z.Coral.copy(alpha = 0.3f) else Z.Card)
                                .border(2.dp, if (fl) Z.Coral else Z.Line, RoundedCornerShape(20.dp))
                                .clickable {
                                    if (o.id == w.id) {
                                        combo += 1
                                        score += 10 * (combo / 3 + 1)
                                        Sfx.correct(); mood = Mood.CHEER
                                        roast = if (combo > 0 && combo % 5 == 0) Roast.say(Roast.Ev.COMBO) else Roast.line(Roast.Ev.CORRECT)
                                        flash = null; q += 1
                                    } else {
                                        combo = 0; wrongs += 1; left = (left - 3f).coerceAtLeast(0f)
                                        Sfx.wrong(); mood = Mood.ANGRY; flash = i
                                        roast = if (wrongs % 2 == 1) Roast.say(Roast.Ev.WRONG) else Roast.line(Roast.Ev.WRONG)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(o.tr, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, textAlign = TextAlign.Center) }
                    }
                }
            }
        }
        Text("Yanlış cevap: −3 saniye", color = Z.Sub, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 20.dp))
    }
}

// ------------------------------------------------------------------ True / False

@Composable
private fun TrueFalse(progress: Progress, onQuit: () -> Unit, onOver: (Int) -> Unit) {
    val pool = remember { gamePool(progress) }
    val total = 45f
    var left by remember { mutableFloatStateOf(total) }
    var score by remember { mutableIntStateOf(0) }
    var roast by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf(Mood.SMUG) }
    var q by remember { mutableIntStateOf(0) }
    var wrongs by remember { mutableIntStateOf(0) }
    val pair = remember(q) {
        val r = Random(System.nanoTime())
        val w = pool.random(r)
        val truth = r.nextBoolean()
        val tr = if (truth) w.tr else pool.filter { it.id != w.id }.random(r).tr
        Triple(w, tr, truth)
    }
    val pulse by rememberInfiniteTransition(label = "tf").animateFloat(1f, 1.04f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "p")

    LaunchedEffect(Unit) {
        while (left > 0f) { delay(100); left -= 0.1f }
        onOver(score)
    }

    fun answer(saysTrue: Boolean) {
        if (saysTrue == pair.third) {
            score += 1; Sfx.correct(); mood = Mood.CHEER
            roast = if (score % 6 == 0) Roast.say(Roast.Ev.COMBO) else Roast.line(Roast.Ev.CORRECT)
        } else {
            wrongs += 1; left = (left - 2f).coerceAtLeast(0f); Sfx.wrong(); mood = Mood.ANGRY
            roast = (if (wrongs % 2 == 1) Roast.say(Roast.Ev.WRONG) else Roast.line(Roast.Ev.WRONG)) + "  (${pair.first.en} = ${pair.first.tr})"
        }
        q += 1
    }

    Column(Modifier.fillMaxSize()) {
        GameHeader("⚖️ Doğru mu?", "$score", left / total, Z.Mint, onQuit)
        RoastStrip(roast, mood)
        Spacer(Modifier.weight(1f))
        Column(
            Modifier.fillMaxWidth().padding(24.dp).scale(pulse).clip(RoundedCornerShape(28.dp)).background(Z.Card)
                .border(2.dp, Z.Line, RoundedCornerShape(28.dp)).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(pair.first.en, color = Z.Text, fontWeight = FontWeight.Black, fontSize = 36.sp, textAlign = TextAlign.Center)
            Text("=", color = Z.Sub, fontSize = 30.sp)
            Text(pair.second, color = Z.Gold, fontWeight = FontWeight.Black, fontSize = 32.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.padding(16.dp).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ChunkyButton("✗ YANLIŞ", Modifier.weight(1f), color = Z.Coral, dark = Z.CoralDark, textColor = Color.White, height = 72.dp) { answer(false) }
            ChunkyButton("✓ DOĞRU", Modifier.weight(1f), color = Z.Mint, dark = Z.MintDark, textColor = Z.Bg, height = 72.dp) { answer(true) }
        }
    }
}
