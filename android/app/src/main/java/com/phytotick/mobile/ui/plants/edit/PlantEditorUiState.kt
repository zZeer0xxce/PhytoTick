package com.phytotick.mobile.ui.plants.edit

import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.Plant

data class PlantEditorUiState(
    val isLoading: Boolean = true,
    val plant: Plant? = null,
    val name: String = "",
    val notes: String = "",
    val schedule: CareSchedule? = null,
    val scheduleEnabled: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val saveCompleted: Boolean = false,
    val deleteCompleted: Boolean = false,
    val nameError: String? = null,
    val errorMessage: String? = null,
)
