package com.jacqulin.calcalc.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UiPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val PROFILE_HINT_DISMISSED_KEY = booleanPreferencesKey("profile_hint_dismissed")
        val AI_SETTINGS_HINT_DISMISSED_KEY = booleanPreferencesKey("ai_settings_hint_dismissed")
    }

    suspend fun dismissProfileHint() {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.PROFILE_HINT_DISMISSED_KEY] = true
        }
    }

    suspend fun isProfileHintDismissed(): Boolean {
        val preferences = dataStore.data.first()
        return preferences[PreferencesKeys.PROFILE_HINT_DISMISSED_KEY] ?: false
    }

    suspend fun dismissAiSettingsHint() {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.AI_SETTINGS_HINT_DISMISSED_KEY] = true
        }
    }

    suspend fun isAiSettingsHintDismissed(): Boolean {
        val preferences = dataStore.data.first()
        return preferences[PreferencesKeys.AI_SETTINGS_HINT_DISMISSED_KEY] ?: false
    }
}
