package com.alihan.zman.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alihan.zman.data.Progress
import com.alihan.zman.engine.ChatMsg
import com.alihan.zman.engine.Gemini
import com.alihan.zman.engine.Scenario
import com.alihan.zman.engine.Scenarios
import com.alihan.zman.engine.Voice
import kotlinx.coroutines.launch

@Composable
fun ChatHome(progress: Progress, onOpen: (Scenario) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = 110.dp)) {
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFF7F1D1D))))
        ) {
            Sparkles(Modifier.matchParentSize(), 16)
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Zumi ile Konuş", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Ağzı bozuk ama işini bilir. Konuş, hatanda laf yersin. Seviyen: ${progress.learnerLevel}",
                        color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                }
                Mascot(96.dp, Mood.ANGRY)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (progress.apiKey.isBlank()) {
            ApiKeySetup(progress)
            Spacer(Modifier.height(16.dp))
        }
        SectionTitle("Bir senaryo seç")
        Spacer(Modifier.height(10.dp))
        Scenarios.all.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                row.forEach { s ->
                    val c = Color(s.color)
                    Column(
                        Modifier.weight(1f).height(130.dp).clip(RoundedCornerShape(22.dp))
                            .background(Brush.verticalGradient(listOf(c.copy(alpha = 0.28f), c.copy(alpha = 0.1f))))
                            .border(1.5.dp, c.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            .clickable { onOpen(s) }.padding(14.dp)
                    ) {
                        Text(s.emoji, fontSize = 34.sp)
                        Spacer(Modifier.weight(1f))
                        Text(s.title, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(s.desc, color = Z.Sub, fontSize = 12.sp)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ApiKeySetup(progress: Progress) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf(progress.apiKey) }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    GlassCard(Modifier.fillMaxWidth(), color = Z.Card) {
        Text("🔑 Yapay zekâ anahtarı gerekli", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "1. Aşağıdaki butona dokun, Google hesabınla gir.\n2. \"Create API key\" de, çıkan anahtarı kopyala.\n3. Buraya yapıştır ve kaydet. Ücretsiz kotası var.",
            color = Z.Sub, fontSize = 14.sp
        )
        Spacer(Modifier.height(12.dp))
        ChunkyButton("ANAHTAR AL (GOOGLE)", Modifier.fillMaxWidth(), color = Z.Sky, dark = Z.SkyDark, height = 48.dp) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey")))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = key, onValueChange = { key = it.trim() }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("AIza…", color = Z.Sub) }, shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Z.Gold, unfocusedBorderColor = Z.Line, focusedTextColor = Z.Text,
                unfocusedTextColor = Z.Text, focusedContainerColor = Z.Card2, unfocusedContainerColor = Z.Card2,
            ),
        )
        Spacer(Modifier.height(10.dp))
        ChunkyButton(if (busy) "KONTROL EDİLİYOR…" else "KAYDET VE DENE", Modifier.fillMaxWidth(), enabled = key.isNotBlank() && !busy, height = 48.dp) {
            busy = true; status = null
            scope.launch {
                status = try {
                    Gemini.test(key, progress.model)
                    progress.updateApiKey(key)
                    "✅ Anahtar çalışıyor!"
                } catch (e: Exception) {
                    "❌ ${e.message}"
                }
                busy = false
            }
        }
        status?.let { Spacer(Modifier.height(8.dp)); Text(it, color = if (it.startsWith("✅")) Z.Mint else Z.Coral, fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(progress: Progress, scenario: Scenario, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val msgs = remember { mutableStateListOf<ChatMsg>() }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    val showTr = remember { mutableStateMapOf<Int, Boolean>() }
    val list = rememberLazyListState()
    val speaking by Voice.speaking

    BackHandler { Voice.stop(); onBack() }

    fun send(text: String?) {
        if (text != null) {
            if (text.isBlank()) return
            msgs.add(ChatMsg(true, text.trim()))
        }
        loading = true; error = null; suggestions = emptyList()
        scope.launch {
            try {
                val r = Gemini.chat(progress.apiKey, progress.model, progress.learnerLevel, scenario, msgs.toList())
                // attach correction to the last user message
                val lastUser = msgs.indexOfLast { it.fromUser }
                if (lastUser >= 0 && (r.correction.isNotBlank() || r.corrected.isNotBlank())) {
                    val m = msgs[lastUser]
                    val same = com.alihan.zman.engine.TextMatch.normalize(r.corrected) == com.alihan.zman.engine.TextMatch.normalize(m.text)
                    if (!same || r.correction.isNotBlank()) msgs[lastUser] = m.copy(correction = r.correction, corrected = if (same) "" else r.corrected)
                }
                msgs.add(ChatMsg(false, r.reply, r.replyTr))
                suggestions = r.suggestions
                if (progress.autoSpeak) {
                    if (r.correction.isNotBlank() && progress.voiceTr) Voice.speakTrThenEn(r.correction, r.reply) else Voice.speak(r.reply)
                }
                if (msgs.count { it.fromUser } == 1) progress.incChat()
                if (msgs.count { it.fromUser } % 3 == 0 && text != null) progress.addXp(5)
            } catch (e: Exception) {
                error = e.message
            }
            loading = false
        }
    }

    val listen = rememberSpeechInput { results -> results.firstOrNull()?.let { send(it) } }

    LaunchedEffect(progress.apiKey) { if (progress.apiKey.isNotBlank() && msgs.isEmpty() && !loading) send(null) }
    LaunchedEffect(msgs.size, loading) { if (msgs.isNotEmpty()) list.animateScrollToItem(msgs.size) }

    Column(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding().imePadding()) {
        // top bar
        Row(
            Modifier.fillMaxWidth().background(Z.Bg2).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("←", color = Z.Text, fontSize = 26.sp, modifier = Modifier.clickable { Voice.stop(); onBack() }.padding(8.dp))
            Mascot(46.dp, if (speaking) Mood.TALK else if (loading) Mood.THINK else Mood.HAPPY)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("${scenario.emoji} ${scenario.title}", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text(if (loading) "Zumi sana laf hazırlıyor…" else if (speaking) "Konuşuyor…" else "Sinirli · ${progress.learnerLevel}", color = Z.Mint, fontSize = 12.sp)
            }
            Text(if (progress.autoSpeak) "🔊" else "🔇", fontSize = 22.sp,
                modifier = Modifier.clip(CircleShape).clickable { progress.updateAutoSpeak(!progress.autoSpeak); if (!progress.autoSpeak) Voice.stop() }.padding(8.dp))
        }

        if (progress.apiKey.isBlank()) {
            Column(Modifier.padding(16.dp)) { ApiKeySetup(progress) }
            return@Column
        }

        LazyColumn(state = list, modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
            itemsIndexed(msgs) { i, m ->
                if (m.fromUser) UserBubble(m) else AiBubble(m, showTr[i] == true) { showTr[i] = showTr[i] != true }
                Spacer(Modifier.height(10.dp))
            }
            item {
                if (loading) TypingBubble()
                error?.let {
                    GlassCard(Modifier.fillMaxWidth(), color = Z.CoralDark.copy(alpha = 0.3f)) {
                        Text(it, color = Z.Text, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("TEKRAR DENE", color = Z.Gold, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { send(null) })
                    }
                }
            }
        }

        // suggestions
        if (suggestions.isNotEmpty() && !loading) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text("💡", fontSize = 18.sp, modifier = Modifier.padding(end = 6.dp, top = 6.dp))
                suggestions.forEach { s ->
                    Text(s, color = Z.Text, fontSize = 14.sp,
                        modifier = Modifier.padding(end = 8.dp).clip(RoundedCornerShape(50)).background(Z.Card2)
                            .border(1.dp, Z.Violet.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clickable { Voice.speak(s); input = s }.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }

        // input
        Row(Modifier.fillMaxWidth().background(Z.Bg2).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Yaz ya da mikrofona bas…", color = Z.Sub) }, maxLines = 3, shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Z.Violet, unfocusedBorderColor = Z.Line, focusedTextColor = Z.Text,
                    unfocusedTextColor = Z.Text, focusedContainerColor = Z.Card, unfocusedContainerColor = Z.Card,
                ),
            )
            Spacer(Modifier.width(8.dp))
            if (input.isNotBlank()) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Z.Mint, Z.MintDark)))
                        .clickable(enabled = !loading) { val t = input; input = ""; send(t) },
                    contentAlignment = Alignment.Center
                ) { Text("➤", color = Z.Bg, fontSize = 24.sp, fontWeight = FontWeight.Black) }
            } else {
                MicButton(56.dp, active = !loading) { if (!loading) listen() }
            }
        }
    }
}

