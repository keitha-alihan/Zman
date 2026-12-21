package com.alihan.zman.engine

import com.alihan.zman.data.Content
import com.alihan.zman.data.CourseUnit
import com.alihan.zman.data.Sentence
import com.alihan.zman.data.Word
import java.util.Locale
import kotlin.random.Random

data class Opt(val text: String, val emoji: String? = null)

sealed class Ex {
    abstract val title: String

    /** Choose one of the options. */
    data class Pick(
        override val title: String,
        val prompt: String?,
        val promptEmoji: String?,
        val audio: String?,
        val options: List<Opt>,
        val correct: Int,
        val wordId: String?,
        val bigCards: Boolean = false,
    ) : Ex()

    /** Match English–Turkish pairs. */
    data class Match(override val title: String, val pairs: List<Pair<String, String>>) : Ex()

    /** Arrange word tiles to form the sentence. */
    data class Build(
        override val title: String,
        val promptTr: String?,
        val audio: String?,
        val answer: String,
        val tiles: List<String>,
    ) : Ex()

    /** Type the English translation. */
    data class Type(override val title: String, val promptTr: String, val answer: String) : Ex()

    /** Say the sentence out loud. */
    data class Speak(override val title: String, val text: String, val tr: String) : Ex()
}

data class LessonPlan(
    val title: String,
    val exercises: List<Ex>,
    val unitId: String?,
    val lessonIndex: Int,
    val xp: Int,
    val wordIds: List<String>,
    val mode: Mode,
) {
    enum class Mode { LESSON, REVIEW, PLACEMENT }
}

object TextMatch {
    private val contractions = mapOf(
        "i'm" to "i am", "you're" to "you are", "he's" to "he is", "she's" to "she is",
        "it's" to "it is", "we're" to "we are", "they're" to "they are", "don't" to "do not",
        "doesn't" to "does not", "didn't" to "did not", "can't" to "cannot", "won't" to "will not",
        "isn't" to "is not", "aren't" to "are not", "i'll" to "i will", "i've" to "i have",
        "what's" to "what is", "let's" to "let us", "there's" to "there is", "where's" to "where is",
        "can not" to "cannot",
    )

    fun normalize(s: String): String {
        var t = s.lowercase(Locale.US).replace('’', '\'')
        t = t.replace(Regex("[^a-z0-9' ]"), " ").replace(Regex("\\s+"), " ").trim()
        contractions.forEach { (k, v) -> t = t.replace(Regex("\\b" + Regex.escape(k) + "\\b"), v) }
        return t.replace("'", "").trim()
    }

    fun tokens(s: String): List<String> =
        s.replace(Regex("[.,!?]"), "").split(" ").filter { it.isNotBlank() }

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val tmp = dp[j]
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
                prev = tmp
            }
        }
        return dp[b.length]
    }

    /** 0..1 similarity */
    fun similarity(a: String, b: String): Double {
        val x = normalize(a); val y = normalize(b)
        if (x.isEmpty() && y.isEmpty()) return 1.0
        val d = levenshtein(x, y)
        return 1.0 - d.toDouble() / maxOf(x.length, y.length)
    }

    /** Word overlap for speech results */
    fun speechScore(said: String, target: String): Double {
        val t = normalize(target).split(" ").filter { it.isNotEmpty() }
        val s = normalize(said).split(" ").filter { it.isNotEmpty() }.toMutableList()
        if (t.isEmpty()) return 0.0
        var hit = 0
        for (w in t) {
            val idx = s.indexOfFirst { it == w || (w.length > 3 && levenshtein(it, w) <= 1) }
            if (idx >= 0) { hit++; s.removeAt(idx) }
        }
        return hit.toDouble() / t.size
    }

    fun typedCorrect(typed: String, answer: String): Boolean = similarity(typed, answer) >= 0.88
}

object LessonFactory {

    private fun pickWordEnToTr(w: Word, pool: List<Word>, r: Random): Ex {
        val opts = (pool.filter { it.id != w.id }.shuffled(r).take(3) + w).shuffled(r)
        return Ex.Pick("Bu ne demek?", w.en, w.emoji, w.en, opts.map { Opt(it.tr) }, opts.indexOf(w), w.id)
    }

    private fun pickWordTrToEn(w: Word, pool: List<Word>, r: Random): Ex {
        val opts = (pool.filter { it.id != w.id }.shuffled(r).take(3) + w).shuffled(r)
        return Ex.Pick("\"${w.tr}\" hangisi?", null, null, null, opts.map { Opt(it.en, it.emoji) }, opts.indexOf(w), w.id, bigCards = true)
    }

    private fun listenWord(w: Word, pool: List<Word>, r: Random): Ex {
        val opts = (pool.filter { it.id != w.id }.shuffled(r).take(3) + w).shuffled(r)
        return Ex.Pick("Duyduğunu seç", null, null, w.en, opts.map { Opt(it.en) }, opts.indexOf(w), w.id)
    }

    private fun match(words: List<Word>, r: Random): Ex =
        Ex.Match("Eşleri bul", words.shuffled(r).take(5).map { it.en to it.tr })

    private fun build(s: Sentence, distractPool: List<String>, r: Random, listen: Boolean): Ex {
        val toks = TextMatch.tokens(s.en)
        val lower = toks.map { it.lowercase(Locale.US) }.toSet()
        val distract = distractPool.filter { it.lowercase(Locale.US) !in lower && !it.contains(" ") }
            .distinct().shuffled(r).take(3)
        return if (listen)
            Ex.Build("Duyduğun cümleyi kur", null, s.en, s.en, (toks + distract).shuffled(r))
        else
            Ex.Build("Bu cümleyi çevir", s.tr, s.en, s.en, (toks + distract).shuffled(r))
    }

