package org.umn.multimedianusantaraclinic.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
        val GENERAL_NOTIFICATIONS = booleanPreferencesKey("general_notifications_enabled")
        val NOTIFIED_TRANSITIONS = stringSetPreferencesKey("notified_activity_transitions")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    private val safeData: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }

    val hasSeenIntro: Flow<Boolean> = safeData.map { prefs ->
        prefs[Keys.HAS_SEEN_INTRO] ?: false
    }

    val generalNotificationsEnabled: Flow<Boolean> = safeData.map { prefs ->
        prefs[Keys.GENERAL_NOTIFICATIONS] ?: true
    }

    val isDarkTheme: Flow<Boolean> = safeData.map { prefs ->
        prefs[Keys.DARK_THEME] ?: false
    }

    suspend fun setHasSeenIntro(seen: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_INTRO] = seen
        }
    }

    suspend fun setGeneralNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.GENERAL_NOTIFICATIONS] = enabled
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun tryClaimNotificationTransition(transitionKey: String): Boolean {
        var claimed = false
        dataStore.edit { prefs ->
            val existing = prefs[Keys.NOTIFIED_TRANSITIONS] ?: emptySet()
            if (transitionKey !in existing) {
                claimed = true
                prefs[Keys.NOTIFIED_TRANSITIONS] = (existing.toList().takeLast(49) + transitionKey).toSet()
            }
        }
        return claimed
    }
}