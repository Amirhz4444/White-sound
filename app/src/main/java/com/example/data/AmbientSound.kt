package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class SoundCategory(val labelRes: Int) {
    ALL(R.string.category_all),
    WATER(R.string.category_water),
    WIND(R.string.category_wind),
    PETS(R.string.category_pets),
    NATURE(R.string.category_nature),
    NOISE(R.string.category_noise),
    MUSIC(R.string.category_music)
}

enum class SoundId(val key: String) {
    SOFT_RAIN("soft_rain"),
    THUNDERSTORM("thunderstorm"),
    RIVER("river"),
    OCEAN("ocean"),
    GENTLE_WIND("gentle_wind"),
    STRONG_WIND("strong_wind"),
    DESERT("desert"),
    AUTUMN_WIND("autumn_wind"),
    CAT_PURR("cat_purr"),
    CAT_MEOW("cat_meow"),
    DOG_BREATH("dog_breath"),
    DOG_DISTANT("dog_distant"),
    PET_PARROT("pet_parrot"),
    HAMSTER_HOME("hamster_home"),
    AQUARIUM("aquarium"),
    FOREST("forest"),
    CAMPFIRE("campfire"),
    // Noise family (13 distinct noises)
    WHITE_NOISE("white_noise"),
    BROWN_NOISE("brown_noise"),
    PINK_NOISE("pink_noise"),
    BLUE_NOISE("blue_noise"),
    VIOLET_NOISE("violet_noise"),
    GREEN_NOISE("green_noise"),
    GRAY_NOISE("gray_noise"),
    VELVET_NOISE("velvet_noise"),
    FAN_NOISE("fan_noise"),
    AIRPLANE_CABIN("airplane_cabin"),
    TRAIN_NOISE("train_noise"),
    VINYL_CRACKLE("vinyl_crackle"),
    DEEP_SPACE("deep_space"),
    // Music & Yoga
    YOGA_MUSIC("yoga_music"),
    AMBIENT_PAD("ambient_pad"),
    SINGING_BOWL("singing_bowl"),
    NIGHT_CHIMES("night_chimes");

    companion object {
        fun fromKey(key: String): SoundId? = entries.firstOrNull { it.key == key }
    }
}

data class AmbientSound(
    val id: SoundId,
    val title: String,
    val subtitle: String,
    val category: SoundCategory,
    val accent: Color,
    val defaultVolume: Float = 0.65f
)

data class SoundPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    @DrawableRes val imageRes: Int? = null,
    val layers: Map<SoundId, Float>,
    val yogaTrackId: String? = null
)

