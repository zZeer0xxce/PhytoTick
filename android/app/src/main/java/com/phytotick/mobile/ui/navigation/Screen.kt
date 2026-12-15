package com.phytotick.mobile.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Welcome : Screen

    @Serializable
    data object Auth : Screen

    @Serializable
    data object Register : Screen

    @Serializable
    data object Plants : Screen

    @Serializable
    data object Care : Screen

    @Serializable
    data object CareHistory : Screen

    @Serializable
    data object Profile : Screen

    @Serializable
    data object Camera : Screen

    @Serializable
    data class IdentificationResult(
        val photoPath: String,
    ) : Screen

    @Serializable
    data class AddPlant(
        val initialName: String? = null,
    ) : Screen

    @Serializable
    data class PlantDetails(
        val plantId: String,
    ) : Screen

    @Serializable
    data class EditPlant(
        val plantId: String,
    ) : Screen
}
