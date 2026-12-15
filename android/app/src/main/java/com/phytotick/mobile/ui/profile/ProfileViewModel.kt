package com.phytotick.mobile.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.user.GetCurrentUserUseCase
import com.phytotick.mobile.domain.usecase.user.UpdateDisplayNameUseCase
import com.phytotick.mobile.domain.validation.RegistrationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val getCurrentUserUseCase: GetCurrentUserUseCase,
        private val updateDisplayNameUseCase: UpdateDisplayNameUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow(ProfileUiState())

        val uiState: StateFlow<ProfileUiState> =
            _uiState.asStateFlow()

        init {
            loadProfile()
        }

        fun loadProfile() {
            viewModelScope.launch {
                _uiState.value =
                    _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null,
                    )

                when (val result = getCurrentUserUseCase()) {
                    is DomainResult.Success -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                profile = result.data,
                                errorMessage = null,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Не удалось загрузить профиль. Проверьте подключение и попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun saveDisplayName(displayName: String) {
            val validationError =
                RegistrationValidator.validateName(displayName)

            if (validationError != null) {
                _uiState.value =
                    _uiState.value.copy(
                        nameError = validationError,
                        nameSaved = false,
                    )
                return
            }

            if (_uiState.value.isSavingName) return

            viewModelScope.launch {
                _uiState.value =
                    _uiState.value.copy(
                        isSavingName = true,
                        nameError = null,
                        errorMessage = null,
                        nameSaved = false,
                    )

                when (
                    val result =
                        updateDisplayNameUseCase(displayName.trim())
                ) {
                    is DomainResult.Success -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isSavingName = false,
                                profile = result.data,
                                nameError = null,
                                nameSaved = true,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isSavingName = false,
                                errorMessage = "Не удалось сохранить имя. Попробуйте ещё раз.",
                            )
                    }
                }
            }
        }

        fun clearNameSaved() {
            _uiState.value =
                _uiState.value.copy(
                    nameSaved = false,
                )
        }
    }
