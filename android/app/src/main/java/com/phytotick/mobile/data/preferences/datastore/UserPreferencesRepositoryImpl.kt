
package com.phytotick.mobile.data.preferences.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class UserPreferencesRepositoryImpl
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : UserPreferencesRepository {
        override val preferences: Flow<UserPreferences> =
            dataStore.data
                .catch { exception ->
                    if (exception is IOException) {
                        emit(
                            androidx.datastore.preferences.core
                                .emptyPreferences(),
                        )
                    } else {
                        throw exception
                    }
                }.map { preferences ->
                    val themeMode =
                        preferences[THEME_MODE_KEY]
                            ?.let { value ->
                                runCatching {
                                    ThemeMode.valueOf(value)
                                }.getOrNull()
                            } ?: ThemeMode.SYSTEM

                    UserPreferences(
                        themeMode = themeMode,
                        useDynamicColor =
                            preferences[DYNAMIC_COLOR_KEY] ?: false,
                    )
                }

        override suspend fun updateThemeMode(themeMode: ThemeMode) {
            dataStore.edit { preferences ->
                preferences[THEME_MODE_KEY] = themeMode.name
            }
        }

        override suspend fun updateDynamicColor(enabled: Boolean) {
            dataStore.edit { preferences ->
                preferences[DYNAMIC_COLOR_KEY] = enabled
            }
        }

        private companion object {
            val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
            val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
        }
    }
