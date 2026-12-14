package com.phytotick.mobile.ui.plants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.plant.AddPlantUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlantsViewModel
    @Inject
    constructor(
        private val getPlantsUseCase: GetPlantsUseCase,
        private val addPlantUseCase: AddPlantUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<PlantsUiState>(PlantsUiState.Loading)

        val uiState: StateFlow<PlantsUiState> = _uiState.asStateFlow()

        init {
            loadPlants()
        }

        fun loadPlants() {
            viewModelScope.launch {
                _uiState.value = PlantsUiState.Loading

                when (val result = getPlantsUseCase()) {
                    is DomainResult.Success -> {
                        updatePlants(result.data)
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            PlantsUiState.Error(
                                message = "Не удалось загрузить растения. Попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun addPlant(
            name: String,
            notes: String? = null,
        ) {
            val currentState = _uiState.value

            val currentPlants =
                when (currentState) {
                    is PlantsUiState.Content -> {
                        if (currentState.isAdding) return
                        currentState.plants
                    }

                    is PlantsUiState.Empty -> {
                        if (currentState.isAdding) return
                        emptyList()
                    }

                    else -> return
                }

            if (name.isBlank()) {
                updatePlants(
                    plants = currentPlants,
                    message = "Введите название растения.",
                    messageIsError = true,
                )
                return
            }

            viewModelScope.launch {
                updatePlants(
                    plants = currentPlants,
                    isAdding = true,
                )

                when (val result = addPlantUseCase(name, notes)) {
                    is DomainResult.Success -> {
                        val newPlant = result.data

                        val updatedPlants =
                            currentPlants.filterNot {
                                it.id == newPlant.id
                            } + newPlant

                        updatePlants(
                            plants = updatedPlants,
                            message = "Растение «${newPlant.name}» успешно добавлено.",
                        )
                    }

                    is DomainResult.Failure -> {
                        updatePlants(
                            plants = currentPlants,
                            message = "Не удалось добавить растение. Проверьте подключение к интернету.",
                            messageIsError = true,
                        )
                    }
                }
            }
        }

        fun clearMessage() {
            when (val current = _uiState.value) {
                is PlantsUiState.Content -> {
                    _uiState.value =
                        current.copy(
                            message = null,
                            messageIsError = false,
                        )
                }

                is PlantsUiState.Empty -> {
                    _uiState.value =
                        current.copy(
                            message = null,
                            messageIsError = false,
                        )
                }

                else -> Unit
            }
        }

        private fun updatePlants(
            plants: List<Plant>,
            isAdding: Boolean = false,
            message: String? = null,
            messageIsError: Boolean = false,
        ) {
            _uiState.value =
                if (plants.isEmpty()) {
                    PlantsUiState.Empty(
                        isAdding = isAdding,
                        message = message,
                        messageIsError = messageIsError,
                    )
                } else {
                    PlantsUiState.Content(
                        plants = plants,
                        isAdding = isAdding,
                        message = message,
                        messageIsError = messageIsError,
                    )
                }
        }
    }
