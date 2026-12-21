package com.alihan.zman.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alihan.zman.data.Content
import com.alihan.zman.data.CourseUnit
import com.alihan.zman.data.Progress
import com.alihan.zman.data.Stories
import com.alihan.zman.data.Story
import com.alihan.zman.engine.Sfx
import com.alihan.zman.engine.Voice
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.delay

@Composable
fun ExploreScreen(
    progress: Progress,
    onCamera: () -> Unit,
    onStory: (Story) -> Unit,
    onBusiness: () -> Unit,
    onPlacement: () -> Unit,
    onGame: (Game) -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = 110.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Arena", color = Z.Text, fontWeight = FontWeight.Black, fontSize = 32.sp)
                Text("Oyna, rekor kır, laf ye.", color = Z.Sub, fontSize = 15.sp)
            }
            Mascot(80.dp, Mood.SMUG)
        }
        Spacer(Modifier.height(14.dp))
        Game.values().forEach { g ->
            GameCard(g, progress.bests[g.id] ?: 0) { onGame(g) }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(16.dp))
        SectionTitle("Daha fazlası")
        Spacer(Modifier.height(10.dp))

        BigFeature("📷", "Kamerayla Öğren", "Bir eşyanın fotoğrafını çek, İngilizcesini söylesin",
            listOf(Color(0xFF0EA5E9), Color(0xFF1E3A8A)), onCamera)
        Spacer(Modifier.height(12.dp))
        BigFeature("📦", "İş İngilizcesi", "Depo, ekip yönetimi, toplantı ve e-posta",
            listOf(Color(0xFFF59E0B), Color(0xFF9A3412)), onBusiness)
        Spacer(Modifier.height(12.dp))
        BigFeature("🎯", "Seviye Tespit Sınavı", "Bildiğin üniteleri atla (15 soru)",
            listOf(Color(0xFF6366F1), Color(0xFF312E81)), onPlacement)

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("📖 Hikâyeler", Modifier.weight(1f))
            Pill("${progress.storiesDone.size}/${Stories.all.size}", Z.Gold)
        }
        Spacer(Modifier.height(10.dp))
        Stories.all.forEach { s ->
            val c = Color(s.color)
            val done = progress.storiesDone[s.id] == true
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(20.dp)).background(Z.Card)
                    .border(1.dp, Z.Line, RoundedCornerShape(20.dp)).clickable { onStory(s) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(60.dp).clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(c, c.copy(alpha = 0.5f)))),
                    contentAlignment = Alignment.Center
                ) { Text(s.emoji, fontSize = 30.sp) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.title, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("${s.lines.size} satır · ${s.questions.size} soru", color = Z.Sub, fontSize = 13.sp)
                }
                Pill(if (done) "✓ ${s.level}" else s.level, if (done) Z.Mint else c)
            }
        }
    }
}

@Composable
private fun BigFeature(emoji: String, title: String, desc: String, colors: List<Color>, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(colors))
            .clickable { onClick() }
    ) {
        Sparkles(Modifier.matchParentSize(), 10)
        Text(emoji, fontSize = 90.sp, modifier = Modifier.align(Alignment.CenterEnd).offset(x = 14.dp).padding(end = 6.dp))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp, end = 110.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
            Spacer(Modifier.height(4.dp))
            Text(desc, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
        }
    }
}

@Composable
fun BusinessScreen(progress: Progress, onBack: () -> Unit, onStart: (CourseUnit, Int) -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("←", color = Z.Text, fontSize = 26.sp, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("📦 İş İngilizcesi", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }
        UnitPath(Content.businessUnits, progress, onStart) {
            Box(Modifier.padding(horizontal = 16.dp)) {
                MascotSays("Depoda ve ofiste lazım olacak İngilizce burada!", Mood.HAPPY, 80.dp)
            }
        }
    }
}

// ------------------------------------------------------------------ stories

