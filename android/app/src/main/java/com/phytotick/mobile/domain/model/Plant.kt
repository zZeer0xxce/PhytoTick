
package com.phytotick.mobile.domain.model

import java.time.Instant

data class Plant(
    val id: String,
    val speciesId: String?,
    val name: String,
    val notes: String?,
    val photoKey: String?,
    val addedAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
