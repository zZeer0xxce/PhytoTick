
package com.phytotick.mobile.domain.usecase.schedule

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class DisableCareScheduleUseCase
    @Inject
    constructor(
        private val repository: CareScheduleRepository,
    ) {
        suspend operator fun invoke(plantId: String): DomainResult<CareSchedule> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            return runDomainCall {
                repository.disableCareSchedule(plantId)
            }
        }
    }
