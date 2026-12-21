package com.alihan.zman

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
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
import com.alihan.zman.data.Story
import com.alihan.zman.engine.LessonFactory
import com.alihan.zman.engine.LessonPlan
import com.alihan.zman.engine.Scenario
import com.alihan.zman.engine.Voice
import com.alihan.zman.ui.*

sealed class Screen {
    data object Tabs : Screen()
    data class Lesson(val plan: LessonPlan, val back: Screen) : Screen()
    data class Chat(val scenario: Scenario) : Screen()
    data class StoryView(val story: Story) : Screen()
    data object Camera : Screen()
    data object Business : Screen()
    data object Onboarding : Screen()
    data class GamePlay(val game: Game) : Screen()
}

class MainActivity : ComponentActivity() {
    private lateinit var progress: Progress

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        Voice.init(this)
        Voice.rate = progress.speechRate
        com.alihan.zman.engine.Roast.level = progress.swearLevel
        com.alihan.zman.engine.Roast.voice = progress.voiceTr
        setContent { ZTheme { ZmanApp(progress) } }
    }

    override fun onDestroy() {
        super.onDestroy()
        Voice.stop()
    }
}

@Composable
fun ZmanApp(progress: Progress) {
    var screen by remember { mutableStateOf<Screen>(if (progress.onboarded) Screen.Tabs else Screen.Onboarding) }
    var tab by remember { mutableIntStateOf(0) }
    var placementResult by remember { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize().background(Z.Bg)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.96f)) togetherWith fadeOut(tween(180))
            },
            label = "screen"
        ) { s ->
            when (s) {
                Screen.Onboarding -> Onboarding(progress,
                    onZero = { goal -> progress.finishOnboarding(goal); screen = Screen.Tabs },
                    onPlacement = { goal ->
                        progress.finishOnboarding(goal)
                        screen = Screen.Lesson(LessonFactory.placement(), Screen.Tabs)
                    })
                Screen.Tabs -> Tabs(progress, tab, { tab = it }) { screen = it }
                is Screen.Lesson -> LessonScreen(s.plan, progress, onExit = { screen = s.back }) { results, earned, perfect ->
                    val p = s.plan
                    when (p.mode) {
                        LessonPlan.Mode.LESSON -> progress.completeLesson(p.unitId!!, p.lessonIndex, earned, perfect, p.wordIds)
                        LessonPlan.Mode.REVIEW -> progress.finishPractice(earned, perfect)
                        LessonPlan.Mode.PLACEMENT -> {
                            val units = LessonFactory.placementResult(results)
                            progress.applyPlacement(units)
                            progress.addXp(earned)
                            placementResult = units
                        }
                    }
                    screen = s.back
                }
                is Screen.Chat -> ChatScreen(progress, s.scenario) { screen = Screen.Tabs }
                is Screen.StoryView -> StoryScreen(s.story, progress) { screen = Screen.Tabs }
                Screen.Camera -> CameraScreen(progress) { screen = Screen.Tabs }
                is Screen.GamePlay -> GameScreen(s.game, progress) { screen = Screen.Tabs }
                Screen.Business -> BusinessScreen(progress, onBack = { screen = Screen.Tabs }) { u, i ->
                    screen = Screen.Lesson(LessonFactory.lesson(u, i), Screen.Business)
                }
            }
        }

        placementResult?.let { n ->
            androidx.compose.ui.window.Dialog(onDismissRequest = { placementResult = null }) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Z.Card).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Mascot(130.dp, Mood.CHEER)
                    Text("Sonuç hazır!", color = Z.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (n <= 1) "Sıfırdan başlıyoruz. En sağlam yol bu! 💪"
                        else "Harika! Ünite $n'den başlıyorsun: \"${Content.mainUnits[n - 1].title}\". Önceki ${n - 1} ünite açıldı.",
                        color = Z.Text, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    ChunkyButton("SÜPER", Modifier.fillMaxWidth()) { placementResult = null; tab = 0 }
                }
            }
        }
    }
}

private data class TabItem(val emoji: String, val label: String, val color: Color)

private val tabs = listOf(
    TabItem("🏠", "Plan", Z.Sky),
    TabItem("🔁", "Tekrar", Z.Gold),
    TabItem("💬", "Konuş", Z.Mint),
    TabItem("💀", "Arena", Z.Coral),
    TabItem("👤", "Profil", Z.Violet),
)

