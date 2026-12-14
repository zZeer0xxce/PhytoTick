
package com.phytotick.mobile.data.local.mapper

import com.phytotick.mobile.data.local.entity.PlantEntity
import com.phytotick.mobile.domain.model.Plant

fun PlantEntity.toDomain(): Plant =
    Plant(
        id = id,
        speciesId = speciesId,
        name = name,
        notes = notes,
        photoKey = photoKey,
        addedAt = addedAt,
        updatedAt = updatedAt,
        version = version,
    )

fun Plant.toEntity(ownerUid: String): PlantEntity =
    PlantEntity(
        id = id,
        ownerUid = ownerUid,
        speciesId = speciesId,
        name = name,
        notes = notes,
        photoKey = photoKey,
        addedAt = addedAt,
        updatedAt = updatedAt,
        version = version,
    )
