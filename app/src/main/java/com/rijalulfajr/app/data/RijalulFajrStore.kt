package com.rijalulfajr.app.data

import android.content.Context
import com.rijalulfajr.app.alarm.FajrAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

data class RijalulFajrUiState(
    val challenge: ChallengeState = ChallengeState(),
    val dailyPrayers: DailyPrayersState = DailyPrayersState(),
    val companions: List<CompanionMember> = emptyList(),
    val alarmSettings: AlarmSettings = AlarmSettings(),
    val inspirationIndex: Int = 0
)

class RijalulFajrStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = FajrPreferences(appContext)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<RijalulFajrUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): RijalulFajrUiState {
        val today = LocalDate.now()
        val initialInspirationIdx = ((today.dayOfYear - 1).coerceAtLeast(0)) % FajrInspirationsRepository.items.size
        return RijalulFajrUiState(
            challenge = prefs.loadChallengeState(today),
            dailyPrayers = prefs.loadDailyPrayers(today),
            companions = prefs.loadCompanions(),
            alarmSettings = prefs.loadAlarmSettings(),
            inspirationIndex = initialInspirationIdx
        )
    }

    fun refreshForToday() {
        val today = LocalDate.now()
        _uiState.update { state ->
            state.copy(
                challenge = prefs.loadChallengeState(today),
                dailyPrayers = prefs.loadDailyPrayers(today)
            )
        }
    }

    fun toggleTodayFajrCheckIn() {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val currentDates = _uiState.value.challenge.completedDates.toMutableSet()
        val checkingIn = todayStr !in currentDates

        if (checkingIn) {
            currentDates.add(todayStr)
        } else {
            currentDates.remove(todayStr)
        }
        prefs.saveCompletedDates(currentDates)

        // Sync today's Fajr status in the 5-prayer tracker for cohesive UX
        val currentPrayers = prefs.loadDailyPrayers(today)
        val updatedStatuses = currentPrayers.statuses.toMutableMap()
        if (checkingIn) {
            updatedStatuses[PrayerType.FAJR] = PrayerStatus.JAMAAT
        } else if (updatedStatuses[PrayerType.FAJR] == PrayerStatus.JAMAAT) {
            updatedStatuses[PrayerType.FAJR] = PrayerStatus.PENDING
        }
        val updatedPrayers = currentPrayers.copy(statuses = updatedStatuses)
        prefs.saveDailyPrayers(updatedPrayers)

        _uiState.update { state ->
            state.copy(
                challenge = prefs.loadChallengeState(today),
                dailyPrayers = updatedPrayers
            )
        }
    }

    fun resetChallenge() {
        val today = LocalDate.now()
        prefs.resetChallenge()
        _uiState.update { state ->
            state.copy(challenge = prefs.loadChallengeState(today))
        }
    }

    fun nextInspiration() {
        _uiState.update { state ->
            val next = (state.inspirationIndex + 1) % FajrInspirationsRepository.items.size
            state.copy(inspirationIndex = next)
        }
    }

    fun updatePrayerStatus(prayer: PrayerType, status: PrayerStatus) {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val currentPrayers = prefs.loadDailyPrayers(today)
        val updatedStatuses = currentPrayers.statuses.toMutableMap()
        updatedStatuses[prayer] = status
        val updatedPrayers = currentPrayers.copy(statuses = updatedStatuses)
        prefs.saveDailyPrayers(updatedPrayers)

        // If Fajr is marked as JAMAAT, automatically record today's 40-day check-in
        if (prayer == PrayerType.FAJR) {
            val currentDates = _uiState.value.challenge.completedDates.toMutableSet()
            if (status == PrayerStatus.JAMAAT) {
                currentDates.add(todayStr)
                prefs.saveCompletedDates(currentDates)
            }
        }

        _uiState.update { state ->
            state.copy(
                challenge = prefs.loadChallengeState(today),
                dailyPrayers = updatedPrayers
            )
        }
    }

    fun addCompanion(name: String, relation: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val cleanRelation = relation.trim().ifEmpty { "পরিবার" }

        val updated = _uiState.value.companions + CompanionMember(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            relation = cleanRelation,
            fajrCount = 0
        )
        saveAndEmitCompanions(updated)
    }

    fun adjustCompanionCount(id: String, delta: Int) {
        val todayStr = LocalDate.now().toString()
        val updated = _uiState.value.companions.map { member ->
            if (member.id == id) {
                val newCount = (member.fajrCount + delta).coerceAtLeast(0)
                member.copy(
                    fajrCount = newCount,
                    lastIncrementDate = if (delta > 0) todayStr else member.lastIncrementDate
                )
            } else {
                member
            }
        }
        saveAndEmitCompanions(updated)
    }

    fun removeCompanion(id: String) {
        val updated = _uiState.value.companions.filterNot { it.id == id }
        saveAndEmitCompanions(updated)
    }

    private fun saveAndEmitCompanions(members: List<CompanionMember>) {
        val sorted = members.sortedWith(
            compareByDescending<CompanionMember> { it.fajrCount }.thenBy { it.name }
        )
        prefs.saveCompanions(sorted)
        _uiState.update { it.copy(companions = sorted) }
    }

    fun setAlarmEnabled(enabled: Boolean) {
        val updated = _uiState.value.alarmSettings.copy(enabled = enabled)
        prefs.saveAlarmSettings(updated)
        if (enabled) {
            FajrAlarmScheduler.scheduleDailyAlarm(appContext, updated.hour, updated.minute)
        } else {
            FajrAlarmScheduler.cancelAlarm(appContext)
        }
        _uiState.update { it.copy(alarmSettings = updated) }
    }

    fun setAlarmTime(hour: Int, minute: Int, autoEnable: Boolean = true) {
        val current = _uiState.value.alarmSettings
        val shouldEnable = if (autoEnable) true else current.enabled
        val updated = AlarmSettings(enabled = shouldEnable, hour = hour, minute = minute)
        prefs.saveAlarmSettings(updated)
        if (shouldEnable) {
            FajrAlarmScheduler.scheduleDailyAlarm(appContext, updated.hour, updated.minute)
        }
        _uiState.update { it.copy(alarmSettings = updated) }
    }
}
