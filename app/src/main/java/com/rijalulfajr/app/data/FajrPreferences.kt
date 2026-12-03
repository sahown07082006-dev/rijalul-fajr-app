package com.rijalulfajr.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class FajrPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadChallengeState(today: LocalDate = LocalDate.now()): ChallengeState {
        val raw = prefs.getString(KEY_COMPLETED_DATES, "[]") ?: "[]"
        val dateSet = linkedSetOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val value = arr.optString(i)
                if (value.isNotBlank()) {
                    dateSet.add(value)
                }
            }
        } catch (_: Exception) {
            // Ignore malformed JSON and fallback to empty set
        }

        val sortedDates = dateSet.sorted()
        val parsedDates = sortedDates.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
        val todayStr = today.toString()
        val isCheckedToday = todayStr in dateSet

        val currentStreak = computeCurrentStreak(parsedDates, today)
        val storedBest = prefs.getInt(KEY_BEST_STREAK, 0)
        val computedBest = maxOf(storedBest, computeMaxStreak(parsedDates), currentStreak)
        if (computedBest != storedBest) {
            prefs.edit().putInt(KEY_BEST_STREAK, computedBest).apply()
        }

        return ChallengeState(
            completedDates = sortedDates,
            currentStreak = currentStreak,
            bestStreak = computedBest,
            isCheckedInToday = isCheckedToday
        )
    }

    fun saveCompletedDates(dates: Set<String>) {
        val sorted = dates.sorted()
        val arr = JSONArray()
        sorted.forEach { arr.put(it) }
        prefs.edit().putString(KEY_COMPLETED_DATES, arr.toString()).apply()
    }

    fun resetChallenge() {
        prefs.edit()
            .remove(KEY_COMPLETED_DATES)
            .putInt(KEY_BEST_STREAK, 0)
            .apply()
    }

    fun loadDailyPrayers(today: LocalDate = LocalDate.now()): DailyPrayersState {
        val todayStr = today.toString()
        val savedDate = prefs.getString(KEY_PRAYERS_DATE, null)
        if (savedDate != todayStr) {
            val fresh = DailyPrayersState(date = todayStr)
            saveDailyPrayers(fresh)
            return fresh
        }

        val raw = prefs.getString(KEY_PRAYERS_MAP, "{}") ?: "{}"
        val statusMap = PrayerType.entries.associateWith { PrayerStatus.PENDING }.toMutableMap()
        try {
            val obj = JSONObject(raw)
            for (prayer in PrayerType.entries) {
                val statusName = obj.optString(prayer.name, PrayerStatus.PENDING.name)
                val parsed = runCatching { PrayerStatus.valueOf(statusName) }
                    .getOrDefault(PrayerStatus.PENDING)
                statusMap[prayer] = parsed
            }
        } catch (_: Exception) {
            // Keep default pending map
        }

        return DailyPrayersState(date = todayStr, statuses = statusMap)
    }

    fun saveDailyPrayers(state: DailyPrayersState) {
        val obj = JSONObject()
        state.statuses.forEach { (prayer, status) ->
            obj.put(prayer.name, status.name)
        }
        prefs.edit()
            .putString(KEY_PRAYERS_DATE, state.date)
            .putString(KEY_PRAYERS_MAP, obj.toString())
            .apply()
    }

    fun loadCompanions(): List<CompanionMember> {
        val raw = prefs.getString(KEY_COMPANIONS, "[]") ?: "[]"
        val list = mutableListOf<CompanionMember>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val name = obj.optString("name")
                if (id.isNotBlank() && name.isNotBlank()) {
                    list.add(
                        CompanionMember(
                            id = id,
                            name = name,
                            relation = obj.optString("relation", "পরিবার"),
                            fajrCount = obj.optInt("fajrCount", 0).coerceAtLeast(0),
                            lastIncrementDate = obj.optString("lastIncrementDate").ifBlank { null }
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Ignore malformed JSON
        }
        return list.sortedWith(compareByDescending<CompanionMember> { it.fajrCount }.thenBy { it.name })
    }

    fun saveCompanions(members: List<CompanionMember>) {
        val arr = JSONArray()
        members.forEach { member ->
            val obj = JSONObject().apply {
                put("id", member.id)
                put("name", member.name)
                put("relation", member.relation)
                put("fajrCount", member.fajrCount)
                put("lastIncrementDate", member.lastIncrementDate ?: "")
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_COMPANIONS, arr.toString()).apply()
    }

    fun loadAlarmSettings(): AlarmSettings {
        return AlarmSettings(
            enabled = prefs.getBoolean(KEY_ALARM_ENABLED, false),
            hour = prefs.getInt(KEY_ALARM_HOUR, 4).coerceIn(0, 23),
            minute = prefs.getInt(KEY_ALARM_MINUTE, 30).coerceIn(0, 59)
        )
    }

    fun saveAlarmSettings(settings: AlarmSettings) {
        prefs.edit()
            .putBoolean(KEY_ALARM_ENABLED, settings.enabled)
            .putInt(KEY_ALARM_HOUR, settings.hour)
            .putInt(KEY_ALARM_MINUTE, settings.minute)
            .apply()
    }

    private fun computeCurrentStreak(dates: Set<LocalDate>, today: LocalDate): Int {
        if (dates.isEmpty()) return 0
        var cursor = when {
            today in dates -> today
            today.minusDays(1) in dates -> today.minusDays(1)
            else -> return 0
        }
        var streak = 0
        while (cursor in dates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    private fun computeMaxStreak(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        val sorted = dates.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1].plusDays(1)) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    companion object {
        private const val PREFS_NAME = "rijalul_fajr_prefs"
        private const val KEY_COMPLETED_DATES = "completed_dates_json"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_PRAYERS_DATE = "daily_prayers_date"
        private const val KEY_PRAYERS_MAP = "daily_prayers_map"
        private const val KEY_COMPANIONS = "companions_json"
        private const val KEY_ALARM_ENABLED = "alarm_enabled"
        private const val KEY_ALARM_HOUR = "alarm_hour"
        private const val KEY_ALARM_MINUTE = "alarm_minute"
    }
}
