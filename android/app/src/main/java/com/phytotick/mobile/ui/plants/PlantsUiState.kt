package com.phytotick.mobile.ui.plants

import com.phytotick.mobile.domain.model.Plant

sealed interface PlantsUiState {
    data object Loading : PlantsUiState

    data class Content(
        val plants: List<Plant>,
        val isAdding: Boolean = false,
        val message: String? = null,
        val messageIsError: Boolean = false,
    ) : PlantsUiState

    data class Empty(
        val isAdding: Boolean = false,
        val message: String? = null,
        val messageIsError: Boolean = false,
    ) : PlantsUiState

    data class Error(
        val message: String,
    ) : PlantsUiState
}
