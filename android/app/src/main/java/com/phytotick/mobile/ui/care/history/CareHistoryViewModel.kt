package com.phytotick.mobile.ui.care.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.usecase.care.GetCareRecordsUseCase
import com.phytotick.mobile.domain.usecase.plant.GetPlantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class CareHistoryViewModel
    @Inject
    constructor(
        private val getPlantsUseCase: GetPlantsUseCase,
        private val getCareRecordsUseCase: GetCareRecordsUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<CareHistoryUiState>(
                CareHistoryUiState.Loading,
            )

        val uiState: StateFlow<CareHistoryUiState> =
            _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = CareHistoryUiState.Loading

                when (val plantsResult = getPlantsUseCase()) {
                    is DomainResult.Success -> {
                        val plants = plantsResult.data

                        val results =
                            coroutineScope {
                                plants
                                    .map { plant ->
                                        async {
                                            plant to
                                                getCareRecordsUseCase(
                                                    plant.id,
                                                )
                                        }
                                    }.awaitAll()
                            }

                        val entries =
                            results
                                .flatMap { (plant, result) ->
                                    when (result) {
                                        is DomainResult.Success -> {
                                            result.data.map { record ->
                                                CareHistoryEntry(
                                                    record = record,
                                                    plantName = plant.name,
                                                )
                                            }
                                        }

                                        is DomainResult.Failure -> {
                                            emptyList()
                                        }
                                    }
                                }.sortedByDescending {
                                    it.record.occurredAt
                                }

                        val hasPartialErrors =
                            results.any {
                                it.second is DomainResult.Failure
                            }

                        _uiState.value =
                            CareHistoryUiState.Content(
                                entries = entries,
                                selectedFilter =
                                    CareHistoryFilter.ALL,
                                month = YearMonth.now(),
                                warningMessage =
                                    if (hasPartialErrors) {
                                        "Не удалось загрузить часть записей ухода."
                                    } else {
                                        null
                                    },
                            )
                    }

                    is DomainResult.Failure -> {
                        _uiState.value =
                            CareHistoryUiState.Error(
                                "Не удалось загрузить историю ухода. Проверьте подключение к интернету.",
                            )
                    }
                }
            }
        }

        fun selectFilter(filter: CareHistoryFilter) {
            val current =
                _uiState.value as? CareHistoryUiState.Content
                    ?: return

            _uiState.value =
                current.copy(
                    selectedFilter = filter,
                )
        }
    }
