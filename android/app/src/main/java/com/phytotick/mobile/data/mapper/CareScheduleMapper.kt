package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.schedule.CareScheduleDto
import com.phytotick.mobile.domain.model.CareSchedule
import java.time.Instant

fun CareScheduleDto.toDomain(): CareSchedule =
    CareSchedule(
        id = careScheduleId,
        plantId = plantId,
        wateringIntervalDays = wateringIntervalDays,
        fertilizingIntervalDays = fertilizingIntervalDays,
        nextWateringAt = nextWateringAt?.let(Instant::parse),
        nextFertilizingAt = nextFertilizingAt?.let(Instant::parse),
        enabled = enabled,
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
        version = version,
    )
