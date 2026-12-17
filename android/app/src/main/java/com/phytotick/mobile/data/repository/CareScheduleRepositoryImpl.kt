
package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.local.dao.CareScheduleDao
import com.phytotick.mobile.data.local.mapper.toEntity
import com.phytotick.mobile.data.remote.api.CareScheduleApi
import com.phytotick.mobile.data.remote.auth.FirebaseTokenProvider
import com.phytotick.mobile.data.remote.dto.schedule.SaveCareScheduleRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import javax.inject.Inject
import com.phytotick.mobile.data.local.mapper.toDomain as toLocalDomain
import com.phytotick.mobile.data.mapper.toDomain as toRemoteDomain

class CareScheduleRepositoryImpl
    @Inject
    constructor(
        private val api: CareScheduleApi,
        private val errorHandler: NetworkErrorHandler,
        private val firebaseTokenProvider: FirebaseTokenProvider,
        private val careScheduleDao: CareScheduleDao,
    ) : CareScheduleRepository {
        override suspend fun getCareSchedule(plantId: String): CareSchedule? {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            return try {
                val schedule =
                    errorHandler.execute {
                        api.getCareSchedule(plantId).schedule?.toRemoteDomain()
                    }

                if (schedule == null) {
                    careScheduleDao.deleteByPlantId(plantId, ownerUid)
                    null
                } else {
                    careScheduleDao.insert(schedule.toEntity(ownerUid))

                    careScheduleDao
                        .getByPlantId(plantId, ownerUid)
                        ?.toLocalDomain()
                }
            } catch (exception: DomainException) {
                if (!exception.canUseCachedData()) {
                    throw exception
                }

                careScheduleDao.getByPlantId(plantId, ownerUid)?.toLocalDomain()
                    ?: throw exception
            }
        }

        override suspend fun saveCareSchedule(
            plantId: String,
            wateringIntervalDays: Int?,
            fertilizingIntervalDays: Int?,
            enabled: Boolean,
        ): CareSchedule {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val schedule =
                errorHandler.execute {
                    api
                        .saveCareSchedule(
                            plantId = plantId,
                            request =
                                SaveCareScheduleRequest(
                                    wateringIntervalDays = wateringIntervalDays,
                                    fertilizingIntervalDays = fertilizingIntervalDays,
                                    enabled = enabled,
                                ),
                        ).toRemoteDomain()
                }

            careScheduleDao.insert(schedule.toEntity(ownerUid))

            return schedule
        }

        override suspend fun disableCareSchedule(plantId: String): CareSchedule {
            val ownerUid = firebaseTokenProvider.requireCurrentUserId()

            val schedule =
                errorHandler.execute {
                    api.disableCareSchedule(plantId).toRemoteDomain()
                }

            careScheduleDao.insert(schedule.toEntity(ownerUid))

            return schedule
        }
    }
