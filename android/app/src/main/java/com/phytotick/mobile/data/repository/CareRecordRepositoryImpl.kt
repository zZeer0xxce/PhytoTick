
package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.local.dao.CareRecordDao
import com.phytotick.mobile.data.local.mapper.toEntity
import com.phytotick.mobile.data.mapper.toApiValue
import com.phytotick.mobile.data.remote.api.CareRecordApi
import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.data.remote.dto.care.CreateCareRecordRequest
import com.phytotick.mobile.data.remote.dto.care.UpdateCareRecordRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import com.phytotick.mobile.domain.repository.CareRecordRepository
import java.time.Instant
import javax.inject.Inject
import com.phytotick.mobile.data.local.mapper.toDomain as toLocalDomain
import com.phytotick.mobile.data.mapper.toDomain as toRemoteDomain

class CareRecordRepositoryImpl
    @Inject
    constructor(
        private val api: CareRecordApi,
        private val errorHandler: NetworkErrorHandler,
        private val firebaseTokenProvider: FirebaseTokenProvider,
        private val careRecordDao: CareRecordDao,
    ) : CareRecordRepository {
        override suspend fun getCareRecords(plantId: String): List<CareRecord> {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            return try {
                val records =
                    errorHandler.execute {
                        api.getCareRecords(plantId).items.map { it.toRemoteDomain() }
                    }

                careRecordDao.replaceForPlant(
                    plantId = plantId,
                    ownerUid = ownerUid,
                    records = records.map { it.toEntity(ownerUid) },
                )

                careRecordDao.getByPlantId(plantId, ownerUid).map { it.toLocalDomain() }
            } catch (exception: com.phytotick.mobile.domain.error.DomainException) {
                if (!exception.canUseCachedData()) {
                    throw exception
                }

                val cachedRecords =
                    careRecordDao.getByPlantId(plantId, ownerUid)

                if (cachedRecords.isEmpty()) {
                    throw exception
                }

                cachedRecords.map { it.toLocalDomain() }
            }
        }

        override suspend fun addCareRecord(
            plantId: String,
            type: CareType,
            occurredAt: Instant,
            note: String?,
        ): CareRecord {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val record =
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
                        ).toRemoteDomain()
                }

            careRecordDao.insert(record.toEntity(ownerUid))

            return record
        }

        override suspend fun updateCareRecord(
            careRecordId: String,
            type: CareType,
            occurredAt: Instant,
            note: String?,
        ): CareRecord {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val record =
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
                        ).toRemoteDomain()
                }

            careRecordDao.insert(record.toEntity(ownerUid))

            return record
        }

        override suspend fun deleteCareRecord(careRecordId: String) {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            errorHandler.execute {
                api.deleteCareRecord(careRecordId)
            }

            careRecordDao.deleteById(careRecordId, ownerUid)
        }
    }
