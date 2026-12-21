package com.alihan.zman.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alihan.zman.data.Progress
import com.alihan.zman.engine.Ex
import com.alihan.zman.engine.LessonPlan
import com.alihan.zman.engine.Roast
import com.alihan.zman.engine.Sfx
import com.alihan.zman.engine.TextMatch
import com.alihan.zman.engine.Voice
import kotlinx.coroutines.delay

class ExHolder {
    var ready by mutableStateOf(false)
    var check: () -> Boolean = { false }
    var answerText by mutableStateOf("")
}

/** Launch the system speech recognizer for English. */
@Composable
fun rememberSpeechInput(onResult: (List<String>) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val cb = rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val list = if (res.resultCode == Activity.RESULT_OK)
            res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) ?: arrayListOf()
        else arrayListOf()
        cb.value(list.toList())
    }
    return {
        Voice.stop()
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English…")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        try {
            launcher.launch(i)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(ctx, "Konuşma tanıma bulunamadı. Google uygulamasını güncelle.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun LessonScreen(
    plan: LessonPlan,
    progress: Progress,
    onExit: () -> Unit,
    onFinished: (results: List<Boolean>, earned: Int, perfect: Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val queue = remember { mutableStateListOf<Int>().apply { addAll(plan.exercises.indices) } }
    var pos by remember { mutableIntStateOf(0) }
    val firstTry = remember { mutableStateMapOf<Int, Boolean>() }
    var checked by remember { mutableStateOf<Boolean?>(null) }
    var skipped by remember { mutableStateOf(false) }
    var combo by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    var fbLine by remember { mutableStateOf("") }
    val quitLine = remember(confirmExit) { if (confirmExit) Roast.say(Roast.Ev.QUIT) else "" }
    val startTime = remember { System.currentTimeMillis() }
    val total = plan.exercises.size
    val solved = remember { mutableStateMapOf<Int, Boolean>() }

    BackHandler(enabled = !finished) { confirmExit = true }

    if (finished) {
        val correct = plan.exercises.indices.count { firstTry[it] == true }
        val perfect = correct == total
        val earned = plan.xp + if (perfect) 5 else 0
        LessonComplete(
            plan = plan, earned = earned, accuracy = if (total == 0) 1f else correct.toFloat() / total,
            seconds = ((System.currentTimeMillis() - startTime) / 1000).toInt(),
        ) {
            onFinished(plan.exercises.indices.map { firstTry[it] == true }, earned, perfect)
        }
        return
    }

    val current = queue[pos]
    val ex = plan.exercises[current]
    val holder = remember(pos) { ExHolder() }

    fun doCheck() {
        val ok = holder.check()
        checked = ok
        if (!firstTry.containsKey(current)) {
            firstTry[current] = ok
            if (plan.mode == LessonPlan.Mode.REVIEW) {
                val wid = (ex as? Ex.Pick)?.wordId
                if (wid != null) progress.review(wid, ok)
            }
        }
        if (ok) {
            solved[current] = true
            combo += 1; Sfx.correct(); haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            fbLine = when {
                combo >= 3 && combo % 3 == 0 -> Roast.say(Roast.Ev.COMBO)
                kotlin.random.Random.nextInt(3) == 0 -> Roast.say(Roast.Ev.CORRECT)
                else -> Roast.line(Roast.Ev.CORRECT)
            }
        } else {
            combo = 0; Sfx.wrong(); haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            fbLine = Roast.say(Roast.Ev.WRONG)
            if (plan.mode != LessonPlan.Mode.PLACEMENT) queue.add(current) else solved[current] = true
        }
    }

    fun next() {
        checked = null
        skipped = false
        if (pos + 1 >= queue.size) {
            Sfx.complete(); finished = true
        } else pos += 1
    }

    Box(Modifier.fillMaxSize().background(BgBrush)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            // header
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✕", color = Z.Sub, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { confirmExit = true }.padding(end = 14.dp))
                GradientBar(solved.size.toFloat() / total, Modifier.weight(1f))
                AnimatedVisibility(combo >= 3, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                    Row(Modifier.padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔥", fontSize = 18.sp)
                        Text("$combo", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
            }
            if (combo >= 3 && checked == true) {
                Text("$combo doğru üst üste!", color = Z.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.padding(start = 20.dp))
            }

            // exercise body
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = pos,
                    transitionSpec = {
                        (slideInHorizontally(tween(320)) { it / 2 } + fadeIn(tween(320))) togetherWith
                            (slideOutHorizontally(tween(250)) { -it / 2 } + fadeOut(tween(200)))
                    }, label = "ex"
                ) { p ->
                    val idx = queue[p]
                    val e = plan.exercises[idx]
                    val h = if (p == pos) holder else remember { ExHolder() }
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        if (firstTry[idx] == false && p == pos && checked == null) {
                            Pill("TEKRAR", Z.Coral); Spacer(Modifier.height(8.dp))
                        }
                        Text(e.title, color = Z.Text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(18.dp))
                        val locked = checked != null
                        when (e) {
                            is Ex.Pick -> PickEx(e, h, locked)
                            is Ex.Match -> MatchEx(e, h)
                            is Ex.Build -> BuildEx(e, h, locked)
                            is Ex.Type -> TypeEx(e, h, locked)
                            is Ex.Speak -> SpeakEx(e, h, locked, onSkip = {
                                fbLine = Roast.say(Roast.Ev.SKIP)
                                skipped = true; checked = true; solved[idx] = true
                                if (!firstTry.containsKey(idx)) firstTry[idx] = true
                            })
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

            // bottom: check / feedback
            val fb = checked
            AnimatedContent(fb, label = "fb") { state ->
                when (state) {
                    null -> Box(Modifier.fillMaxWidth().padding(20.dp)) {
                        ChunkyButton("KONTROL ET", Modifier.fillMaxWidth(), enabled = holder.ready) { doCheck() }
                    }
                    true -> FeedbackPanel(ok = true, title = fbLine, answer = null, onNext = { next() })
                    false -> FeedbackPanel(ok = false, title = fbLine, answer = holder.answerText, onNext = { next() })
                }
            }
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            containerColor = Z.Card,
            title = { Text(quitLine, color = Z.Text, fontWeight = FontWeight.Bold) },
            text = { Text("Çıkarsan bu dersteki ilerlemen kaydedilmeyecek.", color = Z.Sub) },
            confirmButton = { TextButton({ confirmExit = false; Voice.stop(); onExit() }) { Text("ÇIK", color = Z.Coral, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton({ confirmExit = false }) { Text("DEVAM ET", color = Z.Mint, fontWeight = FontWeight.Bold) } },
        )
    }
}

@Composable
private fun FeedbackPanel(ok: Boolean, title: String, answer: String?, onNext: () -> Unit) {
    val color = if (ok) Z.Mint else Z.Coral
    val dark = if (ok) Z.MintDark else Z.CoralDark
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), color.copy(alpha = 0.12f))))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mascot(68.dp, if (ok) Mood.CHEER else Mood.ANGRY)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = color, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                if (answer != null && answer.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Doğru cevap:", color = Z.Sub, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(answer, color = Z.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (answer != null && answer.any { it in 'a'..'z' || it in 'A'..'Z' }) {
                Text("🔊", fontSize = 24.sp, modifier = Modifier.clickable { Voice.speak(answer) }.padding(8.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        ChunkyButton("DEVAM", Modifier.fillMaxWidth(), color = color, dark = dark) { onNext() }
    }
}

// ------------------------------------------------------------------ exercises

@Composable
private fun OptionCard(
    text: String,
    emoji: String?,
    selected: Boolean,
    big: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val border = if (selected) Z.Sky else Z.Line
    val bg = if (selected) Z.Sky.copy(alpha = 0.16f) else Z.Card
    val sc by animateFloatAsState(if (selected) 1.03f else 1f, spring(dampingRatio = 0.5f), label = "opt")
    Box(
        modifier.scale(sc).clip(RoundedCornerShape(18.dp)).background(border.copy(alpha = if (selected) 0.9f else 0.6f))
            .padding(bottom = 4.dp).clip(RoundedCornerShape(18.dp)).background(Z.Bg2)
            .background(bg).border(2.dp, border, RoundedCornerShape(18.dp))
            .clickable { Sfx.tap(); onClick() }
            .padding(if (big) 14.dp else 16.dp),
        contentAlignment = if (big) Alignment.Center else Alignment.CenterStart,
    ) {
        if (big) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (emoji != null) Text(emoji, fontSize = 46.sp)
                Spacer(Modifier.height(8.dp))
                Text(text, color = if (selected) Z.Sky else Z.Text, fontWeight = FontWeight.Bold, fontSize = 17.sp, textAlign = TextAlign.Center)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (emoji != null) { Text(emoji, fontSize = 24.sp); Spacer(Modifier.width(10.dp)) }
                Text(text, color = if (selected) Z.Sky else Z.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun ListenButtons(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
        SpeakerButton(110.dp) { Voice.speak(text) }
        Spacer(Modifier.width(16.dp))
        SpeakerButton(70.dp, Z.Violet, Z.VioletDark, "🐢") { Voice.speak(text, slow = true) }
    }
}

@Composable
private fun PromptBubble(main: String, sub: String? = null, speak: String? = null, emoji: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mascot(92.dp, Mood.TALK)
        Spacer(Modifier.width(6.dp))
        Column(
            Modifier.clip(RoundedCornerShape(20.dp)).background(Z.Card2).border(1.dp, Z.Line, RoundedCornerShape(20.dp))
                .clickable(enabled = speak != null) { speak?.let { Voice.speak(it) } }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (speak != null) { Text("🔊", fontSize = 18.sp); Spacer(Modifier.width(8.dp)) }
                if (emoji != null) { Text(emoji, fontSize = 26.sp); Spacer(Modifier.width(8.dp)) }
                Text(main, color = Z.Text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            if (sub != null) Text(sub, color = Z.Sub, fontSize = 14.sp)
        }
    }
}

@Composable
private fun PickEx(e: Ex.Pick, h: ExHolder, locked: Boolean) {
    var sel by remember { mutableIntStateOf(-1) }
    LaunchedEffect(Unit) {
        h.answerText = e.options[e.correct].text
        h.check = { sel == e.correct }
        if (e.audio != null) { delay(350); Voice.speak(e.audio) }
    }
    if (e.prompt != null) {
        PromptBubble(e.prompt, speak = e.audio, emoji = e.promptEmoji)
        Spacer(Modifier.height(24.dp))
    } else if (e.audio != null) {
        ListenButtons(e.audio)
        Spacer(Modifier.height(28.dp))
    }
    if (e.bigCards) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            e.options.chunked(2).forEachIndexed { row, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEachIndexed { col, o ->
                        val i = row * 2 + col
                        OptionCard(o.text, o.emoji, sel == i, true, Modifier.weight(1f).height(150.dp)) {
                            if (!locked) { sel = i; h.ready = true; Voice.speak(o.text) }
                        }
                    }
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            e.options.forEachIndexed { i, o ->
                OptionCard(o.text, o.emoji, sel == i, false, Modifier.fillMaxWidth()) {
                    if (!locked) {
                        sel = i; h.ready = true
                        if (o.text.all { it.code < 128 }) Voice.speak(o.text)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchEx(e: Ex.Match, h: ExHolder) {
    val left = remember { e.pairs.map { it.first }.shuffled() }
    val right = remember { e.pairs.map { it.second }.shuffled() }
    var selL by remember { mutableStateOf<String?>(null) }
    var selR by remember { mutableStateOf<String?>(null) }
    val matched = remember { mutableStateListOf<String>() }
    var wrongFlash by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(Unit) { h.answerText = ""; h.check = { true } }
    LaunchedEffect(wrongFlash) { if (wrongFlash != null) { delay(450); wrongFlash = null } }

    fun tryMatch() {
        val l = selL; val r = selR
        if (l != null && r != null) {
            if (e.pairs.any { it.first == l && it.second == r }) {
                matched += l; matched += r; Sfx.correct()
                if (matched.size == e.pairs.size * 2) h.ready = true
            } else {
                wrongFlash = l to r; Sfx.wrong()
            }
            selL = null; selR = null
        }
    }

    @Composable
    fun Tile(t: String, isLeft: Boolean, modifier: Modifier) {
        val done = t in matched
        val sel = if (isLeft) selL == t else selR == t
        val wrong = wrongFlash?.let { (if (isLeft) it.first else it.second) == t } == true
        val color = when { done -> Z.Line; wrong -> Z.Coral; sel -> Z.Sky; else -> Z.Line }
        Box(
            modifier.height(64.dp).alpha(if (done) 0.35f else 1f).clip(RoundedCornerShape(16.dp))
                .background(if (sel) Z.Sky.copy(alpha = 0.15f) else if (wrong) Z.Coral.copy(alpha = 0.15f) else Z.Card)
                .border(2.dp, color, RoundedCornerShape(16.dp))
                .clickable(enabled = !done) {
                    Sfx.tap()
                    if (isLeft) { selL = t; Voice.speak(t) } else selR = t
                    tryMatch()
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(t, color = if (done) Z.Sub else Z.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp))
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            left.forEach { Tile(it, true, Modifier.fillMaxWidth()) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            right.forEach { Tile(it, false, Modifier.fillMaxWidth()) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildEx(e: Ex.Build, h: ExHolder, locked: Boolean) {
    val chosen = remember { mutableStateListOf<Int>() }
    LaunchedEffect(Unit) {
        h.answerText = e.answer
        h.check = { TextMatch.normalize(chosen.joinToString(" ") { e.tiles[it] }) == TextMatch.normalize(e.answer) }
        if (e.promptTr == null && e.audio != null) { delay(350); Voice.speak(e.audio) }
    }
    if (e.promptTr != null) PromptBubble(e.promptTr) else if (e.audio != null) ListenButtons(e.audio)
    Spacer(Modifier.height(22.dp))

    // answer area
    Box(
        Modifier.fillMaxWidth().heightIn(min = 120.dp)
            .clip(RoundedCornerShape(16.dp)).border(2.dp, Z.Line, RoundedCornerShape(16.dp)).padding(10.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chosen.forEach { i ->
                WordTile(e.tiles[i], used = false) {
                    if (!locked) { chosen.remove(i); h.ready = chosen.isNotEmpty() }
                }
            }
        }
    }
    Spacer(Modifier.height(26.dp))
    FlowRow(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        e.tiles.forEachIndexed { i, t ->
            WordTile(t, used = i in chosen) {
                if (!locked && i !in chosen) { chosen.add(i); h.ready = true; Voice.speak(t) }
            }
        }
    }
}

@Composable
private fun WordTile(text: String, used: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(14.dp)).background(if (used) Z.Line else Color(0xFF3A4170))
            .padding(bottom = 3.dp).clip(RoundedCornerShape(14.dp))
            .background(if (used) Z.Line else Z.Card2)
            .border(1.5.dp, if (used) Z.Line else Color(0xFF3A4170), RoundedCornerShape(14.dp))
            .clickable(enabled = !used) { Sfx.tap(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, color = if (used) Color.Transparent else Z.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TypeEx(e: Ex.Type, h: ExHolder, locked: Boolean) {
    var text by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        h.answerText = e.answer
    }
    h.check = { TextMatch.typedCorrect(text, e.answer) }
    PromptBubble(e.promptTr)
    Spacer(Modifier.height(22.dp))
    OutlinedTextField(
        value = text,
        onValueChange = { if (!locked) { text = it; h.ready = it.isNotBlank() } },
        modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
        placeholder = { Text("İngilizce yaz…", color = Z.Sub) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Z.Sky, unfocusedBorderColor = Z.Line, focusedTextColor = Z.Text,
            unfocusedTextColor = Z.Text, cursorColor = Z.Sky, focusedContainerColor = Z.Card, unfocusedContainerColor = Z.Card,
        ),
        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
    )
    Spacer(Modifier.height(8.dp))
    Text("İpucu: Küçük yazım hataları tolere edilir.", color = Z.Sub, fontSize = 12.sp)
}

@Composable
fun MicButton(size: androidx.compose.ui.unit.Dp = 110.dp, active: Boolean = false, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "mic")
    val pulse by inf.animateFloat(1f, 1.25f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p")
    Box(Modifier.size(size * 1.35f), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size).scale(pulse).clip(CircleShape)
                .background(Z.Coral.copy(alpha = if (active) 0.35f else 0.18f))
        )
        Box(
            Modifier.size(size).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFFF8FA0), Z.Coral, Z.CoralDark)))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
            contentAlignment = Alignment.Center,
        ) { Text("🎤", fontSize = (size.value * 0.4f).sp) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeakEx(e: Ex.Speak, h: ExHolder, locked: Boolean, onSkip: () -> Unit) {
    var said by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableStateOf(0.0) }
    val listen = rememberSpeechInput { results ->
        val best = results.maxByOrNull { TextMatch.speechScore(it, e.text) }
        if (best != null) {
            said = best
            score = TextMatch.speechScore(best, e.text)
            h.ready = true
        }
    }
    LaunchedEffect(Unit) {
        h.answerText = e.text
        delay(350); Voice.speak(e.text)
    }
    h.check = { score >= 0.6 }

    PromptBubble(e.text, sub = e.tr, speak = e.text)
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Text("🐢 Yavaş dinle", color = Z.Violet, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { Voice.speak(e.text, slow = true) }.padding(8.dp))
    }
    Spacer(Modifier.height(14.dp))
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        MicButton(active = said == null) { if (!locked) listen() }
        Text(if (said == null) "Dokun ve söyle" else "Tekrar denemek için dokun", color = Z.Sub, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        said?.let { s ->
            val target = TextMatch.normalize(e.text).split(" ")
            val heard = TextMatch.normalize(s).split(" ").toSet()
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Duyduğum:", color = Z.Sub, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Text("\"$s\"", color = Z.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    target.forEach { w ->
                        val ok = w in heard
                        Text(w, color = if (ok) Z.Mint else Z.Coral, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background((if (ok) Z.Mint else Z.Coral).copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                val pct = (score * 100).toInt()
                Text("Telaffuz puanı: %$pct", color = if (score >= 0.6) Z.Mint else Z.Gold, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        if (!locked) {
            Text("Şu an konuşamıyorum", color = Z.Sub, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onSkip() }.padding(10.dp))
        }
    }
}

// ------------------------------------------------------------------ completion

@Composable
private fun LessonComplete(plan: LessonPlan, earned: Int, accuracy: Float, seconds: Int, onContinue: () -> Unit) {
    val doneLine = remember { Roast.say(if (accuracy >= 0.999f) Roast.Ev.PERFECT else Roast.Ev.DONE) }
    Box(Modifier.fillMaxSize().background(BgBrush)) {
        Sparkles(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Mascot(190.dp, Mood.CHEER)
            SpeechBubble(doneLine)
            Spacer(Modifier.height(14.dp))
            Text(
                when (plan.mode) {
                    LessonPlan.Mode.PLACEMENT -> "Sınav tamamlandı!"
                    LessonPlan.Mode.REVIEW -> "Tekrar tamam!"
                    else -> "Ders tamamlandı!"
                },
                color = Z.Gold, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold
            )
            Text(plan.title, color = Z.Sub, fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ResultTile("TOPLAM XP", "⚡ $earned", Z.Gold, Modifier.weight(1f))
                ResultTile("DOĞRULUK", "🎯 %${(accuracy * 100).toInt()}", Z.Mint, Modifier.weight(1f))
                ResultTile("SÜRE", "⏱ ${seconds / 60}:${"%02d".format(seconds % 60)}", Z.Sky, Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1f))
            ChunkyButton("DEVAM", Modifier.fillMaxWidth()) { onContinue() }
        }
        Confetti(Modifier.fillMaxSize())
    }
}

@Composable
private fun ResultTile(label: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(color).padding(2.dp)
    ) {
        Text(label, color = Z.Bg, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Z.Bg).padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}
