
package com.phytotick.mobile.domain.model

import java.time.Instant

data class CareRecord(
    val id: String,
    val plantId: String,
    val type: CareType,
    val occurredAt: Instant,
    val note: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
