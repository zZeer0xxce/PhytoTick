package com.phytotick.mobile.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.repository.AuthRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.auth.RegisterUseCase
import com.phytotick.mobile.domain.usecase.auth.SignInUseCase
import com.phytotick.mobile.domain.validation.RegistrationValidator
import com.phytotick.mobile.domain.validation.SignInValidator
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
        private val registerUseCase: RegisterUseCase,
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
                    emailError = null,
                    errorMessage = null,
                )
        }

        fun onPasswordChanged(password: String) {
            _uiState.value =
                _uiState.value.copy(
                    password = password,
                    passwordError = null,
                    errorMessage = null,
                )
        }

        fun onNameChanged(name: String) {
            _uiState.value =
                _uiState.value.copy(
                    name = name,
                    nameError = null,
                    errorMessage = null,
                )
        }

        fun onTermsAcceptedChanged(accepted: Boolean) {
            _uiState.value =
                _uiState.value.copy(
                    termsAccepted = accepted,
                    termsError = null,
                    errorMessage = null,
                )
        }

        fun signIn() {
            val currentState = _uiState.value

            if (currentState.isLoading) return

            val emailError =
                SignInValidator.validateEmail(currentState.email)

            val passwordError =
                SignInValidator.validatePassword(currentState.password)

            if (emailError != null || passwordError != null) {
                _uiState.value =
                    currentState.copy(
                        emailError = emailError,
                        passwordError = passwordError,
                        errorMessage = null,
                    )
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    currentState.copy(
                        isLoading = true,
                        emailError = null,
                        passwordError = null,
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

        fun register() {
            val currentState = _uiState.value

            if (currentState.isLoading) return

            val errors =
                RegistrationValidator.validate(
                    name = currentState.name,
                    email = currentState.email,
                    password = currentState.password,
                    termsAccepted = currentState.termsAccepted,
                )

            if (errors.hasErrors) {
                _uiState.value =
                    currentState.copy(
                        nameError = errors.name,
                        emailError = errors.email,
                        passwordError = errors.password,
                        termsError = errors.terms,
                        errorMessage = null,
                    )
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    currentState.copy(
                        isLoading = true,
                        nameError = null,
                        emailError = null,
                        passwordError = null,
                        termsError = null,
                        errorMessage = null,
                    )

                when (
                    registerUseCase(
                        name = currentState.name,
                        email = currentState.email,
                        password = currentState.password,
                        termsAccepted = currentState.termsAccepted,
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
                                    "Не удалось создать аккаунт. Проверьте данные и подключение к интернету.",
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
