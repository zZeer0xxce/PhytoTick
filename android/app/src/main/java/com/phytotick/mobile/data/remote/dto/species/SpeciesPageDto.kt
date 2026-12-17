
package com.phytotick.mobile.data.remote.dto.species

data class SpeciesPageDto(
    val items: List<SpeciesDto>,
    val pagination: SpeciesPaginationDto,
)

data class SpeciesPaginationDto(
    val limit: Int,
    val nextCursor: String?,
    val hasMore: Boolean,
)
