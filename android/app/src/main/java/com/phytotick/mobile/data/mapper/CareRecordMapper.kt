package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.care.CareRecordDto
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import java.time.Instant
import java.util.Locale

fun CareRecordDto.toDomain(): CareRecord =
    CareRecord(
        id = careRecordId,
        plantId = plantId,
        type =
            CareType.entries.firstOrNull {
                it.name.equals(type, ignoreCase = true)
            } ?: CareType.OTHER,
        occurredAt = Instant.parse(occurredAt),
        note = note,
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
        version = version,
    )

fun CareType.toApiValue(): String = name.lowercase(Locale.ROOT)
