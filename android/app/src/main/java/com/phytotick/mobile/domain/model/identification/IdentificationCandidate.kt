
package com.phytotick.mobile.domain.model.identification

data class IdentificationCandidate(
    val scientificName: String,
    val commonName: String?,
    val probability: Double?,
    val speciesInfo: IdentifiedSpeciesInfo?,
)

data class IdentifiedSpeciesInfo(
    val speciesId: String,
    val description: String?,
    val light: String?,
    val watering: String?,
    val temperature: String?,
)