    private fun type(s: Sentence): Ex = Ex.Type("İngilizce yaz", s.tr, s.en)
    private fun speak(s: Sentence): Ex = Ex.Speak("Sesli söyle", s.en, s.tr)
    private fun speakWord(w: Word): Ex = Ex.Speak("Bu kelimeyi söyle", w.en, w.tr)

    fun lesson(u: CourseUnit, index: Int): LessonPlan {
        val r = Random(System.nanoTime())
        val words = u.words
        val half = words.size / 2
        val pool = words
        val distract = Content.allUnits.flatMap { it.words }.map { it.en } + words.map { it.en }
        val sents = u.sentences
        val ex = mutableListOf<Ex>()
        val focus: List<Word>
        when (index) {
            0 -> {
                focus = words.take(half)
                focus.forEach { ex += pickWordEnToTr(it, pool, r) }
                ex += match(focus, r)
                focus.shuffled(r).take(2).forEach { ex += pickWordTrToEn(it, pool, r) }
                focus.shuffled(r).take(2).forEach { ex += listenWord(it, pool, r) }
                ex += speakWord(focus.random(r))
            }
            1 -> {
                focus = words.drop(half)
                focus.forEach { ex += pickWordEnToTr(it, pool, r) }
                ex += match(focus, r)
                focus.shuffled(r).take(2).forEach { ex += pickWordTrToEn(it, pool, r) }
                focus.shuffled(r).take(2).forEach { ex += listenWord(it, pool, r) }
                ex += speakWord(focus.random(r))
            }
            2 -> {
                focus = words
                sents.take(3).forEach { ex += build(it, distract, r, false) }
                ex += match(words, r)
                sents.take(3).forEach { ex += build(it, distract, r, true) }
                ex += speak(sents[0]); ex += speak(sents[1])
                words.shuffled(r).take(2).forEach { ex += listenWord(it, pool, r) }
            }
            3 -> {
                focus = words
                sents.drop(3).forEach { ex += build(it, distract, r, false) }
                ex += type(sents[3])
                sents.drop(3).take(2).forEach { ex += build(it, distract, r, true) }
                ex += speak(sents[4]); ex += speak(sents[5])
                ex += match(words, r)
                words.shuffled(r).take(2).forEach { ex += pickWordTrToEn(it, pool, r) }
            }
            else -> {
                focus = words
                val ss = sents.shuffled(r)
                ex += type(ss[0]); ex += type(ss[1])
                ex += build(ss[2], distract, r, true)
                ex += build(ss[3], distract, r, false)
                ex += speak(ss[4]); ex += speak(ss[5])
                words.shuffled(r).take(3).forEach { ex += listenWord(it, pool, r) }
                ex += match(words, r)
                words.shuffled(r).take(2).forEach { ex += pickWordTrToEn(it, pool, r) }
            }
        }
        val title = if (index == 4) "${u.title} · Ünite Sınavı" else "${u.title} · Ders ${index + 1}"
        val xp = if (index == 4) 25 else 15
        val ordered = if (index <= 1) ex else ex.shuffled(r)
        return LessonPlan(title, ordered, u.id, index, xp, focus.map { it.id }, LessonPlan.Mode.LESSON)
    }

    fun review(words: List<Word>): LessonPlan {
        val r = Random(System.nanoTime())
        val pool = (words + Content.allUnits.flatMap { it.words }.shuffled(r).take(12)).distinctBy { it.id }
        val ex = words.take(12).mapIndexed { i, w ->
            when (i % 4) {
                0 -> pickWordEnToTr(w, pool, r)
                1 -> pickWordTrToEn(w, pool, r)
                2 -> listenWord(w, pool, r)
                else -> if (i % 8 == 3) speakWord(w) else pickWordEnToTr(w, pool, r)
            }
        }.toMutableList()
        if (words.size >= 5) ex.add(ex.size / 2, match(words, r))
        return LessonPlan("Akıllı Tekrar", ex, null, 0, 10 + words.size.coerceAtMost(12), words.map { it.id }, LessonPlan.Mode.REVIEW)
    }

    /** 3 questions per band, bands of units: [1-2],[3-5],[6-8],[9-10],[11-12] */
    val placementBands = listOf(listOf(0, 1), listOf(2, 3, 4), listOf(5, 6, 7), listOf(8, 9), listOf(10, 11))

    fun placement(): LessonPlan {
        val r = Random(System.nanoTime())
        val ex = mutableListOf<Ex>()
        val distract = Content.allUnits.flatMap { it.words }.map { it.en }
        placementBands.forEach { band ->
            val units = band.map { Content.mainUnits[it] }
            val words = units.flatMap { it.words }
            val sents = units.flatMap { it.sentences }.shuffled(r)
            ex += pickWordEnToTr(words.random(r), words, r)
            ex += build(sents[0], distract, r, false)
            ex += build(sents[1], distract, r, true)
        }
        return LessonPlan("Seviye Tespit Sınavı", ex, null, 0, 20, emptyList(), LessonPlan.Mode.PLACEMENT)
    }

    /** Returns number of unlocked main units given first-try correctness of placement exercises. */
    fun placementResult(results: List<Boolean>): Int {
        var unlockedUpTo = 1
        placementBands.forEachIndexed { i, band ->
            val chunk = results.drop(i * 3).take(3)
            if (chunk.count { it } >= 2) unlockedUpTo = band.last() + 2 else return unlockedUpTo.coerceAtMost(Content.mainUnits.size)
        }
        return unlockedUpTo.coerceAtMost(Content.mainUnits.size)
    }
}