@Composable
fun StoryScreen(story: Story, progress: Progress, onBack: () -> Unit) {
    BackHandler { Voice.stop(); onBack() }
    var shown by remember { mutableIntStateOf(1) }
    var qIndex by remember { mutableIntStateOf(-1) } // -1 reading, 0..n questions, n = done
    var picked by remember { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }
    val trOpen = remember { mutableStateMapOf<Int, Boolean>() }
    val list = rememberLazyListState()
    val c = Color(story.color)

    LaunchedEffect(shown) {
        Voice.speak(story.lines[shown - 1].en)
        delay(100); list.animateScrollToItem((shown).coerceAtLeast(0))
    }

    Column(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("✕", color = Z.Sub, fontSize = 24.sp, modifier = Modifier.clickable { Voice.stop(); onBack() }.padding(8.dp))
            GradientBar(
                if (qIndex < 0) shown.toFloat() / (story.lines.size + story.questions.size)
                else (story.lines.size + qIndex).toFloat() / (story.lines.size + story.questions.size),
                Modifier.weight(1f), listOf(c, Z.Gold)
            )
        }
        if (qIndex < 0) {
            LazyColumn(state = list, modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(story.emoji, fontSize = 60.sp)
                        Text(story.title, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                        Text("Satırlara dokun: Türkçesi açılır · 🔊 tekrar dinle", color = Z.Sub, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                    }
                }
                itemsIndexed(story.lines.take(shown)) { i, l ->
                    val speakers = story.lines.map { it.speaker }.distinct()
                    val right = speakers.indexOf(l.speaker) % 2 == 1
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = if (right) Alignment.End else Alignment.Start) {
                        Text(l.speaker, color = if (right) Z.Violet else c, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 8.dp))
                        Column(
                            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(20.dp)).background(Z.Card)
                                .border(1.5.dp, (if (right) Z.Violet else c).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                .clickable { trOpen[i] = trOpen[i] != true; Voice.speak(l.en) }.padding(14.dp)
                        ) {
                            Text(l.en, color = Z.Text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            AnimatedVisibility(trOpen[i] == true) { Text(l.tr, color = Z.Gold, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp)) }
                        }
                    }
                }
            }
            Box(Modifier.padding(20.dp)) {
                ChunkyButton(if (shown < story.lines.size) "DEVAM" else "SORULARA GEÇ", Modifier.fillMaxWidth(), color = c, dark = c.copy(alpha = 0.6f)) {
                    if (shown < story.lines.size) shown += 1 else { Voice.stop(); qIndex = 0 }
                }
            }
        } else if (qIndex < story.questions.size) {
            val q = story.questions[qIndex]
            Column(Modifier.weight(1f).padding(20.dp)) {
                MascotSays("Bakalım ne anladın?", Mood.THINK, 80.dp)
                Spacer(Modifier.height(20.dp))
                Text(q.question, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(Modifier.height(18.dp))
                q.options.forEachIndexed { i, o ->
                    val col = when {
                        picked < 0 -> Z.Line
                        i == q.answer -> Z.Mint
                        i == picked -> Z.Coral
                        else -> Z.Line
                    }
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(18.dp))
                            .background(col.copy(alpha = if (picked >= 0 && col != Z.Line) 0.18f else 0f))
                            .border(2.dp, col, RoundedCornerShape(18.dp))
                            .clickable(enabled = picked < 0) {
                                picked = i
                                if (i == q.answer) { correctCount++; Sfx.correct() } else Sfx.wrong()
                            }.padding(18.dp)
                    ) { Text(o, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                }
            }
            Box(Modifier.padding(20.dp)) {
                ChunkyButton("DEVAM", Modifier.fillMaxWidth(), enabled = picked >= 0) {
                    picked = -1; qIndex += 1
                    if (qIndex >= story.questions.size) {
                        Sfx.complete()
                        if (progress.storiesDone[story.id] != true) progress.addXp(20)
                        progress.markStory(story.id)
                    }
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Mascot(180.dp, Mood.CHEER)
                    Text("Hikâye bitti!", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp)
                    Text("$correctCount / ${story.questions.size} doğru", color = Z.Text, fontSize = 18.sp)
                    Text("+20 XP", color = Z.Sky, fontWeight = FontWeight.Bold)
                }
                Confetti(Modifier.fillMaxSize())
            }
            Box(Modifier.padding(20.dp)) { ChunkyButton("BİTİR", Modifier.fillMaxWidth()) { onBack() } }
        }
    }
}

// ------------------------------------------------------------------ camera

private data class Found(val en: String, val tr: String?, val confidence: Float)

private val emojiGuess = mapOf(
    "food" to "🍽️", "cup" to "☕", "mug" to "☕", "dog" to "🐶", "cat" to "🐱", "car" to "🚗", "plant" to "🪴",
    "flower" to "🌸", "tree" to "🌳", "phone" to "📱", "mobile phone" to "📱", "computer" to "💻", "laptop" to "💻",
    "book" to "📕", "chair" to "🪑", "table" to "🍽️", "shoe" to "👟", "bag" to "👜", "glasses" to "👓", "bottle" to "🍾",
    "fruit" to "🍎", "bread" to "🍞", "clock" to "⏰", "television" to "📺", "bird" to "🐦", "sky" to "🌤️", "hand" to "✋",
    "bicycle" to "🚲", "building" to "🏢", "toy" to "🧸", "box" to "📦", "pen" to "🖊️", "keyboard" to "⌨️",
)

