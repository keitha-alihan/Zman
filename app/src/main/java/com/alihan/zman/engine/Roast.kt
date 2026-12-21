package com.alihan.zman.engine

/**
 * Zumi'nin ağzı bozuk replikleri.
 * level: 0 = hafif, 1 = orta, 2 = sert. Üst seviye alt seviyelerin repliklerini de kullanır.
 */
object Roast {
    var level = 2
    var voice = true
    var greeted = false

    enum class Ev { CORRECT, WRONG, COMBO, PERFECT, DONE, QUIT, SKIP, PLAN_TODO, PLAN_DONE, GAME_OVER, RECORD, CHAT_INTRO, REVIEW_TODO, IDLE }

    private val lines: Map<Ev, List<List<String>>> = mapOf(
        Ev.CORRECT to listOf(
            listOf("Oha, bildin! Şaşırdım valla.", "Fena değil lan.", "Bak sen, kafa çalışıyor.", "Kör tavuk buldu bir tane.", "Tamam tamam, havalara girme.", "Hah şöyle, adam ol biraz."),
            listOf("Hayret, beynin açılmış bugün.", "Doğru! Kimden kopya çektin ulan?", "Lan bu sefer bildin, aferin ulan.", "İşte böyle, öküz gibi bakma artık.", "Vay be, oğlum sen gizli dâhi misin?"),
            listOf("Amk bildin! Kim yaptı bu soruyu senin yerine?", "Siktir, doğru! Şoktayım.", "Oha lan, sen İngilizce mi biliyordun amk?", "Doğru amk, şimdi devam et şımarma.", "Vay anasını, beyin hücresi kıpırdadı.", "Lan doğru amk, bir an gurur duydum, geçti."),
        ),
        Ev.WRONG to listOf(
            listOf("Lan oğlum ne yaptın?", "Yuh be! Bu kadar da olmaz.", "Salak mısın? Şaka şaka… ama cidden?", "Tamamen saçmaladın.", "Ah be, bir dahakine adam ol."),
            listOf("Hay ben böyle işin… Yanlış!", "Kafayı yedirtme bana, doğru cevap şu:", "Bunu benim kaplumbağam bile bilir.", "Ulan sabahtan beri bunu çalışıyoruz!", "Yanlış! Beynini şarja mı taktın?"),
            listOf("Amk yanlış! Ne yapıyorsun sen?", "Siktir git, bu ne cevap?", "Hassiktir, yine mi yanlış?", "Bu cevabı verirken beynini evde mi unuttun amk?", "Siktirtme şimdi beni, doğru cevap aşağıda.", "Amına koyayım, bunu bebek bile bilir."),
        ),
        Ev.COMBO to listOf(
            listOf("Üst üste bildin! Kim bu canavar?", "Seri yapıyorsun lan!"),
            listOf("Durdurun bu adamı! Seri devam!", "Ulan alev aldın resmen!"),
            listOf("Amk seri yapıyor, kimse tutamıyor bunu!", "Siktir, makine gibisin bugün!"),
        ),
        Ev.PERFECT to listOf(
            listOf("Hatasız! Bu sen misin gerçekten?"),
            listOf("Sıfır hata! Ulan seni hafife almışım."),
            listOf("Hatasız amk! Kimsin sen, gerçek öğrencimi ne yaptın?"),
        ),
        Ev.DONE to listOf(
            listOf("Bitti! Gördün mü, ölmedin.", "Ders tamam. Şimdi bir çay iç, hak ettin."),
            listOf("Ders bitti. Az kalsın gurur duyacaktım.", "Tamam lan, bugünlük idare eder."),
            listOf("Bitti amk! Bak yapabiliyorsun işte, niye ağlıyordun?", "Ders bitti, şimdi siktir git bir sonrakine."),
        ),
        Ev.QUIT to listOf(
            listOf("Kaçıyor musun? Ayıp ayıp.", "Yarıda bırakmak sana yakışmaz."),
            listOf("Hah, korkak tavuk kaçıyor!", "Ulan daha yeni başladık, nereye?"),
            listOf("Siktir olup gidiyor musun yani? Ayıp ulan.", "Kaç bakalım amk, İngilizce seni bekler."),
        ),
        Ev.SKIP to listOf(
            listOf("Konuşmaya utanıyorsun ha? Sonra yakalarım seni."),
            listOf("Sesin mi kısıldı? Kaçamazsın ulan, sonra konuşacaksın."),
            listOf("Ağzını açmaya korkuyorsun amk, sonra hesaplaşacağız."),
        ),
        Ev.PLAN_TODO to listOf(
            listOf("Hadi lan, bugünkü planı yap.", "Plan orada duruyor, sen burada duruyorsun."),
            listOf("Bugün hâlâ bir şey yapmadın, utanmıyor musun?", "Ulan telefonu açtın, bari bir ders yap."),
            listOf("Hâlâ ders yapmadın amk, telefona bakıp duruyorsun!", "Kalk lan, şu planı bitir, siktirme belanı."),
        ),
        Ev.PLAN_DONE to listOf(
            listOf("Bugünkü işi bitirdin. Aferin sana."),
            listOf("Plan tamam! Şimdi git dinlen, hak ettin ulan."),
            listOf("Planı bitirdin amk, şimdi defol git dinlen."),
        ),
        Ev.GAME_OVER to listOf(
            listOf("Öldün! Bir daha dene.", "Oyun bitti, rezil oldun biraz."),
            listOf("Öldün lan! Bu skorla kimseye gösterme.", "Bitti ulan, tekrar gel."),
            listOf("Öldün amk! Bu skor rezalet.", "Siktir, bu kadar mı? Bir daha dene."),
        ),
        Ev.RECORD to listOf(
            listOf("Yeni rekor! Helal olsun."),
            listOf("Rekor kırdın ulan! Ekran görüntüsü al."),
            listOf("Rekor kırdın amk! Herkese at bunu."),
        ),
        Ev.CHAT_INTRO to listOf(
            listOf("Hadi konuşalım, utanma."),
            listOf("Gel bakalım, İngilizceni dinleyeyim ulan."),
            listOf("Hadi aç ağzını amk, İngilizce konuşacağız."),
        ),
        Ev.REVIEW_TODO to listOf(
            listOf("Kelimeleri unutuyorsun, tekrar et."),
            listOf("Ulan kelimeler uçup gidiyor, tekrar et şunları!"),
            listOf("Kelimeler beyninden siktirip gidiyor amk, tekrar et!"),
        ),
        Ev.IDLE to listOf(
            listOf("Ne bakıyorsun? Başla!"),
            listOf("Bekleme yapma ulan, başla."),
            listOf("Ne bakıyon amk, başla!"),
        ),
    )

