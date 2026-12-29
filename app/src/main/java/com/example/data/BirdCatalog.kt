package com.example.data

import androidx.compose.ui.graphics.Color
import kotlin.math.PI

enum class BirdGroup(val label: String, val accent: Color) {
    ALL("همه", Color(0xFF9AD9C8)),
    SONGBIRD("آوازخوان", Color(0xFF8CC69B)),
    FOREST("جنگلی", Color(0xFF6ED3CF)),
    GARDEN("باغی", Color(0xFFE6B873)),
    WATER_NIGHT("آبی و شبانه", Color(0xFF8A9CE8)),
    EXOTIC_PET("طوطی و خانگی", Color(0xFFD99CB5))
}

enum class BirdArchetype {
    TRILL,           // Rapid melodious vibrato trill (nightingale, canary)
    WARBLE,          // Flowing rising-falling warble (blackbird, robin, thrush)
    WHISTLE_DESCEND, // Pure smooth descending whistle (oriole, cuckoo, curlew)
    COO,             // Warm soft rounded cooing (dove, pigeon)
    FLUTE_SONG,      // Rich lyrical multi-note flute melody (lark, wren)
    CHIRP_PHRASE,    // Crisp happy rhythmic chirps (sparrow, finch)
    RAPID_TWITTER,   // Light airy social twittering (swallow, swift)
    OWL_HOOT,        // Deep mellow resonant night hoot (owl)
    WOODPECKER_TAP,  // Organic resonant wood drumming (woodpecker)
    WATERFOWL_CALL,  // Soft breezy lake/marsh vocalization (swan, duck, heron)
    DUET_MELODY,     // Two-tone call & response phrase (starling, myna, hoopoe)
    MIMIC_VARIED     // Playful varied parrot/songbird motifs (budgie, cockatiel, mockingbird)
}

data class BirdProfile(
    val id: String,
    val index: Int,
    val name: String,
    val subtitle: String,
    val group: BirdGroup,
    val archetype: BirdArchetype,
    val baseFreqHz: Float,
    val freqSpanHz: Float,
    val syllableMin: Int,
    val syllableMax: Int,
    val syllableDurMs: Float,
    val vibratoHz: Float,
    val vibratoDepth: Float,
    val breathiness: Float,
    val harmonicMix: Float,
    val pauseMinSec: Float,
    val pauseMaxSec: Float,
    val loudness: Float
)

/**
 * Curated catalog of 100 uniquely named melodious birds in Persian,
 * each with individualized acoustic syrinx synthesis DNA so no two birds sound identical.
 */
object BirdCatalog {

    private data class SeedBird(
        val name: String,
        val subtitle: String,
        val group: BirdGroup,
        val archetype: BirdArchetype,
        val baseFreq: Float,
        val span: Float
    )

