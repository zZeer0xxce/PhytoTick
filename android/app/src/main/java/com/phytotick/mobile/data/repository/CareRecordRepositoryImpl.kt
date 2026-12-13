package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.mapper.toApiValue
import com.phytotick.mobile.data.mapper.toDomain
import com.phytotick.mobile.data.remote.api.CareRecordApi
import com.phytotick.mobile.data.remote.dto.care.CreateCareRecordRequest
import com.phytotick.mobile.data.remote.dto.care.UpdateCareRecordRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.repository.CareRecordRepository
import java.time.Instant
import javax.inject.Inject

class CareRecordRepositoryImpl
    @Inject
    constructor(
        private val api: CareRecordApi,
        private val errorHandler: NetworkErrorHandler,
    ) : CareRecordRepository {
        override suspend fun getCareRecords(plantId: String): List<CareRecord> =
            errorHandler.execute {
                api.getCareRecords(plantId).items.map { it.toDomain() }
            }

        override suspend fun addCareRecord(
            plantId: String,
            type: CareType,
            occurredAt: Instant,
            note: String?,
        ): CareRecord =
            errorHandler.execute {
                api
                    .addCareRecord(
                        plantId = plantId,
                        request =
                            CreateCareRecordRequest(
                                type = type.toApiValue(),
                                occurredAt = occurredAt.toString(),
                                note = note,
                            ),
                    ).toDomain()
            }

        override suspend fun updateCareRecord(
            careRecordId: String,
            type: CareType,
            occurredAt: Instant,
            note: String?,
        ): CareRecord =
            errorHandler.execute {
                api
                    .updateCareRecord(
                        careRecordId = careRecordId,
                        request =
                            UpdateCareRecordRequest(
                                type = type.toApiValue(),
                                occurredAt = occurredAt.toString(),
                                note = note,
                            ),
                    ).toDomain()
            }

        override suspend fun deleteCareRecord(careRecordId: String) {
            errorHandler.execute {
                api.deleteCareRecord(careRecordId)
            }
        }
    }
