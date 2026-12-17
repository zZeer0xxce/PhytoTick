package com.phytotick.mobile.data.remote.dto.plant

data class PlantDto(
    val plantId: String,
    val speciesId: String?,
    val name: String,
    val notes: String?,
    val photoKey: String?,
    val addedAt: String,
    val updatedAt: String,
    val version: Int,
)