    private val rawBirds: List<SeedBird> = listOf(
        // 1..22: Songbirds (آوازخوان)
        SeedBird("بلبل هزاردستان", "چهچه شبانه و دلنشین", BirdGroup.SONGBIRD, BirdArchetype.TRILL, 1750f, 1650f),
        SeedBird("قناری طلایی", "آواز شفاف و پیوسته", BirdGroup.SONGBIRD, BirdArchetype.TRILL, 2550f, 1950f),
        SeedBird("سهره جنگلی", "تحریرهای ریز و شاداب", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 2400f, 1500f),
        SeedBird("چکاوک آسمانی", "نغمه اوج‌گیرنده سحر", BirdGroup.SONGBIRD, BirdArchetype.FLUTE_SONG, 2650f, 1800f),
        SeedBird("توکای سیاه", "آواز مخملی غروب", BirdGroup.SONGBIRD, BirdArchetype.FLUTE_SONG, 1450f, 1150f),
        SeedBird("سینه سرخ", "ملودی لطیف بهاری", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 2200f, 1450f),
        SeedBird("سهره طلایی", "چهچه روشن و سبک", BirdGroup.SONGBIRD, BirdArchetype.TRILL, 2800f, 1700f),
        SeedBird("طرقه دشت", "آواز طولانی در آسمان", BirdGroup.SONGBIRD, BirdArchetype.FLUTE_SONG, 2500f, 1850f),
        SeedBird("بلبل خرما", "آوای گرم باغ‌های جنوب", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 1850f, 1300f),
        SeedBird("سار اروپایی", "ترکیب نت‌های شاد", BirdGroup.SONGBIRD, BirdArchetype.DUET_MELODY, 1900f, 1600f),
        SeedBird("چک‌چک بیابانی", "نوای زلال دشت", BirdGroup.SONGBIRD, BirdArchetype.CHIRP_PHRASE, 2150f, 1200f),
        SeedBird("زردپرک طلایی", "آواز کوتاه و آرام", BirdGroup.SONGBIRD, BirdArchetype.WHISTLE_DESCEND, 2600f, 1100f),
        SeedBird("توکای گلوسیاه", "تحریر آرام درختزار", BirdGroup.SONGBIRD, BirdArchetype.FLUTE_SONG, 1620f, 1250f),
        SeedBird("سهره گلوآتشی", "چهچه ظریف کوهستان", BirdGroup.SONGBIRD, BirdArchetype.TRILL, 2900f, 1600f),
        SeedBird("بلبل کوهی", "طنین شفاف دره‌ها", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 1720f, 1500f),
        SeedBird("آوازخوان نیزار", "زمزمه لطیف در نی‌زار", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 2100f, 1350f),
        SeedBird("سسک سیاهسر", "ملودی نی‌مانند باغ", BirdGroup.SONGBIRD, BirdArchetype.FLUTE_SONG, 2280f, 1480f),
        SeedBird("سهره سبز", "سوت کشدار بهاری", BirdGroup.SONGBIRD, BirdArchetype.TRILL, 2320f, 1400f),
        SeedBird("مرغ مقلد", "تغییر مدام ملودی‌ها", BirdGroup.SONGBIRD, BirdArchetype.MIMIC_VARIED, 1950f, 1850f),
        SeedBird("آبی‌سینه خزری", "تحریر مخملی شمال", BirdGroup.SONGBIRD, BirdArchetype.WARBLE, 2350f, 1600f),
        SeedBird("چکاوک شاخ‌دار", "آوای نرم صبحگاهی", BirdGroup.SONGBIRD, BirdArchetype.CHIRP_PHRASE, 2480f, 1250f),
        SeedBird("بلبل زردچانه", "نغمه شاداب صبح", BirdGroup.SONGBIRD, BirdArchetype.DUET_MELODY, 1980f, 1380f),

        // 23..44: Forest Birds (جنگلی)
        SeedBird("هدهد شانه‌به‌سر", "آوای سه ضرب نرم جنگل", BirdGroup.FOREST, BirdArchetype.COO, 580f, 180f),
        SeedBird("فاخته کوکو", "ندای آرام دو نت در بیشه", BirdGroup.FOREST, BirdArchetype.WHISTLE_DESCEND, 690f, 190f),
        SeedBird("دارکوب خال‌دار", "ضربات موزون روی تنه درخت", BirdGroup.FOREST, BirdArchetype.WOODPECKER_TAP, 320f, 140f),
        SeedBird("دارکوب سبز", "خنده آرام در میان کاج‌ها", BirdGroup.FOREST, BirdArchetype.WHISTLE_DESCEND, 1520f, 650f),
        SeedBird("دارکوب سیاه", "کوبش عمیق درخت کهنسال", BirdGroup.FOREST, BirdArchetype.WOODPECKER_TAP, 240f, 110f),
        SeedBird("سسک درختی", "نوای نرم سایه‌سار برگ‌ها", BirdGroup.FOREST, BirdArchetype.WARBLE, 2750f, 1300f),
        SeedBird("پری‌شاهرخ", "سوت طلایی لابه‌لای شاخه‌ها", BirdGroup.FOREST, BirdArchetype.FLUTE_SONG, 1680f, 920f),
        SeedBird("کمرکولی جنگلی", "سوت شفاف از تنه درختان", BirdGroup.FOREST, BirdArchetype.WHISTLE_DESCEND, 2380f, 980f),
        SeedBird("چرخ‌ریسک آبی", "زنگوله ریز شاخسارها", BirdGroup.FOREST, BirdArchetype.TRILL, 3150f, 1350f),
        SeedBird("چرخ‌ریسک بزرگ", "آوای تکراری اما زنده", BirdGroup.FOREST, BirdArchetype.DUET_MELODY, 2450f, 950f),
        SeedBird("سسکی کوچک", "نجوای سبک برگ‌ریز", BirdGroup.FOREST, BirdArchetype.CHIRP_PHRASE, 2950f, 1150f),
        SeedBird("کبوتر جنگلی", "بق‌بق آرام و گرم جنگل", BirdGroup.FOREST, BirdArchetype.COO, 480f, 145f),
        SeedBird("بلدرچین بیشه", "آوای گرم چمن‌زار", BirdGroup.FOREST, BirdArchetype.DUET_MELODY, 1780f, 620f),
        SeedBird("توکای سرخ‌بال", "نجوای لطیف مه صبح", BirdGroup.FOREST, BirdArchetype.FLUTE_SONG, 1540f, 1080f),
        SeedBird("زنبورخوار زمردی", "جیرجیر نرم و مواج", BirdGroup.FOREST, BirdArchetype.RAPID_TWITTER, 2240f, 890f),
        SeedBird("کلاغک کوهی", "ندای دوردست صخره‌ها", BirdGroup.FOREST, BirdArchetype.WATERFOWL_CALL, 1120f, 450f),
        SeedBird("سنگ‌چشم جنگلی", "چهچه ظریف بوته‌زار", BirdGroup.FOREST, BirdArchetype.WARBLE, 2080f, 1150f),
        SeedBird("سبزقبا لاجوردی", "آوای تابستانی باغ‌جنگل", BirdGroup.FOREST, BirdArchetype.DUET_MELODY, 1360f, 580f),
        SeedBird("توکای خالدار", "نغمه بارانی اعماق جنگل", BirdGroup.FOREST, BirdArchetype.FLUTE_SONG, 1600f, 1380f),
        SeedBird("چوب‌خیزک", "سوت بسیار نازک پوست درخت", BirdGroup.FOREST, BirdArchetype.WHISTLE_DESCEND, 3450f, 900f),
        SeedBird("شاه‌پر جنگلی", "آوای سبک و شفاف برگ", BirdGroup.FOREST, BirdArchetype.TRILL, 3050f, 1250f),
        SeedBird("گنجشک جنگلی", "جیک‌جیک آرام در بیشه", BirdGroup.FOREST, BirdArchetype.CHIRP_PHRASE, 2600f, 1050f),

        // 45..64: Garden Birds (باغی)
        SeedBird("گنجشک خانگی", "جیک‌جیک صمیمی حیاط", BirdGroup.GARDEN, BirdArchetype.CHIRP_PHRASE, 2700f, 1100f),
        SeedBird("قمری یاکریم", "آوای آرام و خاطره‌انگیز", BirdGroup.GARDEN, BirdArchetype.COO, 540f, 165f),
        SeedBird("کبوتر چاهی", "بق‌بق لطیف لب بام", BirdGroup.GARDEN, BirdArchetype.COO, 430f, 130f),
        SeedBird("پرستوی باغی", "چهچه پرانرژی پرواز", BirdGroup.GARDEN, BirdArchetype.RAPID_TWITTER, 2850f, 1450f),
        SeedBird("چلچله دم‌دراز", "جیرجیر نرم آسمان غروب", BirdGroup.GARDEN, BirdArchetype.RAPID_TWITTER, 2980f, 1200f),
        SeedBird("مرغ مینا", "نوای زنده و متنوع باغ", BirdGroup.GARDEN, BirdArchetype.MIMIC_VARIED, 1480f, 1280f),
        SeedBird("دم‌جنبانک سفید", "آوای شاداب کنار حوض", BirdGroup.GARDEN, BirdArchetype.CHIRP_PHRASE, 2620f, 980f),
        SeedBird("دم‌سرخ باغی", "نغمه کوتاه روی دیوار سنگی", BirdGroup.GARDEN, BirdArchetype.WARBLE, 2320f, 1200f),
        SeedBird("کبوتر الماسی", "صدای نرم و کوتاه", BirdGroup.GARDEN, BirdArchetype.COO, 620f, 190f),
        SeedBird("فنچ گورخری", "جیک‌جیک ریز و مهربان", BirdGroup.GARDEN, BirdArchetype.CHIRP_PHRASE, 2420f, 920f),
        SeedBird("فنچ بنگالی", "زمزمه لطیف و شاد", BirdGroup.GARDEN, BirdArchetype.RAPID_TWITTER, 2780f, 1020f),
        SeedBird("فنچ توت‌فرنگی", "آواز کوتاه و شیرین", BirdGroup.GARDEN, BirdArchetype.FLUTE_SONG, 3100f, 1350f),
        SeedBird("بلبل سارنگ", "چهچه خوش‌آهنگ ایوان", BirdGroup.GARDEN, BirdArchetype.WARBLE, 1920f, 1420f),
        SeedBird("گنجشک طلایی", "جیک‌جیک آفتابی صبح", BirdGroup.GARDEN, BirdArchetype.CHIRP_PHRASE, 2550f, 1180f),
        SeedBird("چرخ‌ریسک سرسیاه", "نوای ریز میان شکوفه‌ها", BirdGroup.GARDEN, BirdArchetype.TRILL, 2920f, 1280f),
        SeedBird("مرغ مگس‌خوار", "سوت کریستالی بسیار لطیف", BirdGroup.GARDEN, BirdArchetype.WHISTLE_DESCEND, 3550f, 1150f),
        SeedBird("سنگ‌تورک باغ", "سوت دلنشین درخت توت", BirdGroup.GARDEN, BirdArchetype.FLUTE_SONG, 1820f, 1180f),
        SeedBird("زاغی خوش‌صدا", "آوای کنجکاو و کوتاه باغ", BirdGroup.GARDEN, BirdArchetype.DUET_MELODY, 1280f, 540f),
        SeedBird("سهره کوکبی", "چهچه ریز و لطیف", BirdGroup.GARDEN, BirdArchetype.TRILL, 2680f, 1520f),
        SeedBird("قمری خندان", "بق‌بق خنده‌دار و گرم", BirdGroup.GARDEN, BirdArchetype.COO, 595f, 210f),

        // 65..82: Water & Night Birds (آبی و شبانه)
        SeedBird("جغد انبار", "ندای نرم و دوردست شب", BirdGroup.WATER_NIGHT, BirdArchetype.OWL_HOOT, 340f, 95f),
        SeedBird("جغد گوش‌دراز", "هو‌هو عمیق جنگل تاریک", BirdGroup.WATER_NIGHT, BirdArchetype.OWL_HOOT, 290f, 80f),
        SeedBird("جغد کوچک", "آوای مرموز مهتاب", BirdGroup.WATER_NIGHT, BirdArchetype.OWL_HOOT, 460f, 140f),
        SeedBird("مرغ حق", "ندای منظم و آرام شبستان", BirdGroup.WATER_NIGHT, BirdArchetype.OWL_HOOT, 520f, 120f),
        SeedBird("شبگرد اروپایی", "تحریر گرم شب‌های تابستان", BirdGroup.WATER_NIGHT, BirdArchetype.TRILL, 1180f, 480f),
        SeedBird("قوی سفید", "نوای نرم روی آب آرام", BirdGroup.WATER_NIGHT, BirdArchetype.WATERFOWL_CALL, 640f, 280f),
        SeedBird("مرغابی وحشی", "آوای آرام کنار تالاب", BirdGroup.WATER_NIGHT, BirdArchetype.WATERFOWL_CALL, 760f, 340f),
        SeedBird("حواصیل خاکستری", "ندای دوردست ساحل رود", BirdGroup.WATER_NIGHT, BirdArchetype.WATERFOWL_CALL, 560f, 260f),
        SeedBird("مرغ ماهی‌خوار", "سوت تیز و کوتاه روی رود", BirdGroup.WATER_NIGHT, BirdArchetype.WHISTLE_DESCEND, 2980f, 920f),
        SeedBird("لک‌لک سفید", "آوای ملایم دشت و برکه", BirdGroup.WATER_NIGHT, BirdArchetype.WOODPECKER_TAP, 440f, 180f),
        SeedBird("کاکایی ساحلی", "آوای دوردست ساحل دریا", BirdGroup.WATER_NIGHT, BirdArchetype.WHISTLE_DESCEND, 1880f, 760f),
        SeedBird("سلیم طوقی", "سوت شفاف کنار جویبار", BirdGroup.WATER_NIGHT, BirdArchetype.FLUTE_SONG, 2340f, 920f),
        SeedBird("آبچلیک دودی", "نغمه باریک بر فراز برکه", BirdGroup.WATER_NIGHT, BirdArchetype.WHISTLE_DESCEND, 2580f, 880f),
        SeedBird("غواص شمالی", "نوای جادویی دریاچه مه", BirdGroup.WATER_NIGHT, BirdArchetype.FLUTE_SONG, 980f, 640f),
        SeedBird("درنای خاکستری", "طنین باشکوه آسمان شب", BirdGroup.WATER_NIGHT, BirdArchetype.WATERFOWL_CALL, 820f, 420f),
        SeedBird("باکلان دریایی", "آوای ملایم خلیج", BirdGroup.WATER_NIGHT, BirdArchetype.WATERFOWL_CALL, 490f, 210f),
        SeedBird("آب‌دزدک ساحلی", "جیک‌جیک لطیف لب آب", BirdGroup.WATER_NIGHT, BirdArchetype.CHIRP_PHRASE, 2220f, 980f),
        SeedBird("جغد برفی", "ندای عمیق سکوت زمستان", BirdGroup.WATER_NIGHT, BirdArchetype.OWL_HOOT, 310f, 75f),

        // 83..100: Exotic & Pet Birds (طوطی و خانگی)
        SeedBird("طوطی کوتوله", "چهچه شاد و بازیگوش", BirdGroup.EXOTIC_PET, BirdArchetype.MIMIC_VARIED, 2320f, 1280f),
        SeedBird("مرغ عشق آبی", "جیرجیر صمیمی و شیرین", BirdGroup.EXOTIC_PET, BirdArchetype.RAPID_TWITTER, 2650f, 1450f),
        SeedBird("عروس هلندی", "سوت ملودیک و مهربان", BirdGroup.EXOTIC_PET, BirdArchetype.FLUTE_SONG, 2120f, 1380f),
        SeedBird("طوطی برزیلی", "آوای نرم و پرانرژی", BirdGroup.EXOTIC_PET, BirdArchetype.CHIRP_PHRASE, 2480f, 1200f),
        SeedBird("کاسکو خاکستری", "سوت‌های آرام و متنوع", BirdGroup.EXOTIC_PET, BirdArchetype.MIMIC_VARIED, 1380f, 1220f),
        SeedBird("طوطی ملنگو", "سوت بلند و شفاف", BirdGroup.EXOTIC_PET, BirdArchetype.WHISTLE_DESCEND, 2220f, 1180f),
        SeedBird("طوطی خورشیدی", "چهچه گرم استوایی", BirdGroup.EXOTIC_PET, BirdArchetype.DUET_MELODY, 1980f, 1150f),
        SeedBird("طوطی آمازون", "نغمه بازیگوش جنگل گرم", BirdGroup.EXOTIC_PET, BirdArchetype.MIMIC_VARIED, 1650f, 1120f),
        SeedBird("طوطی کاکادو", "آوای نرم و کشدار", BirdGroup.EXOTIC_PET, BirdArchetype.WARBLE, 1520f, 1080f),
        SeedBird("طوطی سنگال", "سوت‌های ظریف و آرام", BirdGroup.EXOTIC_PET, BirdArchetype.FLUTE_SONG, 2060f, 1050f),
        SeedBird("طوطی کانور", "جیرجیر گرم و دوستانه", BirdGroup.EXOTIC_PET, BirdArchetype.CHIRP_PHRASE, 2340f, 1100f),
        SeedBird("طوطی لوری", "نغمه رقصان و رنگارنگ", BirdGroup.EXOTIC_PET, BirdArchetype.TRILL, 2520f, 1450f),
        SeedBird("مرغ عشق زرد", "زمزمه لطیف در قفس آفتابی", BirdGroup.EXOTIC_PET, BirdArchetype.RAPID_TWITTER, 2780f, 1350f),
        SeedBird("طوطی شاهین‌سر", "سوت کوتاه و آرام", BirdGroup.EXOTIC_PET, BirdArchetype.WHISTLE_DESCEND, 1940f, 940f),
        SeedBird("مرغ بهشتی", "آوای اسرارآمیز جنگل بارانی", BirdGroup.EXOTIC_PET, BirdArchetype.FLUTE_SONG, 1640f, 1420f),
        SeedBird("توکان رنگین", "ضربه و نغمه ملایم گرمسیری", BirdGroup.EXOTIC_PET, BirdArchetype.DUET_MELODY, 980f, 480f),
        SeedBird("قناری سرخ", "آواز پرطنین و شفاف", BirdGroup.EXOTIC_PET, BirdArchetype.TRILL, 2620f, 1850f),
        SeedBird("کبوتر سفید خانگی", "بق‌بق آرامش‌بخش عصر", BirdGroup.EXOTIC_PET, BirdArchetype.COO, 465f, 155f)
    )

