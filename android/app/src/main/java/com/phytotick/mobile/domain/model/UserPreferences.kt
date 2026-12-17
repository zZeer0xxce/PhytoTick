package com.phytotick.mobile.domain.model

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "09:00",
    val language: String = "Русский",
    val temperatureUnit: String = "°C",
)
