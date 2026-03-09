package com.soma.cultagent.config

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.soma.cultagent.model.WorkoutType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek

// ----------------------------
// Data classes
// ----------------------------

data class DaySchedule(
    val workoutType: WorkoutType,
    val slotTime: String
)

data class OverrideBooking(
    val workoutType: WorkoutType,
    val slotTime: String
)

// ----------------------------
// ScheduleStore
// ----------------------------

object ScheduleStore {

    private val gson = Gson()

    // DataStore keys
    private val KEY_WEEKLY_SCHEDULE = stringPreferencesKey("weekly_schedule")
    private val KEY_OVERRIDE = stringPreferencesKey("override_booking")
    private val KEY_AGENT_ENABLED = booleanPreferencesKey("agent_enabled")

    // ----------------------------
    // Default schedule
    // Mon–Thu: HRX 7:00 AM
    // Fri:     HRX 8:00 AM
    // Sat:     Max Strength 8:00 AM
    // Sun:     Recovery 9:00 AM
    // ----------------------------

    val DEFAULT_SCHEDULE: Map<DayOfWeek, DaySchedule> = mapOf(
        DayOfWeek.MONDAY    to DaySchedule(WorkoutType.HRX,          "7:00 AM"),
        DayOfWeek.TUESDAY   to DaySchedule(WorkoutType.HRX,          "7:00 AM"),
        DayOfWeek.WEDNESDAY to DaySchedule(WorkoutType.HRX,          "7:00 AM"),
        DayOfWeek.THURSDAY  to DaySchedule(WorkoutType.HRX,          "7:00 AM"),
        DayOfWeek.FRIDAY    to DaySchedule(WorkoutType.HRX,          "8:00 AM"),
        DayOfWeek.SATURDAY  to DaySchedule(WorkoutType.MAX_STRENGTH,  "8:00 AM"),
        DayOfWeek.SUNDAY    to DaySchedule(WorkoutType.RECOVERY,      "9:00 AM")
    )

    // ----------------------------
    // Weekly Schedule
    // ----------------------------

    fun getWeeklyScheduleFlow(context: Context): Flow<Map<DayOfWeek, DaySchedule>> {
        return context.dataStore.data.map { prefs ->
            val json = prefs[KEY_WEEKLY_SCHEDULE]
            if (json.isNullOrEmpty()) {
                DEFAULT_SCHEDULE
            } else {
                deserializeSchedule(json) ?: DEFAULT_SCHEDULE
            }
        }
    }

    suspend fun saveWeeklySchedule(
        context: Context,
        schedule: Map<DayOfWeek, DaySchedule>
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WEEKLY_SCHEDULE] = serializeSchedule(schedule)
        }
    }

    suspend fun resetToDefault(context: Context) {
        saveWeeklySchedule(context, DEFAULT_SCHEDULE)
    }

    // ----------------------------
    // Override Booking
    // ----------------------------

    fun getOverrideFlow(context: Context): Flow<OverrideBooking?> {
        return context.dataStore.data.map { prefs ->
            val json = prefs[KEY_OVERRIDE]
            if (json.isNullOrEmpty()) null
            else gson.fromJson(json, OverrideBooking::class.java)
        }
    }

    suspend fun saveOverride(context: Context, override: OverrideBooking) {
        context.dataStore.edit { prefs ->
            prefs[KEY_OVERRIDE] = gson.toJson(override)
        }
    }

    suspend fun clearOverride(context: Context) {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_OVERRIDE)
        }
    }

    // ----------------------------
    // Agent ON/OFF
    // ----------------------------

    fun getAgentEnabledFlow(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[KEY_AGENT_ENABLED] ?: true  // ON by default
        }
    }

    suspend fun setAgentEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AGENT_ENABLED] = enabled
        }
    }

    // ----------------------------
    // Strategy Resolver
    // Priority: Override > Weekly Schedule > Default
    // targetDate = today + 4 days
    // ----------------------------

    suspend fun resolveBookingPlan(context: Context): Triple<WorkoutType, String, String> {

        val targetDate = java.time.LocalDate.now().plusDays(4)
        val targetDay = targetDate.dayOfWeek
        val dateLabel = targetDate.format(
            java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy")
        )

        // Use .first() — takes one emission and returns immediately
        // .collect{} blocks forever on DataStore flows

        // 1. Check override first
        val override = getOverrideFlow(context).first()

        if (override != null) {
            return Triple(override.workoutType, override.slotTime, dateLabel)
        }

        // 2. Fall back to weekly schedule
        val schedule = getWeeklyScheduleFlow(context).first()

        val daySchedule = schedule[targetDay] ?: DEFAULT_SCHEDULE[targetDay]!!

        return Triple(daySchedule.workoutType, daySchedule.slotTime, dateLabel)
    }

    // ----------------------------
    // Serialization helpers
    // Store DayOfWeek as its name string for safe JSON roundtrip
    // ----------------------------

    private fun serializeSchedule(schedule: Map<DayOfWeek, DaySchedule>): String {
        val stringKeyMap = schedule.mapKeys { it.key.name }
        return gson.toJson(stringKeyMap)
    }

    private fun deserializeSchedule(json: String): Map<DayOfWeek, DaySchedule>? {
        return try {
            val type = object : TypeToken<Map<String, DaySchedule>>() {}.type
            val stringKeyMap: Map<String, DaySchedule> = gson.fromJson(json, type)
            stringKeyMap.mapKeys { DayOfWeek.valueOf(it.key) }
        } catch (_: Exception) {
            null
        }
    }
}