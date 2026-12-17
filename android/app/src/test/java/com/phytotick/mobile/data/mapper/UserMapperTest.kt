
package com.phytotick.mobile.data.mapper

import com.phytotick.mobile.data.remote.dto.user.UserProfileDto
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class UserMapperTest {
    @Test
    fun `maps user profile dto to domain model`() {
        val dto =
            UserProfileDto(
                userId = "firebase-uid-1",
                email = "user@example.com",
                displayName = "Plant Lover",
                createdAt = "2026-12-13T10:00:00Z",
                updatedAt = "2026-12-13T11:00:00Z",
            )

        val result = dto.toDomain()

        assertEquals("firebase-uid-1", result.id)
        assertEquals("user@example.com", result.email)
        assertEquals("Plant Lover", result.displayName)
        assertEquals(
            Instant.parse("2026-12-13T10:00:00Z"),
            result.createdAt,
        )
        assertEquals(
            Instant.parse("2026-12-13T11:00:00Z"),
            result.updatedAt,
        )
    }
}
