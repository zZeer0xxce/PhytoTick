
package com.phytotick.mobile.ui.plants.details

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PlantDetailsScreen(
    uiState: PlantDetailsUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRetry: () -> Unit,
    onMarkWatering: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    when (uiState) {
        PlantDetailsUiState.Loading -> {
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

        is PlantDetailsUiState.Error -> {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = uiState.message,
                    color = colors.text,
                )

                Spacer(Modifier.height(16.dp))

                PhytoButton(
                    text = "Повторить",
                    onClick = onRetry,
                )

                PhytoButton(
                    text = "Назад",
                    onClick = onBack,
                    style = PhytoButtonStyle.TEXT,
                )
            }
        }

        is PlantDetailsUiState.Content -> {
            PlantDetailsContent(
                plant = uiState.plant,
                schedule = uiState.schedule,
                records = uiState.records,
                isMarkingCare = uiState.isMarkingCare,
                message = uiState.message,
                messageIsError = uiState.messageIsError,
                onBack = onBack,
                onEdit = onEdit,
                onMarkWatering = onMarkWatering,
            )
        }
    }
}

@Composable
private fun PlantDetailsContent(
    plant: Plant,
    schedule: CareSchedule?,
    records: List<CareRecord>,
    isMarkingCare: Boolean,
    message: String?,
    messageIsError: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onMarkWatering: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    val plantPhoto =
        remember(plant.photoKey) {
            plant.photoKey
                ?.takeIf { it.isNotBlank() }
                ?.let { path ->
                    runCatching {
                        BitmapFactory.decodeFile(path)
                    }.getOrNull()
                }
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(colors.hero),
            contentAlignment = Alignment.Center,
        ) {
            if (plantPhoto != null) {
                Image(
                    bitmap = plantPhoto.asImageBitmap(),
                    contentDescription = "Фотография ${plant.name}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = "Растение",
                    modifier = Modifier.size(150.dp),
                    tint = colors.primaryStrong,
                )
            }

            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(colors.surface),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.text,
                )
            }

            IconButton(
                onClick = onEdit,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(colors.surface),
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Редактировать",
                    tint = colors.text,
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp,
                        ),
                    ).background(colors.background)
                    .padding(horizontal = 16.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = plant.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                )

                Text(
                    text =
                        if (plant.speciesId.isNullOrBlank()) {
                            "Вид растения пока не указан"
                        } else {
                            "Вид растения определён"
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            PhytoCard {
                Text(
                    text = "О растении",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                )

                Text(
                    text =
                        plant.notes
                            ?.takeIf { it.isNotBlank() }
                            ?: "Дополнительная информация пока недоступна.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            Text(
                text = "Уход за растением",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )

            if (schedule?.enabled == true) {
                CareInfoCard(
                    title = "Следующий полив",
                    value = formatDate(schedule.nextWateringAt),
                    icon = {
                        Icon(
                            Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = colors.water,
                        )
                    },
                )

                CareInfoCard(
                    title = "Следующая подкормка",
                    value = formatDate(schedule.nextFertilizingAt),
                    icon = {
                        Icon(
                            Icons.Filled.Eco,
                            contentDescription = null,
                            tint = colors.accent,
                        )
                    },
                )
            } else {
                PhytoCard {
                    Text(
                        text = "Расписание ухода не настроено",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.text,
                    )

                    Text(
                        text = "Расписание можно будет настроить в разделе «Уход».",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }

            Text(
                text = "История ухода",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )

            if (records.isEmpty()) {
                PhytoCard {
                    Text(
                        text = "Пока нет записей об уходе.",
                        color = colors.textSecondary,
                    )
                }
            } else {
                records.take(3).forEach { record ->
                    PhytoCard {
                        Text(
                            text = careTypeLabel(record.type),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )

                        Text(
                            text = formatDate(record.occurredAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )

                        record.note?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }

            message?.let {
                Text(
                    text = it,
                    color =
                        if (messageIsError) {
                            colors.danger
                        } else {
                            colors.accent
                        },
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            PhytoButton(
                text =
                    if (isMarkingCare) {
                        "Сохраняем..."
                    } else {
                        "Отметить полив"
                    },
                onClick = onMarkWatering,
                enabled = !isMarkingCare,
                leadingIcon = {
                    Icon(
                        Icons.Filled.WaterDrop,
                        contentDescription = null,
                    )
                },
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CareInfoCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
) {
    PhytoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LocalPhytoColors.current.waterContainer),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalPhytoColors.current.textSecondary,
                )

                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = LocalPhytoColors.current.text,
                )
            }
        }
    }
}

private fun formatDate(instant: Instant?): String {
    if (instant == null) return "Не запланировано"

    val formatter =
        DateTimeFormatter
            .ofPattern("d MMMM, HH:mm", Locale("ru"))

    return instant
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

private fun careTypeLabel(type: CareType): String =
    when (type) {
        CareType.WATERING -> "Полив"
        CareType.FERTILIZING -> "Подкормка"
        CareType.REPOTTING -> "Пересадка"
        CareType.PRUNING -> "Обрезка"
        CareType.OTHER -> "Другое действие"
    }
