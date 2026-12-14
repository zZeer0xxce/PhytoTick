package com.phytotick.mobile.ui.auth

data class AuthUiState(
    val email: String = "phytotick-test@example.com",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false,
)
