
package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.CareSchedule

interface CareScheduleRepository {
    suspend fun getCareSchedule(plantId: String): CareSchedule?

    suspend fun saveCareSchedule(
        plantId: String,
        wateringIntervalDays: Int?,
        fertilizingIntervalDays: Int?,
        enabled: Boolean = true,
    ): CareSchedule

    suspend fun disableCareSchedule(plantId: String): CareSchedule
}
