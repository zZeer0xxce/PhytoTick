package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.mapper.toDomain
import com.phytotick.mobile.data.remote.api.CareScheduleApi
import com.phytotick.mobile.data.remote.dto.schedule.SaveCareScheduleRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.model.CareSchedule
import com.phytotick.mobile.domain.repository.CareScheduleRepository
import javax.inject.Inject

class CareScheduleRepositoryImpl
    @Inject
    constructor(
        private val api: CareScheduleApi,
        private val errorHandler: NetworkErrorHandler,
    ) : CareScheduleRepository {
        override suspend fun getCareSchedule(plantId: String): CareSchedule? =
            errorHandler.execute {
                api.getCareSchedule(plantId).schedule?.toDomain()
            }

        override suspend fun saveCareSchedule(
            plantId: String,
            wateringIntervalDays: Int?,
            fertilizingIntervalDays: Int?,
            enabled: Boolean,
        ): CareSchedule =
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
                    ).toDomain()
            }

        override suspend fun disableCareSchedule(plantId: String): CareSchedule =
            errorHandler.execute {
                api.disableCareSchedule(plantId).toDomain()
            }
    }
