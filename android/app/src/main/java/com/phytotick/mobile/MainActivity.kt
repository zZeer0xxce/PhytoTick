
package com.phytotick.mobile

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.domain.repository.UserPreferencesRepository
import com.phytotick.mobile.ui.navigation.PhytoNavGraph
import com.phytotick.mobile.ui.theme.PhytoTickMobileTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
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

            val context = LocalContext.current
            val configuration = LocalConfiguration.current

            val locale =
                remember(preferences.language) {
                    when (preferences.language.trim().lowercase()) {
                        "english", "en", "en-us", "en-gb" ->
                            Locale.ENGLISH

                        else ->
                            Locale.forLanguageTag("ru")
                    }
                }

            val localizedConfiguration =
                remember(configuration, locale) {
                    Configuration(configuration).apply {
                        setLocale(locale)
                        setLayoutDirection(locale)
                    }
                }

            val localizedContext =
                remember(context, localizedConfiguration) {
                    context.createConfigurationContext(
                        localizedConfiguration,
                    )
                }

            CompositionLocalProvider(
                LocalConfiguration provides localizedConfiguration,
                LocalResources provides localizedContext.resources,
            ) {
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
}
