package com.alihan.zman.ui

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.alihan.zman.data.Content
import com.alihan.zman.data.CourseUnit
import com.alihan.zman.data.Progress
import com.alihan.zman.engine.Voice
import com.alihan.zman.engine.Roast

@Composable
fun TopStats(progress: Progress) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("🇬🇧", fontSize = 26.sp)
        Spacer(Modifier.width(10.dp))
        StatChip(if (progress.activeToday) "🔥" else "🩶", "${progress.streak}", if (progress.activeToday) Z.Gold else Z.Sub)
        Spacer(Modifier.width(8.dp))
        StatChip("💎", "${progress.xp}", Z.Sky)
        Spacer(Modifier.weight(1f))
        ProgressRing(progress.todayXp.toFloat() / progress.dailyGoal, 44.dp, 5.dp, Z.Mint) {
            Text("🎯", fontSize = 16.sp)
        }
    }
}

@Composable
fun HomeScreen(
    progress: Progress,
    onStart: (CourseUnit, Int) -> Unit,
    onReview: () -> Unit,
    onTab: (Int) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TopStats(progress)
        UnitPath(Content.mainUnits, progress, onStart) {
            PlanCard(progress, onStart, onReview, onTab)
        }
    }
}

private data class PlanTask(val key: String, val emoji: String, val title: String, val sub: String, val xp: String, val action: () -> Unit)

