package com.alihan.zman.data

data class Word(val id: String, val en: String, val tr: String, val emoji: String)
data class Sentence(val en: String, val tr: String)

data class CourseUnit(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val level: String,
    val emoji: String,
    val color: Long,
    val colorDark: Long,
    val words: List<Word>,
    val sentences: List<Sentence>,
    val track: String = "main",
)

private class UnitBuilder(val id: String) {
    val words = mutableListOf<Word>()
    val sentences = mutableListOf<Sentence>()
    fun w(en: String, tr: String, emoji: String) {
        words += Word("$id:$en", en, tr, emoji)
    }
    fun s(en: String, tr: String) {
        sentences += Sentence(en, tr)
    }
}

private fun unit(
    id: String, number: Int, title: String, subtitle: String, level: String, emoji: String,
    color: Long, colorDark: Long, track: String = "main", block: UnitBuilder.() -> Unit,
): CourseUnit {
    val b = UnitBuilder(id).apply(block)
    return CourseUnit(id, number, title, subtitle, level, emoji, color, colorDark, b.words, b.sentences, track)
}

object Content {

    const val LESSONS_PER_UNIT = 5

    val mainUnits: List<CourseUnit> = listOf(
        unit("u1", 1, "Merhaba!", "Selamlaşma ve tanışma", "A1", "👋", 0xFF4DE8B0, 0xFF1FAF7E) {
            w("hello", "merhaba", "👋"); w("goodbye", "hoşça kal", "🙋")
            w("please", "lütfen", "🙏"); w("thank you", "teşekkür ederim", "💐")
            w("yes", "evet", "✅"); w("no", "hayır", "❌")
            w("name", "isim", "🏷️"); w("friend", "arkadaş", "🤝")
            w("good morning", "günaydın", "🌅"); w("good night", "iyi geceler", "🌙")
            s("Hello, my name is Ali.", "Merhaba, benim adım Ali.")
            s("How are you?", "Nasılsın?")
            s("I am fine, thank you.", "İyiyim, teşekkür ederim.")
            s("Nice to meet you.", "Tanıştığıma memnun oldum.")
            s("What is your name?", "Senin adın ne?")
            s("Good morning, my friend.", "Günaydın, arkadaşım.")
        },
        unit("u2", 2, "Ailem", "Aile üyeleri", "A1", "👨‍👩‍👧", 0xFF8C7BFF, 0xFF5E4FD6) {
            w("mother", "anne", "👩"); w("father", "baba", "👨")
            w("brother", "erkek kardeş", "👦"); w("sister", "kız kardeş", "👧")
            w("baby", "bebek", "👶"); w("family", "aile", "👨‍👩‍👧")
            w("grandmother", "büyükanne", "👵"); w("grandfather", "büyükbaba", "👴")
            w("child", "çocuk", "🧒"); w("son", "oğul", "👱")
            s("This is my mother.", "Bu benim annem.")
            s("I have two brothers.", "İki erkek kardeşim var.")
            s("My father is a teacher.", "Babam bir öğretmen.")
            s("She is my sister.", "O benim kız kardeşim.")
            s("We are a big family.", "Biz büyük bir aileyiz.")
            s("My grandmother lives with us.", "Büyükannem bizimle yaşıyor.")
        },
        unit("u3", 3, "Yiyecek & İçecek", "Kahvaltıdan akşam yemeğine", "A1", "🍎", 0xFFFF6B81, 0xFFD94660) {
            w("water", "su", "💧"); w("bread", "ekmek", "🍞")
            w("apple", "elma", "🍎"); w("coffee", "kahve", "☕")
            w("tea", "çay", "🍵"); w("milk", "süt", "🥛")
            w("egg", "yumurta", "🥚"); w("cheese", "peynir", "🧀")
            w("chicken", "tavuk", "🍗"); w("rice", "pirinç", "🍚")
            s("I drink tea every morning.", "Her sabah çay içerim.")
            s("Can I have some water, please?", "Biraz su alabilir miyim, lütfen?")
            s("I like apples.", "Elmaları severim.")
            s("She does not eat meat.", "O et yemez.")
            s("The bread is fresh.", "Ekmek taze.")
            s("I am hungry.", "Açım.")
        },
        unit("u4", 4, "Sayılar & Zaman", "Saat, gün ve hafta", "A1", "⏰", 0xFFFFC845, 0xFFD89B14) {
            w("one", "bir", "1️⃣"); w("two", "iki", "2️⃣")
            w("three", "üç", "3️⃣"); w("ten", "on", "🔟")
            w("hundred", "yüz", "💯"); w("today", "bugün", "📅")
            w("tomorrow", "yarın", "🌄"); w("yesterday", "dün", "🕰️")
            w("week", "hafta", "🗓️"); w("minute", "dakika", "⏱️")
            s("What time is it?", "Saat kaç?")
            s("It is ten o'clock.", "Saat on.")
            s("I work five days a week.", "Haftada beş gün çalışırım.")
            s("See you tomorrow.", "Yarın görüşürüz.")
            s("Wait one minute, please.", "Bir dakika bekle, lütfen.")
            s("Today is Monday.", "Bugün pazartesi.")
        },
        unit("u5", 5, "Evim", "Ev ve eşyalar", "A1", "🏠", 0xFF45C3FF, 0xFF1C8FCC) {
            w("house", "ev", "🏠"); w("room", "oda", "🛋️")
            w("kitchen", "mutfak", "🍳"); w("bed", "yatak", "🛏️")
            w("chair", "sandalye", "🪑"); w("table", "masa", "🍽️")
            w("window", "pencere", "🪟"); w("door", "kapı", "🚪")
            w("key", "anahtar", "🔑"); w("garden", "bahçe", "🌳")
            s("My house is small but nice.", "Evim küçük ama güzel.")
            s("The kitchen is next to the living room.", "Mutfak oturma odasının yanında.")
            s("Please close the door.", "Lütfen kapıyı kapat.")
            s("Where are my keys?", "Anahtarlarım nerede?")
            s("There is a cat in the garden.", "Bahçede bir kedi var.")
            s("I sleep in this room.", "Bu odada uyurum.")
        },
        unit("u6", 6, "Günlük Rutin", "Geniş zaman", "A2", "🌞", 0xFF4DE8B0, 0xFF1FAF7E) {
            w("wake up", "uyanmak", "⏰"); w("breakfast", "kahvaltı", "🥞")
            w("work", "iş", "💼"); w("shower", "duş", "🚿")
            w("bus", "otobüs", "🚌"); w("lunch", "öğle yemeği", "🥪")
            w("dinner", "akşam yemeği", "🍝"); w("always", "her zaman", "🔁")
            w("usually", "genellikle", "📊"); w("never", "asla", "🚫")
            s("I wake up at seven.", "Yedide uyanırım.")
            s("I usually have breakfast at home.", "Genellikle evde kahvaltı yaparım.")
            s("He goes to work by bus.", "O işe otobüsle gider.")
            s("We have dinner at eight.", "Sekizde akşam yemeği yeriz.")
            s("I never drink coffee at night.", "Gece asla kahve içmem.")
            s("She always takes a shower in the morning.", "O her zaman sabah duş alır.")
        },
        unit("u7", 7, "Şehirde", "Yer ve yol tarifi", "A2", "🏙️", 0xFF8C7BFF, 0xFF5E4FD6) {
            w("street", "sokak", "🛣️"); w("hospital", "hastane", "🏥")
            w("bank", "banka", "🏦"); w("school", "okul", "🏫")
            w("market", "market", "🛒"); w("left", "sol", "⬅️")
            w("right", "sağ", "➡️"); w("near", "yakın", "📍")
            w("far", "uzak", "🗺️"); w("station", "istasyon", "🚉")
            s("Where is the bank?", "Banka nerede?")
            s("Turn left at the corner.", "Köşeden sola dön.")
            s("The station is near here.", "İstasyon buraya yakın.")
            s("Go straight and turn right.", "Düz git ve sağa dön.")
            s("Is the hospital far?", "Hastane uzak mı?")
            s("The school is on this street.", "Okul bu sokakta.")
        },
        unit("u8", 8, "Alışveriş", "Fiyat, beden, ödeme", "A2", "🛍️", 0xFFFF6B81, 0xFFD94660) {
            w("money", "para", "💵"); w("price", "fiyat", "🏷️")
            w("cheap", "ucuz", "🪙"); w("expensive", "pahalı", "💎")
            w("shirt", "gömlek", "👔"); w("shoes", "ayakkabı", "👟")
            w("size", "beden", "📏"); w("buy", "satın almak", "🛍️")
            w("sell", "satmak", "💰"); w("card", "kart", "💳")
            s("How much is this shirt?", "Bu gömlek ne kadar?")
            s("It is too expensive.", "Çok pahalı.")
            s("Do you have a bigger size?", "Daha büyük bedeniniz var mı?")
            s("Can I pay by card?", "Kartla ödeyebilir miyim?")
            s("I want to buy new shoes.", "Yeni ayakkabı almak istiyorum.")
            s("These are very cheap.", "Bunlar çok ucuz.")
        },
        unit("u9", 9, "Geçmiş Zaman", "Dün ne yaptın?", "A2", "📜", 0xFFFFC845, 0xFFD89B14) {
            w("went", "gitti", "🚶"); w("saw", "gördü", "👀")
            w("ate", "yedi", "🍽️"); w("bought", "satın aldı", "🛒")
            w("met", "tanıştı", "🤝"); w("played", "oynadı", "⚽")
            w("watched", "izledi", "📺"); w("visited", "ziyaret etti", "🏛️")
            w("called", "aradı", "📞"); w("last year", "geçen yıl", "📆")
            s("I went to Izmir last summer.", "Geçen yaz İzmir'e gittim.")
            s("We watched a film yesterday.", "Dün bir film izledik.")
            s("She called me last night.", "Dün gece beni aradı.")
            s("Did you eat breakfast?", "Kahvaltı yaptın mı?")
            s("I met my friend at the cafe.", "Arkadaşımla kafede buluştum.")
            s("They visited their grandmother.", "Büyükannelerini ziyaret ettiler.")
        },
        unit("u10", 10, "Seyahat", "Havalimanı ve otel", "B1", "✈️", 0xFF45C3FF, 0xFF1C8FCC) {
            w("airport", "havalimanı", "✈️"); w("ticket", "bilet", "🎫")
            w("passport", "pasaport", "🛂"); w("hotel", "otel", "🏨")
            w("luggage", "bavul", "🧳"); w("flight", "uçuş", "🛫")
            w("beach", "plaj", "🏖️"); w("map", "harita", "🗺️")
            w("holiday", "tatil", "🌴"); w("reservation", "rezervasyon", "📋")
            s("I have a reservation.", "Rezervasyonum var.")
            s("Where is the gate for my flight?", "Uçuşumun kapısı nerede?")
            s("Can I see your passport, please?", "Pasaportunuzu görebilir miyim, lütfen?")
            s("My luggage is lost.", "Bavulum kayboldu.")
            s("We are going on holiday next week.", "Gelecek hafta tatile gidiyoruz.")
            s("How much is a ticket to London?", "Londra'ya bilet ne kadar?")
        },
        unit("u11", 11, "Gelecek Planları", "Will ve going to", "B1", "🚀", 0xFF4DE8B0, 0xFF1FAF7E) {
            w("plan", "plan", "📝"); w("next year", "gelecek yıl", "📆")
            w("soon", "yakında", "⏩"); w("maybe", "belki", "🤔")
            w("dream", "hayal", "💭"); w("learn", "öğrenmek", "📚")
            w("travel", "seyahat etmek", "🌍"); w("save money", "para biriktirmek", "🐷")
            w("future", "gelecek", "🔮"); w("start", "başlamak", "🏁")
            s("I will call you later.", "Seni sonra arayacağım.")
            s("We are going to visit Paris.", "Paris'i ziyaret edeceğiz.")
            s("Maybe it will rain tomorrow.", "Belki yarın yağmur yağacak.")
            s("I am going to learn English this year.", "Bu yıl İngilizce öğreneceğim.")
            s("What are your plans for the weekend?", "Hafta sonu için planların neler?")
            s("She will start a new job soon.", "Yakında yeni bir işe başlayacak.")
        },
        unit("u12", 12, "Duygular & Fikirler", "Fikrini söyle", "B1", "💬", 0xFF8C7BFF, 0xFF5E4FD6) {
            w("happy", "mutlu", "😊"); w("sad", "üzgün", "😢")
            w("tired", "yorgun", "😴"); w("angry", "kızgın", "😠")
            w("excited", "heyecanlı", "🤩"); w("worried", "endişeli", "😟")
            w("think", "düşünmek", "🧠"); w("agree", "katılmak", "👍")
            w("believe", "inanmak", "🙌"); w("already", "çoktan", "✔️")
            s("I think you are right.", "Bence haklısın.")
            s("I have already finished my work.", "İşimi çoktan bitirdim.")
            s("Have you ever been to Germany?", "Hiç Almanya'ya gittin mi?")
            s("I do not agree with you.", "Sana katılmıyorum.")
            s("She is excited about the trip.", "O gezi için heyecanlı.")
            s("I am tired because I worked a lot.", "Yorgunum çünkü çok çalıştım.")
        },
    )

