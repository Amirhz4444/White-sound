package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

enum class MeditationFilter(val labelRes: Int) {
    ALL(R.string.meditation_filter_all),
    WATER(R.string.meditation_filter_water),
    SEA(R.string.meditation_filter_sea),
    MUSIC(R.string.meditation_filter_music),
    LONG(R.string.meditation_filter_long)
}

/**
 * All 25 meditation and water-ambience MP3 tracks from musics-fa.com/download-song/118179/.
 * Every track in the Meditation section uses bright, serene daytime nature photography.
 */
object MeditationTracksCatalog {

    val tracks: List<NatureTrack> = listOf(
        NatureTrack(
            id = "mf_water_01",
            title = "جریان ملایم آب در جنگل",
            subtitle = "جویبار آرام میان درختان سبز",
            durationLabel = "کوتاه",
            sizeMb = 0.9,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Nature%20Song%209%20(320).mp3",
            fileName = "mf_water_01.mp3",
            accent = Color(0xFF6ED3CF),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        NatureTrack(
            id = "mf_water_02",
            title = "صدای آبشار خروشان",
            subtitle = "ریزش پرانرژی و یکنواخت آب",
            durationLabel = "کوتاه",
            sizeMb = 0.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Nature%20Song%208%20(320).mp3",
            fileName = "mf_water_02.mp3",
            accent = Color(0xFF56B4D3),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_03",
            title = "امواج آرام اقیانوس همراه آواز پرنده",
            subtitle = "آرامش ساحل و طنین پرندگان",
            durationLabel = "متوسط",
            sizeMb = 6.4,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Nature%20Song%206%20(320).mp3",
            fileName = "mf_water_03.mp3",
            accent = Color(0xFF7BBCE0),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_04",
            title = "صدای آب و دریا همراه موسیقی پیانو",
            subtitle = "مدیتیشن طولانی و خواب عمیق",
            durationLabel = "طولانی",
            sizeMb = 82.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Relaxing%20Song%20For%20Sleep%205%20(320).mp3",
            fileName = "mf_water_04.mp3",
            accent = Color(0xFF9FB4F0),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_05",
            title = "رودخانه جاری و خروشان",
            subtitle = "جریان پیوسته و طولانی برای تمرکز",
            durationLabel = "طولانی",
            sizeMb = 89.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2023%20Musics-Fa.mp3",
            fileName = "mf_water_05.mp3",
            accent = Color(0xFF4CA8C9),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_06",
            title = "امواج دریا و صدای پرندگان",
            subtitle = "ساحل خلوت و نسیم ملایم",
            durationLabel = "کوتاه",
            sizeMb = 2.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Sedaye%20Darya%20(320).mp3",
            fileName = "mf_water_06.mp3",
            accent = Color(0xFF6BBFE0),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_07",
            title = "موج ملایم دریا و صدای پرندگان",
            subtitle = "صبح آرام در کنار ساحل",
            durationLabel = "متوسط",
            sizeMb = 6.5,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2011%20Musics-Fa.mp3",
            fileName = "mf_water_07.mp3",
            accent = Color(0xFF77C8DC),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_08",
            title = "صدای چشمه خروشان",
            subtitle = "جوشش زلال آب کوهستان",
            durationLabel = "متوسط",
            sizeMb = 5.7,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2022%20Musics-Fa.mp3",
            fileName = "mf_water_08.mp3",
            accent = Color(0xFF5DC4BA),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_09",
            title = "رود جاری و روان",
            subtitle = "حرکت نرم آب روی سنگ‌ریزه‌ها",
            durationLabel = "متوسط",
            sizeMb = 3.4,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2021%20Musics-Fa.mp3",
            fileName = "mf_water_09.mp3",
            accent = Color(0xFF69C5D2),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_10",
            title = "رودخانه پرآب و روان",
            subtitle = "مناسب برای آرام‌سازی ذهن",
            durationLabel = "متوسط",
            sizeMb = 5.0,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2020%20Musics-Fa.mp3",
            fileName = "mf_water_10.mp3",
            accent = Color(0xFF59B6CE),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_11",
            title = "آواز پرندگان کنار رود",
            subtitle = "همنوایی آب و پرندگان صبحگاهی",
            durationLabel = "متوسط",
            sizeMb = 3.3,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2018%20Musics-Fa.mp3",
            fileName = "mf_water_11.mp3",
            accent = Color(0xFF8CC69B),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        NatureTrack(
            id = "mf_water_12",
            title = "صدای پرنده‌ها و رودخانه جاری",
            subtitle = "جلسه طولانی مدیتیشن و ریلکس",
            durationLabel = "طولانی",
            sizeMb = 27.2,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2016%20Musics-Fa.mp3",
            fileName = "mf_water_12.mp3",
            accent = Color(0xFF81CFA9),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        NatureTrack(
            id = "mf_water_13",
            title = "۱ ساعت صدای آب بدون موزیک",
            subtitle = "جریان پیوسته برای خواب و تمرکز",
            durationLabel = "۱ ساعت",
            sizeMb = 83.0,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2014%20Musics-Fa.mp3",
            fileName = "mf_water_13.mp3",
            accent = Color(0xFF6AD0D0),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_14",
            title = "رودخانه جاری",
            subtitle = "آرامش و سکوت در کنار بستر رود",
            durationLabel = "متوسط",
            sizeMb = 3.7,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2019%20Musics-Fa.mp3",
            fileName = "mf_water_14.mp3",
            accent = Color(0xFF56BDD4),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_15",
            title = "صدای موج دریا",
            subtitle = "برخورد ریتمیک امواج با ساحل",
            durationLabel = "متوسط",
            sizeMb = 5.9,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%203%20Musics-Fa.mp3",
            fileName = "mf_water_15.mp3",
            accent = Color(0xFF6BB2DC),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_16",
            title = "آواز پرنده‌ها و صدای آبشار",
            subtitle = "طراوت دره و جنگل سرسبز",
            durationLabel = "متوسط",
            sizeMb = 3.1,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2017%20Musics-Fa.mp3",
            fileName = "mf_water_16.mp3",
            accent = Color(0xFF83C9A3),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        NatureTrack(
            id = "mf_water_17",
            title = "امواج دریا و صدای مرغ دریایی",
            subtitle = "فضای باز ساحلی برای آرامش",
            durationLabel = "متوسط",
            sizeMb = 6.5,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2013%20Musics-Fa.mp3",
            fileName = "mf_water_17.mp3",
            accent = Color(0xFF79BCE5),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_18",
            title = "امواج ملایم دریا همراه موزیک",
            subtitle = "ترکیب آرام‌بخش موسیقی و دریا",
            durationLabel = "طولانی",
            sizeMb = 23.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2024%20Musics-Fa.mp3",
            fileName = "mf_water_18.mp3",
            accent = Color(0xFFA99FF0),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_19",
            title = "رعد و برق و امواج خروشان",
            subtitle = "طوفان آرامش‌بخش ساحلی در دوردست",
            durationLabel = "متوسط",
            sizeMb = 4.6,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2010%20Musics-Fa.mp3",
            fileName = "mf_water_19.mp3",
            accent = Color(0xFF8EA8D8),
            coverRes = R.drawable.img_day_desert_1798555497260
        ),
        NatureTrack(
            id = "mf_water_20",
            title = "امواج متلاطم دریا با پیانو",
            subtitle = "همنوایی احساسی پیانو و اقیانوس",
            durationLabel = "متوسط",
            sizeMb = 5.7,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%2012%20Musics-Fa.mp3",
            fileName = "mf_water_20.mp3",
            accent = Color(0xFFB39EE8),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_21",
            title = "موج‌های ملایم دریا",
            subtitle = "ریتم نرم و آرامش‌بخش تنفس",
            durationLabel = "متوسط",
            sizeMb = 6.0,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%209%20Musics-Fa.mp3",
            fileName = "mf_water_21.mp3",
            accent = Color(0xFF6BC4DE),
            coverRes = R.drawable.img_day_ocean_1798555496383
        ),
        NatureTrack(
            id = "mf_water_22",
            title = "صدای آبشار و رودخانه جاری",
            subtitle = "ترکیب پرقدرت ریزش و جریان آب",
            durationLabel = "متوسط",
            sizeMb = 5.0,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Siund%20Of%20Water%202%20Musics-Fa.mp3",
            fileName = "mf_water_22.mp3",
            accent = Color(0xFF56B7CF),
            coverRes = R.drawable.img_day_river_1798555499881
        ),
        NatureTrack(
            id = "mf_water_23",
            title = "جریان ملایم آب و پرنده کوچک",
            subtitle = "سکوت دلنشین باغ و چشمه",
            durationLabel = "متوسط",
            sizeMb = 3.1,
            streamUrl = "https://dls.musics-fa.com/song/alibz/1403/Unknown%20Artist%20-%20Nature%20Song%2010%20(320).mp3",
            fileName = "mf_water_23.mp3",
            accent = Color(0xFF8CC69B),
            coverRes = R.drawable.img_day_forest_meadow_1798555498473
        ),
        NatureTrack(
            id = "mf_water_24",
            title = "صدای مرغ‌های دریایی کنار دریا",
            subtitle = "ساحل روشن و نسیم آرام دریا",
            durationLabel = "متوسط",
            sizeMb = 5.8,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%208%20Musics-Fa.mp3",
            fileName = "mf_water_24.mp3",
            accent = Color(0xFFE6B873),
            coverRes = R.drawable.img_day_desert_1798555497260
        ),
        NatureTrack(
            id = "mf_water_25",
            title = "صدای امواج دریا",
            subtitle = "صدای پیوسته ساحل برای تمرکز",
            durationLabel = "متوسط",
            sizeMb = 4.1,
            streamUrl = "https://dls.musics-fa.com/song/alibz/2025/12/Musicfa%20-%20Sound%20Of%20Water%20Musics-Fa.mp3",
            fileName = "mf_water_25.mp3",
            accent = Color(0xFF6AB2D8),
            coverRes = R.drawable.img_day_ocean_1798555496383
        )
    )

    private val seaIds = setOf(
        "mf_water_03", "mf_water_04", "mf_water_06", "mf_water_07", "mf_water_15",
        "mf_water_17", "mf_water_18", "mf_water_19", "mf_water_20", "mf_water_21",
        "mf_water_24", "mf_water_25"
    )

    private val musicIds = setOf("mf_water_04", "mf_water_18", "mf_water_20")

    fun filterTracks(filter: MeditationFilter, query: String): List<NatureTrack> {
        val q = query.trim()
        return tracks.filter { track ->
            val filterMatch = when (filter) {
                MeditationFilter.ALL -> true
                MeditationFilter.WATER -> track.id !in seaIds
                MeditationFilter.SEA -> track.id in seaIds
                MeditationFilter.MUSIC -> track.id in musicIds
                MeditationFilter.LONG -> track.sizeMb >= 20.0
            }
            val queryMatch = q.isEmpty() ||
                track.title.contains(q, ignoreCase = true) ||
                track.subtitle.contains(q, ignoreCase = true)
            filterMatch && queryMatch
        }
    }

    val byId: Map<String, NatureTrack> = tracks.associateBy { it.id }
}
