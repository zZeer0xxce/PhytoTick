
package com.phytotick.mobile.data.local.mapper

import com.phytotick.mobile.data.local.entity.CareScheduleEntity
import com.phytotick.mobile.domain.model.CareSchedule

fun CareScheduleEntity.toDomain(): CareSchedule =
    CareSchedule(
        id = id,
        plantId = plantId,
        wateringIntervalDays = wateringIntervalDays,
        fertilizingIntervalDays = fertilizingIntervalDays,
        nextWateringAt = nextWateringAt,
        nextFertilizingAt = nextFertilizingAt,
        enabled = enabled,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = version,
    )

fun CareSchedule.toEntity(ownerUid: String): CareScheduleEntity =
    CareScheduleEntity(
        id = id,
        ownerUid = ownerUid,
        plantId = plantId,
        wateringIntervalDays = wateringIntervalDays,
        fertilizingIntervalDays = fertilizingIntervalDays,
        nextWateringAt = nextWateringAt,
        nextFertilizingAt = nextFertilizingAt,
        enabled = enabled,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = version,
    )