    val businessUnits: List<CourseUnit> = listOf(
        unit("b1", 1, "Depo Temelleri", "Raf, palet, sipariş", "İŞ", "📦", 0xFFFFC845, 0xFFD89B14, "business") {
            w("warehouse", "depo", "🏭"); w("shelf", "raf", "🗄️")
            w("box", "kutu", "📦"); w("pallet", "palet", "🪵")
            w("forklift", "forklift", "🚜"); w("order", "sipariş", "🧾")
            w("stock", "stok", "📊"); w("delivery", "teslimat", "🚚")
            w("truck", "kamyon", "🚛"); w("scanner", "barkod okuyucu", "📟")
            s("Put the boxes on the shelf.", "Kutuları rafa koy.")
            s("The truck is at the loading dock.", "Kamyon yükleme rampasında.")
            s("We are out of stock.", "Stoğumuz kalmadı.")
            s("This order is ready for delivery.", "Bu sipariş teslimata hazır.")
            s("Scan every pallet, please.", "Lütfen her paleti okut.")
            s("The forklift needs fuel.", "Forkliftin yakıta ihtiyacı var.")
        },
        unit("b2", 2, "Ekip Yönetimi", "Vardiya, mola, güvenlik", "İŞ", "👥", 0xFF4DE8B0, 0xFF1FAF7E, "business") {
            w("shift", "vardiya", "🕗"); w("team", "ekip", "👥")
            w("manager", "yönetici", "👔"); w("schedule", "çizelge", "📅")
            w("break", "mola", "☕"); w("overtime", "fazla mesai", "⏰")
            w("safety", "güvenlik", "🦺"); w("task", "görev", "✅")
            w("performance", "performans", "📈"); w("report", "rapor", "📄")
            s("Your shift starts at eight.", "Vardiyan sekizde başlıyor.")
            s("Please wear your safety vest.", "Lütfen güvenlik yeleğini giy.")
            s("Take a fifteen minute break.", "On beş dakika mola ver.")
            s("Great job, team!", "Harika iş, ekip!")
            s("Can you work overtime today?", "Bugün fazla mesai yapabilir misin?")
            s("I will check the performance report.", "Performans raporunu kontrol edeceğim.")
        },
        unit("b3", 3, "Toplantı & E-posta", "Ofis İngilizcesi", "İŞ", "📧", 0xFF8C7BFF, 0xFF5E4FD6, "business") {
            w("meeting", "toplantı", "🗓️"); w("email", "e-posta", "📧")
            w("deadline", "son tarih", "⏳"); w("problem", "sorun", "⚠️")
            w("solution", "çözüm", "💡"); w("update", "güncelleme", "🔄")
            w("attach", "eklemek", "📎"); w("urgent", "acil", "🚨")
            w("confirm", "onaylamak", "✔️"); w("question", "soru", "❓")
            s("The meeting is at ten tomorrow.", "Toplantı yarın saat onda.")
            s("Please see the attached file.", "Lütfen ekteki dosyaya bakın.")
            s("This is urgent.", "Bu acil.")
            s("Can you confirm the delivery date?", "Teslimat tarihini onaylayabilir misin?")
            s("We found a solution to the problem.", "Soruna bir çözüm bulduk.")
            s("Let me know if you have any questions.", "Herhangi bir sorunuz varsa bana bildirin.")
        },
    )

    val allUnits: List<CourseUnit> = mainUnits + businessUnits

    val allWords: Map<String, Word> = allUnits.flatMap { it.words }.associateBy { it.id }

    fun unitById(id: String): CourseUnit? = allUnits.firstOrNull { it.id == id }
}
