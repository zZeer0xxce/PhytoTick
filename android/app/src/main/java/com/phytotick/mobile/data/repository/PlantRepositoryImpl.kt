package com.phytotick.mobile.data.repository

import com.phytotick.mobile.data.mapper.toDomain
import com.phytotick.mobile.data.remote.api.PlantApi
import com.phytotick.mobile.data.remote.dto.plant.CreatePlantRequest
import com.phytotick.mobile.data.remote.dto.plant.UpdatePlantRequest
import com.phytotick.mobile.data.remote.network.NetworkErrorHandler
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.error.NetworkFailureReason
import com.phytotick.mobile.domain.model.Plant
import com.phytotick.mobile.domain.repository.PlantRepository
import javax.inject.Inject

class PlantRepositoryImpl
    @Inject
    constructor(
        private val api: PlantApi,
        private val errorHandler: NetworkErrorHandler,
    ) : PlantRepository {
        override suspend fun getPlants(): List<Plant> =
            errorHandler.execute {
                api.getPlants().items.map { it.toDomain() }
            }

        override suspend fun getPlant(plantId: String): Plant? =
            try {
                errorHandler.execute {
                    api.getPlant(plantId).toDomain()
                }
            } catch (exception: DomainException) {
                val networkError =
                    exception.error as? DomainError.NetworkFailure

                if (networkError?.reason == NetworkFailureReason.NOT_FOUND) {
                    null
                } else {
                    throw exception
                }
            }

        override suspend fun addPlant(
            name: String,
            notes: String?,
        ): Plant =
            errorHandler.execute {
                api
                    .addPlant(
                        CreatePlantRequest(
                            name = name,
                            notes = notes,
                        ),
                    ).toDomain()
            }

        override suspend fun updatePlant(
            plantId: String,
            name: String,
            notes: String?,
        ): Plant =
            errorHandler.execute {
                api
                    .updatePlant(
                        plantId = plantId,
                        request =
                            UpdatePlantRequest(
                                name = name,
                                notes = notes,
                            ),
                    ).toDomain()
            }

        override suspend fun deletePlant(plantId: String) {
            errorHandler.execute {
                api.deletePlant(plantId)
            }
        }
    }
