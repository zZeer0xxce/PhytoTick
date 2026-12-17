
package com.phytotick.mobile.ui.identification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.identification.IdentifyPlantUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdentificationViewModel
    @Inject
    constructor(
        private val identifyPlantUseCase: IdentifyPlantUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<IdentificationUiState>(
                IdentificationUiState.Idle,
            )

        val uiState: StateFlow<IdentificationUiState> =
            _uiState.asStateFlow()

        fun identifyPlant(photoPath: String) {
            if (_uiState.value is IdentificationUiState.Loading) {
                return
            }

            viewModelScope.launch {
                _uiState.value = IdentificationUiState.Loading

                when (val result = identifyPlantUseCase(photoPath)) {
                    is DomainResult.Success -> {
                        if (result.data.candidates.isEmpty()) {
                            _uiState.value =
                                IdentificationUiState.Error(
                                    "Не удалось определить растение. Попробуйте другое фото.",
                                )
                        } else {
                            _uiState.value =
                                IdentificationUiState.Success(
                                    result = result.data,
                                )
                        }
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            IdentificationUiState.Error(
                                message = "Не удалось распознать растение. Проверьте подключение к интернету и попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun reset() {
            _uiState.value = IdentificationUiState.Idle
        }
    }
