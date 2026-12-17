
package com.phytotick.mobile.data.remote.dto.identification

data class IdentificationResponse(
    val candidates: List<IdentificationCandidateDto>,
)

data class IdentificationCandidateDto(
    val scientificName: String,
    val commonName: String?,
    val probability: Double?,
)
