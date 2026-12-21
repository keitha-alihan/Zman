package com.alihan.zman.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alihan.zman.data.Content
import com.alihan.zman.data.Progress
import com.alihan.zman.engine.Voice

@Composable
fun ProfileScreen(progress: Progress) {
    var showSettings by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 110.dp)) {
        // header
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF172554))))
        ) {
            Sparkles(Modifier.matchParentSize(), 30)
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text("⚙️", fontSize = 24.sp, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { showSettings = true }.padding(6.dp))
                }
                Mascot(130.dp, Mood.SMUG)
                Text(progress.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                Text("Seviye ${progress.learnerLevel} · ${progress.lessonsTotal} ders", color = Color.White.copy(alpha = 0.75f))
            }
        }
        Column(Modifier.padding(16.dp)) {
            SectionTitle("İstatistikler")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("🔥", "${progress.streak}", "Gün serisi", Z.Gold, Modifier.weight(1f))
                StatBox("💎", "${progress.xp}", "Toplam XP", Z.Sky, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("📚", "${progress.srs.size}", "Kelime", Z.Mint, Modifier.weight(1f))
                val units = Content.allUnits.count { progress.done(it.id) >= Content.LESSONS_PER_UNIT }
                StatBox("🏅", "$units", "Biten ünite", Z.Coral, Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            SectionTitle("Bu hafta")
            Spacer(Modifier.height(10.dp))
            WeekChart(progress.weekXp())
            Spacer(Modifier.height(22.dp))
            SectionTitle("Rozetler")
            Spacer(Modifier.height(10.dp))
            progress.badges().chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                    row.forEach { (b, got) ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                                .background(if (got) Z.Gold.copy(alpha = 0.14f) else Z.Card)
                                .border(1.5.dp, if (got) Z.Gold.copy(alpha = 0.6f) else Z.Line, RoundedCornerShape(20.dp))
                                .padding(vertical = 14.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(b.emoji, fontSize = 34.sp, modifier = Modifier.alpha(if (got) 1f else 0.25f))
                            Text(b.title, color = if (got) Z.Text else Z.Sub, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, textAlign = TextAlign.Center)
                            Text(b.desc, color = Z.Sub, fontSize = 10.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
    if (showSettings) SettingsDialog(progress) { showSettings = false }
}

@Composable
private fun StatBox(emoji: String, value: String, label: String, color: Color, modifier: Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(Z.Card).border(1.dp, Z.Line, RoundedCornerShape(20.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(label, color = Z.Sub, fontSize = 12.sp)
        }
    }
}

@Composable
private fun WeekChart(data: List<Pair<String, Int>>) {
    val max = (data.maxOfOrNull { it.second } ?: 0).coerceAtLeast(20)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Z.Card).padding(16.dp)) {
        Text("${data.sumOf { it.second }} XP", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val bw = size.width / (data.size * 1.6f)
            data.forEachIndexed { i, (_, v) ->
                val x = i * size.width / data.size + (size.width / data.size - bw) / 2
                val h = (v.toFloat() / max) * size.height
                drawRoundRect(Z.Line, Offset(x, 0f), Size(bw, size.height), CornerRadius(12f, 12f))
                if (v > 0) drawRoundRect(
                    Brush.verticalGradient(listOf(Z.Mint, Z.Sky), startY = size.height - h, endY = size.height),
                    Offset(x, size.height - h), Size(bw, h), CornerRadius(12f, 12f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            data.forEachIndexed { i, (d, _) ->
                Text(d, color = if (i == data.lastIndex) Z.Mint else Z.Sub, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SettingsDialog(progress: Progress, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(progress.name) }
    var model by remember { mutableStateOf(progress.model) }
    var key by remember { mutableStateOf(progress.apiKey) }
    var rate by remember { mutableFloatStateOf(progress.speechRate) }
    var confirmReset by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Z.Violet, unfocusedBorderColor = Z.Line, focusedTextColor = Z.Text,
        unfocusedTextColor = Z.Text, focusedContainerColor = Z.Card2, unfocusedContainerColor = Z.Card2,
        focusedLabelColor = Z.Violet, unfocusedLabelColor = Z.Sub,
    )
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Z.Card)
                .verticalScroll(rememberScrollState()).padding(20.dp)
        ) {
            Text("⚙️ Ayarlar", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(name, { name = it }, label = { Text("Adın") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            Text("Günlük hedef", color = Z.Sub, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 50, 100, 150).forEach { g ->
                    val sel = progress.dailyGoal == g
                    Text("$g XP", color = if (sel) Z.Bg else Z.Text, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (sel) Z.Mint else Z.Card2)
                            .clickable { progress.updateGoal(g) }.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Zumi'nin ağzı", color = Z.Sub, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "😇 Hafif", 1 to "😤 Orta", 2 to "🤬 Sert").forEach { (lv, label) ->
                    val sel = progress.swearLevel == lv
                    Text(label, color = if (sel) Z.Bg else Z.Text, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (sel) Z.Coral else Z.Card2)
                            .clickable { progress.updateSwear(lv); com.alihan.zman.engine.Roast.level = lv; com.alihan.zman.engine.Roast.say(com.alihan.zman.engine.Roast.Ev.WRONG) }
                            .padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Zumi Türkçe sesli konuşsun", color = Z.Text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Switch(progress.voiceTr, { progress.updateVoiceTr(it); com.alihan.zman.engine.Roast.voice = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = Z.Mint, checkedThumbColor = Color.White))
            }
            Spacer(Modifier.height(16.dp))
            Text("Konuşma hızı: ${"%.2f".format(rate)}x", color = Z.Sub, fontWeight = FontWeight.Bold)
            Slider(rate, { rate = it }, valueRange = 0.5f..1.3f,
                colors = SliderDefaults.colors(thumbColor = Z.Mint, activeTrackColor = Z.Mint, inactiveTrackColor = Z.Line))
            Text("🔊 Dene", color = Z.Sky, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                Voice.rate = rate; Voice.speak("Hello! This is how fast I speak.")
            }.padding(vertical = 4.dp))
            Spacer(Modifier.height(14.dp))
            Text("Yapay zekâ (Gemini)", color = Z.Sub, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(key, { key = it.trim() }, label = { Text("API anahtarı") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(model, { model = it.trim() }, label = { Text("Model adı") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Text("Varsayılan: gemini-2.5-flash. Hata alırsan başka bir model adı dene.", color = Z.Sub, fontSize = 11.sp)
            Spacer(Modifier.height(18.dp))
            ChunkyButton("KAYDET", Modifier.fillMaxWidth()) {
                progress.updateName(name.ifBlank { "Öğrenci" })
                progress.updateApiKey(key)
                progress.updateModel(model)
                progress.updateRate(rate); Voice.rate = rate
                onDismiss()
            }
            Spacer(Modifier.height(10.dp))
            Text(
                if (confirmReset) "Emin misin? Tekrar dokun → her şey silinir" else "İlerlemeyi sıfırla",
                color = Z.Coral, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable {
                    if (confirmReset) { progress.resetAll(); onDismiss() } else confirmReset = true
                }.padding(10.dp)
            )
            Text("Zman v2 · Alihan için yapıldı 🐲", color = Z.Sub, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}