@Composable
private fun UserBubble(m: ChatMsg) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        Box(
            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp))
                .background(Brush.linearGradient(listOf(Z.Violet, Z.VioletDark))).padding(14.dp)
        ) { Text(m.text, color = Color.White, fontSize = 16.sp) }
        if (m.correction.isNotBlank() || m.corrected.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp)).background(Z.Gold.copy(alpha = 0.12f))
                    .border(1.dp, Z.Gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp)).padding(12.dp)
            ) {
                Text("✏️ Düzeltme", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                if (m.corrected.isNotBlank()) {
                    Text(m.corrected, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        modifier = Modifier.clickable { Voice.speak(m.corrected) }.padding(vertical = 4.dp))
                }
                if (m.correction.isNotBlank()) Text(m.correction, color = Z.Sub, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun AiBubble(m: ChatMsg, showTr: Boolean, onToggle: () -> Unit) {
    Row(verticalAlignment = Alignment.Bottom) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(Z.Card2), contentAlignment = Alignment.Center) { Text("🐲", fontSize = 18.sp) }
        Spacer(Modifier.width(8.dp))
        Column(
            Modifier.widthIn(max = 290.dp).clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)).background(Z.Card)
                .border(1.dp, Z.Line, RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)).padding(14.dp)
        ) {
            Text(m.text, color = Z.Text, fontSize = 16.sp)
            AnimatedVisibility(showTr && m.tr.isNotBlank()) {
                Text(m.tr, color = Z.Sub, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            }
            Spacer(Modifier.height(8.dp))
            Row {
                Text("🔊 Dinle", color = Z.Sky, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.clickable { Voice.speak(m.text) }.padding(end = 14.dp))
                Text("🐢", fontSize = 13.sp, modifier = Modifier.clickable { Voice.speak(m.text, slow = true) }.padding(end = 14.dp))
                if (m.tr.isNotBlank()) Text(if (showTr) "Gizle" else "🇹🇷 Türkçesi", color = Z.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.clickable { onToggle() })
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "typing")
    val t by inf.animateFloat(0f, 3f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(900)), label = "t")
    Row(
        Modifier.clip(RoundedCornerShape(20.dp)).background(Z.Card).padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { i -> Dot(if (t.toInt() == i) Z.Mint else Z.Line, 9.dp) }
    }
    Spacer(Modifier.height(8.dp))
    Text("", textAlign = TextAlign.Start)
}
