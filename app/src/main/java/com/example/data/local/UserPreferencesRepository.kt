package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "disaster_shield_prefs")

data class UserPrefs(
    val offlineModeEnabled: Boolean = false,
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val locationLabel: String = "New Delhi (Default)",
    val hasLiveGps: Boolean = false,
    val lastSyncMs: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode_enabled")
        val LATITUDE = doublePreferencesKey("user_latitude")
        val LONGITUDE = doublePreferencesKey("user_longitude")
        val LOCATION_LABEL = stringPreferencesKey("location_label")
        val HAS_LIVE_GPS = booleanPreferencesKey("has_live_gps")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
    }

    val userPrefs: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            offlineModeEnabled = prefs[Keys.OFFLINE_MODE] ?: false,
            latitude = prefs[Keys.LATITUDE] ?: 28.6139,
            longitude = prefs[Keys.LONGITUDE] ?: 77.2090,
            locationLabel = prefs[Keys.LOCATION_LABEL] ?: "New Delhi (Default)",
            hasLiveGps = prefs[Keys.HAS_LIVE_GPS] ?: false,
            lastSyncMs = prefs[Keys.LAST_SYNC_MS] ?: 0L
        )
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OFFLINE_MODE] = enabled
        }
    }

    suspend fun updateLocation(lat: Double, lon: Double, label: String, isLiveGps: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lon
            prefs[Keys.LOCATION_LABEL] = label
            prefs[Keys.HAS_LIVE_GPS] = isLiveGps
        }
    }

    suspend fun updateLastSync(timestampMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MS] = timestampMs
        }
    }
}
