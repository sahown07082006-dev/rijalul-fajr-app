package com.rijalulfajr.app.data

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

enum class RankTier(
    val titleBn: String,
    val subtitleBn: String,
    val minDays: Int,
    val nextMilestone: Int?
) {
    NOBIN(
        titleBn = "নবীন",
        subtitleBn = "ভোরের আলোয় প্রথম পদক্ষেপ",
        minDays = 0,
        nextMilestone = 7
    ),
    BHORER_SATHI(
        titleBn = "ভোরের সাথী",
        subtitleBn = "নিয়মিত ভোরের যাত্রী",
        minDays = 7,
        nextMilestone = 20
    ),
    FAJRER_SOINIK(
        titleBn = "ফজরের সৈনিক",
        subtitleBn = "দৃঢ় সংকল্পের অভিযাত্রী",
        minDays = 20,
        nextMilestone = 40
    ),
    RIJALUL_FAJR(
        titleBn = "রিজালুল ফজর",
        subtitleBn = "৪০ দিনের আলোকিত বিজয়ী",
        minDays = 40,
        nextMilestone = null
    );

    companion object {
        fun fromDays(days: Int): RankTier = when {
            days >= 40 -> RIJALUL_FAJR
            days >= 20 -> FAJRER_SOINIK
            days >= 7 -> BHORER_SATHI
            else -> NOBIN
        }
    }
}

enum class PrayerType(
    val nameBn: String,
    val subtitleBn: String
) {
    FAJR("ফজর", "সুবহে সাদিক থেকে সূর্যোদয়"),
    DHUHR("যোহর", "দুপুরের সূর্য ঢলার পর"),
    ASR("আসর", "বিকেলের ছায়ার সময়"),
    MAGHRIB("মাগরিব", "সূর্যাস্তের পরপরই"),
    ISHA("এশা", "রাতের প্রশান্ত সময়")
}

enum class PrayerStatus(val labelBn: String) {
    JAMAAT("জামাত"),
    ALONE("একাকী"),
    PENDING("বাকি")
}

data class ChallengeState(
    val completedDates: List<String> = emptyList(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isCheckedInToday: Boolean = false
) {
    val totalDays: Int get() = completedDates.size
    val litLampsCount: Int get() = totalDays.coerceIn(0, 40)
    val rank: RankTier get() = RankTier.fromDays(totalDays)
}

data class DailyPrayersState(
    val date: String = LocalDate.now().toString(),
    val statuses: Map<PrayerType, PrayerStatus> = PrayerType.entries.associateWith { PrayerStatus.PENDING }
) {
    val completedCount: Int
        get() = statuses.values.count { it != PrayerStatus.PENDING }

    val jamaatCount: Int
        get() = statuses.values.count { it == PrayerStatus.JAMAAT }
}

data class CompanionMember(
    val id: String,
    val name: String,
    val relation: String,
    val fajrCount: Int,
    val lastIncrementDate: String? = null
)

data class AlarmSettings(
    val enabled: Boolean = false,
    val hour: Int = 4,
    val minute: Int = 30
)

data class FajrInspiration(
    val id: Int,
    val sourceTypeBn: String,
    val textBn: String,
    val referenceBn: String
)

object FajrInspirationsRepository {
    val items: List<FajrInspiration> = listOf(
        FajrInspiration(
            id = 1,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "যে ব্যক্তি ফজরের নামাজ জামাতে আদায় করল, সে যেন সারারাত দাঁড়িয়ে নফল নামাজ পড়ল।",
            referenceBn = "সহীহ মুসলিম"
        ),
        FajrInspiration(
            id = 2,
            sourceTypeBn = "আল-কুরআন",
            textBn = "আর ফজরের সময় কুরআন তিলাওয়াত কায়েম রাখো। নিশ্চয়ই ফজরের কুরআন তিলাওয়াতে (ফেরেশতাদের) উপস্থিতি ঘটে।",
            referenceBn = "সূরা বনি ইসরাঈল, আয়াত ৭৮"
        ),
        FajrInspiration(
            id = 3,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "যে ব্যক্তি ফজরের নামাজ পড়ে, সে সারাদিন আল্লাহর জিম্মায় ও নিরাপত্তায় থাকে।",
            referenceBn = "সহীহ মুসলিম"
        ),
        FajrInspiration(
            id = 4,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "দুটি শীতল সময়ের নামাজ (ফজর ও আসর) যে নিয়মিত আদায় করবে, সে জান্নাতে প্রবেশ করবে।",
            referenceBn = "সহীহ বুখারী ও মুসলিম"
        ),
        FajrInspiration(
            id = 5,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "অন্ধকারে যারা মসজিদে যাতায়াত করে, তাদেরকে কিয়ামতের দিন পরিপূর্ণ নূরের সুসংবাদ দাও।",
            referenceBn = "সুনানে আবু দাউদ ও তিরমিযী"
        ),
        FajrInspiration(
            id = 6,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "ফজরের দুই রাকাত সুন্নত দুনিয়া ও তার ভেতরের সবকিছুর চেয়েও উত্তম।",
            referenceBn = "সহীহ মুসলিম"
        ),
        FajrInspiration(
            id = 7,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "রাত ও দিনের ফেরেশতাগণ ফজর ও আসরের নামাজের সময় একত্রিত হন এবং ফজর আদায়কারীর জন্য সাক্ষ্য দেন।",
            referenceBn = "সহীহ বুখারী"
        ),
        FajrInspiration(
            id = 8,
            sourceTypeBn = "হাদীস শরীফ",
            textBn = "আল্লাহর নিকট সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা পরিমাণে কম হয়।",
            referenceBn = "সহীহ বুখারী ও মুসলিম"
        )
    )

    fun dailyInspiration(date: LocalDate = LocalDate.now()): FajrInspiration {
        val index = ((date.dayOfYear - 1).coerceAtLeast(0)) % items.size
        return items[index]
    }
}

object BengaliFormat {
    private val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

    fun toBengaliDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(digits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTimeBn(hour24: Int, minute: Int): String {
        val period = when (hour24) {
            in 0..3 -> "রাত"
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..14 -> "দুপুর"
            in 15..17 -> "বিকেল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val hh = hour12.toString().padStart(2, '0')
        val mm = minute.toString().padStart(2, '0')
        return "$period ${toBengaliDigits(hh)}:${toBengaliDigits(mm)}"
    }

    fun formatTodayBn(date: LocalDate = LocalDate.now()): String {
        val monthsBn = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val daysBn = mapOf(
            "MONDAY" to "সোমবার",
            "TUESDAY" to "মঙ্গলবার",
            "WEDNESDAY" to "বুধবার",
            "THURSDAY" to "বৃহস্পতিবার",
            "FRIDAY" to "শুক্রবার",
            "SATURDAY" to "শনিবার",
            "SUNDAY" to "রবিবার"
        )
        val dayName = daysBn[date.dayOfWeek.name] ?: date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        val monthName = monthsBn[(date.monthValue - 1).coerceIn(0, 11)]
        return "$dayName, ${toBengaliDigits(date.dayOfMonth)} $monthName ${toBengaliDigits(date.year)}"
    }
}
