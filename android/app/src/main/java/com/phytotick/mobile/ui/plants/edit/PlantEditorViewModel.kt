package com.phytotick.mobile.ui.plants.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.plant.DeletePlantUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantUseCase
import com.phytotick.mobile.domain.usecase.plant.UpdatePlantUseCase
import com.phytotick.mobile.domain.usecase.schedule.DisableCareScheduleUseCase
import com.phytotick.mobile.domain.usecase.schedule.GetCareScheduleUseCase
import com.phytotick.mobile.domain.usecase.schedule.SaveCareScheduleUseCase
import com.phytotick.mobile.domain.validation.PlantNameValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlantEditorViewModel
    @Inject
    constructor(
        private val getPlantUseCase: GetPlantUseCase,
        private val updatePlantUseCase: UpdatePlantUseCase,
        private val deletePlantUseCase: DeletePlantUseCase,
        private val getCareScheduleUseCase: GetCareScheduleUseCase,
        private val saveCareScheduleUseCase: SaveCareScheduleUseCase,
        private val disableCareScheduleUseCase: DisableCareScheduleUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow(PlantEditorUiState())

        val uiState: StateFlow<PlantEditorUiState> =
            _uiState.asStateFlow()

        fun load(plantId: String) {
            viewModelScope.launch {
                _uiState.value = PlantEditorUiState()

                when (val result = getPlantUseCase(plantId)) {
                    is DomainResult.Success -> {
                        val schedule =
                            when (
                                val scheduleResult =
                                    getCareScheduleUseCase(plantId)
                            ) {
                                is DomainResult.Success ->
                                    scheduleResult.data

                                is DomainResult.Failure -> null
                            }

                        _uiState.value =
                            PlantEditorUiState(
                                isLoading = false,
                                plant = result.data,
                                name = result.data.name,
                                notes = result.data.notes.orEmpty(),
                                schedule = schedule,
                                scheduleEnabled =
                                    schedule?.enabled ?: false,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            PlantEditorUiState(
                                isLoading = false,
                                errorMessage =
                                    "Не удалось загрузить растение. Попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun onNameChanged(value: String) {
            _uiState.value =
                _uiState.value.copy(
                    name = value,
                    nameError = null,
                    errorMessage = null,
                )
        }

        fun onNotesChanged(value: String) {
            _uiState.value =
                _uiState.value.copy(
                    notes = value,
                    errorMessage = null,
                )
        }

        fun onScheduleEnabledChanged(enabled: Boolean) {
            val current = _uiState.value

            if (current.schedule == null) return

            _uiState.value =
                current.copy(
                    scheduleEnabled = enabled,
                    errorMessage = null,
                )
        }

        fun save() {
            val current = _uiState.value
            val plant = current.plant ?: return

            if (current.isSaving || current.isDeleting) return

            val nameError =
                PlantNameValidator.validate(current.name)

            if (nameError != null) {
                _uiState.value =
                    current.copy(
                        nameError = nameError,
                    )
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    current.copy(
                        isSaving = true,
                        nameError = null,
                        errorMessage = null,
                        saveCompleted = false,
                    )

                when (
                    val result =
                        updatePlantUseCase(
                            plantId = plant.id,
                            name = current.name,
                            notes = current.notes,
                        )
                ) {
                    is DomainResult.Success -> {
                        var scheduleError: String? = null

                        val schedule = current.schedule

                        if (
                            schedule != null &&
                            current.scheduleEnabled != schedule.enabled
                        ) {
                            val scheduleResult =
                                if (current.scheduleEnabled) {
                                    saveCareScheduleUseCase(
                                        plantId = plant.id,
                                        wateringIntervalDays =
                                            schedule.wateringIntervalDays,
                                        fertilizingIntervalDays =
                                            schedule.fertilizingIntervalDays,
                                        enabled = true,
                                    )
                                } else {
                                    disableCareScheduleUseCase(
                                        plant.id,
                                    )
                                }

                            if (
                                scheduleResult is DomainResult.Failure
                            ) {
                                scheduleError =
                                    "Данные растения сохранены, но не удалось изменить напоминания."
                            }
                        }

                        _uiState.value =
                            current.copy(
                                plant = result.data,
                                name = result.data.name,
                                notes = result.data.notes.orEmpty(),
                                isSaving = false,
                                saveCompleted = scheduleError == null,
                                errorMessage = scheduleError,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            current.copy(
                                isSaving = false,
                                errorMessage =
                                    "Не удалось сохранить изменения. Проверьте подключение к интернету.",
                            )
                    }
                }
            }
        }

        fun delete() {
            val plant = _uiState.value.plant ?: return

            if (
                _uiState.value.isDeleting ||
                _uiState.value.isSaving
            ) {
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    _uiState.value.copy(
                        isDeleting = true,
                        errorMessage = null,
                    )

                when (deletePlantUseCase(plant.id)) {
                    is DomainResult.Success -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isDeleting = false,
                                deleteCompleted = true,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isDeleting = false,
                                errorMessage =
                                    "Не удалось удалить растение. Попробуйте ещё раз.",
                            )
                    }
                }
            }
        }
    }
