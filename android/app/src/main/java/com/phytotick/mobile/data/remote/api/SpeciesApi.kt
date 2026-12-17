
package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.species.SpeciesDto
import com.phytotick.mobile.data.remote.dto.species.SpeciesPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpeciesApi {
    @GET("api/v1/species/search")
    suspend fun searchSpecies(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
        @Query("cursor") cursor: String? = null,
    ): SpeciesPageDto

    @GET("api/v1/species/{id}")
    suspend fun getSpecies(
        @Path("id") speciesId: String,
    ): SpeciesDto
}
