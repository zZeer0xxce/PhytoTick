
package com.phytotick.mobile.domain.usecase.plant

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class DeletePlantUseCase
    @Inject
    constructor(
        private val repository: PlantRepository,
    ) {
        suspend operator fun invoke(plantId: String): DomainResult<Unit> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            return runDomainCall {
                repository.deletePlant(plantId)
            }
        }
    }
