
package com.phytotick.mobile.domain.usecase.care

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.repository.CareRecordRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import javax.inject.Inject

class DeleteCareRecordUseCase
    @Inject
    constructor(
        private val repository: CareRecordRepository,
    ) {
        suspend operator fun invoke(careRecordId: String): DomainResult<Unit> {
            if (careRecordId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidCareRecordId)
            }

            return runDomainCall {
                repository.deleteCareRecord(careRecordId)
            }
        }
    }
