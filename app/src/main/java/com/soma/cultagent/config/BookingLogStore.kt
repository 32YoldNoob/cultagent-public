package com.soma.cultagent.config

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.soma.cultagent.model.BookingLog
import com.soma.cultagent.model.BookingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object BookingLogStore {

    private val gson = Gson()
    private val KEY_LOGS = stringPreferencesKey("booking_logs")

    // Max logs to keep — oldest are dropped beyond this
    private const val MAX_LOGS = 30

    // ----------------------------
    // Read logs — newest first
    // ----------------------------

    fun getLogsFlow(context: Context): Flow<List<BookingLog>> {
        return context.dataStore.data.map { prefs ->
            val json = prefs[KEY_LOGS]
            if (json.isNullOrEmpty()) emptyList()
            else deserializeLogs(json) ?: emptyList()
        }
    }

    // ----------------------------
    // Write a new log entry
    // ----------------------------

    suspend fun addLog(context: Context, log: BookingLog) {
        context.dataStore.edit { prefs ->
            val existing = run {
                val json = prefs[KEY_LOGS]
                if (json.isNullOrEmpty()) mutableListOf()
                else deserializeLogs(json)?.toMutableList() ?: mutableListOf()
            }

            // Insert newest at front
            existing.add(0, log)

            // Cap at MAX_LOGS
            val trimmed = if (existing.size > MAX_LOGS) {
                existing.take(MAX_LOGS)
            } else {
                existing
            }

            prefs[KEY_LOGS] = gson.toJson(trimmed)
        }
    }

    // ----------------------------
    // Convenience helpers called from BookingConfirmation
    // ----------------------------

    suspend fun logSuccess(context: Context, workoutType: String, slotTime: String, date: String) {
        addLog(
            context,
            BookingLog(
                date = date,
                workoutType = workoutType,
                slotTime = slotTime,
                status = BookingStatus.SUCCESS
            )
        )
    }

    suspend fun logWaitlisted(context: Context, workoutType: String, slotTime: String, date: String) {
        addLog(
            context,
            BookingLog(
                date = date,
                workoutType = workoutType,
                slotTime = slotTime,
                status = BookingStatus.WAITLISTED
            )
        )
    }

    suspend fun logFailed(context: Context, workoutType: String, slotTime: String, date: String, reason: String) {
        addLog(
            context,
            BookingLog(
                date = date,
                workoutType = workoutType,
                slotTime = slotTime,
                status = BookingStatus.FAILED,
                failureReason = reason
            )
        )
    }

    // ----------------------------
    // Serialization
    // ----------------------------

    private fun deserializeLogs(json: String): List<BookingLog>? {
        return try {
            val type = object : TypeToken<List<BookingLog>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            null
        }
    }
}