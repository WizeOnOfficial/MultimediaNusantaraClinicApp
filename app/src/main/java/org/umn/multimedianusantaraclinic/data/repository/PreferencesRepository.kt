package org.umn.multimedianusantaraclinic.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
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
    }

    // Reactive stream: emits false on fresh install, true after onboarding finishes
    val hasSeenIntro: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.HAS_SEEN_INTRO] ?: false
        }

    // Transactional write: safely persists the flag on Dispatchers.IO
    suspend fun setHasSeenIntro(seen: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.HAS_SEEN_INTRO] = seen
        }
    }
}