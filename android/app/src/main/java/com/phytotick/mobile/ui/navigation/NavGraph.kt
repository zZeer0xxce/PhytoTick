
package com.phytotick.mobile.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.phytotick.mobile.R
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.ui.auth.AuthScreen
import com.phytotick.mobile.ui.auth.AuthViewModel
import com.phytotick.mobile.ui.auth.RegistrationScreen
import com.phytotick.mobile.ui.auth.WelcomeScreen
import com.phytotick.mobile.ui.camera.CameraScreen
import com.phytotick.mobile.ui.care.CareCalendarScreen
import com.phytotick.mobile.ui.care.CareViewModel
import com.phytotick.mobile.ui.care.history.CareHistoryScreen
import com.phytotick.mobile.ui.care.history.CareHistoryViewModel
import com.phytotick.mobile.ui.components.PhytoBottomNavigation
import com.phytotick.mobile.ui.components.PhytoNavigationItem
import com.phytotick.mobile.ui.identification.IdentificationViewModel
import com.phytotick.mobile.ui.identification.LocalizedIdentificationResultScreen
import com.phytotick.mobile.ui.plants.AddPlantScreen
import com.phytotick.mobile.ui.plants.PlantsScreen
import com.phytotick.mobile.ui.plants.PlantsViewModel
import com.phytotick.mobile.ui.plants.details.PlantDetailsScreen
import com.phytotick.mobile.ui.plants.details.PlantDetailsViewModel
import com.phytotick.mobile.ui.plants.edit.EditPlantScreen
import com.phytotick.mobile.ui.plants.edit.PlantEditorViewModel
import com.phytotick.mobile.ui.profile.ProfileScreen
import com.phytotick.mobile.ui.profile.ProfileViewModel

