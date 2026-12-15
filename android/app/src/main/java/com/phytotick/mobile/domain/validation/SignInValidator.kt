package com.phytotick.mobile.domain.validation

object SignInValidator {
    fun validateEmail(email: String): String? =
        when {
            email.isBlank() -> "Введите электронную почту."
            !EMAIL_REGEX.matches(email.trim()) -> "Введите корректный email."
            else -> null
        }

    fun validatePassword(password: String): String? =
        if (password.isBlank()) {
            "Введите пароль."
        } else {
            null
        }

    fun isValid(
        email: String,
        password: String,
    ): Boolean =
        validateEmail(email) == null &&
            validatePassword(password) == null

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
}
