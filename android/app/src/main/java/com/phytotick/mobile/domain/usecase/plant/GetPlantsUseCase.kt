
package com.phytotick.mobile.domain.usecase.plant

import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class GetPlantsUseCase
    @Inject
    constructor(
        private val repository: PlantRepository,
    ) {
        suspend operator fun invoke(): DomainResult<List<Plant>> =
            runDomainCall {
                repository.getPlants()
            }
    }
