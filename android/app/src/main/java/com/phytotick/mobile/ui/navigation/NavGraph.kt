
package com.phytotick.mobile.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.ui.auth.AuthScreen
import com.phytotick.mobile.ui.auth.AuthViewModel
import com.phytotick.mobile.ui.components.PhytoBottomNavigation
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoNavigationItem
import com.phytotick.mobile.ui.components.PhytoThemeSettings
import com.phytotick.mobile.ui.navigation.Screen
import com.phytotick.mobile.ui.plants.AddPlantScreen
import com.phytotick.mobile.ui.plants.PlantsScreen
import com.phytotick.mobile.ui.plants.PlantsViewModel

private const val ADD_PLANT_ROUTE = "plants/add"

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
    val currentRoute = backStackEntry?.destination?.route

    val startDestination =
        if (authState.isAuthenticated) {
            Screen.Plants.route
        } else {
            Screen.Auth.route
        }

    LaunchedEffect(authState.isAuthenticated, currentRoute) {
        when {
            authState.isAuthenticated &&
                currentRoute == Screen.Auth.route -> {
                navController.navigate(Screen.Plants.route) {
                    popUpTo(Screen.Auth.route) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            !authState.isAuthenticated &&
                currentRoute in
                listOf(
                    Screen.Plants.route,
                    ADD_PLANT_ROUTE,
                    Screen.Care.route,
                    Screen.Profile.route,
                )
            -> {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(Screen.Plants.route) {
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
                currentRoute in
                listOf(
                    Screen.Plants.route,
                    Screen.Care.route,
                    Screen.Profile.route,
                )
            ) {
                PhytoBottomNavigation(
                    items =
                        listOf(
                            PhytoNavigationItem(
                                label = "Растения",
                                selected = currentRoute == Screen.Plants.route,
                                onClick = {
                                    navController.navigate(Screen.Plants.route) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Text("🌿")
                                },
                            ),
                            PhytoNavigationItem(
                                label = "Уход",
                                selected = currentRoute == Screen.Care.route,
                                onClick = {
                                    navController.navigate(Screen.Care.route) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Text("💧")
                                },
                            ),
                            PhytoNavigationItem(
                                label = "Профиль",
                                selected = currentRoute == Screen.Profile.route,
                                onClick = {
                                    navController.navigate(Screen.Profile.route) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Text("👤")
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
            composable(Screen.Auth.route) {
                AuthScreen(
                    uiState = authState,
                    onEmailChanged = authViewModel::onEmailChanged,
                    onPasswordChanged = authViewModel::onPasswordChanged,
                    onSignIn = authViewModel::signIn,
                )
            }

            composable(Screen.Plants.route) {
                val plantsViewModel: PlantsViewModel = hiltViewModel()
                val plantsState by plantsViewModel.uiState.collectAsState()

                PlantsScreen(
                    uiState = plantsState,
                    onRetry = plantsViewModel::loadPlants,
                    onCareClick = {
                        navController.navigate(Screen.Care.route) {
                            launchSingleTop = true
                        }
                    },
                    onAddClick = {
                        navController.navigate(ADD_PLANT_ROUTE)
                    },
                )
            }

            composable(ADD_PLANT_ROUTE) { backStackEntry ->

                val plantsBackStackEntry =
                    remember(backStackEntry) {
                        navController.getBackStackEntry(Screen.Plants.route)
                    }

                val plantsViewModel: PlantsViewModel =
                    hiltViewModel(plantsBackStackEntry)

                val plantsState by plantsViewModel.uiState.collectAsState()

                AddPlantScreen(
                    uiState = plantsState,
                    onBack = {
                        navController.popBackStack()
                    },
                    onAddPlant = { name, notes ->
                        plantsViewModel.addPlant(name, notes)
                    },
                )
            }

            composable(Screen.Care.route) {
                CarePlaceholderScreen()
            }

            composable(Screen.Profile.route) {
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
