package com.phytotick.mobile.ui.plants.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.care.AddCareRecordUseCase
import com.phytotick.mobile.domain.usecase.care.GetCareRecordsUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantUseCase
import com.phytotick.mobile.domain.usecase.schedule.GetCareScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class PlantDetailsViewModel
    @Inject
    constructor(
        private val getPlantUseCase: GetPlantUseCase,
        private val getCareScheduleUseCase: GetCareScheduleUseCase,
        private val getCareRecordsUseCase: GetCareRecordsUseCase,
        private val addCareRecordUseCase: AddCareRecordUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<PlantDetailsUiState>(
                PlantDetailsUiState.Loading,
            )

        val uiState: StateFlow<PlantDetailsUiState> =
            _uiState.asStateFlow()

        fun load(plantId: String) {
            viewModelScope.launch {
                _uiState.value = PlantDetailsUiState.Loading

                when (val result = getPlantUseCase(plantId)) {
                    is DomainResult.Success -> {
                        val schedule =
                            when (
                                val scheduleResult =
                                    getCareScheduleUseCase(plantId)
                            ) {
                                is DomainResult.Success -> scheduleResult.data
                                is DomainResult.Failure -> null
                            }

                        val records =
                            when (
                                val recordsResult =
                                    getCareRecordsUseCase(plantId)
                            ) {
                                is DomainResult.Success -> recordsResult.data
                                is DomainResult.Failure -> emptyList()
                            }

                        _uiState.value =
                            PlantDetailsUiState.Content(
                                plant = result.data,
                                schedule = schedule,
                                records =
                                    records.sortedByDescending {
                                        it.occurredAt
                                    },
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            PlantDetailsUiState.Error(
                                "Не удалось загрузить растение. Проверьте подключение и попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun markWatering() {
            val current =
                _uiState.value as? PlantDetailsUiState.Content
                    ?: return

            if (current.isMarkingCare) return

            viewModelScope.launch {
                _uiState.value =
                    current.copy(
                        isMarkingCare = true,
                        message = null,
                    )

                when (
                    val result =
                        addCareRecordUseCase(
                            plantId = current.plant.id,
                            type = CareType.WATERING,
                            occurredAt = Instant.now(),
                        )
                ) {
                    is DomainResult.Success -> {
                        val schedule =
                            when (
                                val scheduleResult =
                                    getCareScheduleUseCase(current.plant.id)
                            ) {
                                is DomainResult.Success -> scheduleResult.data
                                is DomainResult.Failure -> current.schedule
                            }

                        _uiState.value =
                            current.copy(
                                schedule = schedule,
                                records =
                                    (current.records + result.data)
                                        .sortedByDescending { it.occurredAt },
                                isMarkingCare = false,
                                message = "Полив успешно отмечен.",
                                messageIsError = false,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            current.copy(
                                isMarkingCare = false,
                                message = "Не удалось отметить полив. Попробуйте ещё раз.",
                                messageIsError = true,
                            )
                    }
                }
            }
        }
    }
