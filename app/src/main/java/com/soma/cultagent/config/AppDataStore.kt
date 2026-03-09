package com.soma.cultagent.config

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// Single shared DataStore instance for the entire app
// Both ScheduleStore and BookingLogStore use this
val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "cult_agent_prefs")