@Composable
private fun PlanCard(progress: Progress, onStart: (CourseUnit, Int) -> Unit, onReview: () -> Unit, onTab: (Int) -> Unit) {
    val nextUnit = Content.mainUnits.firstOrNull { progress.isUnitUnlocked(it) && progress.done(it.id) < Content.LESSONS_PER_UNIT }
    val tasks = buildList {
        if (nextUnit != null) {
            val li = progress.done(nextUnit.id)
            add(PlanTask("lesson", "📘", "Sıradaki dersi bitir", "${nextUnit.title} · " + if (li == 4) "Ünite sınavı" else "Ders ${li + 1}", "+15 XP") { onStart(nextUnit, li) })
        }
        if (progress.srs.isNotEmpty()) add(PlanTask("review", "🔁", "Kelimeleri tekrar et", "${progress.dueWords().size} kelime bekliyor", "+10 XP") { onReview() })
        else add(PlanTask("story", "📖", "Bir hikâye oku", "Arena > Hikâyeler", "+20 XP") { onTab(3) })
        add(PlanTask("game", "💀", "Arena'da bir oyun oyna", "Speak or Die seni bekliyor", "+XP") { onTab(3) })
        add(PlanTask("chat", "💬", "Zumi ile konuş", "Bir senaryo seç, laf yemeye hazır ol", "+5 XP") { onTab(2) })
    }
    val doneCount = tasks.count { progress.task(it.key) > 0 }
    val allDone = doneCount == tasks.size
    val line = remember(allDone) { Roast.line(if (allDone) Roast.Ev.PLAN_DONE else Roast.Ev.PLAN_TODO) }
    LaunchedEffect(Unit) {
        if (!Roast.greeted) { Roast.greeted = true; kotlinx.coroutines.delay(700); if (Roast.voice) com.alihan.zman.engine.Voice.speakTr(line) }
    }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(24.dp))
            .background(Z.Card).border(1.dp, Z.Line, RoundedCornerShape(24.dp))
    ) {
        Row(
            Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF172554)))).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mascot(78.dp, if (allDone) Mood.CHEER else Mood.ANGRY)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("BUGÜNKÜ PLAN · $doneCount/${tasks.size}", color = Z.Sky, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(4.dp))
                Text(line, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    modifier = Modifier.clickable { com.alihan.zman.engine.Voice.speakTr(line) })
            }
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            tasks.forEach { t ->
                val done = progress.task(t.key) > 0
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (done) Z.Mint.copy(alpha = 0.08f) else Color.Transparent)
                        .clickable { t.action() }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(if (done) Z.Mint else Color.Transparent)
                            .border(2.dp, if (done) Z.Mint else Z.Line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { if (done) Text("✓", color = Z.Bg, fontWeight = FontWeight.Black, fontSize = 15.sp) }
                    Spacer(Modifier.width(12.dp))
                    Text(t.emoji, fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.title, color = if (done) Z.Sub else Z.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(t.sub, color = Z.Sub, fontSize = 12.sp)
                    }
                    Text(t.xp, color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("  ›", color = Z.Sub, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp)) {
                Text("🎯 ${progress.todayXp}/${progress.dailyGoal} XP", color = Z.Sub, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                GradientBar(progress.todayXp.toFloat() / progress.dailyGoal, Modifier.weight(1f), listOf(Z.Blue, Z.Sky))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun UnitPath(
    units: List<CourseUnit>,
    progress: Progress,
    onStart: (CourseUnit, Int) -> Unit,
    header: @Composable () -> Unit,
) {
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<Pair<CourseUnit, Int>?>(null) }
    var guide by remember { mutableStateOf<CourseUnit?>(null) }
    val state = rememberLazyListState()
    val currentUnitIndex = units.indexOfFirst { progress.isUnitUnlocked(it) && progress.done(it.id) < Content.LESSONS_PER_UNIT }
    LaunchedEffect(Unit) {
        if (currentUnitIndex > 0) state.scrollToItem(1 + currentUnitIndex)
    }
    LazyColumn(state = state, contentPadding = PaddingValues(bottom = 120.dp)) {
        item { header() }
        items(units, key = { it.id }) { u ->
            val unlocked = progress.isUnitUnlocked(u)
            val done = progress.done(u.id)
            val dir = if (u.number % 2 == 0) -1 else 1
            Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
                UnitBanner(u, unlocked, done) { guide = u }
                Spacer(Modifier.height(18.dp))
                val pattern = listOf(0, 55, 80, 55, 0)
                for (i in 0 until Content.LESSONS_PER_UNIT) {
                    val st = when {
                        !unlocked -> NodeState.LOCKED
                        i < done -> NodeState.DONE
                        i == done -> NodeState.CURRENT
                        else -> NodeState.LOCKED
                    }
                    Box(Modifier.fillMaxWidth().height(if (st == NodeState.CURRENT) 128.dp else 100.dp), contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.offset(x = (pattern[i] * dir).dp)) {
                            LessonNode(u, i, st) {
                                when (st) {
                                    NodeState.LOCKED -> Toast.makeText(ctx, "🔒 Önce önceki dersleri bitir", Toast.LENGTH_SHORT).show()
                                    else -> dialog = u to i
                                }
                            }
                        }
                        if (st == NodeState.CURRENT) {
                            Box(Modifier.align(Alignment.BottomCenter).offset(x = (-(pattern[i] * dir) - 100 * dir).dp.coerceIn((-130).dp, 130.dp), y = (-6).dp)) {
                                Mascot(86.dp, Mood.HAPPY)
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏁", fontSize = 42.sp)
                Text("Daha fazla ünite yakında!", color = Z.Sub, fontWeight = FontWeight.Bold)
            }
        }
    }

    dialog?.let { (u, i) ->
        StartDialog(u, i, progress.done(u.id) > i, onDismiss = { dialog = null }) {
            dialog = null; onStart(u, i)
        }
    }
    guide?.let { u -> GuideDialog(u) { guide = null } }
}

enum class NodeState { LOCKED, CURRENT, DONE }

@Composable
private fun UnitBanner(u: CourseUnit, unlocked: Boolean, done: Int, onGuide: () -> Unit) {
    val c = Color(u.color); val d = Color(u.colorDark)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).alpha(if (unlocked) 1f else 0.55f)
            .clip(RoundedCornerShape(22.dp)).background(if (unlocked) d else Z.LockedDark).padding(bottom = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (unlocked) Brush.linearGradient(listOf(c, d)) else Brush.linearGradient(listOf(Z.Locked, Z.Locked)))
    ) {
        Text(u.emoji, fontSize = 74.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 70.dp).alpha(0.22f))
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    (if (u.track == "main") "ÜNİTE ${u.number}" else "İŞ ÜNİTESİ ${u.number}") + " · ${u.level}",
                    color = Z.Bg.copy(alpha = 0.7f), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.5.sp
                )
                Text(u.title, color = Z.Bg, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(u.subtitle, color = Z.Bg.copy(alpha = 0.75f), fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text("$done / ${Content.LESSONS_PER_UNIT} tamamlandı", color = Z.Bg.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.18f))
                    .border(2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .clickable { onGuide() },
                contentAlignment = Alignment.Center
            ) { Text("📖", fontSize = 24.sp) }
        }
    }
}

