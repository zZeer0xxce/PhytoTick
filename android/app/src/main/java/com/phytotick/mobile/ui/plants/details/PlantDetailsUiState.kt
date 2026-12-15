package com.phytotick.mobile.ui.plants.details

import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.Plant

sealed interface PlantDetailsUiState {
    data object Loading : PlantDetailsUiState

    data class Content(
        val plant: Plant,
        val schedule: CareSchedule? = null,
        val records: List<CareRecord> = emptyList(),
        val isMarkingCare: Boolean = false,
        val message: String? = null,
        val messageIsError: Boolean = false,
    ) : PlantDetailsUiState

    data class Error(
        val message: String,
    ) : PlantDetailsUiState
}
