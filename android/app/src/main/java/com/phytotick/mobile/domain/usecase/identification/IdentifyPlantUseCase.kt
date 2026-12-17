
package com.phytotick.mobile.domain.usecase.identification

import com.phytotick.mobile.domain.model.identification.IdentificationResult
import com.phytotick.mobile.domain.repository.IdentificationRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class IdentifyPlantUseCase
    @Inject
    constructor(
        private val repository: IdentificationRepository,
    ) {
        suspend operator fun invoke(photoPath: String): DomainResult<IdentificationResult> =
            runDomainCall {
                repository.identifyPlant(photoPath)
            }
    }