@Composable
private fun LessonNode(u: CourseUnit, index: Int, st: NodeState, onClick: () -> Unit) {
    val isTest = index == Content.LESSONS_PER_UNIT - 1
    val c = Color(u.color); val d = Color(u.colorDark)
    val inf = rememberInfiniteTransition(label = "node")
    val bounce by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    val glow by inf.animateFloat(0.85f, 1.15f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "g")
    val top = when (st) { NodeState.LOCKED -> Z.Locked; NodeState.DONE -> Z.Gold; NodeState.CURRENT -> c }
    val bottom = when (st) { NodeState.LOCKED -> Z.LockedDark; NodeState.DONE -> Z.GoldDark; NodeState.CURRENT -> d }
    val icon = when {
        st == NodeState.LOCKED -> if (isTest) "🏆" else "🔒"
        st == NodeState.DONE -> if (isTest) "🏆" else "✔"
        isTest -> "🏆"
        else -> "⭐"
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (st == NodeState.CURRENT) {
            Box(
                Modifier.offset(y = (-4 * bounce).dp).clip(RoundedCornerShape(12.dp)).background(Z.Card2)
                    .border(2.dp, c, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 5.dp)
            ) { Text(if (index == 0) "BAŞLA" else "SIRADAKİ", color = c, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 1.sp) }
            Spacer(Modifier.height(8.dp))
        }
        Box(contentAlignment = Alignment.Center) {
            if (st == NodeState.CURRENT) {
                Box(Modifier.size(96.dp).scale(glow).clip(CircleShape).background(c.copy(alpha = 0.18f)))
            }
            Box(
                Modifier.size(width = 78.dp, height = 76.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
            ) {
                Box(Modifier.size(78.dp, 70.dp).align(Alignment.BottomCenter).clip(CircleShape).background(bottom))
                Box(
                    Modifier.size(78.dp, 70.dp).align(Alignment.TopCenter).clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(top.copy(alpha = 1f), top))),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.align(Alignment.TopCenter).padding(top = 8.dp).size(38.dp, 10.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                    Text(icon, fontSize = 30.sp, color = if (st == NodeState.DONE) Z.Bg else Color.White, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun StartDialog(u: CourseUnit, index: Int, completed: Boolean, onDismiss: () -> Unit, onStart: () -> Unit) {
    val isTest = index == Content.LESSONS_PER_UNIT - 1
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(u.color), Color(u.colorDark)))).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(if (isTest) "🏆" else u.emoji, fontSize = 52.sp)
            Text(u.title, color = Z.Bg, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(
                if (isTest) "Ünite Sınavı · her şey karışık" else "Ders ${index + 1} / ${Content.LESSONS_PER_UNIT - 1}",
                color = Z.Bg.copy(alpha = 0.75f), fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(18.dp))
            ChunkyButton(
                if (completed) "TEKRAR ET +${if (isTest) 25 else 15} XP" else "BAŞLA +${if (isTest) 25 else 15} XP",
                Modifier.fillMaxWidth(), color = Color.White, dark = Color(0xFFCAD0F0), textColor = Color(u.colorDark)
            ) { onStart() }
        }
    }
}

@Composable
private fun GuideDialog(u: CourseUnit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.85f).clip(RoundedCornerShape(28.dp)).background(Z.Card)
                .border(1.dp, Z.Line, RoundedCornerShape(28.dp))
        ) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(u.color), Color(u.colorDark)))).padding(18.dp)) {
                Column {
                    Text("REHBER", color = Z.Bg.copy(alpha = 0.7f), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Text("${u.emoji} ${u.title}", color = Z.Bg, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                Text("KELİMELER", color = Z.Sub, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                u.words.forEach { w ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { Voice.speak(w.en) }.padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(w.emoji, fontSize = 24.sp); Spacer(Modifier.width(12.dp))
                        Text(w.en, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text(w.tr, color = Z.Sub, fontSize = 15.sp); Spacer(Modifier.width(8.dp)); Text("🔊", fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("CÜMLELER", color = Z.Sub, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                u.sentences.forEach { s ->
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(Z.Card2)
                            .clickable { Voice.speak(s.en) }.padding(12.dp)
                    ) {
                        Text("🔊 ${s.en}", color = Z.Text, fontWeight = FontWeight.SemiBold)
                        Text(s.tr, color = Z.Sub, fontSize = 13.sp)
                    }
                }
            }
            Box(Modifier.padding(16.dp)) { ChunkyButton("KAPAT", Modifier.fillMaxWidth()) { onDismiss() } }
        }
    }
}

// ------------------------------------------------------------------ review tab

@Composable
fun ReviewScreen(progress: Progress, onStartReview: (List<String>) -> Unit) {
    val due = progress.dueWords()
    var query by remember { mutableStateOf("") }
    val all = progress.srs.entries.sortedBy { it.value.level }.mapNotNull { e -> progress.wordFor(e.key)?.let { it to e.value.level } }
        .filter { query.isBlank() || it.first.en.contains(query, true) || it.first.tr.contains(query, true) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp)) {
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF1E3A8A))))
            ) {
                Sparkles(Modifier.matchParentSize(), 18)
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Akıllı Tekrar", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                when {
                                    progress.srs.isEmpty() -> "Ders bitirdikçe kelimelerin burada birikir."
                                    due.isEmpty() -> "Şu an tekrar bekleyen kelime yok. Harika gidiyorsun!"
                                    else -> "${due.size} kelime unutulmak üzere, şimdi tekrar et!"
                                },
                                color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp
                            )
                        }
                        Mascot(90.dp, if (due.isEmpty()) Mood.HAPPY else Mood.THINK)
                    }
                    Spacer(Modifier.height(14.dp))
                    if (progress.srs.isNotEmpty()) {
                        ChunkyButton(
                            if (due.isNotEmpty()) "TEKRARA BAŞLA (${due.size.coerceAtMost(12)})" else "YİNE DE PRATİK YAP",
                            Modifier.fillMaxWidth(), color = Z.Gold, dark = Z.GoldDark
                        ) {
                            onStartReview(if (due.isNotEmpty()) due.shuffled().take(12) else progress.weakestWords(10))
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Kelime Defterim", Modifier.weight(1f))
                Pill("${progress.srs.size} kelime", Z.Mint)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("🔍 Kelime ara", color = Z.Sub) }, singleLine = true, shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Z.Violet, unfocusedBorderColor = Z.Line, focusedTextColor = Z.Text,
                    unfocusedTextColor = Z.Text, focusedContainerColor = Z.Card, unfocusedContainerColor = Z.Card,
                ),
            )
            Spacer(Modifier.height(10.dp))
        }
        items(all, key = { it.first.id }) { (w, lvl) ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(Z.Card)
                    .clickable { Voice.speak(w.en) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Z.Card2), contentAlignment = Alignment.Center) {
                    Text(w.emoji, fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(w.en, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(w.tr, color = Z.Sub, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row { repeat(6) { i -> Box(Modifier.padding(1.dp).size(6.dp, 14.dp).clip(RoundedCornerShape(3.dp))
                        .background(if (i < lvl) (if (lvl >= 5) Z.Mint else if (lvl >= 3) Z.Gold else Z.Coral) else Z.Line)) } }
                    Text(if (lvl >= 5) "Güçlü" else if (lvl >= 3) "Orta" else "Zayıf", color = Z.Sub, fontSize = 11.sp)
                }
            }
        }
        if (all.isEmpty() && progress.srs.isNotEmpty()) item {
            Text("Bulunamadı", color = Z.Sub, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
        }
    }
}
