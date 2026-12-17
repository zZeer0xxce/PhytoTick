
package com.phytotick.mobile.domain.usecase.care

import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.repository.CareRecordRepository
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.domain.result.runDomainCall
import java.time.Instant
import javax.inject.Inject

class AddCareRecordUseCase
    @Inject
    constructor(
        private val repository: CareRecordRepository,
    ) {
        suspend operator fun invoke(
            plantId: String,
            type: CareType,
            occurredAt: Instant,
            note: String? = null,
        ): DomainResult<CareRecord> {
            if (plantId.isBlank()) {
                return DomainResult.Failure(DomainError.InvalidPlantId)
            }

            return runDomainCall {
                repository.addCareRecord(
                    plantId = plantId,
                    type = type,
                    occurredAt = occurredAt,
                    note = note?.trim()?.takeIf { it.isNotEmpty() },
                )
            }
        }
    }
