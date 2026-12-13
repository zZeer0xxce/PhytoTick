package com.phytotick.mobile.data.remote.dto.plant

data class CreatePlantRequest(
    val name: String,
    val notes: String?,
)

data class UpdatePlantRequest(
    val name: String,
    val notes: String?,
)
