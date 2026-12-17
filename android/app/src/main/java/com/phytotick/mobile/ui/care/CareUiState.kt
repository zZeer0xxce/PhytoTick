package com.phytotick.mobile.ui.care

import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.model.Plant
import java.time.LocalDate
import java.time.YearMonth

sealed interface CareUiState {
    data object Loading : CareUiState

    data class Content(
        val month: YearMonth,
        val selectedDate: LocalDate,
        val plants: List<Plant>,
        val schedules: List<CareSchedule>,
        val records: List<CareRecord>,
        val events: List<CareCalendarEvent>,
        val pendingEventId: String? = null,
        val message: String? = null,
        val messageIsError: Boolean = false,
    ) : CareUiState

    data class Error(
        val message: String,
    ) : CareUiState
}

data class CareCalendarEvent(
    val id: String,
    val plantId: String,
    val plantName: String,
    val subtitle: String,
    val type: CareType,
    val date: LocalDate,
    val completed: Boolean,
)
