
package com.phytotick.mobile.data.local.mapper

import com.phytotick.mobile.data.local.entity.CareRecordEntity
import com.phytotick.mobile.domain.model.CareRecord
import com.phytotick.mobile.domain.model.CareType
import java.util.Locale

fun CareRecordEntity.toDomain(): CareRecord =
    CareRecord(
        id = id,
        plantId = plantId,
        type =
            CareType.entries.firstOrNull {
                it.name.equals(type, ignoreCase = true)
            } ?: CareType.OTHER,
        occurredAt = occurredAt,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = version,
    )

fun CareRecord.toEntity(ownerUid: String): CareRecordEntity =
    CareRecordEntity(
        id = id,
        ownerUid = ownerUid,
        plantId = plantId,
        type = type.name.lowercase(Locale.ROOT),
        occurredAt = occurredAt,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = version,
    )
