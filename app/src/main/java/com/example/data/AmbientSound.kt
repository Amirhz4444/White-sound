package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class SoundCategory(val labelRes: Int) {
    ALL(R.string.category_all),
    WATER(R.string.category_water),
    NATURE(R.string.category_nature),
    NOISE(R.string.category_noise),
    MUSIC(R.string.category_music)
}

enum class SoundId(val key: String) {
    SOFT_RAIN("soft_rain"),
    THUNDERSTORM("thunderstorm"),
    RIVER("river"),
    OCEAN("ocean"),
    FOREST("forest"),
    DESERT("desert"),
    CAMPFIRE("campfire"),
    AUTUMN_WIND("autumn_wind"),
    WHITE_NOISE("white_noise"),
    BROWN_NOISE("brown_noise"),
    PINK_NOISE("pink_noise"),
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
    val layers: Map<SoundId, Float>
)

data class SavedMix(
    val id: String,
    val name: String,
    val layers: Map<SoundId, Float>,
    val createdAt: Long = System.currentTimeMillis()
)

object SoundCatalog {
    // Palette accents matching Midnight Botanical Sanctuary
    val GlacialTeal = Color(0xFF6ED3CF)
    val DeepCyan = Color(0xFF56B4D3)
    val MistBlue = Color(0xFF7FAAD6)
    val StormIndigo = Color(0xFF8A9CE8)
    val SageLeaf = Color(0xFF8CC69B)
    val WarmAmber = Color(0xFFE6B873)
    val EmberOrange = Color(0xFFE89262)
    val AutumnGold = Color(0xFFD9A679)
    val PearlWhite = Color(0xFFD9E3E8)
    val EarthBrown = Color(0xFFC49A7A)
    val SoftRose = Color(0xFFD99CB5)
    val LavenderDusk = Color(0xFFB5A4E3)
    val MoonGold = Color(0xFFE3CE8E)
    val StarlightMint = Color(0xFF9AD9C8)

    val allSounds: List<AmbientSound> = listOf(
        AmbientSound(
            id = SoundId.SOFT_RAIN,
            title = "باران نرم",
            subtitle = "نم‌نم آرام روی شیشه",
            category = SoundCategory.WATER,
            accent = GlacialTeal,
            defaultVolume = 0.70f
        ),
        AmbientSound(
            id = SoundId.THUNDERSTORM,
            title = "طوفان و رعد",
            subtitle = "باران شبانه با غرش دوردست",
            category = SoundCategory.WATER,
            accent = StormIndigo,
            defaultVolume = 0.60f
        ),
        AmbientSound(
            id = SoundId.RIVER,
            title = "رودخانه",
            subtitle = "جریان زلال کوهستان",
            category = SoundCategory.WATER,
            accent = DeepCyan,
            defaultVolume = 0.68f
        ),
        AmbientSound(
            id = SoundId.OCEAN,
            title = "امواج دریا",
            subtitle = "موج‌های منظم ساحل شب",
            category = SoundCategory.WATER,
            accent = MistBlue,
            defaultVolume = 0.65f
        ),
        AmbientSound(
            id = SoundId.FOREST,
            title = "جنگل شب",
            subtitle = "خش‌خش برگ و صدای جیرجیرک",
            category = SoundCategory.NATURE,
            accent = SageLeaf,
            defaultVolume = 0.65f
        ),
        AmbientSound(
            id = SoundId.DESERT,
            title = "نسیم کویر",
            subtitle = "باد گرم بر فراز رمل‌ها",
            category = SoundCategory.NATURE,
            accent = WarmAmber,
            defaultVolume = 0.62f
        ),
        AmbientSound(
            id = SoundId.CAMPFIRE,
            title = "آتش کمپ",
            subtitle = "جرقه و گرمای چوب سوزان",
            category = SoundCategory.NATURE,
            accent = EmberOrange,
            defaultVolume = 0.58f
        ),
        AmbientSound(
            id = SoundId.AUTUMN_WIND,
            title = "باد پاییزی",
            subtitle = "عبور آرام باد از لابه‌لای برگ‌ها",
            category = SoundCategory.NATURE,
            accent = AutumnGold,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.WHITE_NOISE,
            title = "نویز سفید",
            subtitle = "پوشش یکنواخت برای تمرکز",
            category = SoundCategory.NOISE,
            accent = PearlWhite,
            defaultVolume = 0.45f
        ),
        AmbientSound(
            id = SoundId.BROWN_NOISE,
            title = "نویز قهوه‌ای",
            subtitle = "باس عمیق و مخملی خواب",
            category = SoundCategory.NOISE,
            accent = EarthBrown,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.PINK_NOISE,
            title = "نویز صورتی",
            subtitle = "تعادل لطیف و طبیعی صدا",
            category = SoundCategory.NOISE,
            accent = SoftRose,
            defaultVolume = 0.50f
        ),
        AmbientSound(
            id = SoundId.AMBIENT_PAD,
            title = "ملودی آرامش",
            subtitle = "آکوردهای رؤیایی و بی‌کلام",
            category = SoundCategory.MUSIC,
            accent = LavenderDusk,
            defaultVolume = 0.55f
        ),
        AmbientSound(
            id = SoundId.SINGING_BOWL,
            title = "کاسه تبتی",
            subtitle = "طنین مراقبه و آرامش ذهن",
            category = SoundCategory.MUSIC,
            accent = MoonGold,
            defaultVolume = 0.52f
        ),
        AmbientSound(
            id = SoundId.NIGHT_CHIMES,
            title = "زنگوله‌های شب",
            subtitle = "نت‌های لطیف و پراکنده",
            category = SoundCategory.MUSIC,
            accent = StarlightMint,
            defaultVolume = 0.50f
        )
    )

    val byId: Map<SoundId, AmbientSound> = allSounds.associateBy { it.id }

    val quickPresets: List<SoundPreset> = listOf(
        SoundPreset(
            id = "preset_desert",
            title = "شب در کویر",
            subtitle = "نسیم رمل‌ها و آتش آرام",
            accent = WarmAmber,
            imageRes = R.drawable.img_scene_desert_1797631249580,
            layers = mapOf(
                SoundId.DESERT to 0.72f,
                SoundId.CAMPFIRE to 0.50f,
                SoundId.NIGHT_CHIMES to 0.30f
            )
        ),
        SoundPreset(
            id = "preset_rain_forest",
            title = "جنگل بارانی",
            subtitle = "باران نرم روی درختان کاج",
            accent = SageLeaf,
            imageRes = R.drawable.img_scene_forest_1797631251890,
            layers = mapOf(
                SoundId.SOFT_RAIN to 0.70f,
                SoundId.FOREST to 0.62f,
                SoundId.THUNDERSTORM to 0.28f
            )
        ),
        SoundPreset(
            id = "preset_river",
            title = "کنار رودخانه",
            subtitle = "آب زلال و نسیم خنک کوه",
            accent = GlacialTeal,
            imageRes = R.drawable.img_scene_river_1797631250099,
            layers = mapOf(
                SoundId.RIVER to 0.74f,
                SoundId.FOREST to 0.40f,
                SoundId.SINGING_BOWL to 0.28f
            )
        ),
        SoundPreset(
            id = "preset_deep_focus",
            title = "تمرکز عمیق",
            subtitle = "نویز قهوه‌ای و ملودی نرم",
            accent = LavenderDusk,
            imageRes = null,
            layers = mapOf(
                SoundId.BROWN_NOISE to 0.58f,
                SoundId.SOFT_RAIN to 0.32f,
                SoundId.AMBIENT_PAD to 0.42f
            )
        )
    )
}
