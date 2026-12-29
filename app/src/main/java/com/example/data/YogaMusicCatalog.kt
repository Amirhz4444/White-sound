package com.example.data

import androidx.compose.ui.graphics.Color

enum class YogaMood(val label: String, val accent: Color) {
    ALL("همه", Color(0xFFB5A4E3)),
    MEDITATION("مراقبه و ذن", Color(0xFF9AD9C8)),
    BREATHWORK("تنفس و آرامش", Color(0xFF6ED3CF)),
    HATHA("کشش و هاتا", Color(0xFFE6B873)),
    SHAVASANA("خواب و شاواسانا", Color(0xFF8A9CE8)),
    CHAKRA("انرژی و چاکرا", Color(0xFFD99CB5))
}

enum class YogaScale(val intervals: DoubleArray) {
    MINOR_PENTATONIC(doubleArrayOf(0.0, 3.0, 5.0, 7.0, 10.0, 12.0, 15.0)),
    MAJOR_PENTATONIC(doubleArrayOf(0.0, 2.0, 4.0, 7.0, 9.0, 12.0, 14.0)),
    BAYATI_CALM(doubleArrayOf(0.0, 1.5, 3.0, 5.0, 7.0, 8.0, 10.0, 12.0)),
    DORIAN_SOFT(doubleArrayOf(0.0, 2.0, 3.0, 5.0, 7.0, 9.0, 10.0, 12.0)),
    LYDIAN_DREAM(doubleArrayOf(0.0, 2.0, 4.0, 6.0, 7.0, 9.0, 11.0, 12.0)),
    HIRAJOSHI_ZEN(doubleArrayOf(0.0, 2.0, 3.0, 7.0, 8.0, 12.0, 14.0)),
    SUSPENDED_OPEN(doubleArrayOf(0.0, 2.0, 5.0, 7.0, 10.0, 12.0, 14.0)),
    AMBIENT_FIFTHS(doubleArrayOf(0.0, 7.0, 12.0, 14.0, 19.0, 24.0))
}

enum class YogaInstrument(val label: String) {
    WARM_PAD("پد گرم"),
    SOFT_PIANO("پیانو ملایم"),
    TIBETAN_BELLS("زنگ تبتی"),
    BAMBOO_FLUTE("نی بامبو"),
    CELESTIAL_HARP("چنگ آسمانی"),
    TANPURA_DRONE("تنبور مدیتیشن"),
    GLASS_MARIMBA("ماریمبا بلورین"),
    CELLO_DRONE("ویولنسل آرام")
}

data class YogaTrackProfile(
    val id: String,
    val index: Int,
    val title: String,
    val subtitle: String,
    val mood: YogaMood,
    val scale: YogaScale,
    val instrument: YogaInstrument,
    val rootHz: Double,
    val noteIntervalMinSec: Double,
    val noteIntervalMaxSec: Double,
    val droneLevel: Double,
    val warmthCutoff: Double,
    val chordCycleSec: Int
)

/**
 * Curated library of 100 uniquely named instrumental yoga & meditation tracks in Persian,
 * each carrying distinct modal scale, instrument voicing, root tuning, and pacing DNA.
 */
object YogaMusicCatalog {

    private data class SeedTrack(
        val title: String,
        val subtitle: String,
        val mood: YogaMood,
        val scale: YogaScale,
        val instrument: YogaInstrument,
        val rootHz: Double
    )

