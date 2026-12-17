package com.phytotick.mobile.ui.care

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.care.AddCareRecordUseCase
import com.phytotick.mobile.domain.usecase.care.GetCareRecordsUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantsUseCase
import com.phytotick.mobile.domain.usecase.schedule.GetCareScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class CareViewModel
    @Inject
    constructor(
        private val getPlantsUseCase: GetPlantsUseCase,
        private val getCareScheduleUseCase: GetCareScheduleUseCase,
        private val getCareRecordsUseCase: GetCareRecordsUseCase,
        private val addCareRecordUseCase: AddCareRecordUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<CareUiState>(
                CareUiState.Loading,
            )

        val uiState: StateFlow<CareUiState> =
            _uiState.asStateFlow()

        private val zone: ZoneId =
            ZoneId.systemDefault()

        private data class PlantCareData(
            val plant: Plant,
            val schedule: CareSchedule?,
            val records: List<CareRecord>,
        )

        fun load() {
            viewModelScope.launch {
                _uiState.value = CareUiState.Loading

                when (val plantsResult = getPlantsUseCase()) {
                    is DomainResult.Success -> {
                        val plants = plantsResult.data

                        val careData =
                            coroutineScope {
                                plants
                                    .map { plant ->
                                        async {
                                            val scheduleResult =
                                                getCareScheduleUseCase(plant.id)

                                            val recordsResult =
                                                getCareRecordsUseCase(plant.id)

                                            PlantCareData(
                                                plant = plant,
                                                schedule =
                                                    when (scheduleResult) {
                                                        is DomainResult.Success ->
                                                            scheduleResult.data

                                                        is DomainResult.Failure -> null
                                                    },
                                                records =
                                                    when (recordsResult) {
                                                        is DomainResult.Success ->
                                                            recordsResult.data

                                                        is DomainResult.Failure -> emptyList()
                                                    },
                                            )
                                        }
                                    }.awaitAll()
                            }

                        val schedules =
                            careData.mapNotNull { it.schedule }

                        val records =
                            careData.flatMap { it.records }

                        val month = YearMonth.now()
                        val selectedDate = LocalDate.now()

                        _uiState.value =
                            CareUiState.Content(
                                month = month,
                                selectedDate = selectedDate,
                                plants = plants,
                                schedules = schedules,
                                records = records,
                                events =
                                    buildEvents(
                                        month = month,
                                        plants = plants,
                                        schedules = schedules,
                                        records = records,
                                    ),
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            CareUiState.Error(
                                "Не удалось загрузить данные ухода. Проверьте подключение к интернету.",
                            )
                    }
                }
            }
        }

        fun onMonthChanged(direction: Int) {
            val current =
                _uiState.value as? CareUiState.Content
                    ?: return

            val newMonth =
                current.month.plusMonths(direction.toLong())

            val newDay =
                current.selectedDate.dayOfMonth
                    .coerceAtMost(newMonth.lengthOfMonth())

            val newSelectedDate =
                newMonth.atDay(newDay)

            _uiState.value =
                current.copy(
                    month = newMonth,
                    selectedDate = newSelectedDate,
                    events =
                        buildEvents(
                            month = newMonth,
                            plants = current.plants,
                            schedules = current.schedules,
                            records = current.records,
                        ),
                )
        }

        fun onDateSelected(date: LocalDate) {
            val current =
                _uiState.value as? CareUiState.Content
                    ?: return

            val newMonth = YearMonth.from(date)

            _uiState.value =
                current.copy(
                    month = newMonth,
                    selectedDate = date,
                    events =
                        buildEvents(
                            month = newMonth,
                            plants = current.plants,
                            schedules = current.schedules,
                            records = current.records,
                        ),
                )
        }

        fun markEventCompleted(eventId: String) {
            val current =
                _uiState.value as? CareUiState.Content
                    ?: return

            val event =
                current.events.firstOrNull {
                    it.id == eventId
                } ?: return

            if (event.completed || current.pendingEventId != null) {
                return
            }

            viewModelScope.launch {
                _uiState.value =
                    current.copy(
                        pendingEventId = eventId,
                        message = null,
                        messageIsError = false,
                    )

                val occurredAt =
                    event.date
                        .atTime(LocalTime.now())
                        .atZone(zone)
                        .toInstant()

                when (
                    val result =
                        addCareRecordUseCase(
                            plantId = event.plantId,
                            type = event.type,
                            occurredAt = occurredAt,
                        )
                ) {
                    is DomainResult.Success -> {
                        val latest =
                            _uiState.value as? CareUiState.Content
                                ?: return@launch

                        val updatedRecords =
                            latest.records.filterNot {
                                it.id == result.data.id
                            } + result.data

                        val scheduleResult =
                            getCareScheduleUseCase(event.plantId)

                        val updatedSchedules =
                            when (scheduleResult) {
                                is DomainResult.Success -> {
                                    latest.schedules.filterNot {
                                        it.plantId == event.plantId
                                    } +
                                        listOfNotNull(scheduleResult.data)
                                }

                                is DomainResult.Failure -> {
                                    latest.schedules
                                }
                            }

                        _uiState.value =
                            latest.copy(
                                records = updatedRecords,
                                schedules = updatedSchedules,
                                events =
                                    buildEvents(
                                        month = latest.month,
                                        plants = latest.plants,
                                        schedules = updatedSchedules,
                                        records = updatedRecords,
                                    ),
                                pendingEventId = null,
                                message = "Уход успешно отмечен.",
                                messageIsError = false,
                            )
                    }

                    is DomainResult.Failure -> {
                        val latest =
                            _uiState.value as? CareUiState.Content
                                ?: return@launch

                        _uiState.value =
                            latest.copy(
                                pendingEventId = null,
                                message = "Не удалось сохранить действие. Попробуйте ещё раз.",
                                messageIsError = true,
                            )
                    }
                }
            }
        }

        private fun buildEvents(
            month: YearMonth,
            plants: List<Plant>,
            schedules: List<CareSchedule>,
            records: List<CareRecord>,
        ): List<CareCalendarEvent> {
            val firstDate = month.atDay(1)
            val lastDate = month.atEndOfMonth()

            val plantsById =
                plants.associateBy { it.id }

            val recordsInMonth =
                records.filter {
                    val date =
                        it.occurredAt
                            .atZone(zone)
                            .toLocalDate()

                    YearMonth.from(date) == month
                }

            val completedKeys =
                recordsInMonth
                    .map {
                        eventKey(
                            plantId = it.plantId,
                            type = it.type,
                            date =
                                it.occurredAt
                                    .atZone(zone)
                                    .toLocalDate(),
                        )
                    }.toSet()

            val events =
                linkedMapOf<String, CareCalendarEvent>()

            schedules
                .filter { it.enabled }
                .forEach { schedule ->
                    val plant =
                        plantsById[schedule.plantId]
                            ?: return@forEach

                    schedule.nextWateringAt?.let { nextWatering ->
                        addScheduleEvents(
                            events = events,
                            plant = plant,
                            type = CareType.WATERING,
                            nextDate =
                                nextWatering
                                    .atZone(zone)
                                    .toLocalDate(),
                            intervalDays =
                                schedule.wateringIntervalDays,
                            firstDate = firstDate,
                            lastDate = lastDate,
                            completedKeys = completedKeys,
                        )
                    }

                    schedule.nextFertilizingAt?.let { nextFertilizing ->
                        addScheduleEvents(
                            events = events,
                            plant = plant,
                            type = CareType.FERTILIZING,
                            nextDate =
                                nextFertilizing
                                    .atZone(zone)
                                    .toLocalDate(),
                            intervalDays =
                                schedule.fertilizingIntervalDays,
                            firstDate = firstDate,
                            lastDate = lastDate,
                            completedKeys = completedKeys,
                        )
                    }
                }

            recordsInMonth.forEach { record ->
                val plant =
                    plantsById[record.plantId]
                        ?: return@forEach

                val date =
                    record.occurredAt
                        .atZone(zone)
                        .toLocalDate()

                val key =
                    eventKey(
                        plantId = plant.id,
                        type = record.type,
                        date = date,
                    )

                val existing = events[key]

                if (existing != null) {
                    events[key] = existing.copy(completed = true)
                } else {
                    events[key] =
                        CareCalendarEvent(
                            id = key,
                            plantId = plant.id,
                            plantName = plant.name,
                            subtitle =
                                record.note
                                    ?: "Выполненное действие",
                            type = record.type,
                            date = date,
                            completed = true,
                        )
                }
            }

            return events.values.sortedWith(
                compareBy(
                    CareCalendarEvent::date,
                    { it.type.ordinal },
                    CareCalendarEvent::plantName,
                ),
            )
        }

        private fun addScheduleEvents(
            events: MutableMap<String, CareCalendarEvent>,
            plant: Plant,
            type: CareType,
            nextDate: LocalDate,
            intervalDays: Int?,
            firstDate: LocalDate,
            lastDate: LocalDate,
            completedKeys: Set<String>,
        ) {
            var date = nextDate

            val interval =
                intervalDays?.takeIf { it > 0 }

            if (interval != null && date.isBefore(firstDate)) {
                val daysUntilMonth =
                    ChronoUnit.DAYS.between(date, firstDate)

                val intervalsToSkip =
                    (daysUntilMonth + interval - 1) / interval

                date = date.plusDays(intervalsToSkip * interval)
            }

            while (!date.isAfter(lastDate)) {
                if (!date.isBefore(firstDate)) {
                    val key =
                        eventKey(
                            plantId = plant.id,
                            type = type,
                            date = date,
                        )

                    events[key] =
                        CareCalendarEvent(
                            id = key,
                            plantId = plant.id,
                            plantName = plant.name,
                            subtitle = "Запланированный уход",
                            type = type,
                            date = date,
                            completed = key in completedKeys,
                        )
                }

                if (interval == null) break

                date = date.plusDays(interval.toLong())
            }
        }

        private fun eventKey(
            plantId: String,
            type: CareType,
            date: LocalDate,
        ): String = "$plantId:${type.name}:$date"
    }
