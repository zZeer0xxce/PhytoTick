package com.phytotick.mobile.domain.validation

data class RegistrationErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val terms: String? = null,
) {
    val hasErrors: Boolean
        get() =
            name != null ||
                email != null ||
                password != null ||
                terms != null
}

object RegistrationValidator {
    fun validate(
        name: String,
        email: String,
        password: String,
        termsAccepted: Boolean,
    ): RegistrationErrors =
        RegistrationErrors(
            name = validateName(name),
            email = SignInValidator.validateEmail(email),
            password = validatePassword(password),
            terms =
                if (termsAccepted) {
                    null
                } else {
                    "Необходимо принять условия использования."
                },
        )

    fun validateName(name: String): String? {
        val normalized = name.trim()

        return when {
            normalized.isEmpty() ->
                "Введите ваше имя."

            normalized.length < 2 ->
                "Имя должно содержать не менее 2 символов."

            normalized.length > 40 ->
                "Имя не должно превышать 40 символов."

            normalized.any { !it.isLetter() && it !in " -'" } ->
                "Имя может содержать только буквы, пробелы и дефис."

            else -> null
        }
    }

    fun validatePassword(password: String): String? =
        when {
            password.isBlank() ->
                "Введите пароль."

            password.length < 8 ->
                "Пароль должен содержать не менее 8 символов."

            password.none(Char::isLetter) ->
                "Добавьте в пароль хотя бы одну букву."

            password.none(Char::isDigit) ->
                "Добавьте в пароль хотя бы одну цифру."

            else -> null
        }
}
