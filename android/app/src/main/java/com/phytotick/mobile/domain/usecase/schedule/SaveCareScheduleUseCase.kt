
package com.phytotick.mobile.domain.usecase.schedule

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class SaveCareScheduleUseCase
    @Inject
    constructor(
        private val repository: CareScheduleRepository,
    ) {
        suspend operator fun invoke(
            plantId: String,
            wateringIntervalDays: Int?,
            fertilizingIntervalDays: Int?,
            enabled: Boolean = true,
        ): DomainResult<CareSchedule> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            if (
                wateringIntervalDays?.let { it <= 0 } == true ||
                fertilizingIntervalDays?.let { it <= 0 } == true
            ) {
                return DomainResult.Failure(DomainError.InvalidCareSchedule)
            }

            return runDomainCall {
                repository.saveCareSchedule(
                    plantId = plantId,
                    wateringIntervalDays = wateringIntervalDays,
                    fertilizingIntervalDays = fertilizingIntervalDays,
                    enabled = enabled,
                )
            }
        }
    }