    val allBirds: List<BirdProfile> = rawBirds.mapIndexed { idx, seed ->
        // Deterministic unique micro-variations per bird so every bird sounds distinct
        val h1 = ((idx * 37 + 13) % 100) / 100f
        val h2 = ((idx * 53 + 29) % 100) / 100f
        val h3 = ((idx * 71 + 7) % 100) / 100f
        val (sylMin, sylMax, sylDur, pauseMin, pauseMax) = when (seed.archetype) {
            BirdArchetype.TRILL -> Quint(4, 9, 55f + h1 * 45f, 2.2f + h2 * 3.0f, 6.0f + h3 * 5.5f)
            BirdArchetype.WARBLE -> Quint(3, 6, 110f + h1 * 80f, 2.5f + h2 * 3.5f, 7.5f + h3 * 5.0f)
            BirdArchetype.WHISTLE_DESCEND -> Quint(1, 3, 210f + h1 * 140f, 3.8f + h2 * 4.0f, 9.5f + h3 * 6.5f)
            BirdArchetype.COO -> Quint(2, 4, 240f + h1 * 110f, 3.5f + h2 * 4.2f, 9.0f + h3 * 6.0f)
            BirdArchetype.FLUTE_SONG -> Quint(3, 7, 150f + h1 * 90f, 2.8f + h2 * 3.2f, 7.2f + h3 * 5.8f)
            BirdArchetype.CHIRP_PHRASE -> Quint(2, 5, 72f + h1 * 42f, 1.8f + h2 * 2.8f, 5.5f + h3 * 4.5f)
            BirdArchetype.RAPID_TWITTER -> Quint(5, 10, 48f + h1 * 32f, 2.0f + h2 * 2.6f, 5.8f + h3 * 4.2f)
            BirdArchetype.OWL_HOOT -> Quint(2, 3, 390f + h1 * 160f, 5.5f + h2 * 5.0f, 14.0f + h3 * 9.0f)
            BirdArchetype.WOODPECKER_TAP -> Quint(4, 9, 58f + h1 * 28f, 4.5f + h2 * 4.5f, 12.0f + h3 * 8.0f)
            BirdArchetype.WATERFOWL_CALL -> Quint(1, 3, 260f + h1 * 140f, 4.5f + h2 * 4.5f, 11.0f + h3 * 7.5f)
            BirdArchetype.DUET_MELODY -> Quint(2, 4, 155f + h1 * 75f, 2.8f + h2 * 3.4f, 7.8f + h3 * 5.2f)
            BirdArchetype.MIMIC_VARIED -> Quint(3, 7, 105f + h1 * 85f, 2.4f + h2 * 3.2f, 7.0f + h3 * 5.0f)
        }
        val breathiness = when (seed.archetype) {
            BirdArchetype.OWL_HOOT, BirdArchetype.COO -> 0.24f + h2 * 0.14f
            BirdArchetype.WATERFOWL_CALL -> 0.28f + h1 * 0.14f
            BirdArchetype.WOODPECKER_TAP -> 0.45f
            else -> 0.08f + h3 * 0.12f
        }
        val harmonicMix = when (seed.archetype) {
            BirdArchetype.OWL_HOOT, BirdArchetype.WHISTLE_DESCEND -> 0.12f + h1 * 0.10f
            BirdArchetype.COO -> 0.18f + h2 * 0.12f
            BirdArchetype.WATERFOWL_CALL -> 0.34f + h3 * 0.14f
            else -> 0.20f + h1 * 0.18f
        }
        BirdProfile(
            id = "bird_${idx + 1}",
            index = idx + 1,
            name = seed.name,
            subtitle = seed.subtitle,
            group = seed.group,
            archetype = seed.archetype,
            baseFreqHz = seed.baseFreq,
            freqSpanHz = seed.span,
            syllableMin = sylMin,
            syllableMax = sylMax,
            syllableDurMs = sylDur,
            vibratoHz = 4.5f + h2 * 7.5f,
            vibratoDepth = if (seed.archetype == BirdArchetype.TRILL) 0.045f + h1 * 0.035f else 0.012f + h3 * 0.02f,
            breathiness = breathiness,
            harmonicMix = harmonicMix,
            pauseMinSec = pauseMin,
            pauseMaxSec = pauseMax,
            loudness = 0.70f + h3 * 0.25f
        )
    }

    val byId: Map<String, BirdProfile> = allBirds.associateBy { it.id }

    val defaultWoodlandChorus: Set<String> = setOf(
        "bird_1", "bird_2", "bird_4", "bird_5", "bird_6", "bird_23", "bird_24", "bird_45"
    )

    private data class Quint(
        val a: Int, val b: Int, val c: Float, val d: Float, val e: Float
    )
}
