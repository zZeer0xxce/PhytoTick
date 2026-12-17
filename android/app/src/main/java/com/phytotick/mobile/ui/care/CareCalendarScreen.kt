package com.phytotick.mobile.ui.care

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CareCalendarScreen(
    uiState: CareUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onRetry: () -> Unit,
    onHistoryClick: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    when (uiState) {
        CareUiState.Loading -> {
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

        is CareUiState.Error -> {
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

        is CareUiState.Content -> {
            CareCalendarContent(
                uiState = uiState,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onDateSelected = onDateSelected,
                onMarkCompleted = onMarkCompleted,
                onHistoryClick = onHistoryClick,
            )
        }
    }
}

@Composable
private fun CareCalendarContent(
    uiState: CareUiState.Content,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onHistoryClick: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    val selectedEvents =
        uiState.events.filter {
            it.date == uiState.selectedDate
        }

    val completedCount =
        selectedEvents.count { it.completed }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Заголовок и переключение месяца.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatMonth(uiState.month),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )

            IconButton(
                onClick = onPreviousMonth,
            ) {
                Icon(
                    Icons.Filled.ChevronLeft,
                    contentDescription = "Предыдущий месяц",
                    tint = colors.text,
                )
            }

            IconButton(
                onClick = onNextMonth,
            ) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = "Следующий месяц",
                    tint = colors.text,
                )
            }
        }

        // Дни недели.
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf(
                "Пн",
                "Вт",
                "Ср",
                "Чт",
                "Пт",
                "Сб",
                "Вс",
            ).forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Сетка календаря.
        val calendarDates =
            buildCalendarDates(uiState.month)

        calendarDates.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                week.forEach { date ->
                    CalendarDayCell(
                        date = date,
                        currentMonth = uiState.month,
                        selected = date == uiState.selectedDate,
                        hasEvents =
                            uiState.events.any {
                                it.date == date
                            },
                        onClick = {
                            onDateSelected(date)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Задачи на выбранный день.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = formatSelectedDate(uiState.selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                )

                if (selectedEvents.isNotEmpty()) {
                    Text(
                        text = "$completedCount из ${selectedEvents.size} выполнено",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }
            }

            androidx.compose.material3.TextButton(
                onClick = onHistoryClick,
            ) {
                Text(
                    text = "История",
                    color = colors.accent,
                )
            }
        }

        if (selectedEvents.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = colors.surface,
                    ),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colors.primaryStrong,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "На этот день задач нет",
                        color = colors.text,
                        style = MaterialTheme.typography.titleSmall,
                    )

                    Text(
                        text = "Здесь появятся запланированные действия по уходу.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        } else {
            selectedEvents.forEach { event ->
                CareCalendarEventCard(
                    event = event,
                    isProcessing =
                        uiState.pendingEventId == event.id,
                    onMarkCompleted = {
                        onMarkCompleted(event.id)
                    },
                )
            }
        }

        uiState.message?.let { message ->
            Text(
                text = message,
                color =
                    if (uiState.messageIsError) {
                        colors.danger
                    } else {
                        colors.accent
                    },
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (uiState.plants.isEmpty()) {
            Text(
                text = "Добавьте растение, чтобы настроить уход.",
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    currentMonth: YearMonth,
    selected: Boolean,
    hasEvents: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhytoColors.current

    val isCurrentMonth =
        YearMonth.from(date) == currentMonth

    Column(
        modifier =
            modifier
                .height(52.dp)
                .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(
            modifier =
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            colors.primary
                        } else {
                            colors.background
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                color =
                    when {
                        selected -> colors.onPrimary
                        isCurrentMonth -> colors.text
                        else -> colors.textSecondary.copy(alpha = 0.6f)
                    },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight =
                    if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
            )
        }

        Spacer(Modifier.height(2.dp))

        if (hasEvents) {
            Box(
                modifier =
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(colors.water),
            )
        }
    }
}

@Composable
private fun CareCalendarEventCard(
    event: CareCalendarEvent,
    isProcessing: Boolean,
    onMarkCompleted: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    val isWatering =
        event.type == CareType.WATERING

    val iconColor =
        if (isWatering) {
            colors.water
        } else {
            colors.warning
        }

    val iconBackground =
        if (isWatering) {
            colors.waterContainer
        } else {
            colors.warningContainer
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border =
            androidx.compose.foundation.BorderStroke(
                1.dp,
                colors.outline,
            ),
        colors =
            CardDefaults.cardColors(
                containerColor = colors.surface,
            ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                        if (isWatering) {
                            Icons.Filled.WaterDrop
                        } else {
                            Icons.Filled.Eco
                        },
                    contentDescription = null,
                    tint = iconColor,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text =
                        "${careActionLabel(event.type)} ${event.plantName}",
                    color = colors.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    text = event.subtitle,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            IconButton(
                onClick = onMarkCompleted,
                enabled = !event.completed && !isProcessing,
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary,
                    )
                } else {
                    Icon(
                        imageVector =
                            if (event.completed) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.RadioButtonUnchecked
                            },
                        contentDescription =
                            if (event.completed) {
                                "Выполнено"
                            } else {
                                "Отметить выполненным"
                            },
                        tint =
                            if (event.completed) {
                                colors.primary
                            } else {
                                colors.outlineField
                            },
                    )
                }
            }
        }
    }
}

private fun buildCalendarDates(month: YearMonth): List<LocalDate> {
    val firstDay = month.atDay(1)

    val startDate =
        firstDay.minusDays(
            (firstDay.dayOfWeek.value - 1).toLong(),
        )

    return (0 until 42).map { offset ->
        startDate.plusDays(offset.toLong())
    }
}

private fun formatMonth(month: YearMonth): String {
    val formatted =
        month.format(
            DateTimeFormatter.ofPattern(
                "LLLL yyyy",
                Locale("ru"),
            ),
        )

    return formatted.replaceFirstChar {
        it.titlecase(Locale("ru"))
    }
}

private fun formatSelectedDate(date: LocalDate): String {
    val formatted =
        date.format(
            DateTimeFormatter.ofPattern(
                "d MMMM",
                Locale("ru"),
            ),
        )

    return if (date == LocalDate.now()) {
        "Сегодня, $formatted"
    } else {
        formatted.replaceFirstChar {
            it.titlecase(Locale("ru"))
        }
    }
}

private fun careActionLabel(type: CareType): String =
    when (type) {
        CareType.WATERING -> "Полить"
        CareType.FERTILIZING -> "Подкормить"
        CareType.REPOTTING -> "Пересадить"
        CareType.PRUNING -> "Обрезать"
        CareType.OTHER -> "Уход за"
    }
