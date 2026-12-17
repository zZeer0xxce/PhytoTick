
package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.plant.PlantDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class PlantMapperTest {
    @Test
    fun `maps plant dto to domain model`() {
        val dto =
            PlantDto(
                plantId = "plant-1",
                speciesId = "species-1",
                name = "Monstera",
                notes = "Near the window",
                photoKey = "plants/monstera.jpg",
                addedAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T11:00:00Z",
                version = 3,
            )

        val result = dto.toDomain()

        assertEquals("plant-1", result.id)
        assertEquals("species-1", result.speciesId)
        assertEquals("Monstera", result.name)
        assertEquals("Near the window", result.notes)
        assertEquals("plants/monstera.jpg", result.photoKey)
        assertEquals(
            Instant.parse("2026-12-13T10:00:00Z"),
            result.addedAt,
        )
        assertEquals(
            Instant.parse("2026-12-13T11:00:00Z"),
            result.updatedAt,
        )
        assertEquals(3, result.version)
    }

    @Test
    fun `preserves nullable plant fields`() {
        val dto =
            PlantDto(
                plantId = "plant-2",
                speciesId = null,
                name = "Cactus",
                notes = null,
                photoKey = null,
                addedAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T10:00:00Z",
                version = 1,
            )

        val result = dto.toDomain()

        assertNull(result.speciesId)
        assertNull(result.notes)
        assertNull(result.photoKey)
    }
}
