
package com.phytotick.mobile.domain.usecase.care

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.repository.CareRecordRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class GetCareRecordsUseCase
    @Inject
    constructor(
        private val repository: CareRecordRepository,
    ) {
        suspend operator fun invoke(plantId: String): DomainResult<List<CareRecord>> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            return runDomainCall {
                repository.getCareRecords(plantId)
            }
        }
    }
