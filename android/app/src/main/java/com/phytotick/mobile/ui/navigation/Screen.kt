
package com.phytotick.mobile.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Auth : Screen

    @Serializable
    data object Plants : Screen

    @Serializable
    data object Care : Screen

    @Serializable
    data object Profile : Screen

    @Serializable
    data class AddPlant(
        val initialName: String? = null,
    ) : Screen
}
