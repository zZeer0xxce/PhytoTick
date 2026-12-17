package com.phytotick.mobile.ui.care.history

import com.phytotick.mobile.domain.model.CareRecord
import java.time.YearMonth

enum class CareHistoryFilter {
    ALL,
    WATERING,
    FERTILIZING,
    SPRAYING,
}

data class CareHistoryEntry(
    val record: CareRecord,
    val plantName: String,
)

sealed interface CareHistoryUiState {
    data object Loading : CareHistoryUiState

    data class Content(
        val entries: List<CareHistoryEntry>,
        val selectedFilter: CareHistoryFilter,
        val month: YearMonth,
        val warningMessage: String? = null,
    ) : CareHistoryUiState

    data class Error(
        val message: String,
    ) : CareHistoryUiState
}
