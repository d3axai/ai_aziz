package com.aziz.ai.domain

import kotlinx.coroutines.flow.Flow

data class Preferences(val english: Boolean = false, val light: Boolean = false)

interface SettingsRepository {
    val preferences: Flow<Preferences>
    suspend fun setLanguage(english: Boolean)
    suspend fun setLight(light: Boolean)
}
