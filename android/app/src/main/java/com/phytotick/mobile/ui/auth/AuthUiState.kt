package com.phytotick.mobile.ui.auth

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val termsAccepted: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val termsError: String? = null,
    val isAuthenticated: Boolean = false,
)