data class SavedMix(
    val id: String,
    val name: String,
    val layers: Map<SoundId, Float>,
    val yogaTrackId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

object SoundCatalog {
    val GlacialTeal = Color(0xFF6ED3CF)
    val DeepCyan = Color(0xFF56B4D3)
    val MistBlue = Color(0xFF7FAAD6)
    val StormIndigo = Color(0xFF8A9CE8)
    val SkyBreeze = Color(0xFF9AD4E8)
    val GaleSteel = Color(0xFF87A4C4)
    val SageLeaf = Color(0xFF8CC69B)
    val WarmAmber = Color(0xFFE6B873)
    val EmberOrange = Color(0xFFE89262)
    val AutumnGold = Color(0xFFD9A679)
    val PearlWhite = Color(0xFFD9E3E8)
    val EarthBrown = Color(0xFFC49A7A)
    val SoftRose = Color(0xFFD99CB5)
    val CobaltNoise = Color(0xFF6FA8EC)
    val VioletNoise = Color(0xFFA98AE8)
    val GreenNoise = Color(0xFF7BC79A)
    val SlateGrayNoise = Color(0xFFA5B5C2)
    val VelvetPlum = Color(0xFFC899B8)
    val CoolMintFan = Color(0xFF7FCFC9)
    val CabinSilver = Color(0xFF9DB5CE)
    val RailBronze = Color(0xFFCBA685)
    val VinylGold = Color(0xFFE0BA7A)
    val CosmicIndigo = Color(0xFF7E92E0)
    val CozyPeach = Color(0xFFEAB396)
    val WarmSand = Color(0xFFE2C391)
    val MintBird = Color(0xFF9AD9C8)
    val AquaGlass = Color(0xFF6BC7D8)
    val LavenderDusk = Color(0xFFB5A4E3)
    val MoonGold = Color(0xFFE3CE8E)
    val StarlightMint = Color(0xFF9AD9C8)

    val allSounds: List<AmbientSound> = listOf(
        // Water & Rain
        AmbientSound(
            id = SoundId.SOFT_RAIN,
            title = "باران نرم",
            subtitle = "بارش آرام روی برگ، پنجره و زمین",
            category = SoundCategory.WATER,
            accent = GlacialTeal,
            defaultVolume = 0.72f
        ),
        AmbientSound(
            id = SoundId.THUNDERSTORM,
            title = "طوفان و رعد",
            subtitle = "باران مواج با غرش دوردست آسمان",
            category = SoundCategory.WATER,
            accent = StormIndigo,
            defaultVolume = 0.62f
        ),
        AmbientSound(
            id = SoundId.RIVER,
            title = "رودخانه",
            subtitle = "جریان زلال و پیوسته کوهستان",
            category = SoundCategory.WATER,
            accent = DeepCyan,
            defaultVolume = 0.68f
        ),
        AmbientSound(
            id = SoundId.OCEAN,
            title = "امواج دریا",
            subtitle = "موج‌های نامتقارن ساحل شب",
            category = SoundCategory.WATER,
            accent = MistBlue,
            defaultVolume = 0.65f
        ),

        // Wind
        AmbientSound(
            id = SoundId.GENTLE_WIND,
            title = "باد ملایم",
            subtitle = "نسیم لطیف دشت و شاخسارها",
            category = SoundCategory.WIND,
            accent = SkyBreeze,
            defaultVolume = 0.64f
        ),
        AmbientSound(
            id = SoundId.STRONG_WIND,
            title = "باد شدید",
            subtitle = "تندباد عمیق کوهستان و زوزه بوران",
            category = SoundCategory.WIND,
            accent = GaleSteel,
            defaultVolume = 0.56f
        ),
        AmbientSound(
            id = SoundId.DESERT,
            title = "نسیم کویر",
            subtitle = "باد گرم و مواج بر فراز رمل‌ها",
            category = SoundCategory.WIND,
            accent = WarmAmber,
            defaultVolume = 0.62f
        ),
        AmbientSound(
            id = SoundId.AUTUMN_WIND,
            title = "باد پاییزی",
            subtitle = "چرخش آرام باد میان برگ‌های خشک",
            category = SoundCategory.WIND,
            accent = AutumnGold,
            defaultVolume = 0.58f
        ),

        // Pets
        AmbientSound(
            id = SoundId.CAT_PURR,
            title = "خرخر گربه",
            subtitle = "نفس و خرخر گرم و آرامش‌بخش گربه",
            category = SoundCategory.PETS,
            accent = CozyPeach,
            defaultVolume = 0.68f
        ),
        AmbientSound(
            id = SoundId.CAT_MEOW,
            title = "میومیو آرام",
            subtitle = "صدای مهربان و پراکنده گربه خانگی",
            category = SoundCategory.PETS,
            accent = SoftRose,
            defaultVolume = 0.52f
        ),
        AmbientSound(
            id = SoundId.DOG_BREATH,
            title = "نفس سگ خفته",
            subtitle = "آرامش و آه کشیدن سگ در خواب",
            category = SoundCategory.PETS,
            accent = WarmSand,
            defaultVolume = 0.62f
        ),
        AmbientSound(
            id = SoundId.DOG_DISTANT,
            title = "سگ در حیاط",
            subtitle = "پارس آرام و دوردست حیاط",
            category = SoundCategory.PETS,
            accent = EarthBrown,
            defaultVolume = 0.48f
        ),
        AmbientSound(
            id = SoundId.PET_PARROT,
            title = "مرغ عشق و طوطی",
            subtitle = "سوت و صحبت‌های ریز خانگی",
            category = SoundCategory.PETS,
            accent = SageLeaf,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.HAMSTER_HOME,
            title = "همستر و لانه گرم",
            subtitle = "خش‌خش نرم پوشال و تپ‌تپ آرام",
            category = SoundCategory.PETS,
            accent = AutumnGold,
            defaultVolume = 0.54f
        ),
        AmbientSound(
            id = SoundId.AQUARIUM,
            title = "آکواریوم خانگی",
            subtitle = "حباب‌های آرام و گردش نرم آب",
            category = SoundCategory.PETS,
            accent = AquaGlass,
            defaultVolume = 0.64f
        ),

        // Nature
        AmbientSound(
            id = SoundId.FOREST,
            title = "جنگل شب",
            subtitle = "برگ‌های آرام و جیرجیرک‌های زنده",
            category = SoundCategory.NATURE,
            accent = SageLeaf,
            defaultVolume = 0.65f
        ),
        AmbientSound(
            id = SoundId.CAMPFIRE,
            title = "آتش کمپ",
            subtitle = "جرقه، سوختن چوب و گرمای هیزم",
            category = SoundCategory.NATURE,
            accent = EmberOrange,
            defaultVolume = 0.58f
        ),

        // Noise (3 classic + 10 brand new!)
        AmbientSound(
            id = SoundId.WHITE_NOISE,
            title = "نویز سفید",
            subtitle = "پوشش ملایم با تنفس طیفی آرام",
            category = SoundCategory.NOISE,
            accent = PearlWhite,
            defaultVolume = 0.45f
        ),
        AmbientSound(
            id = SoundId.BROWN_NOISE,
            title = "نویز قهوه‌ای",
            subtitle = "باس عمیق و مخملی برای خواب",
            category = SoundCategory.NOISE,
            accent = EarthBrown,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.PINK_NOISE,
            title = "نویز صورتی",
            subtitle = "تعادل لطیف و گوش‌نواز صدا",
            category = SoundCategory.NOISE,
            accent = SoftRose,
            defaultVolume = 0.50f
        ),
        AmbientSound(
            id = SoundId.BLUE_NOISE,
            title = "نویز آبی",
            subtitle = "فرکانس شفاف و خنک برای تمرکز",
            category = SoundCategory.NOISE,
            accent = CobaltNoise,
            defaultVolume = 0.42f
        ),
        AmbientSound(
            id = SoundId.VIOLET_NOISE,
            title = "نویز بنفش",
            subtitle = "زمزمه بلورین و روشن",
            category = SoundCategory.NOISE,
            accent = VioletNoise,
            defaultVolume = 0.36f
        ),
        AmbientSound(
            id = SoundId.GREEN_NOISE,
            title = "نویز سبز",
            subtitle = "باند میانی آرام‌کننده شبیه بیشه",
            category = SoundCategory.NOISE,
            accent = GreenNoise,
            defaultVolume = 0.54f
        ),
        AmbientSound(
            id = SoundId.GRAY_NOISE,
            title = "نویز خاکستری",
            subtitle = "توازن یکنواخت برای گوش انسان",
            category = SoundCategory.NOISE,
            accent = SlateGrayNoise,
            defaultVolume = 0.48f
        ),
        AmbientSound(
            id = SoundId.VELVET_NOISE,
            title = "نویز مخملی",
            subtitle = "بافت بسیار نرم و گرم ابریشمی",
            category = SoundCategory.NOISE,
            accent = VelvetPlum,
            defaultVolume = 0.52f
        ),
        AmbientSound(
            id = SoundId.FAN_NOISE,
            title = "صدای پنکه",
            subtitle = "چرخش ملایم و پیوسته هوای اتاق",
            category = SoundCategory.NOISE,
            accent = CoolMintFan,
            defaultVolume = 0.58f
        ),
        AmbientSound(
            id = SoundId.AIRPLANE_CABIN,
            title = "کابین هواپیما",
            subtitle = "زمزمه آرام پرواز در ارتفاع بالا",
            category = SoundCategory.NOISE,
            accent = CabinSilver,
            defaultVolume = 0.56f
        ),
        AmbientSound(
            id = SoundId.TRAIN_NOISE,
            title = "قطار شبانه",
            subtitle = "ضرب‌آهنگ نرم حرکت روی ریل",
            category = SoundCategory.NOISE,
            accent = RailBronze,
            defaultVolume = 0.56f
        ),
        AmbientSound(
            id = SoundId.VINYL_CRACKLE,
            title = "صفحه گرام",
            subtitle = "گرمای نوستالژیک خش‌خش ملایم",
            category = SoundCategory.NOISE,
            accent = VinylGold,
            defaultVolume = 0.52f
        ),
        AmbientSound(
            id = SoundId.DEEP_SPACE,
            title = "پژواک فضا",
            subtitle = "آوای عمیق و آرام کیهانی",
            category = SoundCategory.NOISE,
            accent = CosmicIndigo,
            defaultVolume = 0.54f
        ),

        // Music & Yoga
        AmbientSound(
            id = SoundId.YOGA_MUSIC,
            title = "موسیقی یوگا و مدیتیشن",
            subtitle = "آلبوم کامل بی‌کلام و غیرتکراری",
            category = SoundCategory.MUSIC,
            accent = LavenderDusk,
            defaultVolume = 0.62f
        ),
        AmbientSound(
            id = SoundId.AMBIENT_PAD,
            title = "ملودی آرامش",
            subtitle = "آکوردهای متغیر و رؤیایی",
            category = SoundCategory.MUSIC,
            accent = LavenderDusk,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.SINGING_BOWL,
            title = "کاسه تبتی",
            subtitle = "طنین مراقبه و ارتعاش آرام",
            category = SoundCategory.MUSIC,
            accent = MoonGold,
            defaultVolume = 0.52f
        ),
        AmbientSound(
            id = SoundId.NIGHT_CHIMES,
            title = "زنگوله‌های شب",
            subtitle = "نت‌های تازه و غیرتکراری",
            category = SoundCategory.MUSIC,
            accent = StarlightMint,
            defaultVolume = 0.50f
        )
    )

    val byId: Map<SoundId, AmbientSound> = allSounds.associateBy { it.id }

    val quickPresets: List<SoundPreset> = listOf(
        // 1. Day (forest & meadow)
        SoundPreset(
            id = "preset_yoga_zen",
            title = "یوگا و آرامش ذهن",
            subtitle = "موسیقی بی‌کلام و باد ملایم",
            accent = LavenderDusk,
            imageRes = R.drawable.img_day_forest_meadow_1798555498473,
            layers = mapOf(
                SoundId.YOGA_MUSIC to 0.68f,
                SoundId.GENTLE_WIND to 0.34f
            ),
            yogaTrackId = "yoga_1"
        ),
        // 2. Night (forest)
        SoundPreset(
            id = "preset_rain_forest",
            title = "باران در جنگل",
            subtitle = "بارش آرام و رعد دوردست",
            accent = GlacialTeal,
            imageRes = R.drawable.img_scene_forest_1797631251890,
            layers = mapOf(
                SoundId.SOFT_RAIN to 0.76f,
                SoundId.FOREST to 0.46f,
                SoundId.THUNDERSTORM to 0.30f
            )
        ),
        // 3. Day (river)
        SoundPreset(
            id = "preset_cozy_pet",
            title = "خانه گرم و گربه",
            subtitle = "خرخر گربه، باران و آکواریوم",
            accent = CozyPeach,
            imageRes = R.drawable.img_day_river_1798555499881,
            layers = mapOf(
                SoundId.CAT_PURR to 0.72f,
                SoundId.SOFT_RAIN to 0.48f,
                SoundId.AQUARIUM to 0.36f
            )
        ),
        // 4. Night (desert)
        SoundPreset(
            id = "preset_desert",
            title = "شب در کویر",
            subtitle = "باد کویر و آتش آرام",
            accent = WarmAmber,
            imageRes = R.drawable.img_scene_desert_1797631249580,
            layers = mapOf(
                SoundId.DESERT to 0.72f,
                SoundId.CAMPFIRE to 0.52f,
                SoundId.NIGHT_CHIMES to 0.28f
            )
        ),
        SoundPreset(
            id = "preset_night_train",
            title = "سفر با قطار شب",
            subtitle = "ریل آرام و صفحه گرام",
            accent = RailBronze,
            layers = mapOf(
                SoundId.TRAIN_NOISE to 0.65f,
                SoundId.VINYL_CRACKLE to 0.32f,
                SoundId.SOFT_RAIN to 0.28f
            )
        )
    )
}