    private val rawTracks: List<SeedTrack> = listOf(
        // 1..20: Meditation & Zen (مراقبه و ذن)
        SeedTrack("سكوت معبد بامبو", "آرامش عمیق ذهن و حضور", YogaMood.MEDITATION, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.BAMBOO_FLUTE, 146.83),
        SeedTrack("طلوع در هیمالیا", "طنین گرم زنگ‌ها و فضای باز", YogaMood.MEDITATION, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 130.81),
        SeedTrack("باغ سنگی کیوتو", "چنگ آرام و سکوت مراقبه", YogaMood.MEDITATION, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.CELESTIAL_HARP, 164.81),
        SeedTrack("درخشش نیلوفر آبی", "پد مخملی و نت‌های پراکنده", YogaMood.MEDITATION, YogaScale.LYDIAN_DREAM, YogaInstrument.WARM_PAD, 174.61),
        SeedTrack("سایه سرو کهن", "تنبور پیوسته برای تمرکز", YogaMood.MEDITATION, YogaScale.BAYATI_CALM, YogaInstrument.TANPURA_DRONE, 146.83),
        SeedTrack("آبگیر مهتاب", "پیانو لطیف و انعکاس نرم", YogaMood.MEDITATION, YogaScale.MINOR_PENTATONIC, YogaInstrument.SOFT_PIANO, 196.00),
        SeedTrack("ندای قله سکوت", "ویولنسل کشدار و آرام", YogaMood.MEDITATION, YogaScale.AMBIENT_FIFTHS, YogaInstrument.CELLO_DRONE, 138.59),
        SeedTrack("ذرات نور صبح", "ماریمبا بلورین و سبک", YogaMood.MEDITATION, YogaScale.MAJOR_PENTATONIC, YogaInstrument.GLASS_MARIMBA, 220.00),
        SeedTrack("نغمه نی‌زار آرام", "نی بامبو با نفس گرم", YogaMood.MEDITATION, YogaScale.DORIAN_SOFT, YogaInstrument.BAMBOO_FLUTE, 164.81),
        SeedTrack("چراغ روشن درون", "طنین کاسه و زنگ تبتی", YogaMood.MEDITATION, YogaScale.SUSPENDED_OPEN, YogaInstrument.TIBETAN_BELLS, 146.83),
        SeedTrack("جریان بی‌انتها", "پد آسمانی با تغییر کند آکورد", YogaMood.MEDITATION, YogaScale.LYDIAN_DREAM, YogaInstrument.WARM_PAD, 130.81),
        SeedTrack("حکمت کوهستان", "تنبور عمیق مراقبه", YogaMood.MEDITATION, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TANPURA_DRONE, 123.47),
        SeedTrack("پژواک غار آرام", "زنگ‌های دور با پژواک نرم", YogaMood.MEDITATION, YogaScale.MINOR_PENTATONIC, YogaInstrument.TIBETAN_BELLS, 155.56),
        SeedTrack("لحظه حال", "چنگ کریستالی آرام", YogaMood.MEDITATION, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 196.00),
        SeedTrack("آیینه آب ساکن", "پیانو مینیمال شبانه", YogaMood.MEDITATION, YogaScale.DORIAN_SOFT, YogaInstrument.SOFT_PIANO, 146.83),
        SeedTrack("نور سحرگاهی تبت", "طنین معنوی و گرم", YogaMood.MEDITATION, YogaScale.SUSPENDED_OPEN, YogaInstrument.TANPURA_DRONE, 138.59),
        SeedTrack("خلوت در بیشه", "نی بامبو و نسیم هارمونیک", YogaMood.MEDITATION, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.BAMBOO_FLUTE, 174.61),
        SeedTrack("شبنم روی برگ چای", "نت‌های لطیف بلورین", YogaMood.MEDITATION, YogaScale.MAJOR_PENTATONIC, YogaInstrument.GLASS_MARIMBA, 185.00),
        SeedTrack("افق بی‌کران ذهن", "ویولنسل و پد گرم", YogaMood.MEDITATION, YogaScale.LYDIAN_DREAM, YogaInstrument.CELLO_DRONE, 146.83),
        SeedTrack("مراقبه شمع روشن", "نوای نرم و یکنواخت", YogaMood.MEDITATION, YogaScale.BAYATI_CALM, YogaInstrument.WARM_PAD, 164.81),

        // 21..40: Breathwork & Pranayama (تنفس و آرامش)
        SeedTrack("نفس اول سپیده", "ریتم آرام دم و بازدم", YogaMood.BREATHWORK, YogaScale.MAJOR_PENTATONIC, YogaInstrument.WARM_PAD, 174.61),
        SeedTrack("پرانایاما نسیم", "نی لطیف هماهنگ با تنفس", YogaMood.BREATHWORK, YogaScale.DORIAN_SOFT, YogaInstrument.BAMBOO_FLUTE, 196.00),
        SeedTrack("موج آرام قفسه سینه", "پد مواج و باز", YogaMood.BREATHWORK, YogaScale.SUSPENDED_OPEN, YogaInstrument.WARM_PAD, 130.81),
        SeedTrack("دم عمیق در دشت", "چنگ روان و بی‌شتاب", YogaMood.BREATHWORK, YogaScale.LYDIAN_DREAM, YogaInstrument.CELESTIAL_HARP, 164.81),
        SeedTrack("بازدم آسودگی", "پیانو گرم و خلوت", YogaMood.BREATHWORK, YogaScale.MINOR_PENTATONIC, YogaInstrument.SOFT_PIANO, 146.83),
        SeedTrack("هوای زلال ارتفاع", "زنگ تبتی با فاصله‌های باز", YogaMood.BREATHWORK, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 196.00),
        SeedTrack("هماهنگی قلب و نفس", "ویولنسل آرامش‌بخش", YogaMood.BREATHWORK, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELLO_DRONE, 138.59),
        SeedTrack("تنفس اقیانوسی", "تنبور نرم با امواج لطیف", YogaMood.BREATHWORK, YogaScale.SUSPENDED_OPEN, YogaInstrument.TANPURA_DRONE, 130.81),
        SeedTrack("سکون بین دو نفس", "نت‌های آرام ماریمبا", YogaMood.BREATHWORK, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.GLASS_MARIMBA, 164.81),
        SeedTrack("نور طلایی بازدم", "پد لطیف هارمونیک", YogaMood.BREATHWORK, YogaScale.LYDIAN_DREAM, YogaInstrument.WARM_PAD, 185.00),
        SeedTrack("ریتم چهار‌شماره", "چنگ منظم و آرام", YogaMood.BREATHWORK, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 146.83),
        SeedTrack("رهاسازی تنش", "نی بامبو با نغمه نرم", YogaMood.BREATHWORK, YogaScale.BAYATI_CALM, YogaInstrument.BAMBOO_FLUTE, 174.61),
        SeedTrack("پنجره رو به صبح", "پیانو روشن و دلنشین", YogaMood.BREATHWORK, YogaScale.LYDIAN_DREAM, YogaInstrument.SOFT_PIANO, 220.00),
        SeedTrack("جریان هوای خنک", "زنگ‌های شفاف و لطیف", YogaMood.BREATHWORK, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 174.61),
        SeedTrack("آرامش شانه و گردن", "ویولنسل نرم شبانه", YogaMood.BREATHWORK, YogaScale.DORIAN_SOFT, YogaInstrument.CELLO_DRONE, 146.83),
        SeedTrack("موج سپید تنفس", "پد شفاف و روان", YogaMood.BREATHWORK, YogaScale.SUSPENDED_OPEN, YogaInstrument.WARM_PAD, 164.81),
        SeedTrack("دم تازه بهار", "چنگ سبک و لطیف", YogaMood.BREATHWORK, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 207.65),
        SeedTrack("تعادل روح و هوا", "تنبور نرم و روشن", YogaMood.BREATHWORK, YogaScale.BAYATI_CALM, YogaInstrument.TANPURA_DRONE, 155.56),
        SeedTrack("نجوای برگ در دم", "نی آرام باغ", YogaMood.BREATHWORK, YogaScale.MINOR_PENTATONIC, YogaInstrument.BAMBOO_FLUTE, 196.00),
        SeedTrack("سبکی پس از بازدم", "ماریمبا نرم و آرام", YogaMood.BREATHWORK, YogaScale.MAJOR_PENTATONIC, YogaInstrument.GLASS_MARIMBA, 174.61),

        // 41..60: Hatha & Stretch Flow (کشش و هاتا)
        SeedTrack("سلام بر خورشید", "ملودی گرم و آغازگر حرکت", YogaMood.HATHA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 196.00),
        SeedTrack("جریان نرم هاتا", "پد گرم و هماهنگ با کشش", YogaMood.HATHA, YogaScale.DORIAN_SOFT, YogaInstrument.WARM_PAD, 164.81),
        SeedTrack("تعادل درخت آرام", "پیانو متعادل و شفاف", YogaMood.HATHA, YogaScale.LYDIAN_DREAM, YogaInstrument.SOFT_PIANO, 174.61),
        SeedTrack("کشش سحرگاهی", "نی بامبو با نوای روشن", YogaMood.HATHA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.BAMBOO_FLUTE, 220.00),
        SeedTrack("آرامش ستون فقرات", "ویولنسل عمیق و گرم", YogaMood.HATHA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.CELLO_DRONE, 130.81),
        SeedTrack("انعطاف نیلوفر", "چنگ روان برای حرکات آرام", YogaMood.HATHA, YogaScale.SUSPENDED_OPEN, YogaInstrument.CELESTIAL_HARP, 185.00),
        SeedTrack("جاده طلایی صبح", "ماریمبا گرم و الهام‌بخش", YogaMood.HATHA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.GLASS_MARIMBA, 196.00),
        SeedTrack("استقامت آرام", "تنبور منسجم و مطمئن", YogaMood.HATHA, YogaScale.DORIAN_SOFT, YogaInstrument.TANPURA_DRONE, 146.83),
        SeedTrack("شکوفایی در حرکت", "پیانو لطیف بهاری", YogaMood.HATHA, YogaScale.LYDIAN_DREAM, YogaInstrument.SOFT_PIANO, 196.00),
        SeedTrack("هماهنگی ذهن و بدن", "پد باز و دلنشین", YogaMood.HATHA, YogaScale.SUSPENDED_OPEN, YogaInstrument.WARM_PAD, 174.61),
        SeedTrack("گشایش قفسه سینه", "زنگ تبتی با طنین روشن", YogaMood.HATHA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 207.65),
        SeedTrack("گذر نرم وینیاسا", "چنگ سیال و پیوسته", YogaMood.HATHA, YogaScale.DORIAN_SOFT, YogaInstrument.CELESTIAL_HARP, 174.61),
        SeedTrack("سکون در حرکت", "ویولنسل آرام و متین", YogaMood.HATHA, YogaScale.MINOR_PENTATONIC, YogaInstrument.CELLO_DRONE, 146.83),
        SeedTrack("آغاز روز آرام", "نی لطیف و آفتابی", YogaMood.HATHA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.BAMBOO_FLUTE, 196.00),
        SeedTrack("روشنی در شاخسار", "ماریمبا ظریف و شاداب", YogaMood.HATHA, YogaScale.LYDIAN_DREAM, YogaInstrument.GLASS_MARIMBA, 220.00),
        SeedTrack("قدرت نرم زمین", "تنبور گرم و استوار", YogaMood.HATHA, YogaScale.BAYATI_CALM, YogaInstrument.TANPURA_DRONE, 130.81),
        SeedTrack("لحظه کشش عمیق", "پیانو خلوت و طولانی", YogaMood.HATHA, YogaScale.MINOR_PENTATONIC, YogaInstrument.SOFT_PIANO, 164.81),
        SeedTrack("بال‌های آرامش", "پد آسمانی و گسترده", YogaMood.HATHA, YogaScale.LYDIAN_DREAM, YogaInstrument.WARM_PAD, 196.00),
        SeedTrack("چشمه لطیف صبح", "چنگ روشن با نت‌های باز", YogaMood.HATHA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 174.61),
        SeedTrack("پایان تمرین آرام", "زنگ تبتی با محو نرم", YogaMood.HATHA, YogaScale.SUSPENDED_OPEN, YogaInstrument.TIBETAN_BELLS, 164.81),

        // 61..80: Deep Sleep & Shavasana (خواب و شاواسانا)
        SeedTrack("رؤیای شاواسانا", "آرامش بی‌وزن برای رهایی کامل", YogaMood.SHAVASANA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.WARM_PAD, 116.54),
        SeedTrack("لالایی مهتاب", "پیانو بسیار نرم و کم‌سرعت", YogaMood.SHAVASANA, YogaScale.MINOR_PENTATONIC, YogaInstrument.SOFT_PIANO, 130.81),
        SeedTrack("ستارگان خاموش", "پد عمیق و شبانه", YogaMood.SHAVASANA, YogaScale.SUSPENDED_OPEN, YogaInstrument.WARM_PAD, 123.47),
        SeedTrack("آسمان مخملی شب", "ویولنسل گرم و خواب‌آور", YogaMood.SHAVASANA, YogaScale.DORIAN_SOFT, YogaInstrument.CELLO_DRONE, 110.00),
        SeedTrack("پرده سکوت نیمه‌شب", "تنبور بسیار آرام", YogaMood.SHAVASANA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TANPURA_DRONE, 116.54),
        SeedTrack("بارقه دور کهکشان", "چنگ دوردست و محو", YogaMood.SHAVASANA, YogaScale.LYDIAN_DREAM, YogaInstrument.CELESTIAL_HARP, 138.59),
        SeedTrack("سفر به خواب عمیق", "زنگ‌های بسیار لطیف", YogaMood.SHAVASANA, YogaScale.MINOR_PENTATONIC, YogaInstrument.TIBETAN_BELLS, 130.81),
        SeedTrack("آرامش در آغوش شب", "پد گرم با فرکانس نرم", YogaMood.SHAVASANA, YogaScale.BAYATI_CALM, YogaInstrument.WARM_PAD, 110.00),
        SeedTrack("نسیم خاکستری غروب", "نی بامبو دوردست و ملایم", YogaMood.SHAVASANA, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.BAMBOO_FLUTE, 130.81),
        SeedTrack("چشم‌های بسته", "پیانو مینیمال با سکوت‌های بلند", YogaMood.SHAVASANA, YogaScale.SUSPENDED_OPEN, YogaInstrument.SOFT_PIANO, 138.59),
        SeedTrack("ابریشم خاموشی", "ویولنسل بسیار آرام", YogaMood.SHAVASANA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.CELLO_DRONE, 116.54),
        SeedTrack("قایق روی دریاچه خواب", "ماریمبا نرم و لالایی‌گون", YogaMood.SHAVASANA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.GLASS_MARIMBA, 146.83),
        SeedTrack("سایه نرم شب", "تنبور گرم و کم‌دامنه", YogaMood.SHAVASANA, YogaScale.DORIAN_SOFT, YogaInstrument.TANPURA_DRONE, 123.47),
        SeedTrack("روشنی ملایم ماه", "چنگ شبانه و خلوت", YogaMood.SHAVASANA, YogaScale.MINOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 146.83),
        SeedTrack("لحاف آرامش", "پد مخملی بی‌تنش", YogaMood.SHAVASANA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.WARM_PAD, 130.81),
        SeedTrack("خاموشی فکرها", "زنگ‌های آرام با فاصله طولانی", YogaMood.SHAVASANA, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.TIBETAN_BELLS, 123.47),
        SeedTrack("شب بی‌انتها", "پیانو آرام و کشیده", YogaMood.SHAVASANA, YogaScale.LYDIAN_DREAM, YogaInstrument.SOFT_PIANO, 116.54),
        SeedTrack("موج‌های آرام خواب", "ویولنسل ملایم شب", YogaMood.SHAVASANA, YogaScale.SUSPENDED_OPEN, YogaInstrument.CELLO_DRONE, 130.81),
        SeedTrack("ستاره سحری", "نی نرم در دورترین نقطه", YogaMood.SHAVASANA, YogaScale.DORIAN_SOFT, YogaInstrument.BAMBOO_FLUTE, 138.59),
        SeedTrack("بیداری لطیف ذهن", "چنگ شفاف و نرم", YogaMood.SHAVASANA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.CELESTIAL_HARP, 130.81),

        // 81..100: Energy & Chakra Balance (انرژی و چاکرا)
        SeedTrack("طنین ریشه زمین", "فرکانس گرم و عمیق پایداری", YogaMood.CHAKRA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TANPURA_DRONE, 130.81),
        SeedTrack("چشمه خلاقیت", "جریان روان چنگ و آرامش", YogaMood.CHAKRA, YogaScale.DORIAN_SOFT, YogaInstrument.CELESTIAL_HARP, 146.83),
        SeedTrack("خورشید درونی", "پد طلایی و انرژی‌بخش", YogaMood.CHAKRA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.WARM_PAD, 164.81),
        SeedTrack("گشایش چاکرای قلب", "هارمونی شفاف و مهرورز", YogaMood.CHAKRA, YogaScale.LYDIAN_DREAM, YogaInstrument.SOFT_PIANO, 174.61),
        SeedTrack("آواز حقیقت و آرامش", "نی بامبو با نوای باز", YogaMood.CHAKRA, YogaScale.SUSPENDED_OPEN, YogaInstrument.BAMBOO_FLUTE, 196.00),
        SeedTrack("شهود و چشم سوم", "زنگ تبتی با ارتعاش شفاف", YogaMood.CHAKRA, YogaScale.MINOR_PENTATONIC, YogaInstrument.TIBETAN_BELLS, 220.00),
        SeedTrack("نور تاج آرامش", "ماریمبا بلورین و آسمانی", YogaMood.CHAKRA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.GLASS_MARIMBA, 246.94),
        SeedTrack("توازن هفت چاکرا", "تنبور جامع و متعادل", YogaMood.CHAKRA, YogaScale.LYDIAN_DREAM, YogaInstrument.TANPURA_DRONE, 174.61),
        SeedTrack("انرژی پاک سحر", "پد روشن و پیوسته", YogaMood.CHAKRA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.WARM_PAD, 196.00),
        SeedTrack("شعله آرام اراده", "ویولنسل گرم و استوار", YogaMood.CHAKRA, YogaScale.BAYATI_CALM, YogaInstrument.CELLO_DRONE, 164.81),
        SeedTrack("شفافیت اندیشه", "چنگ درخشان و لطیف", YogaMood.CHAKRA, YogaScale.HIRAJOSHI_ZEN, YogaInstrument.CELESTIAL_HARP, 207.65),
        SeedTrack("جریان مهر و نور", "پیانو گرم و باز", YogaMood.CHAKRA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.SOFT_PIANO, 174.61),
        SeedTrack("پالس آرام کائنات", "طنین تبتی برای تعادل", YogaMood.CHAKRA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 185.00),
        SeedTrack("نفس آتشین نرم", "نی آرام و متمرکز", YogaMood.CHAKRA, YogaScale.BAYATI_CALM, YogaInstrument.BAMBOO_FLUTE, 164.81),
        SeedTrack("درخشش انرژی تازه", "ماریمبا سبک و شفاف", YogaMood.CHAKRA, YogaScale.LYDIAN_DREAM, YogaInstrument.GLASS_MARIMBA, 207.65),
        SeedTrack("هم‌نوایی زمین و آسمان", "ویولنسل و فضای باز", YogaMood.CHAKRA, YogaScale.SUSPENDED_OPEN, YogaInstrument.CELLO_DRONE, 146.83),
        SeedTrack("هماهنگی رنگ‌های درون", "پد هارمونیک چندلایه", YogaMood.CHAKRA, YogaScale.DORIAN_SOFT, YogaInstrument.WARM_PAD, 185.00),
        SeedTrack("پالایش ذهن و روح", "تنبور آرامش‌بخش", YogaMood.CHAKRA, YogaScale.MINOR_PENTATONIC, YogaInstrument.TANPURA_DRONE, 174.61),
        SeedTrack("آفتاب طلایی جان", "چنگ گرم و زنده", YogaMood.CHAKRA, YogaScale.MAJOR_PENTATONIC, YogaInstrument.CELESTIAL_HARP, 196.00),
        SeedTrack("صلح و یکپارچگی", "زنگ تبتی با آرامش کامل", YogaMood.CHAKRA, YogaScale.AMBIENT_FIFTHS, YogaInstrument.TIBETAN_BELLS, 174.61)
    )

