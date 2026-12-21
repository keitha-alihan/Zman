package com.alihan.zman.data

data class StoryLine(val speaker: String, val en: String, val tr: String)
data class StoryQuestion(val question: String, val options: List<String>, val answer: Int)
data class Story(
    val id: String,
    val title: String,
    val level: String,
    val emoji: String,
    val color: Long,
    val lines: List<StoryLine>,
    val questions: List<StoryQuestion>,
)

object Stories {
    val all = listOf(
        Story(
            "s1", "Kafede Yeni Arkadaş", "A1", "☕", 0xFF4DE8B0,
            listOf(
                StoryLine("Lina", "Hi! Is this seat free?", "Merhaba! Bu koltuk boş mu?"),
                StoryLine("Tom", "Yes, please sit down.", "Evet, lütfen otur."),
                StoryLine("Lina", "Thank you. My name is Lina.", "Teşekkürler. Benim adım Lina."),
                StoryLine("Tom", "Nice to meet you, Lina. I am Tom.", "Tanıştığıma memnun oldum Lina. Ben Tom."),
                StoryLine("Lina", "Do you come here every day?", "Buraya her gün gelir misin?"),
                StoryLine("Tom", "Yes, I love the coffee here.", "Evet, buradaki kahveyi çok seviyorum."),
                StoryLine("Lina", "Me too! But today I want tea.", "Ben de! Ama bugün çay istiyorum."),
                StoryLine("Tom", "Good choice. The tea is great too.", "İyi seçim. Çayı da harika."),
            ),
            listOf(
                StoryQuestion("Lina ilk olarak ne soruyor?", listOf("Koltuk boş mu?", "Saat kaç?", "Kahve ne kadar?"), 0),
                StoryQuestion("Tom buraya ne sıklıkla geliyor?", listOf("Hiç", "Haftada bir", "Her gün"), 2),
                StoryQuestion("Lina bugün ne istiyor?", listOf("Kahve", "Çay", "Su"), 1),
            ),
        ),
        Story(
            "s2", "Pazar Kahvaltısı", "A1", "🥞", 0xFFFFC845,
            listOf(
                StoryLine("Anne", "Good morning! Breakfast is ready.", "Günaydın! Kahvaltı hazır."),
                StoryLine("Can", "Good morning, Mom. I am very hungry.", "Günaydın anne. Çok açım."),
                StoryLine("Anne", "We have eggs, cheese and fresh bread.", "Yumurta, peynir ve taze ekmek var."),
                StoryLine("Can", "Can I have some tea, please?", "Biraz çay alabilir miyim, lütfen?"),
                StoryLine("Anne", "Of course. Where is your sister?", "Tabii ki. Kız kardeşin nerede?"),
                StoryLine("Can", "She is still in bed.", "Hâlâ yatakta."),
                StoryLine("Anne", "Please wake her up. Breakfast is better together.", "Lütfen onu uyandır. Kahvaltı birlikte daha güzel."),
            ),
            listOf(
                StoryQuestion("Can nasıl hissediyor?", listOf("Yorgun", "Aç", "Kızgın"), 1),
                StoryQuestion("Kahvaltıda ne yok?", listOf("Yumurta", "Peynir", "Tavuk"), 2),
                StoryQuestion("Kız kardeş nerede?", listOf("Yatakta", "Mutfakta", "Okulda"), 0),
            ),
        ),
        Story(
            "s3", "Kayıp Bavul", "A2", "🧳", 0xFF45C3FF,
            listOf(
                StoryLine("Emre", "Excuse me, my luggage did not arrive.", "Affedersiniz, bavulum gelmedi."),
                StoryLine("Görevli", "I am sorry. What was your flight number?", "Üzgünüm. Uçuş numaranız neydi?"),
                StoryLine("Emre", "It was TK 1980 from Istanbul.", "İstanbul'dan TK 1980'di."),
                StoryLine("Görevli", "What does your bag look like?", "Çantanız neye benziyor?"),
                StoryLine("Emre", "It is big and blue, with a yellow tag.", "Büyük ve mavi, üzerinde sarı bir etiket var."),
                StoryLine("Görevli", "Please write your hotel address here.", "Lütfen otel adresinizi buraya yazın."),
                StoryLine("Görevli", "We will send it to your hotel tomorrow.", "Yarın otelinize göndereceğiz."),
                StoryLine("Emre", "Thank you so much for your help.", "Yardımınız için çok teşekkürler."),
            ),
            listOf(
                StoryQuestion("Emre nereden geldi?", listOf("Londra", "İstanbul", "İzmir"), 1),
                StoryQuestion("Bavul ne renk?", listOf("Mavi", "Kırmızı", "Siyah"), 0),
                StoryQuestion("Bavul ne zaman gelecek?", listOf("Bugün", "Yarın", "Gelecek hafta"), 1),
            ),
        ),
        Story(
            "s4", "Depoda İlk Gün", "İŞ", "📦", 0xFFFF6B81,
            listOf(
                StoryLine("Selin", "Welcome to the team, Mark! Your shift starts now.", "Ekibe hoş geldin Mark! Vardiyan şimdi başlıyor."),
                StoryLine("Mark", "Thank you. What is my first task?", "Teşekkürler. İlk görevim ne?"),
                StoryLine("Selin", "First, please wear your safety vest.", "Önce lütfen güvenlik yeleğini giy."),
                StoryLine("Selin", "Then scan the pallets near the loading dock.", "Sonra yükleme rampasının yanındaki paletleri okut."),
                StoryLine("Mark", "Where do I put the boxes?", "Kutuları nereye koyayım?"),
                StoryLine("Selin", "On shelf B. The truck leaves at four.", "B rafına. Kamyon saat dörtte çıkıyor."),
                StoryLine("Mark", "Got it. I will finish before four.", "Anladım. Dörtten önce bitireceğim."),
                StoryLine("Selin", "Great! Take a break at twelve.", "Harika! Saat on ikide mola ver."),
            ),
            listOf(
                StoryQuestion("Mark ilk önce ne yapmalı?", listOf("Mola vermeli", "Güvenlik yeleği giymeli", "Kamyonu sürmeli"), 1),
                StoryQuestion("Kutular hangi rafa gidiyor?", listOf("A rafı", "B rafı", "C rafı"), 1),
                StoryQuestion("Kamyon saat kaçta çıkıyor?", listOf("12", "2", "4"), 2),
            ),
        ),
        Story(
            "s5", "Büyük Karar", "B1", "🌍", 0xFF8C7BFF,
            listOf(
                StoryLine("Ayşe", "I have been thinking about my future a lot.", "Son zamanlarda geleceğimi çok düşünüyorum."),
                StoryLine("Deniz", "Really? What are you planning?", "Gerçekten mi? Ne planlıyorsun?"),
                StoryLine("Ayşe", "I am going to study in Canada next year.", "Gelecek yıl Kanada'da okuyacağım."),
                StoryLine("Deniz", "Wow! Have you already applied?", "Vay! Başvurdun mu bile?"),
                StoryLine("Ayşe", "Yes, and I have been saving money for two years.", "Evet, ve iki yıldır para biriktiriyorum."),
                StoryLine("Deniz", "Are you worried about the language?", "Dil konusunda endişeli misin?"),
                StoryLine("Ayşe", "A little, but I practice English every day.", "Biraz, ama her gün İngilizce pratik yapıyorum."),
                StoryLine("Deniz", "I think you will be very successful.", "Bence çok başarılı olacaksın."),
            ),
            listOf(
                StoryQuestion("Ayşe nerede okuyacak?", listOf("Almanya", "Kanada", "İngiltere"), 1),
                StoryQuestion("Ne kadar süredir para biriktiriyor?", listOf("İki yıl", "Altı ay", "Beş yıl"), 0),
                StoryQuestion("Ayşe dil için ne yapıyor?", listOf("Hiçbir şey", "Her gün pratik", "Sadece film izliyor"), 1),
            ),
        ),
    )
}
