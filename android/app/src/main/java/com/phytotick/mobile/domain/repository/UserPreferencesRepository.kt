package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun updateThemeMode(themeMode: ThemeMode)

    suspend fun updateDynamicColor(enabled: Boolean)

    suspend fun updateNotificationsEnabled(enabled: Boolean)

    suspend fun updateReminderTime(time: String)

    suspend fun updateLanguage(language: String)

    suspend fun updateTemperatureUnit(unit: String)
}
