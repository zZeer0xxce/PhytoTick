package com.phytotick.mobile.ui.plants.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.PhotoCamera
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
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoSwitchRow
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun EditPlantScreen(
    uiState: PlantEditorUiState,
    onNameChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onScheduleEnabledChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            onSaved()
        }
    }

    LaunchedEffect(uiState.deleteCompleted) {
        if (uiState.deleteCompleted) {
            onDeleted()
        }
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.background),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        }

        uiState.plant == null -> {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = uiState.errorMessage ?: "Растение не найдено.",
                    color = colors.text,
                )

                PhytoButton(
                    text = "Назад",
                    onClick = onBack,
                )
            }
        }

        else -> {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Закрыть",
                            tint = colors.text,
                        )
                    }

                    Text(
                        text = "Редактировать",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.text,
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.hero),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = "Растение",
                        modifier = Modifier.size(96.dp),
                        tint = colors.primaryStrong,
                    )

                    TextButton(
                        onClick = {
                            // Загрузка фотографии будет добавлена позднее.
                        },
                        modifier =
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                        enabled = false,
                    ) {
                        Icon(
                            Icons.Filled.PhotoCamera,
                            contentDescription = null,
                        )
                        Text("Заменить")
                    }
                }

                Text(
                    text = "Имя",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                )

                PhytoTextField(
                    value = uiState.name,
                    onValueChange = onNameChanged,
                    placeholder = "Название растения",
                    enabled = !uiState.isSaving && !uiState.isDeleting,
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError,
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Eco,
                            contentDescription = null,
                            tint = colors.textSecondary,
                        )
                    },
                )

                Text(
                    text = "Вид растения",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                )

                PhytoCard {
                    Text(
                        text = "Информация о виде",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.text,
                    )

                    Text(
                        text =
                            if (uiState.plant.speciesId.isNullOrBlank()) {
                                "Вид пока не определён"
                            } else {
                                "Вид определён"
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }

                Text(
                    text = "Заметки",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                )

                PhytoTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChanged,
                    placeholder = "Добавьте заметки о растении",
                    enabled = !uiState.isSaving && !uiState.isDeleting,
                    singleLine = false,
                )

                PhytoCard {
                    if (uiState.schedule != null) {
                        PhytoSwitchRow(
                            label = "Напоминать об уходе",
                            checked = uiState.scheduleEnabled,
                            onCheckedChange = onScheduleEnabledChanged,
                            enabled = !uiState.isSaving && !uiState.isDeleting,
                        )
                    } else {
                        Text(
                            text = "Расписание ухода",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.text,
                        )

                        Text(
                            text = "Расписание ещё не настроено. Его можно будет добавить в разделе «Уход».",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }

                uiState.errorMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                    )
                }

                Spacer(Modifier.height(4.dp))

                PhytoButton(
                    text =
                        if (uiState.isSaving) {
                            "Сохраняем..."
                        } else {
                            "Сохранить"
                        },
                    onClick = onSave,
                    enabled = !uiState.isSaving && !uiState.isDeleting,
                )

                PhytoButton(
                    text =
                        if (uiState.isDeleting) {
                            "Удаляем..."
                        } else {
                            "Удалить растение"
                        },
                    onClick = {
                        showDeleteDialog = true
                    },
                    enabled = !uiState.isSaving && !uiState.isDeleting,
                    style = PhytoButtonStyle.DANGER,
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Удалить растение?")
            },
            text = {
                Text(
                    "Растение и связанные с ним записи ухода будут удалены из вашей коллекции.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    enabled = !uiState.isDeleting,
                ) {
                    Text(
                        "Удалить",
                        color = colors.danger,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    },
                ) {
                    Text("Отмена")
                }
            },
        )
    }
}