    fun line(ev: Ev): String {
        val tiers = lines[ev] ?: return ""
        val pool = tiers.take(level.coerceIn(0, 2) + 1).let { t ->
            // ağırlık üst seviyede: son seviyenin replikleri iki kat şans
            t.flatten() + t.last()
        }
        return pool.random()
    }

    /** Söyler ve döndürür */
    fun say(ev: Ev): String {
        val l = line(ev)
        if (voice) Voice.speakTr(l)
        return l
    }

    /** Gemini sohbetinde kullanılacak kişilik tarifi */
    fun chatPersona(): String = when (level) {
        0 -> "You are grumpy and sarcastic but kind underneath. Tease the learner lightly (Turkish words like 'lan', 'oğlum', 'yuh be' in the Turkish fields)."
        1 -> "You are a grumpy, sarcastic, rude but funny coach who roasts the learner's mistakes. In the Turkish fields use Turkish slang like 'ulan', 'hay ben böyle işin', 'kafayı yedirtme'. In English use casual slang like 'dude', 'damn', 'seriously?'."
        else -> "You are an extremely foul-mouthed, aggressive, but hilarious and secretly caring coach who roasts the learner nonstop like a Turkish street friend. In the Turkish fields swear freely with Turkish profanity like 'amk', 'siktir', 'hassiktir', 'lan', 'ulan'. In English use crude casual slang like 'damn', 'hell', 'wtf', 'bro'. Roast only their English and laziness — never insult family, ethnicity, religion or appearance."
    }
}
