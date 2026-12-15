package com.phytotick.mobile.domain.validation

object ReminderTimeValidator {
    fun validate(value: String): String? =
        if (TIME_REGEX.matches(value.trim())) {
            null
        } else {
            "Введите время в формате 00:00–23:59."
        }

    private val TIME_REGEX =
        Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")
}
