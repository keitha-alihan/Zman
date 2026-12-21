package com.alihan.zman.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SrsItem(val level: Int, val due: Long)
data class CustomWord(val id: String, val en: String, val tr: String, val emoji: String)

data class Badge(val id: String, val emoji: String, val title: String, val desc: String)

class Progress(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("zman", Context.MODE_PRIVATE)

    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false))
        private set
    var name by mutableStateOf(prefs.getString("name", "Alihan") ?: "Alihan")
        private set
    var xp by mutableIntStateOf(prefs.getInt("xp", 0))
        private set
    var streak by mutableIntStateOf(prefs.getInt("streak", 0))
        private set
    var bestStreak by mutableIntStateOf(prefs.getInt("bestStreak", 0))
        private set
    var lastDay by mutableStateOf(prefs.getString("lastDay", "") ?: "")
        private set
    var dailyGoal by mutableIntStateOf(prefs.getInt("dailyGoal", 50))
        private set
    var apiKey by mutableStateOf(prefs.getString("apiKey", "") ?: "")
        private set
    var model by mutableStateOf(prefs.getString("model", "gemini-2.5-flash") ?: "gemini-2.5-flash")
        private set
    var speechRate by mutableFloatStateOf(prefs.getFloat("speechRate", 0.95f))
        private set
    var unlockedMain by mutableIntStateOf(prefs.getInt("unlockedMain", 1))
        private set
    var lessonsTotal by mutableIntStateOf(prefs.getInt("lessonsTotal", 0))
        private set
    var chatCount by mutableIntStateOf(prefs.getInt("chatCount", 0))
        private set
    var cameraCount by mutableIntStateOf(prefs.getInt("cameraCount", 0))
        private set
    var perfectLessons by mutableIntStateOf(prefs.getInt("perfectLessons", 0))
        private set
    var autoSpeak by mutableStateOf(prefs.getBoolean("autoSpeak", true))
        private set
    var swearLevel by mutableIntStateOf(prefs.getInt("swearLevel", 2))
        private set
    var voiceTr by mutableStateOf(prefs.getBoolean("voiceTr", true))
        private set
    val bests = mutableStateMapOf<String, Int>()
    val tasksToday = mutableStateMapOf<String, Int>()
    private var tasksDay: String = prefs.getString("tasksDay", "") ?: ""

    val lessonsDone = mutableStateMapOf<String, Int>()
    val dailyXp = mutableStateMapOf<String, Int>()
    val srs = mutableStateMapOf<String, SrsItem>()
    val customWords = mutableStateMapOf<String, CustomWord>()
    val storiesDone = mutableStateMapOf<String, Boolean>()

    init {
        loadObj("lessonsDone") { o, k -> lessonsDone[k] = o.getInt(k) }
        loadObj("dailyXp") { o, k -> dailyXp[k] = o.getInt(k) }
        loadObj("srs") { o, k ->
            val a = o.getJSONArray(k); srs[k] = SrsItem(a.getInt(0), a.getLong(1))
        }
        loadObj("custom") { o, k ->
            val a = o.getJSONArray(k); customWords[k] = CustomWord(k, a.getString(0), a.getString(1), a.getString(2))
        }
        loadObj("stories") { _, k -> storiesDone[k] = true }
        loadObj("bests") { o, k -> bests[k] = o.getInt(k) }
        if (prefs.getString("tasksDay", "") == dayKey()) loadObj("tasks") { o, k -> tasksToday[k] = o.getInt(k) }
        checkStreakBroken()
    }

    private fun loadObj(key: String, each: (JSONObject, String) -> Unit) {
        val raw = prefs.getString(key, null) ?: return
        try {
            val o = JSONObject(raw)
            val it = o.keys()
            while (it.hasNext()) each(o, it.next())
        } catch (_: Exception) {
        }
    }

    private fun saveAll() {
        val e = prefs.edit()
        e.putBoolean("onboarded", onboarded)
        e.putString("name", name)
        e.putInt("xp", xp)
        e.putInt("streak", streak)
        e.putInt("bestStreak", bestStreak)
        e.putString("lastDay", lastDay)
        e.putInt("dailyGoal", dailyGoal)
        e.putString("apiKey", apiKey)
        e.putString("model", model)
        e.putFloat("speechRate", speechRate)
        e.putInt("unlockedMain", unlockedMain)
        e.putInt("lessonsTotal", lessonsTotal)
        e.putInt("chatCount", chatCount)
        e.putInt("cameraCount", cameraCount)
        e.putInt("perfectLessons", perfectLessons)
        e.putBoolean("autoSpeak", autoSpeak)
        e.putInt("swearLevel", swearLevel)
        e.putBoolean("voiceTr", voiceTr)
        e.putString("bests", JSONObject().apply { bests.forEach { (k, v) -> put(k, v) } }.toString())
        e.putString("tasksDay", tasksDay)
        e.putString("tasks", JSONObject().apply { tasksToday.forEach { (k, v) -> put(k, v) } }.toString())
        e.putString("lessonsDone", JSONObject().apply { lessonsDone.forEach { (k, v) -> put(k, v) } }.toString())
        e.putString("dailyXp", JSONObject().apply { dailyXp.forEach { (k, v) -> put(k, v) } }.toString())
        e.putString("srs", JSONObject().apply {
            srs.forEach { (k, v) -> put(k, JSONArray().put(v.level).put(v.due)) }
        }.toString())
        e.putString("custom", JSONObject().apply {
            customWords.forEach { (k, v) -> put(k, JSONArray().put(v.en).put(v.tr).put(v.emoji)) }
        }.toString())
        e.putString("stories", JSONObject().apply { storiesDone.keys.forEach { put(it, true) } }.toString())
        e.apply()
    }

    // ---------- dates & streak ----------
    private fun dayKey(offset: Int = 0): String {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, offset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.time)
    }

    private fun checkStreakBroken() {
        if (lastDay.isNotEmpty() && lastDay != dayKey() && lastDay != dayKey(-1)) {
            streak = 0
            saveAll()
        }
    }

    val todayXp: Int get() = dailyXp[dayKey()] ?: 0

    fun weekXp(): List<Pair<String, Int>> {
        val names = listOf("Pz", "Pt", "Sa", "Ça", "Pe", "Cu", "Ct")
        return (-6..0).map { off ->
            val c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, off)
            names[c.get(Calendar.DAY_OF_WEEK) - 1] to (dailyXp[dayKey(off)] ?: 0)
        }
    }

    fun addXp(amount: Int) {
        val today = dayKey()
        if (lastDay != today) {
            streak = if (lastDay == dayKey(-1)) streak + 1 else 1
            lastDay = today
            if (streak > bestStreak) bestStreak = streak
        }
        xp += amount
        dailyXp[today] = (dailyXp[today] ?: 0) + amount
        saveAll()
    }

    val activeToday: Boolean get() = lastDay == dayKey()

    // ---------- units ----------
    fun done(unitId: String): Int = lessonsDone[unitId] ?: 0

    fun isUnitUnlocked(u: CourseUnit): Boolean {
        val list = if (u.track == "main") Content.mainUnits else Content.businessUnits
        val idx = list.indexOf(u)
        if (idx <= 0) return true
        if (u.track == "main" && u.number <= unlockedMain) return true
        return done(list[idx - 1].id) >= Content.LESSONS_PER_UNIT
    }

    fun completeLesson(unitId: String, lessonIndex: Int, earned: Int, perfect: Boolean, words: List<String>) {
        val cur = done(unitId)
        if (lessonIndex >= cur) lessonsDone[unitId] = (lessonIndex + 1).coerceAtMost(Content.LESSONS_PER_UNIT)
        lessonsTotal += 1
        if (perfect) perfectLessons += 1
        learnWords(words)
        markTask("lesson")
        addXp(earned)
    }

    fun finishPractice(earned: Int, perfect: Boolean) {
        markTask("review")
        lessonsTotal += 1
        if (perfect) perfectLessons += 1
        addXp(earned)
    }

    fun applyPlacement(units: Int) {
        unlockedMain = units.coerceIn(1, Content.mainUnits.size)
        // mark previous units words as learned so review works
        Content.mainUnits.take(unlockedMain - 1).forEach { u ->
            lessonsDone[u.id] = Content.LESSONS_PER_UNIT
            learnWords(u.words.map { it.id })
        }
        saveAll()
    }

    val learnerLevel: String
        get() {
            val finished = Content.mainUnits.count { done(it.id) >= Content.LESSONS_PER_UNIT }
            return when {
                finished < 3 -> "A1"
                finished < 7 -> "A2"
                else -> "B1"
            }
        }

    // ---------- spaced repetition ----------
    private val intervals = longArrayOf(0, 1, 2, 4, 7, 15, 30)
    private val dayMs = 24L * 60 * 60 * 1000

    fun learnWords(ids: List<String>) {
        val now = System.currentTimeMillis()
        ids.forEach { if (!srs.containsKey(it)) srs[it] = SrsItem(1, now + dayMs) }
        saveAll()
    }

    fun review(id: String, correct: Boolean) {
        val now = System.currentTimeMillis()
        val cur = srs[id] ?: SrsItem(1, now)
        val lvl = if (correct) (cur.level + 1).coerceAtMost(6) else 1
        srs[id] = SrsItem(lvl, now + intervals[lvl] * dayMs - 60_000)
        saveAll()
    }

    fun dueWords(): List<String> {
        val now = System.currentTimeMillis()
        return srs.filter { it.value.due <= now }.keys.toList()
    }

    fun weakestWords(n: Int): List<String> = srs.entries.sortedBy { it.value.level }.take(n).map { it.key }

    fun wordFor(id: String): Word? {
        Content.allWords[id]?.let { return it }
        customWords[id]?.let { return Word(it.id, it.en, it.tr, it.emoji) }
        return null
    }

    fun addCustomWord(en: String, tr: String, emoji: String): Boolean {
        val id = "c:" + en.lowercase(Locale.US)
        if (customWords.containsKey(id)) return false
        customWords[id] = CustomWord(id, en.lowercase(Locale.US), tr, emoji)
        srs[id] = SrsItem(1, System.currentTimeMillis())
        saveAll()
        return true
    }

    // ---------- daily plan & games ----------
    fun task(name: String): Int {
        if (tasksDay != dayKey()) return 0
        return tasksToday[name] ?: 0
    }

    fun markTask(name: String) {
        val today = dayKey()
        if (tasksDay != today) { tasksToday.clear(); tasksDay = today }
        tasksToday[name] = (tasksToday[name] ?: 0) + 1
        saveAll()
    }

    /** returns true if new record */
    fun submitScore(game: String, score: Int): Boolean {
        val old = bests[game] ?: 0
        markTask("game")
        if (score > old) { bests[game] = score; saveAll(); return true }
        saveAll()
        return false
    }

    fun updateSwear(v: Int) { swearLevel = v; saveAll() }
    fun updateVoiceTr(v: Boolean) { voiceTr = v; saveAll() }

    // ---------- misc ----------
    fun markStory(id: String) { storiesDone[id] = true; markTask("story") }
    fun incChat() { chatCount += 1; markTask("chat") }
    fun incCamera() { cameraCount += 1; saveAll() }

    fun finishOnboarding(goal: Int) { dailyGoal = goal; onboarded = true; saveAll() }
    fun updateName(v: String) { name = v; saveAll() }
    fun updateGoal(v: Int) { dailyGoal = v; saveAll() }
    fun updateApiKey(v: String) { apiKey = v.trim(); saveAll() }
    fun updateModel(v: String) { model = v.trim().ifEmpty { "gemini-2.5-flash" }; saveAll() }
    fun updateRate(v: Float) { speechRate = v; saveAll() }
    fun updateAutoSpeak(v: Boolean) { autoSpeak = v; saveAll() }

    fun resetAll() {
        prefs.edit().clear().apply()
        lessonsDone.clear(); dailyXp.clear(); srs.clear(); customWords.clear(); storiesDone.clear()
        xp = 0; streak = 0; bestStreak = 0; lastDay = ""; unlockedMain = 1; lessonsTotal = 0
        chatCount = 0; cameraCount = 0; perfectLessons = 0; onboarded = false
        val key = apiKey
        saveAll()
        apiKey = key
        saveAll()
    }

    fun badges(): List<Pair<Badge, Boolean>> = listOf(
        Badge("first", "🌱", "İlk Adım", "İlk dersini bitir") to (lessonsTotal >= 1),
        Badge("s3", "🔥", "Ateşli", "3 günlük seri") to (bestStreak >= 3),
        Badge("s7", "☄️", "Durdurulamaz", "7 günlük seri") to (bestStreak >= 7),
        Badge("w50", "📚", "Kelime Avcısı", "50 kelime öğren") to (srs.size >= 50),
        Badge("perfect", "💎", "Kusursuz", "Hatasız bir ders") to (perfectLessons >= 1),
        Badge("chat", "🤖", "Sohbetçi", "Yapay zekâyla konuş") to (chatCount >= 1),
        Badge("cam", "📷", "Kaşif", "Kamerayla kelime bul") to (cameraCount >= 1),
        Badge("story", "📖", "Kitap Kurdu", "3 hikâye bitir") to (storiesDone.size >= 3),
        Badge("xp1k", "🏆", "Şampiyon", "1000 XP topla") to (xp >= 1000),
    )
}
