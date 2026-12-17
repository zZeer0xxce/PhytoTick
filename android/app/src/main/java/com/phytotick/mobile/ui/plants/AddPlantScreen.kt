package com.phytotick.mobile.ui.plants

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.phytotick.mobile.domain.validation.PlantNameValidator
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoChip
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.theme.LocalPhytoColors

private val plantSpeciesOptions =
    listOf(
        "Эпипремнум золотистый",
        "Монстера деликатесная",
        "Сансевиерия",
        "Фикус эластика",
    )

private val plantLocationOptions =
    listOf(
        "Гостиная",
        "Спальня",
        "Кухня",
        "Ванная",
        "Балкон",
    )

private val lightOptions =
    listOf(
        "Яркий свет",
        "Рассеянный",
        "Полутень",
    )

private val lastWateredOptions =
    listOf(
        "Сегодня",
        "Вчера",
        "3 дня назад",
    )

@Composable
fun AddPlantScreen(
    uiState: PlantsUiState,
    onBack: () -> Unit,
    onAddPlant: (String, String?) -> Unit,
    onIdentifyClick: () -> Unit,
    initialName: String? = null,
) {
    var name by rememberSaveable(initialName) {
        mutableStateOf(initialName.orEmpty())
    }

    var selectedSpecies by rememberSaveable {
        mutableStateOf(plantSpeciesOptions.first())
    }

    var selectedLight by rememberSaveable {
        mutableStateOf(lightOptions.first())
    }

    var selectedLocation by rememberSaveable {
        mutableStateOf(plantLocationOptions.first())
    }

    var lastWatered by rememberSaveable {
        mutableStateOf(lastWateredOptions.first())
    }

    var automaticCare by rememberSaveable {
        mutableStateOf(true)
    }

    var submitted by rememberSaveable {
        mutableStateOf(false)
    }

    val colors = LocalPhytoColors.current

    val isAdding =
        when (uiState) {
            is PlantsUiState.Content -> uiState.isAdding
            is PlantsUiState.Empty -> uiState.isAdding
            else -> false
        }

    val message =
        when (uiState) {
            is PlantsUiState.Content -> uiState.message
            is PlantsUiState.Empty -> uiState.message
            is PlantsUiState.Error -> uiState.message
            is PlantsUiState.Loading -> null
        }

    val messageIsError =
        when (uiState) {
            is PlantsUiState.Content -> uiState.messageIsError
            is PlantsUiState.Empty -> uiState.messageIsError
            is PlantsUiState.Error -> true
            is PlantsUiState.Loading -> false
        }

    val canAdd =
        uiState is PlantsUiState.Content ||
            uiState is PlantsUiState.Empty

    LaunchedEffect(
        submitted,
        isAdding,
        message,
        messageIsError,
    ) {
        if (
            submitted &&
            !isAdding &&
            message != null &&
            !messageIsError
        ) {
            onBack()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(
                    top = 12.dp,
                    bottom = 24.dp,
                ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.text,
                )
            }

            Text(
                text = "Новое растение",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )

            Spacer(
                modifier = Modifier.size(40.dp),
            )
        }

        PhotoIdentificationBanner(
            onClick = onIdentifyClick,
        )

        FormSectionLabel("Вид растения")

        SelectionField(
            value = selectedSpecies,
            options = plantSpeciesOptions,
            onSelected = {
                selectedSpecies = it
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            },
        )

        FormSectionLabel("Как назовём")

        PhytoTextField(
            value = name,
            onValueChange = {
                name = it
            },
            placeholder = "Например, Санни",
            enabled = !isAdding,
            isError =
                submitted &&
                    PlantNameValidator.validate(name) != null,
            supportingText =
                if (submitted) {
                    PlantNameValidator.validate(name)
                } else {
                    null
                },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            },
        )

        FormSectionLabel("Освещение")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            lightOptions.forEach { option ->
                PhytoChip(
                    text = option,
                    selected = selectedLight == option,
                    onClick = {
                        selectedLight = option
                    },
                    enabled = !isAdding,
                )
            }
        }

        FormSectionLabel("Где живёт")

        SelectionField(
            value = selectedLocation,
            options = plantLocationOptions,
            onSelected = {
                selectedLocation = it
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            },
        )

        FormSectionLabel(
            "Когда поливали в последний раз",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            lastWateredOptions.forEach { option ->
                PhytoChip(
                    text = option,
                    selected = lastWatered == option,
                    onClick = {
                        lastWatered = option
                    },
                    enabled = !isAdding,
                )
            }
        }

        AutomaticCareCard(
            checked = automaticCare,
            onCheckedChange = {
                automaticCare = it
            },
            enabled = !isAdding,
        )

        if (submitted && message != null) {
            Text(
                text = message,
                color =
                    if (messageIsError) {
                        colors.danger
                    } else {
                        colors.accent
                    },
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (uiState is PlantsUiState.Error) {
            Text(
                text = "Сначала восстановите подключение и загрузите коллекцию.",
                color = colors.danger,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp),
        )

        PhytoButton(
            text =
                if (isAdding) {
                    "Добавляем растение..."
                } else {
                    "Добавить растение"
                },
            enabled = canAdd && !isAdding,
            onClick = {
                submitted = true

                if (PlantNameValidator.validate(name) == null) {
                    onAddPlant(
                        name.trim(),
                        null,
                    )
                }
            },
        )
    }
}

@Composable
private fun FormSectionLabel(text: String) {
    val colors = LocalPhytoColors.current

    Text(
        text = text,
        style =
            MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
            ),
        fontWeight = FontWeight.SemiBold,
        color = colors.textSecondary,
    )
}

@Composable
private fun PhotoIdentificationBanner(onClick: () -> Unit) {
    val colors = LocalPhytoColors.current
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.tint)
                .clickable(onClick = onClick)
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp,
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = colors.onPrimary,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Не знаете, что за растение?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            Text(
                text = "Определим по фото за пару секунд",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = colors.textSecondary,
        )
    }
}

@Composable
private fun SelectionField(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    leadingIcon: @Composable () -> Unit,
) {
    val colors = LocalPhytoColors.current

    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    val shape = RoundedCornerShape(16.dp)

    Box {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.surface)
                    .border(
                        BorderStroke(
                            1.dp,
                            colors.outlineField,
                        ),
                        shape,
                    ).clickable {
                        expanded = true
                    }.padding(
                        horizontal = 16.dp,
                        vertical = 14.dp,
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leadingIcon()

            Text(
                text = value,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = "Выбрать",
                tint = colors.textSecondary,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.background(colors.surface),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun AutomaticCareCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
) {
    val colors = LocalPhytoColors.current
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(
                    BorderStroke(
                        1.dp,
                        colors.outline,
                    ),
                    shape,
                ).padding(
                    horizontal = 16.dp,
                    vertical = 14.dp,
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "Подобрать уход автоматически",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            Text(
                text = "Расписание полива и подкормки",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = colors.thumb,
                    checkedTrackColor = colors.primary,
                    checkedBorderColor = colors.primary,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedTrackColor = colors.surface2,
                    uncheckedBorderColor = colors.outlineField,
                ),
        )
    }
}
