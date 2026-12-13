
package com.phytotick.mobile.domain.usecase.plant

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class UpdatePlantUseCase
    @Inject
    constructor(
        private val repository: PlantRepository,
    ) {
        suspend operator fun invoke(
            plantId: String,
            name: String,
            notes: String?,
        ): DomainResult<Plant> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            if (name.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantName)
            }

            return runDomainCall {
                repository.updatePlant(
                    plantId = plantId,
                    name = name.trim(),
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                )
            }
        }
    }
