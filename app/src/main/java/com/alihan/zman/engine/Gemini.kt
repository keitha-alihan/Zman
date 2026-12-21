package com.alihan.zman.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMsg(
    val fromUser: Boolean,
    val text: String,
    val tr: String = "",
    val correction: String = "",
    val corrected: String = "",
)

data class AiReply(
    val reply: String,
    val replyTr: String,
    val correction: String,
    val corrected: String,
    val suggestions: List<String>,
)

data class Scenario(val id: String, val emoji: String, val title: String, val desc: String, val prompt: String, val color: Long)

object Scenarios {
    val all = listOf(
        Scenario("free", "💬", "Serbest Sohbet", "Her konuda konuş", "A friendly free conversation about the learner's day, hobbies and life.", 0xFF8C7BFF),
        Scenario("cafe", "☕", "Kafede", "Sipariş ver", "You are a barista in a cafe. The learner is a customer ordering drinks and food.", 0xFFFF6B81),
        Scenario("airport", "✈️", "Havalimanında", "Check-in yap", "You are an airline check-in agent at the airport. The learner is a passenger.", 0xFF45C3FF),
        Scenario("hotel", "🏨", "Otelde", "Oda ayırt", "You are a hotel receptionist. The learner wants to check in and asks questions about the hotel.", 0xFFFFC845),
        Scenario("shop", "🛍️", "Alışveriş", "Kıyafet al", "You are a shop assistant in a clothes store. The learner wants to buy something.", 0xFF4DE8B0),
        Scenario("directions", "🗺️", "Yol Tarifi", "Yol sor", "You are a local person in London. The learner is a tourist asking for directions.", 0xFF45C3FF),
        Scenario("interview", "👔", "İş Görüşmesi", "Kendini tanıt", "You are an HR manager interviewing the learner for a warehouse team leader job.", 0xFF8C7BFF),
        Scenario("warehouse", "📦", "Depoda Vardiya", "Ekibe talimat ver", "You are a new warehouse worker on your first day. The learner is your shift supervisor who manages about 50 people and gives you tasks. Ask questions about tasks, safety and breaks.", 0xFFFFC845),
        Scenario("doctor", "🩺", "Eczanede", "Derdini anlat", "You are a pharmacist. The learner has a mild cold and asks for advice.", 0xFFFF6B81),
    )
}

class GeminiException(msg: String) : Exception(msg)

object Gemini {

    private fun systemPrompt(level: String, scenario: Scenario) = """
You are Zumi, a grumpy little mint-green dragon and English conversation partner inside the "Zman" language app. The learner is a Turkish speaker learning English.
Personality: ${Roast.chatPersona()} You are funny, never boring, and you still genuinely teach.
Learner level: $level (CEFR). Scenario: ${scenario.prompt}
Rules:
- Stay in your scenario role (with your grumpy personality) and keep the conversation natural and entertaining.
- Use simple English that matches the level. For A1 use very short, very simple sentences.
- Keep each reply to 1-3 short sentences and usually end with a question so the learner keeps talking.
- If the learner writes in Turkish, gently answer in English and help them say it in English.
- Speech recognition may produce small transcription errors; ignore obvious transcription issues, focus on real grammar and word mistakes.
Respond ONLY with a JSON object with these fields:
"reply": your English reply,
"reply_tr": Turkish translation of your reply,
"correction": if the learner's LAST message has grammar, word choice or naturalness mistakes, a short explanation in Turkish in your roasting personality (max 2 sentences, must still clearly explain the mistake); otherwise an empty string,
"corrected": the corrected natural English version of the learner's last message, or an empty string if it was fine,
"suggestions": an array of 3 short English sentences the learner could say next (level appropriate).
""".trim()

    suspend fun chat(apiKey: String, model: String, level: String, scenario: Scenario, history: List<ChatMsg>): AiReply =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) throw GeminiException("API anahtarı yok")
            val contents = JSONArray()
            contents.put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text",
                "(Start the conversation now. Greet the learner and open the scenario in your role.)"))))
            history.forEach { m ->
                val txt = if (m.fromUser) m.text else m.text
                contents.put(JSONObject().put("role", if (m.fromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", txt))))
            }
            val body = JSONObject()
                .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt(level, scenario)))))
                .put("contents", contents)
                .put("safetySettings", JSONArray()
                    .put(JSONObject().put("category", "HARM_CATEGORY_HARASSMENT").put("threshold", "BLOCK_ONLY_HIGH"))
                    .put(JSONObject().put("category", "HARM_CATEGORY_HATE_SPEECH").put("threshold", "BLOCK_ONLY_HIGH")))
                .put("generationConfig", JSONObject()
                    .put("temperature", 0.8)
                    .put("responseMimeType", "application/json"))
            val text = post(apiKey, model, body)
            parse(text)
        }

    suspend fun test(apiKey: String, model: String): Boolean = withContext(Dispatchers.IO) {
        val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("role", "user")
            .put("parts", JSONArray().put(JSONObject().put("text", "Say OK")))))
        post(apiKey, model, body).isNotBlank()
    }

    private fun post(apiKey: String, model: String, body: JSONObject): String {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
        val con = url.openConnection() as HttpURLConnection
        try {
            con.requestMethod = "POST"
            con.connectTimeout = 20000
            con.readTimeout = 60000
            con.doOutput = true
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            con.setRequestProperty("x-goog-api-key", apiKey)
            con.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = con.responseCode
            val stream = if (code in 200..299) con.inputStream else con.errorStream
            val resp = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                val msg = try { JSONObject(resp).getJSONObject("error").getString("message") } catch (_: Exception) { resp.take(200) }
                throw GeminiException(when (code) {
                    400 -> "İstek hatası: $msg"
                    401, 403 -> "API anahtarı geçersiz ya da yetkisiz. Profil > Ayarlar'dan kontrol et."
                    404 -> "Model bulunamadı ($model). Ayarlardan model adını değiştir."
                    429 -> "Ücretsiz kota doldu, biraz bekleyip tekrar dene."
                    else -> "Sunucu hatası ($code): $msg"
                })
            }
            val root = JSONObject(resp)
            val cands = root.optJSONArray("candidates") ?: throw GeminiException("Boş cevap geldi")
            val parts = cands.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            return sb.toString()
        } catch (e: GeminiException) {
            throw e
        } catch (e: Exception) {
            throw GeminiException("Bağlantı hatası: ${e.message ?: "internet yok"}")
        } finally {
            con.disconnect()
        }
    }

    private fun parse(raw: String): AiReply {
        val clean = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        return try {
            val o = JSONObject(clean)
            val sug = o.optJSONArray("suggestions")
            val list = mutableListOf<String>()
            if (sug != null) for (i in 0 until sug.length()) list += sug.optString(i)
            AiReply(
                o.optString("reply"), o.optString("reply_tr"), o.optString("correction"),
                o.optString("corrected"), list.filter { it.isNotBlank() }.take(3),
            )
        } catch (_: Exception) {
            AiReply(clean, "", "", "", emptyList())
        }
    }
}