@Composable
private fun Tabs(progress: Progress, tab: Int, setTab: (Int) -> Unit, go: (Screen) -> Unit) {
    BackHandler(enabled = tab != 0) { setTab(0) }
    Box(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding()) {
        Box(Modifier.fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(
                    progress,
                    onStart = { u, i -> go(Screen.Lesson(LessonFactory.lesson(u, i), Screen.Tabs)) },
                    onReview = {
                        val due = progress.dueWords()
                        val ids = if (due.isNotEmpty()) due.shuffled().take(12) else progress.weakestWords(10)
                        val words = ids.mapNotNull { progress.wordFor(it) }
                        if (words.isNotEmpty()) go(Screen.Lesson(LessonFactory.review(words), Screen.Tabs))
                    },
                    onTab = setTab,
                )
                1 -> ReviewScreen(progress) { ids ->
                    val words = ids.mapNotNull { progress.wordFor(it) }
                    if (words.isNotEmpty()) go(Screen.Lesson(LessonFactory.review(words), Screen.Tabs))
                }
                2 -> ChatHome(progress) { go(Screen.Chat(it)) }
                3 -> ExploreScreen(
                    progress,
                    onCamera = { go(Screen.Camera) },
                    onStory = { go(Screen.StoryView(it)) },
                    onBusiness = { go(Screen.Business) },
                    onPlacement = { go(Screen.Lesson(LessonFactory.placement(), Screen.Tabs)) },
                    onGame = { go(Screen.GamePlay(it)) },
                )
                else -> ProfileScreen(progress)
            }
        }
        // floating bottom bar
        Row(
            Modifier.align(Alignment.BottomCenter).padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xF0232948), Color(0xF5151935))))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEachIndexed { i, t ->
                val sel = i == tab
                val sc by animateFloatAsState(if (sel) 1.15f else 1f, spring(dampingRatio = 0.45f), label = "tab")
                val due = if (i == 1) progress.dueWords().size else 0
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                        .background(if (sel) t.color.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { setTab(i) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Text(t.emoji, fontSize = 22.sp, modifier = Modifier.scale(sc))
                        if (due > 0) {
                            Box(
                                Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-4).dp).clip(RoundedCornerShape(50))
                                    .background(Z.Coral).padding(horizontal = 5.dp, vertical = 1.dp)
                            ) { Text("${due.coerceAtMost(99)}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text(t.label, color = if (sel) t.color else Z.Sub, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun Onboarding(progress: Progress, onZero: (Int) -> Unit, onPlacement: (Int) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var goal by remember { mutableIntStateOf(50) }
    Box(Modifier.fillMaxSize().background(BgBrush).systemBarsPadding()) {
        Sparkles(Modifier.fillMaxSize(), 40)
        AnimatedContent(step, label = "onb",
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut()) }
        ) { st ->
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                when (st) {
                    0 -> {
                        Spacer(Modifier.weight(1f))
                        Mascot(220.dp, Mood.SMUG)
                        Spacer(Modifier.height(10.dp))
                        Text("Zman", color = Z.Sky, fontWeight = FontWeight.Black, fontSize = 52.sp, letterSpacing = 2.sp)
                        Text("Ben Zumi. Hoş geldin ${progress.name} 🐲", color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("Sana sıfırdan İngilizce öğreteceğim.\nAma uyarayım: ağzım bozuk, hata yaparsan laf yersin. 😤", color = Z.Sub, fontSize = 16.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.weight(1f))
                        ChunkyButton("TAMAM, KABUL", Modifier.fillMaxWidth(), color = Z.Blue, dark = Z.BlueDark, textColor = Color.White) {
                            com.alihan.zman.engine.Voice.speakTr("Güzel. O zaman başlayalım, ağlamak yok.")
                            step = 1
                        }
                    }
                    1 -> {
                        Spacer(Modifier.height(20.dp))
                        MascotSays("Günde ne kadar çalışalım?", Mood.THINK, 100.dp)
                        Spacer(Modifier.height(24.dp))
                        listOf(30 to "Rahat · 5 dk", 50 to "Normal · 10 dk", 100 to "Ciddi · 20 dk", 150 to "Çok ciddi · 30 dk").forEach { (g, l) ->
                            val sel = goal == g
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(20.dp))
                                    .background(if (sel) Z.Mint.copy(alpha = 0.15f) else Z.Card)
                                    .border(2.dp, if (sel) Z.Mint else Z.Line, RoundedCornerShape(20.dp))
                                    .clickable { goal = g }.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(l, color = Z.Text, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                                Text("$g XP", color = if (sel) Z.Mint else Z.Sub, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        ChunkyButton("DEVAM", Modifier.fillMaxWidth()) { step = 2 }
                    }
                    else -> {
                        Spacer(Modifier.height(20.dp))
                        MascotSays("Nereden başlayalım?", Mood.HAPPY, 100.dp)
                        Spacer(Modifier.height(24.dp))
                        ChoiceCard("🌱", "Sıfırdan başla", "İngilizceyi ilk kez öğreniyorum") { onZero(goal) }
                        Spacer(Modifier.height(12.dp))
                        ChoiceCard("🎯", "Seviyemi belirle", "Biraz biliyorum, kısa bir sınav olsun") { onPlacement(goal) }
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceCard(emoji: String, title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Z.Card)
            .border(2.dp, Z.Line, RoundedCornerShape(24.dp)).clickable { onClick() }.padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 42.sp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            Text(desc, color = Z.Sub, fontSize = 14.sp)
        }
        Text("›", color = Z.Sub, fontSize = 30.sp)
    }
}
