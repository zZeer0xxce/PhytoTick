package com.phytotick.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.domain.repository.UserPreferencesRepository
import com.phytotick.mobile.ui.navigation.PhytoNavGraph
import com.phytotick.mobile.ui.theme.PhytoTickMobileTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val preferences by
                userPreferencesRepository.preferences.collectAsState(
                    initial = UserPreferences(),
                )

            val coroutineScope = rememberCoroutineScope()

            PhytoTickMobileTheme(
                themeMode = preferences.themeMode,
                useDynamicColor = preferences.useDynamicColor,
            ) {
                PhytoNavGraph(
                    preferences = preferences,
                    onThemeModeChange = { mode ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateThemeMode(mode)
                        }
                    },
                    onDynamicColorChange = { enabled ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateDynamicColor(enabled)
                        }
                    },
                    onNotificationsEnabledChange = { enabled ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateNotificationsEnabled(enabled)
                        }
                    },
                    onReminderTimeChange = { time ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateReminderTime(time)
                        }
                    },
                    onLanguageChange = { language ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateLanguage(language)
                        }
                    },
                    onTemperatureUnitChange = { unit ->
                        coroutineScope.launch {
                            userPreferencesRepository
                                .updateTemperatureUnit(unit)
                        }
                    },
                )
            }
        }
    }
}