@Composable
fun PhytoNavGraph(
    preferences: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onTemperatureUnitChange: (String) -> Unit,
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    val backStackEntry by
        navController.currentBackStackEntryAsState()

    val currentDestination = backStackEntry?.destination

    val isCareHistoryDestination =
        currentDestination?.hasRoute<Screen.CareHistory>() == true

    val isAuthDestination =
        currentDestination?.hasRoute<Screen.Welcome>() == true ||
            currentDestination?.hasRoute<Screen.Auth>() == true ||
            currentDestination?.hasRoute<Screen.Register>() == true

    val isPlantsDestination =
        currentDestination?.hasRoute<Screen.Plants>() == true

    val isAddPlantDestination =
        currentDestination?.hasRoute<Screen.AddPlant>() == true

    val isPlantDetailsDestination =
        currentDestination?.hasRoute<Screen.PlantDetails>() == true

    val isEditPlantDestination =
        currentDestination?.hasRoute<Screen.EditPlant>() == true

    val isCareDestination =
        currentDestination?.hasRoute<Screen.Care>() == true

    val isProfileDestination =
        currentDestination?.hasRoute<Screen.Profile>() == true

    val isCameraDestination =
        currentDestination?.hasRoute<Screen.Camera>() == true

    val isIdentificationDestination =
        currentDestination?.hasRoute<Screen.IdentificationResult>() == true

    val isAuthenticatedDestination =
        isPlantsDestination ||
            isAddPlantDestination ||
            isPlantDetailsDestination ||
            isEditPlantDestination ||
            isCareDestination ||
            isCareHistoryDestination ||
            isProfileDestination ||
            isCameraDestination ||
            isIdentificationDestination

    val startDestination =
        if (authState.isAuthenticated) {
            Screen.Plants
        } else {
            Screen.Welcome
        }

    LaunchedEffect(
        authState.isAuthenticated,
        isAuthDestination,
        isAuthenticatedDestination,
    ) {
        when {
            authState.isAuthenticated && isAuthDestination -> {
                navController.navigate(Screen.Plants) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            !authState.isAuthenticated &&
                isAuthenticatedDestination -> {
                navController.navigate(Screen.Welcome) {
                    popUpTo(Screen.Plants) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (
                isPlantsDestination ||
                isCareDestination ||
                isProfileDestination
            ) {
                PhytoBottomNavigation(
                    items =
                        listOf(
                            PhytoNavigationItem(
                                label = stringResource(R.string.nav_plants),
                                selected = isPlantsDestination,
                                onClick = {
                                    navController.navigate(Screen.Plants) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Eco,
                                        contentDescription = null,
                                    )
                                },
                            ),
                            PhytoNavigationItem(
                                label = stringResource(R.string.nav_care),
                                selected = isCareDestination,
                                onClick = {
                                    navController.navigate(Screen.Care) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.WaterDrop,
                                        contentDescription = null,
                                    )
                                },
                            ),
                            PhytoNavigationItem(
                                label = stringResource(R.string.nav_profile),
                                selected = isProfileDestination,
                                onClick = {
                                    navController.navigate(Screen.Profile) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                    )
                                },
                            ),
                        ),
                )
            }
        },
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Screen.Welcome> {
                WelcomeScreen(
                    onStart = {
                        navController.navigate(Screen.Register)
                    },
                    onSignIn = {
                        navController.navigate(Screen.Auth)
                    },
                )
            }

            composable<Screen.Auth> {
                AuthScreen(
                    uiState = authState,
                    onEmailChanged = authViewModel::onEmailChanged,
                    onPasswordChanged = authViewModel::onPasswordChanged,
                    onSignIn = authViewModel::signIn,
                    onBack = {
                        navController.popBackStack()
                    },
                    onCreateAccount = {
                        navController.navigate(Screen.Register)
                    },
                )
            }

            composable<Screen.Register> {
                RegistrationScreen(
                    uiState = authState,
                    onNameChanged = authViewModel::onNameChanged,
                    onEmailChanged = authViewModel::onEmailChanged,
                    onPasswordChanged = authViewModel::onPasswordChanged,
                    onTermsAcceptedChanged =
                        authViewModel::onTermsAcceptedChanged,
                    onRegister = authViewModel::register,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSignIn = {
                        navController.navigate(Screen.Auth) {
                            popUpTo(Screen.Welcome) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable<Screen.Plants> {
                val plantsViewModel: PlantsViewModel = hiltViewModel()
                val plantsState by
                    plantsViewModel.uiState.collectAsState()

                PlantsScreen(
                    uiState = plantsState,
                    onRetry = plantsViewModel::loadPlants,
                    onCareClick = {
                        navController.navigate(Screen.Care) {
                            launchSingleTop = true
                        }
                    },
                    onAddClick = {
                        navController.navigate(Screen.AddPlant())
                    },
                    onPlantClick = { plantId ->
                        navController.navigate(
                            Screen.PlantDetails(plantId),
                        )
                    },
                )
            }

            composable<Screen.AddPlant> { addPlantBackStackEntry ->
                val addPlantRoute =
                    addPlantBackStackEntry.toRoute<Screen.AddPlant>()

                val plantsBackStackEntry =
                    remember(addPlantBackStackEntry) {
                        navController.getBackStackEntry(Screen.Plants)
                    }

                val plantsViewModel: PlantsViewModel =
                    hiltViewModel(plantsBackStackEntry)

                val plantsState by
                    plantsViewModel.uiState.collectAsState()

                AddPlantScreen(
                    uiState = plantsState,
                    initialName = addPlantRoute.initialName,
                    onBack = {
                        navController.popBackStack()
                    },
                    onAddPlant = { name, notes ->
                        plantsViewModel.addPlant(name, notes)
                    },
                    onIdentifyClick = {
                        navController.navigate(Screen.Camera)
                    },
                )
            }

            composable<Screen.Camera> {
                CameraScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onPhotoSelected = { photoPath ->
                        navController.navigate(
                            Screen.IdentificationResult(photoPath),
                        )
                    },
                )
            }

            composable<Screen.IdentificationResult> { resultBackStackEntry ->
                val route =
                    resultBackStackEntry
                        .toRoute<Screen.IdentificationResult>()

                val identificationViewModel: IdentificationViewModel =
                    hiltViewModel(resultBackStackEntry)

                val identificationState by
                    identificationViewModel.uiState.collectAsState()

                val plantsBackStackEntry =
                    remember(resultBackStackEntry) {
                        navController.getBackStackEntry(Screen.Plants)
                    }

                val plantsViewModel: PlantsViewModel =
                    hiltViewModel(plantsBackStackEntry)

                LaunchedEffect(route.photoPath) {
                    identificationViewModel.identifyPlant(route.photoPath)
                }

                LocalizedIdentificationResultScreen(
                    photoPath = route.photoPath,
                    uiState = identificationState,
                    language = preferences.language,
                    onBack = {
                        navController.popBackStack()
                    },
                    onRetry = {
                        identificationViewModel.identifyPlant(route.photoPath)
                    },
                    onRetakePhoto = {
                        navController.navigate(Screen.Camera) {
                            popUpTo(
                                Screen.IdentificationResult(route.photoPath),
                            ) {
                                inclusive = true
                            }
                        }
                    },
                    onAddToCollection = { candidate, photoPath ->
                        val plantName =
                            candidate.commonName
                                ?.takeIf { it.isNotBlank() }
                                ?: candidate.scientificName

                        plantsViewModel.addIdentifiedPlant(
                            name = plantName,
                            speciesId = candidate.speciesInfo?.speciesId,
                            photoPath = photoPath,
                        ) { plant ->
                            navController.navigate(
                                Screen.PlantDetails(plant.id),
                            ) {
                                popUpTo(Screen.Plants) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }

            composable<Screen.PlantDetails> { detailsBackStackEntry ->
                val route =
                    detailsBackStackEntry.toRoute<Screen.PlantDetails>()

                val viewModel: PlantDetailsViewModel =
                    hiltViewModel(detailsBackStackEntry)

                val uiState by viewModel.uiState.collectAsState()

                LaunchedEffect(route.plantId) {
                    viewModel.load(route.plantId)
                }

                PlantDetailsScreen(
                    uiState = uiState,
                    onBack = {
                        navController.popBackStack()
                    },
                    onEdit = {
                        navController.navigate(
                            Screen.EditPlant(route.plantId),
                        )
                    },
                    onRetry = {
                        viewModel.load(route.plantId)
                    },
                    onMarkWatering = viewModel::markWatering,
                )
            }

            composable<Screen.EditPlant> { editPlantBackStackEntry ->
                val route =
                    editPlantBackStackEntry.toRoute<Screen.EditPlant>()

                val viewModel: PlantEditorViewModel =
                    hiltViewModel(editPlantBackStackEntry)

                val uiState by viewModel.uiState.collectAsState()

                val detailsBackStackEntry =
                    remember(editPlantBackStackEntry) {
                        navController.getBackStackEntry(
                            Screen.PlantDetails(route.plantId),
                        )
                    }

                val detailsViewModel: PlantDetailsViewModel =
                    hiltViewModel(detailsBackStackEntry)

                val plantsBackStackEntry =
                    remember(editPlantBackStackEntry) {
                        navController.getBackStackEntry(Screen.Plants)
                    }

                val plantsViewModel: PlantsViewModel =
                    hiltViewModel(plantsBackStackEntry)

                LaunchedEffect(route.plantId) {
                    viewModel.load(route.plantId)
                }

                EditPlantScreen(
                    uiState = uiState,
                    onNameChanged = viewModel::onNameChanged,
                    onNotesChanged = viewModel::onNotesChanged,
                    onScheduleEnabledChanged =
                        viewModel::onScheduleEnabledChanged,
                    onSave = viewModel::save,
                    onDelete = viewModel::delete,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSaved = {
                        detailsViewModel.load(route.plantId)
                        navController.popBackStack()
                    },
                    onDeleted = {
                        plantsViewModel.loadPlants()
                        navController.popBackStack(
                            Screen.Plants,
                            inclusive = false,
                        )
                    },
                )
            }

            composable<Screen.Care> {
                val careViewModel: CareViewModel = hiltViewModel()
                val careState by careViewModel.uiState.collectAsState()

                LaunchedEffect(careViewModel) {
                    careViewModel.load()
                }

                CareCalendarScreen(
                    uiState = careState,
                    onPreviousMonth = {
                        careViewModel.onMonthChanged(-1)
                    },
                    onNextMonth = {
                        careViewModel.onMonthChanged(1)
                    },
                    onDateSelected = careViewModel::onDateSelected,
                    onMarkCompleted = careViewModel::markEventCompleted,
                    onRetry = careViewModel::load,
                    onHistoryClick = {
                        navController.navigate(Screen.CareHistory)
                    },
                )
            }

            composable<Screen.CareHistory> {
                val careHistoryViewModel: CareHistoryViewModel =
                    hiltViewModel()

                val historyState by
                    careHistoryViewModel.uiState.collectAsState()

                LaunchedEffect(careHistoryViewModel) {
                    careHistoryViewModel.load()
                }

                CareHistoryScreen(
                    uiState = historyState,
                    onBack = {
                        navController.popBackStack()
                    },
                    onRetry = careHistoryViewModel::load,
                    onFilterSelected =
                        careHistoryViewModel::selectFilter,
                )
            }

            composable<Screen.Profile> {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val profileState by profileViewModel.uiState.collectAsState()

                ProfileScreen(
                    uiState = profileState,
                    preferences = preferences,
                    onRetry = profileViewModel::loadProfile,
                    onSaveDisplayName =
                        profileViewModel::saveDisplayName,
                    onNotificationsEnabledChange =
                    onNotificationsEnabledChange,
                    onReminderTimeChange =
                    onReminderTimeChange,
                    onThemeModeChange =
                    onThemeModeChange,
                    onDynamicColorChange =
                    onDynamicColorChange,
                    onLanguageChange =
                    onLanguageChange,
                    onTemperatureUnitChange =
                    onTemperatureUnitChange,
                    onSignOut = authViewModel::signOut,
                    onNameSavedHandled =
                        profileViewModel::clearNameSaved,
                )
            }
        }
    }
}
