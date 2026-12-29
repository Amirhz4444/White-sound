package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class NatureTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val sizeMb: Double,
    val streamUrl: String,
    val fileName: String,
    val accent: Color,
    @DrawableRes val coverRes: Int
)

/**
 * External long-duration nature recordings from fara-download.ir/long-duration-bird-sound/.
 * Images alternate cleanly between daytime and nighttime scenes.
 */
object NatureTracksCatalog {
    val tracks: List<NatureTrack> = listOf(
        // 1. Day (forest & meadow)
        NatureTrack(
            id = "fara_birds_2h",
            title = "آوای پرندگان در دشت و جنگل",
            subtitle = "ضبط طولانی و پیوسته برای مدیتیشن و خواب",
            durationLabel = "۲ ساعت",
            sizeMb = 165.5,
            streamUrl = "https://dl4.fara-download.ir/2025/12/week-1/Beautiful%20Birds%20Nature%20Relaxation.mp3",
            fileName = "fara_birds_2h.mp3",
            accent = Color(0xFF8CC69B),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        // 2. Night (sanctuary)
        NatureTrack(
            id = "fara_birds_sleep_90m",
            title = "پرندگان برای خواب و مدیتیشن",
            subtitle = "بدون موسیقی، ویژه آرامش عمیق شبانه",
            durationLabel = "۱ ساعت و ۳۰ دقیقه",
            sizeMb = 115.9,
            streamUrl = "https://dl4.fara-download.ir/2025/11/sound/Relaxing%20Nature%20Bird%20Sounds%20for%20Sleeping%20and%20Meditation.mp3",
            fileName = "fara_birds_sleep_90m.mp3",
            accent = Color(0xFF9AD9C8),
            coverRes = R.drawable.img_hero_sanctuary_1797631249685
        ),
        // 3. Day (sunlit meadow/desert)
        NatureTrack(
            id = "fara_meadow_60m",
            title = "پرندگان و جیرجیرک‌های دشت",
            subtitle = "همنوایی دلنشین فضای باز و سکوت عصر",
            durationLabel = "۱ ساعت",
            sizeMb = 55.4,
            streamUrl = "https://dl4.fara-download.ir/2025/11/sound/Relaxing%20Nature%20Meditation.mp3",
            fileName = "fara_meadow_60m.mp3",
            accent = Color(0xFFE6B873),
            coverRes = R.drawable.img_day_desert_1798555497260
        ),
        // 4. Night (forest)
        NatureTrack(
            id = "fara_forest_birds",
            title = "آواز پرندگان در دل جنگل",
            subtitle = "فضای سبز و آرام در میان شاخسارها",
            durationLabel = "طولانی",
            sizeMb = 24.0,
            streamUrl = "https://dl4.fara-download.ir/audio/nature/nature/Relaxing.mp3",
            fileName = "fara_forest_birds.mp3",
            accent = Color(0xFF6ED3CF),
            coverRes = R.drawable.img_scene_forest_1797631251890
        ),
        // 5. Day (river)
        NatureTrack(
            id = "fara_waterfall_15m",
            title = "آبشار و رودخانه کوهستان",
            subtitle = "ریزش آرام و پرطراوت آب در دره",
            durationLabel = "۱۵ دقیقه",
            sizeMb = 13.5,
            streamUrl = "https://dl4.fara-download.ir/audio/nature/nature/waterfall.mp3",
            fileName = "fara_waterfall_15m.mp3",
            accent = Color(0xFF56B4D3),
            coverRes = R.drawable.img_day_river_1798555499881
        )
    )

    val byId: Map<String, NatureTrack> = tracks.associateBy { it.id }
}
