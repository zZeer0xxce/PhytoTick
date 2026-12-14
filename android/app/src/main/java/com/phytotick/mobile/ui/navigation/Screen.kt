package com.phytotick.mobile.ui.navigation

sealed class Screen(
    val route: String,
) {
    data object Auth : Screen("auth")

    data object Plants : Screen("plants")

    data object Care : Screen("care")

    data object Profile : Screen("profile")
}
