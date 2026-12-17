
package com.phytotick.mobile.domain.repository

import com.phytotick.mobile.domain.model.Plant

interface PlantRepository {
    suspend fun getPlants(): List<Plant>

    suspend fun getPlant(plantId: String): Plant?

    suspend fun addPlant(
        name: String,
        notes: String? = null,
        speciesId: String? = null,
        photoPath: String? = null,
    ): Plant

    suspend fun updatePlant(
        plantId: String,
        name: String,
        notes: String?,
    ): Plant

    suspend fun deletePlant(plantId: String)
}
