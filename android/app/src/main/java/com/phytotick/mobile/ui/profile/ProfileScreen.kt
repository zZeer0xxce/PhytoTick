package com.phytotick.mobile.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.ThemeMode
import com.phytotick.mobile.domain.model.UserPreferences
import com.phytotick.mobile.domain.validation.ReminderTimeValidator
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoSwitchRow
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.theme.LocalPhytoColors

private enum class ProfileDialog {
    NONE,
    DISPLAY_NAME,
    REMINDER_TIME,
    THEME,
    LANGUAGE,
    TEMPERATURE,
    SIGN_OUT,
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    preferences: UserPreferences,
    onRetry: () -> Unit,
    onSaveDisplayName: (String) -> Unit,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onTemperatureUnitChange: (String) -> Unit,
    onSignOut: () -> Unit,
    onNameSavedHandled: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    var activeDialog by rememberSaveable {
        mutableStateOf(ProfileDialog.NONE)
    }

    var editedName by rememberSaveable(
        uiState.profile?.displayName,
    ) {
        mutableStateOf(
            uiState.profile?.displayName.orEmpty(),
        )
    }

    var reminderTimeInput by rememberSaveable(
        preferences.reminderTime,
    ) {
        mutableStateOf(preferences.reminderTime)
    }

    var reminderTimeError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(uiState.nameSaved) {
        if (uiState.nameSaved) {
            activeDialog = ProfileDialog.NONE
            onNameSavedHandled()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 16.dp,
                    vertical = 20.dp,
                ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )

        // Информация пользователя

        PhytoCard(
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.tint),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text =
                            uiState.profile
                                ?.displayName
                                ?.firstOrNull()
                                ?.uppercase()
                                ?: "П",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text =
                            if (
                                uiState.isLoading &&
                                uiState.profile == null
                            ) {
                                "Загружаем профиль…"
                            } else {
                                uiState.profile?.displayName
                                    ?: "Пользователь"
                            },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text,
                    )

                    Text(
                        text = uiState.profile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }

                IconButton(
                    onClick = {
                        editedName =
                            uiState.profile?.displayName.orEmpty()

                        activeDialog =
                            ProfileDialog.DISPLAY_NAME
                    },
                    enabled = uiState.profile != null,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Изменить имя",
                        tint = colors.textSecondary,
                    )
                }
            }
        }

        if (
            uiState.isLoading &&
            uiState.profile == null
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = colors.primary,
                )
            }
        }

        uiState.errorMessage?.let { message ->
            PhytoCard(
                contentPadding = PaddingValues(12.dp),
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                )

                TextButton(
                    onClick = onRetry,
                ) {
                    Text("Повторить")
                }
            }
        }

        // Настройки ухода

        Text(
            text = "Уход",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )

        PhytoCard(
            contentPadding =
                PaddingValues(
                    horizontal = 14.dp,
                    vertical = 8.dp,
                ),
        ) {
            PhytoSwitchRow(
                label = "Напоминания",
                checked = preferences.notificationsEnabled,
                onCheckedChange = onNotificationsEnabledChange,
            )

            ProfileDivider()

            ProfileSettingRow(
                icon = Icons.Filled.AccessTime,
                title = "Время напоминаний",
                value = preferences.reminderTime,
                enabled = preferences.notificationsEnabled,
                onClick = {
                    reminderTimeInput =
                        preferences.reminderTime

                    reminderTimeError = null

                    activeDialog =
                        ProfileDialog.REMINDER_TIME
                },
            )
        }

        // Настройки приложения

        Text(
            text = "Приложение",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )

        PhytoCard(
            contentPadding =
                PaddingValues(
                    horizontal = 14.dp,
                    vertical = 8.dp,
                ),
        ) {
            ProfileSettingRow(
                icon = Icons.Filled.Palette,
                title = "Тема",
                value = themeLabel(preferences.themeMode),
                onClick = {
                    activeDialog = ProfileDialog.THEME
                },
            )

            ProfileDivider()

            PhytoSwitchRow(
                label = "Динамические цвета",
                checked = preferences.useDynamicColor,
                onCheckedChange = onDynamicColorChange,
            )

            ProfileDivider()

            ProfileSettingRow(
                icon = Icons.Filled.Language,
                title = "Язык",
                value = preferences.language,
                onClick = {
                    activeDialog = ProfileDialog.LANGUAGE
                },
            )

            ProfileDivider()

            ProfileSettingRow(
                icon = Icons.Filled.Thermostat,
                title = "Температура",
                value = preferences.temperatureUnit,
                onClick = {
                    activeDialog = ProfileDialog.TEMPERATURE
                },
            )
        }

        // Аккаунт

        Text(
            text = "Аккаунт",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )

        PhytoCard(
            contentPadding =
                PaddingValues(
                    horizontal = 14.dp,
                    vertical = 4.dp,
                ),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            activeDialog = ProfileDialog.SIGN_OUT
                        }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    tint = colors.danger,
                )

                Spacer(
                    modifier = Modifier.width(12.dp),
                )

                Text(
                    text = "Выйти",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.danger,
                )

                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            }
        }
    }

    // Диалоги настроек

    when (activeDialog) {
        ProfileDialog.DISPLAY_NAME -> {
            AlertDialog(
                onDismissRequest = {
                    activeDialog = ProfileDialog.NONE
                },
                title = {
                    Text("Изменить имя")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PhytoTextField(
                            value = editedName,
                            onValueChange = {
                                editedName = it
                            },
                            placeholder = "Ваше имя",
                            isError = uiState.nameError != null,
                            supportingText = uiState.nameError,
                            singleLine = true,
                        )

                        Text(
                            text = "Имя должно содержать от 2 до 40 символов.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onSaveDisplayName(editedName)
                        },
                        enabled = !uiState.isSavingName,
                    ) {
                        Text(
                            if (uiState.isSavingName) {
                                "Сохраняем…"
                            } else {
                                "Сохранить"
                            },
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            activeDialog = ProfileDialog.NONE
                        },
                    ) {
                        Text("Отмена")
                    }
                },
            )
        }

        ProfileDialog.REMINDER_TIME -> {
            AlertDialog(
                onDismissRequest = {
                    activeDialog = ProfileDialog.NONE
                },
                title = {
                    Text("Время напоминаний")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PhytoTextField(
                            value = reminderTimeInput,
                            onValueChange = {
                                reminderTimeInput = it
                                reminderTimeError = null
                            },
                            placeholder = "09:00",
                            isError = reminderTimeError != null,
                            supportingText = reminderTimeError,
                            singleLine = true,
                        )

                        Text(
                            text = "Формат времени: ЧЧ:ММ, например 09:00.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val normalized =
                                reminderTimeInput.trim()

                            val validationError =
                                ReminderTimeValidator.validate(
                                    normalized,
                                )

                            if (validationError == null) {
                                onReminderTimeChange(normalized)
                                activeDialog = ProfileDialog.NONE
                            } else {
                                reminderTimeError = validationError
                            }
                        },
                    ) {
                        Text("Сохранить")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            activeDialog = ProfileDialog.NONE
                        },
                    ) {
                        Text("Отмена")
                    }
                },
            )
        }

        ProfileDialog.THEME -> {
            ChoiceDialog(
                title = "Тема оформления",
                options =
                    listOf(
                        "Как в системе" to ThemeMode.SYSTEM,
                        "Светлая" to ThemeMode.LIGHT,
                        "Тёмная" to ThemeMode.DARK,
                    ),
                selected = preferences.themeMode,
                onSelect = {
                    onThemeModeChange(it)
                    activeDialog = ProfileDialog.NONE
                },
                onDismiss = {
                    activeDialog = ProfileDialog.NONE
                },
            )
        }

        ProfileDialog.LANGUAGE -> {
            SimpleChoiceDialog(
                title = "Язык",
                options =
                    listOf(
                        "Русский",
                        "English",
                    ),
                selected = preferences.language,
                onSelect = {
                    onLanguageChange(it)
                    activeDialog = ProfileDialog.NONE
                },
                onDismiss = {
                    activeDialog = ProfileDialog.NONE
                },
            )
        }

        ProfileDialog.TEMPERATURE -> {
            SimpleChoiceDialog(
                title = "Единицы температуры",
                options =
                    listOf(
                        "°C",
                        "°F",
                    ),
                selected = preferences.temperatureUnit,
                onSelect = {
                    onTemperatureUnitChange(it)
                    activeDialog = ProfileDialog.NONE
                },
                onDismiss = {
                    activeDialog = ProfileDialog.NONE
                },
            )
        }

        ProfileDialog.SIGN_OUT -> {
            AlertDialog(
                onDismissRequest = {
                    activeDialog = ProfileDialog.NONE
                },
                title = {
                    Text("Выйти из аккаунта?")
                },
                text = {
                    Text(
                        "После выхода потребуется снова войти в приложение.",
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            activeDialog = ProfileDialog.NONE
                            onSignOut()
                        },
                    ) {
                        Text(
                            "Выйти",
                            color = colors.danger,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            activeDialog = ProfileDialog.NONE
                        },
                    ) {
                        Text("Отмена")
                    }
                },
            )
        }

        ProfileDialog.NONE -> Unit
    }
}

@Composable
private fun ProfileSettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    enabled = enabled,
                    onClick = onClick,
                ).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint =
                if (enabled) {
                    colors.textSecondary
                } else {
                    colors.textSecondary.copy(alpha = 0.45f)
                },
        )

        Spacer(
            modifier = Modifier.width(12.dp),
        )

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color =
                if (enabled) {
                    colors.text
                } else {
                    colors.textSecondary
                },
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )

        Spacer(
            modifier = Modifier.width(4.dp),
        )

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = colors.textSecondary,
        )
    }
}

@Composable
private fun ProfileDivider() {
    androidx.compose.material3.HorizontalDivider(
        color =
            LocalPhytoColors.current.outline.copy(
                alpha = 0.7f,
            ),
    )
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<Pair<String, ThemeMode>>,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column {
                options.forEach { (label, value) ->
                    TextButton(
                        onClick = {
                            onSelect(value)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text =
                                if (value == selected) {
                                    "✓  $label"
                                } else {
                                    label
                                },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
            ) {
                Text("Готово")
            }
        },
    )
}

@Composable
private fun SimpleChoiceDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column {
                options.forEach { option ->
                    TextButton(
                        onClick = {
                            onSelect(option)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text =
                                if (option == selected) {
                                    "✓  $option"
                                } else {
                                    option
                                },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
            ) {
                Text("Готово")
            }
        },
    )
}

private fun themeLabel(themeMode: ThemeMode): String =
    when (themeMode) {
        ThemeMode.SYSTEM -> "Как в системе"
        ThemeMode.LIGHT -> "Светлая"
        ThemeMode.DARK -> "Тёмная"
    }
