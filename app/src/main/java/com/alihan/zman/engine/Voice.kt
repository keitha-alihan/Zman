package com.alihan.zman.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.mutableStateOf
import java.util.Locale
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object Voice {
    private var tts: TextToSpeech? = null
    private var ready = false
    var rate = 0.95f
    val speaking = mutableStateOf(false)
    private var pending: String? = null
    private var trTts: TextToSpeech? = null
    private var trReady = false

    fun init(context: Context) {
        if (tts != null) return
        trTts = TextToSpeech(context.applicationContext) { st ->
            if (st == TextToSpeech.SUCCESS) {
                val r = trTts?.setLanguage(Locale("tr", "TR"))
                trReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                trTts?.setPitch(0.85f)
                trTts?.setSpeechRate(1.12f)
                trTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { speaking.value = true }
                    override fun onDone(utteranceId: String?) { speaking.value = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { speaking.value = false }
                })
            }
        }
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val t = tts ?: return@TextToSpeech
                val res = t.setLanguage(Locale.US)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    t.setLanguage(Locale.UK)
                }
                // prefer a high quality offline voice if present
                try {
                    val best = t.voices?.filter { it.locale.language == "en" && it.locale.country == "US" && !it.isNetworkConnectionRequired }
                        ?.maxByOrNull { it.quality }
                    if (best != null) t.voice = best
                } catch (_: Exception) {
                }
                t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { speaking.value = true }
                    override fun onDone(utteranceId: String?) { speaking.value = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { speaking.value = false }
                })
                ready = true
                pending?.let { speak(it) }
                pending = null
            }
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        val t = tts
        if (t == null || !ready) { pending = text; return }
        trTts?.stop()
        t.setSpeechRate(if (slow) 0.55f else rate)
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "z" + System.nanoTime())
    }

    /** Zumi'nin Türkçe laf sokması */
    fun speakTr(text: String) {
        val t = trTts ?: return
        if (!trReady) return
        tts?.stop()
        val clean = text.replace("amk", "amk").replace("…", ", ")
        t.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "tr" + System.nanoTime())
    }

    /** Önce Türkçe laf, sonra İngilizce cümle */
    fun speakTrThenEn(tr: String, en: String) {
        val t = trTts
        if (t == null || !trReady) { speak(en); return }
        t.speak(tr, TextToSpeech.QUEUE_FLUSH, null, "tr" + System.nanoTime())
        thread {
            Thread.sleep(300)
            while (t.isSpeaking) Thread.sleep(100)
            speak(en)
        }
    }

    fun stop() { tts?.stop(); trTts?.stop(); speaking.value = false }
}

object Sfx {
    private const val SR = 22050

    private fun play(notes: List<Pair<Double, Int>>, volume: Double = 0.35) {
        thread {
            try {
                val total = notes.sumOf { it.second } * SR / 1000
                val buf = ShortArray(total + SR / 10)
                var pos = 0
                for ((f, ms) in notes) {
                    val n = ms * SR / 1000
                    for (i in 0 until n) {
                        val tt = i.toDouble() / SR
                        val env = minOf(1.0, i / 200.0) * exp(-3.5 * tt / (ms / 1000.0))
                        val v = (sin(2 * PI * f * tt) + 0.3 * sin(4 * PI * f * tt)) * env * volume
                        val idx = pos + i
                        if (idx < buf.size) buf[idx] = (v * Short.MAX_VALUE * 0.75).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    pos += n
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder().setSampleRate(SR)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
                    )
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep((buf.size * 1000L / SR) + 100)
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    fun correct() = play(listOf(784.0 to 90, 1046.5 to 180))
    fun wrong() = play(listOf(311.1 to 140, 233.1 to 220), 0.3)
    fun complete() = play(listOf(523.3 to 110, 659.3 to 110, 784.0 to 110, 1046.5 to 320))
    fun tap() = play(listOf(1200.0 to 35), 0.12)
}
