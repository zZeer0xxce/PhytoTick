
package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.care.CareRecordDto
import com.phytotick.mobile.domain.model.CareType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class CareRecordMapperTest {
    @Test
    fun `maps lowercase server care type to domain enum`() {
        val dto =
            CareRecordDto(
                careRecordId = "record-1",
                plantId = "plant-1",
                type = "watering",
                occurredAt = "2026-12-13T10:00:00Z",
                note = "Watered the plant",
                createdAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T11:00:00Z",
                version = 2,
            )

        val result = dto.toDomain()

        assertEquals("record-1", result.id)
        assertEquals("plant-1", result.plantId)
        assertEquals(CareType.WATERING, result.type)
        assertEquals(
            Instant.parse("2026-12-13T10:00:00Z"),
            result.occurredAt,
        )
        assertEquals("Watered the plant", result.note)
        assertEquals(
            Instant.parse("2026-12-13T10:00:00Z"),
            result.createdAt,
        )
        assertEquals(
            Instant.parse("2026-12-13T11:00:00Z"),
            result.updatedAt,
        )
        assertEquals(2, result.version)
    }

    @Test
    fun `maps unknown care type to other`() {
        val dto =
            CareRecordDto(
                careRecordId = "record-2",
                plantId = "plant-1",
                type = "unknown_future_type",
                occurredAt = "2026-12-13T10:00:00Z",
                note = null,
                createdAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T10:00:00Z",
                version = 1,
            )

        val result = dto.toDomain()

        assertEquals(CareType.OTHER, result.type)
        assertNull(result.note)
    }

    @Test
    fun `maps domain care type to lowercase api value`() {
        assertEquals("watering", CareType.WATERING.toApiValue())
        assertEquals("fertilizing", CareType.FERTILIZING.toApiValue())
        assertEquals("repotting", CareType.REPOTTING.toApiValue())
        assertEquals("pruning", CareType.PRUNING.toApiValue())
        assertEquals("other", CareType.OTHER.toApiValue())
    }
}
