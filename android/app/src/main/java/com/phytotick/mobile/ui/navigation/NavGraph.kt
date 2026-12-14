
package com.phytotick.mobile.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.ui.auth.AuthScreen
import com.phytotick.mobile.ui.auth.AuthViewModel
import com.phytotick.mobile.ui.components.PhytoBottomNavigation
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoNavigationItem
import com.phytotick.mobile.ui.components.PhytoThemeSettings
import com.phytotick.mobile.ui.plants.AddPlantScreen
import com.phytotick.mobile.ui.plants.PlantsScreen
import com.phytotick.mobile.ui.plants.PlantsViewModel

@Composable
fun PhytoNavGraph(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    useDynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Проверяем текущий экран по типу маршрута.
    val isAuthDestination =
        currentDestination?.hasRoute<Screen.Auth>() == true

    val isPlantsDestination =
        currentDestination?.hasRoute<Screen.Plants>() == true

    val isAddPlantDestination =
        currentDestination?.hasRoute<Screen.AddPlant>() == true

    val isCareDestination =
        currentDestination?.hasRoute<Screen.Care>() == true

    val isProfileDestination =
        currentDestination?.hasRoute<Screen.Profile>() == true

    val isAuthenticatedDestination =
        isPlantsDestination ||
            isAddPlantDestination ||
            isCareDestination ||
            isProfileDestination

    val startDestination =
        if (authState.isAuthenticated) {
            Screen.Plants
        } else {
            Screen.Auth
        }

    // Перенаправление после входа и выхода из аккаунта.
    LaunchedEffect(
        authState.isAuthenticated,
        isAuthDestination,
        isAuthenticatedDestination,
    ) {
        when {
            authState.isAuthenticated && isAuthDestination -> {
                navController.navigate(Screen.Plants) {
                    popUpTo(Screen.Auth) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            !authState.isAuthenticated && isAuthenticatedDestination -> {
                navController.navigate(Screen.Auth) {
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
                                label = "Растения",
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
                                label = "Уход",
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
                                label = "Профиль",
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
            // Авторизация.
            composable<Screen.Auth> {
                AuthScreen(
                    uiState = authState,
                    onEmailChanged = authViewModel::onEmailChanged,
                    onPasswordChanged = authViewModel::onPasswordChanged,
                    onSignIn = authViewModel::signIn,
                )
            }

            // Главный экран.
            composable<Screen.Plants> {
                val plantsViewModel: PlantsViewModel = hiltViewModel()
                val plantsState by plantsViewModel.uiState.collectAsState()

                PlantsScreen(
                    uiState = plantsState,
                    onRetry = plantsViewModel::loadPlants,
                    onCareClick = {
                        navController.navigate(Screen.Care) {
                            launchSingleTop = true
                        }
                    },
                    onAddClick = {
                        navController.navigate(
                            Screen.AddPlant(),
                        )
                    },
                )
            }

            // Добавление растения.
            composable<Screen.AddPlant> { addPlantBackStackEntry ->

                // Получаем аргументы типизированного маршрута.
                val addPlantRoute =
                    addPlantBackStackEntry.toRoute<Screen.AddPlant>()

                // Получаем ViewModel предыдущего экрана Plants.
                // Это сохраняет общее состояние коллекции.
                val plantsBackStackEntry =
                    remember(addPlantBackStackEntry) {
                        navController.getBackStackEntry(Screen.Plants)
                    }

                val plantsViewModel: PlantsViewModel =
                    hiltViewModel(plantsBackStackEntry)

                val plantsState by plantsViewModel.uiState.collectAsState()

                AddPlantScreen(
                    uiState = plantsState,
                    initialName = addPlantRoute.initialName,
                    onBack = {
                        navController.popBackStack()
                    },
                    onAddPlant = { name, notes ->
                        plantsViewModel.addPlant(name, notes)
                    },
                )
            }

            // Раздел ухода.
            composable<Screen.Care> {
                CarePlaceholderScreen()
            }

            // Профиль.
            composable<Screen.Profile> {
                ProfileScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    useDynamicColor = useDynamicColor,
                    onDynamicColorChange = onDynamicColorChange,
                    onSignOut = authViewModel::signOut,
                )
            }
        }
    }
}

@Composable
private fun CarePlaceholderScreen() {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Уход за растениями",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Раздел расписания ухода будет реализован в следующем этапе.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ProfileScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    useDynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.headlineMedium,
        )

        PhytoCard {
            PhytoThemeSettings(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                useDynamicColor = useDynamicColor,
                onDynamicColorChange = onDynamicColorChange,
            )
        }

        PhytoButton(
            text = "Выйти из аккаунта",
            onClick = onSignOut,
        )
    }
}
