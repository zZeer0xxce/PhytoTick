
package com.phytotick.mobile.domain.usecase.plant

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class GetPlantUseCase
    @Inject
    constructor(
        private val repository: PlantRepository,
    ) {
        suspend operator fun invoke(plantId: String): DomainResult<Plant> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            return when (
                val result =
                    runDomainCall {
                        repository.getPlant(plantId)
                    }
            ) {
                is DomainResult.Success -> {
                    result.data?.let {
                        DomainResult.Success(it)
                    } ?: DomainResult.Failure(DomainError.PlantNotFound)
                }

                is DomainResult.Failure -> result
            }
        }
    }
