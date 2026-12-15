package com.phytotick.mobile.domain.validation

object PlantNameValidator {
    fun validate(name: String): String? {
        val normalized = name.trim()

        return when {
            normalized.isEmpty() ->
                "Введите название растения."

            normalized.length < 2 ->
                "Название должно содержать не менее 2 символов."

            normalized.length > 40 ->
                "Название не должно превышать 40 символов."

            else -> null
        }
    }
}
