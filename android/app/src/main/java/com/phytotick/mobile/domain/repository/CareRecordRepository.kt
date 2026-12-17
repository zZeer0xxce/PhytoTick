
package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import java.time.Instant

interface CareRecordRepository {
    suspend fun getCareRecords(plantId: String): List<CareRecord>

    suspend fun addCareRecord(
        plantId: String,
        type: CareType,
        occurredAt: Instant,
        note: String? = null,
    ): CareRecord

    suspend fun updateCareRecord(
        careRecordId: String,
        type: CareType,
        occurredAt: Instant,
        note: String?,
    ): CareRecord

    suspend fun deleteCareRecord(careRecordId: String)
}
