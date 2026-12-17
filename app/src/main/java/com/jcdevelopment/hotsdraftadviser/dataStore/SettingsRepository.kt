package com.jcdevelopment.hotsdraftadviser.dataStore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Extension Property für den Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    private val context: Context
) {
    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("selected_language")
        val KEEP_SCREEN_ON_KEY = booleanPreferencesKey("keep_screen_on")
    }

    val languageFlow: Flow<GameSettingLanguageEnum> = context.dataStore.data.map { pref ->
        val code = pref[LANGUAGE_KEY] ?: "en"
        GameSettingLanguageEnum.fromIsoCode(code)
    }

    val isKeepScreenOnFlow: Flow<Boolean> = context.dataStore.data.map { pref ->
        pref[KEEP_SCREEN_ON_KEY] ?: true
    }

    suspend fun saveLanguage(languageCode: String) {
        context.dataStore.edit { settings ->
            settings[LANGUAGE_KEY] = languageCode
        }
    }

    suspend fun saveKeepScreenOn(keepScreenOn: Boolean) {
        context.dataStore.edit { settings ->
            settings[KEEP_SCREEN_ON_KEY] = keepScreenOn
        }
    }
}
