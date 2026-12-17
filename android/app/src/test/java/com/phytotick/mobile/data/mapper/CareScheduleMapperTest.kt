
package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.schedule.CareScheduleDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class CareScheduleMapperTest {
    @Test
    fun `maps schedule dto to domain model`() {
        val dto =
            CareScheduleDto(
                careScheduleId = "schedule-1",
                plantId = "plant-1",
                wateringIntervalDays = 7,
                fertilizingIntervalDays = 30,
                nextWateringAt = "2026-12-20T10:00:00Z",
                nextFertilizingAt = "2027-01-12T10:00:00Z",
                enabled = true,
                createdAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T11:00:00Z",
                version = 2,
            )

        val result = dto.toDomain()

        assertEquals("schedule-1", result.id)
        assertEquals("plant-1", result.plantId)
        assertEquals(7, result.wateringIntervalDays)
        assertEquals(30, result.fertilizingIntervalDays)
        assertEquals(
            Instant.parse("2026-12-20T10:00:00Z"),
            result.nextWateringAt,
        )
        assertEquals(
            Instant.parse("2027-01-12T10:00:00Z"),
            result.nextFertilizingAt,
        )
        assertEquals(true, result.enabled)
        assertEquals(2, result.version)
    }

    @Test
    fun `preserves nullable schedule fields`() {
        val dto =
            CareScheduleDto(
                careScheduleId = "schedule-2",
                plantId = "plant-2",
                wateringIntervalDays = null,
                fertilizingIntervalDays = null,
                nextWateringAt = null,
                nextFertilizingAt = null,
                enabled = false,
                createdAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T10:00:00Z",
                version = 1,
            )

        val result = dto.toDomain()

        assertNull(result.wateringIntervalDays)
        assertNull(result.fertilizingIntervalDays)
        assertNull(result.nextWateringAt)
        assertNull(result.nextFertilizingAt)
        assertEquals(false, result.enabled)
    }
}
