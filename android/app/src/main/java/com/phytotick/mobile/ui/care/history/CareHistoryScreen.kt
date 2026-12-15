package com.phytotick.mobile.ui.care.history

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.ui.components.PhytoChip
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CareHistoryScreen(
    uiState: CareHistoryUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFilterSelected: (CareHistoryFilter) -> Unit,
) {
    val colors = LocalPhytoColors.current

    when (uiState) {
        CareHistoryUiState.Loading -> {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colors.background),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = colors.primary,
                )
            }
        }

        is CareHistoryUiState.Error -> {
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

                androidx.compose.material3.Button(
                    onClick = onRetry,
                ) {
                    Text("Повторить")
                }
            }
        }

        is CareHistoryUiState.Content -> {
            CareHistoryContent(
                uiState = uiState,
                onBack = onBack,
                onFilterSelected = onFilterSelected,
            )
        }
    }
}

@Composable
private fun CareHistoryContent(
    uiState: CareHistoryUiState.Content,
    onBack: () -> Unit,
    onFilterSelected: (CareHistoryFilter) -> Unit,
) {
    val colors = LocalPhytoColors.current

    val filteredEntries =
        uiState.entries.filter { entry ->
            when (uiState.selectedFilter) {
                CareHistoryFilter.ALL -> true

                CareHistoryFilter.WATERING ->
                    entry.record.type == CareType.WATERING

                CareHistoryFilter.FERTILIZING ->
                    entry.record.type == CareType.FERTILIZING

                // В текущем API такого CareType пока нет.
                CareHistoryFilter.SPRAYING -> false
            }
        }

    val zone = ZoneId.systemDefault()

    val groupedEntries =
        filteredEntries
            .groupBy {
                it.record.occurredAt
                    .atZone(zone)
                    .toLocalDate()
            }.toSortedMap(
                compareByDescending { it },
            )

    val monthActionCount =
        uiState.entries.count { entry ->
            YearMonth.from(
                entry.record.occurredAt
                    .atZone(zone)
                    .toLocalDate(),
            ) == uiState.month
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Заголовок.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.text,
                )
            }

            Text(
                text = "История ухода",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Spacer(Modifier.height(2.dp))

        // Статистика за месяц.
        HistorySummaryCard(
            month = uiState.month,
            actionCount = monthActionCount,
        )

        // Фильтры.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HistoryFilterChip(
                text = "Все",
                selected =
                    uiState.selectedFilter ==
                        CareHistoryFilter.ALL,
                onClick = {
                    onFilterSelected(CareHistoryFilter.ALL)
                },
            )

            HistoryFilterChip(
                text = "Полив",
                selected =
                    uiState.selectedFilter ==
                        CareHistoryFilter.WATERING,
                onClick = {
                    onFilterSelected(CareHistoryFilter.WATERING)
                },
            )

            HistoryFilterChip(
                text = "Подкормка",
                selected =
                    uiState.selectedFilter ==
                        CareHistoryFilter.FERTILIZING,
                onClick = {
                    onFilterSelected(CareHistoryFilter.FERTILIZING)
                },
            )

            HistoryFilterChip(
                text = "Опрыскивание",
                selected =
                    uiState.selectedFilter ==
                        CareHistoryFilter.SPRAYING,
                onClick = {
                    onFilterSelected(CareHistoryFilter.SPRAYING)
                },
            )
        }

        if (
            uiState.selectedFilter ==
            CareHistoryFilter.SPRAYING
        ) {
            Text(
                text = "Опрыскивание пока не поддерживается серверным API.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }

        uiState.warningMessage?.let { warning ->
            Text(
                text = warning,
                style = MaterialTheme.typography.bodySmall,
                color = colors.warning,
            )
        }

        Spacer(Modifier.height(4.dp))

        // Записи по дням.
        if (groupedEntries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = colors.surface,
                    ),
                border = BorderStroke(1.dp, colors.outline),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colors.primaryStrong,
                    )

                    Text(
                        text = "Записей пока нет",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text,
                    )

                    Text(
                        text = "Здесь появится история выполненного ухода.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        } else {
            groupedEntries.forEach { (date, entries) ->
                Text(
                    text = formatHistoryDate(date),
                    modifier =
                        Modifier.padding(
                            start = 8.dp,
                            top = 2.dp,
                            bottom = 0.dp,
                        ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                )

                entries.forEach { entry ->
                    CareHistoryRecordCard(
                        entry = entry,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HistorySummaryCard(
    month: YearMonth,
    actionCount: Int,
) {
    val colors = LocalPhytoColors.current

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.tint)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = colors.accent,
        )

        Spacer(Modifier.size(16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text =
                    "В ${monthInPrepositionalCase(month)} — " +
                        "$actionCount ${pluralizeActions(actionCount)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.text,
            )

            Text(
                text = "Записи о выполненном уходе",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun HistoryFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    PhytoChip(
        text = text,
        selected = selected,
        onClick = onClick,
    )
}

@Composable
private fun CareHistoryRecordCard(entry: CareHistoryEntry) {
    val colors = LocalPhytoColors.current

    val record = entry.record

    val iconColor =
        when (record.type) {
            CareType.WATERING -> colors.water
            CareType.FERTILIZING -> colors.accent
            CareType.REPOTTING -> colors.primaryStrong
            CareType.PRUNING -> colors.primaryStrong
            CareType.OTHER -> colors.warning
        }

    val iconBackground =
        when (record.type) {
            CareType.WATERING -> colors.waterContainer
            CareType.FERTILIZING -> colors.tint
            CareType.REPOTTING -> colors.navIndicator
            CareType.PRUNING -> colors.tint
            CareType.OTHER -> colors.warningContainer
        }

    val title =
        when (record.type) {
            CareType.WATERING -> "Полили ${entry.plantName}"
            CareType.FERTILIZING -> "Подкормили ${entry.plantName}"
            CareType.REPOTTING -> "Пересадили ${entry.plantName}"
            CareType.PRUNING -> "Обрезали ${entry.plantName}"
            CareType.OTHER -> "Уход за ${entry.plantName}"
        }

    val time =
        record.occurredAt
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors =
            CardDefaults.cardColors(
                containerColor = colors.surface,
            ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector =
                        if (record.type == CareType.WATERING) {
                            Icons.Filled.WaterDrop
                        } else {
                            Icons.Filled.Eco
                        },
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.size(12.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                record.note
                    ?.takeIf { it.isNotBlank() }
                    ?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
            }

            Spacer(Modifier.size(8.dp))

            Text(
                text = time,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary,
            )
        }
    }
}

private fun formatHistoryDate(date: LocalDate): String {
    val today = LocalDate.now()

    return when (date) {
        today -> "Сегодня"
        today.minusDays(1) -> "Вчера"

        else ->
            date.format(
                DateTimeFormatter.ofPattern(
                    "d MMMM",
                    Locale("ru"),
                ),
            )
    }
}

private fun monthInPrepositionalCase(month: YearMonth): String {
    val months =
        listOf(
            "январе",
            "феврале",
            "марте",
            "апреле",
            "мае",
            "июне",
            "июле",
            "августе",
            "сентябре",
            "октябре",
            "ноябре",
            "декабре",
        )

    return months[month.monthValue - 1]
}

private fun pluralizeActions(count: Int): String {
    val lastTwoDigits = count % 100
    val lastDigit = count % 10

    return when {
        lastTwoDigits in 11..14 -> "действий"
        lastDigit == 1 -> "действие"
        lastDigit in 2..4 -> "действия"
        else -> "действий"
    }
}
