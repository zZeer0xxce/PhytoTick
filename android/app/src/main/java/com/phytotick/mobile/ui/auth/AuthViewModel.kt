package com.phytotick.mobile.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.repository.AuthRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.auth.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val signInUseCase: SignInUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow(
                AuthUiState(
                    isAuthenticated = authRepository.isSignedIn(),
                ),
            )

        val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

        fun onEmailChanged(email: String) {
            _uiState.value =
                _uiState.value.copy(
                    email = email,
                    errorMessage = null,
                )
        }

        fun onPasswordChanged(password: String) {
            _uiState.value =
                _uiState.value.copy(
                    password = password,
                    errorMessage = null,
                )
        }

        fun signIn() {
            val currentState = _uiState.value

            if (currentState.isLoading) return

            if (
                currentState.email.isBlank() ||
                currentState.password.isBlank()
            ) {
                _uiState.value =
                    currentState.copy(
                        errorMessage = "Заполните email и пароль.",
                    )
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    currentState.copy(
                        isLoading = true,
                        errorMessage = null,
                    )

                when (
                    signInUseCase(
                        email = currentState.email,
                        password = currentState.password,
                    )
                ) {
                    is DomainResult.Success -> {
                        _uiState.value =
                            _uiState.value.copy(
                                password = "",
                                isLoading = false,
                                isAuthenticated = true,
                                errorMessage = null,
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                errorMessage =
                                    "Не удалось войти. Проверьте email, пароль и подключение к интернету.",
                            )
                    }
                }
            }
        }

        fun signOut() {
            authRepository.signOut()

            _uiState.value =
                AuthUiState(
                    isAuthenticated = false,
                )
        }
    }