    val allTracks: List<YogaTrackProfile> = rawTracks.mapIndexed { idx, seed ->
        val h1 = ((idx * 31 + 11) % 100) / 100.0
        val h2 = ((idx * 47 + 23) % 100) / 100.0
        val h3 = ((idx * 61 + 5) % 100) / 100.0
        val (minInt, maxInt) = when (seed.mood) {
            YogaMood.SHAVASANA -> (3.6 + h1 * 1.8) to (8.2 + h2 * 4.5)
            YogaMood.MEDITATION -> (2.8 + h1 * 1.5) to (6.8 + h2 * 3.8)
            YogaMood.BREATHWORK -> (2.4 + h1 * 1.4) to (5.8 + h2 * 3.0)
            YogaMood.HATHA -> (1.6 + h1 * 1.0) to (4.2 + h2 * 2.4)
            YogaMood.CHAKRA -> (2.2 + h1 * 1.2) to (5.5 + h2 * 3.2)
            YogaMood.ALL -> 2.5 to 6.0
        }
        YogaTrackProfile(
            id = "yoga_${idx + 1}",
            index = idx + 1,
            title = seed.title,
            subtitle = "${seed.instrument.label} • ${seed.subtitle}",
            mood = seed.mood,
            scale = seed.scale,
            instrument = seed.instrument,
            rootHz = seed.rootHz,
            noteIntervalMinSec = minInt,
            noteIntervalMaxSec = maxInt,
            droneLevel = 0.24 + h3 * 0.22,
            warmthCutoff = 0.04 + h2 * 0.08,
            chordCycleSec = 22 + ((idx * 7) % 28)
        )
    }

    val byId: Map<String, YogaTrackProfile> = allTracks.associateBy { it.id }
    val defaultTrackId: String = "yoga_1"
}
