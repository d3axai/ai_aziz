package com.aziz.ai.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.aziz.ai.domain.Preferences
import com.aziz.ai.domain.SettingsRepository
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("settings")

class LocalSettings(context: Context) : SettingsRepository {
    private val store = context.applicationContext.store
    private val language = booleanPreferencesKey("english")
    private val appearance = booleanPreferencesKey("light")
    override val preferences = store.data.map {
        Preferences(it[language] ?: false, it[appearance] ?: false)
    }

    override suspend fun setLanguage(english: Boolean) {
        store.edit { it[language] = english }
    }

    override suspend fun setLight(light: Boolean) {
        store.edit { it[appearance] = light }
    }
}
