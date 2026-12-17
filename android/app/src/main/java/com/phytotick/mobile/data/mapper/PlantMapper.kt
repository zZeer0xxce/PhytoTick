package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.plant.PlantDto
import com.phytotick.mobile.domain.model.Plant
import java.time.Instant

fun PlantDto.toDomain(): Plant =
    Plant(
        id = plantId,
        speciesId = speciesId,
        name = name,
        notes = notes,
        photoKey = photoKey,
        addedAt = Instant.parse(addedAt),
        updatedAt = Instant.parse(updatedAt),
        version = version,
    )
