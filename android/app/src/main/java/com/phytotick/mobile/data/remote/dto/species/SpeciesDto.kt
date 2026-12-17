
package com.phytotick.mobile.data.remote.dto.species

data class SpeciesDto(
    val speciesId: String,
    val source: String,
    val externalId: String,
    val scientificName: String,
    val commonName: String?,
    val description: String?,
    val light: String?,
    val watering: String?,
    val temperature: String?,
    val fetchedAt: String,
)