@Composable
fun CameraScreen(progress: Progress, onBack: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var busy by remember { mutableStateOf(false) }
    val found = remember { mutableStateListOf<Found>() }
    var note by remember { mutableStateOf<String?>(null) }

    val translator = remember {
        Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(TranslateLanguage.ENGLISH).setTargetLanguage(TranslateLanguage.TURKISH).build()
        )
    }
    DisposableEffect(Unit) { onDispose { translator.close() } }

    fun analyze(bmp: Bitmap) {
        busy = true; found.clear(); note = null
        val labeler = ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.55f).build())
        labeler.process(InputImage.fromBitmap(bmp, 0))
            .addOnSuccessListener { labels ->
                val top = labels.sortedByDescending { it.confidence }.take(4)
                if (top.isEmpty()) { note = "Bir şey tanıyamadım, daha yakından dene 🙈"; busy = false; return@addOnSuccessListener }
                top.forEach { found += Found(it.text, null, it.confidence) }
                busy = false
                progress.incCamera()
                Voice.speak(top.first().text)
                translator.downloadModelIfNeeded()
                    .addOnSuccessListener {
                        found.toList().forEachIndexed { i, f ->
                            translator.translate(f.en).addOnSuccessListener { tr ->
                                val idx = found.indexOfFirst { it.en == f.en }
                                if (idx >= 0) found[idx] = found[idx].copy(tr = tr.lowercase())
                            }
                        }
                    }
                    .addOnFailureListener { note = "Türkçe çeviri için bir kez internet gerekiyor (dil paketi iniyor)." }
            }
            .addOnFailureListener { note = "Hata: ${it.message}"; busy = false }
    }

    val take = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) { bitmap = bmp; analyze(bmp) }
    }

    Column(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("←", color = Z.Text, fontSize = 26.sp, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("📷 Kamerayla Öğren", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }
        Box(
            Modifier.padding(16.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF00C6A7).copy(alpha = 0.25f), Color(0xFF1E5DD8).copy(alpha = 0.25f))))
                .border(2.dp, Z.Line, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            val b = bitmap
            if (b != null) {
                Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                if (busy) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Mascot(110.dp, Mood.THINK); Text("İnceliyorum…", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Mascot(150.dp, Mood.HAPPY)
                    Text("Etrafındaki bir eşyayı çek,\nİngilizcesini öğren!", color = Z.Sub, textAlign = TextAlign.Center, fontSize = 16.sp)
                }
            }
        }
        Box(Modifier.padding(horizontal = 16.dp)) {
            ChunkyButton(if (bitmap == null) "📸 FOTOĞRAF ÇEK" else "📸 YENİ FOTOĞRAF", Modifier.fillMaxWidth(), color = Z.Sky, dark = Z.SkyDark) {
                try { take.launch(null) } catch (e: Exception) { Toast.makeText(ctx, "Kamera açılamadı", Toast.LENGTH_SHORT).show() }
            }
        }
        note?.let { Text(it, color = Z.Gold, modifier = Modifier.padding(16.dp)) }
        Spacer(Modifier.height(12.dp))
        found.forEachIndexed { i, f ->
            val emoji = emojiGuess.entries.firstOrNull { f.en.lowercase().contains(it.key) }?.value ?: "✨"
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(if (i == 0) Z.Mint.copy(alpha = 0.14f) else Z.Card)
                    .border(1.5.dp, if (i == 0) Z.Mint else Z.Line, RoundedCornerShape(20.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(emoji, fontSize = 30.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(f.en, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(f.tr ?: "çevriliyor…", color = Z.Sub, fontSize = 14.sp)
                    Text("%${(f.confidence * 100).toInt()} emin", color = Z.Sub.copy(alpha = 0.7f), fontSize = 11.sp)
                }
                Text("🔊", fontSize = 24.sp, modifier = Modifier.clickable { Voice.speak(f.en) }.padding(8.dp))
                Text("➕", fontSize = 22.sp, modifier = Modifier.clickable {
                    val ok = progress.addCustomWord(f.en, f.tr ?: f.en, emoji)
                    Toast.makeText(ctx, if (ok) "Kelime defterine eklendi ✅" else "Zaten defterinde", Toast.LENGTH_SHORT).show()
                }.padding(8.dp))
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
