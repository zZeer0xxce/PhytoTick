
package com.phytotick.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.domain.repository.AuthRepository
import com.phytotick.mobile.domain.repository.UserPreferencesRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.auth.SignInUseCase
import com.phytotick.mobile.domain.usecase.plant.AddPlantUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantsUseCase
import com.phytotick.mobile.ui.auth.AuthScreen
import com.phytotick.mobile.ui.components.PhytoBottomNavigation
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoChip
import com.phytotick.mobile.ui.components.PhytoNavigationItem
import com.phytotick.mobile.ui.components.PhytoSwitchRow
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.components.PhytoThemeSettings
import com.phytotick.mobile.ui.theme.PhytoSpacing
import com.phytotick.mobile.ui.theme.PhytoTickMobileTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var addPlantUseCase: AddPlantUseCase

    @Inject
    lateinit var getPlantsUseCase: GetPlantsUseCase

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var signInUseCase: SignInUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val preferences by userPreferencesRepository.preferences.collectAsState(
                initial = UserPreferences(),
            )

            val coroutineScope = rememberCoroutineScope()

            var isAuthenticated by remember {
                mutableStateOf(authRepository.isSignedIn())
            }

            PhytoTickMobileTheme(
                themeMode = preferences.themeMode,
                useDynamicColor = preferences.useDynamicColor,
            ) {
                if (isAuthenticated) {
                    PhytoComponentGallery(
                        themeMode = preferences.themeMode,
                        onThemeModeChange = { mode ->
                            coroutineScope.launch {
                                userPreferencesRepository.updateThemeMode(mode)
                            }
                        },
                        useDynamicColor = preferences.useDynamicColor,
                        onDynamicColorChange = { enabled ->
                            coroutineScope.launch {
                                userPreferencesRepository.updateDynamicColor(enabled)
                            }
                        },
                        getPlants = {
                            getPlantsUseCase()
                        },
                        addPlant = { name ->
                            addPlantUseCase(name)
                        },
                        onSignOut = {
                            authRepository.signOut()
                            isAuthenticated = false
                        },
                    )
                } else {
                    AuthScreen(
                        onSignIn = { email, password ->
                            signInUseCase(email, password)
                        },
                        onSignedIn = {
                            isAuthenticated = true
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PhytoComponentGallery(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    useDynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    getPlants: suspend () -> DomainResult<List<Plant>>,
    addPlant: suspend (String) -> DomainResult<Plant>,
    onSignOut: () -> Unit,
) {
    var plantName by rememberSaveable {
        mutableStateOf("Санни")
    }

    var plants by remember {
        mutableStateOf<List<Plant>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isAdding by remember {
        mutableStateOf(false)
    }

    var notifications by rememberSaveable {
        mutableStateOf(true)
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("Все")
    }

    var selectedTab by rememberSaveable {
        mutableStateOf("Растения")
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    var messageIsError by remember {
        mutableStateOf(false)
    }

    val coroutineScope = rememberCoroutineScope()

    // Загружаем растения при открытии экрана.
    LaunchedEffect(Unit) {
        isLoading = true

        when (val result = getPlants()) {
            is DomainResult.Success -> {
                plants = result.data
                message = null
            }

            is DomainResult.Failure -> {
                message = "Не удалось загрузить растения. Проверьте подключение к интернету."
                messageIsError = true
            }
        }

        isLoading = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            PhytoBottomNavigation(
                items =
                    listOf(
                        PhytoNavigationItem(
                            label = "Растения",
                            selected = selectedTab == "Растения",
                            onClick = {
                                selectedTab = "Растения"
                            },
                            icon = {
                                Text("🌿")
                            },
                        ),
                        PhytoNavigationItem(
                            label = "Уход",
                            selected = selectedTab == "Уход",
                            onClick = {
                                selectedTab = "Уход"
                            },
                            icon = {
                                Text("💧")
                            },
                        ),
                        PhytoNavigationItem(
                            label = "Профиль",
                            selected = selectedTab == "Профиль",
                            onClick = {
                                selectedTab = "Профиль"
                            },
                            icon = {
                                Text("👤")
                            },
                        ),
                    ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(PhytoSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(PhytoSpacing.space4),
        ) {
            Text(
                text = "PhytoTick",
                style = MaterialTheme.typography.headlineLarge,
            )

            TextButton(
                onClick = onSignOut,
            ) {
                Text("Выйти из аккаунта")
            }

            Text(
                text = "Галерея компонентов",
                style = MaterialTheme.typography.titleLarge,
            )

            PhytoCard {
                PhytoThemeSettings(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    useDynamicColor = useDynamicColor,
                    onDynamicColorChange = onDynamicColorChange,
                )
            }

            Text(
                text = "Фильтры",
                style = MaterialTheme.typography.titleMedium,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Все", "Комнатные", "Садовые").forEach { filter ->
                    PhytoChip(
                        text = filter,
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                        },
                    )
                }
            }

            Text(
                text = "Новое растение",
                style = MaterialTheme.typography.titleMedium,
            )

            PhytoTextField(
                value = plantName,
                onValueChange = {
                    plantName = it
                },
                label = "Название растения",
                placeholder = "Введите название",
            )

            PhytoButton(
                text = if (isAdding) "Добавление..." else "Добавить растение",
                onClick = {
                    if (!isAdding) {
                        coroutineScope.launch {
                            if (plantName.isBlank()) {
                                message = "Введите название растения."
                                messageIsError = true
                                return@launch
                            }

                            isAdding = true
                            message = null

                            when (val result = addPlant(plantName)) {
                                is DomainResult.Success -> {
                                    val newPlant = result.data

                                    plants =
                                        plants.filterNot {
                                            it.id == newPlant.id
                                        } + newPlant

                                    plantName = ""

                                    message =
                                        "Растение «${newPlant.name}» успешно добавлено."

                                    messageIsError = false
                                }

                                is DomainResult.Failure -> {
                                    message =
                                        "Не удалось добавить растение. Проверьте подключение к интернету."

                                    messageIsError = true
                                }
                            }

                            isAdding = false
                        }
                    }
                },
            )

            PhytoButton(
                text = "Сбросить",
                onClick = {
                    plantName = ""
                    message = null
                },
                style = PhytoButtonStyle.OUTLINED,
            )

            message?.let { text ->
                Text(
                    text = text,
                    color =
                        if (messageIsError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            PhytoCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Мои растения",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    when {
                        isLoading -> {
                            Text(
                                text = "Загрузка растений...",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        plants.isEmpty() -> {
                            Text(
                                text = "Пока нет добавленных растений.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        else -> {
                            plants.forEach { plant ->
                                Text(
                                    text = "🌱 ${plant.name}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )

                                plant.notes
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { notes ->
                                        Text(
                                            text = notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                            }
                        }
                    }
                }
            }

            PhytoCard {
                PhytoSwitchRow(
                    label = "Напоминания",
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                    },
                )
            }
        }
    }
}
